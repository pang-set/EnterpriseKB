package com.ekb.knowledge.service;

import com.ekb.knowledge.entity.AiChatHistory;

import java.util.List;

/**
 * AI 对话历史服务
 */
public interface ChatHistoryService {

    /** 保存一条历史 */
    Long save(AiChatHistory history);

    /** 查询某个会话历史 */
    List<AiChatHistory> listBySession(String sessionId);

    /** 查询当前用户最近会话 */
    List<AiChatHistory> listRecent(int limit);
}
