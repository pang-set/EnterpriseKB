package com.ekb.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜单实体(树形)
 */
@Data
@TableName("sys_menu")
public class Menu {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;

    private String name;

    private String path;

    private String component;

    /** 权限标识 */
    private String perms;

    /** 菜单类型(0目录 1菜单 2按钮) */
    private Integer type;

    private String icon;

    private Integer sort;

    /** 是否可见(1是 0否) */
    private Integer visible;

    /** 状态(1正常 0停用) */
    private Integer status;

    private LocalDateTime createdAt;
}
