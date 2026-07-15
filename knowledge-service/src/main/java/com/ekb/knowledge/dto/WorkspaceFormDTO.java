package com.ekb.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 知识空间表单 DTO
 */
@Data
public class WorkspaceFormDTO {

    private Long id;
    @NotBlank(message = "空间名称不能为空")
    private String name;
    private String description;
    /** 可见性(1公开 2私有) */
    private Integer visibility;
}
