package com.ekb.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文档片段(检索命中的 chunk)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocChunk {

    /** 文档ID */
    private Long docId;
    /** 文档标题 */
    private String title;
    /** 片段文本 */
    private String chunkText;
    /** 相似度得分 */
    private Double score;
}
