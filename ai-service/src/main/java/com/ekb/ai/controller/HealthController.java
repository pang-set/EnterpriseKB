package com.ekb.ai.controller;

import com.ekb.ai.mock.MockModeDetector;
import com.ekb.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * AI 服务健康检查 + 模式探测
 * 供前端判断当前是否运行在模拟模式
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class HealthController {

    private final MockModeDetector mockModeDetector;

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("mockMode", mockModeDetector.isMockMode());
        data.put("message", mockModeDetector.isMockMode()
                ? "AI 服务运行在模拟模式 (未配置 DeepSeek API Key)"
                : "AI 服务运行在真实模式 (已配置 DeepSeek API Key)");
        return Result.success(data);
    }
}
