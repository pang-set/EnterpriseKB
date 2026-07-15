package com.ekb.auth.aspect;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ekb.auth.entity.OperationLog;
import com.ekb.auth.mapper.OperationLogMapper;
import com.ekb.common.security.UserContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

/**
 * 操作日志切面
 * 环绕通知记录操作日志到 sys_operation_log,异步执行
 */
@Slf4j
@Aspect
@Component
public class LogOperationAspect {

    private final OperationLogMapper operationLogMapper;

    public LogOperationAspect(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Around("@annotation(logOperation)")
    public Object around(ProceedingJoinPoint joinPoint, LogOperation logOperation) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable error = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            error = t;
            throw t;
        } finally {
            try {
                long costTime = System.currentTimeMillis() - startTime;
                String response = error == null ? (result == null ? "" : JSONUtil.toJsonStr(result))
                        : StrUtil.sub(error.getMessage(), 0, 2000);
                asyncSaveLog(joinPoint, logOperation, costTime, response);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    /**
     * 异步保存操作日志
     */
    @Async
    public void asyncSaveLog(ProceedingJoinPoint joinPoint, LogOperation logOperation,
                             long costTime, String response) {
        OperationLog logEntity = new OperationLog();
        logEntity.setModule(logOperation.module());
        logEntity.setBusinessType(logOperation.businessType());
        logEntity.setMethod(joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName());
        logEntity.setCostTime(costTime);
        logEntity.setResponse(StrUtil.sub(response, 0, 2000));
        logEntity.setCreateTime(LocalDateTime.now());

        // 请求参数(截断防止过长)
        try {
            String params = JSONUtil.toJsonStr(joinPoint.getArgs());
            logEntity.setRequestParam(StrUtil.sub(params, 0, 2000));
        } catch (Exception e) {
            logEntity.setRequestParam("");
        }

        // 用户ID
        Long userId = UserContextHolder.currentUserId();
        logEntity.setUserId(userId);

        // 请求信息
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            logEntity.setRequestUrl(request.getRequestURI());
            logEntity.setIp(getClientIp(request));
        }

        operationLogMapper.insert(logEntity);
    }

    /**
     * 获取客户端 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
