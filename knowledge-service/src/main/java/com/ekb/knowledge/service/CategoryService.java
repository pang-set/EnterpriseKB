package com.ekb.knowledge.service;

import com.ekb.knowledge.dto.CategoryDTO;
import com.ekb.knowledge.dto.CategoryTreeDTO;

import java.util.List;

/**
 * 分类服务
 */
public interface CategoryService {

    /** 获取指定空间的分类树 */
    List<CategoryTreeDTO> tree(Long workspaceId);

    /** 新增分类 */
    Long create(CategoryDTO dto);

    /** 修改分类 */
    void update(CategoryDTO dto);

    /** 删除分类(同时将子分类提升到当前层级) */
    void delete(Long id);
}
