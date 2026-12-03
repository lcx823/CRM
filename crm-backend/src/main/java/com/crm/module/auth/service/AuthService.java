package com.crm.module.auth.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.crm.common.BizException;
import com.crm.module.auth.dto.LoginRequest;
import com.crm.module.system.entity.SysPermission;
import com.crm.module.system.entity.SysRole;
import com.crm.module.system.entity.SysUser;
import com.crm.module.system.mapper.RolePermissionMapper;
import com.crm.module.system.mapper.SysPermissionMapper;
import com.crm.module.system.mapper.SysRoleMapper;
import com.crm.module.system.mapper.SysUserMapper;
import com.crm.security.JwtUtil;
import com.crm.security.LoginUser;
import com.crm.security.TokenStore;
import com.crm.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenStore tokenStore;

    public Map<String, Object> login(LoginRequest request) {
        SysUser user = userMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(401, "账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(403, "该账号已停用，或员工已办理离职");
        }
        SysRole role = roleMapper.selectById(user.getRoleId());
        if (role == null) {
            throw new BizException(403, "账号未绑定角色，请联系管理员");
        }
        Set<String> permissions = loadPermissions(role.getId());

        LoginUser loginUser = new LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealName(user.getRealName());
        loginUser.setRoleId(role.getId());
        loginUser.setRoleCode(role.getRoleCode());
        loginUser.setRoleName(role.getRoleName());
        loginUser.setPermissions(permissions);

        String token = jwtUtil.createToken(user.getId(), user.getUsername());
        tokenStore.save(token, loginUser, jwtUtil.getExpireSeconds());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("expireSeconds", jwtUtil.getExpireSeconds());
        result.put("user", loginUser);
        return result;
    }

    public Set<String> loadPermissions(Long roleId) {
        List<Long> permissionIds = rolePermissionMapper.selectPermissionIds(roleId);
        if (permissionIds.isEmpty()) {
            return Set.of();
        }
        return permissionMapper.selectBatchIds(permissionIds).stream()
                .map(SysPermission::getPermCode)
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    public LoginUser currentUser() {
        LoginUser user = UserContext.get();
        if (user == null) {
            throw new BizException(401, "登录已失效，请重新登录");
        }
        return user;
    }

    public Map<String, Object> me() {
        LoginUser user = currentUser();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", user);
        return data;
    }

    public void logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            tokenStore.remove(token.substring(7));
        }
    }
}
