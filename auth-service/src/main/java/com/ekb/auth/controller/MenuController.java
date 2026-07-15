package com.ekb.auth.controller;

import com.ekb.auth.aspect.LogOperation;
import com.ekb.auth.dto.MenuDTO;
import com.ekb.auth.dto.MenuTreeNode;
import com.ekb.auth.service.MenuService;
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
 * 菜单控制器
 */
@RestController
@RequestMapping("/api/auth/menus")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * 查询菜单列表
     */
    @GetMapping
    public Result<List<MenuDTO>> list() {
        return Result.success(menuService.list());
    }

    /**
     * 查询菜单树
     */
    @GetMapping("/trees")
    public Result<List<MenuTreeNode>> trees() {
        return Result.success(menuService.getMenuTree());
    }

    /**
     * 根据 ID 查询菜单
     */
    @GetMapping("/{id}")
    public Result<MenuDTO> get(@PathVariable Long id) {
        return Result.success(menuService.getById(id));
    }

    /**
     * 新增菜单
     */
    @LogOperation(module = "菜单管理", businessType = "新增")
    @PostMapping
    public Result<Long> add(@RequestBody MenuDTO dto) {
        return Result.success(menuService.add(dto));
    }

    /**
     * 修改菜单
     */
    @LogOperation(module = "菜单管理", businessType = "修改")
    @PutMapping
    public Result<Void> update(@RequestBody MenuDTO dto) {
        menuService.update(dto);
        return Result.success();
    }

    /**
     * 删除菜单
     */
    @LogOperation(module = "菜单管理", businessType = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success();
    }
}
