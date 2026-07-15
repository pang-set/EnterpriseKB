package com.ekb.knowledge.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类树形结构 DTO
 */
@Data
public class CategoryTreeDTO {

    private Long id;
    private Long workspaceId;
    private Long parentId;
    private String name;
    private Integer sort;
    private List<CategoryTreeDTO> children = new ArrayList<>();
}
