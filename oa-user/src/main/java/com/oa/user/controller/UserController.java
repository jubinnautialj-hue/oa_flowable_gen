package com.oa.user.controller;

import com.oa.common.result.Result;
import com.oa.user.entity.SysRole;
import com.oa.user.entity.SysUser;
import com.oa.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "用户管理接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取用户列表")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false, name = "pageNum") Integer pageNum,
            @RequestParam(required = false, name = "pageSize") Integer pageSize,
            @RequestParam(required = false, name = "username") String username,
            @RequestParam(required = false, name = "nickname") String nickname,
            @RequestParam(required = false, name = "status") Integer status) {
        Map<String, Object> result = userService.list(pageNum, pageSize, username, nickname, status);
        return Result.success(result);
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable(name = "id") Long id) {
        SysUser user = userService.getById(id);
        return Result.success(user);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info/detail")
    public Result<SysUser> getCurrentUser(@RequestHeader("X-User-Id") Long userId) {
        SysUser user = userService.getById(userId);
        user.setPassword(null);
        return Result.success(user);
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        userService.add(user);
        return Result.success();
    }

    @Operation(summary = "更新用户")
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        userService.update(user);
        return Result.success();
    }

    @Operation(summary = "更新当前用户信息")
    @PutMapping("/info")
    public Result<Void> updateCurrentUser(@RequestHeader("X-User-Id") Long userId, @RequestBody SysUser user) {
        user.setId(userId);
        user.setPassword(null);
        userService.update(user);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable(name = "id") Long id) {
        userService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新用户状态")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable(name = "id") Long id, @RequestParam(name = "status") Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "修改当前用户密码")
    @PutMapping("/password")
    public Result<Void> updatePassword(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(name = "oldPassword") String oldPassword,
            @RequestParam(name = "newPassword") String newPassword) {
        userService.updatePassword(userId, oldPassword, newPassword);
        return Result.success();
    }

    @Operation(summary = "重置用户密码")
    @PutMapping("/reset-password/{id}")
    public Result<Void> resetPassword(@PathVariable(name = "id") Long id) {
        userService.resetPassword(id);
        return Result.success();
    }

    @Operation(summary = "获取用户角色列表")
    @GetMapping("/roles/{userId}")
    public Result<List<SysRole>> getUserRoles(@PathVariable(name = "userId") Long userId) {
        List<SysRole> roles = userService.getUserRoles(userId);
        return Result.success(roles);
    }
}
