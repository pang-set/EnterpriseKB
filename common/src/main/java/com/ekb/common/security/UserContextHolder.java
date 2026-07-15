package com.ekb.common.security;

/**
 * 用户上下文持有者(基于 ThreadLocal)
 * 网关校验 JWT 后将用户信息通过 HTTP 头透传,下游服务解析后写入 ThreadLocal
 */
public final class UserContextHolder {

    private static final ThreadLocal<UserContext> CONTEXT = new ThreadLocal<>();

    private UserContextHolder() {}

    public static void set(UserContext ctx) {
        CONTEXT.set(ctx);
    }

    public static UserContext get() {
        return CONTEXT.get();
    }

    public static UserContext require() {
        UserContext ctx = CONTEXT.get();
        if (ctx == null) {
            throw new IllegalStateException("用户上下文未初始化,请检查是否经过网关鉴权");
        }
        return ctx;
    }

    public static Long currentUserId() {
        UserContext ctx = get();
        return ctx == null ? null : ctx.getUserId();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
