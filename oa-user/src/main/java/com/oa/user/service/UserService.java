package com.oa.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.exception.BusinessException;
import com.oa.user.entity.SysRole;
import com.oa.user.entity.SysUser;
import com.oa.user.mapper.SysRoleMapper;
import com.oa.user.mapper.SysUserMapper;
import com.oa.user.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;

    public Map<String, Object> list(Integer pageNum, Integer pageSize, String username, String nickname, Integer status) {
        Page<SysUser> page = new Page<>(pageNum != null ? pageNum : 1, pageSize != null ? pageSize : 10);
        
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(nickname)) {
            wrapper.like(SysUser::getNickname, nickname);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        
        Page<SysUser> result = sysUserMapper.selectPage(page, wrapper);
        
        Map<String, Object> map = new HashMap<>();
        map.put("list", result.getRecords());
        map.put("total", result.getTotal());
        return map;
    }

    public SysUser getById(Long id) {
        return sysUserMapper.selectById(id);
    }

    @Transactional
    public void add(SysUser user) {
        SysUser existUser = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, user.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(passwordEncoder.encode("123456"));
        }
        
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        user.setDeleted(0);
        
        sysUserMapper.insert(user);
        
        if (!CollectionUtils.isEmpty(user.getRoleIds())) {
            sysUserRoleMapper.insertBatch(user.getId(), user.getRoleIds());
        }
    }

    @Transactional
    public void update(SysUser user) {
        SysUser existUser = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, user.getUsername())
                        .eq(SysUser::getDeleted, 0)
                        .ne(SysUser::getId, user.getId())
        );
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null);
        }
        
        sysUserMapper.updateById(user);
        
        sysUserRoleMapper.deleteByUserId(user.getId());
        if (!CollectionUtils.isEmpty(user.getRoleIds())) {
            sysUserRoleMapper.insertBatch(user.getId(), user.getRoleIds());
        }
    }

    @Transactional
    public void delete(Long id) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setDeleted(1);
        sysUserMapper.updateById(user);
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        sysUserMapper.updateById(user);
    }

    @Transactional
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(user);
    }

    @Transactional
    public void resetPassword(Long id) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode("123456"));
        sysUserMapper.updateById(user);
    }

    public List<SysRole> getUserRoles(Long userId) {
        return sysRoleMapper.selectRolesByUserId(userId);
    }
}
