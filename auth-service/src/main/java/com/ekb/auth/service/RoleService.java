package com.ekb.auth.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.dto.RoleDTO;
import com.ekb.auth.dto.RoleFormDTO;

import java.util.List;

/**
 * 角色服务
 */
public interface RoleService {

    /**
     * 分页查询角色
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param name     角色名(模糊)
     * @return 角色分页
     */
    IPage<RoleDTO> page(long pageNum, long pageSize, String name);

    /**
     * 查询全部启用角色
     *
     * @return 角色列表
     */
    List<RoleDTO> listAll();

    /**
     * 根据 ID 查询角色
     *
     * @param id 角色ID
     * @return 角色
     */
    RoleDTO getById(Long id);

    /**
     * 新增角色
     *
     * @param form 角色表单
     * @return 角色ID
     */
    Long add(RoleFormDTO form);

    /**
     * 修改角色
     *
     * @param form 角色表单
     */
    void update(RoleFormDTO form);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 分配菜单
     *
     * @param roleId  角色ID
     * @param menuIds 菜单 ID 列表
     */
    void saveRoleMenu(Long roleId, List<Long> menuIds);

    /**
     * 查询角色已分配菜单 ID 列表
     *
     * @param roleId 角色ID
     * @return 菜单 ID 列表
     */
    List<Long> getRoleMenuIds(Long roleId);
}
