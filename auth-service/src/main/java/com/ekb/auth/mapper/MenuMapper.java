package com.ekb.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ekb.auth.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单 Mapper
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    /**
     * 根据用户ID查询权限标识列表(去重)
     * 超级管理员拥有全部权限
     *
     * @param userId 用户ID
     * @return 权限标识列表
     */
    List<String> selectPermsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询菜单列表
     *
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<Menu> selectMenusByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据用户ID查询菜单树(仅目录/菜单,不含按钮)
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<Menu> selectMenuTreeByUserId(@Param("userId") Long userId);
}
