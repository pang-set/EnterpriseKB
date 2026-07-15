package com.ekb.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 操作日志 Mapper
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 分页查询操作日志
     *
     * @param page   分页参数
     * @param module 模块(模糊)
     * @return 日志分页
     */
    IPage<OperationLog> selectOperationLogPage(IPage<OperationLog> page,
                                               @Param("module") String module);
}
