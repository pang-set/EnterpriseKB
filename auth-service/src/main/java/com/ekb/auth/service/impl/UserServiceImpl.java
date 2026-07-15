package com.ekb.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ekb.auth.dto.UserDTO;
import com.ekb.auth.dto.UserFormDTO;
import com.ekb.auth.entity.Dept;
import com.ekb.auth.entity.Role;
import com.ekb.auth.entity.User;
import com.ekb.auth.entity.UserRole;
import com.ekb.auth.mapper.DeptMapper;
import com.ekb.auth.mapper.RoleMapper;
import com.ekb.auth.mapper.UserMapper;
import com.ekb.auth.mapper.UserRoleMapper;
import com.ekb.auth.service.UserService;
import com.ekb.common.constant.CommonConstants;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.ResultCode;
import com.ekb.common.security.UserContextHolder;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现(含数据权限过滤)
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;
    private final DeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, UserRoleMapper userRoleMapper,
                          RoleMapper roleMapper, DeptMapper deptMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.userRoleMapper = userRoleMapper;
        this.roleMapper = roleMapper;
        this.deptMapper = deptMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public IPage<UserDTO> page(long pageNum, long pageSize, String username, Integer status, Long deptId) {
        Page<UserDTO> page = new Page<>(pageNum, pageSize);
        // 获取当前用户的数据权限
        DataScope scope = resolveDataScope();
        // DEPT_AND_CHILD 时查询部门及子部门ID
        List<Long> deptIds = Collections.emptyList();
        if (scope.dataScope.equals(CommonConstants.DATA_SCOPE_DEPT_AND_CHILD) && scope.currentDeptId != null) {
            deptIds = queryChildDeptIds(scope.currentDeptId);
        }
        IPage<UserDTO> result = userMapper.selectUserPage(page, username, status, deptId,
                scope.dataScope, scope.currentUserId, scope.currentDeptId, deptIds);
        // 填充角色信息
        if (result.getRecords() != null) {
            for (UserDTO dto : result.getRecords()) {
                List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(dto.getId());
                dto.setRoleIds(roleIds);
                if (roleIds != null && !roleIds.isEmpty()) {
                    List<Role> roles = roleMapper.selectBatchIds(roleIds);
                    List<String> roleNames = roles.stream().map(Role::getName).collect(Collectors.toList());
                    dto.setRoleNames(roleNames);
                } else {
                    dto.setRoleNames(Collections.emptyList());
                }
            }
        }
        return result;
    }

    @Override
    public UserDTO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        UserDTO dto = new UserDTO();
        BeanUtils.copyProperties(user, dto);
        // 部门名称
        if (user.getDeptId() != null) {
            Dept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                dto.setDeptName(dept.getName());
            }
        }
        // 角色
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(id);
        dto.setRoleIds(roleIds);
        if (roleIds != null && !roleIds.isEmpty()) {
            List<Role> roles = roleMapper.selectBatchIds(roleIds);
            dto.setRoleNames(roles.stream().map(Role::getName).collect(Collectors.toList()));
        } else {
            dto.setRoleNames(Collections.emptyList());
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(UserFormDTO form) {
        // 校验用户名唯一
        User exist = userMapper.selectByUsername(form.getUsername());
        if (exist != null) {
            throw new BizException(ResultCode.DATA_EXISTS);
        }
        User user = new User();
        BeanUtils.copyProperties(form, user);
        if (form.getPassword() != null && !form.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        } else {
            throw new BizException("密码不能为空");
        }
        user.setStatus(form.getStatus() == null ? 1 : form.getStatus());
        userMapper.insert(user);
        // 分配角色
        if (form.getRoleIds() != null && !form.getRoleIds().isEmpty()) {
            assignRolesInternal(user.getId(), form.getRoleIds());
        }
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserFormDTO form) {
        User exist = userMapper.selectById(form.getId());
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        User user = new User();
        BeanUtils.copyProperties(form, user);
        // 不更新密码字段(密码修改走重置接口)
        user.setPassword(null);
        userMapper.updateById(user);
        // 重新分配角色
        if (form.getRoleIds() != null) {
            assignRolesInternal(user.getId(), form.getRoleIds());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id != null && id == 1L) {
            throw new BizException("不允许删除超级管理员");
        }
        userMapper.deleteById(id);
        userRoleMapper.deleteByUserId(id);
    }

    @Override
    public void resetPassword(Long id, String password) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        User update = new User();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(password));
        userMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        assignRolesInternal(userId, roleIds);
    }

    /**
     * 分配角色(先删后增)
     */
    private void assignRolesInternal(Long userId, List<Long> roleIds) {
        userRoleMapper.deleteByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            userRoleMapper.insert(new UserRole(userId, roleId));
        }
    }

    /**
     * 解析当前用户的数据权限范围
     * 取用户所有角色中数据范围最宽的(1全部最宽,4本人最窄)
     * 超级管理员 admin 角色为全部
     */
    private DataScope resolveDataScope() {
        Long currentUserId = UserContextHolder.currentUserId();
        if (currentUserId == null) {
            // 无用户上下文,默认仅本人
            DataScope scope = new DataScope();
            scope.dataScope = CommonConstants.DATA_SCOPE_SELF;
            return scope;
        }
        // 查询当前用户的角色
        List<Role> roles = roleMapper.selectRolesByUserId(currentUserId);
        if (roles == null || roles.isEmpty()) {
            DataScope scope = new DataScope();
            scope.dataScope = CommonConstants.DATA_SCOPE_SELF;
            scope.currentUserId = currentUserId;
            return scope;
        }
        // 超级管理员或拥有 ALL 范围角色,返回全部
        boolean isAdmin = roles.stream().anyMatch(r -> CommonConstants.ROLE_ADMIN.equals(r.getCode()));
        if (isAdmin) {
            DataScope scope = new DataScope();
            scope.dataScope = CommonConstants.DATA_SCOPE_ALL;
            scope.currentUserId = currentUserId;
            return scope;
        }
        // 取最宽的数据范围(数字越小越宽)
        int scope = roles.stream()
                .map(Role::getDataScope)
                .filter(java.util.Objects::nonNull)
                .min(Integer::compareTo)
                .orElse(CommonConstants.DATA_SCOPE_SELF);
        // 查询当前用户的部门
        User currentUser = userMapper.selectById(currentUserId);
        DataScope dataScope = new DataScope();
        dataScope.dataScope = scope;
        dataScope.currentUserId = currentUserId;
        dataScope.currentDeptId = currentUser == null ? null : currentUser.getDeptId();
        return dataScope;
    }

    /**
     * 查询本部门及子部门 ID 列表
     */
    private List<Long> queryChildDeptIds(Long deptId) {
        Dept dept = deptMapper.selectById(deptId);
        if (dept == null) {
            return Collections.singletonList(deptId);
        }
        // ancestors LIKE 'deptAncestors%' 或 id = deptId
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Dept::getAncestors, dept.getAncestors())
                .or().eq(Dept::getId, deptId);
        List<Dept> depts = deptMapper.selectList(wrapper);
        List<Long> ids = new ArrayList<>();
        ids.add(deptId);
        for (Dept d : depts) {
            if (!ids.contains(d.getId())) {
                ids.add(d.getId());
            }
        }
        return ids;
    }

    /**
     * 数据权限范围内部类
     */
    private static class DataScope {
        Integer dataScope;
        Long currentUserId;
        Long currentDeptId;
    }
}
