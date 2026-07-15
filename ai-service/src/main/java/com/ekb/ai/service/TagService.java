package com.ekb.ai.service;

import com.ekb.ai.dto.DocumentDto;
import com.ekb.ai.dto.TagResult;
import com.ekb.ai.feign.KnowledgeServiceClient;
import com.ekb.ai.prompt.TagPromptBuilder;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.Result;
import com.ekb.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 标签提取服务:用 BeanOutputConverter 结构化输出标签列表
 */
@Slf4j
@Service
public class TagService {

    private final ChatClient chatClient;
    private final KnowledgeServiceClient knowledgeServiceClient;

    public TagService(ChatClient chatClient, KnowledgeServiceClient knowledgeServiceClient) {
        this.chatClient = chatClient;
        this.knowledgeServiceClient = knowledgeServiceClient;
    }

    /**
     * 提取文档标签
     */
    public List<String> extractTags(Long docId) {
        DocumentDto doc = fetchDoc(docId);
        BeanOutputConverter<TagResult> converter = new BeanOutputConverter<>(TagResult.class);
        String prompt = TagPromptBuilder.build(doc.getTitle(), doc.getContent())
                + "\n\n请严格按照以下JSON格式输出:\n" + converter.getFormat();
        String content = chatClient.prompt().user(prompt).call().content();
        if (content == null || content.isBlank()) {
            return Collections.emptyList();
        }
        try {
            TagResult result = converter.convert(content);
            return result == null || result.getTags() == null ? Collections.emptyList() : result.getTags();
        } catch (Exception e) {
            log.warn("标签解析失败,原始输出: {}", content, e);
            return Collections.emptyList();
        }
    }

    private DocumentDto fetchDoc(Long docId) {
        Result<DocumentDto> result = knowledgeServiceClient.getDocument(docId);
        if (result == null || !ResultCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "文档不存在:" + docId);
        }
        return result.getData();
    }
}
