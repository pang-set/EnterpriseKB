package com.ekb.knowledge.service;

import java.util.Map;

/**
 * 仪表盘统计服务
 */
public interface DashboardService {

    /**
     * 获取统计数据
     * @return 包含:workspaceCount, docCount, monthNewDocs, aiChatCount, recentActivity
     */
    Map<String, Object> stats();
}
