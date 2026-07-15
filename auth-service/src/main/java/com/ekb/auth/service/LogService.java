package com.ekb.auth.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.entity.LoginLog;
import com.ekb.auth.entity.OperationLog;

/**
 * 日志服务
 */
public interface LogService {

    /**
     * 分页查询登录日志
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param username 用户名(模糊)
     * @param status   状态
     * @return 日志分页
     */
    IPage<LoginLog> loginLogPage(long pageNum, long pageSize, String username, Integer status);

    /**
     * 分页查询操作日志
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param module   模块(模糊)
     * @return 日志分页
     */
    IPage<OperationLog> operationLogPage(long pageNum, long pageSize, String module);
}
