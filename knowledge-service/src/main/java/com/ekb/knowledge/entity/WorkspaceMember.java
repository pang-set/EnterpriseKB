package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 空间成员
 */
@Data
@TableName("kb_workspace_member")
public class WorkspaceMember {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workspaceId;
    private Long userId;
    /** 角色(1拥有者 2编辑者 3查看者) */
    private Integer role;
    private LocalDateTime joinedAt;
}
