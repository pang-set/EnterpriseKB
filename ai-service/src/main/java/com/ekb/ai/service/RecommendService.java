package com.ekb.ai.service;

import com.ekb.ai.dto.DocChunk;
import com.ekb.ai.dto.DocumentDto;
import com.ekb.ai.feign.KnowledgeServiceClient;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.Result;
import com.ekb.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 文档推荐服务:向量近邻搜索推荐相似文档
 */
@Slf4j
@Service
public class RecommendService {

    private final VectorStore vectorStore;
    private final KnowledgeServiceClient knowledgeServiceClient;

    public RecommendService(@Autowired(required = false) VectorStore vectorStore, KnowledgeServiceClient knowledgeServiceClient) {
        this.vectorStore = vectorStore;
        this.knowledgeServiceClient = knowledgeServiceClient;
    }

    /**
     * 基于文档内容向量近邻搜索,推荐相似文档片段
     *
     * @param docId 文档ID
     * @param topK  返回数量
     */
    public List<DocChunk> recommend(Long docId, int topK) {
        DocumentDto doc = fetchDoc(docId);
        // 用标题 + 内容前缀作为查询文本
        String content = doc.getContent() == null ? "" : doc.getContent();
        String prefix = content.length() > 200 ? content.substring(0, 200) : content;
        String query = (doc.getTitle() == null ? "" : doc.getTitle()) + " " + prefix;

        try {
            List<Document> docs = vectorStore.similaritySearch(
                    SearchRequest.builder().query(query).topK(topK + 1).build());
            if (docs == null || docs.isEmpty()) {
                return Collections.emptyList();
            }
            List<DocChunk> chunks = new ArrayList<>();
            for (Document d : docs) {
                DocChunk chunk = toChunk(d);
                // 过滤掉自身文档
                if (docId != null && docId.equals(chunk.getDocId())) {
                    continue;
                }
                chunks.add(chunk);
                if (chunks.size() >= topK) {
                    break;
                }
            }
            return chunks;
        } catch (Exception e) {
            log.warn("推荐检索失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private DocumentDto fetchDoc(Long docId) {
        Result<DocumentDto> result = knowledgeServiceClient.getDocument(docId);
        if (result == null || !ResultCode.SUCCESS.getCode().equals(result.getCode()) || result.getData() == null) {
            throw new BizException(ResultCode.NOT_FOUND.getCode(), "文档不存在:" + docId);
        }
        return result.getData();
    }

    private DocChunk toChunk(Document doc) {
        Map<String, Object> meta = doc.getMetadata() == null ? Collections.emptyMap() : doc.getMetadata();
        Long dId = toLong(meta.get("docId"));
        String title = meta.get("title") == null ? null : meta.get("title").toString();
        Double score = toDouble(meta.get("distance"));
        if (score == null) {
            score = toDouble(meta.get("score"));
        }
        return new DocChunk(dId, title, doc.getText(), score);
    }

    private Long toLong(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Number) {
            return ((Number) val).longValue();
        }
        try {
            return Long.valueOf(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double toDouble(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Number) {
            return ((Number) val).doubleValue();
        }
        try {
            return Double.valueOf(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
