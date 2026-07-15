package com.ekb.knowledge.controller;

import com.ekb.common.result.PageResult;
import com.ekb.common.result.Result;
import com.ekb.knowledge.dto.WorkspaceDTO;
import com.ekb.knowledge.dto.WorkspaceFormDTO;
import com.ekb.knowledge.entity.WorkspaceMember;
import com.ekb.knowledge.service.WorkspaceService;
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

import java.util.List;

/**
 * 知识空间 Controller
 */
@RestController
@RequestMapping("/api/kb/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @GetMapping
    public Result<PageResult<WorkspaceDTO>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                  @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(workspaceService.page(pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<WorkspaceDTO> detail(@PathVariable Long id) {
        return Result.success(workspaceService.detail(id));
    }

    @PostMapping
    public Result<Long> create(@RequestBody @Valid WorkspaceFormDTO form) {
        return Result.success(workspaceService.create(form));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid WorkspaceFormDTO form) {
        form.setId(id);
        workspaceService.update(id, form);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        workspaceService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}/members")
    public Result<List<WorkspaceMember>> members(@PathVariable Long id) {
        return Result.success(workspaceService.listMembers(id));
    }

    @PostMapping("/{id}/members")
    public Result<Void> addMember(@PathVariable Long id,
                                  @RequestParam Long userId,
                                  @RequestParam(defaultValue = "3") Integer role) {
        workspaceService.addMember(id, userId, role);
        return Result.success();
    }

    @DeleteMapping("/{id}/members/{userId}")
    public Result<Void> removeMember(@PathVariable Long id, @PathVariable Long userId) {
        workspaceService.removeMember(id, userId);
        return Result.success();
    }
}
