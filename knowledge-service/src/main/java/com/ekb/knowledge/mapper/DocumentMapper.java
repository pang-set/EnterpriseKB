package com.ekb.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ekb.knowledge.dto.DocumentDTO;
import com.ekb.knowledge.dto.SearchRequest;
import com.ekb.knowledge.entity.Document;
import org.apache.ibatis.annotations.Param;

/**
 * 文档 Mapper,包含联表查询作者名/分类名
 */
public interface DocumentMapper extends BaseMapper<Document> {

    /**
     * 分页查询文档列表(联表查询作者名、分类名)
     */
    IPage<DocumentDTO> selectDocPage(Page<DocumentDTO> page, @Param("req") SearchRequest req);
}
