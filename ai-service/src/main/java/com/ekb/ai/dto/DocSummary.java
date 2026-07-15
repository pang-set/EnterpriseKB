package com.ekb.ai.dto;

import lombok.Data;

/**
 * 文档摘要结果
 */
@Data
public class DocSummary {

    /** 文档ID */
    private Long docId;
    /** 摘要内容 */
    private String summary;
}
