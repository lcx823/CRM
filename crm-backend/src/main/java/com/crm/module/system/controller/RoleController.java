package com.crm.module.system.controller;

import com.crm.common.Result;
import com.crm.module.system.dto.RolePermissionRequest;
import com.crm.module.system.service.RoleService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/roles")
    @RequirePerm("system:role")
    public Result<List<Map<String, Object>>> roles() {
        return Result.ok(roleService.list());
    }

    @GetMapping("/roles/options")
    public Result<List<Map<String, Object>>> options() {
        return Result.ok(roleService.options());
    }

    @GetMapping("/permissions")
    @RequirePerm("system:role")
    public Result<List<Map<String, Object>>> permissions() {
        return Result.ok(roleService.permissions());
    }

    @PutMapping("/roles/{id}/permissions")
    @RequirePerm("system:role")
    public Result<Void> updatePermissions(@PathVariable Long id, @RequestBody RolePermissionRequest request) {
        roleService.updatePermissions(id, request);
        return Result.ok();
    }
}
