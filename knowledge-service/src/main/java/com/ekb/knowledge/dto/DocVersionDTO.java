package com.ekb.knowledge.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文档版本 DTO
 */
@Data
public class DocVersionDTO {

    private Long id;
    private Long docId;
    private Integer versionNo;
    private String content;
    private Long modifierId;
    private String modifierName;
    private LocalDateTime createdAt;
}
