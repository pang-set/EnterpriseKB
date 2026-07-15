package com.ekb.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 用户新增/修改表单
 */
@Data
public class UserFormDTO {

    private Long id;

    private Long deptId;

    @NotBlank(message = "用户名不能为空")
    private String username;

    private String realName;

    private String password;

    private String email;

    private String phone;

    private String avatar;

    private Integer status;

    /** 角色 ID 列表 */
    private List<Long> roleIds;
}
