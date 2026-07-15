package com.ekb.knowledge.dto;

import lombok.Data;

/**
 * ES 检索结果 DTO
 */
@Data
public class SearchResultDTO {

    private Long docId;
    private Long workspaceId;
    private String title;
    /** 高亮标题(包含 <em> 标签) */
    private String titleHighlight;
    /** 高亮内容片段 */
    private String contentHighlight;
    private String categoryName;
    private String authorName;
    private Integer viewCount;
    /** 检索得分 */
    private Float score;
}
