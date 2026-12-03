package com.crm.module.service.controller;

import com.crm.common.PageResult;
import com.crm.common.Result;
import com.crm.module.service.dto.ServiceActionRequest;
import com.crm.module.service.entity.ServiceLog;
import com.crm.module.service.entity.ServiceTicket;
import com.crm.module.service.service.ServiceTicketService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceTicketController {

    private final ServiceTicketService ticketService;

    @GetMapping
    @RequirePerm("service:view")
    public Result<PageResult<ServiceTicket>> page(@RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String serviceType,
                                                  @RequestParam(required = false) Long assigneeId) {
        return Result.ok(ticketService.page(keyword, status, serviceType, assigneeId, page, size));
    }

    @GetMapping("/{id}")
    @RequirePerm("service:view")
    public Result<ServiceTicket> detail(@PathVariable Long id) {
        return Result.ok(ticketService.detail(id));
    }

    @GetMapping("/{id}/logs")
    @RequirePerm("service:view")
    public Result<List<ServiceLog>> logs(@PathVariable Long id) {
        return Result.ok(ticketService.logs(id));
    }

    @PostMapping
    @RequirePerm("service:edit")
    public Result<ServiceTicket> create(@RequestBody ServiceTicket body) {
        return Result.ok(ticketService.create(body));
    }

    @PutMapping("/{id}/assign")
    @RequirePerm("service:assign")
    public Result<ServiceTicket> assign(@PathVariable Long id, @RequestBody ServiceActionRequest request) {
        return Result.ok(ticketService.assign(id, request));
    }

    @PutMapping("/{id}/process")
    @RequirePerm("service:edit")
    public Result<ServiceTicket> process(@PathVariable Long id, @RequestBody ServiceActionRequest request) {
        return Result.ok(ticketService.process(id, request));
    }

    @PutMapping("/{id}/archive")
    @RequirePerm("service:archive")
    public Result<ServiceTicket> archive(@PathVariable Long id, @RequestBody(required = false) ServiceActionRequest request) {
        return Result.ok(ticketService.archive(id, request == null ? new ServiceActionRequest() : request));
    }
}
