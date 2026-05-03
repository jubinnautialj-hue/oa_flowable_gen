package com.oa.user.controller;

import com.oa.common.result.Result;
import com.oa.user.entity.SysRole;
import com.oa.user.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "角色管理接口")
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "获取角色列表")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false, name = "pageNum") Integer pageNum,
            @RequestParam(required = false, name = "pageSize") Integer pageSize,
            @RequestParam(required = false, name = "roleName") String roleName,
            @RequestParam(required = false, name = "status") Integer status) {
        Map<String, Object> result = roleService.list(pageNum, pageSize, roleName, status);
        return Result.success(result);
    }

    @Operation(summary = "获取所有角色")
    @GetMapping("/all")
    public Result<List<SysRole>> listAll() {
        List<SysRole> roles = roleService.listAll();
        return Result.success(roles);
    }

    @Operation(summary = "获取角色详情")
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable(name = "id") Long id) {
        SysRole role = roleService.getById(id);
        return Result.success(role);
    }

    @Operation(summary = "新增角色")
    @PostMapping
    public Result<Void> add(@RequestBody SysRole role) {
        roleService.add(role);
        return Result.success();
    }

    @Operation(summary = "更新角色")
    @PutMapping
    public Result<Void> update(@RequestBody SysRole role) {
        roleService.update(role);
        return Result.success();
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable(name = "id") Long id) {
        roleService.delete(id);
        return Result.success();
    }

    @Operation(summary = "更新角色状态")
    @PutMapping("/status/{id}")
    public Result<Void> updateStatus(@PathVariable(name = "id") Long id, @RequestParam(name = "status") Integer status) {
        roleService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "获取角色菜单ID列表")
    @GetMapping("/menu-ids/{roleId}")
    public Result<List<Long>> getRoleMenuIds(@PathVariable(name = "roleId") Long roleId) {
        List<Long> menuIds = roleService.getRoleMenuIds(roleId);
        return Result.success(menuIds);
    }

    @Operation(summary = "保存角色菜单权限")
    @PostMapping("/menus/{roleId}")
    public Result<Void> saveRoleMenus(@PathVariable(name = "roleId") Long roleId, @RequestBody List<Long> menuIds) {
        roleService.saveRoleMenus(roleId, menuIds);
        return Result.success();
    }
}
