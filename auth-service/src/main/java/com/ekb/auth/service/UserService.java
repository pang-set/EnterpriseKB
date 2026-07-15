package com.ekb.auth.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.dto.UserDTO;
import com.ekb.auth.dto.UserFormDTO;

import java.util.List;

/**
 * 用户服务
 */
public interface UserService {

    /**
     * 分页查询用户(含数据权限过滤)
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param username 用户名(模糊)
     * @param status   状态
     * @param deptId   部门ID
     * @return 用户分页
     */
    IPage<UserDTO> page(long pageNum, long pageSize, String username, Integer status, Long deptId);

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户ID
     * @return 用户
     */
    UserDTO getById(Long id);

    /**
     * 新增用户
     *
     * @param form 用户表单
     * @return 用户ID
     */
    Long add(UserFormDTO form);

    /**
     * 修改用户
     *
     * @param form 用户表单
     */
    void update(UserFormDTO form);

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 重置密码
     *
     * @param id       用户ID
     * @param password 新密码(明文)
     */
    void resetPassword(Long id, String password);

    /**
     * 分配角色
     *
     * @param userId  用户ID
     * @param roleIds 角色 ID 列表
     */
    void assignRoles(Long userId, List<Long> roleIds);
}
