package com.ekb.ai.feign;

import com.ekb.ai.dto.ChatMessage;
import com.ekb.ai.dto.DocumentDto;
import com.ekb.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 调用 knowledge-service 的 Feign 客户端
 */
@FeignClient(name = "knowledge-service", path = "/api/kb")
public interface KnowledgeServiceClient {

    /**
     * 获取文档内容
     */
    @GetMapping("/documents/{id}")
    Result<DocumentDto> getDocument(@PathVariable("id") Long id);

    /**
     * 保存对话历史
     */
    @PostMapping("/chat/history")
    Result<Void> saveChatHistory(@RequestParam("sessionId") String sessionId,
                                 @RequestBody ChatMessage message);

    /**
     * 获取对话历史
     */
    @GetMapping("/chat/history/{sessionId}")
    Result<List<ChatMessage>> getChatHistory(@PathVariable("sessionId") String sessionId);
}
