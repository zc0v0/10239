package com.reconciliation.report;

import com.reconciliation.dao.ReconciliationResultDAO;
import com.reconciliation.dao.SettlementDetailDAO;
import com.reconciliation.model.ReconciliationResult;
import com.reconciliation.model.SettlementDetail;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SettlementGenerator {
    
    private final ReconciliationResultDAO resultDAO = new ReconciliationResultDAO();
    private final SettlementDetailDAO settlementDAO = new SettlementDetailDAO();
    
    public String generateSettlement(Date reconDate, String channel) throws Exception {
        String settlementNo = generateSettlementNo(reconDate, channel);
        
        List<ReconciliationResult> matchedResults = 
            resultDAO.findByReconDateAndChannel(reconDate, channel).stream()
                .filter(r -> r.getStatus() == ReconciliationResult.Status.MATCHED)
                .collect(java.util.stream.Collectors.toList());
        
        List<SettlementDetail> details = new ArrayList<>();
        
        for (ReconciliationResult result : matchedResults) {
            SettlementDetail detail = new SettlementDetail();
            detail.setSettlementNo(settlementNo);
            detail.setReconDate(reconDate);
            detail.setChannel(channel);
            detail.setTransNo(result.getInternalTransNo());
            detail.setAmount(result.getInternalAmount());
            detail.setFee(calculateFee(result.getInternalAmount()));
            detail.setSettlementAmount(calculateSettlementAmount(
                result.getInternalAmount(), detail.getFee()));
            detail.setStatus(SettlementDetail.Status.PENDING);
            details.add(detail);
        }
        
        settlementDAO.batchInsert(details);
        
        return settlementNo;
    }
    
    public List<SettlementSummary> generateAllSettlements(Date reconDate, String... channels) throws Exception {
        List<SettlementSummary> summaries = new ArrayList<>();
        
        if (channels == null || channels.length == 0) {
            channels = new String[]{"alipay", "wechat", "unionpay"};
        }
        
        for (String channel : channels) {
            String settlementNo = generateSettlement(reconDate, channel);
            
            List<SettlementDetail> details = settlementDAO.findBySettlementNo(settlementNo);
            
            SettlementSummary summary = new SettlementSummary();
            summary.settlementNo = settlementNo;
            summary.reconDate = reconDate;
            summary.channel = channel;
            summary.totalCount = details.size();
            summary.totalAmount = details.stream()
                .map(SettlementDetail::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            summary.totalFee = details.stream()
                .map(SettlementDetail::getFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            summary.totalSettlementAmount = details.stream()
                .map(SettlementDetail::getSettlementAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            summaries.add(summary);
        }
        
        return summaries;
    }
    
    private String generateSettlementNo(Date reconDate, String channel) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(reconDate);
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "SETTLE_" + channel.toUpperCase() + "_" + dateStr + "_" + uuid;
    }
    
    private BigDecimal calculateFee(BigDecimal amount) {
        if (amount == null) return BigDecimal.ZERO;
        return amount.multiply(new BigDecimal("0.006")).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
    
    private BigDecimal calculateSettlementAmount(BigDecimal amount, BigDecimal fee) {
        if (amount == null) amount = BigDecimal.ZERO;
        if (fee == null) fee = BigDecimal.ZERO;
        return amount.subtract(fee).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
    
    public int updateSettlementStatus(String settlementNo, SettlementDetail.Status status) throws Exception {
        return settlementDAO.updateStatus(settlementNo, status);
    }
    
    public List<SettlementDetail> getSettlementDetails(String settlementNo) throws Exception {
        return settlementDAO.findBySettlementNo(settlementNo);
    }
    
    public static class SettlementSummary {
        public String settlementNo;
        public Date reconDate;
        public String channel;
        public int totalCount;
        public BigDecimal totalAmount;
        public BigDecimal totalFee;
        public BigDecimal totalSettlementAmount;
    }
}
