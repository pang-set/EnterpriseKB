package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏(联合主键 user_id + doc_id)
 */
@Data
@TableName("kb_favorite")
public class Favorite {

    private Long userId;
    private Long docId;
    private LocalDateTime createdAt;
}
