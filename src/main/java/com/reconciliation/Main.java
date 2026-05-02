package com.reconciliation;

import com.reconciliation.engine.ReconciliationEngine;
import com.reconciliation.exception.ExceptionHandler;
import com.reconciliation.report.AlertReportGenerator;
import com.reconciliation.report.SettlementGenerator;
import com.reconciliation.util.DBInitializer;
import com.reconciliation.util.TestDataGenerator;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  核心交易对账与异常清算系统");
        System.out.println("========================================");
        System.out.println();
        
        DBInitializer.initialize();
        
        if (args.length > 0 && args[0].equals("gui")) {
            System.out.println("启动GUI模式...");
            try {
                Class<?> appClass = Class.forName("com.reconciliation.ui.ReconciliationApp");
                java.lang.reflect.Method mainMethod = appClass.getMethod("main", String[].class);
                mainMethod.invoke(null, (Object) args);
                return;
            } catch (ClassNotFoundException e) {
                System.out.println("错误: 未找到JavaFX运行时环境。");
                System.out.println("请安装JavaFX或使用命令行模式运行。");
                System.out.println("");
            } catch (Exception e) {
                System.out.println("启动GUI失败: " + e.getMessage());
                System.out.println("");
            }
        }
        
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n请选择操作：");
            System.out.println("1. 生成测试数据");
            System.out.println("2. 执行对账");
            System.out.println("3. 处理异常订单");
            System.out.println("4. 生成清算明细");
            System.out.println("5. 生成告警报表");
            System.out.println("6. 启动GUI界面");
            System.out.println("0. 退出");
            System.out.print("请输入选项: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            try {
                switch (choice) {
                    case 1:
                        generateTestData();
                        break;
                    case 2:
                        executeReconciliation(scanner);
                        break;
                    case 3:
                        processExceptions(scanner);
                        break;
                    case 4:
                        generateSettlement(scanner);
                        break;
                    case 5:
                        generateAlertReport(scanner);
                        break;
                    case 6:
                        System.out.println("启动GUI界面...");
                        try {
                            Class<?> appClass = Class.forName("com.reconciliation.ui.ReconciliationApp");
                            java.lang.reflect.Method mainMethod = appClass.getMethod("main", String[].class);
                            mainMethod.invoke(null, (Object) args);
                            return;
                        } catch (ClassNotFoundException e) {
                            System.out.println("错误: 未找到JavaFX运行时环境。");
                            System.out.println("请安装JavaFX或使用命令行模式运行。");
                        } catch (Exception e) {
                            System.out.println("启动GUI失败: " + e.getMessage());
                        }
                        break;
                    case 0:
                        System.out.println("感谢使用，再见！");
                        return;
                    default:
                        System.out.println("无效选项，请重新选择！");
                }
            } catch (Exception e) {
                System.out.println("操作出错: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private static void generateTestData() throws Exception {
        System.out.println("\n正在生成测试数据...");
        TestDataGenerator.insertTestDataToDB();
        System.out.println("测试数据生成完成！");
        System.out.println("已为支付宝、微信支付、银联三个渠道各生成100条内部交易流水和93条渠道交易流水");
    }
    
    private static void executeReconciliation(Scanner scanner) throws Exception {
        System.out.print("\n请输入对账日期 (格式: yyyy-MM-dd，默认昨天): ");
        String dateStr = scanner.nextLine().trim();
        
        Date reconDate;
        if (dateStr.isEmpty()) {
            reconDate = Date.valueOf(LocalDate.now().minusDays(1));
        } else {
            reconDate = Date.valueOf(dateStr);
        }
        
        System.out.print("请输入对账渠道 (逗号分隔，默认全部: alipay,wechat,unionpay): ");
        String channelsStr = scanner.nextLine().trim();
        
        String[] channels;
        if (channelsStr.isEmpty()) {
            channels = new String[]{"alipay", "wechat", "unionpay"};
        } else {
            channels = channelsStr.split(",");
        }
        
        System.out.println("\n开始对账...");
        System.out.println("对账日期: " + reconDate);
        System.out.println("对账渠道: " + String.join(", ", channels));
        
        ReconciliationEngine engine = new ReconciliationEngine();
        
        engine.addListener(new ReconciliationEngine.ReconciliationListener() {
            @Override
            public void onProgress(String channel, int processed, int total) {
                System.out.printf("[%s] 进度: %d/%d (%.1f%%)\r", 
                    channel, processed, total, (double) processed / total * 100);
            }
            
            @Override
            public void onComplete(ReconciliationEngine.ReconciliationSummary summary) {
                System.out.println("\n\n对账完成！");
                System.out.println("========================================");
                System.out.println("匹配成功: " + summary.totalMatched + " 笔");
                System.out.println("未匹配: " + summary.totalUnmatched + " 笔");
                System.out.println("短款: " + summary.totalShort + " 笔");
                System.out.println("长款: " + summary.totalLong + " 笔");
                System.out.println("其他异常: " + summary.totalExceptions + " 笔");
                System.out.println("========================================");
            }
            
            @Override
            public void onError(Exception e) {
                System.out.println("对账出错: " + e.getMessage());
            }
        });
        
        engine.executeReconciliation(reconDate, channels);
    }
    
    private static void processExceptions(Scanner scanner) throws Exception {
        System.out.print("\n请输入对账日期 (格式: yyyy-MM-dd，默认昨天): ");
        String dateStr = scanner.nextLine().trim();
        
        Date reconDate;
        if (dateStr.isEmpty()) {
            reconDate = Date.valueOf(LocalDate.now().minusDays(1));
        } else {
            reconDate = Date.valueOf(dateStr);
        }
        
        System.out.println("正在处理异常订单...");
        
        ExceptionHandler handler = new ExceptionHandler();
        int count = handler.processExceptions(reconDate);
        
        System.out.println("处理完成，生成 " + count + " 条异常记录");
    }
    
    private static void generateSettlement(Scanner scanner) throws Exception {
        System.out.print("\n请输入对账日期 (格式: yyyy-MM-dd，默认昨天): ");
        String dateStr = scanner.nextLine().trim();
        
        Date reconDate;
        if (dateStr.isEmpty()) {
            reconDate = Date.valueOf(LocalDate.now().minusDays(1));
        } else {
            reconDate = Date.valueOf(dateStr);
        }
        
        System.out.print("请输入渠道 (逗号分隔，默认全部): ");
        String channelsStr = scanner.nextLine().trim();
        
        String[] channels;
        if (channelsStr.isEmpty()) {
            channels = new String[]{"alipay", "wechat", "unionpay"};
        } else {
            channels = channelsStr.split(",");
        }
        
        System.out.println("正在生成清算明细...");
        
        SettlementGenerator generator = new SettlementGenerator();
        var summaries = generator.generateAllSettlements(reconDate, channels);
        
        System.out.println("\n清算明细生成完成！");
        System.out.println("========================================");
        
        for (var summary : summaries) {
            System.out.println("\n渠道: " + summary.channel);
            System.out.println("清算单号: " + summary.settlementNo);
            System.out.println("笔数: " + summary.totalCount);
            System.out.println("总金额: " + summary.totalAmount);
            System.out.println("手续费: " + summary.totalFee);
            System.out.println("清算金额: " + summary.totalSettlementAmount);
        }
        
        System.out.println("========================================");
    }
    
    private static void generateAlertReport(Scanner scanner) throws Exception {
        System.out.println("\n正在生成告警报表...");
        
        AlertReportGenerator generator = new AlertReportGenerator();
        String report = generator.generateAlertReport();
        
        if (report == null || report.isEmpty()) {
            System.out.println("当前没有待发送的告警（严重/高级别异常已全部处理）。");
            return;
        }
        
        System.out.println("\n========================================");
        System.out.println(report);
        System.out.println("========================================");
        
        System.out.print("\n是否保存报表到文件? (y/n): ");
        String choice = scanner.nextLine().trim().toLowerCase();
        
        if (choice.equals("y")) {
            System.out.print("请输入保存目录 (默认: ./reports): ");
            String dir = scanner.nextLine().trim();
            if (dir.isEmpty()) {
                dir = "./reports";
            }
            
            var savedFile = generator.saveReportToFile(report, dir);
            System.out.println("报表已保存至: " + savedFile.getAbsolutePath());
        }
    }
}
