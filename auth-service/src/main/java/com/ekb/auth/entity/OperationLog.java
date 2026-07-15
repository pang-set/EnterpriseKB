package com.ekb.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 */
@Data
@TableName("sys_operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String module;

    private String businessType;

    private String method;

    private String requestUrl;

    private String requestParam;

    private String response;

    private String ip;

    /** 耗时(毫秒) */
    private Long costTime;

    private LocalDateTime createTime;
}
