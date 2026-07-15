package com.ekb.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import com.ekb.auth.dto.LoginRequest;
import com.ekb.auth.dto.LoginResponse;
import com.ekb.auth.dto.UserFormDTO;
import com.ekb.auth.dto.UserInfoDTO;
import com.ekb.auth.entity.LoginLog;
import com.ekb.auth.entity.User;
import com.ekb.auth.mapper.LoginLogMapper;
import com.ekb.auth.mapper.UserMapper;
import com.ekb.auth.service.AuthService;
import com.ekb.auth.service.MenuService;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.ResultCode;
import com.ekb.common.security.JwtUtil;
import com.ekb.common.security.UserContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 认证服务实现
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final LoginLogMapper loginLogMapper;
    private final MenuService menuService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserMapper userMapper, LoginLogMapper loginLogMapper,
                          MenuService menuService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.loginLogMapper = loginLogMapper;
        this.menuService = menuService;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponse login(LoginRequest request, String ip) {
        // 查询用户
        User user = userMapper.selectByUsername(request.getUsername());
        String msg;
        if (user == null) {
            msg = "用户不存在";
            recordLoginLog(null, request.getUsername(), ip, 0, msg);
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        // 校验状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            msg = "账号已停用";
            recordLoginLog(user.getId(), request.getUsername(), ip, 0, msg);
            throw new BizException(ResultCode.ACCOUNT_LOCKED);
        }
        // 校验密码(BCrypt)
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            msg = "密码错误";
            recordLoginLog(user.getId(), request.getUsername(), ip, 0, msg);
            throw new BizException(ResultCode.PASSWORD_ERROR);
        }
        // 生成 JWT
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRealName(), user.getDeptId());
        // 记录登录日志
        recordLoginLog(user.getId(), user.getUsername(), ip, 1, "登录成功");
        // 查询用户信息
        UserInfoDTO userInfo = getLoginUser(user.getId());
        return new LoginResponse(token, userInfo);
    }

    @Override
    public Long register(UserFormDTO form) {
        // 校验用户名唯一
        User exist = userMapper.selectByUsername(form.getUsername());
        if (exist != null) {
            throw new BizException(ResultCode.DATA_EXISTS);
        }
        User user = new User();
        BeanUtils.copyProperties(form, user);
        // 密码加密(BCrypt)
        if (StrUtil.isBlank(form.getPassword())) {
            throw new BizException("密码不能为空");
        }
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setStatus(1);
        userMapper.insert(user);
        return user.getId();
    }

    @Override
    public UserInfoDTO getLoginUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_EXIST);
        }
        UserInfoDTO info = new UserInfoDTO();
        info.setUserId(user.getId());
        info.setUsername(user.getUsername());
        info.setRealName(user.getRealName());
        info.setDeptId(user.getDeptId());
        // 查询角色编码
        List<String> roleCodes = userMapper.selectUserRoleCodes(userId);
        info.setRoles(roleCodes);
        // 查询权限标识
        List<String> perms = menuService.getPermsByUserId(userId);
        info.setPerms(perms);
        return info;
    }

    @Override
    public void logout(String token) {
        // 退出登录(网关层面已校验,此处可扩展为 Redis 黑名单)
        log.info("用户退出登录: userId={}", UserContextHolder.currentUserId());
    }

    /**
     * 记录登录日志
     */
    private void recordLoginLog(Long userId, String username, String ip, int status, String msg) {
        LoginLog loginLog = new LoginLog();
        loginLog.setUserId(userId);
        loginLog.setUsername(username);
        loginLog.setIp(ip);
        loginLog.setStatus(status);
        loginLog.setMsg(msg);
        loginLog.setLoginTime(LocalDateTime.now());
        loginLogMapper.insert(loginLog);
    }
}
