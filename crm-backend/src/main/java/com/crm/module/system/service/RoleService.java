package com.crm.module.system.service;

import com.crm.common.BizException;
import com.crm.module.auth.service.AuthService;
import com.crm.module.system.dto.RolePermissionRequest;
import com.crm.module.system.entity.SysPermission;
import com.crm.module.system.entity.SysRole;
import com.crm.module.system.mapper.RolePermissionMapper;
import com.crm.module.system.mapper.SysPermissionMapper;
import com.crm.module.system.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final AuthService authService;

    public List<Map<String, Object>> list() {
        List<SysRole> roles = roleMapper.selectList(null);
        return roles.stream().map(role -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", role.getId());
            map.put("roleName", role.getRoleName());
            map.put("roleCode", role.getRoleCode());
            map.put("description", role.getDescription());
            map.put("permissionIds", rolePermissionMapper.selectPermissionIds(role.getId()));
            return map;
        }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> options() {
        return roleMapper.selectList(null).stream().map(role -> Map.<String, Object>of(
                "id", role.getId(),
                "roleName", role.getRoleName(),
                "roleCode", role.getRoleCode()
        )).collect(Collectors.toList());
    }

    public List<Map<String, Object>> permissions() {
        List<SysPermission> all = permissionMapper.selectList(null);
        Map<String, List<SysPermission>> grouped = all.stream()
                .collect(Collectors.groupingBy(SysPermission::getModule, LinkedHashMap::new, Collectors.toList()));
        List<Map<String, Object>> result = new ArrayList<>();
        grouped.forEach((module, items) -> {
            Map<String, Object> group = new LinkedHashMap<>();
            group.put("module", module);
            group.put("items", items);
            result.add(group);
        });
        return result;
    }

    @Transactional
    public void updatePermissions(Long roleId, RolePermissionRequest request) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        if ("ADMIN".equals(role.getRoleCode())) {
            throw new BizException("系统管理员角色拥有全部权限，不允许修改");
        }
        rolePermissionMapper.deleteByRoleId(roleId);
        if (request.getPermissionIds() != null) {
            request.getPermissionIds().forEach(pid -> rolePermissionMapper.insert(roleId, pid));
        }
    }
}
