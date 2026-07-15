package com.ekb.ai.service;

import com.ekb.ai.dto.DocumentDto;
import com.ekb.ai.feign.KnowledgeServiceClient;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.Result;
import com.ekb.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * 文档分类建议服务
 */
@Slf4j
@Service
public class ClassifyService {

    private final ChatClient chatClient;
    private final KnowledgeServiceClient knowledgeServiceClient;

    public ClassifyService(ChatClient chatClient, KnowledgeServiceClient knowledgeServiceClient) {
        this.chatClient = chatClient;
        this.knowledgeServiceClient = knowledgeServiceClient;
    }

    /**
     * 建议文档分类,返回单个分类名称
     */
    public String classify(Long docId) {
        DocumentDto doc = fetchDoc(docId);
        String prompt = "你是企业知识库分类助手,请阅读以下文档内容,给出一个最合适的分类名称(仅返回分类名称,不要多余解释)。\n\n"
                + "文档标题:" + (doc.getTitle() == null ? "未知" : doc.getTitle())
                + "\n文档内容:\n" + (doc.getContent() == null ? "" : doc.getContent());
        String content = chatClient.prompt().user(prompt).call().content();
        return content == null ? "未分类" : content.trim();
    }

    private DocumentDto fetchDoc(Long docId) {
        Result<DocumentDto> result = knowledgeServiceClient.getDocument(docId);
        if (result == null || !ResultCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "文档不存在:" + docId);
        }
        return result.getData();
    }
}
