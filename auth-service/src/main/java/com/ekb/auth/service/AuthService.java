package com.ekb.auth.service;

import com.ekb.auth.dto.LoginRequest;
import com.ekb.auth.dto.LoginResponse;
import com.ekb.auth.dto.UserFormDTO;
import com.ekb.auth.dto.UserInfoDTO;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 登录
     *
     * @param request 登录请求
     * @param ip      客户端 IP
     * @return 登录响应
     */
    LoginResponse login(LoginRequest request, String ip);

    /**
     * 注册
     *
     * @param form 用户表单
     * @return 用户ID
     */
    Long register(UserFormDTO form);

    /**
     * 获取当前登录用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoDTO getLoginUser(Long userId);

    /**
     * 退出登录
     *
     * @param token Token
     */
    void logout(String token);
}
