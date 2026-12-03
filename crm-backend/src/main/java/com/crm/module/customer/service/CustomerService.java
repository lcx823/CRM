package com.crm.module.customer.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.BizException;
import com.crm.common.PageResult;
import com.crm.module.customer.dto.CustomerQuery;
import com.crm.module.customer.dto.FollowRequest;
import com.crm.module.customer.dto.TransferRequest;
import com.crm.module.customer.entity.Customer;
import com.crm.module.customer.entity.FollowRecord;
import com.crm.module.customer.entity.TransferLog;
import com.crm.module.customer.mapper.CustomerMapper;
import com.crm.module.customer.mapper.FollowRecordMapper;
import com.crm.module.customer.mapper.TransferLogMapper;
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
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final FollowRecordMapper followRecordMapper;
    private final TransferLogMapper transferLogMapper;
    private final SysUserMapper userMapper;

    @DS("slave")
    public PageResult<Customer> page(CustomerQuery q) {
        LoginUser current = UserContext.get();
        LambdaQueryWrapper<Customer> wrapper = Wrappers.<Customer>lambdaQuery()
                .and(StringUtils.hasText(q.getKeyword()), w -> w
                        .like(Customer::getName, q.getKeyword())
                        .or().like(Customer::getPhone, q.getKeyword())
                        .or().like(Customer::getEmail, q.getKeyword()))
                .eq(StringUtils.hasText(q.getLevel()), Customer::getCustomerLevel, q.getLevel())
                .eq(StringUtils.hasText(q.getIndustry()), Customer::getIndustry, q.getIndustry())
                .eq(StringUtils.hasText(q.getStatus()), Customer::getStatus, q.getStatus())
                .ge(q.getStartDate() != null, Customer::getCreatedAt, q.getStartDate() == null ? null : q.getStartDate().atStartOfDay())
                .lt(q.getEndDate() != null, Customer::getCreatedAt, q.getEndDate() == null ? null : q.getEndDate().plusDays(1).atStartOfDay())
                .orderByDesc(Customer::getUpdatedAt)
                .orderByDesc(Customer::getId);

        if (isSales(current)) {
            wrapper.eq(Customer::getOwnerId, current.getId());
        } else if (q.getOwnerId() != null) {
            wrapper.eq(Customer::getOwnerId, q.getOwnerId());
        }

        IPage<Customer> result = customerMapper.selectPage(new Page<>(q.getPage(), q.getSize()), wrapper);
        fillOwnerName(result.getRecords());
        return PageResult.of(result);
    }

    @DS("slave")
    public Customer detail(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BizException(404, "客户不存在或已被删除");
        }
        assertAccess(customer);
        fillOwnerName(List.of(customer));
        return customer;
    }

    public Customer create(Customer customer) {
        if (!StringUtils.hasText(customer.getName())) {
            throw new BizException("请填写客户名称");
        }
        LoginUser current = UserContext.get();
        Long ownerId = customer.getOwnerId();
        if (isSales(current) || ownerId == null) {
            ownerId = current.getId();
        }
        customer.setId(null);
        customer.setOwnerId(ownerId);
        if (!StringUtils.hasText(customer.getStatus())) {
            customer.setStatus("FOLLOWING");
        }
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());
        customerMapper.insert(customer);
        return customer;
    }

    public Customer update(Long id, Customer body) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BizException(404, "客户不存在或已被删除");
        }
        assertAccess(customer);
        customer.setName(body.getName());
        customer.setCustomerLevel(body.getCustomerLevel());
        customer.setIndustry(body.getIndustry());
        customer.setPhone(body.getPhone());
        customer.setEmail(body.getEmail());
        customer.setAddress(body.getAddress());
        customer.setStatus(body.getStatus());
        customer.setRemark(body.getRemark());
        if (!isSales(UserContext.get()) && body.getOwnerId() != null) {
            customer.setOwnerId(body.getOwnerId());
        }
        customer.setUpdatedAt(LocalDateTime.now());
        customerMapper.updateById(customer);
        return customer;
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BizException(404, "客户不存在或已被删除");
        }
        assertAccess(customer);
        customerMapper.deleteById(id);
        followRecordMapper.delete(Wrappers.<FollowRecord>lambdaQuery().eq(FollowRecord::getCustomerId, id));
        transferLogMapper.delete(Wrappers.<TransferLog>lambdaQuery().eq(TransferLog::getCustomerId, id));
    }

    @DS("slave")
    public List<Map<String, Object>> options() {
        LambdaQueryWrapper<Customer> wrapper = Wrappers.<Customer>lambdaQuery()
                .select(Customer::getId, Customer::getName, Customer::getOwnerId)
                .orderByAsc(Customer::getName);
        if (isSales(UserContext.get())) {
            wrapper.eq(Customer::getOwnerId, UserContext.userId());
        }
        return customerMapper.selectList(wrapper).stream()
                .map(c -> {
                    Map<String, Object> map = new java.util.LinkedHashMap<>();
                    map.put("id", c.getId());
                    map.put("name", c.getName());
                    map.put("ownerId", c.getOwnerId());
                    return map;
                })
                .collect(Collectors.toList());
    }

    @DS("slave")
    public List<FollowRecord> follows(Long customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BizException(404, "客户不存在或已被删除");
        }
        assertAccess(customer);
        List<FollowRecord> records = followRecordMapper.selectList(Wrappers.<FollowRecord>lambdaQuery()
                .eq(FollowRecord::getCustomerId, customerId)
                .orderByDesc(FollowRecord::getFollowTime));
        Map<Long, SysUser> users = userMap();
        records.forEach(r -> {
            SysUser u = users.get(r.getUserId());
            r.setUserName(u == null ? "系统" : u.getRealName());
        });
        return records;
    }

    @Transactional
    public FollowRecord addFollow(FollowRequest request) {
        Customer customer = customerMapper.selectById(request.getCustomerId());
        if (customer == null) {
            throw new BizException(404, "客户不存在或已被删除");
        }
        assertAccess(customer);
        FollowRecord record = new FollowRecord();
        record.setCustomerId(request.getCustomerId());
        record.setContent(request.getContent());
        record.setFollowType(StringUtils.hasText(request.getFollowType()) ? request.getFollowType() : "电话沟通");
        record.setFollowTime(request.getFollowTime() == null ? LocalDateTime.now() : request.getFollowTime());
        record.setUserId(UserContext.userId());
        followRecordMapper.insert(record);
        customer.setUpdatedAt(LocalDateTime.now());
        customerMapper.updateById(customer);
        return record;
    }

    /**
     * 离职客户转移：在同一事务内批量更新负责人并逐条写入转移留痕。
     */
    @Transactional
    public int transfer(TransferRequest request) {
        LoginUser operator = UserContext.get();
        if (request.getFromUserId() == null || request.getToUserId() == null) {
            throw new BizException("请选择原负责人与新负责人");
        }
        if (request.getFromUserId().equals(request.getToUserId())) {
            throw new BizException("原负责人与新负责人不能相同");
        }
        SysUser from = userMapper.selectById(request.getFromUserId());
        SysUser to = userMapper.selectById(request.getToUserId());
        if (from == null || to == null) {
            throw new BizException("负责人不存在");
        }
        if (to.getStatus() == null || to.getStatus() != 1) {
            throw new BizException("新负责人必须为在职员工");
        }
        if (from.getStatus() != null && from.getStatus() == 1) {
            throw new BizException("原负责人仍为在职状态，仅离职员工的客户可执行转移");
        }

        LambdaQueryWrapper<Customer> wrapper = Wrappers.<Customer>lambdaQuery()
                .eq(Customer::getOwnerId, request.getFromUserId());
        if (request.getCustomerIds() != null && !request.getCustomerIds().isEmpty()) {
            wrapper.in(Customer::getId, request.getCustomerIds());
        }
        List<Customer> customers = customerMapper.selectList(wrapper);
        if (customers.isEmpty()) {
            throw new BizException("所选离职员工名下没有可转移的客户");
        }

        LocalDateTime now = LocalDateTime.now();
        for (Customer customer : customers) {
            Customer update = new Customer();
            update.setId(customer.getId());
            update.setOwnerId(request.getToUserId());
            update.setUpdatedAt(now);
            customerMapper.updateById(update);

            TransferLog log = new TransferLog();
            log.setCustomerId(customer.getId());
            log.setFromUserId(request.getFromUserId());
            log.setToUserId(request.getToUserId());
            log.setOperatorId(operator.getId());
            log.setTransferTime(now);
            log.setReason(StringUtils.hasText(request.getReason()) ? request.getReason() : "员工离职客户交接");
            transferLogMapper.insert(log);
        }
        return customers.size();
    }

    @DS("slave")
    public List<TransferLog> transferLogs() {
        List<TransferLog> logs = transferLogMapper.selectList(Wrappers.<TransferLog>lambdaQuery()
                .orderByDesc(TransferLog::getTransferTime).last("LIMIT 100"));
        Map<Long, SysUser> users = userMap();
        Map<Long, Customer> customers = customerMapper.selectList(null).stream()
                .collect(Collectors.toMap(Customer::getId, Function.identity()));
        logs.forEach(log -> {
            SysUser from = users.get(log.getFromUserId());
            SysUser to = users.get(log.getToUserId());
            Customer customer = customers.get(log.getCustomerId());
            log.setFromUserName(from == null ? "-" : from.getRealName());
            log.setToUserName(to == null ? "-" : to.getRealName());
            log.setCustomerName(customer == null ? "已删除客户" : customer.getName());
        });
        return logs;
    }

    @DS("slave")
    public Map<String, Object> departedOwners() {
        Map<Long, SysUser> users = userMap();
        List<Map<String, Object>> owners = users.values().stream()
                .filter(u -> u.getStatus() != null && u.getStatus() == 0)
                .map(u -> {
                    Long count = customerMapper.selectCount(Wrappers.<Customer>lambdaQuery()
                            .eq(Customer::getOwnerId, u.getId()));
                    Map<String, Object> map = new java.util.LinkedHashMap<>();
                    map.put("id", u.getId());
                    map.put("realName", u.getRealName());
                    map.put("username", u.getUsername());
                    map.put("customerCount", count);
                    return map;
                }).collect(Collectors.toList());
        return Map.of("owners", owners);
    }

    private void assertAccess(Customer customer) {
        LoginUser current = UserContext.get();
        if (isSales(current) && !current.getId().equals(customer.getOwnerId())) {
            throw new BizException(403, "仅可操作本人负责的客户");
        }
    }

    private boolean isSales(LoginUser user) {
        return user != null && "SALES".equals(user.getRoleCode());
    }

    private Map<Long, SysUser> userMap() {
        return userMapper.selectList(null).stream().collect(Collectors.toMap(SysUser::getId, Function.identity()));
    }

    private void fillOwnerName(List<Customer> customers) {
        if (customers.isEmpty()) {
            return;
        }
        Map<Long, SysUser> users = userMap();
        customers.forEach(c -> {
            SysUser owner = users.get(c.getOwnerId());
            c.setOwnerName(owner == null ? "未分配" : owner.getRealName());
        });
    }
}
