package com.ekb.common.security;

import com.ekb.common.constant.CommonConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 用户上下文过滤器
 * 从网关透传的请求头中解析用户信息,写入 ThreadLocal
 */
public class UserContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String userIdStr = request.getHeader(CommonConstants.HEADER_USER_ID);
            if (userIdStr != null && !userIdStr.isEmpty()) {
                UserContext ctx = UserContext.builder()
                        .userId(Long.valueOf(userIdStr))
                        .username(request.getHeader(CommonConstants.HEADER_USERNAME))
                        .realName(request.getHeader(CommonConstants.HEADER_REAL_NAME))
                        .perms(request.getHeader(CommonConstants.HEADER_PERMS))
                        .build();
                String deptIdStr = request.getHeader(CommonConstants.HEADER_DEPT_ID);
                if (deptIdStr != null && !deptIdStr.isEmpty()) {
                    ctx.setDeptId(Long.valueOf(deptIdStr));
                }
                UserContextHolder.set(ctx);
            }
            filterChain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();
        }
    }
}
