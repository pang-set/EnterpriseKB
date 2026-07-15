package com.ekb.knowledge.dto;

import lombok.Data;

/**
 * 检索请求 DTO
 */
@Data
public class SearchRequest {

    /** 关键词 */
    private String keyword;
    /** 空间 ID(可选过滤) */
    private Long workspaceId;
    /** 分类 ID(可选过滤) */
    private Long categoryId;
    /** 当前用户 ID(用于成员校验过滤) */
    private Long currentUserId;
    /** 当前页码(从 1 开始) */
    private Integer pageNum = 1;
    /** 每页大小 */
    private Integer pageSize = 10;
}
