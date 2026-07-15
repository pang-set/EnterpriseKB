package com.ekb.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色实体
 */
@Data
@TableName("sys_role")
public class Role {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String code;

    /** 数据范围(1全部 2本部门 3本部门及以下 4本人) */
    private Integer dataScope;

    private Integer sort;

    /** 状态(1正常 0停用) */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
