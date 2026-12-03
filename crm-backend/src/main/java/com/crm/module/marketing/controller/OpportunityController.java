package com.crm.module.marketing.controller;

import com.crm.common.PageResult;
import com.crm.common.Result;
import com.crm.module.marketing.entity.Opportunity;
import com.crm.module.marketing.service.OpportunityService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/opportunities")
@RequiredArgsConstructor
public class OpportunityController {

    private final OpportunityService opportunityService;

    @GetMapping
    @RequirePerm("marketing:view")
    public Result<PageResult<Opportunity>> page(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String stage,
                                                @RequestParam(required = false) Long ownerId) {
        return Result.ok(opportunityService.page(keyword, stage, ownerId, page, size));
    }

    @GetMapping("/options")
    public Result<List<Map<String, Object>>> options() {
        return Result.ok(opportunityService.options());
    }

    @PostMapping
    @RequirePerm("marketing:edit")
    public Result<Opportunity> create(@RequestBody Opportunity body) {
        return Result.ok(opportunityService.create(body));
    }

    @PutMapping("/{id}")
    @RequirePerm("marketing:edit")
    public Result<Opportunity> update(@PathVariable Long id, @RequestBody Opportunity body) {
        return Result.ok(opportunityService.update(id, body));
    }

    @PutMapping("/{id}/stage")
    @RequirePerm("marketing:edit")
    public Result<Opportunity> updateStage(@PathVariable Long id, @RequestParam String stage) {
        return Result.ok(opportunityService.updateStage(id, stage));
    }

    @DeleteMapping("/{id}")
    @RequirePerm("marketing:edit")
    public Result<Void> delete(@PathVariable Long id) {
        opportunityService.delete(id);
        return Result.ok();
    }
}
