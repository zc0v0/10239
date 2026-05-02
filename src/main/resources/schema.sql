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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_int_trans_no ON internal_transaction(trans_no);
CREATE INDEX IF NOT EXISTS idx_int_channel ON internal_transaction(channel);
CREATE INDEX IF NOT EXISTS idx_int_trans_time ON internal_transaction(trans_time);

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
    UNIQUE (trans_no, channel)
);

CREATE INDEX IF NOT EXISTS idx_ch_trans_no ON channel_transaction(trans_no);
CREATE INDEX IF NOT EXISTS idx_ch_channel ON channel_transaction(channel);
CREATE INDEX IF NOT EXISTS idx_ch_trans_time ON channel_transaction(trans_time);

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
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_rr_recon_date ON reconciliation_result(recon_date);
CREATE INDEX IF NOT EXISTS idx_rr_channel ON reconciliation_result(channel);
CREATE INDEX IF NOT EXISTS idx_rr_status ON reconciliation_result(status);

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
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_sd_settlement_no ON settlement_detail(settlement_no);
CREATE INDEX IF NOT EXISTS idx_sd_recon_date ON settlement_detail(recon_date);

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
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_eo_trans_no ON exception_order(trans_no);
CREATE INDEX IF NOT EXISTS idx_eo_exception_type ON exception_order(exception_type);
CREATE INDEX IF NOT EXISTS idx_eo_status ON exception_order(status);

-- 分布式锁表
CREATE TABLE IF NOT EXISTS distributed_lock (
    lock_key VARCHAR(128) NOT NULL PRIMARY KEY,
    holder VARCHAR(128) NOT NULL,
    expire_time TIMESTAMP NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_dl_expire_time ON distributed_lock(expire_time);
