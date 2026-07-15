package com.ekb.ai.controller;

import com.ekb.ai.dto.ChatMessage;
import com.ekb.ai.feign.KnowledgeServiceClient;
import com.ekb.ai.service.RagService;
import com.ekb.common.result.Result;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.List;

/**
 * 对话问答控制器(SSE 流式)
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class ChatController {

    private final RagService ragService;
    private final KnowledgeServiceClient knowledgeServiceClient;

    /**
     * 流式问答:SSE 返回 Flux<ServerSentEvent<String>>
     */
    @GetMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chat(@RequestParam String message,
                                              @RequestParam(required = false) String sessionId,
                                              @RequestParam(required = false) Long workspaceId) {
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = IdUtil.fastSimpleUUID();
        }
        final String sid = sessionId;
        log.info("RAG 问答 sessionId={}, workspaceId={}", sid, workspaceId);
        return ragService.chat(message, sid, workspaceId)
                .map(chunk -> ServerSentEvent.<String>builder().data(chunk).build())
                .concatWith(Flux.just(ServerSentEvent.<String>builder().event("done").data("[DONE]").build()));
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/chat/history/{sessionId}")
    public Result<List<ChatMessage>> history(@PathVariable String sessionId) {
        Result<List<ChatMessage>> result = knowledgeServiceClient.getChatHistory(sessionId);
        List<ChatMessage> history = (result == null || result.getData() == null)
                ? Collections.emptyList() : result.getData();
        return Result.success(history);
    }
}
