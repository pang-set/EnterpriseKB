package com.ekb.knowledge.controller;

import com.ekb.common.result.Result;
import com.ekb.knowledge.entity.AiChatHistory;
import com.ekb.knowledge.service.ChatHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 对话历史 Controller
 * 路径与 ai-service Feign 对齐:
 *   POST /api/kb/chat/history?sessionId=xxx   body:{"role":"user","content":"..."}
 *   GET  /api/kb/chat/history/{sessionId}
 *   GET  /api/kb/chat/sessions
 */
@RestController
@RequestMapping("/api/kb/chat")
@RequiredArgsConstructor
public class ChatHistoryController {

    private final ChatHistoryService chatHistoryService;

    /** Feign 调用此接口保存对话记录 */
    @PostMapping("/history")
    public Result<Long> saveHistory(@RequestParam("sessionId") String sessionId,
                                    @RequestBody Map<String, String> body) {
        AiChatHistory h = new AiChatHistory();
        h.setSessionId(sessionId);
        h.setRole(body.getOrDefault("role", "user"));
        h.setContent(body.getOrDefault("content", ""));
        return Result.success(chatHistoryService.save(h));
    }

    /** 获取指定会话历史 */
    @GetMapping("/history/{sessionId}")
    public Result<List<AiChatHistory>> getHistory(@PathVariable String sessionId) {
        return Result.success(chatHistoryService.listBySession(sessionId));
    }

    /** 获取最近会话列表 */
    @GetMapping("/sessions")
    public Result<List<String>> getRecentSessions() {
        List<AiChatHistory> recent = chatHistoryService.listRecent(50);
        List<String> ids = recent.stream()
                .map(AiChatHistory::getSessionId)
                .distinct()
                .limit(20)
                .toList();
        return Result.success(ids);
    }
}
