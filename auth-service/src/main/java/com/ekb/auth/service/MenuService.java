package com.ekb.auth.service;

import com.ekb.auth.dto.MenuDTO;
import com.ekb.auth.dto.MenuTreeNode;

import java.util.List;

/**
 * 菜单服务(树形)
 */
public interface MenuService {

    /**
     * 查询全部菜单(列表)
     *
     * @return 菜单列表
     */
    List<MenuDTO> list();

    /**
     * 根据 ID 查询菜单
     *
     * @param id 菜单ID
     * @return 菜单
     */
    MenuDTO getById(Long id);

    /**
     * 新增菜单
     *
     * @param dto 菜单表单
     * @return 菜单ID
     */
    Long add(MenuDTO dto);

    /**
     * 修改菜单
     *
     * @param dto 菜单表单
     */
    void update(MenuDTO dto);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     */
    void delete(Long id);

    /**
     * 构建菜单树
     *
     * @return 菜单树
     */
    List<MenuTreeNode> getMenuTree();

    /**
     * 根据用户ID查询权限标识列表(去重)
     *
     * @param userId 用户ID
     * @return 权限标识列表
     */
    List<String> getPermsByUserId(Long userId);

    /**
     * 根据角色ID查询已分配菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);
}
