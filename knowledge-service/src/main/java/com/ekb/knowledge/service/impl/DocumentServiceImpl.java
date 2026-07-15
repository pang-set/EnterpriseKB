package com.ekb.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.PageResult;
import com.ekb.common.result.ResultCode;
import com.ekb.common.security.UserContextHolder;
import com.ekb.knowledge.dto.DocVersionDTO;
import com.ekb.knowledge.dto.DocumentDTO;
import com.ekb.knowledge.dto.DocumentFormDTO;
import com.ekb.knowledge.dto.SearchRequest;
import com.ekb.knowledge.entity.DocVersion;
import com.ekb.knowledge.entity.Document;
import com.ekb.knowledge.entity.Favorite;
import com.ekb.knowledge.mapper.DocVersionMapper;
import com.ekb.knowledge.mapper.DocumentMapper;
import com.ekb.knowledge.mapper.FavoriteMapper;
import com.ekb.knowledge.service.DocProcessService;
import com.ekb.knowledge.service.DocumentService;
import com.ekb.knowledge.service.MinioService;
import com.ekb.knowledge.service.WorkspaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentMapper documentMapper;
    private final DocVersionMapper docVersionMapper;
    private final FavoriteMapper favoriteMapper;
    private final WorkspaceService workspaceService;
    private final MinioService minioService;
    private final DocProcessService docProcessService;

    @Override
    public PageResult<DocumentDTO> page(SearchRequest req) {
        // 校验空间成员
        if (req.getWorkspaceId() != null) {
            workspaceService.checkMembership(req.getWorkspaceId());
        }
        req.setCurrentUserId(UserContextHolder.currentUserId());
        Page<DocumentDTO> page = new Page<>(req.getPageNum(), req.getPageSize());
        var result = documentMapper.selectDocPage(page, req);
        // 填充收藏标识
        Long userId = UserContextHolder.currentUserId();
        for (DocumentDTO dto : result.getRecords()) {
            if (dto.getAuthorId() != null) {
                dto.setAuthorName("用户" + dto.getAuthorId());
            }
            Long favCount = favoriteMapper.selectCount(
                    new LambdaQueryWrapper<Favorite>()
                            .eq(Favorite::getDocId, dto.getId())
                            .eq(Favorite::getUserId, userId));
            dto.setFavorited(favCount > 0);
        }
        return PageResult.of(result.getTotal(), result.getRecords());
    }

    @Override
    public DocumentDTO detail(Long id) {
        Document doc = documentMapper.selectById(id);
        if (doc == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkMembership(doc.getWorkspaceId());
        DocumentDTO dto = new DocumentDTO();
        BeanUtils.copyProperties(doc, dto);
        dto.setAuthorName("用户" + doc.getAuthorId());
        Long userId = UserContextHolder.currentUserId();
        Long favCount = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getDocId, id)
                        .eq(Favorite::getUserId, userId));
        dto.setFavorited(favCount > 0);
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(DocumentFormDTO form) {
        workspaceService.checkEditPermission(form.getWorkspaceId());
        Document doc = new Document();
        BeanUtils.copyProperties(form, doc);
        doc.setAuthorId(UserContextHolder.currentUserId());
        doc.setStatus(0);
        doc.setViewCount(0);
        doc.setLikeCount(0);
        doc.setVersion(1);
        doc.setVectorStatus(0);
        doc.setCreatedAt(LocalDateTime.now());
        doc.setUpdatedAt(LocalDateTime.now());
        documentMapper.insert(doc);
        return doc.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(DocumentFormDTO form) {
        if (form.getId() == null) {
            throw new BizException(ResultCode.PARAM_ERROR);
        }
        Document exist = documentMapper.selectById(form.getId());
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkEditPermission(exist.getWorkspaceId());

        // 保存历史版本(版本号为修改前版本)
        DocVersion version = new DocVersion();
        version.setDocId(exist.getId());
        version.setVersionNo(exist.getVersion());
        version.setContent(exist.getContent());
        version.setModifierId(UserContextHolder.currentUserId());
        version.setCreatedAt(LocalDateTime.now());
        docVersionMapper.insert(version);

        // 更新文档,版本+1
        Document update = new Document();
        update.setId(exist.getId());
        update.setTitle(form.getTitle());
        update.setContent(form.getContent());
        update.setSummary(form.getSummary());
        if (form.getCategoryId() != null) {
            update.setCategoryId(form.getCategoryId());
        }
        update.setVersion(exist.getVersion() + 1);
        update.setUpdatedAt(LocalDateTime.now());
        documentMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Document exist = documentMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkEditPermission(exist.getWorkspaceId());
        documentMapper.deleteById(id);
        // 删除版本
        docVersionMapper.delete(new LambdaQueryWrapper<DocVersion>().eq(DocVersion::getDocId, id));
        // 删除 MinIO 文件
        if (StringUtils.hasText(exist.getFilePath())) {
            try {
                minioService.deleteFile(exist.getFilePath());
            } catch (Exception e) {
                log.warn("删除 MinIO 文件失败 {}: {}", exist.getFilePath(), e.getMessage());
            }
        }
        // 删除收藏
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>().eq(Favorite::getDocId, id));
    }

    @Override
    public void publish(Long id) {
        Document exist = documentMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkEditPermission(exist.getWorkspaceId());
        Document update = new Document();
        update.setId(id);
        update.setStatus(1);
        update.setUpdatedAt(LocalDateTime.now());
        documentMapper.updateById(update);
    }

    @Override
    public boolean toggleFavorite(Long id) {
        Document exist = documentMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkMembership(exist.getWorkspaceId());
        Long userId = UserContextHolder.currentUserId();
        Favorite fav = favoriteMapper.selectOne(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getDocId, id));
        if (fav != null) {
            favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getDocId, id));
            return false;
        } else {
            Favorite f = new Favorite();
            f.setUserId(userId);
            f.setDocId(id);
            f.setCreatedAt(LocalDateTime.now());
            favoriteMapper.insert(f);
            return true;
        }
    }

    @Override
    public void like(Long id) {
        Document exist = documentMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkMembership(exist.getWorkspaceId());
        // 简单 +1,实际项目可用 Redis 防重复点赞
        Document update = new Document();
        update.setId(id);
        update.setLikeCount(exist.getLikeCount() + 1);
        documentMapper.updateById(update);
    }

    @Override
    public void incrView(Long id) {
        Document exist = documentMapper.selectById(id);
        if (exist == null) {
            return;
        }
        Document update = new Document();
        update.setId(id);
        update.setViewCount(exist.getViewCount() + 1);
        documentMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long upload(Long workspaceId, Long categoryId, MultipartFile file) throws Exception {
        workspaceService.checkEditPermission(workspaceId);
        // 上传到 MinIO
        String objectName = "docs/" + workspaceId + "/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        String filePath = minioService.uploadFile("ekb-docs", objectName, file);

        // 保存文档记录
        Document doc = new Document();
        doc.setWorkspaceId(workspaceId);
        doc.setCategoryId(categoryId);
        doc.setTitle(file.getOriginalFilename());
        doc.setFilePath(filePath);
        doc.setFileType(StringUtils.getFilenameExtension(file.getOriginalFilename()));
        doc.setStatus(0);
        doc.setAuthorId(UserContextHolder.currentUserId());
        doc.setViewCount(0);
        doc.setLikeCount(0);
        doc.setVersion(1);
        doc.setVectorStatus(0);
        doc.setCreatedAt(LocalDateTime.now());
        doc.setUpdatedAt(LocalDateTime.now());
        documentMapper.insert(doc);

        // 异步处理:Tika 解析 → 向量化 → 入 ES
        docProcessService.sendProcessMessage(doc.getId());
        return doc.getId();
    }

    @Override
    public List<DocVersionDTO> versions(Long id) {
        Document exist = documentMapper.selectById(id);
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        workspaceService.checkMembership(exist.getWorkspaceId());
        List<DocVersion> list = docVersionMapper.selectList(
                new LambdaQueryWrapper<DocVersion>()
                        .eq(DocVersion::getDocId, id)
                        .orderByDesc(DocVersion::getVersionNo));
        return list.stream().map(v -> {
            DocVersionDTO dto = new DocVersionDTO();
            BeanUtils.copyProperties(v, dto);
            dto.setModifierName("用户" + v.getModifierId());
            return dto;
        }).toList();
    }
}
