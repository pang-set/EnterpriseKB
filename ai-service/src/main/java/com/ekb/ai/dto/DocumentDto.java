package com.ekb.ai.dto;

import lombok.Data;

/**
 * 文档内容(fegin 调 knowledge-service 获取)
 */
@Data
public class DocumentDto {

    /** 文档ID */
    private Long id;
    /** 标题 */
    private String title;
    /** 正文内容 */
    private String content;
}
