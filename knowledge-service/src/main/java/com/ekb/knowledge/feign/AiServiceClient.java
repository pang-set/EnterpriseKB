package com.ekb.knowledge.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * AI 服务 Feign 客户端
 * url 通过服务名 ai-service 进行路由
 */
@FeignClient(name = "ai-service", contextId = "aiServiceClient")
public interface AiServiceClient {

    /**
     * 文本向量化(返回 List<Float>)
     */
    @PostMapping("/api/ai/embedding")
    List<Float> embedding(@RequestParam("text") String text);

    /**
     * 批量向量化
     */
    @PostMapping("/api/ai/embedding/batch")
    List<List<Float>> embeddingBatch(@RequestParam("texts") List<String> texts);

    /**
     * 生成摘要
     */
    @PostMapping("/api/ai/summary")
    String summary(@RequestParam("text") String text);

    /**
     * 提取标签
     */
    @PostMapping("/api/ai/tags")
    List<String> tags(@RequestParam("text") String text);

    /**
     * AI 问答
     */
    @PostMapping("/api/ai/chat")
    Map<String, Object> chat(@RequestParam("question") String question,
                             @RequestParam(value = "sessionId", required = false) String sessionId,
                             @RequestParam(value = "workspaceId", required = false) Long workspaceId);
}
