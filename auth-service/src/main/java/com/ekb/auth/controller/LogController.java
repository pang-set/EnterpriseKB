package com.ekb.auth.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.entity.LoginLog;
import com.ekb.auth.entity.OperationLog;
import com.ekb.auth.service.LogService;
import com.ekb.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 日志控制器
 */
@RestController
@RequestMapping("/api/auth/logs")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    /**
     * 分页查询操作日志
     */
    @GetMapping("/operation")
    public Result<IPage<OperationLog>> operationPage(@RequestParam(defaultValue = "1") long pageNum,
                                                     @RequestParam(defaultValue = "10") long pageSize,
                                                     @RequestParam(required = false) String module) {
        return Result.success(logService.operationLogPage(pageNum, pageSize, module));
    }

    /**
     * 分页查询登录日志
     */
    @GetMapping("/login")
    public Result<IPage<LoginLog>> loginPage(@RequestParam(defaultValue = "1") long pageNum,
                                             @RequestParam(defaultValue = "10") long pageSize,
                                             @RequestParam(required = false) String username,
                                             @RequestParam(required = false) Integer status) {
        return Result.success(logService.loginLogPage(pageNum, pageSize, username, status));
    }
}
