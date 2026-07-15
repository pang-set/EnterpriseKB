package com.ekb.knowledge.controller;

import com.ekb.common.result.PageResult;
import com.ekb.common.result.Result;
import com.ekb.knowledge.dto.SearchRequest;
import com.ekb.knowledge.dto.SearchResultDTO;
import com.ekb.knowledge.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 检索 Controller
 */
@RestController
@RequestMapping("/api/kb/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public Result<PageResult<SearchResultDTO>> search(@RequestParam String keyword,
                                                      @RequestParam(required = false) Long workspaceId,
                                                      @RequestParam(required = false) Long categoryId,
                                                      @RequestParam(defaultValue = "1") int pageNum,
                                                      @RequestParam(defaultValue = "10") int pageSize) throws Exception {
        SearchRequest req = new SearchRequest();
        req.setKeyword(keyword);
        req.setWorkspaceId(workspaceId);
        req.setCategoryId(categoryId);
        req.setPageNum(pageNum);
        req.setPageSize(pageSize);
        return Result.success(searchService.search(req));
    }
}
