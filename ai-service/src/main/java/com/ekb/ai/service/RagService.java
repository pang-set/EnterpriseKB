package com.ekb.ai.service;

import com.ekb.ai.dto.ChatMessage;
import com.ekb.ai.dto.DocChunk;
import com.ekb.ai.feign.KnowledgeServiceClient;
import com.ekb.ai.mock.MockLlmService;
import com.ekb.ai.mock.MockModeDetector;
import com.ekb.ai.prompt.ChatPromptBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * RAG 检索增强问答核心服务
 * 流程:问题向量化(VectorStore 内部完成) → 向量检索 top5 chunk → 拼接上下文 → 构建 prompt → 流式生成
 * 模拟模式:未配置 DeepSeek API Key 时,跳过真实 LLM,使用 MockLlmService 本地生成
 */
@Slf4j
@Service
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final KnowledgeServiceClient knowledgeServiceClient;
    private final MockLlmService mockLlmService;
    private final MockModeDetector mockModeDetector;

    public RagService(@Autowired(required = false) VectorStore vectorStore,
                      ChatClient chatClient,
                      KnowledgeServiceClient knowledgeServiceClient,
                      MockLlmService mockLlmService,
                      MockModeDetector mockModeDetector) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
        this.knowledgeServiceClient = knowledgeServiceClient;
        this.mockLlmService = mockLlmService;
        this.mockModeDetector = mockModeDetector;
    }

    /**
     * 流式问答:返回 Flux<String>,最后附带引用来源
     */
    public Flux<String> chat(String message, String sessionId, Long workspaceId) {
        try {
            return doChat(message, sessionId, workspaceId);
        } catch (Exception e) {
            // 任何同步异常都不应让整个请求 500
            log.error("RAG 启动失败,回退到 mock", e);
            return mockLlmService.streamAnswer(message, Collections.emptyList());
        }
    }

    private Flux<String> doChat(String message, String sessionId, Long workspaceId) {
        // 1. 向量检索相关片段
        List<DocChunk> chunks = retrieve(message, 5);
        // 2. 引用来源脚注(模拟模式也提供)
        String sourcesFooter = buildSourcesFooter(chunks);
        // 累积完整回答用于保存历史
        StringBuilder accumulated = new StringBuilder();

        Flux<String> answerFlux;
        if (mockModeDetector.isMockMode()) {
            // 模拟模式:使用本地 Mock LLM
            log.debug("[Mock] 使用模拟 LLM 生成回答");
            answerFlux = mockLlmService.streamAnswer(message, chunks)
                    .doOnNext(accumulated::append)
                    .onErrorResume(e -> {
                        log.error("Mock LLM 生成失败", e);
                        return Flux.just("[模拟生成失败]");
                    });
        } else {
            // 真实模式:调用 DeepSeek(如果失败自动回退到 mock)
            String prompt = ChatPromptBuilder.build(message, chunks);
            answerFlux = chatClient.prompt()
                    .user(prompt)
                    .stream()
                    .content()
                    .doOnNext(accumulated::append)
                    .onErrorResume(e -> {
                        // 真实 LLM 调用失败时(401/超时/网络),回退到 mock
                        log.warn("DeepSeek 调用失败({}),自动回退到 mock 模式: {}",
                                e.getClass().getSimpleName(), e.getMessage());
                        return mockLlmService.streamAnswer(message, chunks)
                                .doOnNext(accumulated::append);
                    });
        }

        // 3. 流式回答 + 末尾引用来源
        Flux<String> tail = sourcesFooter.isEmpty() ? Flux.empty() : Flux.just(sourcesFooter);
        return Flux.concat(answerFlux, tail)
                .doFinally(signal -> {
                    // doFinally 是 terminal 钩子,任何异常都不应该影响 SSE 流
                    try {
                        saveHistory(sessionId, message, accumulated.toString());
                    } catch (Exception e) {
                        log.warn("saveHistory 异常已吞掉: {}", e.getMessage());
                    }
                })
                .onErrorResume(e -> {
                    // 兜底:任何意外错误都不应该让整个 SSE 流崩溃
                    log.error("RAG SSE 流异常", e);
                    return Flux.just("\n\n[服务异常,请稍后重试]");
                });
    }

    /**
     * 向量检索 topK 文档片段
     */
    public List<DocChunk> retrieve(String query, int topK) {
        // 模拟模式或 ES 不可用时,返回空列表
        if (mockModeDetector.isMockMode()) {
            log.debug("[Mock] 模拟模式跳过向量检索");
            return Collections.emptyList();
        }
        try {
            List<Document> docs = vectorStore.similaritySearch(
                    SearchRequest.builder().query(query).topK(topK).build());
            if (docs == null || docs.isEmpty()) {
                return Collections.emptyList();
            }
            List<DocChunk> chunks = new ArrayList<>(docs.size());
            for (int i = 0; i < docs.size(); i++) {
                chunks.add(toChunk(docs.get(i)));
            }
            return chunks;
        } catch (Exception e) {
            log.warn("向量检索失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * 构建引用来源脚注
     */
    private String buildSourcesFooter(List<DocChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("\n\n---\n📚 引用来源:\n");
        for (int i = 0; i < chunks.size(); i++) {
            DocChunk c = chunks.get(i);
            sb.append(i + 1).append(". ")
                    .append("《").append(c.getTitle() == null ? "未知文档" : c.getTitle()).append("》");
            if (c.getDocId() != null) {
                sb.append(" (ID:").append(c.getDocId()).append(")");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * 保存对话历史(流结束后调用)
     */
    private void saveHistory(String sessionId, String question, String answer) {
        if (sessionId == null || sessionId.isEmpty()) {
            return;
        }
        try {
            knowledgeServiceClient.saveChatHistory(sessionId, new ChatMessage("user", question));
            knowledgeServiceClient.saveChatHistory(sessionId, new ChatMessage("assistant", answer));
        } catch (Exception e) {
            log.warn("保存对话历史失败: {}", e.getMessage());
        }
    }

    private DocChunk toChunk(Document doc) {
        Map<String, Object> meta = doc.getMetadata() == null ? Collections.emptyMap() : doc.getMetadata();
        Long docId = toLong(meta.get("docId"));
        String title = meta.get("title") == null ? null : meta.get("title").toString();
        Double score = toDouble(meta.get("distance"));
        if (score == null) {
            score = toDouble(meta.get("score"));
        }
        return new DocChunk(docId, title, doc.getText(), score);
    }

    private Long toLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).longValue();
        try { return Long.valueOf(val.toString()); } catch (NumberFormatException e) { return null; }
    }

    private Double toDouble(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).doubleValue();
        try { return Double.valueOf(val.toString()); } catch (NumberFormatException e) { return null; }
    }
}
