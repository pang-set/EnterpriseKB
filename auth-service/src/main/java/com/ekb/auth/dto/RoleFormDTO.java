package com.ekb.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 角色新增/修改表单
 */
@Data
public class RoleFormDTO {

    private Long id;

    @NotBlank(message = "角色名称不能为空")
    private String name;

    @NotBlank(message = "角色编码不能为空")
    private String code;

    private Integer dataScope;

    private Integer sort;

    private Integer status;

    /** 已分配菜单 ID 列表 */
    private List<Long> menuIds;
}
