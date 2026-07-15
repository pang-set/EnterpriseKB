package com.ekb.knowledge.service;

import com.ekb.common.result.PageResult;
import com.ekb.knowledge.dto.WorkspaceDTO;
import com.ekb.knowledge.dto.WorkspaceFormDTO;
import com.ekb.knowledge.entity.WorkspaceMember;

import java.util.List;

/**
 * 知识空间服务
 */
public interface WorkspaceService {

    /** 分页查询当前用户可访问的空间 */
    PageResult<WorkspaceDTO> page(int pageNum, int pageSize);

    /** 查询空间详情 */
    WorkspaceDTO detail(Long id);

    /** 创建空间(当前用户为拥有者) */
    Long create(WorkspaceFormDTO form);

    /** 修改空间 */
    void update(Long id, WorkspaceFormDTO form);

    /** 删除空间(仅拥有者) */
    void delete(Long id);

    /** 添加成员 */
    void addMember(Long workspaceId, Long userId, Integer role);

    /** 移除成员 */
    void removeMember(Long workspaceId, Long userId);

    /** 列出空间成员 */
    List<WorkspaceMember> listMembers(Long workspaceId);

    /**
     * 校验当前用户是否为空间成员
     * @return 角色(1拥有者 2编辑者 3查看者),非成员抛 BizException
     */
    Integer checkMembership(Long workspaceId);

    /**
     * 校验是否有编辑权限(拥有者或编辑者)
     */
    void checkEditPermission(Long workspaceId);
}
