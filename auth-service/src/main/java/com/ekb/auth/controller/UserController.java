package com.ekb.auth.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ekb.auth.aspect.LogOperation;
import com.ekb.auth.dto.UserDTO;
import com.ekb.auth.dto.UserFormDTO;
import com.ekb.auth.service.UserService;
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
 * 用户控制器
 */
@RestController
@RequestMapping("/api/auth/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 分页查询用户
     */
    @GetMapping
    public Result<IPage<UserDTO>> page(@RequestParam(defaultValue = "1") long pageNum,
                                      @RequestParam(defaultValue = "10") long pageSize,
                                      @RequestParam(required = false) String username,
                                      @RequestParam(required = false) Integer status,
                                      @RequestParam(required = false) Long deptId) {
        IPage<UserDTO> page = userService.page(pageNum, pageSize, username, status, deptId);
        return Result.success(page);
    }

    /**
     * 根据 ID 查询用户详情
     */
    @GetMapping("/{id}")
    public Result<UserDTO> get(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 新增用户
     */
    @LogOperation(module = "用户管理", businessType = "新增")
    @PostMapping
    public Result<Long> add(@Valid @RequestBody UserFormDTO form) {
        return Result.success(userService.add(form));
    }

    /**
     * 修改用户
     */
    @LogOperation(module = "用户管理", businessType = "修改")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody UserFormDTO form) {
        userService.update(form);
        return Result.success();
    }

    /**
     * 删除用户
     */
    @LogOperation(module = "用户管理", businessType = "删除")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    /**
     * 重置密码
     */
    @LogOperation(module = "用户管理", businessType = "重置密码")
    @PutMapping("/{id}/resetPwd")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String password) {
        userService.resetPassword(id, password);
        return Result.success();
    }

    /**
     * 分配角色
     */
    @LogOperation(module = "用户管理", businessType = "分配角色")
    @PutMapping("/{id}/roles")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return Result.success();
    }
}
