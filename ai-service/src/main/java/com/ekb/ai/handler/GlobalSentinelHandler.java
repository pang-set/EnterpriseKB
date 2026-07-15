package com.ekb.ai.handler;

import com.alibaba.csp.sentinel.adapter.spring.webmvc_v6x.callback.BlockExceptionHandler;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeException;
import com.alibaba.csp.sentinel.slots.block.flow.FlowException;
import com.ekb.common.result.Result;
import com.ekb.common.result.ResultCode;
import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Sentinel 限流降级全局处理器
 * AI 接口(/api/ai/**)被限流时返回友好提示
 */
@Slf4j
@Component
public class GlobalSentinelHandler implements BlockExceptionHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       String resourceName, BlockException e) throws Exception {
        String uri = request.getRequestURI();
        Result<Void> result;
        if (e instanceof FlowException) {
            log.warn("AI 接口被限流: uri={}, resource={}", uri, resourceName);
            result = Result.error(ResultCode.AI_RATE_LIMIT.getCode(), "当前访问量过大,请稍后再试");
        } else if (e instanceof DegradeException) {
            log.warn("AI 接口被降级: uri={}, resource={}", uri, resourceName);
            result = Result.error(ResultCode.AI_CALL_ERROR.getCode(), "AI 服务暂时不可用,已降级处理");
        } else {
            log.warn("AI 接口被拦截: uri={}, resource={}, type={}", uri, resourceName, e.getClass().getSimpleName());
            result = Result.error(ResultCode.AI_RATE_LIMIT.getCode(), "请求被拦截,请稍后再试");
        }
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(JSONUtil.toJsonStr(result));
    }
}
