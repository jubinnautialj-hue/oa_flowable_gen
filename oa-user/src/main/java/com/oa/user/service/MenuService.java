package com.oa.user.service;

import com.oa.user.entity.SysMenu;
import com.oa.user.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final SysMenuMapper sysMenuMapper;

    public List<SysMenu> getUserMenus(Long userId) {
        List<SysMenu> allMenus = sysMenuMapper.selectMenusByUserId(userId);
        return buildMenuTree(allMenus);
    }

    public List<SysMenu> getAllMenus() {
        List<SysMenu> allMenus = sysMenuMapper.selectAllMenus();
        return buildMenuTree(allMenus);
    }

    private List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        Map<Long, List<SysMenu>> parentIdToChildren = menus.stream()
                .collect(Collectors.groupingBy(menu -> menu.getParentId() == null ? 0L : menu.getParentId()));

        menus.forEach(menu -> {
            menu.setChildren(parentIdToChildren.getOrDefault(menu.getId(), new ArrayList<>()));
        });

        return menus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0L)
                .collect(Collectors.toList());
    }
}
