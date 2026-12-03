-- ============================================================
-- CRM 客户管理系统 · MySQL 8.0 建库脚本（含索引设计）
-- 说明：
--   1. 应用启动时会通过 classpath:schema.sql 自动建表；
--   2. 本脚本用于正式建库、补充索引与数据库设计文档留档；
--   3. 初始业务数据由后端 DataInitializer 在空库时自动写入。
-- 执行方式：mysql -uroot -p < sql/crm_mysql.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS crm
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE crm;

-- ----------------------------
-- 1. 角色表
-- ----------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    role_code   VARCHAR(50)  NOT NULL COMMENT '角色编码：ADMIN/MANAGER/SALES',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色说明',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- ----------------------------
-- 2. 权限表
-- ----------------------------
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id        BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    perm_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    perm_code VARCHAR(80) NOT NULL COMMENT '权限编码，用于后端注解与前端指令',
    module    VARCHAR(50) DEFAULT NULL COMMENT '所属模块',
    PRIMARY KEY (id),
    UNIQUE KEY uk_perm_code (perm_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- ----------------------------
-- 3. 用户表
-- ----------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password   VARCHAR(120) NOT NULL COMMENT 'BCrypt 密文',
    real_name  VARCHAR(50)  NOT NULL COMMENT '员工姓名',
    role_id    BIGINT       NOT NULL COMMENT '角色ID',
    phone      VARCHAR(30)  DEFAULT NULL COMMENT '联系电话',
    email      VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    status     TINYINT      DEFAULT 1 COMMENT '1在职 0离职/停用',
    created_at DATETIME     DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_user_role (role_id),
    KEY idx_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ----------------------------
-- 4. 角色权限关联表
-- ----------------------------
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    role_id       BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    PRIMARY KEY (role_id, permission_id),
    KEY idx_rp_permission (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ----------------------------
-- 5. 数据字典表
-- ----------------------------
DROP TABLE IF EXISTS sys_dict;
CREATE TABLE sys_dict (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    dict_type  VARCHAR(50) NOT NULL COMMENT '字典类型',
    dict_label VARCHAR(50) NOT NULL COMMENT '展示标签',
    dict_value VARCHAR(50) NOT NULL COMMENT '存储值',
    sort       INT         DEFAULT 0 COMMENT '排序',
    status     TINYINT     DEFAULT 1 COMMENT '1启用 0停用',
    PRIMARY KEY (id),
    KEY idx_dict_type (dict_type, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典表';

-- ----------------------------
-- 6. 客户表
-- ----------------------------
DROP TABLE IF EXISTS crm_customer;
CREATE TABLE crm_customer (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name           VARCHAR(100) NOT NULL COMMENT '客户名称',
    customer_level VARCHAR(10)  DEFAULT NULL COMMENT '客户等级 A/B/C/D',
    industry       VARCHAR(50)  DEFAULT NULL COMMENT '所属行业',
    phone          VARCHAR(30)  DEFAULT NULL COMMENT '联系电话',
    email          VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱',
    address        VARCHAR(255) DEFAULT NULL COMMENT '联系地址',
    owner_id       BIGINT       DEFAULT NULL COMMENT '负责人ID',
    status         VARCHAR(20)  DEFAULT 'FOLLOWING' COMMENT 'FOLLOWING/POTENTIAL/WON/LOST',
    remark         VARCHAR(500) DEFAULT NULL COMMENT '客户备注',
    created_at     DATETIME     DEFAULT NULL COMMENT '创建时间',
    updated_at     DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_customer_owner (owner_id),
    KEY idx_customer_name (name),
    KEY idx_customer_level (customer_level),
    KEY idx_customer_industry (industry),
    KEY idx_customer_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- ----------------------------
-- 7. 跟进记录表
-- ----------------------------
DROP TABLE IF EXISTS crm_follow_record;
CREATE TABLE crm_follow_record (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    customer_id BIGINT        NOT NULL COMMENT '客户ID',
    content     VARCHAR(1000) NOT NULL COMMENT '跟进内容',
    follow_type VARCHAR(20)   DEFAULT NULL COMMENT '跟进方式',
    follow_time DATETIME      DEFAULT NULL COMMENT '跟进时间',
    user_id     BIGINT        DEFAULT NULL COMMENT '跟进人ID',
    PRIMARY KEY (id),
    KEY idx_follow_customer (customer_id, follow_time),
    KEY idx_follow_user (user_id),
    KEY idx_follow_time (follow_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户跟进记录表';

-- ----------------------------
-- 8. 营销机会表
-- ----------------------------
DROP TABLE IF EXISTS crm_opportunity;
CREATE TABLE crm_opportunity (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    subject       VARCHAR(120)  NOT NULL COMMENT '机会主题',
    customer_id   BIGINT        DEFAULT NULL COMMENT '客户ID',
    source        VARCHAR(50)   DEFAULT NULL COMMENT '机会来源',
    amount        DECIMAL(12,2) DEFAULT 0 COMMENT '预计金额',
    probability   INT           DEFAULT 0 COMMENT '赢单概率',
    owner_id      BIGINT        DEFAULT NULL COMMENT '负责人ID',
    stage         VARCHAR(30)   DEFAULT NULL COMMENT 'CONTACT/NEED/PROPOSAL/NEGOTIATION/WON/LOST',
    expected_date DATE          DEFAULT NULL COMMENT '预计成交日期',
    remark        VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    created_at    DATETIME      DEFAULT NULL COMMENT '创建时间',
    updated_at    DATETIME      DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_opp_customer (customer_id),
    KEY idx_opp_owner (owner_id),
    KEY idx_opp_stage (stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销机会表';

-- ----------------------------
-- 9. 销售线索表
-- ----------------------------
DROP TABLE IF EXISTS crm_clue;
CREATE TABLE crm_clue (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(100) NOT NULL COMMENT '联系人',
    company     VARCHAR(120) DEFAULT NULL COMMENT '公司名称',
    phone       VARCHAR(30)  DEFAULT NULL COMMENT '联系电话',
    source      VARCHAR(50)  DEFAULT NULL COMMENT '线索来源',
    status      VARCHAR(20)  DEFAULT 'NEW' COMMENT 'NEW/FOLLOWING/CONVERTED/INVALID',
    owner_id    BIGINT       DEFAULT NULL COMMENT '负责人ID',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    customer_id BIGINT       DEFAULT NULL COMMENT '转化后的客户ID',
    created_at  DATETIME     DEFAULT NULL COMMENT '创建时间',
    updated_at  DATETIME     DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_clue_owner (owner_id),
    KEY idx_clue_status (status),
    KEY idx_clue_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售线索表';

-- ----------------------------
-- 10. 服务工单表
-- ----------------------------
DROP TABLE IF EXISTS crm_service;
CREATE TABLE crm_service (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    title          VARCHAR(120)  NOT NULL COMMENT '工单标题',
    customer_id    BIGINT        DEFAULT NULL COMMENT '客户ID',
    service_type   VARCHAR(50)   DEFAULT NULL COMMENT '服务类型',
    priority       VARCHAR(20)   DEFAULT 'NORMAL' COMMENT 'URGENT/NORMAL/LOW',
    creator_id     BIGINT        DEFAULT NULL COMMENT '创建人ID',
    assignee_id    BIGINT        DEFAULT NULL COMMENT '处理人ID',
    status         VARCHAR(20)   DEFAULT 'PENDING' COMMENT 'PENDING/PROCESSING/ARCHIVED',
    description    VARCHAR(1000) DEFAULT NULL COMMENT '问题描述',
    process_result VARCHAR(1000) DEFAULT NULL COMMENT '处理结果',
    created_at     DATETIME      DEFAULT NULL COMMENT '创建时间',
    assigned_at    DATETIME      DEFAULT NULL COMMENT '分配时间',
    processed_at   DATETIME      DEFAULT NULL COMMENT '处理完成时间',
    archived_at    DATETIME      DEFAULT NULL COMMENT '归档时间',
    PRIMARY KEY (id),
    KEY idx_service_customer (customer_id),
    KEY idx_service_status (status, created_at),
    KEY idx_service_assignee (assignee_id),
    KEY idx_service_creator (creator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务工单表';

-- ----------------------------
-- 11. 服务处理日志表
-- ----------------------------
DROP TABLE IF EXISTS crm_service_log;
CREATE TABLE crm_service_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    service_id  BIGINT       NOT NULL COMMENT '工单ID',
    log_action  VARCHAR(50)  DEFAULT NULL COMMENT 'CREATE/ASSIGN/PROCESS/ARCHIVE',
    from_status VARCHAR(20)  DEFAULT NULL COMMENT '变更前状态',
    to_status   VARCHAR(20)  DEFAULT NULL COMMENT '变更后状态',
    operator_id BIGINT       DEFAULT NULL COMMENT '操作人ID',
    content     VARCHAR(500) DEFAULT NULL COMMENT '操作说明',
    created_at  DATETIME     DEFAULT NULL COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_slog_service (service_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务工单处理日志表';

-- ----------------------------
-- 12. 客户转移记录表
-- ----------------------------
DROP TABLE IF EXISTS crm_transfer_log;
CREATE TABLE crm_transfer_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    customer_id   BIGINT       NOT NULL COMMENT '客户ID',
    from_user_id  BIGINT       DEFAULT NULL COMMENT '原负责人ID',
    to_user_id    BIGINT       DEFAULT NULL COMMENT '新负责人ID',
    operator_id   BIGINT       DEFAULT NULL COMMENT '操作人ID',
    transfer_time DATETIME     DEFAULT NULL COMMENT '转移时间',
    reason        VARCHAR(255) DEFAULT NULL COMMENT '转移原因',
    PRIMARY KEY (id),
    KEY idx_transfer_customer (customer_id),
    KEY idx_transfer_from (from_user_id),
    KEY idx_transfer_to (to_user_id),
    KEY idx_transfer_time (transfer_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户转移记录表';
