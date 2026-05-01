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
@RequestMapping("/api/user/menu")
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
}
