package com.reconciliation.util;

import com.reconciliation.dao.ChannelTransactionDAO;
import com.reconciliation.dao.InternalTransactionDAO;
import com.reconciliation.model.ChannelTransaction;
import com.reconciliation.model.InternalTransaction;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class TestDataGenerator {
    
    private static final Random random = new Random();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    private static final String[] CHANNELS = {"alipay", "wechat", "unionpay"};
    private static final String[] STATUSES = {"SUCCESS", "SUCCESS", "SUCCESS", "PENDING", "FAILED"};
    private static final String[] MERCHANTS = {"M001", "M002", "M003", "M004", "M005"};
    
    public static List<InternalTransaction> generateInternalTransactions(
            int count, String channel, Timestamp startTime, Timestamp endTime) {
        
        List<InternalTransaction> transactions = new ArrayList<>();
        
        for (int i = 0; i < count; i++) {
            InternalTransaction trans = new InternalTransaction();
            trans.setTransNo(generateTransNo(channel));
            trans.setChannel(channel);
            trans.setAmount(generateAmount());
            trans.setTransTime(generateRandomTime(startTime, endTime));
            trans.setStatus(STATUSES[random.nextInt(STATUSES.length)]);
            trans.setMerchantNo(MERCHANTS[random.nextInt(MERCHANTS.length)]);
            trans.setOrderNo(generateOrderNo());
            trans.setFee(trans.getAmount().multiply(new BigDecimal("0.006")).setScale(2, RoundingMode.HALF_UP));
            
            transactions.add(trans);
        }
        
        return transactions;
    }
    
    public static List<ChannelTransaction> generateChannelTransactions(
            List<InternalTransaction> internalTransactions, String channel,
            int matchRate, int shortCount, int longCount, int amountDiffCount) {
        
        List<ChannelTransaction> transactions = new ArrayList<>();
        
        int matchedCount = (int) (internalTransactions.size() * matchRate / 100.0);
        
        for (int i = 0; i < internalTransactions.size(); i++) {
            InternalTransaction internal = internalTransactions.get(i);
            
            if (i < matchedCount) {
                ChannelTransaction channelTrans = new ChannelTransaction();
                channelTrans.setTransNo(internal.getTransNo());
                channelTrans.setChannel(channel);
                channelTrans.setAmount(internal.getAmount());
                channelTrans.setTransTime(internal.getTransTime());
                channelTrans.setStatus(internal.getStatus());
                channelTrans.setMerchantNo(internal.getMerchantNo());
                channelTrans.setOrderNo(internal.getOrderNo());
                channelTrans.setFee(internal.getFee());
                channelTrans.setChannelRefNo(generateChannelRefNo(channel));
                
                transactions.add(channelTrans);
            }
        }
        
        for (int i = 0; i < amountDiffCount && i < matchedCount; i++) {
            if (transactions.size() > i) {
                ChannelTransaction trans = transactions.get(i);
                BigDecimal diff = new BigDecimal(random.nextInt(100) + 1);
                if (random.nextBoolean()) {
                    trans.setAmount(trans.getAmount().add(diff));
                } else {
                    trans.setAmount(trans.getAmount().subtract(diff));
                }
            }
        }
        
        for (int i = 0; i < longCount; i++) {
            ChannelTransaction trans = new ChannelTransaction();
            trans.setTransNo(generateTransNo(channel) + "_EXTRA");
            trans.setChannel(channel);
            trans.setAmount(generateAmount());
            trans.setTransTime(new Timestamp(System.currentTimeMillis() - random.nextInt(86400000)));
            trans.setStatus("SUCCESS");
            trans.setMerchantNo(MERCHANTS[random.nextInt(MERCHANTS.length)]);
            trans.setOrderNo(generateOrderNo());
            trans.setFee(trans.getAmount().multiply(new BigDecimal("0.006")).setScale(2, RoundingMode.HALF_UP));
            trans.setChannelRefNo(generateChannelRefNo(channel));
            
            transactions.add(trans);
        }
        
        return transactions;
    }
    
    public static File generateInternalCSVFile(String channel, int count, 
            Timestamp startTime, Timestamp endTime, String outputPath) throws Exception {
        
        List<InternalTransaction> transactions = generateInternalTransactions(count, channel, startTime, endTime);
        
        File file = new File(outputPath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("trans_no,channel,amount,trans_time,status,merchant_no,order_no,fee\n");
            
            for (InternalTransaction trans : transactions) {
                writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s\n",
                    trans.getTransNo(),
                    trans.getChannel(),
                    trans.getAmount(),
                    dateFormat.format(trans.getTransTime()),
                    trans.getStatus(),
                    trans.getMerchantNo(),
                    trans.getOrderNo(),
                    trans.getFee()
                ));
            }
        }
        
        return file;
    }
    
    public static File generateChannelCSVFile(List<InternalTransaction> internalTransactions,
            String channel, int matchRate, int shortCount, int longCount, 
            int amountDiffCount, String outputPath) throws Exception {
        
        List<ChannelTransaction> transactions = generateChannelTransactions(
            internalTransactions, channel, matchRate, shortCount, longCount, amountDiffCount);
        
        File file = new File(outputPath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("trans_no,channel,amount,trans_time,status,merchant_no,order_no,fee,channel_ref_no\n");
            
            for (ChannelTransaction trans : transactions) {
                writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                    trans.getTransNo(),
                    trans.getChannel(),
                    trans.getAmount(),
                    dateFormat.format(trans.getTransTime()),
                    trans.getStatus(),
                    trans.getMerchantNo(),
                    trans.getOrderNo(),
                    trans.getFee(),
                    trans.getChannelRefNo()
                ));
            }
        }
        
        return file;
    }
    
    public static void insertTestDataToDB() throws Exception {
        DBInitializer.initialize();
        
        InternalTransactionDAO internalDAO = new InternalTransactionDAO();
        ChannelTransactionDAO channelDAO = new ChannelTransactionDAO();
        
        Timestamp startTime = Timestamp.valueOf("2026-05-01 00:00:00");
        Timestamp endTime = Timestamp.valueOf("2026-05-01 23:59:59");
        
        for (String channel : CHANNELS) {
            List<InternalTransaction> internalTrans = generateInternalTransactions(100, channel, startTime, endTime);
            internalDAO.batchInsert(internalTrans);
            System.out.println("Inserted " + internalTrans.size() + " internal transactions for " + channel);
            
            List<ChannelTransaction> channelTrans = generateChannelTransactions(
                internalTrans, channel, 90, 5, 3, 2);
            channelDAO.batchInsert(channelTrans);
            System.out.println("Inserted " + channelTrans.size() + " channel transactions for " + channel);
        }
        
        System.out.println("Test data generation completed!");
    }
    
    private static String generateTransNo(String channel) {
        String prefix = channel.toUpperCase();
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return prefix + "_" + timestamp + random;
    }
    
    private static String generateOrderNo() {
        return "ORD_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
    
    private static String generateChannelRefNo(String channel) {
        return "REF_" + channel.toUpperCase() + "_" + 
               UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    private static BigDecimal generateAmount() {
        double amount = 10.0 + random.nextDouble() * 10000.0;
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP);
    }
    
    private static Timestamp generateRandomTime(Timestamp start, Timestamp end) {
        long startMillis = start.getTime();
        long endMillis = end.getTime();
        long randomMillis = startMillis + (long) (random.nextDouble() * (endMillis - startMillis));
        return new Timestamp(randomMillis);
    }
    
    public static void main(String[] args) throws Exception {
        insertTestDataToDB();
    }
}
