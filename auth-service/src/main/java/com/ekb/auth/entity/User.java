package com.ekb.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("sys_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long deptId;

    private String username;

    private String realName;

    private String password;

    private String email;

    private String phone;

    private String avatar;

    /** 状态(1正常 0停用) */
    private Integer status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
