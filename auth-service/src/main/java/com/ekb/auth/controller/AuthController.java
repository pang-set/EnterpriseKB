package com.ekb.auth.controller;

import com.ekb.auth.dto.LoginRequest;
import com.ekb.auth.dto.LoginResponse;
import com.ekb.auth.dto.UserFormDTO;
import com.ekb.auth.dto.UserInfoDTO;
import com.ekb.auth.service.AuthService;
import com.ekb.common.constant.CommonConstants;
import com.ekb.common.result.Result;
import com.ekb.common.security.UserContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest req) {
        String ip = getClientIp(req);
        LoginResponse response = authService.login(request, ip);
        return Result.success(response);
    }

    /**
     * 注册
     */
    @PostMapping("/register")
    public Result<Long> register(@Valid @RequestBody UserFormDTO form) {
        Long userId = authService.register(form);
        return Result.success(userId);
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoDTO> info() {
        Long userId = UserContextHolder.currentUserId();
        UserInfoDTO info = authService.getLoginUser(userId);
        return Result.success(info);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String auth = request.getHeader(CommonConstants.HEADER_AUTH);
        String token = auth != null && auth.startsWith(CommonConstants.TOKEN_PREFIX)
                ? auth.substring(CommonConstants.TOKEN_PREFIX.length()) : "";
        authService.logout(token);
        return Result.success();
    }

    /**
     * 获取客户端 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
