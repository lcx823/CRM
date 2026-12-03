-- ============================================================
-- CRM 客户管理系统 数据库结构
-- 兼容 MySQL 8.0 / H2 (MODE=MySQL)
-- ============================================================

CREATE TABLE IF NOT EXISTS sys_role (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name    VARCHAR(50)  NOT NULL,
    role_code    VARCHAR(50)  NOT NULL,
    description  VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS sys_permission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    perm_name   VARCHAR(50) NOT NULL,
    perm_code   VARCHAR(80) NOT NULL,
    module      VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL,
    password    VARCHAR(120) NOT NULL,
    real_name   VARCHAR(50)  NOT NULL,
    role_id     BIGINT       NOT NULL,
    phone       VARCHAR(30),
    email       VARCHAR(100),
    status      TINYINT      DEFAULT 1,
    created_at  DATETIME
);

CREATE TABLE IF NOT EXISTS sys_role_permission (
    role_id        BIGINT NOT NULL,
    permission_id  BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE IF NOT EXISTS sys_dict (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_type   VARCHAR(50)  NOT NULL,
    dict_label  VARCHAR(50)  NOT NULL,
    dict_value  VARCHAR(50)  NOT NULL,
    sort        INT          DEFAULT 0,
    status      TINYINT      DEFAULT 1
);

CREATE TABLE IF NOT EXISTS crm_customer (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100)  NOT NULL,
    customer_level  VARCHAR(10),
    industry        VARCHAR(50),
    phone           VARCHAR(30),
    email           VARCHAR(100),
    address         VARCHAR(255),
    owner_id        BIGINT,
    status          VARCHAR(20)   DEFAULT 'FOLLOWING',
    remark          VARCHAR(500),
    created_at      DATETIME,
    updated_at      DATETIME
);

CREATE TABLE IF NOT EXISTS crm_follow_record (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id  BIGINT       NOT NULL,
    content      VARCHAR(1000) NOT NULL,
    follow_type  VARCHAR(20),
    follow_time  DATETIME,
    user_id      BIGINT
);

CREATE TABLE IF NOT EXISTS crm_opportunity (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject        VARCHAR(120) NOT NULL,
    customer_id    BIGINT,
    source         VARCHAR(50),
    amount         DECIMAL(12,2) DEFAULT 0,
    probability    INT           DEFAULT 0,
    owner_id       BIGINT,
    stage          VARCHAR(30),
    expected_date  DATE,
    remark         VARCHAR(500),
    created_at     DATETIME,
    updated_at     DATETIME
);

CREATE TABLE IF NOT EXISTS crm_clue (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    name               VARCHAR(100) NOT NULL,
    company            VARCHAR(120),
    phone              VARCHAR(30),
    source             VARCHAR(50),
    status             VARCHAR(20) DEFAULT 'NEW',
    owner_id           BIGINT,
    remark             VARCHAR(500),
    customer_id        BIGINT,
    created_at         DATETIME,
    updated_at         DATETIME
);

CREATE TABLE IF NOT EXISTS crm_service (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(120) NOT NULL,
    customer_id    BIGINT,
    service_type   VARCHAR(50),
    priority       VARCHAR(20) DEFAULT 'NORMAL',
    creator_id     BIGINT,
    assignee_id    BIGINT,
    status         VARCHAR(20) DEFAULT 'PENDING',
    description    VARCHAR(1000),
    process_result VARCHAR(1000),
    created_at     DATETIME,
    assigned_at    DATETIME,
    processed_at   DATETIME,
    archived_at    DATETIME
);

CREATE TABLE IF NOT EXISTS crm_service_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_id    BIGINT NOT NULL,
    log_action    VARCHAR(50),
    from_status   VARCHAR(20),
    to_status     VARCHAR(20),
    operator_id   BIGINT,
    content       VARCHAR(500),
    created_at    DATETIME
);

CREATE TABLE IF NOT EXISTS crm_transfer_log (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id    BIGINT NOT NULL,
    from_user_id   BIGINT,
    to_user_id     BIGINT,
    operator_id    BIGINT,
    transfer_time  DATETIME,
    reason         VARCHAR(255)
);
