package com.ekb.knowledge.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档向量服务:负责向 ES 索引(kb_doc_vector / kb_doc_search)写入数据与检索
 * 实际向量化通过调用 ai-service 完成,本服务只负责存取
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocVectorService {

    /** 文档片段+向量 索引 */
    public static final String INDEX_VECTOR = "kb_doc_vector";
    /** 文档全文检索 索引 */
    public static final String INDEX_SEARCH = "kb_doc_search";

    private final ElasticsearchClient esClient;

    /**
     * 启动时确保索引存在
     */
    @PostConstruct
    public void initIndices() {
        try {
            ensureSearchIndex();
            ensureVectorIndex();
        } catch (Exception e) {
            log.warn("初始化 ES 索引失败(可忽略,后续写入时会重试): {}", e.getMessage());
        }
    }

    /** 确保 kb_doc_search 索引存在,使用 ik 分词 */
    public void ensureSearchIndex() throws IOException {
        boolean exists = esClient.indices().exists(ExistsRequest.of(e -> e.index(INDEX_SEARCH))).value();
        if (exists) {
            return;
        }
        Map<String, Property> properties = new HashMap<>();
        properties.put("docId", Property.of(p -> p.long_(l -> l)));
        properties.put("workspaceId", Property.of(p -> p.long_(l -> l)));
        properties.put("title", Property.of(p -> p.text(t -> t.analyzer("ik_max_word").searchAnalyzer("ik_smart"))));
        properties.put("content", Property.of(p -> p.text(t -> t.analyzer("ik_max_word").searchAnalyzer("ik_smart"))));
        properties.put("summary", Property.of(p -> p.text(t -> t.analyzer("ik_max_word").searchAnalyzer("ik_smart"))));
        properties.put("categoryId", Property.of(p -> p.long_(l -> l)));
        properties.put("categoryName", Property.of(p -> p.keyword(k -> k)));
        properties.put("authorId", Property.of(p -> p.long_(l -> l)));
        properties.put("authorName", Property.of(p -> p.keyword(k -> k)));
        properties.put("viewCount", Property.of(p -> p.integer(i -> i)));
        properties.put("likeCount", Property.of(p -> p.integer(i -> i)));
        properties.put("status", Property.of(p -> p.integer(i -> i)));
        properties.put("fileType", Property.of(p -> p.keyword(k -> k)));
        properties.put("createdAt", Property.of(p -> p.long_(l -> l)));

        CreateIndexRequest request = CreateIndexRequest.of(c -> c
                .index(INDEX_SEARCH)
                .mappings(TypeMapping.of(m -> m.properties(properties))));
        CreateIndexResponse resp = esClient.indices().create(request);
        log.info("创建 ES 索引 {} 完成, acknowledged={}", INDEX_SEARCH, resp.acknowledged());
    }

    /** 确保 kb_doc_vector 索引存在 */
    public void ensureVectorIndex() throws IOException {
        boolean exists = esClient.indices().exists(ExistsRequest.of(e -> e.index(INDEX_VECTOR))).value();
        if (exists) {
            return;
        }
        Map<String, Property> properties = new HashMap<>();
        properties.put("docId", Property.of(p -> p.long_(l -> l)));
        properties.put("workspaceId", Property.of(p -> p.long_(l -> l)));
        properties.put("chunkId", Property.of(p -> p.integer(i -> i)));
        properties.put("content", Property.of(p -> p.text(t -> t.analyzer("ik_max_word").searchAnalyzer("ik_smart"))));
        // ES 8.x dense_vector 维度,使用 float 元素
        properties.put("vector", Property.of(p -> p.denseVector(v -> v.dims(768).index(true).similarity("cosine"))));

        CreateIndexRequest request = CreateIndexRequest.of(c -> c
                .index(INDEX_VECTOR)
                .mappings(TypeMapping.of(m -> m.properties(properties))));
        CreateIndexResponse resp = esClient.indices().create(request);
        log.info("创建 ES 索引 {} 完成, acknowledged={}", INDEX_VECTOR, resp.acknowledged());
    }

    /**
     * 写入或更新 kb_doc_search 索引(整篇文档)
     */
    public void indexSearchDoc(EsDocument doc) throws IOException {
        esClient.index(i -> i.index(INDEX_SEARCH).id(String.valueOf(doc.getDocId())).document(doc));
    }

    /**
     * 批量写入文档分段及向量到 kb_doc_vector 索引
     *
     * @param docId     文档 ID
     * @param workspaceId 空间 ID
     * @param chunks    分段文本列表
     * @param vectors   对应分段向量(顺序与 chunks 对齐)
     */
    public void bulkIndexVectors(Long docId, Long workspaceId, List<String> chunks, List<List<Float>> vectors) throws IOException {
        if (chunks == null || vectors == null || chunks.isEmpty()) {
            return;
        }
        List<String> idsToDelete = new ArrayList<>();
        // 先按 docId 删除旧的片段
        try {
            SearchResponse<Void> sr = esClient.search(s -> s.index(INDEX_VECTOR)
                    .query(q -> q.term(t -> t.field("docId").value(docId)))
                    .size(5000), Void.class);
            for (Hit<Void> hit : sr.hits().hits()) {
                idsToDelete.add(hit.id());
            }
            if (!idsToDelete.isEmpty()) {
                for (String id : idsToDelete) {
                    esClient.delete(d -> d.index(INDEX_VECTOR).id(id));
                }
            }
        } catch (Exception e) {
            log.warn("删除旧片段失败,将直接写入新片段: {}", e.getMessage());
        }

        // 批量写入新片段
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            List<Float> vec = i < vectors.size() ? vectors.get(i) : null;
            Map<String, Object> doc = new HashMap<>();
            doc.put("docId", docId);
            doc.put("workspaceId", workspaceId);
            doc.put("chunkId", i);
            doc.put("content", chunk);
            if (vec != null) {
                doc.put("vector", vec);
            }
            final int chunkIdx = i;
            try {
                esClient.index(idx -> idx.index(INDEX_VECTOR)
                        .id(docId + "_" + chunkIdx)
                        .document(doc));
            } catch (Exception e) {
                log.error("写入向量片段失败 docId={} chunk={}", docId, chunkIdx, e);
            }
        }
        log.info("文档 {} 共写入 {} 个向量片段", docId, chunks.size());
    }

    /**
     * 删除 ES 中指定文档的索引数据
     */
    public void deleteDoc(Long docId) {
        try {
            esClient.delete(d -> d.index(INDEX_SEARCH).id(String.valueOf(docId)));
        } catch (Exception e) {
            log.warn("删除 search 索引失败 docId={}: {}", docId, e.getMessage());
        }
        try {
            SearchResponse<Void> sr = esClient.search(s -> s.index(INDEX_VECTOR)
                    .query(q -> q.term(t -> t.field("docId").value(docId)))
                    .size(5000), Void.class);
            for (Hit<Void> hit : sr.hits().hits()) {
                esClient.delete(d -> d.index(INDEX_VECTOR).id(hit.id()));
            }
        } catch (Exception e) {
            log.warn("删除 vector 索引失败 docId={}: {}", docId, e.getMessage());
        }
    }

    /**
     * 通过向量检索相似片段(返回匹配的 docId 列表及得分)
     */
    public List<Map<String, Object>> searchByVector(List<Float> vector, int topK) {
        List<Map<String, Object>> results = new ArrayList<>();
        try {
            SearchResponse<Void> resp = esClient.search(s -> s
                    .index(INDEX_VECTOR)
                    .size(topK)
                    .query(q -> q.knn(k -> k
                            .field("vector")
                            .queryVector(vector)
                            .numCandidates(Long.valueOf(topK * 5)))), Void.class);
            for (Hit<Void> hit : resp.hits().hits()) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", hit.id());
                item.put("score", hit.score());
                results.add(item);
            }
        } catch (Exception e) {
            log.error("向量检索失败", e);
        }
        return results;
    }

    /**
     * 全文检索(用于 SearchService 调用),返回命中文档原始字段与高亮
     */
    public SearchResponse<Map> search(SearchRequestBuilder builder) throws IOException {
        return esClient.search(builder.build(), Map.class);
    }

    /**
     * 检索请求构建器,简化调用
     */
    public static class SearchRequestBuilder {
        private final co.elastic.clients.elasticsearch.core.SearchRequest.Builder builder =
                new co.elastic.clients.elasticsearch.core.SearchRequest.Builder().index(INDEX_SEARCH);

        public SearchRequestBuilder query(co.elastic.clients.elasticsearch._types.query_dsl.Query query) {
            builder.query(query);
            return this;
        }

        public SearchRequestBuilder from(int from) {
            builder.from(from);
            return this;
        }

        public SearchRequestBuilder size(int size) {
            builder.size(size);
            return this;
        }

        public SearchRequestBuilder highlight(String... fields) {
            for (String f : fields) {
                builder.highlight(h -> h.fields(f, hl -> hl
                        .preTags("<em>")
                        .postTags("</em>")
                        .fragmentSize(200)
                        .numberOfFragments(2)));
            }
            return this;
        }

        public co.elastic.clients.elasticsearch.core.SearchRequest build() {
            return builder.build();
        }
    }
}
