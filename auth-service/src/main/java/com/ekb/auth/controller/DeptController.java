package com.ekb.auth.controller;

import com.ekb.auth.aspect.LogOperation;
import com.ekb.auth.dto.DeptDTO;
import com.ekb.auth.service.DeptService;
import com.ekb.common.result.Result;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 部门控制器
 */
@RestController
@RequestMapping("/api/auth/depts")
public class DeptController {

    private final DeptService deptService;

    public DeptController(DeptService deptService) {
        this.deptService = deptService;
    }

    /**
     * 查询部门列表(树形由前端构建)
     */
    @GetMapping
    public Result<List<DeptDTO>> list() {
        return Result.success(deptService.list());
    }

    /**
     * 根据 ID 查询部门
     */
    @GetMapping("/{id}")
    public Result<DeptDTO> get(@PathVariable Long id) {
        return Result.success(deptService.getById(id));
    }

    /**
     * 新增部门
     */
    @LogOperation(module = "部门管理", businessType = "新增")
    @PostMapping
    public Result<Long> add(@RequestBody DeptDTO dto) {
        return Result.success(deptService.add(dto));
    }

    /**
     * 修改部门
     */
    @LogOperation(module = "部门管理", businessType = "修改")
    @PutMapping
    public Result<Void> update(@RequestBody DeptDTO dto) {
        deptService.update(dto);
        return Result.success();
    }

    /**
     * 删除部门
     */
    @LogOperation(module = "部门管理", businessType = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        deptService.delete(id);
        return Result.success();
    }
}
