package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分类(树形)
 */
@Data
@TableName("kb_category")
public class Category {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workspaceId;
    private Long parentId;
    private String name;
    private Integer sort;
    private LocalDateTime createdAt;
}
