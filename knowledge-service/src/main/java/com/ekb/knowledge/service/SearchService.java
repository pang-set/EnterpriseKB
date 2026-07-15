package com.ekb.knowledge.service;

import com.ekb.common.result.PageResult;
import com.ekb.knowledge.dto.SearchRequest;
import com.ekb.knowledge.dto.SearchResultDTO;

/**
 * 全文检索服务
 */
public interface SearchService {

    /**
     * 关键词全文检索,支持高亮、分页
     */
    PageResult<SearchResultDTO> search(SearchRequest req) throws Exception;
}
