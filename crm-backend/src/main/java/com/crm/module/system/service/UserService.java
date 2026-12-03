package com.crm.module.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.BizException;
import com.crm.common.PageResult;
import com.crm.module.system.dto.UserRequest;
import com.crm.module.system.entity.SysRole;
import com.crm.module.system.entity.SysUser;
import com.crm.module.system.mapper.SysRoleMapper;
import com.crm.module.system.mapper.SysUserMapper;
import com.crm.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<SysUser> page(String keyword, Integer status, long page, long size) {
        IPage<SysUser> result = userMapper.selectPage(new Page<>(page, size),
                Wrappers.<SysUser>lambdaQuery()
                        .and(StringUtils.hasText(keyword), w -> w
                                .like(SysUser::getUsername, keyword)
                                .or().like(SysUser::getRealName, keyword)
                                .or().like(SysUser::getPhone, keyword))
                        .eq(status != null, SysUser::getStatus, status)
                        .orderByAsc(SysUser::getId));
        Map<Long, SysRole> roles = roleMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysRole::getId, Function.identity()));
        result.getRecords().forEach(u -> {
            SysRole role = roles.get(u.getRoleId());
            if (role != null) {
                u.setRoleName(role.getRoleName());
                u.setRoleCode(role.getRoleCode());
            }
            u.setPassword(null);
        });
        return PageResult.of(result);
    }

    public List<Map<String, Object>> options() {
        return userMapper.selectList(Wrappers.<SysUser>lambdaQuery()
                        .eq(SysUser::getStatus, 1).orderByAsc(SysUser::getId)).stream()
                .map(u -> Map.<String, Object>of("id", u.getId(), "realName", u.getRealName(),
                        "username", u.getUsername(), "roleId", u.getRoleId()))
                .collect(Collectors.toList());
    }

    public SysUser create(UserRequest request) {
        Long exists = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, request.getUsername()));
        if (exists != null && exists > 0) {
            throw new BizException("登录账号已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setRealName(request.getRealName());
        user.setRoleId(request.getRoleId());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        user.setPassword(passwordEncoder.encode(StringUtils.hasText(request.getPassword())
                ? request.getPassword() : "123456"));
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }

    public SysUser update(Long id, UserRequest request) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        Long exists = userMapper.selectCount(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, request.getUsername())
                .ne(SysUser::getId, id));
        if (exists != null && exists > 0) {
            throw new BizException("登录账号已存在");
        }
        user.setUsername(request.getUsername());
        user.setRealName(request.getRealName());
        user.setRoleId(request.getRoleId());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        userMapper.updateById(user);
        user.setPassword(null);
        return user;
    }

    public void updateStatus(Long id, Integer status) {
        if (id.equals(UserContext.userId()) && status != null && status != 1) {
            throw new BizException("不能停用当前登录账号");
        }
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    public void delete(Long id) {
        if (id.equals(UserContext.userId())) {
            throw new BizException("不能删除当前登录账号");
        }
        userMapper.deleteById(id);
    }

    public SysUser get(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }
}
