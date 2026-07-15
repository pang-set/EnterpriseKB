package com.ekb.ai.controller;

import com.ekb.ai.service.TagService;
import com.ekb.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 标签提取控制器
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    /**
     * 提取文档标签
     */
    @PostMapping("/tags/{docId}")
    public Result<List<String>> tags(@PathVariable Long docId) {
        return Result.success(tagService.extractTags(docId));
    }
}
