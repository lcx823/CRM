package com.crm.module.marketing.controller;

import com.crm.common.PageResult;
import com.crm.common.Result;
import com.crm.module.customer.entity.Customer;
import com.crm.module.marketing.entity.Clue;
import com.crm.module.marketing.service.ClueService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clues")
@RequiredArgsConstructor
public class ClueController {

    private final ClueService clueService;

    @GetMapping
    @RequirePerm("marketing:view")
    public Result<PageResult<Clue>> page(@RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String source) {
        return Result.ok(clueService.page(keyword, status, source, page, size));
    }

    @PostMapping
    @RequirePerm("marketing:edit")
    public Result<Clue> create(@RequestBody Clue body) {
        return Result.ok(clueService.create(body));
    }

    @PutMapping("/{id}")
    @RequirePerm("marketing:edit")
    public Result<Clue> update(@PathVariable Long id, @RequestBody Clue body) {
        return Result.ok(clueService.update(id, body));
    }

    @DeleteMapping("/{id}")
    @RequirePerm("marketing:edit")
    public Result<Void> delete(@PathVariable Long id) {
        clueService.delete(id);
        return Result.ok();
    }

    @PostMapping("/{id}/convert")
    @RequirePerm("marketing:edit")
    public Result<Customer> convert(@PathVariable Long id) {
        return Result.ok(clueService.convert(id));
    }
}
