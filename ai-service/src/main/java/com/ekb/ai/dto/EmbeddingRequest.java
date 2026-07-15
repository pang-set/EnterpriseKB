package com.ekb.ai.dto;

import lombok.Data;

/**
 * 向量化请求(内部接口:knowledge-service 调用)
 */
@Data
public class EmbeddingRequest {

    /** 文档ID */
    private Long docId;
    /** 文档标题 */
    private String title;
    /** 文档正文 */
    private String text;
}
