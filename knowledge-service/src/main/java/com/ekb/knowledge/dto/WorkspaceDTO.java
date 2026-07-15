package com.ekb.knowledge.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识空间展示 DTO
 */
@Data
public class WorkspaceDTO {

    private Long id;
    private String name;
    private String description;
    private Long ownerId;
    private String ownerName;
    private Integer visibility;
    /** 当前用户在该空间的角色(null 表示非成员) */
    private Integer currentRole;
    private Integer memberCount;
    private Integer docCount;
    private LocalDateTime createdAt;
}
