package com.ekb.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 向量化服务
 * 接收文本 → 切片(500字符+50重叠)→ EmbeddingModel.embed() → 返回向量列表
 * 并提供 storeVectors 写入 ES 向量存储
 */
@Slf4j
@Service
public class EmbeddingService {

    /** 单片段字符数 */
    private static final int CHUNK_SIZE = 500;
    /** 片段重叠字符数 */
    private static final int OVERLAP = 50;

    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;

    public EmbeddingService(@Autowired(required = false) EmbeddingModel embeddingModel,
                            @Autowired(required = false) VectorStore vectorStore) {
        this.embeddingModel = embeddingModel;
        this.vectorStore = vectorStore;
    }

    /**
     * 文本切片:500 字符 + 50 重叠
     */
    public List<String> chunkText(String text) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> chunks = new ArrayList<>();
        int start = 0;
        int len = text.length();
        while (start < len) {
            int end = Math.min(start + CHUNK_SIZE, len);
            chunks.add(text.substring(start, end));
            if (end >= len) {
                break;
            }
            start += CHUNK_SIZE - OVERLAP;
        }
        return chunks;
    }

    /**
     * 文本向量化:切片 + 嵌入,返回向量列表
     */
    public List<float[]> embedText(String text) {
        List<String> chunks = chunkText(text);
        if (chunks.isEmpty()) {
            return Collections.emptyList();
        }
        return embeddingModel.embed(chunks);
    }

    /**
     * 单条文本嵌入(用于查询向量化)
     */
    public float[] embedQuery(String query) {
        if (query == null || query.isEmpty()) {
            return new float[0];
        }
        return embeddingModel.embed(query);
    }

    /**
     * 写入 ES 向量存储
     * 注意:VectorStore.add 内部会调用 EmbeddingModel 进行向量化,这里构建 Document 写入
     *
     * @param docId   文档ID
     * @param title   文档标题
     * @param chunks  文本片段
     * @param vectors 预计算向量(由 embedText 产出,VectorStore.add 会再次向量化以保证一致性)
     */
    public void storeVectors(Long docId, String title, List<String> chunks, List<float[]> vectors) {
        if (chunks == null || chunks.isEmpty()) {
            return;
        }
        List<Document> documents = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("docId", docId);
            metadata.put("title", title);
            metadata.put("chunkIndex", i);
            documents.add(new Document(chunks.get(i), metadata));
        }
        vectorStore.add(documents);
        log.info("文档[{}]写入向量存储完成,共 {} 个片段", docId, documents.size());
    }

    /**
     * 完整处理:切片 → 向量化 → 存储,返回向量列表
     */
    public List<float[]> processAndStore(Long docId, String title, String text) {
        List<String> chunks = chunkText(text);
        if (chunks.isEmpty()) {
            return Collections.emptyList();
        }
        List<float[]> vectors = embeddingModel.embed(chunks);
        storeVectors(docId, title, chunks, vectors);
        return vectors;
    }
}
