package com.crm.init;

import com.crm.module.customer.entity.Customer;
import com.crm.module.customer.entity.FollowRecord;
import com.crm.module.customer.entity.TransferLog;
import com.crm.module.customer.mapper.CustomerMapper;
import com.crm.module.customer.mapper.FollowRecordMapper;
import com.crm.module.customer.mapper.TransferLogMapper;
import com.crm.module.marketing.entity.Clue;
import com.crm.module.marketing.entity.Opportunity;
import com.crm.module.marketing.mapper.ClueMapper;
import com.crm.module.marketing.mapper.OpportunityMapper;
import com.crm.module.service.entity.ServiceLog;
import com.crm.module.service.entity.ServiceTicket;
import com.crm.module.service.mapper.ServiceLogMapper;
import com.crm.module.service.mapper.ServiceTicketMapper;
import com.crm.module.system.entity.SysDict;
import com.crm.module.system.entity.SysPermission;
import com.crm.module.system.entity.SysRole;
import com.crm.module.system.entity.SysUser;
import com.crm.module.system.mapper.RolePermissionMapper;
import com.crm.module.system.mapper.SysDictMapper;
import com.crm.module.system.mapper.SysPermissionMapper;
import com.crm.module.system.mapper.SysRoleMapper;
import com.crm.module.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    private final SysDictMapper dictMapper;
    private final CustomerMapper customerMapper;
    private final FollowRecordMapper followMapper;
    private final TransferLogMapper transferLogMapper;
    private final OpportunityMapper opportunityMapper;
    private final ClueMapper clueMapper;
    private final ServiceTicketMapper serviceMapper;
    private final ServiceLogMapper serviceLogMapper;
    private final PasswordEncoder passwordEncoder;

    private final Map<String, Long> userIds = new LinkedHashMap<>();
    private final List<Customer> customers = new ArrayList<>();

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Long count = userMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        Long adminRole = seedRoles();
        Map<String, Long> perms = seedPermissions();
        seedRolePermissions(adminRole, perms);
        seedUsers(adminRole);
        seedDicts();
        seedCustomers();
        seedFollowRecords();
        seedTransferRecords();
        seedOpportunities();
        seedClues();
        seedServices();
    }

    private Long seedRoles() {
        Long admin = role("系统管理员", "ADMIN", "负责系统基础数据、账号与权限配置");
        role("销售经理", "MANAGER", "负责客户资源分配、业务监督与统计分析");
        role("销售人员", "SALES", "负责客户日常跟进与服务处理");
        return admin;
    }

    private Long role(String name, String code, String desc) {
        SysRole role = new SysRole();
        role.setRoleName(name);
        role.setRoleCode(code);
        role.setDescription(desc);
        roleMapper.insert(role);
        return role.getId();
    }

    private Map<String, Long> seedPermissions() {
        Map<String, Long> map = new LinkedHashMap<>();
        perm(map, "用户管理", "system:user", "系统设置");
        perm(map, "角色权限", "system:role", "系统设置");
        perm(map, "数据字典", "system:dict", "系统设置");
        perm(map, "查看客户", "customer:view", "客户管理");
        perm(map, "维护客户", "customer:edit", "客户管理");
        perm(map, "删除客户", "customer:delete", "客户管理");
        perm(map, "客户转移", "customer:transfer", "客户管理");
        perm(map, "查看营销", "marketing:view", "营销管理");
        perm(map, "维护营销", "marketing:edit", "营销管理");
        perm(map, "查看服务", "service:view", "服务管理");
        perm(map, "处理服务", "service:edit", "服务管理");
        perm(map, "分配工单", "service:assign", "服务管理");
        perm(map, "归档工单", "service:archive", "服务管理");
        perm(map, "统计报表", "report:view", "统计报表");
        return map;
    }

    private void perm(Map<String, Long> map, String name, String code, String module) {
        SysPermission p = new SysPermission();
        p.setPermName(name);
        p.setPermCode(code);
        p.setModule(module);
        permissionMapper.insert(p);
        map.put(code, p.getId());
    }

    private void seedRolePermissions(Long adminRoleId, Map<String, Long> perms) {
        Long manager = roleMapper.selectOne(wrapper("MANAGER")).getId();
        Long sales = roleMapper.selectOne(wrapper("SALES")).getId();

        perms.values().forEach(id -> rolePermissionMapper.insert(adminRoleId, id));

        for (String code : List.of("customer:view", "customer:edit", "customer:delete", "customer:transfer",
                "marketing:view", "marketing:edit", "service:view", "service:edit", "service:assign",
                "service:archive", "report:view")) {
            rolePermissionMapper.insert(manager, perms.get(code));
        }
        for (String code : List.of("customer:view", "customer:edit", "marketing:view", "marketing:edit",
                "service:view", "service:edit", "report:view")) {
            rolePermissionMapper.insert(sales, perms.get(code));
        }
    }

    private com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysRole> wrapper(String code) {
        return new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysRole>().eq("role_code", code);
    }

    private void seedUsers(Long adminRoleId) {
        Long managerRole = roleId("MANAGER");
        Long salesRole = roleId("SALES");
        user("admin", "系统管理员", adminRoleId, "13800000001", "admin@crm.com", 1);
        user("manager", "张明远", managerRole, "13800000002", "zhangmy@crm.com", 1);
        user("lij", "李静", salesRole, "13800000003", "lijing@crm.com", 1);
        user("wanglei", "王磊", salesRole, "13800000004", "wanglei@crm.com", 0);
        user("zhaomin", "赵敏", salesRole, "13800000005", "zhaomin@crm.com", 1);
        user("chenhao", "陈浩", salesRole, "13800000006", "chenhao@crm.com", 1);
    }

    private Long roleId(String code) {
        return roleMapper.selectOne(wrapper(code)).getId();
    }

    private void user(String username, String realName, Long roleId, String phone, String email, int status) {
        SysUser u = new SysUser();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode("123456"));
        u.setRealName(realName);
        u.setRoleId(roleId);
        u.setPhone(phone);
        u.setEmail(email);
        u.setStatus(status);
        u.setCreatedAt(LocalDateTime.now().minusMonths(8));
        userMapper.insert(u);
        userIds.put(username, u.getId());
    }

    private void seedDicts() {
        dict("customer_level", "重点客户", "A", 1);
        dict("customer_level", "重要客户", "B", 2);
        dict("customer_level", "普通客户", "C", 3);
        dict("customer_level", "潜在客户", "D", 4);

        dict("industry", "互联网", "互联网", 1);
        dict("industry", "制造业", "制造业", 2);
        dict("industry", "金融", "金融", 3);
        dict("industry", "教育", "教育", 4);
        dict("industry", "医疗", "医疗", 5);
        dict("industry", "零售", "零售", 6);

        dict("service_type", "咨询", "咨询", 1);
        dict("service_type", "实施", "实施", 2);
        dict("service_type", "售后", "售后", 3);
        dict("service_type", "投诉", "投诉", 4);

        dict("clue_source", "官网留资", "官网", 1);
        dict("clue_source", "行业展会", "展会", 2);
        dict("clue_source", "老客户转介绍", "转介绍", 3);
        dict("clue_source", "广告投放", "广告", 4);
        dict("clue_source", "陌生拜访", "拜访", 5);

        dict("opportunity_source", "客户主动咨询", "咨询", 1);
        dict("opportunity_source", "销售拓展", "拓展", 2);
        dict("opportunity_source", "线索转化", "线索", 3);
        dict("opportunity_source", "老客户增购", "增购", 4);

        dict("service_priority", "紧急", "URGENT", 1);
        dict("service_priority", "普通", "NORMAL", 2);
        dict("service_priority", "低", "LOW", 3);
    }

    private void dict(String type, String label, String value, int sort) {
        SysDict d = new SysDict();
        d.setDictType(type);
        d.setDictLabel(label);
        d.setDictValue(value);
        d.setSort(sort);
        d.setStatus(1);
        dictMapper.insert(d);
    }

    private static final String[][] CUSTOMER_DATA = {
            {"恒远科技（杭州）有限公司", "互联网", "A", "lij"},
            {"中科智造装备股份有限公司", "制造业", "B", "lij"},
            {"汇金金融服务集团", "金融", "A", "manager"},
            {"星野教育科技有限公司", "教育", "C", "zhaomin"},
            {"康宁医疗器械有限公司", "医疗", "B", "zhaomin"},
            {"云帆零售集团", "零售", "A", "lij"},
            {"蓝海新材料科技有限公司", "制造业", "C", "wanglei"},
            {"睿思数据服务有限公司", "互联网", "B", "zhaomin"},
            {"金鼎财富管理有限公司", "金融", "B", "manager"},
            {"禾木教育咨询有限公司", "教育", "C", "lij"},
            {"华康健康产业集团", "医疗", "A", "zhaomin"},
            {"优选生活电子商务有限公司", "零售", "B", "lij"},
            {"远航精密制造有限公司", "制造业", "B", "wanglei"},
            {"灵犀智能科技有限公司", "互联网", "A", "chenhao"},
            {"青山环保工程有限公司", "制造业", "C", "zhaomin"},
            {"鼎盛保险经纪有限公司", "金融", "C", "wanglei"},
            {"知行学堂教育科技有限公司", "教育", "D", "chenhao"},
            {"安泰医疗集团", "医疗", "A", "manager"},
            {"悦享连锁商业有限公司", "零售", "C", "lij"},
            {"拓维信息技术有限公司", "互联网", "B", "chenhao"},
            {"恒基机械制造有限公司", "制造业", "D", "wanglei"},
            {"盛世投资控股有限公司", "金融", "A", "zhaomin"},
            {"新程教育集团有限公司", "教育", "B", "lij"},
            {"美年健康管理有限公司", "医疗", "C", "chenhao"},
            {"邻里便利连锁有限公司", "零售", "D", "wanglei"},
            {"数联云计算科技有限公司", "互联网", "A", "chenhao"},
            {"德胜精密工业有限公司", "制造业", "B", "zhaomin"},
            {"融通资本管理有限公司", "金融", "B", "lij"},
            {"博文教育科技有限公司", "教育", "C", "wanglei"},
            {"瑞康生物医药有限公司", "医疗", "A", "zhaomin"}
    };

    private void seedCustomers() {
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < CUSTOMER_DATA.length; i++) {
            String[] d = CUSTOMER_DATA[i];
            Customer c = new Customer();
            c.setName(d[0]);
            c.setIndustry(d[1]);
            c.setCustomerLevel(d[2]);
            c.setPhone("0571-" + (86000000 + i * 137));
            c.setEmail("contact" + (i + 1) + "@" + pinyin(i) + ".com");
            c.setAddress("浙江省杭州市" + new String[]{"西湖区", "滨江区", "余杭区", "拱墅区", "上城区"}[i % 5]
                    + "创新路" + (100 + i * 7) + "号");
            c.setOwnerId(userIds.get(d[3]));
            c.setStatus(i % 9 == 7 ? "POTENTIAL" : (i % 11 == 5 ? "WON" : "FOLLOWING"));
            c.setRemark(i % 3 == 0 ? "重点维护客户，季度回访。" : (i % 3 == 1 ? "关注年度续约节点。" : null));
            c.setCreatedAt(now.minusDays(150 - i * 5).withHour(9 + i % 8).withMinute(10 * (i % 5)));
            c.setUpdatedAt(now.minusDays(i % 12).withHour(14 + i % 6).withMinute(5 * (i % 6)));
            customerMapper.insert(c);
            customers.add(c);
        }
    }

    private String pinyin(int i) {
        return new String[]{"hengyuan", "zhongke", "huijin", "xingye", "kangning", "yunfan", "lanhai", "ruisi",
                "jinding", "hemu", "huakang", "youxuan", "yuanhang", "lingxi", "qingshan", "dingsheng",
                "zhixing", "antai", "yuexiang", "tuowei", "hengji", "shengshi", "xincheng", "meinian",
                "linli", "shulian", "desheng", "rongtong", "bowen", "ruikang"}[i];
    }

    private void seedFollowRecords() {
        String[] contents = {
                "电话回访，客户对年度服务方案表示认可，约定下周现场演示。",
                "上门拜访，了解客户新一期采购计划，预算约 80 万元。",
                "发送产品资料与报价单，等待客户内部评审。",
                "客户反馈系统使用顺利，希望增购两个坐席。",
                "参加客户季度供应商会议，确认续约意向。",
                "微信沟通，客户暂缓立项，保持季度跟进。",
                "演示销售漏斗报表，客户重点关注数据权限与导出能力。",
                "处理客户投诉，协调实施团队完成现场排查并输出报告。",
                "对接客户信息中心，确认接口规范与联调时间。",
                "客户新任采购负责人到访，重新梳理合作范围。",
                "季度经营复盘会，客户认可交付质量并推荐兄弟单位。",
                "发送合同续签版本，等待法务用印。"
        };
        String[] types = {"电话沟通", "上门拜访", "微信沟通", "线上会议", "客户接待"};
        LocalDateTime now = LocalDateTime.now();
        int n = 0;
        for (int i = 0; i < customers.size(); i++) {
            Customer c = customers.get(i);
            int times = 1 + (i % 3);
            for (int j = 0; j < times; j++) {
                FollowRecord f = new FollowRecord();
                f.setCustomerId(c.getId());
                f.setContent(contents[n % contents.length]);
                f.setFollowType(types[n % types.length]);
                f.setUserId(c.getOwnerId());
                f.setFollowTime(now.minusDays(3 + n * 2).withHour(9 + n % 9).withMinute(15 * (n % 4)));
                followMapper.insert(f);
                n++;
            }
        }
    }

    private void seedTransferRecords() {
        // 王磊离职前已完成 2 位客户的交接，保留其余客户用于现场演示转移
        List<Customer> moved = customers.stream()
                .filter(c -> c.getOwnerId().equals(userIds.get("wanglei")))
                .limit(2).toList();
        LocalDateTime time = LocalDateTime.now().minusDays(9).withHour(16).withMinute(20);
        for (Customer c : moved) {
            Customer update = new Customer();
            update.setId(c.getId());
            update.setOwnerId(userIds.get("zhaomin"));
            update.setUpdatedAt(time);
            customerMapper.updateById(update);
            c.setOwnerId(userIds.get("zhaomin"));

            TransferLog log = new TransferLog();
            log.setCustomerId(c.getId());
            log.setFromUserId(userIds.get("wanglei"));
            log.setToUserId(userIds.get("zhaomin"));
            log.setOperatorId(userIds.get("manager"));
            log.setTransferTime(time);
            log.setReason("员工离职，客户资源交接");
            transferLogMapper.insert(log);
        }
    }

    private void seedOpportunities() {
        String[] subjects = {
                "恒远科技 CRM 年度续约", "中科智造销售管理二期", "汇金金融客户数据治理",
                "星野教育招生线索管理", "康宁医疗售后服务数字化", "云帆零售会员运营平台",
                "蓝海新材料渠道协同", "睿思数据 BI 报表扩展", "金鼎财富移动展业",
                "禾木教育校区管理系统", "华康健康客户全景视图", "优选生活电商客服工单",
                "灵犀智能销售自动化", "青山环保项目型销售", "安泰医疗集团统一客户库",
                "拓维信息营销中台", "盛世投资客户尽调管理", "瑞康生物医药渠道管理"
        };
        String[] stages = {"CONTACT", "NEED", "PROPOSAL", "NEGOTIATION", "WON", "LOST"};
        int[] stageMap = {0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 4, 4, 4, 5, 5};
        long[] amounts = {480000, 860000, 1200000, 360000, 720000, 1080000, 540000, 680000, 950000,
                300000, 1500000, 460000, 880000, 1250000, 760000, 620000, 1680000, 580000, 990000, 420000, 300000};
        String[] sources = {"咨询", "拓展", "线索", "增购"};
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < amounts.length; i++) {
            Opportunity o = new Opportunity();
            o.setSubject(subjects[i % subjects.length]);
            o.setCustomerId(customers.get(i % customers.size()).getId());
            o.setSource(sources[i % sources.length]);
            o.setAmount(BigDecimal.valueOf(amounts[i]));
            o.setStage(stages[stageMap[i]]);
            o.setProbability(stageProbability(o.getStage()));
            o.setOwnerId(customers.get(i % customers.size()).getOwnerId());
            o.setExpectedDate(LocalDate.now().plusDays(20 + i * 5));
            o.setRemark("客户预算已确认，按季度推进。");
            o.setCreatedAt(now.minusDays(90 - i * 3).withHour(10).withMinute(20));
            o.setUpdatedAt(now.minusDays(i % 15).withHour(15).withMinute(30));
            opportunityMapper.insert(o);
        }
    }

    private int stageProbability(String stage) {
        switch (stage) {
            case "CONTACT": return 15;
            case "NEED": return 35;
            case "PROPOSAL": return 55;
            case "NEGOTIATION": return 80;
            case "WON": return 100;
            default: return 0;
        }
    }

    private void seedClues() {
        String[][] data = {
                {"周女士", "启明新能源科技有限公司", "官网", "NEW"},
                {"刘经理", "东岸物流集团", "展会", "NEW"},
                {"陈总", "和光文创", "转介绍", "FOLLOWING"},
                {"孙主管", "北辰药业", "广告", "NEW"},
                {"吴先生", "云栖软件园", "拜访", "FOLLOWING"},
                {"郑女士", "朴石建筑设计", "转介绍", "CONVERTED"},
                {"王经理", "壹号食品", "展会", "FOLLOWING"},
                {"李总", "华宇重工", "官网", "NEW"},
                {"赵女士", "沐光医美", "广告", "INVALID"},
                {"钱经理", "千帆供应链", "转介绍", "CONVERTED"},
                {"冯先生", "智谷产业园", "拜访", "FOLLOWING"},
                {"何女士", "蓝岸咖啡", "广告", "INVALID"}
        };
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < data.length; i++) {
            Clue c = new Clue();
            c.setName(data[i][0]);
            c.setCompany(data[i][1]);
            c.setPhone("139" + (10000000 + i * 731));
            c.setSource(data[i][2]);
            c.setStatus(data[i][3]);
            c.setOwnerId(new Long[]{userIds.get("lij"), userIds.get("zhaomin"),
                    userIds.get("chenhao")}[i % 3]);
            c.setRemark("客户希望了解行业标杆案例与实施周期。");
            c.setCreatedAt(now.minusDays(40 - i * 2).withHour(11).withMinute(10));
            c.setUpdatedAt(now.minusDays(i % 8).withHour(16).withMinute(5));
            clueMapper.insert(c);
        }
    }

    private void seedServices() {
        String[] titles = {
                "CRM 系统操作培训申请", "历史客户数据迁移异常排查", "新员工账号与权限配置",
                "销售漏斗报表口径确认", "移动端登录故障处理", "第二期实施需求沟通",
                "客户数据重复记录合并", "第三方接口对接联调支持", "大客户现场演示环境准备",
                "服务工单流转规则咨询", "客户导出功能性能优化", "季度数据备份与恢复演练",
                "营销机会阶段配置调整", "移动端消息推送异常", "客户等级规则重新梳理",
                "报价单模板定制", "系统安全加固巡检", "年度服务总结报告支持"
        };
        String[] types = {"咨询", "实施", "售后", "投诉"};
        String[] priorities = {"URGENT", "NORMAL", "LOW", "NORMAL"};
        String[] statuses = {"PENDING", "PENDING", "PENDING", "PENDING", "PENDING",
                "PROCESSING", "PROCESSING", "PROCESSING", "PROCESSING", "PROCESSING", "PROCESSING", "PROCESSING",
                "ARCHIVED", "ARCHIVED", "ARCHIVED", "ARCHIVED", "ARCHIVED", "ARCHIVED"};
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < titles.length; i++) {
            ServiceTicket t = new ServiceTicket();
            t.setTitle(titles[i]);
            t.setCustomerId(customers.get((i * 3) % customers.size()).getId());
            t.setServiceType(types[i % types.length]);
            t.setPriority(priorities[i % priorities.length]);
            t.setCreatorId(i % 2 == 0 ? userIds.get("lij") : userIds.get("zhaomin"));
            t.setDescription("客户提出服务请求，需在规定时限内响应并反馈处理结果。");
            t.setStatus(statuses[i]);
            LocalDateTime created = now.minusDays(20 - i).withHour(9 + i % 8).withMinute(20);
            t.setCreatedAt(created);
            if (!"PENDING".equals(t.getStatus())) {
                Long assignee = new Long[]{userIds.get("lij"), userIds.get("zhaomin"),
                        userIds.get("chenhao"), userIds.get("manager")}[i % 4];
                t.setAssigneeId(assignee);
                t.setAssignedAt(created.plusHours(2));
            }
            if ("ARCHIVED".equals(t.getStatus()) || i % 3 == 1 && !"PENDING".equals(t.getStatus())) {
                t.setProcessedAt(created.plusDays(1));
                t.setProcessResult("已完成问题定位与处理，客户确认结果并同意关闭工单。");
            }
            if ("ARCHIVED".equals(t.getStatus())) {
                t.setArchivedAt(created.plusDays(2));
            }
            serviceMapper.insert(t);
            writeServiceLogs(t, created);
        }
    }

    private void writeServiceLogs(ServiceTicket t, LocalDateTime created) {
        log(t.getId(), "CREATE", null, "PENDING", t.getCreatorId(), created, "创建服务工单：" + t.getTitle());
        if (!"PENDING".equals(t.getStatus())) {
            log(t.getId(), "ASSIGN", "PENDING", "PROCESSING", userIds.get("manager"),
                    created.plusHours(2), "分配处理人，要求 24 小时内响应");
        }
        if (t.getProcessedAt() != null) {
            log(t.getId(), "PROCESS", "PROCESSING", "PROCESSING", t.getAssigneeId(),
                    t.getProcessedAt(), "提交处理结果并同步客户");
        }
        if (t.getArchivedAt() != null) {
            log(t.getId(), "ARCHIVE", "PROCESSING", "ARCHIVED", userIds.get("manager"),
                    t.getArchivedAt(), "客户确认处理结果，工单归档");
        }
    }

    private void log(Long serviceId, String action, String from, String to, Long operatorId,
                     LocalDateTime time, String content) {
        ServiceLog l = new ServiceLog();
        l.setServiceId(serviceId);
        l.setLogAction(action);
        l.setFromStatus(from);
        l.setToStatus(to);
        l.setOperatorId(operatorId);
        l.setContent(content);
        l.setCreatedAt(time);
        serviceLogMapper.insert(l);
    }
}
