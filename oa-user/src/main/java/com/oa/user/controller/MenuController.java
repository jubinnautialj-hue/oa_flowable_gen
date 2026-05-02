package com.oa.user.controller;

import com.oa.common.result.Result;
import com.oa.user.entity.SysMenu;
import com.oa.user.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜单接口")
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @Operation(summary = "获取当前用户菜单")
    @GetMapping("/user")
    public Result<List<SysMenu>> getUserMenus(@RequestHeader("X-User-Id") Long userId) {
        List<SysMenu> menus = menuService.getUserMenus(userId);
        return Result.success(menus);
    }

    @Operation(summary = "获取所有菜单")
    @GetMapping("/all")
    public Result<List<SysMenu>> getAllMenus() {
        List<SysMenu> menus = menuService.getAllMenus();
        return Result.success(menus);
    }

    @Operation(summary = "获取菜单详情")
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable(name = "id") Long id) {
        SysMenu menu = menuService.getById(id);
        return Result.success(menu);
    }

    @Operation(summary = "新增菜单")
    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        menuService.add(menu);
        return Result.success();
    }

    @Operation(summary = "更新菜单")
    @PutMapping
    public Result<Void> update(@RequestBody SysMenu menu) {
        menuService.update(menu);
        return Result.success();
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable(name = "id") Long id) {
        menuService.delete(id);
        return Result.success();
    }
}
