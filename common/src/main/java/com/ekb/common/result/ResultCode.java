package com.ekb.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    UNAUTHORIZED(401, "未认证或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    PARAM_ERROR(400, "参数校验失败"),
    TOKEN_INVALID(40101, "Token 无效"),
    TOKEN_EXPIRED(40102, "Token 已过期"),
    ACCOUNT_LOCKED(40103, "账号已锁定"),
    USER_NOT_EXIST(40104, "用户不存在"),
    PASSWORD_ERROR(40105, "密码错误"),
    DATA_EXISTS(40106, "数据已存在"),
    AI_CALL_ERROR(50301, "AI 服务调用失败"),
    AI_RATE_LIMIT(50302, "AI 服务限流,请稍后再试");

    private final Integer code;
    private final String message;
}
