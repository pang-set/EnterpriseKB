package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知
 */
@Data
@TableName("kb_notice")
public class Notice {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String content;
    /** 是否已读(0未读 1已读) */
    private Integer isRead;
    private Long relatedId;
    private LocalDateTime createdAt;
}
