package com.ekb.knowledge.es;

import lombok.Data;

/**
 * Elasticsearch kb_doc_search 索引映射实体
 * 用于全文检索(不含向量)
 */
@Data
public class EsDocument {

    /** 文档主键 */
    private Long docId;
    private Long workspaceId;
    private String title;
    private String content;
    private String summary;
    private Long categoryId;
    private String categoryName;
    private Long authorId;
    private String authorName;
    private Integer viewCount;
    private Integer likeCount;
    private Integer status;
    private String fileType;
    /** 创建时间戳(毫秒) */
    private Long createdAt;
}
