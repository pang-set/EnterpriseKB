package com.ekb.ai.mock;

import com.ekb.ai.dto.DocChunk;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 模拟 LLM 服务
 * 在未配置 DeepSeek API Key 时提供问答能力
 * 基于关键词匹配 + 模板生成合理回答,用于演示 RAG 流程
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MockLlmService {

    private final MockModeDetector mockModeDetector;

    /**
     * 模拟流式生成回答
     * @param question 用户问题
     * @param chunks   检索到的相关文档片段
     */
    public Flux<String> streamAnswer(String question, List<DocChunk> chunks) {
        if (!mockModeDetector.isMockMode()) {
            // 真实模式下不调用此服务
            return Flux.just("[ERROR] MockLlmService only works in mock mode");
        }

        String answer = generateAnswer(question, chunks);
        return splitToChunks(answer);
    }

    /**
     * 生成回答文本
     */
    private String generateAnswer(String question, List<DocChunk> chunks) {
        String q = question == null ? "" : question.toLowerCase();
        StringBuilder response = new StringBuilder();
        response.append("### 回答\n\n");

        // 1. 问候类
        if (containsAny(q, "你好", "您好", "hi", "hello", "在吗")) {
            response.append("您好！我是企业智能知识助手（当前运行在**模拟模式**下）。\n\n")
                    .append("我可以帮您：\n")
                    .append("- 检索企业知识库中的文档\n")
                    .append("- 基于检索内容回答问题\n")
                    .append("- 提供文档摘要、标签、分类建议\n\n")
                    .append("如需启用真实 LLM，请配置 `DEEPSEEK_API_KEY` 环境变量并重启服务。\n");
            return response.toString();
        }

        // 2. 知识库/平台功能类
        if (containsAny(q, "知识库", "平台", "功能", "介绍", "是什么", "能做什么", "核心")) {
            response.append("**企业智能知识库（EnterpriseKB）** 是一个企业级知识管理与 AI 问答平台，核心能力包括：\n\n")
                    .append("| 模块 | 功能 |\n")
                    .append("|------|------|\n")
                    .append("| 📚 知识空间 | 多空间分类管理、成员与权限协作 |\n")
                    .append("| 📝 文档管理 | Markdown 编辑、版本控制、文件上传 |\n")
                    .append("| 🔍 全文检索 | Elasticsearch 引擎、关键词高亮 |\n")
                    .append("| 🤖 AI 问答 | RAG 检索增强、DeepSeek 流式生成 |\n")
                    .append("| 🔐 权限体系 | RBAC 模型、菜单与数据权限 |\n\n")
                    .append("技术栈：Spring Boot 3.2 + Spring Cloud + Spring AI + MySQL + ES + React 18 + Ant Design 5\n");
            return response.toString();
        }

        // 3. 文档格式/上传类
        if (containsAny(q, "格式", "上传", "支持", "文件类型")) {
            response.append("系统支持上传以下文档格式：\n\n")
                    .append("- **文本类**：`.txt`、`.md`、`.markdown`\n")
                    .append("- **办公文档**：`.docx`、`.pptx`、`.xlsx`\n")
                    .append("- **PDF**：`.pdf`（含扫描件 OCR）\n")
                    .append("- **其他**：`.html`、`.xml`、`.json`\n\n")
                    .append("文件会经过 Apache Tika 解析 → 文本清洗 → 智能分段 → 向量化（bge-m3）→ 存入 ES 向量索引 → 可被全文检索与 AI 问答调用。\n");
            return response.toString();
        }

        // 4. 检索类
        if (containsAny(q, "检索", "搜索", "查找", "怎么用")) {
            response.append("### 全文检索使用指南\n\n")
                    .append("**1. 关键词搜索**\n")
                    .append("在「知识库 → 全文检索」页面输入关键词，支持中英文混合。\n\n")
                    .append("**2. 高级筛选**\n")
                    .append("- 按知识空间筛选\n")
                    .append("- 按相关度排序\n")
                    .append("- 按时间范围过滤\n\n")
                    .append("**3. 结果展示**\n")
                    .append("- 标题/正文匹配关键词高亮\n")
                    .append("- 显示相关度评分\n")
                    .append("- 点击跳转到原文详情\n");
            return response.toString();
        }

        // 5. AI/RAG 类
        if (containsAny(q, "rag", "检索增强", "原理", "怎么做", "如何实现", "ai", "智能")) {
            response.append("### RAG 检索增强生成原理\n\n")
                    .append("本系统采用经典 RAG 架构：\n\n")
                    .append("```\n用户问题\n   ↓\n① 向量化（Embedding）→ bge-m3 模型\n   ↓\n② ES 向量检索 → Top-5 文档片段\n   ↓\n③ 拼接 Prompt = 系统人设 + 上下文 + 用户问题\n   ↓\n④ LLM 流式生成 → DeepSeek Chat\n   ↓\n⑤ 返回 SSE 流 + 引用来源\n```\n\n")
                    .append("**优势**：\n")
                    .append("- ✅ 回答有据可查，避免 LLM 幻觉\n")
                    .append("- ✅ 实时反映企业最新知识\n")
                    .append("- ✅ 私有数据不外泄\n");
            return response.toString();
        }

        // 6. 默认 + 基于检索内容
        response.append("根据您的问题「").append(question).append("」，我为您检索到以下相关内容：\n\n");

        if (chunks == null || chunks.isEmpty()) {
            response.append("> ⚠️ 当前未检索到匹配的知识库内容（模拟模式下没有真实数据）\n\n")
                    .append("**建议操作**：\n")
                    .append("1. 在「知识库」中创建知识空间并上传文档\n")
                    .append("2. 等待文档向量化完成后（异步处理）\n")
                    .append("3. 再次发起问答，系统会自动检索相关片段\n\n")
                    .append("**当前检索结果为空的原因可能是**：\n")
                    .append("- 知识库中尚无相关文档\n")
                    .append("- 文档尚未完成向量化\n")
                    .append("- Ollama/ES 未启动（模拟模式下不影响）\n");
        } else {
            response.append("**检索到的相关文档片段**（模拟模式演示）：\n\n");
            for (int i = 0; i < Math.min(chunks.size(), 3); i++) {
                DocChunk chunk = chunks.get(i);
                response.append("**[来源 ").append(i + 1).append("]** ");
                if (chunk.getTitle() != null) {
                    response.append("《").append(chunk.getTitle()).append("》");
                }
                response.append("\n");
                if (chunk.getChunkText() != null && !chunk.getChunkText().isEmpty()) {
                    String preview = chunk.getChunkText();
                    if (preview.length() > 200) preview = preview.substring(0, 200) + "...";
                    response.append("> ").append(preview).append("\n\n");
                }
            }
            response.append("**综合回答**：\n")
                    .append("根据上述知识库内容，").append(question)
                    .append(" 相关的信息已在上方列出。\n\n")
                    .append("> 💡 当前为**模拟模式**回答，未经过真实 LLM 润色。配置 DeepSeek API Key 后将获得更智能的回答。\n");
        }
        return response.toString();
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw.toLowerCase())) return true;
        }
        return false;
    }

    /** 把回答按字符切片成流（模拟逐字输出） */
    private Flux<String> splitToChunks(String text) {
        return Flux.create(sink -> {
            try {
                for (int i = 0; i < text.length(); i++) {
                    if (sink.isCancelled()) break;
                    // 一次发送 1-3 个字符，模拟 LLM 输出节奏
                    int len = Math.min(ThreadLocalRandom.current().nextInt(1, 4), text.length() - i);
                    String chunk = text.substring(i, i + len);
                    sink.next(chunk);
                    MockModeDetector.simulateTypingDelay();
                    i += len - 1;
                }
                sink.complete();
            } catch (Exception e) {
                sink.error(e);
            }
        });
    }
}
