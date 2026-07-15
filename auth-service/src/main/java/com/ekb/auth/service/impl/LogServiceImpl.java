package com.ekb.auth.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ekb.auth.entity.LoginLog;
import com.ekb.auth.entity.OperationLog;
import com.ekb.auth.mapper.LoginLogMapper;
import com.ekb.auth.mapper.OperationLogMapper;
import com.ekb.auth.service.LogService;
import org.springframework.stereotype.Service;

/**
 * 日志服务实现
 */
@Service
public class LogServiceImpl implements LogService {

    private final LoginLogMapper loginLogMapper;
    private final OperationLogMapper operationLogMapper;

    public LogServiceImpl(LoginLogMapper loginLogMapper, OperationLogMapper operationLogMapper) {
        this.loginLogMapper = loginLogMapper;
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public IPage<LoginLog> loginLogPage(long pageNum, long pageSize, String username, Integer status) {
        Page<LoginLog> page = new Page<>(pageNum, pageSize);
        return loginLogMapper.selectLoginLogPage(page, username, status);
    }

    @Override
    public IPage<OperationLog> operationLogPage(long pageNum, long pageSize, String module) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        return operationLogMapper.selectOperationLogPage(page, module);
    }
}
