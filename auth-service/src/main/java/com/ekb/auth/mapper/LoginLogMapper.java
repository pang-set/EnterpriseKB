package com.ekb.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 登录日志 Mapper
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {

    /**
     * 分页查询登录日志
     *
     * @param page     分页参数
     * @param username 用户名(模糊)
     * @param status   状态
     * @return 日志分页
     */
    IPage<LoginLog> selectLoginLogPage(IPage<LoginLog> page,
                                       @Param("username") String username,
                                       @Param("status") Integer status);
}
