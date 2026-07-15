package com.ekb.auth.dto;

import lombok.Data;

/**
 * 菜单展示对象
 */
@Data
public class MenuDTO {

    private Long id;

    private Long parentId;

    private String name;

    private String path;

    private String component;

    private String perms;

    /** 菜单类型(0目录 1菜单 2按钮) */
    private Integer type;

    private String icon;

    private Integer sort;

    private Integer visible;

    private Integer status;
}
