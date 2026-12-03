package com.crm.module.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.BizException;
import com.crm.common.PageResult;
import com.crm.module.customer.entity.Customer;
import com.crm.module.customer.mapper.CustomerMapper;
import com.crm.module.marketing.entity.Opportunity;
import com.crm.module.marketing.mapper.OpportunityMapper;
import com.crm.module.system.entity.SysUser;
import com.crm.module.system.mapper.SysUserMapper;
import com.crm.security.LoginUser;
import com.crm.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OpportunityService {

    private final OpportunityMapper opportunityMapper;
    private final CustomerMapper customerMapper;
    private final SysUserMapper userMapper;

    public PageResult<Opportunity> page(String keyword, String stage, Long ownerId, long page, long size) {
        LoginUser current = UserContext.get();
        LambdaQueryWrapper<Opportunity> wrapper = Wrappers.<Opportunity>lambdaQuery()
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Opportunity::getSubject, keyword)
                        .or().like(Opportunity::getRemark, keyword))
                .eq(StringUtils.hasText(stage), Opportunity::getStage, stage)
                .orderByDesc(Opportunity::getUpdatedAt)
                .orderByDesc(Opportunity::getId);
        if (isSales(current)) {
            wrapper.eq(Opportunity::getOwnerId, current.getId());
        } else if (ownerId != null) {
            wrapper.eq(Opportunity::getOwnerId, ownerId);
        }
        IPage<Opportunity> result = opportunityMapper.selectPage(new Page<>(page, size), wrapper);
        fillNames(result.getRecords());
        return PageResult.of(result);
    }

    public Opportunity create(Opportunity body) {
        if (!StringUtils.hasText(body.getSubject())) {
            throw new BizException("请填写营销机会主题");
        }
        LoginUser current = UserContext.get();
        body.setId(null);
        if (body.getOwnerId() == null || isSales(current)) {
            body.setOwnerId(current.getId());
        }
        if (!StringUtils.hasText(body.getStage())) {
            body.setStage("CONTACT");
        }
        if (body.getProbability() == null) {
            body.setProbability(stageProbability(body.getStage()));
        }
        body.setCreatedAt(LocalDateTime.now());
        body.setUpdatedAt(LocalDateTime.now());
        opportunityMapper.insert(body);
        return body;
    }

    public Opportunity update(Long id, Opportunity body) {
        Opportunity exists = opportunityMapper.selectById(id);
        if (exists == null) {
            throw new BizException(404, "营销机会不存在");
        }
        assertAccess(exists);
        exists.setSubject(body.getSubject());
        exists.setCustomerId(body.getCustomerId());
        exists.setSource(body.getSource());
        exists.setAmount(body.getAmount());
        exists.setProbability(body.getProbability());
        exists.setStage(body.getStage());
        exists.setExpectedDate(body.getExpectedDate());
        exists.setRemark(body.getRemark());
        if (!isSales(UserContext.get()) && body.getOwnerId() != null) {
            exists.setOwnerId(body.getOwnerId());
        }
        exists.setUpdatedAt(LocalDateTime.now());
        opportunityMapper.updateById(exists);
        return exists;
    }

    public Opportunity updateStage(Long id, String stage) {
        Opportunity exists = opportunityMapper.selectById(id);
        if (exists == null) {
            throw new BizException(404, "营销机会不存在");
        }
        assertAccess(exists);
        exists.setStage(stage);
        exists.setProbability(stageProbability(stage));
        exists.setUpdatedAt(LocalDateTime.now());
        opportunityMapper.updateById(exists);
        return exists;
    }

    public void delete(Long id) {
        Opportunity exists = opportunityMapper.selectById(id);
        if (exists == null) {
            throw new BizException(404, "营销机会不存在");
        }
        assertAccess(exists);
        opportunityMapper.deleteById(id);
    }

    public List<Map<String, Object>> options() {
        LambdaQueryWrapper<Opportunity> wrapper = Wrappers.<Opportunity>lambdaQuery()
                .select(Opportunity::getId, Opportunity::getSubject)
                .orderByDesc(Opportunity::getId);
        if (isSales(UserContext.get())) {
            wrapper.eq(Opportunity::getOwnerId, UserContext.userId());
        }
        return opportunityMapper.selectList(wrapper).stream()
                .map(o -> Map.<String, Object>of("id", o.getId(), "subject", o.getSubject()))
                .collect(Collectors.toList());
    }

    public static int stageProbability(String stage) {
        if (stage == null) {
            return 10;
        }
        switch (stage) {
            case "CONTACT":
                return 15;
            case "NEED":
                return 35;
            case "PROPOSAL":
                return 55;
            case "NEGOTIATION":
                return 80;
            case "WON":
                return 100;
            default:
                return 0;
        }
    }

    private void assertAccess(Opportunity opportunity) {
        LoginUser current = UserContext.get();
        if (isSales(current) && !current.getId().equals(opportunity.getOwnerId())) {
            throw new BizException(403, "仅可操作本人负责的营销机会");
        }
    }

    private boolean isSales(LoginUser user) {
        return user != null && "SALES".equals(user.getRoleCode());
    }

    private void fillNames(List<Opportunity> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, Customer> customers = customerMapper.selectList(null).stream()
                .collect(Collectors.toMap(Customer::getId, Function.identity()));
        Map<Long, SysUser> users = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        list.forEach(o -> {
            Customer customer = customers.get(o.getCustomerId());
            SysUser owner = users.get(o.getOwnerId());
            o.setCustomerName(customer == null ? "-" : customer.getName());
            o.setOwnerName(owner == null ? "-" : owner.getRealName());
        });
    }
}
