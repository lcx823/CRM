package com.crm.module.report.controller;

import com.crm.common.Result;
import com.crm.module.report.service.ReportService;
import com.crm.security.RequirePerm;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
@RequirePerm("report:view")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(reportService.dashboard());
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(reportService.overview());
    }

    @GetMapping("/funnel")
    public Result<Map<String, Object>> funnel() {
        return Result.ok(reportService.funnel());
    }

    @GetMapping("/industry")
    public Result<List<Map<String, Object>>> industry() {
        return Result.ok(reportService.industry());
    }

    @GetMapping("/performance")
    public Result<List<Map<String, Object>>> performance() {
        return Result.ok(reportService.performance());
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> trend() {
        return Result.ok(reportService.trend());
    }
}
