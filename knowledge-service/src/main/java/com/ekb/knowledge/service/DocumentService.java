package com.ekb.knowledge.service;

import com.ekb.common.result.PageResult;
import com.ekb.knowledge.dto.DocVersionDTO;
import com.ekb.knowledge.dto.DocumentDTO;
import com.ekb.knowledge.dto.DocumentFormDTO;
import com.ekb.knowledge.dto.SearchRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文档服务
 */
public interface DocumentService {

    /** 分页查询文档 */
    PageResult<DocumentDTO> page(SearchRequest req);

    /** 详情 */
    DocumentDTO detail(Long id);

    /** 新建文档 */
    Long create(DocumentFormDTO form);

    /** 修改文档(版本+1 并记录历史) */
    void update(DocumentFormDTO form);

    /** 删除文档 */
    void delete(Long id);

    /** 发布文档 */
    void publish(Long id);

    /** 收藏/取消收藏 */
    boolean toggleFavorite(Long id);

    /** 点赞 */
    void like(Long id);

    /** 增加浏览量 */
    void incrView(Long id);

    /** 上传文件并创建文档 */
    Long upload(Long workspaceId, Long categoryId, MultipartFile file) throws Exception;

    /** 查询文档历史版本 */
    List<DocVersionDTO> versions(Long id);
}
