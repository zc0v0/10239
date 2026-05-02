package com.reconciliation.ui;

import com.reconciliation.util.ConfigUtil;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.File;
import java.io.FileWriter;
import java.util.Properties;

public class SettingPanel extends BorderPane {
    
    private TextField batchSizeField;
    private TextField toleranceAmountField;
    private TextField toleranceTimeField;
    private TextArea channelsArea;
    
    private TextField criticalField;
    private TextField highField;
    private TextField mediumField;
    
    public SettingPanel() {
        initUI();
        loadSettings();
    }
    
    private void initUI() {
        setPadding(new Insets(20));
        
        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(10));
        
        TitledPane reconcilePane = createReconcileSettingPane();
        TitledPane exceptionPane = createExceptionSettingPane();
        TitledPane aboutPane = createAboutPane();
        
        HBox buttonBox = new HBox(15);
        buttonBox.setPadding(new Insets(10, 0, 10, 0));
        
        Button saveButton = new Button("保存设置");
        saveButton.getStyleClass().add("button-success");
        saveButton.setPrefWidth(120);
        saveButton.setOnAction(e -> saveSettings());
        
        Button resetButton = new Button("恢复默认");
        resetButton.setPrefWidth(120);
        resetButton.setOnAction(e -> resetSettings());
        
        buttonBox.getChildren().addAll(saveButton, resetButton);
        
        mainBox.getChildren().addAll(reconcilePane, exceptionPane, buttonBox, aboutPane);
        
        setCenter(mainBox);
    }
    
    private TitledPane createReconcileSettingPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        
        batchSizeField = new TextField();
        batchSizeField.setPrefWidth(200);
        batchSizeField.setPromptText("默认: 10000");
        
        toleranceAmountField = new TextField();
        toleranceAmountField.setPrefWidth(200);
        toleranceAmountField.setPromptText("默认: 0.01");
        
        toleranceTimeField = new TextField();
        toleranceTimeField.setPrefWidth(200);
        toleranceTimeField.setPromptText("默认: 5");
        
        channelsArea = new TextArea();
        channelsArea.setPrefWidth(300);
        channelsArea.setPrefRowCount(3);
        channelsArea.setPromptText("默认: alipay,wechat,unionpay");
        
        grid.add(new Label("批量处理大小:"), 0, 0);
        grid.add(batchSizeField, 1, 0);
        grid.add(new Label("(条/批)"), 2, 0);
        
        grid.add(new Label("金额容差:"), 0, 1);
        grid.add(toleranceAmountField, 1, 1);
        grid.add(new Label("(元)"), 2, 1);
        
        grid.add(new Label("时间容差:"), 0, 2);
        grid.add(toleranceTimeField, 1, 2);
        grid.add(new Label("(分钟)"), 2, 2);
        
        grid.add(new Label("渠道列表:"), 0, 3);
        grid.add(channelsArea, 1, 3);
        
        ColumnConstraints col1 = new ColumnConstraints(100);
        ColumnConstraints col2 = new ColumnConstraints(250);
        grid.getColumnConstraints().addAll(col1, col2);
        
        return new TitledPane("对账配置", grid);
    }
    
    private TitledPane createExceptionSettingPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        
        criticalField = new TextField();
        criticalField.setPrefWidth(200);
        criticalField.setPromptText("默认: 10000");
        
        highField = new TextField();
        highField.setPrefWidth(200);
        highField.setPromptText("默认: 1000");
        
        mediumField = new TextField();
        mediumField.setPrefWidth(200);
        mediumField.setPromptText("默认: 100");
        
        grid.add(new Label("严重级别阈值:"), 0, 0);
        grid.add(criticalField, 1, 0);
        grid.add(new Label("(元)"), 2, 0);
        
        grid.add(new Label("高级别阈值:"), 0, 1);
        grid.add(highField, 1, 1);
        grid.add(new Label("(元)"), 2, 1);
        
        grid.add(new Label("中级别阈值:"), 0, 2);
        grid.add(mediumField, 1, 2);
        grid.add(new Label("(元)"), 2, 2);
        
        Label descLabel = new Label(
            "说明：\n" +
            "- 金额 >= 严重阈值：自动阻断订单并触发告警\n" +
            "- 金额 >= 高阈值：标记为高级别异常\n" +
            "- 金额 >= 中阈值：标记为中级别异常\n" +
            "- 金额 < 中阈值：标记为低级别异常"
        );
        descLabel.getStyleClass().add("label-info");
        descLabel.setWrapText(true);
        
        grid.add(descLabel, 0, 3, 3, 1);
        
        ColumnConstraints col1 = new ColumnConstraints(120);
        ColumnConstraints col2 = new ColumnConstraints(250);
        grid.getColumnConstraints().addAll(col1, col2);
        
        return new TitledPane("异常级别配置", grid);
    }
    
    private TitledPane createAboutPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(15));
        
        Label titleLabel = new Label("核心交易对账与异常清算系统");
        titleLabel.getStyleClass().add("label-title");
        titleLabel.setStyle("-fx-font-size: 18px;");
        
        Label versionLabel = new Label("版本: 1.0.0");
        Label techLabel = new Label("技术栈: Java SE + JavaFX + H2 Database");
        
        Label featuresLabel = new Label(
            "\n主要功能：\n" +
            "• 多渠道交易流水自动拉取与解析（支持CSV格式）\n" +
            "• 千万级数据双向核对（内部系统与渠道流水）\n" +
            "• 动态容错匹配（金额、时间、状态多维度评分）\n" +
            "• 长短款自动分类与异常订单阻断\n" +
            "• 分布式锁保障数据一致性\n" +
            "• 自动生成清算明细与差错告警报表\n" +
            "• GUI可视化操作界面"
        );
        featuresLabel.getStyleClass().add("label-info");
        featuresLabel.setWrapText(true);
        
        box.getChildren().addAll(titleLabel, versionLabel, techLabel, featuresLabel);
        
        return new TitledPane("关于系统", box);
    }
    
    private void loadSettings() {
        batchSizeField.setText(ConfigUtil.getProperty("reconciliation.batch.size", "10000"));
        toleranceAmountField.setText(ConfigUtil.getProperty("reconciliation.tolerance.amount", "0.01"));
        toleranceTimeField.setText(ConfigUtil.getProperty("reconciliation.tolerance.time.minutes", "5"));
        channelsArea.setText(ConfigUtil.getProperty("channels", "alipay,wechat,unionpay"));
        
        criticalField.setText("10000");
        highField.setText("1000");
        mediumField.setText("100");
    }
    
    private void saveSettings() {
        try {
            Properties props = new Properties();
            
            props.setProperty("reconciliation.batch.size", batchSizeField.getText().trim());
            props.setProperty("reconciliation.tolerance.amount", toleranceAmountField.getText().trim());
            props.setProperty("reconciliation.tolerance.time.minutes", toleranceTimeField.getText().trim());
            props.setProperty("channels", channelsArea.getText().trim().replaceAll("\\s+", ""));
            
            String configPath = getClass().getResource("/config.properties").getPath();
            File configFile = new File(configPath);
            
            try (FileWriter writer = new FileWriter(configFile)) {
                props.store(writer, "Reconciliation System Configuration");
            }
            
            showAlert("成功", "设置已保存！重启系统后生效。", Alert.AlertType.INFORMATION);
            
        } catch (Exception e) {
            showAlert("错误", "保存失败: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void resetSettings() {
        batchSizeField.setText("10000");
        toleranceAmountField.setText("0.01");
        toleranceTimeField.setText("5");
        channelsArea.setText("alipay,wechat,unionpay");
        
        criticalField.setText("10000");
        highField.setText("1000");
        mediumField.setText("100");
        
        showAlert("提示", "已恢复默认值。", Alert.AlertType.INFORMATION);
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
