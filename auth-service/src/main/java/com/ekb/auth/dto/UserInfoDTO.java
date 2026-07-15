package com.ekb.auth.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户信息(登录后返回)
 */
@Data
public class UserInfoDTO {

    private Long userId;

    private String username;

    private String realName;

    private Long deptId;

    /** 角色编码列表 */
    private List<String> roles;

    /** 权限标识列表 */
    private List<String> perms;
}
