# CRM 客户管理系统

> 软件工程综合实践 R（SJ003303）课程设计 · 可运行前后端分离系统
> 技术栈：SpringBoot + MyBatis-Plus + MySQL/H2 + Redis + 动态数据源 / Vue 3 + Element Plus + ECharts

系统面向企业内部销售团队，覆盖 **系统设置、客户管理、营销管理、服务管理、统计报表** 五大模块，实现客户资料统一沉淀、跟进过程留痕、离职客户平滑交接、服务工单状态机与经营数据可视化。

---

## 目录

- [界面预览](#界面预览)
- [功能清单](#功能清单)
- [技术架构](#技术架构)
- [工程结构](#工程结构)
- [快速启动](#快速启动)
- [演示账号与演示路径](#演示账号与演示路径)
- [核心设计说明](#核心设计说明)
- [接口概览](#接口概览)
- [数据库设计](#数据库设计)
- [交付文档](#交付文档)
- [已验证结果](#已验证结果)

---

## 界面预览

| 登录页 | 工作台 |
| --- | --- |
| ![登录页](docs/screenshots/login.png) | ![工作台](docs/screenshots/dashboard.png) |

| 客户管理 | 客户详情 / 跟进 |
| --- | --- |
| ![客户管理](docs/screenshots/customers.png) | ![客户详情](docs/screenshots/customer-detail.png) |

| 离职客户转移 | 营销机会管道 |
| --- | --- |
| ![客户转移](docs/screenshots/transfer.png) | ![营销管道](docs/screenshots/pipeline.png) |

| 服务工单 | 服务处理链路 |
| --- | --- |
| ![服务工单](docs/screenshots/services.png) | ![工单详情](docs/screenshots/service-detail.png) |

![统计报表](docs/screenshots/report.png)

视觉方向为「纸上账房 / Editorial Ledger」：宣纸底、墨色侧栏、朱砂印章、宋体标题与衬线数字，避免通用后台模板的视觉同质化。

---

## 功能清单

| 模块 | 功能点 | 实现说明 |
| --- | --- | --- |
| 系统设置 | 登录认证 | JWT 签发与校验，Redis 令牌会话（未部署 Redis 时自动降级为进程内令牌） |
| 系统设置 | 用户与角色管理 | 账号分配、角色绑定、在职/离职状态、BCrypt 密码存储 |
| 系统设置 | RBAC 权限 | 14 项权限、5 个权限域；后端 `@RequirePerm` 注解 + 前端 `v-perm` 指令双重校验 |
| 系统设置 | 数据字典 | 客户等级、行业、服务类型、线索来源等枚举统一维护，本地缓存 + 变更失效 |
| 客户管理 | 客户资料管理 | 增删改查、详情抽屉、负责人归属、数据范围控制（销售仅见本人客户） |
| 客户管理 | 跟进记录 | 按客户查看历史，记录跟进方式、时间与内容，列表按时间倒序 |
| 客户管理 | 高级查询与多条件筛选（扩展） | 名称模糊 + 等级 + 行业 + 状态 + 负责人 + 创建时间区间组合筛选 |
| 客户管理 | 数据分页（扩展） | MyBatis-Plus 分页插件，页容量 10/20/50 切换 |
| 客户管理 | 离职客户转移（扩展） | 事务内批量变更负责人 + 逐条写入转移留痕，任一步失败整体回滚 |
| 营销管理 | 营销机会 | 管道/列表双视图、阶段推进、金额与概率、拖拽调整阶段、赢单/输单 |
| 营销管理 | 销售线索 | 线索录入、状态流转、一键转化生成客户档案并回写转化结果 |
| 服务管理 | 服务工单 | 创建 → 分配 → 处理 → 归档状态机，每次变更记录操作人、时间与处理意见 |
| 统计报表 | 销售漏斗 | 各阶段商机数量与金额，ECharts 漏斗图 + 阶段明细 |
| 统计报表 | 客户构成 | 行业分布环形图与占比条 |
| 统计报表 | 员工业绩 | 赢单金额 / 在途商机双序列排名 |
| 统计报表 | 趋势分析 | 近六个月新增客户与跟进记录双折线 |
| 非功能 | 统一响应与异常 | 统一 `{code,message,data}` 结构，全局异常拦截，业务异常可追溯 |
| 非功能 | 读写分离 | `dynamic-datasource` + `@DS("slave")`，客户查询与报表读取路由从库 |
| 非功能 | 部署 | Docker Compose（MySQL 8 + Redis 7 + 后端 + Nginx 前端） |

---

## 技术架构

```
┌─────────────────────────────┐
│  Vue 3 + Element Plus       │
│  ECharts / Pinia / Axios    │
└──────────────┬──────────────┘
               │ /api（JWT）
┌──────────────▼──────────────┐
│  SpringBoot 2.7 单体分层     │
│  Controller → Service →     │
│  Mapper（MyBatis-Plus）      │
├──────────────┬──────────────┤
│  JWT + RBAC  │  动态数据源   │
└──────┬───────┴──────┬───────┘
       │              │
  ┌────▼────┐    ┌────▼──────────────┐
  │ Redis   │    │ MySQL 8 master    │
  │ token / │    │ MySQL 8 slave     │
  │ 会话     │    │ （H2 兼容模式开发）│
  └─────────┘    └───────────────────┘
```

| 层次 | 选型 |
| --- | --- |
| 后端 | SpringBoot 2.7.18、MyBatis-Plus 3.5.3.1、dynamic-datasource 3.6.1 |
| 认证 | JJWT 0.11.5、BCrypt（spring-security-crypto） |
| 数据库 | MySQL 8.0（生产）/ H2 文件库（开发，MySQL 兼容模式） |
| 缓存 | Redis（登录令牌 + 字典缓存位），无 Redis 时自动降级 |
| 前端 | Vue 3.4、Vite 5.4、Element Plus 2.8、ECharts 5.5、Pinia、Vue Router 4 |
| 部署 | Docker Compose + Nginx |

---

## 工程结构

```
work2/
├── crm-backend/                    # SpringBoot 后端
│   ├── src/main/java/com/crm/
│   │   ├── common/                 # 统一响应、分页、异常
│   │   ├── config/                 # Web、MyBatis-Plus、密码器
│   │   ├── security/               # JWT、TokenStore、拦截器、权限注解
│   │   ├── init/                   # 种子数据（11 张表 + 演示数据）
│   │   └── module/
│   │       ├── auth/               # 登录认证
│   │       ├── system/             # 用户 / 角色 / 权限 / 字典
│   │       ├── customer/           # 客户 / 跟进 / 转移
│   │       ├── marketing/          # 营销机会 / 线索
│   │       ├── service/            # 服务工单状态机
│   │       └── report/             # 统计聚合
│   └── src/main/resources/
│       ├── schema.sql              # 双库兼容建表脚本
│       ├── application-dev.yml     # H2 开发环境（默认）
│       └── application-mysql.yml   # MySQL + Redis + 双数据源
├── crm-frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── api/                    # 接口封装
│   │   ├── components/             # 图表、头像、状态徽标、页头
│   │   ├── layouts/MainLayout.vue  # 侧栏 + 顶栏
│   │   ├── stores/                 # 登录态、字典缓存
│   │   ├── styles/index.css        # 设计系统与 Element Plus 覆写
│   │   ├── utils/                  # 常量、格式化、图表主题
│   │   └── views/                  # 登录 / 工作台 / 五大模块页面
│   ├── nginx.conf                  # 生产反代
│   └── Dockerfile
├── sql/crm_mysql.sql               # MySQL 建库 + 索引脚本
├── docs/
│   ├── 测试文档.md                  # 测试用例、缺陷与结论（≥2 页）
│   ├── 项目实现说明.md              # 与《项目技术文档》第四章对应
│   └── screenshots/                # 运行界面截图
├── docker-compose.yml              # 一键演示环境
├── start-dev.bat                   # Windows 开发环境启动
└── README.md
```

---

## 快速启动

### 方式一：本地开发（推荐，零外部依赖）

环境要求：**JDK 17、Maven 3.9+、Node.js 18+**。

```bash
# 1. 构建后端
cd crm-backend
mvn -DskipTests package

# 2. 启动后端（默认 dev profile，使用 H2 文件库，自动建表并写入演示数据）
java -jar target/crm-backend-1.0.0.jar

# 3. 新开终端，启动前端
cd crm-frontend
npm install
npm run dev
```

访问 <http://localhost:5173>。后端默认端口 `8080`，H2 控制台 `/h2-console`（JDBC URL 见 `application-dev.yml`）。

- 首次启动会在 `crm-backend/data/` 下生成 H2 数据库并自动灌入演示数据；
- 需要恢复初始数据时，停止后端并删除 `crm-backend/data/` 目录即可；
- Windows 可直接双击 `start-dev.bat`（需已安装 Maven / Node）。

### 方式二：Docker Compose（MySQL + Redis 全链路）

```bash
docker compose up -d --build
```

访问 <http://localhost:8088>。服务包含：

| 服务 | 端口 | 说明 |
| --- | --- | --- |
| frontend | 8088 | Nginx 静态资源 + `/api` 反向代理 |
| backend | 8080 | SpringBoot（`mysql` profile） |
| mysql | 3306 | MySQL 8.0，自动执行 `sql/crm_mysql.sql` |
| redis | 6379 | 登录令牌与缓存 |

### 方式三：连接本机 MySQL / Redis

```bash
# 先创建数据库（可选，应用也会自动建表）
mysql -uroot -p < sql/crm_mysql.sql

cd crm-backend
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

`application-mysql.yml` 支持环境变量覆盖：`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_USER`、`MYSQL_PASSWORD`、`REDIS_HOST`、`REDIS_PORT`。将 `slave` 数据源指向真实从库（如 3307）即可现场演示读写分离。

---

## 演示账号与演示路径

| 账号 | 密码 | 角色 | 权限概览 |
| --- | --- | --- | --- |
| `admin` | `123456` | 系统管理员 | 全部权限：用户/角色/字典/业务/报表 |
| `manager` | `123456` | 销售经理 | 客户转移、客户删除、工单分配与归档、报表 |
| `lij` | `123456` | 销售人员 | 本人客户维护、跟进、营销、工单处理、报表查看 |
| `zhaomin` | `123456` | 销售人员 | 同上 |
| `chenhao` | `123456` | 销售人员 | 同上 |
| `wanglei` | `123456` | 销售人员（已离职） | 已停用，仅用于客户转移演示 |

**5 分钟演示路径**

1. `admin` 登录 → 工作台查看漏斗、构成、业绩、趋势；
2. 客户管理 → 多条件筛选 → 打开客户详情 → 新增跟进记录；
3. 客户管理 → 离职客户转移 → 选择「王磊 · 4 位客户」→ 全选 → 接收人赵敏 → 确认，查看转移记录；
4. 营销机会 → 拖拽卡片推进阶段 → 销售线索 → 一键转化为客户；
5. 服务工单 → 待分配工单：分配 → 填写处理结果 → 归档，打开详情查看完整处理链路；
6. 统计报表查看漏斗与业绩；系统设置中调整「销售人员」角色权限；
7. 退出后以 `lij` 登录，验证菜单隐藏、仅 8 位本人客户、转移按钮不可见。

---

## 核心设计说明

### 1. JWT + Redis 登录态

- 登录成功后签发 JWT，同时把 `LoginUser`（含角色与权限集合）写入 `TokenStore`；
- 拦截器统一校验 JWT 签名、有效期与令牌会话，并基于 `@RequirePerm` 校验接口权限；
- `crm.redis.enabled=true` 时使用 `RedisTokenStore`，否则使用 `InMemoryTokenStore`，保证开发环境零依赖可运行。

### 2. RBAC 双层校验

- 后端：权限注解 + 拦截器，越权请求返回 `403`；
- 前端：`v-perm` 指令移除无权按钮，路由 `meta.perm` 阻止直接输入 URL 越权访问；
- 实际验证：销售账号访问客户转移接口返回「当前账号无此操作权限」，客户列表仅返回本人 8 位客户。

### 3. 离职客户转移的事务一致性

`CustomerService.transfer` 使用 `@Transactional`：

1. 校验原负责人为离职状态、新负责人为在职状态；
2. 筛选原负责人名下客户（支持勾选子集）；
3. 批量更新 `owner_id`；
4. 为每位客户写入 `crm_transfer_log`（原负责人、新负责人、操作人、时间、原因）。

任一步异常整体回滚，避免「客户已改归属但没有留痕」或「部分客户转移」的中间态。

### 4. 服务工单状态机

```
PENDING（待分配） --assign--> PROCESSING（处理中） --process--> 处理中（记录处理结果） --archive--> ARCHIVED（已归档）
```

- 非法流转由服务端拦截：未处理先归档返回「请先填写处理结果」；已归档不可再次分配；
- `crm_service_log` 记录动作、前后状态、操作人、说明与时间，详情页按时间线展示完整链路；
- 分配时校验处理人在职状态，离职员工不可被分配。

### 5. 动态数据源读写分离

- 客户查询、详情、跟进、转移记录与报表聚合标注 `@DS("slave")`；
- 所有写操作默认走 `master`；
- 开发环境 master/slave 指向同一 H2 文件，生产配置可指向真实从库，实现演示与部署的一致切换。

### 6. 报表模块

统计聚合在 `ReportService` 中以清晰的模块边界实现（可独立拆分微服务）：

- 工作台接口一次性返回总览、漏斗、行业、业绩、趋势、最新跟进与待分配工单；
- 前端 ECharts 统一墨色/朱砂/松绿主题，避免默认配色。

> 课程执行计划中「统计报表独立微服务 + Nacos/OpenFeign」属于可降级项。当前实现为单体内的独立报表模块，接口边界已按微服务方式设计；部署 Nacos 后可将 `ReportController/ReportService` 迁出为独立服务。

---

## 接口概览

统一响应：`{ "code": 0, "message": "ok", "data": ... }`；鉴权头：`Authorization: Bearer <token>`。
启动后访问 Swagger 在线文档：<http://localhost:8080/swagger-ui.html>（OpenAPI JSON：`/v3/api-docs`）。

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 认证 | POST | `/api/auth/login` | 登录，返回 token 与权限 |
| 认证 | GET | `/api/auth/me` | 当前登录用户 |
| 认证 | POST | `/api/auth/logout` | 注销令牌 |
| 用户 | GET/POST/PUT/DELETE | `/api/users` | 用户分页、新增、修改、删除 |
| 用户 | PUT | `/api/users/{id}/status` | 在职/离职状态 |
| 角色 | GET | `/api/roles`、`/api/permissions` | 角色与权限矩阵 |
| 角色 | PUT | `/api/roles/{id}/permissions` | 更新角色权限 |
| 字典 | GET | `/api/dicts/grouped` | 全量字典分组 |
| 字典 | POST/PUT/DELETE | `/api/dicts` | 字典维护 |
| 客户 | GET | `/api/customers` | 高级查询 + 分页 |
| 客户 | POST/PUT/DELETE | `/api/customers/{id}` | 客户维护 |
| 客户 | GET/POST | `/api/customers/{id}/follows` | 跟进记录 |
| 客户 | PUT | `/api/customers/transfer` | 离职客户批量转移 |
| 客户 | GET | `/api/customers/transfer-logs` | 转移留痕 |
| 营销 | GET/POST/PUT/DELETE | `/api/opportunities` | 营销机会 |
| 营销 | PUT | `/api/opportunities/{id}/stage` | 阶段推进 |
| 线索 | GET/POST/PUT/DELETE | `/api/clues` | 线索维护 |
| 线索 | POST | `/api/clues/{id}/convert` | 转化为客户 |
| 服务 | GET/POST | `/api/services` | 工单列表 / 创建 |
| 服务 | PUT | `/api/services/{id}/assign` | 分配 |
| 服务 | PUT | `/api/services/{id}/process` | 填写处理结果 |
| 服务 | PUT | `/api/services/{id}/archive` | 归档 |
| 服务 | GET | `/api/services/{id}/logs` | 处理链路 |
| 报表 | GET | `/api/report/dashboard` | 工作台聚合 |
| 报表 | GET | `/api/report/funnel` / `industry` / `performance` / `trend` | 分项统计 |

---

## 数据库设计

12 张表（含 1 张角色权限关联表）：`sys_user`、`sys_role`、`sys_permission`、`sys_role_permission`、`sys_dict`、`crm_customer`、`crm_follow_record`、`crm_opportunity`、`crm_clue`、`crm_service`、`crm_service_log`、`crm_transfer_log`。

- 完整 MySQL 建库与索引脚本：[`sql/crm_mysql.sql`](sql/crm_mysql.sql)
- 双库兼容自动建表：[`crm-backend/src/main/resources/schema.sql`](crm-backend/src/main/resources/schema.sql)
- 演示数据：30 位客户、60 条跟进、21 个营销机会、12 条线索、18 张工单、2 条历史转移记录

---

## 交付文档

- [项目技术文档 V1.0（已回填）](D:/work2/CRM客户管理系统项目技术文档-v1.0.docx)：六章正文、四张设计图、26 条测试用例、6 项缺陷、6 张界面截图，目录已更新；
- [项目技术文档 PDF](D:/work2/docs/CRM客户管理系统项目技术文档-v1.0.pdf)：排版定稿版本，便于直接查阅与打印；
- [答辩汇报 PPT（15 页）](D:/work2/docs/CRM客户管理系统-答辩汇报.pptx) / [PDF 版](D:/work2/docs/CRM客户管理系统-答辩汇报.pdf)：问题、架构、权限、转移、状态机、报表、测试与演示路径；
- [答辩演示脚本](docs/答辩演示脚本.md)：8–10 分钟逐页讲解、5 分钟系统演示步骤与 10 个高频问答；
- [个人课程设计报告 · 成员A](D:/work2/docs/个人课程设计报告-成员A.docx) / [PDF](D:/work2/docs/个人课程设计报告-成员A.pdf)：项目经理 / 后端视角；
- [个人课程设计报告 · 成员B](D:/work2/docs/个人课程设计报告-成员B.docx) / [PDF](D:/work2/docs/个人课程设计报告-成员B.pdf)：前端 / 测试视角；
- [测试文档](docs/测试文档.md)：26 条测试用例、6 个缺陷记录、通过率与结论，可直接用于课程测试文档；
- [项目实现说明](docs/项目实现说明.md)：按《项目技术文档》第四章结构整理，含包结构、关键实现与界面截图；
- [设计图源文件](docs/diagrams)：总体架构图、功能结构图、E-R 图、服务工单状态机图；
- [CRM执行计划](CRM执行计划.md)：五周进度、分工与答辩要点；
- [交付物清单与完成度审计](DELIVERABLES.md)：逐项对照大纲交付物，记录验证证据与明确边界。

---

## 已验证结果

以下结果均在本机实际运行验证：

- 后端编译通过，`/api/health` 正常，H2 自动建表与 12 张表种子数据写入成功；
- 登录、客户多条件查询、分页、详情、跟进、离职转移全链路通过；
- 销售账号数据范围：仅返回本人 8 位客户，客户转移按钮隐藏，接口越权返回 403；
- 工单状态机：离职员工分配被拦截；未处理先归档被拦截；分配 → 处理 → 归档全流程及 4 条日志写入成功；
- 报表接口返回 30 位客户、21 个商机、赢单 325 万、待分配 5 张等聚合数据；
- 前端 `npm run build` 构建通过，工作台、客户、营销管道、工单、报表、用户、角色、字典页面均已完成浏览器实测；
- Swagger 在线文档 `/swagger-ui/index.html` 与 OpenAPI JSON `/v3/api-docs` 均返回 200；
- 项目技术文档已回填完成：24 页（4 页前置 + 20 页正文），无残留占位符，目录已通过 LibreOffice 更新页码并导出 PDF；
- 使用 MySQL 8.0.12 临时实例验证 `mysql` profile：12 张表自动创建、30 位客户种子写入、登录 / 查询 / 报表 / 新增删除均通过。
