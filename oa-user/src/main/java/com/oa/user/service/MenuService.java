package com.oa.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.common.exception.BusinessException;
import com.oa.user.entity.SysMenu;
import com.oa.user.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public SysMenu getById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    @Transactional
    public void add(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getSort() == null) {
            menu.setSort(0);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        if (menu.getVisible() == null) {
            menu.setVisible(1);
        }
        menu.setDeleted(0);
        sysMenuMapper.insert(menu);
    }

    @Transactional
    public void update(SysMenu menu) {
        SysMenu existMenu = sysMenuMapper.selectById(menu.getId());
        if (existMenu == null) {
            throw new BusinessException("菜单不存在");
        }
        sysMenuMapper.updateById(menu);
    }

    @Transactional
    public void delete(Long id) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }
        
        List<SysMenu> children = sysMenuMapper.selectList(
                new LambdaQueryWrapper<SysMenu>()
                        .eq(SysMenu::getParentId, id)
                        .eq(SysMenu::getDeleted, 0)
        );
        if (!children.isEmpty()) {
            throw new BusinessException("存在子菜单，无法删除");
        }
        
        menu.setDeleted(1);
        sysMenuMapper.updateById(menu);
    }

    private List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }
        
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
