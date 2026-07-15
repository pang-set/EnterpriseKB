package com.ekb.auth.dto;

import lombok.Data;

/**
 * 角色展示对象
 */
@Data
public class RoleDTO {

    private Long id;

    private String name;

    private String code;

    /** 数据范围(1全部 2本部门 3本部门及以下 4本人) */
    private Integer dataScope;

    private Integer sort;

    private Integer status;
}
