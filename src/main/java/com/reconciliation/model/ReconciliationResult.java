package com.reconciliation.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class ReconciliationResult {
    public enum Status {
        MATCHED,      // 匹配成功
        UNMATCHED,    // 未匹配
        SHORT,        // 短款
        LONG,         // 长款
        EXCEPTION     // 异常
    }
    
    public enum DiffType {
        NONE,         // 无差异
        AMOUNT,       // 金额差异
        TIME,         // 时间差异
        STATUS,       // 状态差异
        MULTIPLE      // 多项差异
    }
    
    private Long id;
    private Date reconDate;
    private String channel;
    private String internalTransNo;
    private String channelTransNo;
    private Status status;
    private BigDecimal internalAmount;
    private BigDecimal channelAmount;
    private BigDecimal diffAmount;
    private DiffType diffType;
    private String exceptionType;
    private String exceptionDesc;
    private Integer matchScore;
    private Timestamp createTime;
    private Timestamp updateTime;
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Date getReconDate() {
        return reconDate;
    }
    
    public void setReconDate(Date reconDate) {
        this.reconDate = reconDate;
    }
    
    public String getChannel() {
        return channel;
    }
    
    public void setChannel(String channel) {
        this.channel = channel;
    }
    
    public String getInternalTransNo() {
        return internalTransNo;
    }
    
    public void setInternalTransNo(String internalTransNo) {
        this.internalTransNo = internalTransNo;
    }
    
    public String getChannelTransNo() {
        return channelTransNo;
    }
    
    public void setChannelTransNo(String channelTransNo) {
        this.channelTransNo = channelTransNo;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public BigDecimal getInternalAmount() {
        return internalAmount;
    }
    
    public void setInternalAmount(BigDecimal internalAmount) {
        this.internalAmount = internalAmount;
    }
    
    public BigDecimal getChannelAmount() {
        return channelAmount;
    }
    
    public void setChannelAmount(BigDecimal channelAmount) {
        this.channelAmount = channelAmount;
    }
    
    public BigDecimal getDiffAmount() {
        return diffAmount;
    }
    
    public void setDiffAmount(BigDecimal diffAmount) {
        this.diffAmount = diffAmount;
    }
    
    public DiffType getDiffType() {
        return diffType;
    }
    
    public void setDiffType(DiffType diffType) {
        this.diffType = diffType;
    }
    
    public String getExceptionType() {
        return exceptionType;
    }
    
    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }
    
    public String getExceptionDesc() {
        return exceptionDesc;
    }
    
    public void setExceptionDesc(String exceptionDesc) {
        this.exceptionDesc = exceptionDesc;
    }
    
    public Integer getMatchScore() {
        return matchScore;
    }
    
    public void setMatchScore(Integer matchScore) {
        this.matchScore = matchScore;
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
