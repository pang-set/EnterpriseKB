package com.ekb.auth.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门展示对象
 */
@Data
public class DeptDTO {

    private Long id;

    private Long parentId;

    private String ancestors;

    private String name;

    private Integer sort;

    private String leader;

    private Integer status;

    private LocalDateTime createdAt;
}
