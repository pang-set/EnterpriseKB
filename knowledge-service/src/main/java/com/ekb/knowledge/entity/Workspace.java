package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识空间
 */
@Data
@TableName("kb_workspace")
public class Workspace {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    /** 可见性(1公开 2私有) */
    private Integer visibility;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
