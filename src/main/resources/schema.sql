-- 交易流水表（内部系统）
CREATE TABLE IF NOT EXISTS internal_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trans_no VARCHAR(64) NOT NULL UNIQUE,
    channel VARCHAR(32) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    trans_time TIMESTAMP NOT NULL,
    status VARCHAR(16) NOT NULL,
    merchant_no VARCHAR(64),
    order_no VARCHAR(64),
    fee DECIMAL(18,2),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_trans_no (trans_no),
    INDEX idx_channel (channel),
    INDEX idx_trans_time (trans_time)
);

-- 交易流水表（外部渠道）
CREATE TABLE IF NOT EXISTS channel_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trans_no VARCHAR(64) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    trans_time TIMESTAMP NOT NULL,
    status VARCHAR(16) NOT NULL,
    merchant_no VARCHAR(64),
    order_no VARCHAR(64),
    fee DECIMAL(18,2),
    channel_ref_no VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_channel_trans (trans_no, channel),
    INDEX idx_trans_no (trans_no),
    INDEX idx_channel (channel),
    INDEX idx_trans_time (trans_time)
);

-- 对账结果表
CREATE TABLE IF NOT EXISTS reconciliation_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recon_date DATE NOT NULL,
    channel VARCHAR(32) NOT NULL,
    internal_trans_no VARCHAR(64),
    channel_trans_no VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    internal_amount DECIMAL(18,2),
    channel_amount DECIMAL(18,2),
    diff_amount DECIMAL(18,2),
    diff_type VARCHAR(32),
    exception_type VARCHAR(64),
    exception_desc VARCHAR(512),
    match_score INT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_recon_date (recon_date),
    INDEX idx_channel (channel),
    INDEX idx_status (status)
);

-- 清算明细表
CREATE TABLE IF NOT EXISTS settlement_detail (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    settlement_no VARCHAR(64) NOT NULL UNIQUE,
    recon_date DATE NOT NULL,
    channel VARCHAR(32) NOT NULL,
    trans_no VARCHAR(64),
    amount DECIMAL(18,2),
    fee DECIMAL(18,2),
    settlement_amount DECIMAL(18,2),
    status VARCHAR(32) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_settlement_no (settlement_no),
    INDEX idx_recon_date (recon_date)
);

-- 异常订单表
CREATE TABLE IF NOT EXISTS exception_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trans_no VARCHAR(64) NOT NULL,
    channel VARCHAR(32) NOT NULL,
    exception_type VARCHAR(64) NOT NULL,
    exception_level VARCHAR(16) NOT NULL,
    exception_desc VARCHAR(1024),
    amount DECIMAL(18,2),
    status VARCHAR(32) NOT NULL,
    block_flag BOOLEAN DEFAULT FALSE,
    alert_sent BOOLEAN DEFAULT FALSE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_trans_no (trans_no),
    INDEX idx_exception_type (exception_type),
    INDEX idx_status (status)
);

-- 分布式锁表
CREATE TABLE IF NOT EXISTS distributed_lock (
    lock_key VARCHAR(128) NOT NULL PRIMARY KEY,
    holder VARCHAR(128) NOT NULL,
    expire_time TIMESTAMP NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_expire_time (expire_time)
);
