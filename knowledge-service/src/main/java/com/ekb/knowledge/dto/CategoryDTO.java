package com.ekb.knowledge.dto;

import lombok.Data;

/**
 * 分类 DTO
 */
@Data
public class CategoryDTO {

    private Long id;
    private Long workspaceId;
    private Long parentId;
    private String name;
    private Integer sort;
}
