package com.reconciliation.exception;

import com.reconciliation.dao.ExceptionOrderDAO;
import com.reconciliation.dao.ReconciliationResultDAO;
import com.reconciliation.model.ExceptionOrder;
import com.reconciliation.model.ReconciliationResult;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public class ExceptionHandler {
    
    private final ReconciliationResultDAO resultDAO = new ReconciliationResultDAO();
    private final ExceptionOrderDAO exceptionOrderDAO = new ExceptionOrderDAO();
    
    public static final BigDecimal CRITICAL_THRESHOLD = new BigDecimal("10000.00");
    public static final BigDecimal HIGH_THRESHOLD = new BigDecimal("1000.00");
    public static final BigDecimal MEDIUM_THRESHOLD = new BigDecimal("100.00");
    
    public int processExceptions(Date reconDate) throws Exception {
        List<ReconciliationResult> exceptions = resultDAO.findExceptionsByDate(reconDate);
        int count = 0;
        
        for (ReconciliationResult result : exceptions) {
            ExceptionOrder order = createExceptionOrder(result);
            if (order != null) {
                exceptionOrderDAO.insert(order);
                count++;
            }
        }
        
        return count;
    }
    
    private ExceptionOrder createExceptionOrder(ReconciliationResult result) {
        ExceptionOrder order = new ExceptionOrder();
        
        String transNo = result.getInternalTransNo();
        if (transNo == null) {
            transNo = result.getChannelTransNo();
        }
        order.setTransNo(transNo);
        order.setChannel(result.getChannel());
        order.setStatus(ExceptionOrder.Status.NEW);
        order.setBlockFlag(false);
        order.setAlertSent(false);
        
        BigDecimal amount = result.getDiffAmount();
        if (amount == null) {
            if (result.getInternalAmount() != null) {
                amount = result.getInternalAmount();
            } else if (result.getChannelAmount() != null) {
                amount = result.getChannelAmount();
            } else {
                amount = BigDecimal.ZERO;
            }
        }
        order.setAmount(amount);
        
        ExceptionOrder.ExceptionType exceptionType = determineExceptionType(result);
        order.setExceptionType(exceptionType);
        
        ExceptionOrder.ExceptionLevel exceptionLevel = determineExceptionLevel(exceptionType, amount);
        order.setExceptionLevel(exceptionLevel);
        
        order.setExceptionDesc(buildExceptionDesc(result, exceptionType));
        
        if (shouldBlock(exceptionType, exceptionLevel, amount)) {
            order.setBlockFlag(true);
        }
        
        return order;
    }
    
    private ExceptionOrder.ExceptionType determineExceptionType(ReconciliationResult result) {
        if (result.getStatus() == ReconciliationResult.Status.SHORT) {
            if ("MISSING_CHANNEL".equals(result.getExceptionType())) {
                return ExceptionOrder.ExceptionType.MISSING_CHANNEL;
            }
            return ExceptionOrder.ExceptionType.SHORT_AMOUNT;
        }
        
        if (result.getStatus() == ReconciliationResult.Status.LONG) {
            if ("MISSING_INTERNAL".equals(result.getExceptionType())) {
                return ExceptionOrder.ExceptionType.MISSING_INTERNAL;
            }
            return ExceptionOrder.ExceptionType.LONG_AMOUNT;
        }
        
        if (result.getDiffType() == ReconciliationResult.DiffType.AMOUNT) {
            return ExceptionOrder.ExceptionType.AMOUNT_DIFF;
        }
        
        if (result.getDiffType() == ReconciliationResult.DiffType.TIME) {
            return ExceptionOrder.ExceptionType.TIME_DIFF;
        }
        
        if (result.getDiffType() == ReconciliationResult.DiffType.STATUS) {
            return ExceptionOrder.ExceptionType.STATUS_DIFF;
        }
        
        return ExceptionOrder.ExceptionType.UNKNOWN;
    }
    
    private ExceptionOrder.ExceptionLevel determineExceptionLevel(
            ExceptionOrder.ExceptionType type, BigDecimal amount) {
        
        if (type == ExceptionOrder.ExceptionType.MISSING_CHANNEL || 
            type == ExceptionOrder.ExceptionType.MISSING_INTERNAL) {
            if (amount.compareTo(CRITICAL_THRESHOLD) >= 0) {
                return ExceptionOrder.ExceptionLevel.CRITICAL;
            } else if (amount.compareTo(HIGH_THRESHOLD) >= 0) {
                return ExceptionOrder.ExceptionLevel.HIGH;
            } else {
                return ExceptionOrder.ExceptionLevel.MEDIUM;
            }
        }
        
        if (type == ExceptionOrder.ExceptionType.SHORT_AMOUNT || 
            type == ExceptionOrder.ExceptionType.LONG_AMOUNT ||
            type == ExceptionOrder.ExceptionType.AMOUNT_DIFF) {
            if (amount.compareTo(CRITICAL_THRESHOLD) >= 0) {
                return ExceptionOrder.ExceptionLevel.CRITICAL;
            } else if (amount.compareTo(HIGH_THRESHOLD) >= 0) {
                return ExceptionOrder.ExceptionLevel.HIGH;
            } else if (amount.compareTo(MEDIUM_THRESHOLD) >= 0) {
                return ExceptionOrder.ExceptionLevel.MEDIUM;
            } else {
                return ExceptionOrder.ExceptionLevel.LOW;
            }
        }
        
        if (type == ExceptionOrder.ExceptionType.STATUS_DIFF) {
            return ExceptionOrder.ExceptionLevel.HIGH;
        }
        
        if (type == ExceptionOrder.ExceptionType.TIME_DIFF) {
            return ExceptionOrder.ExceptionLevel.MEDIUM;
        }
        
        return ExceptionOrder.ExceptionLevel.MEDIUM;
    }
    
    private String buildExceptionDesc(ReconciliationResult result, ExceptionOrder.ExceptionType type) {
        StringBuilder desc = new StringBuilder();
        
        desc.append("渠道: ").append(result.getChannel()).append("; ");
        
        if (result.getInternalTransNo() != null) {
            desc.append("内部流水号: ").append(result.getInternalTransNo()).append("; ");
        }
        if (result.getChannelTransNo() != null) {
            desc.append("渠道流水号: ").append(result.getChannelTransNo()).append("; ");
        }
        
        if (result.getInternalAmount() != null) {
            desc.append("内部金额: ").append(result.getInternalAmount()).append("; ");
        }
        if (result.getChannelAmount() != null) {
            desc.append("渠道金额: ").append(result.getChannelAmount()).append("; ");
        }
        if (result.getDiffAmount() != null && result.getDiffAmount().compareTo(BigDecimal.ZERO) != 0) {
            desc.append("差异金额: ").append(result.getDiffAmount()).append("; ");
        }
        
        if (result.getExceptionDesc() != null) {
            desc.append("详情: ").append(result.getExceptionDesc());
        }
        
        return desc.toString();
    }
    
    private boolean shouldBlock(ExceptionOrder.ExceptionType type, 
                                 ExceptionOrder.ExceptionLevel level, 
                                 BigDecimal amount) {
        
        if (level == ExceptionOrder.ExceptionLevel.CRITICAL) {
            return true;
        }
        
        if (type == ExceptionOrder.ExceptionType.MISSING_CHANNEL ||
            type == ExceptionOrder.ExceptionType.MISSING_INTERNAL) {
            return level == ExceptionOrder.ExceptionLevel.HIGH || 
                   level == ExceptionOrder.ExceptionLevel.CRITICAL;
        }
        
        if (type == ExceptionOrder.ExceptionType.SHORT_AMOUNT ||
            type == ExceptionOrder.ExceptionType.LONG_AMOUNT) {
            return amount.compareTo(HIGH_THRESHOLD) >= 0;
        }
        
        return false;
    }
    
    public int blockOrder(Long exceptionOrderId) throws Exception {
        return exceptionOrderDAO.setBlockFlag(exceptionOrderId, true);
    }
    
    public int unblockOrder(Long exceptionOrderId) throws Exception {
        return exceptionOrderDAO.setBlockFlag(exceptionOrderId, false);
    }
    
    public int resolveException(Long exceptionOrderId) throws Exception {
        return exceptionOrderDAO.updateStatus(exceptionOrderId, ExceptionOrder.Status.RESOLVED);
    }
    
    public int ignoreException(Long exceptionOrderId) throws Exception {
        return exceptionOrderDAO.updateStatus(exceptionOrderId, ExceptionOrder.Status.IGNORED);
    }
    
    public List<ExceptionOrder> getPendingExceptions() throws Exception {
        return exceptionOrderDAO.findByStatus(ExceptionOrder.Status.NEW);
    }
    
    public List<ExceptionOrder> getBlockedOrders() throws Exception {
        return exceptionOrderDAO.findUnblocked().stream()
                .filter(o -> o.getBlockFlag())
                .collect(java.util.stream.Collectors.toList());
    }
}
