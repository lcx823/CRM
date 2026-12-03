package com.crm.module.customer.controller;

import com.crm.common.PageResult;
import com.crm.common.Result;
import com.crm.module.customer.dto.CustomerQuery;
import com.crm.module.customer.dto.FollowRequest;
import com.crm.module.customer.dto.TransferRequest;
import com.crm.module.customer.entity.Customer;
import com.crm.module.customer.entity.FollowRecord;
import com.crm.module.customer.entity.TransferLog;
import com.crm.module.customer.service.CustomerService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @RequirePerm("customer:view")
    public Result<PageResult<Customer>> page(CustomerQuery query) {
        return Result.ok(customerService.page(query));
    }

    @GetMapping("/options")
    public Result<List<Map<String, Object>>> options() {
        return Result.ok(customerService.options());
    }

    @GetMapping("/transfer-logs")
    @RequirePerm("customer:view")
    public Result<List<TransferLog>> transferLogs() {
        return Result.ok(customerService.transferLogs());
    }

    @GetMapping("/departed-owners")
    @RequirePerm("customer:transfer")
    public Result<Map<String, Object>> departedOwners() {
        return Result.ok(customerService.departedOwners());
    }

    @GetMapping("/{id}")
    @RequirePerm("customer:view")
    public Result<Customer> detail(@PathVariable Long id) {
        return Result.ok(customerService.detail(id));
    }

    @PostMapping
    @RequirePerm("customer:edit")
    public Result<Customer> create(@RequestBody Customer customer) {
        return Result.ok(customerService.create(customer));
    }

    @PutMapping("/{id}")
    @RequirePerm("customer:edit")
    public Result<Customer> update(@PathVariable Long id, @RequestBody Customer customer) {
        return Result.ok(customerService.update(id, customer));
    }

    @DeleteMapping("/{id}")
    @RequirePerm("customer:delete")
    public Result<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return Result.ok();
    }

    @GetMapping("/{id}/follows")
    @RequirePerm("customer:view")
    public Result<List<FollowRecord>> follows(@PathVariable Long id) {
        return Result.ok(customerService.follows(id));
    }

    @PostMapping("/{id}/follows")
    @RequirePerm("customer:edit")
    public Result<FollowRecord> addFollow(@PathVariable Long id, @Valid @RequestBody FollowRequest request) {
        request.setCustomerId(id);
        return Result.ok(customerService.addFollow(request));
    }

    @PutMapping("/transfer")
    @RequirePerm("customer:transfer")
    public Result<Map<String, Object>> transfer(@RequestBody TransferRequest request) {
        int count = customerService.transfer(request);
        return Result.ok(Map.of("count", count));
    }
}
