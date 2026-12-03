package com.crm.module.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.BizException;
import com.crm.common.PageResult;
import com.crm.module.customer.entity.Customer;
import com.crm.module.customer.mapper.CustomerMapper;
import com.crm.module.service.dto.ServiceActionRequest;
import com.crm.module.service.entity.ServiceLog;
import com.crm.module.service.entity.ServiceTicket;
import com.crm.module.service.mapper.ServiceLogMapper;
import com.crm.module.service.mapper.ServiceTicketMapper;
import com.crm.module.system.entity.SysUser;
import com.crm.module.system.mapper.SysUserMapper;
import com.crm.security.LoginUser;
import com.crm.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceTicketService {

    public static final String PENDING = "PENDING";
    public static final String PROCESSING = "PROCESSING";
    public static final String ARCHIVED = "ARCHIVED";

    private final ServiceTicketMapper ticketMapper;
    private final ServiceLogMapper logMapper;
    private final CustomerMapper customerMapper;
    private final SysUserMapper userMapper;

    public PageResult<ServiceTicket> page(String keyword, String status, String serviceType,
                                          Long assigneeId, long page, long size) {
        LoginUser current = UserContext.get();
        LambdaQueryWrapper<ServiceTicket> wrapper = Wrappers.<ServiceTicket>lambdaQuery()
                .and(StringUtils.hasText(keyword), w -> w
                        .like(ServiceTicket::getTitle, keyword)
                        .or().like(ServiceTicket::getDescription, keyword))
                .eq(StringUtils.hasText(status), ServiceTicket::getStatus, status)
                .eq(StringUtils.hasText(serviceType), ServiceTicket::getServiceType, serviceType)
                .eq(assigneeId != null, ServiceTicket::getAssigneeId, assigneeId)
                .last("ORDER BY CASE WHEN status = 'PENDING' THEN 0 WHEN status = 'PROCESSING' THEN 1 ELSE 2 END, created_at DESC");
        if (isSales(current)) {
            wrapper.and(w -> w.eq(ServiceTicket::getAssigneeId, current.getId())
                    .or().eq(ServiceTicket::getCreatorId, current.getId()));
        }
        IPage<ServiceTicket> result = ticketMapper.selectPage(new Page<>(page, size), wrapper);
        fillNames(result.getRecords());
        return PageResult.of(result);
    }

    public ServiceTicket detail(Long id) {
        ServiceTicket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            throw new BizException(404, "服务工单不存在");
        }
        assertAccess(ticket);
        fillNames(List.of(ticket));
        return ticket;
    }

    @Transactional
    public ServiceTicket create(ServiceTicket body) {
        if (!StringUtils.hasText(body.getTitle())) {
            throw new BizException("请填写工单标题");
        }
        if (body.getCustomerId() == null) {
            throw new BizException("请选择服务客户");
        }
        LoginUser current = UserContext.get();
        body.setId(null);
        body.setCreatorId(current.getId());
        body.setStatus(PENDING);
        body.setAssigneeId(null);
        body.setProcessResult(null);
        body.setCreatedAt(LocalDateTime.now());
        ticketMapper.insert(body);
        writeLog(body.getId(), "CREATE", null, PENDING, "创建服务工单：" + body.getTitle());
        return body;
    }

    @Transactional
    public ServiceTicket assign(Long id, ServiceActionRequest request) {
        ServiceTicket ticket = requireStatus(id, PENDING, "仅待分配工单可以执行分配");
        if (request.getAssigneeId() == null) {
            throw new BizException("请选择处理人");
        }
        SysUser assignee = userMapper.selectById(request.getAssigneeId());
        if (assignee == null || assignee.getStatus() == null || assignee.getStatus() != 1) {
            throw new BizException("处理人不存在或已离职");
        }
        ticket.setAssigneeId(assignee.getId());
        ticket.setStatus(PROCESSING);
        ticket.setAssignedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
        writeLog(id, "ASSIGN", PENDING, PROCESSING, "分配处理人：" + assignee.getRealName()
                + (StringUtils.hasText(request.getContent()) ? "；说明：" + request.getContent() : ""));
        return ticket;
    }

    @Transactional
    public ServiceTicket process(Long id, ServiceActionRequest request) {
        ServiceTicket ticket = requireStatus(id, PROCESSING, "仅处理中的工单可以填写处理结果");
        if (!StringUtils.hasText(request.getContent())) {
            throw new BizException("请填写处理结果");
        }
        assertAccess(ticket);
        ticket.setProcessResult(request.getContent());
        ticket.setProcessedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
        writeLog(id, "PROCESS", PROCESSING, PROCESSING, "提交处理结果：" + request.getContent());
        return ticket;
    }

    @Transactional
    public ServiceTicket archive(Long id, ServiceActionRequest request) {
        ServiceTicket ticket = requireStatus(id, PROCESSING, "仅处理中的工单可以归档");
        if (ticket.getProcessedAt() == null) {
            throw new BizException("请先填写处理结果，再执行归档");
        }
        ticket.setStatus(ARCHIVED);
        ticket.setArchivedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
        writeLog(id, "ARCHIVE", PROCESSING, ARCHIVED,
                StringUtils.hasText(request.getContent()) ? request.getContent() : "工单处理完成，归档留痕");
        return ticket;
    }

    public List<ServiceLog> logs(Long id) {
        assertAccess(detail(id));
        List<ServiceLog> logs = logMapper.selectList(Wrappers.<ServiceLog>lambdaQuery()
                .eq(ServiceLog::getServiceId, id)
                .orderByAsc(ServiceLog::getCreatedAt));
        Map<Long, SysUser> users = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        logs.forEach(log -> {
            SysUser user = users.get(log.getOperatorId());
            log.setOperatorName(user == null ? "系统" : user.getRealName());
        });
        return logs;
    }

    private ServiceTicket requireStatus(Long id, String status, String message) {
        ServiceTicket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            throw new BizException(404, "服务工单不存在");
        }
        assertAccess(ticket);
        if (!status.equals(ticket.getStatus())) {
            throw new BizException(message);
        }
        return ticket;
    }

    private void writeLog(Long serviceId, String action, String from, String to, String content) {
        ServiceLog log = new ServiceLog();
        log.setServiceId(serviceId);
        log.setLogAction(action);
        log.setFromStatus(from);
        log.setToStatus(to);
        log.setOperatorId(UserContext.userId());
        log.setContent(content);
        log.setCreatedAt(LocalDateTime.now());
        logMapper.insert(log);
    }

    private void assertAccess(ServiceTicket ticket) {
        LoginUser current = UserContext.get();
        if (isSales(current)) {
            boolean related = current.getId().equals(ticket.getCreatorId())
                    || current.getId().equals(ticket.getAssigneeId());
            if (!related) {
                throw new BizException(403, "仅可查看本人创建或负责的工单");
            }
        }
    }

    private boolean isSales(LoginUser user) {
        return user != null && "SALES".equals(user.getRoleCode());
    }

    private void fillNames(List<ServiceTicket> tickets) {
        if (tickets.isEmpty()) {
            return;
        }
        Map<Long, Customer> customers = customerMapper.selectList(null).stream()
                .collect(Collectors.toMap(Customer::getId, Function.identity()));
        Map<Long, SysUser> users = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        tickets.forEach(t -> {
            Customer customer = customers.get(t.getCustomerId());
            SysUser creator = users.get(t.getCreatorId());
            SysUser assignee = users.get(t.getAssigneeId());
            t.setCustomerName(customer == null ? "-" : customer.getName());
            t.setCreatorName(creator == null ? "-" : creator.getRealName());
            t.setAssigneeName(assignee == null ? "待分配" : assignee.getRealName());
        });
    }
}
