package com.ekb.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ekb.auth.dto.MenuDTO;
import com.ekb.auth.dto.MenuTreeNode;
import com.ekb.auth.entity.Menu;
import com.ekb.auth.mapper.MenuMapper;
import com.ekb.auth.mapper.RoleMapper;
import com.ekb.auth.service.MenuService;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.ResultCode;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务实现
 */
@Service
public class MenuServiceImpl implements MenuService {

    private final MenuMapper menuMapper;
    private final RoleMapper roleMapper;

    public MenuServiceImpl(MenuMapper menuMapper, RoleMapper roleMapper) {
        this.menuMapper = menuMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public List<MenuDTO> list() {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Menu::getSort);
        List<Menu> menus = menuMapper.selectList(wrapper);
        return menus.stream().map(m -> {
            MenuDTO dto = new MenuDTO();
            BeanUtils.copyProperties(m, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public MenuDTO getById(Long id) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        MenuDTO dto = new MenuDTO();
        BeanUtils.copyProperties(menu, dto);
        return dto;
    }

    @Override
    public Long add(MenuDTO dto) {
        Menu menu = new Menu();
        BeanUtils.copyProperties(dto, menu);
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        menuMapper.insert(menu);
        return menu.getId();
    }

    @Override
    public void update(MenuDTO dto) {
        Menu menu = new Menu();
        BeanUtils.copyProperties(dto, menu);
        menuMapper.updateById(menu);
    }

    @Override
    public void delete(Long id) {
        // 校验是否有子菜单
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Menu::getParentId, id);
        Long count = menuMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException("存在子菜单,不允许删除");
        }
        menuMapper.deleteById(id);
    }

    @Override
    public List<MenuTreeNode> getMenuTree() {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Menu::getSort);
        List<Menu> menus = menuMapper.selectList(wrapper);
        List<MenuTreeNode> nodes = menus.stream().map(m -> {
            MenuTreeNode node = new MenuTreeNode();
            BeanUtils.copyProperties(m, node);
            return node;
        }).collect(Collectors.toList());
        return buildTree(nodes, 0L);
    }

    @Override
    public List<String> getPermsByUserId(Long userId) {
        return menuMapper.selectPermsByUserId(userId);
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return roleMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 递归构建菜单树
     *
     * @param nodes    全部节点
     * @param parentId 父ID
     * @return 树形列表
     */
    private List<MenuTreeNode> buildTree(List<MenuTreeNode> nodes, Long parentId) {
        List<MenuTreeNode> tree = new ArrayList<>();
        for (MenuTreeNode node : nodes) {
            if (parentId.equals(node.getParentId())) {
                node.setChildren(buildTree(nodes, node.getId()));
                tree.add(node);
            }
        }
        return tree;
    }
}
