package com.ekb.auth.dto;

import lombok.Data;

/**
 * 登录响应
 */
@Data
public class LoginResponse {

    private String token;

    private UserInfoDTO userInfo;

    public LoginResponse(String token, UserInfoDTO userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }
}
