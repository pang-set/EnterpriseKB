package com.ekb.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对话消息(用于历史记录)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    /** 角色:user / assistant */
    private String role;
    /** 内容 */
    private String content;
}
