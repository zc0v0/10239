package com.reconciliation.ui;

import com.reconciliation.engine.ReconciliationEngine;
import com.reconciliation.exception.ExceptionHandler;
import com.reconciliation.report.AlertReportGenerator;
import com.reconciliation.report.SettlementGenerator;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class ReconcilePanel extends BorderPane {
    
    private final ReconciliationEngine engine = new ReconciliationEngine();
    private final ExceptionHandler exceptionHandler = new ExceptionHandler();
    private final SettlementGenerator settlementGenerator = new SettlementGenerator();
    private final AlertReportGenerator reportGenerator = new AlertReportGenerator();
    
    private DatePicker reconDatePicker;
    private CheckBox alipayCheck;
    private CheckBox wechatCheck;
    private CheckBox unionpayCheck;
    private ProgressBar progressBar;
    private TextArea logArea;
    private Button executeButton;
    
    private Label matchedLabel;
    private Label unmatchedLabel;
    private Label shortLabel;
    private Label longLabel;
    private Label exceptionLabel;
    
    public ReconcilePanel() {
        initUI();
    }
    
    private void initUI() {
        setPadding(new Insets(20));
        
        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(10));
        
        TitledPane configPane = createConfigPane();
        TitledPane statPane = createStatPane();
        HBox buttonBox = createButtonBox();
        TitledPane logPane = createLogPane();
        
        mainBox.getChildren().addAll(configPane, statPane, buttonBox, logPane);
        
        setCenter(mainBox);
    }
    
    private TitledPane createConfigPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        
        reconDatePicker = new DatePicker(LocalDate.now().minusDays(1));
        reconDatePicker.setPrefWidth(200);
        
        alipayCheck = new CheckBox("支付宝 (alipay)");
        alipayCheck.setSelected(true);
        wechatCheck = new CheckBox("微信支付 (wechat)");
        wechatCheck.setSelected(true);
        unionpayCheck = new CheckBox("银联 (unionpay)");
        unionpayCheck.setSelected(true);
        
        HBox channelBox = new HBox(20);
        channelBox.getChildren().addAll(alipayCheck, wechatCheck, unionpayCheck);
        
        grid.add(new Label("对账日期:"), 0, 0);
        grid.add(reconDatePicker, 1, 0);
        grid.add(new Label("选择渠道:"), 0, 1);
        grid.add(channelBox, 1, 1);
        
        ColumnConstraints col1 = new ColumnConstraints(100);
        ColumnConstraints col2 = new ColumnConstraints(500);
        grid.getColumnConstraints().addAll(col1, col2);
        
        return new TitledPane("对账配置", grid);
    }
    
    private TitledPane createStatPane() {
        GridPane grid = new GridPane();
        grid.setHgap(30);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        
        matchedLabel = createStatLabel("0", "label-success");
        unmatchedLabel = createStatLabel("0", "label-warning");
        shortLabel = createStatLabel("0", "label-danger");
        longLabel = createStatLabel("0", "label-danger");
        exceptionLabel = createStatLabel("0", "label-warning");
        
        grid.add(createStatBox("匹配成功", matchedLabel), 0, 0);
        grid.add(createStatBox("未匹配", unmatchedLabel), 1, 0);
        grid.add(createStatBox("短款", shortLabel), 2, 0);
        grid.add(createStatBox("长款", longLabel), 3, 0);
        grid.add(createStatBox("异常", exceptionLabel), 4, 0);
        
        return new TitledPane("对账结果统计", grid);
    }
    
    private VBox createStatBox(String labelText, Label valueLabel) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: #f5f5f5; -fx-background-radius: 8;");
        
        Label label = new Label(labelText);
        label.getStyleClass().add("label-info");
        
        box.getChildren().addAll(valueLabel, label);
        return box;
    }
    
    private Label createStatLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        return label;
    }
    
    private HBox createButtonBox() {
        HBox box = new HBox(15);
        box.setPadding(new Insets(10, 0, 10, 0));
        
        executeButton = new Button("执行对账");
        executeButton.getStyleClass().add("button-success");
        executeButton.setPrefWidth(120);
        executeButton.setOnAction(e -> startReconciliation());
        
        Button exceptionButton = new Button("处理异常");
        exceptionButton.setPrefWidth(120);
        exceptionButton.setOnAction(e -> processExceptions());
        
        Button settlementButton = new Button("生成清算");
        settlementButton.setPrefWidth(120);
        settlementButton.setOnAction(e -> generateSettlement());
        
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(300);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        box.getChildren().addAll(executeButton, exceptionButton, settlementButton, spacer, progressBar);
        
        return box;
    }
    
    private TitledPane createLogPane() {
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(15);
        logArea.setWrapText(true);
        
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.getChildren().add(logArea);
        
        TitledPane pane = new TitledPane("执行日志", box);
        pane.setExpanded(true);
        
        return pane;
    }
    
    private void startReconciliation() {
        if (reconDatePicker.getValue() == null) {
            showAlert("警告", "请选择对账日期！", Alert.AlertType.WARNING);
            return;
        }
        
        if (!alipayCheck.isSelected() && !wechatCheck.isSelected() && !unionpayCheck.isSelected()) {
            showAlert("警告", "请至少选择一个渠道！", Alert.AlertType.WARNING);
            return;
        }
        
        executeButton.setDisable(true);
        progressBar.setProgress(0);
        log("开始对账...\n");
        
        new Thread(() -> {
            try {
                Date reconDate = Date.valueOf(reconDatePicker.getValue());
                
                List<String> channels = new java.util.ArrayList<>();
                if (alipayCheck.isSelected()) channels.add("alipay");
                if (wechatCheck.isSelected()) channels.add("wechat");
                if (unionpayCheck.isSelected()) channels.add("unionpay");
                
                engine.addListener(new ReconciliationEngine.ReconciliationListener() {
                    @Override
                    public void onProgress(String channel, int processed, int total) {
                        double progress = (double) processed / total;
                        Platform.runLater(() -> progressBar.setProgress(progress * 0.8));
                    }
                    
                    @Override
                    public void onComplete(ReconciliationEngine.ReconciliationSummary summary) {
                        Platform.runLater(() -> {
                            updateStats(summary);
                            progressBar.setProgress(0.9);
                        });
                    }
                    
                    @Override
                    public void onError(Exception e) {
                        log("对账错误: " + e.getMessage());
                    }
                });
                
                log("对账日期: " + reconDate);
                log("对账渠道: " + String.join(", ", channels));
                
                ReconciliationEngine.ReconciliationSummary summary = 
                    engine.executeReconciliation(reconDate, channels.toArray(new String[0]));
                
                log("\n对账完成！");
                log("匹配成功: " + summary.totalMatched + " 笔");
                log("未匹配: " + summary.totalUnmatched + " 笔");
                log("短款: " + summary.totalShort + " 笔");
                log("长款: " + summary.totalLong + " 笔");
                log("其他异常: " + summary.totalExceptions + " 笔");
                
                String summaryReport = reportGenerator.generateReconciliationSummaryReport(summary);
                log("\n" + summaryReport);
                
                Platform.runLater(() -> {
                    progressBar.setProgress(1);
                    updateStats(summary);
                    showAlert("成功", "对账完成！请查看结果统计。", Alert.AlertType.INFORMATION);
                });
                
            } catch (Exception e) {
                log("对账失败: " + e.getMessage());
                Platform.runLater(() -> 
                    showAlert("错误", "对账失败: " + e.getMessage(), Alert.AlertType.ERROR));
            } finally {
                Platform.runLater(() -> executeButton.setDisable(false));
            }
        }).start();
    }
    
    private void processExceptions() {
        if (reconDatePicker.getValue() == null) {
            showAlert("警告", "请选择对账日期！", Alert.AlertType.WARNING);
            return;
        }
        
        log("开始处理异常订单...");
        
        new Thread(() -> {
            try {
                Date reconDate = Date.valueOf(reconDatePicker.getValue());
                int count = exceptionHandler.processExceptions(reconDate);
                log("处理完成，生成 " + count + " 条异常记录");
                
                Platform.runLater(() -> 
                    showAlert("成功", "处理完成，生成 " + count + " 条异常记录", Alert.AlertType.INFORMATION));
                    
            } catch (Exception e) {
                log("处理异常失败: " + e.getMessage());
                Platform.runLater(() -> 
                    showAlert("错误", "处理失败: " + e.getMessage(), Alert.AlertType.ERROR));
            }
        }).start();
    }
    
    private void generateSettlement() {
        if (reconDatePicker.getValue() == null) {
            showAlert("警告", "请选择对账日期！", Alert.AlertType.WARNING);
            return;
        }
        
        log("开始生成清算明细...");
        
        new Thread(() -> {
            try {
                Date reconDate = Date.valueOf(reconDatePicker.getValue());
                
                List<String> channels = new java.util.ArrayList<>();
                if (alipayCheck.isSelected()) channels.add("alipay");
                if (wechatCheck.isSelected()) channels.add("wechat");
                if (unionpayCheck.isSelected()) channels.add("unionpay");
                
                List<SettlementGenerator.SettlementSummary> summaries = 
                    settlementGenerator.generateAllSettlements(reconDate, channels.toArray(new String[0]));
                
                for (SettlementGenerator.SettlementSummary summary : summaries) {
                    log("\n渠道: " + summary.channel);
                    log("清算单号: " + summary.settlementNo);
                    log("笔数: " + summary.totalCount);
                    log("总金额: " + summary.totalAmount);
                    log("手续费: " + summary.totalFee);
                    log("清算金额: " + summary.totalSettlementAmount);
                }
                
                Platform.runLater(() -> 
                    showAlert("成功", "清算明细生成完成！共 " + summaries.size() + " 个清算单", Alert.AlertType.INFORMATION));
                    
            } catch (Exception e) {
                log("生成清算明细失败: " + e.getMessage());
                Platform.runLater(() -> 
                    showAlert("错误", "生成失败: " + e.getMessage(), Alert.AlertType.ERROR));
            }
        }).start();
    }
    
    private void updateStats(ReconciliationEngine.ReconciliationSummary summary) {
        matchedLabel.setText(String.valueOf(summary.totalMatched));
        unmatchedLabel.setText(String.valueOf(summary.totalUnmatched));
        shortLabel.setText(String.valueOf(summary.totalShort));
        longLabel.setText(String.valueOf(summary.totalLong));
        exceptionLabel.setText(String.valueOf(summary.totalExceptions));
    }
    
    private void log(String message) {
        Platform.runLater(() -> {
            logArea.appendText(message + "\n");
            logArea.setScrollTop(Double.MAX_VALUE);
        });
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
