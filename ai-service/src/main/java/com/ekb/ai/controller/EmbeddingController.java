package com.ekb.ai.controller;

import com.ekb.ai.dto.EmbeddingRequest;
import com.ekb.ai.service.EmbeddingService;
import com.ekb.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 向量化接口(内部接口:供 knowledge-service 调用)
 * 接收文档文本,切片 → 向量化 → 写入 ES,返回向量列表
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    /**
     * 文档向量化并入库
     */
    @PostMapping("/embedding")
    public Result<List<float[]>> embedding(@RequestBody EmbeddingRequest request) {
        log.info("收到向量化请求 docId={}, title={}", request.getDocId(), request.getTitle());
        List<float[]> vectors = embeddingService.processAndStore(
                request.getDocId(), request.getTitle(), request.getText());
        return Result.success(vectors);
    }
}
