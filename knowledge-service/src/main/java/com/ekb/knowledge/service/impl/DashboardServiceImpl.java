package com.ekb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ekb.common.security.UserContextHolder;
import com.ekb.knowledge.entity.AiChatHistory;
import com.ekb.knowledge.entity.Document;
import com.ekb.knowledge.entity.WorkspaceMember;
import com.ekb.knowledge.mapper.AiChatHistoryMapper;
import com.ekb.knowledge.mapper.DocumentMapper;
import com.ekb.knowledge.mapper.WorkspaceMemberMapper;
import com.ekb.knowledge.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final WorkspaceMemberMapper memberMapper;
    private final DocumentMapper documentMapper;
    private final AiChatHistoryMapper aiChatHistoryMapper;

    @Override
    public Map<String, Object> stats() {
        Long userId = UserContextHolder.currentUserId();
        Map<String, Object> stats = new HashMap<>();

        // 当前用户加入的空间数
        Long wsCount = memberMapper.selectCount(
                new LambdaQueryWrapper<WorkspaceMember>().eq(WorkspaceMember::getUserId, userId));
        stats.put("workspaceCount", wsCount);

        // 列出用户可访问的空间 ID
        List<WorkspaceMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<WorkspaceMember>().eq(WorkspaceMember::getUserId, userId));
        List<Long> wsIds = members.stream().map(WorkspaceMember::getWorkspaceId).toList();
        if (wsIds.isEmpty()) {
            stats.put("docCount", 0L);
            stats.put("monthNewDocs", 0L);
            stats.put("aiChatCount", 0L);
            stats.put("recentActivity", List.of());
            return stats;
        }

        // 总文档数
        Long docCount = documentMapper.selectCount(
                new LambdaQueryWrapper<Document>().in(Document::getWorkspaceId, wsIds));
        stats.put("docCount", docCount);

        // 本月新增文档
        LocalDateTime monthStart = YearMonth.now().atDay(1).atStartOfDay();
        Long monthNew = documentMapper.selectCount(
                new LambdaQueryWrapper<Document>()
                        .in(Document::getWorkspaceId, wsIds)
                        .ge(Document::getCreatedAt, monthStart));
        stats.put("monthNewDocs", monthNew);

        // AI 问答数(当前用户)
        Long aiCount = aiChatHistoryMapper.selectCount(
                new LambdaQueryWrapper<AiChatHistory>().eq(AiChatHistory::getUserId, userId));
        stats.put("aiChatCount", aiCount);

        // 最近活动:最新 5 篇文档
        List<Document> recent = documentMapper.selectList(
                new LambdaQueryWrapper<Document>()
                        .in(Document::getWorkspaceId, wsIds)
                        .orderByDesc(Document::getCreatedAt)
                        .last("LIMIT 5"));
        List<Map<String, Object>> activity = recent.stream().map(d -> {
            Map<String, Object> m = new HashMap<>();
            m.put("docId", d.getId());
            m.put("title", d.getTitle());
            m.put("workspaceId", d.getWorkspaceId());
            m.put("createdAt", d.getCreatedAt());
            return m;
        }).toList();
        stats.put("recentActivity", activity);
        return stats;
    }
}
