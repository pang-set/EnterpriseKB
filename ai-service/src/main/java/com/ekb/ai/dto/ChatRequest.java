package com.ekb.ai.dto;

import lombok.Data;

/**
 * 对话请求
 */
@Data
public class ChatRequest {

    /** 用户问题 */
    private String message;
    /** 会话ID */
    private String sessionId;
    /** 工作空间ID */
    private Long workspaceId;
}
