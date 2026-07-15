package com.ekb.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 文档-标签关联(联合主键)
 */
@Data
@TableName("kb_doc_label")
public class DocLabel {

    private Long docId;
    private Long labelId;
}
