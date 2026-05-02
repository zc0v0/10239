package com.reconciliation.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class ChannelTransaction {
    private Long id;
    private String transNo;
    private String channel;
    private BigDecimal amount;
    private Timestamp transTime;
    private String status;
    private String merchantNo;
    private String orderNo;
    private BigDecimal fee;
    private String channelRefNo;
    private Timestamp createTime;
    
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
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public Timestamp getTransTime() {
        return transTime;
    }
    
    public void setTransTime(Timestamp transTime) {
        this.transTime = transTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMerchantNo() {
        return merchantNo;
    }
    
    public void setMerchantNo(String merchantNo) {
        this.merchantNo = merchantNo;
    }
    
    public String getOrderNo() {
        return orderNo;
    }
    
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
    
    public BigDecimal getFee() {
        return fee;
    }
    
    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
    
    public String getChannelRefNo() {
        return channelRefNo;
    }
    
    public void setChannelRefNo(String channelRefNo) {
        this.channelRefNo = channelRefNo;
    }
    
    public Timestamp getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }
}
