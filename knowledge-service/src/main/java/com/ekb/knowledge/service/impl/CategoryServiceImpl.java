package com.ekb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.ResultCode;
import com.ekb.knowledge.dto.CategoryDTO;
import com.ekb.knowledge.dto.CategoryTreeDTO;
import com.ekb.knowledge.entity.Category;
import com.ekb.knowledge.mapper.CategoryMapper;
import com.ekb.knowledge.service.CategoryService;
import com.ekb.knowledge.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final WorkspaceService workspaceService;

    @Override
    public List<CategoryTreeDTO> tree(Long workspaceId) {
        // 校验是否为空间成员
        workspaceService.checkMembership(workspaceId);
        List<Category> all = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getWorkspaceId, workspaceId)
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId));
        // 构建树
        Map<Long, List<Category>> grouped = all.stream().collect(Collectors.groupingBy(Category::getParentId));
        return buildTree(grouped, 0L);
    }

    private List<CategoryTreeDTO> buildTree(Map<Long, List<Category>> grouped, Long parentId) {
        List<Category> children = grouped.get(parentId);
        if (children == null) {
            return new ArrayList<>();
        }
        return children.stream().map(c -> {
            CategoryTreeDTO node = new CategoryTreeDTO();
            BeanUtils.copyProperties(c, node);
            node.setChildren(buildTree(grouped, c.getId()));
            return node;
        }).toList();
    }

    @Override
    public Long create(CategoryDTO dto) {
        workspaceService.checkEditPermission(dto.getWorkspaceId());
        Category c = new Category();
        BeanUtils.copyProperties(dto, c);
        if (c.getParentId() == null) {
            c.setParentId(0L);
        }
        if (c.getSort() == null) {
            c.setSort(0);
        }
        categoryMapper.insert(c);
        return c.getId();
    }

    @Override
    public void update(CategoryDTO dto) {
        Category exist = categoryMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkEditPermission(exist.getWorkspaceId());
        Category c = new Category();
        BeanUtils.copyProperties(dto, c);
        categoryMapper.updateById(c);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Category exist = categoryMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkEditPermission(exist.getWorkspaceId());
        // 将子分类的 parentId 提升到当前父级
        List<Category> children = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().eq(Category::getParentId, id));
        Long newParent = exist.getParentId() == null ? 0L : exist.getParentId();
        for (Category child : children) {
            child.setParentId(newParent);
            categoryMapper.updateById(child);
        }
        categoryMapper.deleteById(id);
    }
}
