package com.crm.module.system.controller;

import com.crm.common.PageResult;
import com.crm.common.Result;
import com.crm.module.system.dto.UserRequest;
import com.crm.module.system.entity.SysUser;
import com.crm.module.system.service.UserService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @RequirePerm("system:user")
    public Result<PageResult<SysUser>> page(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Integer status) {
        return Result.ok(userService.page(keyword, status, page, size));
    }

    @GetMapping("/options")
    public Result<List<Map<String, Object>>> options() {
        return Result.ok(userService.options());
    }

    @GetMapping("/{id}")
    @RequirePerm("system:user")
    public Result<SysUser> get(@PathVariable Long id) {
        return Result.ok(userService.get(id));
    }

    @PostMapping
    @RequirePerm("system:user")
    public Result<SysUser> create(@Valid @RequestBody UserRequest request) {
        return Result.ok(userService.create(request));
    }

    @PutMapping("/{id}")
    @RequirePerm("system:user")
    public Result<SysUser> update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        return Result.ok(userService.update(id, request));
    }

    @PutMapping("/{id}/status")
    @RequirePerm("system:user")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("system:user")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }
}
