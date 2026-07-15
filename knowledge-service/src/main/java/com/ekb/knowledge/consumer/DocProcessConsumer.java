package com.ekb.knowledge.consumer;

import com.ekb.knowledge.entity.Document;
import com.ekb.knowledge.es.DocVectorService;
import com.ekb.knowledge.es.EsDocument;
import com.ekb.knowledge.feign.AiServiceClient;
import com.ekb.knowledge.mapper.DocumentMapper;
import com.ekb.knowledge.service.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.xml.sax.ContentHandler;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文档异步处理消费者
 * 流程:Tika 解析文件 → 清洗 → 分段(500字符 + 50重叠) → 调 ai-service embedding → 存 ES
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DocProcessConsumer {

    /** 单段最大字符数 */
    private static final int CHUNK_SIZE = 500;
    /** 段落重叠字符数 */
    private static final int OVERLAP = 50;

    private final DocumentMapper documentMapper;
    private final MinioService minioService;
    private final AiServiceClient aiServiceClient;
    private final DocVectorService docVectorService;

    @RabbitListener(queues = "${ekb.rabbit.doc-queue:ekb.doc.process.queue}")
    public void onMessage(Long docId) {
        if (docId == null) {
            return;
        }
        log.info("接收到文档处理消息 docId={}", docId);
        Document doc = documentMapper.selectById(docId);
        if (doc == null) {
            log.warn("文档不存在 docId={}", docId);
            return;
        }
        // 更新状态:处理中
        updateVectorStatus(docId, 1);

        try {
            // 1. Tika 解析文件得到文本
            String text = parseFile(doc.getFilePath());
            // 2. 文本清洗
            text = cleanText(text);
            // 3. 写入文档正文 + summary
            Document update = new Document();
            update.setId(docId);
            update.setContent(text);
            update.setUpdatedAt(LocalDateTime.now());
            // 调 ai-service 生成摘要
            try {
                String summary = aiServiceClient.summary(text.length() > 4000 ? text.substring(0, 4000) : text);
                update.setSummary(summary);
            } catch (Exception e) {
                log.warn("生成摘要失败 docId={}: {}", docId, e.getMessage());
            }
            documentMapper.updateById(update);

            // 4. 写入 kb_doc_search 索引
            EsDocument esDoc = new EsDocument();
            esDoc.setDocId(doc.getId());
            esDoc.setWorkspaceId(doc.getWorkspaceId());
            esDoc.setTitle(doc.getTitle());
            esDoc.setContent(text);
            esDoc.setSummary(update.getSummary());
            esDoc.setCategoryId(doc.getCategoryId());
            esDoc.setAuthorId(doc.getAuthorId());
            esDoc.setAuthorName("用户" + doc.getAuthorId());
            esDoc.setViewCount(doc.getViewCount());
            esDoc.setLikeCount(doc.getLikeCount());
            esDoc.setStatus(1);
            esDoc.setFileType(doc.getFileType());
            esDoc.setCreatedAt(System.currentTimeMillis());
            docVectorService.indexSearchDoc(esDoc);

            // 5. 分段 + 向量化 + 存 kb_doc_vector
            List<String> chunks = splitChunks(text, CHUNK_SIZE, OVERLAP);
            if (!chunks.isEmpty()) {
                List<List<Float>> vectors = new ArrayList<>();
                try {
                    vectors = aiServiceClient.embeddingBatch(chunks);
                } catch (Exception e) {
                    log.warn("批量向量化失败,跳过向量存储: {}", e.getMessage());
                }
                docVectorService.bulkIndexVectors(docId, doc.getWorkspaceId(), chunks, vectors);
            }
            // 更新状态:完成
            updateVectorStatus(docId, 2);
            log.info("文档处理完成 docId={}, 段落数={}", docId, chunks.size());
        } catch (Exception e) {
            log.error("文档处理失败 docId={}", docId, e);
            updateVectorStatus(docId, 3);
        }
    }

    /** Tika 解析文件为纯文本 */
    private String parseFile(String filePath) throws Exception {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        try (InputStream is = minioService.downloadFile(filePath)) {
            ContentHandler handler = new BodyContentHandler(-1);
            Metadata metadata = new Metadata();
            AutoDetectParser parser = new AutoDetectParser();
            parser.parse(is, handler, metadata, new ParseContext());
            return handler.toString();
        }
    }

    /** 清洗文本:去除多余空白 */
    private String cleanText(String text) {
        if (text == null) return "";
        return text.replaceAll("\\r\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .replaceAll("[ \\t]{2,}", " ")
                .trim();
    }

    /** 文本分段:固定长度 + 重叠 */
    private List<String> splitChunks(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return chunks;
        }
        int len = text.length();
        int step = chunkSize - overlap;
        if (step <= 0) {
            step = chunkSize;
        }
        for (int i = 0; i < len; i += step) {
            int end = Math.min(i + chunkSize, len);
            String chunk = text.substring(i, end);
            if (!chunk.isBlank()) {
                chunks.add(chunk);
            }
            if (end >= len) {
                break;
            }
        }
        return chunks;
    }

    private void updateVectorStatus(Long docId, int status) {
        Document update = new Document();
        update.setId(docId);
        update.setVectorStatus(status);
        update.setUpdatedAt(LocalDateTime.now());
        documentMapper.updateById(update);
    }
}
