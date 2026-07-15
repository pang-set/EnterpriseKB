package com.ekb.knowledge.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档展示 DTO
 */
@Data
public class DocumentDTO {

    private Long id;
    private Long workspaceId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String content;
    private String summary;
    private String filePath;
    private String fileType;
    private Integer status;
    private Long authorId;
    private String authorName;
    private Integer viewCount;
    private Integer likeCount;
    private Integer version;
    private Integer vectorStatus;
    /** 当前用户是否收藏 */
    private Boolean favorited;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
