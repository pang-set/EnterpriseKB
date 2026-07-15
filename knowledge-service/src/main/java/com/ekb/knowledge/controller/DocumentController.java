package com.ekb.knowledge.controller;

import com.ekb.common.result.PageResult;
import com.ekb.common.result.Result;
import com.ekb.knowledge.dto.DocVersionDTO;
import com.ekb.knowledge.dto.DocumentDTO;
import com.ekb.knowledge.dto.DocumentFormDTO;
import com.ekb.knowledge.dto.SearchRequest;
import com.ekb.knowledge.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文档 Controller
 */
@RestController
@RequestMapping("/api/kb/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping
    public Result<PageResult<DocumentDTO>> page(SearchRequest req,
                                                @RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize) {
        if (req.getPageNum() == null) {
            req.setPageNum(pageNum);
        }
        if (req.getPageSize() == null) {
            req.setPageSize(pageSize);
        }
        return Result.success(documentService.page(req));
    }

    @GetMapping("/{id}")
    public Result<DocumentDTO> detail(@PathVariable Long id) {
        documentService.incrView(id);
        return Result.success(documentService.detail(id));
    }

    @PostMapping
    public Result<Long> create(@RequestBody @Valid DocumentFormDTO form) {
        return Result.success(documentService.create(form));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid DocumentFormDTO form) {
        form.setId(id);
        documentService.update(form);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return Result.success();
    }

    @PostMapping("/upload")
    public Result<Long> upload(@RequestParam("workspaceId") Long workspaceId,
                              @RequestParam(value = "categoryId", required = false) Long categoryId,
                              @RequestParam("file") MultipartFile file) throws Exception {
        return Result.success(documentService.upload(workspaceId, categoryId, file));
    }

    @GetMapping("/{id}/versions")
    public Result<List<DocVersionDTO>> versions(@PathVariable Long id) {
        return Result.success(documentService.versions(id));
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        documentService.publish(id);
        return Result.success();
    }

    @PostMapping("/{id}/favorite")
    public Result<Boolean> favorite(@PathVariable Long id) {
        return Result.success(documentService.toggleFavorite(id));
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id) {
        documentService.like(id);
        return Result.success();
    }
}
