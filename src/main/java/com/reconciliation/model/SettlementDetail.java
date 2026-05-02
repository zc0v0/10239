package com.reconciliation.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class SettlementDetail {
    public enum Status {
        PENDING,      // 待清算
        PROCESSING,   // 清算中
        COMPLETED,    // 已完成
        FAILED        // 清算失败
    }
    
    private Long id;
    private String settlementNo;
    private Date reconDate;
    private String channel;
    private String transNo;
    private BigDecimal amount;
    private BigDecimal fee;
    private BigDecimal settlementAmount;
    private Status status;
    private Timestamp createTime;
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSettlementNo() {
        return settlementNo;
    }
    
    public void setSettlementNo(String settlementNo) {
        this.settlementNo = settlementNo;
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
    
    public String getTransNo() {
        return transNo;
    }
    
    public void setTransNo(String transNo) {
        this.transNo = transNo;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public BigDecimal getFee() {
        return fee;
    }
    
    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
    
    public BigDecimal getSettlementAmount() {
        return settlementAmount;
    }
    
    public void setSettlementAmount(BigDecimal settlementAmount) {
        this.settlementAmount = settlementAmount;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public Timestamp getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
}
