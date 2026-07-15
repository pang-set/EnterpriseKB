package com.ekb.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门实体(树形)
 */
@Data
@TableName("sys_dept")
public class Dept {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;

    /** 祖级列表 */
    private String ancestors;

    private String name;

    private Integer sort;

    private String leader;

    /** 状态(1正常 0停用) */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
