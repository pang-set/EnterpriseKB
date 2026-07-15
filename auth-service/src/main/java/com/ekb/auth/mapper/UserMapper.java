package com.ekb.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.dto.UserDTO;
import com.ekb.auth.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 分页查询用户(含角色/部门信息,支持数据权限过滤)
     *
     * @param page         分页参数
     * @param username     用户名(模糊)
     * @param status       状态
     * @param deptId       部门ID(查询条件)
     * @param dataScope    数据范围(1全部 2本部门 3本部门及以下 4本人)
     * @param currentUserId 当前用户ID(SELF 范围时使用)
     * @param currentDeptId 当前用户部门ID(DEPT 范围时使用)
     * @param deptIds      本部门及以下的部门 ID 列表(DEPT_AND_CHILD 范围时使用)
     * @return 用户分页
     */
    IPage<UserDTO> selectUserPage(IPage<UserDTO> page,
                                  @Param("username") String username,
                                  @Param("status") Integer status,
                                  @Param("deptId") Long deptId,
                                  @Param("dataScope") Integer dataScope,
                                  @Param("currentUserId") Long currentUserId,
                                  @Param("currentDeptId") Long currentDeptId,
                                  @Param("deptIds") List<Long> deptIds);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 查询用户拥有的角色编码列表
     *
     * @param userId 用户ID
     * @return 角色编码集合
     */
    List<String> selectUserRoleCodes(@Param("userId") Long userId);
}
