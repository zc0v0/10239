package com.reconciliation.engine;

import com.reconciliation.dao.ChannelTransactionDAO;
import com.reconciliation.dao.InternalTransactionDAO;
import com.reconciliation.dao.ReconciliationResultDAO;
import com.reconciliation.lock.DistributedLock;
import com.reconciliation.model.*;
import com.reconciliation.util.ConfigUtil;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ReconciliationEngine {
    
    private final InternalTransactionDAO internalDAO = new InternalTransactionDAO();
    private final ChannelTransactionDAO channelDAO = new ChannelTransactionDAO();
    private final ReconciliationResultDAO resultDAO = new ReconciliationResultDAO();
    private final DistributedLock lock = new DistributedLock();
    
    private final MatchStrategy matchStrategy = new DefaultMatchStrategy();
    private final int batchSize = ConfigUtil.getIntProperty("reconciliation.batch.size", 10000);
    
    private final List<ReconciliationListener> listeners = new ArrayList<>();
    
    public interface ReconciliationListener {
        void onProgress(String channel, int processed, int total);
        void onComplete(ReconciliationSummary summary);
        void onError(Exception e);
    }
    
    public void addListener(ReconciliationListener listener) {
        listeners.add(listener);
    }
    
    public void removeListener(ReconciliationListener listener) {
        listeners.remove(listener);
    }
    
    public ReconciliationSummary executeReconciliation(Date reconDate, String... channels) throws Exception {
        String lockKey = "reconciliation:" + reconDate.toString();
        
        if (!lock.tryLock(lockKey, 3600)) {
            throw new IllegalStateException("Reconciliation is already running for date: " + reconDate);
        }
        
        try {
            ReconciliationSummary summary = new ReconciliationSummary();
            summary.reconDate = reconDate;
            
            if (channels == null || channels.length == 0) {
                String configuredChannels = ConfigUtil.getProperty("channels", "alipay,wechat,unionpay");
                channels = configuredChannels.split(",");
            }
            
            for (String channel : channels) {
                channel = channel.trim();
                if (channel.isEmpty()) continue;
                
                ChannelSummary channelSummary = reconcileChannel(reconDate, channel);
                summary.channelSummaries.add(channelSummary);
                summary.totalMatched += channelSummary.matchedCount;
                summary.totalUnmatched += channelSummary.unmatchedCount;
                summary.totalShort += channelSummary.shortCount;
                summary.totalLong += channelSummary.longCount;
                summary.totalExceptions += channelSummary.exceptionCount;
            }
            
            notifyComplete(summary);
            return summary;
            
        } finally {
            lock.releaseLock(lockKey);
        }
    }
    
    private ChannelSummary reconcileChannel(Date reconDate, String channel) throws Exception {
        ChannelSummary summary = new ChannelSummary();
        summary.channel = channel;
        
        List<InternalTransaction> internalTrans = internalDAO.findByChannelAndDate(channel, reconDate);
        List<ChannelTransaction> channelTrans = channelDAO.findByChannelAndDate(channel, reconDate);
        
        summary.internalCount = internalTrans.size();
        summary.channelCount = channelTrans.size();
        
        notifyProgress(channel, 0, Math.max(internalTrans.size(), channelTrans.size()));
        
        Map<String, InternalTransaction> internalMap = new HashMap<>();
        for (InternalTransaction trans : internalTrans) {
            internalMap.put(trans.getTransNo(), trans);
        }
        
        Map<String, ChannelTransaction> channelMap = new HashMap<>();
        for (ChannelTransaction trans : channelTrans) {
            channelMap.put(trans.getTransNo(), trans);
        }
        
        Set<String> processedTransNos = new HashSet<>();
        AtomicInteger processed = new AtomicInteger(0);
        
        for (InternalTransaction internal : internalTrans) {
            processed.incrementAndGet();
            String transNo = internal.getTransNo();
            
            if (processedTransNos.contains(transNo)) continue;
            
            ChannelTransaction channelTx = channelMap.get(transNo);
            
            if (channelTx != null) {
                processMatch(internal, channelTx, reconDate, summary, processedTransNos);
            } else {
                processMissingChannel(internal, reconDate, summary);
            }
            
            if (processed.get() % 100 == 0) {
                notifyProgress(channel, processed.get(), Math.max(internalTrans.size(), channelTrans.size()));
            }
        }
        
        for (ChannelTransaction channelTx : channelTrans) {
            if (processedTransNos.contains(channelTx.getTransNo())) continue;
            
            processMissingInternal(channelTx, reconDate, summary);
        }
        
        notifyProgress(channel, summary.internalCount + summary.channelCount, 
                       Math.max(internalTrans.size(), channelTrans.size()));
        
        return summary;
    }
    
    private void processMatch(InternalTransaction internal, ChannelTransaction channel, 
                              Date reconDate, ChannelSummary summary, Set<String> processed) throws Exception {
        
        DefaultMatchStrategy.MatchResult matchResult = 
            ((DefaultMatchStrategy) matchStrategy).detailedMatch(internal, channel);
        
        ReconciliationResult result = new ReconciliationResult();
        result.setReconDate(reconDate);
        result.setChannel(internal.getChannel());
        result.setInternalTransNo(internal.getTransNo());
        result.setChannelTransNo(channel.getTransNo());
        result.setInternalAmount(internal.getAmount());
        result.setChannelAmount(channel.getAmount());
        result.setMatchScore(matchResult.totalScore);
        
        if (matchResult.isMatch && matchResult.amountMatch && matchResult.timeMatch && matchResult.statusMatch) {
            result.setStatus(ReconciliationResult.Status.MATCHED);
            result.setDiffType(ReconciliationResult.DiffType.NONE);
            summary.matchedCount++;
        } else if (!matchResult.amountMatch) {
            BigDecimal diff = internal.getAmount().subtract(channel.getAmount());
            result.setDiffAmount(diff.abs());
            
            if (diff.compareTo(BigDecimal.ZERO) > 0) {
                result.setStatus(ReconciliationResult.Status.SHORT);
                result.setDiffType(ReconciliationResult.DiffType.AMOUNT);
                result.setExceptionType("SHORT_AMOUNT");
                result.setExceptionDesc("Internal amount is greater than channel amount. Diff: " + diff);
                summary.shortCount++;
            } else {
                result.setStatus(ReconciliationResult.Status.LONG);
                result.setDiffType(ReconciliationResult.DiffType.AMOUNT);
                result.setExceptionType("LONG_AMOUNT");
                result.setExceptionDesc("Channel amount is greater than internal amount. Diff: " + diff.abs());
                summary.longCount++;
            }
        } else if (!matchResult.timeMatch || !matchResult.statusMatch) {
            result.setStatus(ReconciliationResult.Status.EXCEPTION);
            
            StringBuilder diffDesc = new StringBuilder();
            if (!matchResult.timeMatch) {
                result.setDiffType(ReconciliationResult.DiffType.TIME);
                diffDesc.append("Time difference: ").append(matchResult.timeDiffMinutes).append(" minutes. ");
            }
            if (!matchResult.statusMatch) {
                result.setDiffType(ReconciliationResult.DiffType.STATUS);
                diffDesc.append("Status mismatch: internal=").append(internal.getStatus())
                       .append(", channel=").append(channel.getStatus());
            }
            
            result.setExceptionType("MISMATCH");
            result.setExceptionDesc(diffDesc.toString());
            summary.exceptionCount++;
        } else {
            result.setStatus(ReconciliationResult.Status.MATCHED);
            result.setDiffType(ReconciliationResult.DiffType.NONE);
            summary.matchedCount++;
        }
        
        resultDAO.insert(result);
        processed.add(internal.getTransNo());
    }
    
    private void processMissingChannel(InternalTransaction internal, Date reconDate, 
                                        ChannelSummary summary) throws Exception {
        ReconciliationResult result = new ReconciliationResult();
        result.setReconDate(reconDate);
        result.setChannel(internal.getChannel());
        result.setInternalTransNo(internal.getTransNo());
        result.setInternalAmount(internal.getAmount());
        result.setStatus(ReconciliationResult.Status.SHORT);
        result.setDiffType(ReconciliationResult.DiffType.NONE);
        result.setExceptionType("MISSING_CHANNEL");
        result.setExceptionDesc("Transaction exists in internal system but not found in channel statement");
        result.setMatchScore(0);
        
        resultDAO.insert(result);
        summary.shortCount++;
        summary.unmatchedCount++;
    }
    
    private void processMissingInternal(ChannelTransaction channelTx, Date reconDate, 
                                         ChannelSummary summary) throws Exception {
        ReconciliationResult result = new ReconciliationResult();
        result.setReconDate(reconDate);
        result.setChannel(channelTx.getChannel());
        result.setChannelTransNo(channelTx.getTransNo());
        result.setChannelAmount(channelTx.getAmount());
        result.setStatus(ReconciliationResult.Status.LONG);
        result.setDiffType(ReconciliationResult.DiffType.NONE);
        result.setExceptionType("MISSING_INTERNAL");
        result.setExceptionDesc("Transaction exists in channel statement but not found in internal system");
        result.setMatchScore(0);
        
        resultDAO.insert(result);
        summary.longCount++;
        summary.unmatchedCount++;
    }
    
    private void notifyProgress(String channel, int processed, int total) {
        for (ReconciliationListener listener : listeners) {
            try {
                listener.onProgress(channel, processed, total);
            } catch (Exception e) {
                // Ignore listener errors
            }
        }
    }
    
    private void notifyComplete(ReconciliationSummary summary) {
        for (ReconciliationListener listener : listeners) {
            try {
                listener.onComplete(summary);
            } catch (Exception e) {
                // Ignore listener errors
            }
        }
    }
    
    public static class ReconciliationSummary {
        public Date reconDate;
        public final List<ChannelSummary> channelSummaries = new ArrayList<>();
        public int totalMatched;
        public int totalUnmatched;
        public int totalShort;
        public int totalLong;
        public int totalExceptions;
    }
    
    public static class ChannelSummary {
        public String channel;
        public int internalCount;
        public int channelCount;
        public int matchedCount;
        public int unmatchedCount;
        public int shortCount;
        public int longCount;
        public int exceptionCount;
    }
}
