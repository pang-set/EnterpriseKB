package com.ekb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ekb.common.security.UserContextHolder;
import com.ekb.knowledge.entity.AiChatHistory;
import com.ekb.knowledge.mapper.AiChatHistoryMapper;
import com.ekb.knowledge.service.ChatHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatHistoryServiceImpl implements ChatHistoryService {

    private final AiChatHistoryMapper mapper;

    @Override
    public Long save(AiChatHistory history) {
        try {
            if (history.getUserId() == null) {
                history.setUserId(UserContextHolder.currentUserId());
            }
            if (history.getCreatedAt() == null) {
                history.setCreatedAt(LocalDateTime.now());
            }
            mapper.insert(history);
            return history.getId();
        } catch (Exception e) {
            log.warn("保存对话历史失败(表可能未创建): {}", e.getMessage());
            return -1L;
        }
    }

    @Override
    public List<AiChatHistory> listBySession(String sessionId) {
        try {
            return mapper.selectList(
                    new LambdaQueryWrapper<AiChatHistory>()
                            .eq(AiChatHistory::getSessionId, sessionId)
                            .eq(AiChatHistory::getUserId, UserContextHolder.currentUserId())
                            .orderByAsc(AiChatHistory::getCreatedAt));
        } catch (Exception e) {
            log.warn("查询对话历史失败(表可能未创建): {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public List<AiChatHistory> listRecent(int limit) {
        try {
            return mapper.selectList(
                    new LambdaQueryWrapper<AiChatHistory>()
                            .eq(AiChatHistory::getUserId, UserContextHolder.currentUserId())
                            .orderByDesc(AiChatHistory::getCreatedAt)
                            .last("LIMIT " + Math.max(1, limit)));
        } catch (Exception e) {
            log.warn("查询最近会话失败(表可能未创建): {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
