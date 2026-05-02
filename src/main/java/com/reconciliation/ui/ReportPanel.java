package com.reconciliation.ui;

import com.reconciliation.dao.SettlementDetailDAO;
import com.reconciliation.model.SettlementDetail;
import com.reconciliation.report.AlertReportGenerator;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.sql.Date;
import java.util.List;

public class ReportPanel extends BorderPane {
    
    private final SettlementDetailDAO settlementDAO = new SettlementDetailDAO();
    private final AlertReportGenerator reportGenerator = new AlertReportGenerator();
    
    private TextArea reportArea;
    private TableView<SettlementItem> settlementTable;
    private ObservableList<SettlementItem> settlementData;
    private TextField settlementNoField;
    private DatePicker datePicker;
    
    public ReportPanel() {
        initUI();
    }
    
    private void initUI() {
        setPadding(new Insets(20));
        
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        Tab alertTab = new Tab("告警报表", createAlertTab());
        Tab settlementTab = new Tab("清算明细", createSettlementTab());
        
        tabPane.getTabs().addAll(alertTab, settlementTab);
        
        setCenter(tabPane);
    }
    
    private VBox createAlertTab() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(15));
        
        HBox buttonBox = new HBox(10);
        
        Button generateButton = new Button("生成告警报表");
        generateButton.getStyleClass().add("button-danger");
        generateButton.setOnAction(e -> generateAlertReport());
        
        Button saveButton = new Button("保存报表");
        saveButton.setOnAction(e -> saveReport());
        
        buttonBox.getChildren().addAll(generateButton, saveButton);
        
        reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setPrefRowCount(20);
        reportArea.setFont(javafx.scene.text.Font.font("Consolas", 13));
        
        box.getChildren().addAll(buttonBox, reportArea);
        
        return box;
    }
    
    private VBox createSettlementTab() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(15));
        
        GridPane searchBox = new GridPane();
        searchBox.setHgap(15);
        searchBox.setVgap(10);
        
        settlementNoField = new TextField();
        settlementNoField.setPromptText("输入清算单号");
        settlementNoField.setPrefWidth(250);
        
        datePicker = new DatePicker();
        datePicker.setPromptText("选择日期");
        datePicker.setPrefWidth(200);
        
        Button searchButton = new Button("查询");
        searchButton.setOnAction(e -> searchSettlement());
        
        Button refreshButton = new Button("刷新");
        refreshButton.setOnAction(e -> searchSettlement());
        
        searchBox.add(new Label("清算单号:"), 0, 0);
        searchBox.add(settlementNoField, 1, 0);
        searchBox.add(new Label("对账日期:"), 2, 0);
        searchBox.add(datePicker, 3, 0);
        searchBox.add(searchButton, 4, 0);
        searchBox.add(refreshButton, 5, 0);
        
        settlementData = FXCollections.observableArrayList();
        settlementTable = new TableView<>(settlementData);
        settlementTable.setPrefHeight(300);
        
        TableColumn<SettlementItem, String> settlementNoCol = new TableColumn<>("清算单号");
        settlementNoCol.setCellValueFactory(new PropertyValueFactory<>("settlementNo"));
        settlementNoCol.setPrefWidth(220);
        
        TableColumn<SettlementItem, Date> reconDateCol = new TableColumn<>("对账日期");
        reconDateCol.setCellValueFactory(new PropertyValueFactory<>("reconDate"));
        reconDateCol.setPrefWidth(100);
        
        TableColumn<SettlementItem, String> channelCol = new TableColumn<>("渠道");
        channelCol.setCellValueFactory(new PropertyValueFactory<>("channel"));
        channelCol.setPrefWidth(100);
        
        TableColumn<SettlementItem, String> transNoCol = new TableColumn<>("流水号");
        transNoCol.setCellValueFactory(new PropertyValueFactory<>("transNo"));
        transNoCol.setPrefWidth(150);
        
        TableColumn<SettlementItem, java.math.BigDecimal> amountCol = new TableColumn<>("金额");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);
        
        TableColumn<SettlementItem, java.math.BigDecimal> feeCol = new TableColumn<>("手续费");
        feeCol.setCellValueFactory(new PropertyValueFactory<>("fee"));
        feeCol.setPrefWidth(100);
        
        TableColumn<SettlementItem, java.math.BigDecimal> settlementCol = new TableColumn<>("清算金额");
        settlementCol.setCellValueFactory(new PropertyValueFactory<>("settlementAmount"));
        settlementCol.setPrefWidth(120);
        
        TableColumn<SettlementItem, SettlementDetail.Status> statusCol = new TableColumn<>("状态");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        
        settlementTable.getColumns().addAll(settlementNoCol, reconDateCol, channelCol, 
                                               transNoCol, amountCol, feeCol, settlementCol, statusCol);
        
        box.getChildren().addAll(searchBox, settlementTable);
        
        return box;
    }
    
    private void generateAlertReport() {
        reportArea.clear();
        reportArea.appendText("正在生成告警报表...\n");
        
        new Thread(() -> {
            try {
                String report = reportGenerator.generateAlertReport();
                
                Platform.runLater(() -> {
                    if (report != null && !report.isEmpty()) {
                        reportArea.setText(report);
                    } else {
                        reportArea.setText("当前没有待发送的告警（严重/高级别异常已全部处理）。");
                    }
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> 
                    reportArea.appendText("生成报表失败: " + e.getMessage()));
            }
        }).start();
    }
    
    private void saveReport() {
        String content = reportArea.getText();
        if (content == null || content.isEmpty()) {
            showAlert("警告", "没有可保存的报表内容！", Alert.AlertType.WARNING);
            return;
        }
        
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("选择保存目录");
        
        File dir = chooser.showDialog(getScene().getWindow());
        if (dir == null) return;
        
        try {
            File savedFile = reportGenerator.saveReportToFile(content, dir.getAbsolutePath());
            showAlert("成功", "报表已保存至: " + savedFile.getAbsolutePath(), Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            showAlert("错误", "保存失败: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void searchSettlement() {
        settlementData.clear();
        
        new Thread(() -> {
            try {
                List<SettlementDetail> details;
                
                String settlementNo = settlementNoField.getText().trim();
                if (!settlementNo.isEmpty()) {
                    details = settlementDAO.findBySettlementNo(settlementNo);
                } else if (datePicker.getValue() != null) {
                    details = settlementDAO.findByReconDate(Date.valueOf(datePicker.getValue()));
                } else {
                    details = settlementDAO.findByStatus(SettlementDetail.Status.PENDING);
                }
                
                List<SettlementItem> items = details.stream()
                    .map(SettlementItem::new)
                    .collect(java.util.stream.Collectors.toList());
                
                Platform.runLater(() -> {
                    settlementData.addAll(items);
                });
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    public static class SettlementItem {
        private final SimpleStringProperty settlementNo;
        private final SimpleObjectProperty<Date> reconDate;
        private final SimpleStringProperty channel;
        private final SimpleStringProperty transNo;
        private final SimpleObjectProperty<java.math.BigDecimal> amount;
        private final SimpleObjectProperty<java.math.BigDecimal> fee;
        private final SimpleObjectProperty<java.math.BigDecimal> settlementAmount;
        private final SimpleObjectProperty<SettlementDetail.Status> status;
        
        public SettlementItem(SettlementDetail detail) {
            this.settlementNo = new SimpleStringProperty(detail.getSettlementNo());
            this.reconDate = new SimpleObjectProperty<>(detail.getReconDate());
            this.channel = new SimpleStringProperty(detail.getChannel());
            this.transNo = new SimpleStringProperty(detail.getTransNo());
            this.amount = new SimpleObjectProperty<>(detail.getAmount());
            this.fee = new SimpleObjectProperty<>(detail.getFee());
            this.settlementAmount = new SimpleObjectProperty<>(detail.getSettlementAmount());
            this.status = new SimpleObjectProperty<>(detail.getStatus());
        }
        
        public String getSettlementNo() { return settlementNo.get(); }
        public Date getReconDate() { return reconDate.get(); }
        public String getChannel() { return channel.get(); }
        public String getTransNo() { return transNo.get(); }
        public java.math.BigDecimal getAmount() { return amount.get(); }
        public java.math.BigDecimal getFee() { return fee.get(); }
        public java.math.BigDecimal getSettlementAmount() { return settlementAmount.get(); }
        public SettlementDetail.Status getStatus() { return status.get(); }
    }
}
