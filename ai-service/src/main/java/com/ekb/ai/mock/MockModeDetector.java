package com.ekb.ai.mock;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ThreadLocalRandom;

/**
 * AI 模拟模式 - 状态探测
 * 当 DEEPSEEK_API_KEY 未配置或为默认值时,自动启用模拟模式
 * 模拟模式无需 DeepSeek / Ollama / Elasticsearch 即可演示 RAG 全流程
 */
@Slf4j
@Configuration
public class MockModeDetector {

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    private boolean mockMode;

    @PostConstruct
    public void detect() {
        boolean isDefaultKey = apiKey == null
                || apiKey.isBlank()
                || apiKey.equals("sk-xxx")
                || apiKey.length() < 20;
        this.mockMode = isDefaultKey;
        if (mockMode) {
            log.warn("=========================================================");
            log.warn("  [AI Mock] 模拟模式已启用");
            log.warn("  原因: DeepSeek API Key 未配置或无效");
            log.warn("  影响: 问答/Embedding/向量检索使用本地模拟实现");
            log.warn("  启用真实模式: 设置环境变量 DEEPSEEK_API_KEY=<你的密钥>");
            log.warn("=========================================================");
        } else {
            log.info("[AI] 真实模式已启用 (DeepSeek API Key 已配置)");
        }
    }

    public boolean isMockMode() {
        return mockMode;
    }

    /** 延时函数:模拟流式输出 */
    public static void simulateTypingDelay() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(15, 60));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
