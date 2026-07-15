package com.ekb.ai.controller;

import com.ekb.ai.dto.DocChunk;
import com.ekb.ai.service.RecommendService;
import com.ekb.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 相似文档推荐控制器
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class RecommendController {

    private final RecommendService recommendService;

    /**
     * 向量近邻搜索推荐相似文档
     */
    @GetMapping("/recommend/{docId}")
    public Result<List<DocChunk>> recommend(@PathVariable Long docId,
                                            @RequestParam(defaultValue = "5") int topK) {
        return Result.success(recommendService.recommend(docId, topK));
    }
}
