package com.oa.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.exception.BusinessException;
import com.oa.user.entity.SysRole;
import com.oa.user.mapper.SysRoleMapper;
import com.oa.user.mapper.SysRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;

    public Map<String, Object> list(Integer pageNum, Integer pageSize, String roleName, Integer status) {
        Page<SysRole> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getDeleted, 0);
        if (StringUtils.hasText(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        if (status != null) {
            wrapper.eq(SysRole::getStatus, status);
        }
        wrapper.orderByDesc(SysRole::getCreateTime);
        
        Page<SysRole> result = sysRoleMapper.selectPage(page, wrapper);
        
        Map<String, Object> map = new HashMap<>();
        map.put("list", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }

    public List<SysRole> listAll() {
        return sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getDeleted, 0)
                        .eq(SysRole::getStatus, 1)
                        .orderByAsc(SysRole::getId)
        );
    }

    public SysRole getById(Long id) {
        return sysRoleMapper.selectById(id);
    }

    @Transactional
    public void add(SysRole role) {
        SysRole existRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, role.getRoleCode())
                        .eq(SysRole::getDeleted, 0)
        );
        if (existRole != null) {
            throw new BusinessException("角色编码已存在");
        }
        
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        role.setDeleted(0);
        
        sysRoleMapper.insert(role);
    }

    @Transactional
    public void update(SysRole role) {
        SysRole existRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, role.getRoleCode())
                        .eq(SysRole::getDeleted, 0)
                        .ne(SysRole::getId, role.getId())
        );
        if (existRole != null) {
            throw new BusinessException("角色编码已存在");
        }
        
        sysRoleMapper.updateById(role);
    }

    @Transactional
    public void delete(Long id) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setDeleted(1);
        sysRoleMapper.updateById(role);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setStatus(status);
        sysRoleMapper.updateById(role);
    }

    public List<Long> getRoleMenuIds(Long roleId) {
        return sysRoleMapper.selectMenuIdsByRoleId(roleId);
    }

    @Transactional
    public void saveRoleMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.deleteByRoleId(roleId);
        if (!CollectionUtils.isEmpty(menuIds)) {
            sysRoleMenuMapper.insertBatch(roleId, menuIds);
        }
    }
}
