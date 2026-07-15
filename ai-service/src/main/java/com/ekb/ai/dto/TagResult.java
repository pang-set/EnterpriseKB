package com.ekb.ai.dto;

import lombok.Data;

import java.util.List;

/**
 * 标签结果(结构化输出)
 */
@Data
public class TagResult {

    /** 标签列表 */
    private List<String> tags;
}
