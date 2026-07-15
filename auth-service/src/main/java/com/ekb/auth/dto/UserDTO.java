package com.ekb.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户展示对象
 */
@Data
public class UserDTO {

    private Long id;

    private Long deptId;

    private String deptName;

    private String username;

    private String realName;

    private String email;

    private String phone;

    private String avatar;

    private Integer status;

    private LocalDateTime createdAt;

    /** 角色 ID 列表 */
    private List<Long> roleIds;

    /** 角色名称列表 */
    private List<String> roleNames;
}
