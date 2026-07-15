package com.ekb.knowledge.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.ekb.common.result.PageResult;
import com.ekb.knowledge.dto.SearchRequest;
import com.ekb.knowledge.dto.SearchResultDTO;
import com.ekb.knowledge.es.DocVectorService;
import com.ekb.knowledge.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基于 Elasticsearch 的全文检索实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final DocVectorService docVectorService;

    @Override
    public PageResult<SearchResultDTO> search(SearchRequest req) throws Exception {
        if (!StringUtils.hasText(req.getKeyword())) {
            return PageResult.of(0L, new ArrayList<>());
        }

        // 构建 bool 查询:title / content / summary 三字段匹配 + 可选过滤
        BoolQuery.Builder boolBuilder = new BoolQuery.Builder()
                .should(MatchQuery.of(m -> m.field("title").query(req.getKeyword()))._toQuery())
                .should(MatchQuery.of(m -> m.field("content").query(req.getKeyword()))._toQuery())
                .should(MatchQuery.of(m -> m.field("summary").query(req.getKeyword()))._toQuery())
                .minimumShouldMatch("1");

        if (req.getWorkspaceId() != null) {
            boolBuilder.filter(TermQuery.of(t -> t.field("workspaceId").value(req.getWorkspaceId()))._toQuery());
        }
        if (req.getCategoryId() != null) {
            boolBuilder.filter(TermQuery.of(t -> t.field("categoryId").value(req.getCategoryId()))._toQuery());
        }
        // 仅检索已发布文档
        boolBuilder.filter(TermQuery.of(t -> t.field("status").value(1))._toQuery());

        Query query = boolBuilder.build()._toQuery();

        int from = (req.getPageNum() - 1) * req.getPageSize();
        int size = req.getPageSize();

        DocVectorService.SearchRequestBuilder b = new DocVectorService.SearchRequestBuilder()
                .query(query)
                .from(from)
                .size(size)
                .highlight("title", "content");

        SearchResponse<Map> resp = docVectorService.search(b);
        long total = resp.hits().total() == null ? 0 : resp.hits().total().value();
        List<SearchResultDTO> records = new ArrayList<>();
        for (Hit<Map> hit : resp.hits().hits()) {
            Map<String, Object> src = hit.source();
            if (src == null) {
                continue;
            }
            SearchResultDTO dto = new SearchResultDTO();
            dto.setDocId(toLong(src.get("docId")));
            dto.setWorkspaceId(toLong(src.get("workspaceId")));
            dto.setTitle((String) src.get("title"));
            dto.setCategoryName((String) src.get("categoryName"));
            dto.setAuthorName((String) src.get("authorName"));
            dto.setViewCount(toInt(src.get("viewCount")));
            dto.setScore(hit.score() == null ? 0f : hit.score().floatValue());
            // 高亮片段
            if (hit.highlight() != null) {
                if (hit.highlight().get("title") != null && !hit.highlight().get("title").isEmpty()) {
                    dto.setTitleHighlight(hit.highlight().get("title").get(0));
                }
                if (hit.highlight().get("content") != null && !hit.highlight().get("content").isEmpty()) {
                    dto.setContentHighlight(String.join("...", hit.highlight().get("content")));
                }
            }
            records.add(dto);
        }
        return PageResult.of(total, records);
    }

    private Long toLong(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.longValue();
        try { return Long.valueOf(o.toString()); } catch (Exception e) { return null; }
    }

    private Integer toInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.intValue();
        try { return Integer.valueOf(o.toString()); } catch (Exception e) { return 0; }
    }
}
