package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 对话历史
 */
@Data
@TableName("kb_ai_chat_history")
public class AiChatHistory {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long workspaceId;
    private String sessionId;
    /** 角色:USER / ASSISTANT */
    private String role;
    private String content;
    private LocalDateTime createdAt;
}
