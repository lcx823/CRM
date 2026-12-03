package com.crm.module.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.BizException;
import com.crm.common.PageResult;
import com.crm.module.customer.entity.Customer;
import com.crm.module.customer.mapper.CustomerMapper;
import com.crm.module.marketing.entity.Clue;
import com.crm.module.marketing.mapper.ClueMapper;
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
public class ClueService {

    private final ClueMapper clueMapper;
    private final CustomerMapper customerMapper;
    private final SysUserMapper userMapper;

    public PageResult<Clue> page(String keyword, String status, String source, long page, long size) {
        LoginUser current = UserContext.get();
        LambdaQueryWrapper<Clue> wrapper = Wrappers.<Clue>lambdaQuery()
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Clue::getName, keyword)
                        .or().like(Clue::getCompany, keyword)
                        .or().like(Clue::getPhone, keyword))
                .eq(StringUtils.hasText(status), Clue::getStatus, status)
                .eq(StringUtils.hasText(source), Clue::getSource, source)
                .orderByDesc(Clue::getUpdatedAt)
                .orderByDesc(Clue::getId);
        if (isSales(current)) {
            wrapper.eq(Clue::getOwnerId, current.getId());
        }
        IPage<Clue> result = clueMapper.selectPage(new Page<>(page, size), wrapper);
        fillOwner(result.getRecords());
        return PageResult.of(result);
    }

    public Clue create(Clue clue) {
        if (!StringUtils.hasText(clue.getName())) {
            throw new BizException("请填写线索联系人");
        }
        LoginUser current = UserContext.get();
        clue.setId(null);
        if (clue.getOwnerId() == null || isSales(current)) {
            clue.setOwnerId(current.getId());
        }
        if (!StringUtils.hasText(clue.getStatus())) {
            clue.setStatus("NEW");
        }
        clue.setCreatedAt(LocalDateTime.now());
        clue.setUpdatedAt(LocalDateTime.now());
        clueMapper.insert(clue);
        return clue;
    }

    public Clue update(Long id, Clue body) {
        Clue clue = clueMapper.selectById(id);
        if (clue == null) {
            throw new BizException(404, "线索不存在");
        }
        assertAccess(clue);
        clue.setName(body.getName());
        clue.setCompany(body.getCompany());
        clue.setPhone(body.getPhone());
        clue.setSource(body.getSource());
        clue.setStatus(body.getStatus());
        clue.setRemark(body.getRemark());
        if (!isSales(UserContext.get()) && body.getOwnerId() != null) {
            clue.setOwnerId(body.getOwnerId());
        }
        clue.setUpdatedAt(LocalDateTime.now());
        clueMapper.updateById(clue);
        return clue;
    }

    public void delete(Long id) {
        Clue clue = clueMapper.selectById(id);
        if (clue == null) {
            throw new BizException(404, "线索不存在");
        }
        assertAccess(clue);
        clueMapper.deleteById(id);
    }

    /**
     * 线索转化：生成客户档案，并回写线索转化状态与客户标识。
     */
    @Transactional
    public Customer convert(Long id) {
        Clue clue = clueMapper.selectById(id);
        if (clue == null) {
            throw new BizException(404, "线索不存在");
        }
        assertAccess(clue);
        if ("CONVERTED".equals(clue.getStatus()) && clue.getCustomerId() != null) {
            return customerMapper.selectById(clue.getCustomerId());
        }
        Customer customer = new Customer();
        customer.setName(StringUtils.hasText(clue.getCompany()) ? clue.getCompany() : clue.getName());
        customer.setPhone(clue.getPhone());
        customer.setOwnerId(clue.getOwnerId());
        customer.setIndustry("待补充");
        customer.setCustomerLevel("D");
        customer.setStatus("FOLLOWING");
        customer.setRemark("由线索转化：" + (clue.getRemark() == null ? "" : clue.getRemark()));
        customer.setCreatedAt(LocalDateTime.now());
        customer.setUpdatedAt(LocalDateTime.now());
        customerMapper.insert(customer);

        clue.setStatus("CONVERTED");
        clue.setCustomerId(customer.getId());
        clue.setUpdatedAt(LocalDateTime.now());
        clueMapper.updateById(clue);
        return customer;
    }

    private void assertAccess(Clue clue) {
        LoginUser current = UserContext.get();
        if (isSales(current) && !current.getId().equals(clue.getOwnerId())) {
            throw new BizException(403, "仅可操作本人负责的线索");
        }
    }

    private boolean isSales(LoginUser user) {
        return user != null && "SALES".equals(user.getRoleCode());
    }

    private void fillOwner(List<Clue> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, SysUser> users = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        list.forEach(c -> {
            SysUser owner = users.get(c.getOwnerId());
            c.setOwnerName(owner == null ? "-" : owner.getRealName());
        });
    }
}
