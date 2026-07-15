package com.ekb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.PageResult;
import com.ekb.common.result.ResultCode;
import com.ekb.common.security.UserContextHolder;
import com.ekb.knowledge.dto.WorkspaceDTO;
import com.ekb.knowledge.dto.WorkspaceFormDTO;
import com.ekb.knowledge.entity.Document;
import com.ekb.knowledge.entity.Workspace;
import com.ekb.knowledge.entity.WorkspaceMember;
import com.ekb.knowledge.mapper.DocumentMapper;
import com.ekb.knowledge.mapper.WorkspaceMapper;
import com.ekb.knowledge.mapper.WorkspaceMemberMapper;
import com.ekb.knowledge.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkspaceServiceImpl implements WorkspaceService {

    private final WorkspaceMapper workspaceMapper;
    private final WorkspaceMemberMapper memberMapper;
    private final DocumentMapper documentMapper;

    @Override
    public PageResult<WorkspaceDTO> page(int pageNum, int pageSize) {
        Long userId = UserContextHolder.currentUserId();
        // 仅返回当前用户加入的空间
        List<WorkspaceMember> members = memberMapper.selectList(
                new LambdaQueryWrapper<WorkspaceMember>().eq(WorkspaceMember::getUserId, userId));
        if (members.isEmpty()) {
            return PageResult.of(0L, new ArrayList<>());
        }
        List<Long> wsIds = members.stream().map(WorkspaceMember::getWorkspaceId).toList();
        Page<Workspace> page = workspaceMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Workspace>().in(Workspace::getId, wsIds).orderByDesc(Workspace::getCreatedAt));
        List<WorkspaceDTO> records = page.getRecords().stream().map(w -> {
            WorkspaceDTO dto = new WorkspaceDTO();
            BeanUtils.copyProperties(w, dto);
            // 当前用户角色
            members.stream().filter(m -> m.getWorkspaceId().equals(w.getId())).findFirst()
                    .ifPresent(m -> dto.setCurrentRole(m.getRole()));
            // 成员数
            Long memberCount = memberMapper.selectCount(
                    new LambdaQueryWrapper<WorkspaceMember>().eq(WorkspaceMember::getWorkspaceId, w.getId()));
            dto.setMemberCount(memberCount.intValue());
            // 文档数
            Long docCount = documentMapper.selectCount(
                    new LambdaQueryWrapper<Document>().eq(Document::getWorkspaceId, w.getId()));
            dto.setDocCount(docCount.intValue());
            return dto;
        }).toList();
        return PageResult.of(page.getTotal(), records);
    }

    @Override
    public WorkspaceDTO detail(Long id) {
        Workspace ws = workspaceMapper.selectById(id);
        if (ws == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        WorkspaceDTO dto = new WorkspaceDTO();
        BeanUtils.copyProperties(ws, dto);
        Long userId = UserContextHolder.currentUserId();
        WorkspaceMember member = memberMapper.selectOne(
                new LambdaQueryWrapper<WorkspaceMember>()
                        .eq(WorkspaceMember::getWorkspaceId, id)
                        .eq(WorkspaceMember::getUserId, userId));
        dto.setCurrentRole(member == null ? null : member.getRole());
        Long memberCount = memberMapper.selectCount(
                new LambdaQueryWrapper<WorkspaceMember>().eq(WorkspaceMember::getWorkspaceId, id));
        dto.setMemberCount(memberCount.intValue());
        Long docCount = documentMapper.selectCount(
                new LambdaQueryWrapper<Document>().eq(Document::getWorkspaceId, id));
        dto.setDocCount(docCount.intValue());
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(WorkspaceFormDTO form) {
        Long userId = UserContextHolder.currentUserId();
        Workspace ws = new Workspace();
        BeanUtils.copyProperties(form, ws);
        ws.setOwnerId(userId);
        if (ws.getVisibility() == null) {
            ws.setVisibility(1);
        }
        ws.setCreatedAt(LocalDateTime.now());
        ws.setUpdatedAt(LocalDateTime.now());
        workspaceMapper.insert(ws);
        // 创建者自动成为拥有者
        WorkspaceMember m = new WorkspaceMember();
        m.setWorkspaceId(ws.getId());
        m.setUserId(userId);
        m.setRole(1);
        m.setJoinedAt(LocalDateTime.now());
        memberMapper.insert(m);
        return ws.getId();
    }

    @Override
    public void update(Long id, WorkspaceFormDTO form) {
        // 仅拥有者可改
        checkOwnerPermission(id);
        Workspace ws = new Workspace();
        BeanUtils.copyProperties(form, ws);
        ws.setId(id);
        ws.setUpdatedAt(LocalDateTime.now());
        workspaceMapper.updateById(ws);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        checkOwnerPermission(id);
        workspaceMapper.deleteById(id);
        memberMapper.delete(new LambdaQueryWrapper<WorkspaceMember>().eq(WorkspaceMember::getWorkspaceId, id));
    }

    @Override
    public void addMember(Long workspaceId, Long userId, Integer role) {
        checkOwnerPermission(workspaceId);
        WorkspaceMember exist = memberMapper.selectOne(
                new LambdaQueryWrapper<WorkspaceMember>()
                        .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                        .eq(WorkspaceMember::getUserId, userId));
        if (exist != null) {
            throw new BizException(ResultCode.DATA_EXISTS);
        }
        WorkspaceMember m = new WorkspaceMember();
        m.setWorkspaceId(workspaceId);
        m.setUserId(userId);
        m.setRole(role == null ? 3 : role);
        m.setJoinedAt(LocalDateTime.now());
        memberMapper.insert(m);
    }

    @Override
    public void removeMember(Long workspaceId, Long userId) {
        checkOwnerPermission(workspaceId);
        if (userId.equals(UserContextHolder.currentUserId())) {
            throw new BizException("不能移除自己");
        }
        memberMapper.delete(new LambdaQueryWrapper<WorkspaceMember>()
                .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                .eq(WorkspaceMember::getUserId, userId));
    }

    @Override
    public List<WorkspaceMember> listMembers(Long workspaceId) {
        checkMembership(workspaceId);
        return memberMapper.selectList(
                new LambdaQueryWrapper<WorkspaceMember>().eq(WorkspaceMember::getWorkspaceId, workspaceId));
    }

    @Override
    public Integer checkMembership(Long workspaceId) {
        Long userId = UserContextHolder.currentUserId();
        if (userId == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        WorkspaceMember m = memberMapper.selectOne(
                new LambdaQueryWrapper<WorkspaceMember>()
                        .eq(WorkspaceMember::getWorkspaceId, workspaceId)
                        .eq(WorkspaceMember::getUserId, userId));
        if (m == null) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return m.getRole();
    }

    @Override
    public void checkEditPermission(Long workspaceId) {
        Integer role = checkMembership(workspaceId);
        if (role != 1 && role != 2) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }

    private void checkOwnerPermission(Long workspaceId) {
        Integer role = checkMembership(workspaceId);
        if (role != 1) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
    }
}
