package com.crm.module.system.controller;

import com.crm.common.Result;
import com.crm.module.system.entity.SysDict;
import com.crm.module.system.service.DictService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dicts")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    @GetMapping
    public Result<List<SysDict>> list(@RequestParam(required = false) String type,
                                      @RequestParam(required = false) String keyword) {
        return Result.ok(dictService.list(type, keyword));
    }

    @GetMapping("/grouped")
    public Result<Map<String, List<SysDict>>> grouped() {
        return Result.ok(dictService.grouped());
    }

    @PostMapping
    @RequirePerm("system:dict")
    public Result<SysDict> create(@RequestBody SysDict dict) {
        return Result.ok(dictService.create(dict));
    }

    @PutMapping("/{id}")
    @RequirePerm("system:dict")
    public Result<SysDict> update(@PathVariable Long id, @RequestBody SysDict dict) {
        return Result.ok(dictService.update(id, dict));
    }

    @DeleteMapping("/{id}")
    @RequirePerm("system:dict")
    public Result<Void> delete(@PathVariable Long id) {
        dictService.delete(id);
        return Result.ok();
    }
}
