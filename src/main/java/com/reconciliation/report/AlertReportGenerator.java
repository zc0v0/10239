package com.reconciliation.report;

import com.reconciliation.dao.ExceptionOrderDAO;
import com.reconciliation.model.ExceptionOrder;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class AlertReportGenerator {
    
    private final ExceptionOrderDAO exceptionOrderDAO = new ExceptionOrderDAO();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private final SimpleDateFormat dateSdf = new SimpleDateFormat("yyyyMMdd");
    
    public String generateAlertReport() throws Exception {
        List<ExceptionOrder> pendingAlerts = exceptionOrderDAO.findAlertPending();
        
        if (pendingAlerts.isEmpty()) {
            return null;
        }
        
        StringBuilder report = new StringBuilder();
        report.append("========================================\n");
        report.append("        交易对账异常告警报表\n");
        report.append("========================================\n");
        report.append("生成时间: ").append(sdf.format(new Date())).append("\n");
        report.append("待处理异常数: ").append(pendingAlerts.size()).append("\n\n");
        
        int criticalCount = 0;
        int highCount = 0;
        int mediumCount = 0;
        
        for (ExceptionOrder order : pendingAlerts) {
            switch (order.getExceptionLevel()) {
                case CRITICAL: criticalCount++; break;
                case HIGH: highCount++; break;
                case MEDIUM: mediumCount++; break;
            }
        }
        
        report.append("=== 异常级别统计 ===\n");
        report.append("严重(CRITICAL): ").append(criticalCount).append(" 笔\n");
        report.append("高(HIGH): ").append(highCount).append(" 笔\n");
        report.append("中(MEDIUM): ").append(mediumCount).append(" 笔\n\n");
        
        report.append("=== 异常详情 ===\n");
        report.append("----------------------------------------\n");
        
        int seq = 1;
        for (ExceptionOrder order : pendingAlerts) {
            report.append("\n【序号】").append(seq++).append("\n");
            report.append("【流水号】").append(order.getTransNo()).append("\n");
            report.append("【渠道】").append(order.getChannel()).append("\n");
            report.append("【异常类型】").append(order.getExceptionType()).append("\n");
            report.append("【异常级别】").append(order.getExceptionLevel()).append("\n");
            report.append("【涉及金额】").append(order.getAmount()).append("\n");
            report.append("【是否阻断】").append(order.getBlockFlag() ? "是" : "否").append("\n");
            report.append("【异常描述】").append(order.getExceptionDesc()).append("\n");
            report.append("【创建时间】").append(sdf.format(order.getCreateTime())).append("\n");
            report.append("----------------------------------------\n");
            
            exceptionOrderDAO.setAlertSent(order.getId());
        }
        
        report.append("\n========================================\n");
        report.append("请及时处理上述异常订单！\n");
        report.append("========================================\n");
        
        return report.toString();
    }
    
    public File saveReportToFile(String reportContent, String outputDir) throws Exception {
        if (reportContent == null || reportContent.isEmpty()) {
            return null;
        }
        
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String fileName = "alert_report_" + dateSdf.format(new Date()) + "_" + 
                          System.currentTimeMillis() + ".txt";
        File reportFile = new File(dir, fileName);
        
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(reportFile), "UTF-8"))) {
            writer.write(reportContent);
        }
        
        return reportFile;
    }
    
    public String generateReconciliationSummaryReport(
            com.reconciliation.engine.ReconciliationEngine.ReconciliationSummary summary) throws Exception {
        
        StringBuilder report = new StringBuilder();
        report.append("========================================\n");
        report.append("        对账结果汇总报表\n");
        report.append("========================================\n");
        report.append("对账日期: ").append(summary.reconDate).append("\n");
        report.append("生成时间: ").append(sdf.format(new Date())).append("\n\n");
        
        report.append("=== 总体统计 ===\n");
        report.append("匹配成功: ").append(summary.totalMatched).append(" 笔\n");
        report.append("未匹配: ").append(summary.totalUnmatched).append(" 笔\n");
        report.append("短款: ").append(summary.totalShort).append(" 笔\n");
        report.append("长款: ").append(summary.totalLong).append(" 笔\n");
        report.append("其他异常: ").append(summary.totalExceptions).append(" 笔\n\n");
        
        report.append("=== 分渠道统计 ===\n");
        report.append("----------------------------------------\n");
        
        for (com.reconciliation.engine.ReconciliationEngine.ChannelSummary channelSummary 
                : summary.channelSummaries) {
            report.append("\n【渠道】").append(channelSummary.channel).append("\n");
            report.append("内部流水数: ").append(channelSummary.internalCount).append("\n");
            report.append("渠道流水数: ").append(channelSummary.channelCount).append("\n");
            report.append("匹配成功: ").append(channelSummary.matchedCount).append("\n");
            report.append("短款: ").append(channelSummary.shortCount).append("\n");
            report.append("长款: ").append(channelSummary.longCount).append("\n");
            report.append("异常: ").append(channelSummary.exceptionCount).append("\n");
            report.append("----------------------------------------\n");
        }
        
        report.append("\n========================================\n");
        report.append("对账完成！请检查异常订单。\n");
        report.append("========================================\n");
        
        return report.toString();
    }
}
