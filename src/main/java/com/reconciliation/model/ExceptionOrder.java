package com.reconciliation.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class ExceptionOrder {
    public enum ExceptionType {
        SHORT_AMOUNT,     // 短款
        LONG_AMOUNT,      // 长款
        AMOUNT_DIFF,      // 金额差异
        TIME_DIFF,        // 时间差异
        STATUS_DIFF,      // 状态差异
        MISSING_CHANNEL,  // 渠道缺失
        MISSING_INTERNAL, // 内部缺失
        DUPLICATE,        // 重复订单
        UNKNOWN           // 未知异常
    }
    
    public enum ExceptionLevel {
        CRITICAL,   // 严重
        HIGH,       // 高
        MEDIUM,     // 中
        LOW         // 低
    }
    
    public enum Status {
        NEW,            // 新建
        PROCESSING,     // 处理中
        RESOLVED,       // 已解决
        IGNORED         // 已忽略
    }
    
    private Long id;
    private String transNo;
    private String channel;
    private ExceptionType exceptionType;
    private ExceptionLevel exceptionLevel;
    private String exceptionDesc;
    private BigDecimal amount;
    private Status status;
    private Boolean blockFlag;
    private Boolean alertSent;
    private Timestamp createTime;
    private Timestamp updateTime;
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTransNo() {
        return transNo;
    }
    
    public void setTransNo(String transNo) {
        this.transNo = transNo;
    }
    
    public String getChannel() {
        return channel;
    }
    
    public void setChannel(String channel) {
        this.channel = channel;
    }
    
    public ExceptionType getExceptionType() {
        return exceptionType;
    }
    
    public void setExceptionType(ExceptionType exceptionType) {
        this.exceptionType = exceptionType;
    }
    
    public ExceptionLevel getExceptionLevel() {
        return exceptionLevel;
    }
    
    public void setExceptionLevel(ExceptionLevel exceptionLevel) {
        this.exceptionLevel = exceptionLevel;
    }
    
    public String getExceptionDesc() {
        return exceptionDesc;
    }
    
    public void setExceptionDesc(String exceptionDesc) {
        this.exceptionDesc = exceptionDesc;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public Boolean getBlockFlag() {
        return blockFlag;
    }
    
    public void setBlockFlag(Boolean blockFlag) {
        this.blockFlag = blockFlag;
    }
    
    public Boolean getAlertSent() {
        return alertSent;
    }
    
    public void setAlertSent(Boolean alertSent) {
        this.alertSent = alertSent;
    }
    
    public Timestamp getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
    
    public Timestamp getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }
}
