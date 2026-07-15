package com.ekb.auth.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.aspect.LogOperation;
import com.ekb.auth.dto.RoleDTO;
import com.ekb.auth.dto.RoleFormDTO;
import com.ekb.auth.service.RoleService;
import com.ekb.common.result.Result;
import jakarta.validation.Valid;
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
 * 角色控制器
 */
@RestController
@RequestMapping("/api/auth/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * 分页查询角色
     */
    @GetMapping
    public Result<IPage<RoleDTO>> page(@RequestParam(defaultValue = "1") long pageNum,
                                       @RequestParam(defaultValue = "10") long pageSize,
                                       @RequestParam(required = false) String name) {
        return Result.success(roleService.page(pageNum, pageSize, name));
    }

    /**
     * 查询全部启用角色(下拉选择用)
     */
    @GetMapping("/all")
    public Result<List<RoleDTO>> listAll() {
        return Result.success(roleService.listAll());
    }

    /**
     * 根据 ID 查询角色
     */
    @GetMapping("/{id}")
    public Result<RoleDTO> get(@PathVariable Long id) {
        return Result.success(roleService.getById(id));
    }

    /**
     * 新增角色
     */
    @LogOperation(module = "角色管理", businessType = "新增")
    @PostMapping
    public Result<Long> add(@Valid @RequestBody RoleFormDTO form) {
        return Result.success(roleService.add(form));
    }

    /**
     * 修改角色
     */
    @LogOperation(module = "角色管理", businessType = "修改")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody RoleFormDTO form) {
        roleService.update(form);
        return Result.success();
    }

    /**
     * 删除角色
     */
    @LogOperation(module = "角色管理", businessType = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }

    /**
     * 分配菜单
     */
    @LogOperation(module = "角色管理", businessType = "分配菜单")
    @PutMapping("/{id}/menus")
    public Result<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        roleService.saveRoleMenu(id, menuIds);
        return Result.success();
    }

    /**
     * 查询角色已分配菜单 ID
     */
    @GetMapping("/{id}/menus")
    public Result<List<Long>> getRoleMenuIds(@PathVariable Long id) {
        return Result.success(roleService.getRoleMenuIds(id));
    }
}
