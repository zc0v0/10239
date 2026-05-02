package com.reconciliation.parser;

import com.reconciliation.model.ChannelTransaction;
import com.reconciliation.model.InternalTransaction;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class CSVTransactionParser implements TransactionParser {
    
    private static final String[] DATE_FORMATS = {
        "yyyy-MM-dd HH:mm:ss",
        "yyyy/MM/dd HH:mm:ss",
        "yyyy-MM-dd",
        "yyyy/MM/dd"
    };
    
    @Override
    public List<InternalTransaction> parseInternalTransactions(File file) throws Exception {
        List<InternalTransaction> transactions = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            ColumnMapping mapping = null;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                String[] values = parseCSVLine(line);
                
                if (isFirstLine) {
                    mapping = detectColumnMapping(values);
                    isFirstLine = false;
                    continue;
                }
                
                InternalTransaction trans = mapToInternalTransaction(values, mapping);
                if (trans != null && trans.getTransNo() != null) {
                    transactions.add(trans);
                }
            }
        }
        
        return transactions;
    }
    
    @Override
    public List<ChannelTransaction> parseChannelTransactions(File file, String channel) throws Exception {
        List<ChannelTransaction> transactions = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            ColumnMapping mapping = null;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                String[] values = parseCSVLine(line);
                
                if (isFirstLine) {
                    mapping = detectColumnMapping(values);
                    isFirstLine = false;
                    continue;
                }
                
                ChannelTransaction trans = mapToChannelTransaction(values, mapping, channel);
                if (trans != null && trans.getTransNo() != null) {
                    transactions.add(trans);
                }
            }
        }
        
        return transactions;
    }
    
    @Override
    public boolean supports(File file) {
        return file.getName().toLowerCase().endsWith(".csv");
    }
    
    private String[] parseCSVLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        tokens.add(current.toString().trim());
        
        return tokens.toArray(new String[0]);
    }
    
    private ColumnMapping detectColumnMapping(String[] headers) {
        ColumnMapping mapping = new ColumnMapping();
        
        for (int i = 0; i < headers.length; i++) {
            String header = headers[i].toLowerCase().trim();
            
            if (header.contains("trans") && header.contains("no") || 
                header.contains("order") && header.contains("no") ||
                header.equals("id") || header.equals("流水号") || header.equals("交易号")) {
                mapping.transNoIndex = i;
            } else if (header.contains("amount") || header.contains("金额") || header.contains("交易金额")) {
                mapping.amountIndex = i;
            } else if (header.contains("time") || header.contains("date") || 
                       header.contains("时间") || header.contains("日期") || header.contains("交易时间")) {
                mapping.timeIndex = i;
            } else if (header.contains("status") || header.contains("状态") || header.contains("交易状态")) {
                mapping.statusIndex = i;
            } else if (header.contains("merchant") || header.contains("商户") || header.contains("商户号")) {
                mapping.merchantNoIndex = i;
            } else if (header.contains("order") || header.contains("订单") || header.contains("订单号")) {
                mapping.orderNoIndex = i;
            } else if (header.contains("fee") || header.contains("手续费") || header.contains("费率")) {
                mapping.feeIndex = i;
            } else if (header.contains("channel") || header.contains("渠道") || header.contains("ref") || header.contains("参考号")) {
                mapping.channelRefIndex = i;
            }
        }
        
        return mapping;
    }
    
    private InternalTransaction mapToInternalTransaction(String[] values, ColumnMapping mapping) {
        if (values.length == 0) return null;
        
        InternalTransaction trans = new InternalTransaction();
        
        if (mapping.transNoIndex >= 0 && mapping.transNoIndex < values.length) {
            trans.setTransNo(values[mapping.transNoIndex]);
        }
        if (mapping.amountIndex >= 0 && mapping.amountIndex < values.length) {
            trans.setAmount(parseAmount(values[mapping.amountIndex]));
        }
        if (mapping.timeIndex >= 0 && mapping.timeIndex < values.length) {
            trans.setTransTime(parseTimestamp(values[mapping.timeIndex]));
        }
        if (mapping.statusIndex >= 0 && mapping.statusIndex < values.length) {
            trans.setStatus(values[mapping.statusIndex]);
        }
        if (mapping.merchantNoIndex >= 0 && mapping.merchantNoIndex < values.length) {
            trans.setMerchantNo(values[mapping.merchantNoIndex]);
        }
        if (mapping.orderNoIndex >= 0 && mapping.orderNoIndex < values.length) {
            trans.setOrderNo(values[mapping.orderNoIndex]);
        }
        if (mapping.feeIndex >= 0 && mapping.feeIndex < values.length) {
            trans.setFee(parseAmount(values[mapping.feeIndex]));
        }
        
        return trans;
    }
    
    private ChannelTransaction mapToChannelTransaction(String[] values, ColumnMapping mapping, String channel) {
        if (values.length == 0) return null;
        
        ChannelTransaction trans = new ChannelTransaction();
        trans.setChannel(channel);
        
        if (mapping.transNoIndex >= 0 && mapping.transNoIndex < values.length) {
            trans.setTransNo(values[mapping.transNoIndex]);
        }
        if (mapping.amountIndex >= 0 && mapping.amountIndex < values.length) {
            trans.setAmount(parseAmount(values[mapping.amountIndex]));
        }
        if (mapping.timeIndex >= 0 && mapping.timeIndex < values.length) {
            trans.setTransTime(parseTimestamp(values[mapping.timeIndex]));
        }
        if (mapping.statusIndex >= 0 && mapping.statusIndex < values.length) {
            trans.setStatus(values[mapping.statusIndex]);
        }
        if (mapping.merchantNoIndex >= 0 && mapping.merchantNoIndex < values.length) {
            trans.setMerchantNo(values[mapping.merchantNoIndex]);
        }
        if (mapping.orderNoIndex >= 0 && mapping.orderNoIndex < values.length) {
            trans.setOrderNo(values[mapping.orderNoIndex]);
        }
        if (mapping.feeIndex >= 0 && mapping.feeIndex < values.length) {
            trans.setFee(parseAmount(values[mapping.feeIndex]));
        }
        if (mapping.channelRefIndex >= 0 && mapping.channelRefIndex < values.length) {
            trans.setChannelRefNo(values[mapping.channelRefIndex]);
        }
        
        return trans;
    }
    
    private BigDecimal parseAmount(String value) {
        if (value == null || value.isEmpty()) return BigDecimal.ZERO;
        try {
            value = value.replaceAll("[^\\d.-]", "");
            return new BigDecimal(value);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
    
    private Timestamp parseTimestamp(String value) {
        if (value == null || value.isEmpty()) return new Timestamp(System.currentTimeMillis());
        
        for (String format : DATE_FORMATS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format);
                return new Timestamp(sdf.parse(value).getTime());
            } catch (Exception e) {
                // 继续尝试下一个格式
            }
        }
        
        return new Timestamp(System.currentTimeMillis());
    }
    
    private static class ColumnMapping {
        int transNoIndex = -1;
        int amountIndex = -1;
        int timeIndex = -1;
        int statusIndex = -1;
        int merchantNoIndex = -1;
        int orderNoIndex = -1;
        int feeIndex = -1;
        int channelRefIndex = -1;
    }
}
