package com.ekb.ai.controller;

import com.ekb.ai.service.ClassifyService;
import com.ekb.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文档分类控制器
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class ClassifyController {

    private final ClassifyService classifyService;

    /**
     * 建议文档分类
     */
    @PostMapping("/classify/{docId}")
    public Result<String> classify(@PathVariable Long docId) {
        return Result.success(classifyService.classify(docId));
    }
}
