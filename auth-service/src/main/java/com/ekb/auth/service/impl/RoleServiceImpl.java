package com.ekb.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ekb.auth.dto.RoleDTO;
import com.ekb.auth.dto.RoleFormDTO;
import com.ekb.auth.entity.Role;
import com.ekb.auth.entity.RoleMenu;
import com.ekb.auth.mapper.RoleMapper;
import com.ekb.auth.mapper.RoleMenuMapper;
import com.ekb.auth.service.RoleService;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.ResultCode;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Service
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final RoleMenuMapper roleMenuMapper;

    public RoleServiceImpl(RoleMapper roleMapper, RoleMenuMapper roleMenuMapper) {
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
    }

    @Override
    public IPage<RoleDTO> page(long pageNum, long pageSize, String name) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(Role::getName, name);
        }
        wrapper.orderByAsc(Role::getSort);
        IPage<Role> rolePage = roleMapper.selectPage(page, wrapper);
        Page<RoleDTO> result = new Page<>(pageNum, pageSize, rolePage.getTotal());
        List<RoleDTO> records = rolePage.getRecords().stream().map(r -> {
            RoleDTO dto = new RoleDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
        result.setRecords(records);
        return result;
    }

    @Override
    public List<RoleDTO> listAll() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getStatus, 1).orderByAsc(Role::getSort);
        List<Role> roles = roleMapper.selectList(wrapper);
        return roles.stream().map(r -> {
            RoleDTO dto = new RoleDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public RoleDTO getById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        RoleDTO dto = new RoleDTO();
        BeanUtils.copyProperties(role, dto);
        return dto;
    }

    @Override
    public Long add(RoleFormDTO form) {
        // 校验编码唯一
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getCode, form.getCode());
        Long count = roleMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException(ResultCode.DATA_EXISTS);
        }
        Role role = new Role();
        BeanUtils.copyProperties(form, role);
        roleMapper.insert(role);
        // 保存菜单关联
        if (form.getMenuIds() != null && !form.getMenuIds().isEmpty()) {
            saveRoleMenuInternal(role.getId(), form.getMenuIds());
        }
        return role.getId();
    }

    @Override
    public void update(RoleFormDTO form) {
        Role exist = roleMapper.selectById(form.getId());
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        Role role = new Role();
        BeanUtils.copyProperties(form, role);
        roleMapper.updateById(role);
        // 重新分配菜单
        if (form.getMenuIds() != null) {
            saveRoleMenuInternal(role.getId(), form.getMenuIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        roleMapper.deleteById(id);
        roleMenuMapper.deleteByRoleId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoleMenu(Long roleId, List<Long> menuIds) {
        saveRoleMenuInternal(roleId, menuIds);
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        return roleMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 保存角色菜单关联(先删后增)
     */
    private void saveRoleMenuInternal(Long roleId, List<Long> menuIds) {
        roleMenuMapper.deleteByRoleId(roleId);
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        List<RoleMenu> list = new ArrayList<>();
        for (Long menuId : menuIds) {
            list.add(new RoleMenu(roleId, menuId));
        }
        for (RoleMenu rm : list) {
            roleMenuMapper.insert(rm);
        }
    }
}
