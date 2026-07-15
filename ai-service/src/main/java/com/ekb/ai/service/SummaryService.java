package com.ekb.ai.service;

import com.ekb.ai.dto.DocumentDto;
import com.ekb.ai.feign.KnowledgeServiceClient;
import com.ekb.ai.prompt.SummaryPromptBuilder;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.Result;
import com.ekb.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 文档摘要服务:调 ChatClient 流式生成摘要
 */
@Slf4j
@Service
public class SummaryService {

    private final ChatClient chatClient;
    private final KnowledgeServiceClient knowledgeServiceClient;

    public SummaryService(ChatClient chatClient, KnowledgeServiceClient knowledgeServiceClient) {
        this.chatClient = chatClient;
        this.knowledgeServiceClient = knowledgeServiceClient;
    }

    /**
     * 流式生成文档摘要
     */
    public Flux<String> summarize(Long docId) {
        DocumentDto doc = fetchDoc(docId);
        String prompt = SummaryPromptBuilder.build(doc.getTitle(), doc.getContent());
        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content()
                .onErrorResume(e -> {
                    log.error("摘要生成失败", e);
                    return Flux.just("[摘要生成失败,请稍后重试]");
                });
    }

    private DocumentDto fetchDoc(Long docId) {
        Result<DocumentDto> result = knowledgeServiceClient.getDocument(docId);
        if (result == null || !ResultCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "文档不存在:" + docId);
        }
        return result.getData();
    }
}
