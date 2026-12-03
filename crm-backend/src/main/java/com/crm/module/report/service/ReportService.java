package com.crm.module.report.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.crm.module.customer.entity.Customer;
import com.crm.module.customer.entity.FollowRecord;
import com.crm.module.customer.mapper.CustomerMapper;
import com.crm.module.customer.mapper.FollowRecordMapper;
import com.crm.module.marketing.entity.Clue;
import com.crm.module.marketing.entity.Opportunity;
import com.crm.module.marketing.mapper.ClueMapper;
import com.crm.module.marketing.mapper.OpportunityMapper;
import com.crm.module.service.entity.ServiceTicket;
import com.crm.module.service.mapper.ServiceTicketMapper;
import com.crm.module.system.entity.SysUser;
import com.crm.module.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@DS("slave")
public class ReportService {

    private static final String[] STAGES = {"CONTACT", "NEED", "PROPOSAL", "NEGOTIATION", "WON", "LOST"};
    private static final String[] STAGE_NAMES = {"初步接触", "需求确认", "方案报价", "商务谈判", "赢单", "输单"};

    private final CustomerMapper customerMapper;
    private final FollowRecordMapper followRecordMapper;
    private final OpportunityMapper opportunityMapper;
    private final ClueMapper clueMapper;
    private final ServiceTicketMapper serviceMapper;
    private final SysUserMapper userMapper;

    public Map<String, Object> overview() {
        List<Customer> customers = customerMapper.selectList(null);
        List<FollowRecord> follows = followRecordMapper.selectList(null);
        List<Opportunity> opportunities = opportunityMapper.selectList(null);
        List<ServiceTicket> services = serviceMapper.selectList(null);
        List<Clue> clues = clueMapper.selectList(null);
        LocalDateTime monthStart = YearMonth.now().atDay(1).atStartOfDay();

        BigDecimal pipeline = opportunities.stream()
                .filter(o -> !"WON".equals(o.getStage()) && !"LOST".equals(o.getStage()))
                .map(o -> o.getAmount() == null ? BigDecimal.ZERO : o.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal won = opportunities.stream()
                .filter(o -> "WON".equals(o.getStage()))
                .map(o -> o.getAmount() == null ? BigDecimal.ZERO : o.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long wonCount = opportunities.stream().filter(o -> "WON".equals(o.getStage())).count();
        long closed = opportunities.stream()
                .filter(o -> "WON".equals(o.getStage()) || "LOST".equals(o.getStage())).count();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalCustomers", customers.size());
        data.put("monthNewCustomers", customers.stream()
                .filter(c -> c.getCreatedAt() != null && c.getCreatedAt().isAfter(monthStart)).count());
        data.put("totalFollows", follows.size());
        data.put("monthFollows", follows.stream()
                .filter(f -> f.getFollowTime() != null && f.getFollowTime().isAfter(monthStart)).count());
        data.put("pipelineAmount", pipeline);
        data.put("wonAmount", won);
        data.put("totalOpportunities", opportunities.size());
        data.put("wonCount", wonCount);
        data.put("conversionRate", closed == 0 ? 0 : BigDecimal.valueOf(wonCount * 100.0 / closed)
                .setScale(1, RoundingMode.HALF_UP));
        data.put("totalClues", clues.size());
        data.put("pendingServices", services.stream().filter(s -> "PENDING".equals(s.getStatus())).count());
        data.put("processingServices", services.stream().filter(s -> "PROCESSING".equals(s.getStatus())).count());
        data.put("archivedServices", services.stream().filter(s -> "ARCHIVED".equals(s.getStatus())).count());
        data.put("activeUsers", userMapper.selectCount(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<SysUser>lambdaQuery().eq(SysUser::getStatus, 1)));
        return data;
    }

    public Map<String, Object> funnel() {
        List<Opportunity> opportunities = opportunityMapper.selectList(null);
        List<Map<String, Object>> stages = new ArrayList<>();
        for (int i = 0; i < STAGES.length; i++) {
            String stage = STAGES[i];
            List<Opportunity> items = opportunities.stream()
                    .filter(o -> stage.equals(o.getStage())).collect(Collectors.toList());
            BigDecimal amount = items.stream()
                    .map(o -> o.getAmount() == null ? BigDecimal.ZERO : o.getAmount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("code", stage);
            row.put("name", STAGE_NAMES[i]);
            row.put("count", items.size());
            row.put("amount", amount);
            stages.add(row);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("stages", stages);
        data.put("totalAmount", opportunities.stream()
                .filter(o -> !"LOST".equals(o.getStage()))
                .map(o -> o.getAmount() == null ? BigDecimal.ZERO : o.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        return data;
    }

    public List<Map<String, Object>> industry() {
        List<Customer> customers = customerMapper.selectList(null);
        Map<String, Long> grouped = customers.stream()
                .collect(Collectors.groupingBy(c -> c.getIndustry() == null ? "待补充" : c.getIndustry(),
                        Collectors.counting()));
        return grouped.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .map(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("name", e.getKey());
                    row.put("value", e.getValue());
                    return row;
                }).collect(Collectors.toList());
    }

    public List<Map<String, Object>> performance() {
        List<SysUser> users = userMapper.selectList(null).stream()
                .filter(u -> u.getStatus() != null && u.getStatus() == 1)
                .collect(Collectors.toList());
        List<Customer> customers = customerMapper.selectList(null);
        List<Opportunity> opportunities = opportunityMapper.selectList(null);
        List<ServiceTicket> services = serviceMapper.selectList(null);
        List<FollowRecord> follows = followRecordMapper.selectList(null);

        Map<Long, Long> customerCount = customers.stream()
                .filter(c -> c.getOwnerId() != null)
                .collect(Collectors.groupingBy(Customer::getOwnerId, Collectors.counting()));
        Map<Long, BigDecimal> wonAmount = opportunities.stream()
                .filter(o -> "WON".equals(o.getStage()) && o.getOwnerId() != null)
                .collect(Collectors.groupingBy(Opportunity::getOwnerId,
                        Collectors.reducing(BigDecimal.ZERO,
                                o -> o.getAmount() == null ? BigDecimal.ZERO : o.getAmount(), BigDecimal::add)));
        Map<Long, BigDecimal> pipelineAmount = opportunities.stream()
                .filter(o -> !"WON".equals(o.getStage()) && !"LOST".equals(o.getStage()) && o.getOwnerId() != null)
                .collect(Collectors.groupingBy(Opportunity::getOwnerId,
                        Collectors.reducing(BigDecimal.ZERO,
                                o -> o.getAmount() == null ? BigDecimal.ZERO : o.getAmount(), BigDecimal::add)));
        Map<Long, Long> serviceCount = services.stream()
                .filter(s -> s.getAssigneeId() != null)
                .collect(Collectors.groupingBy(ServiceTicket::getAssigneeId, Collectors.counting()));
        Map<Long, Long> followCount = follows.stream()
                .filter(f -> f.getUserId() != null)
                .collect(Collectors.groupingBy(FollowRecord::getUserId, Collectors.counting()));

        return users.stream().map(u -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", u.getId());
            row.put("name", u.getRealName());
            row.put("customers", customerCount.getOrDefault(u.getId(), 0L));
            row.put("wonAmount", wonAmount.getOrDefault(u.getId(), BigDecimal.ZERO));
            row.put("pipelineAmount", pipelineAmount.getOrDefault(u.getId(), BigDecimal.ZERO));
            row.put("services", serviceCount.getOrDefault(u.getId(), 0L));
            row.put("follows", followCount.getOrDefault(u.getId(), 0L));
            return row;
        }).filter(row -> (long) row.get("customers") > 0
                || ((BigDecimal) row.get("wonAmount")).signum() > 0
                || ((BigDecimal) row.get("pipelineAmount")).signum() > 0
                || (long) row.get("services") > 0
                || (long) row.get("follows") > 0)
                .sorted((a, b) -> ((BigDecimal) b.get("wonAmount")).compareTo((BigDecimal) a.get("wonAmount")))
                .collect(Collectors.toList());
    }

    public Map<String, Object> trend() {
        List<Customer> customers = customerMapper.selectList(null);
        List<FollowRecord> follows = followRecordMapper.selectList(null);
        List<Map<String, Object>> months = new ArrayList<>();
        List<Long> customerSeries = new ArrayList<>();
        List<Long> followSeries = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            months.add(Map.of("label", ym.getMonthValue() + "月", "value", ym.toString()));
            customerSeries.add(customers.stream().filter(c -> c.getCreatedAt() != null
                    && YearMonth.from(c.getCreatedAt()).equals(ym)).count());
            followSeries.add(follows.stream().filter(f -> f.getFollowTime() != null
                    && YearMonth.from(f.getFollowTime()).equals(ym)).count());
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("months", months);
        data.put("customers", customerSeries);
        data.put("follows", followSeries);
        return data;
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("overview", overview());
        data.put("funnel", funnel());
        data.put("industry", industry());
        data.put("performance", performance());
        data.put("trend", trend());
        List<FollowRecord> recent = followRecordMapper.selectList(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<FollowRecord>lambdaQuery()
                        .orderByDesc(FollowRecord::getFollowTime).last("LIMIT 6"));
        Map<Long, Customer> customerMap = customerMapper.selectList(null).stream()
                .collect(Collectors.toMap(Customer::getId, Function.identity()));
        Map<Long, SysUser> userMap = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        List<Map<String, Object>> recentList = recent.stream().map(r -> {
            Customer c = customerMap.get(r.getCustomerId());
            SysUser u = userMap.get(r.getUserId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", r.getId());
            row.put("customerName", c == null ? "-" : c.getName());
            row.put("content", r.getContent());
            row.put("type", r.getFollowType());
            row.put("time", r.getFollowTime());
            row.put("userName", u == null ? "系统" : u.getRealName());
            return row;
        }).collect(Collectors.toList());
        data.put("recentFollows", recentList);

        List<ServiceTicket> pending = serviceMapper.selectList(
                com.baomidou.mybatisplus.core.toolkit.Wrappers.<ServiceTicket>lambdaQuery()
                        .eq(ServiceTicket::getStatus, "PENDING")
                        .orderByAsc(ServiceTicket::getCreatedAt).last("LIMIT 5"));
        List<Map<String, Object>> pendingList = pending.stream().map(s -> {
            Customer c = customerMap.get(s.getCustomerId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("title", s.getTitle());
            row.put("customerName", c == null ? "-" : c.getName());
            row.put("priority", s.getPriority());
            row.put("createdAt", s.getCreatedAt());
            return row;
        }).collect(Collectors.toList());
        data.put("pendingServiceList", pendingList);
        return data;
    }
}
