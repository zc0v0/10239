package com.reconciliation.engine;

import com.reconciliation.model.ChannelTransaction;
import com.reconciliation.model.InternalTransaction;
import com.reconciliation.util.ConfigUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.TimeUnit;

public class DefaultMatchStrategy implements MatchStrategy {
    
    public static final int SCORE_EXACT = 100;
    public static final int SCORE_TRANS_NO = 80;
    public static final int SCORE_AMOUNT = 30;
    public static final int SCORE_TIME = 20;
    public static final int SCORE_STATUS = 15;
    public static final int SCORE_ORDER_NO = 25;
    public static final int SCORE_MERCHANT = 10;
    
    private final double toleranceAmount;
    private final long toleranceTimeMinutes;
    private final int minimumMatchScore;
    
    public DefaultMatchStrategy() {
        this.toleranceAmount = ConfigUtil.getDoubleProperty("reconciliation.tolerance.amount", 0.01);
        this.toleranceTimeMinutes = ConfigUtil.getIntProperty("reconciliation.tolerance.time.minutes", 5);
        this.minimumMatchScore = 60;
    }
    
    public DefaultMatchStrategy(double toleranceAmount, long toleranceTimeMinutes, int minimumMatchScore) {
        this.toleranceAmount = toleranceAmount;
        this.toleranceTimeMinutes = toleranceTimeMinutes;
        this.minimumMatchScore = minimumMatchScore;
    }
    
    @Override
    public int calculateMatchScore(InternalTransaction internal, ChannelTransaction channel) {
        if (internal == null || channel == null) {
            return 0;
        }
        
        int score = 0;
        
        if (internal.getTransNo() != null && internal.getTransNo().equals(channel.getTransNo())) {
            score += SCORE_TRANS_NO;
        }
        
        if (internal.getAmount() != null && channel.getAmount() != null) {
            BigDecimal diff = internal.getAmount().subtract(channel.getAmount()).abs();
            if (diff.compareTo(BigDecimal.valueOf(toleranceAmount)) <= 0) {
                score += SCORE_AMOUNT;
            } else if (diff.compareTo(internal.getAmount().multiply(BigDecimal.valueOf(0.01))) <= 0) {
                score += SCORE_AMOUNT / 2;
            }
        }
        
        if (internal.getTransTime() != null && channel.getTransTime() != null) {
            long diffMillis = Math.abs(internal.getTransTime().getTime() - channel.getTransTime().getTime());
            long diffMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis);
            if (diffMinutes <= toleranceTimeMinutes) {
                score += SCORE_TIME;
            } else if (diffMinutes <= toleranceTimeMinutes * 2) {
                score += SCORE_TIME / 2;
            }
        }
        
        if (internal.getStatus() != null && internal.getStatus().equalsIgnoreCase(channel.getStatus())) {
            score += SCORE_STATUS;
        }
        
        if (internal.getOrderNo() != null && internal.getOrderNo().equals(channel.getOrderNo())) {
            score += SCORE_ORDER_NO;
        }
        
        if (internal.getMerchantNo() != null && internal.getMerchantNo().equals(channel.getMerchantNo())) {
            score += SCORE_MERCHANT;
        }
        
        return Math.min(score, SCORE_EXACT);
    }
    
    @Override
    public boolean isMatch(InternalTransaction internal, ChannelTransaction channel) {
        return calculateMatchScore(internal, channel) >= minimumMatchScore;
    }
    
    @Override
    public int getMinimumMatchScore() {
        return minimumMatchScore;
    }
    
    public MatchResult detailedMatch(InternalTransaction internal, ChannelTransaction channel) {
        MatchResult result = new MatchResult();
        result.totalScore = calculateMatchScore(internal, channel);
        result.isMatch = result.totalScore >= minimumMatchScore;
        
        result.transNoMatch = internal.getTransNo() != null && internal.getTransNo().equals(channel.getTransNo());
        
        if (internal.getAmount() != null && channel.getAmount() != null) {
            BigDecimal diff = internal.getAmount().subtract(channel.getAmount()).abs();
            result.amountMatch = diff.compareTo(BigDecimal.valueOf(toleranceAmount)) <= 0;
            result.amountDiff = diff.doubleValue();
        }
        
        if (internal.getTransTime() != null && channel.getTransTime() != null) {
            long diffMillis = Math.abs(internal.getTransTime().getTime() - channel.getTransTime().getTime());
            result.timeDiffMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis);
            result.timeMatch = result.timeDiffMinutes <= toleranceTimeMinutes;
        }
        
        result.statusMatch = internal.getStatus() != null && internal.getStatus().equalsIgnoreCase(channel.getStatus());
        result.orderNoMatch = internal.getOrderNo() != null && internal.getOrderNo().equals(channel.getOrderNo());
        result.merchantMatch = internal.getMerchantNo() != null && internal.getMerchantNo().equals(channel.getMerchantNo());
        
        return result;
    }
    
    public static class MatchResult {
        public int totalScore;
        public boolean isMatch;
        public boolean transNoMatch;
        public boolean amountMatch;
        public double amountDiff;
        public boolean timeMatch;
        public long timeDiffMinutes;
        public boolean statusMatch;
        public boolean orderNoMatch;
        public boolean merchantMatch;
    }
}
