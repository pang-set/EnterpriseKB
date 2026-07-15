package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档
 */
@Data
@TableName("kb_document")
public class Document {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workspaceId;
    private Long categoryId;
    private String title;
    private String content;
    private String summary;
    /** MinIO 原文路径 */
    private String filePath;
    private String fileType;
    /** 状态(0草稿 1已发布) */
    private Integer status;
    private Long authorId;
    private Integer viewCount;
    private Integer likeCount;
    private Integer version;
    /** 向量化状态(0未处理 1处理中 2完成 3失败) */
    private Integer vectorStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
