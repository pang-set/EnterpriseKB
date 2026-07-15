package com.ekb.knowledge.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知 DTO
 */
@Data
public class NoticeDTO {

    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String content;
    private Integer isRead;
    private Long relatedId;
    private LocalDateTime createdAt;
}
