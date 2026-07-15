package com.ekb.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 文档表单 DTO
 */
@Data
public class DocumentFormDTO {

    private Long id;
    private Long workspaceId;
    private Long categoryId;
    @NotBlank(message = "标题不能为空")
    private String title;
    private String content;
    private String summary;
    private String fileType;
}
