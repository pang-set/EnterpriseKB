package com.ekb.ai.dto;

import lombok.Data;

/**
 * RAG 检索结果
 */
@Data
public class RagResult {

    /** 回答内容 */
    private String answer;
    /** 引用来源 */
    private java.util.List<DocChunk> sources;
}
