package com.reconciliation.ui;

import com.reconciliation.dao.ExceptionOrderDAO;
import com.reconciliation.exception.ExceptionHandler;
import com.reconciliation.model.ExceptionOrder;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.sql.Timestamp;
import java.util.List;

public class ExceptionPanel extends BorderPane {
    
    private final ExceptionOrderDAO exceptionDAO = new ExceptionOrderDAO();
    private final ExceptionHandler exceptionHandler = new ExceptionHandler();
    
    private TableView<ExceptionOrderItem> table;
    private ObservableList<ExceptionOrderItem> data;
    private ComboBox<ExceptionOrder.Status> statusFilter;
    private ComboBox<ExceptionOrder.ExceptionType> typeFilter;
    private TextArea detailArea;
    
    public ExceptionPanel() {
        initUI();
        loadData();
    }
    
    private void initUI() {
        setPadding(new Insets(20));
        
        VBox mainBox = new VBox(15);
        mainBox.setPadding(new Insets(10));
        
        TitledPane filterPane = createFilterPane();
        TitledPane tablePane = createTablePane();
        TitledPane detailPane = createDetailPane();
        
        mainBox.getChildren().addAll(filterPane, tablePane, detailPane);
        
        setCenter(mainBox);
    }
    
    private TitledPane createFilterPane() {
        HBox box = new HBox(15);
        box.setPadding(new Insets(15));
        
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll(ExceptionOrder.Status.values());
        statusFilter.setPromptText("选择状态");
        statusFilter.setPrefWidth(150);
        
        typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll(ExceptionOrder.ExceptionType.values());
        typeFilter.setPromptText("选择异常类型");
        typeFilter.setPrefWidth(180);
        
        Button searchButton = new Button("查询");
        searchButton.setOnAction(e -> loadData());
        
        Button refreshButton = new Button("刷新");
        refreshButton.setOnAction(e -> loadData());
        
        Button processButton = new Button("批量处理");
        processButton.getStyleClass().add("button-success");
        processButton.setOnAction(e -> processSelected());
        
        box.getChildren().addAll(
            new Label("状态:"), statusFilter,
            new Label("异常类型:"), typeFilter,
            searchButton, refreshButton, processButton
        );
        
        return new TitledPane("筛选条件", box);
    }
    
    private TitledPane createTablePane() {
        data = FXCollections.observableArrayList();
        table = new TableView<>(data);
        table.setPrefHeight(300);
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        
        TableColumn<ExceptionOrderItem, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(60);
        
        TableColumn<ExceptionOrderItem, String> transNoCol = new TableColumn<>("流水号");
        transNoCol.setCellValueFactory(new PropertyValueFactory<>("transNo"));
        transNoCol.setPrefWidth(150);
        
        TableColumn<ExceptionOrderItem, String> channelCol = new TableColumn<>("渠道");
        channelCol.setCellValueFactory(new PropertyValueFactory<>("channel"));
        channelCol.setPrefWidth(100);
        
        TableColumn<ExceptionOrderItem, ExceptionOrder.ExceptionType> typeCol = new TableColumn<>("异常类型");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("exceptionType"));
        typeCol.setPrefWidth(130);
        
        TableColumn<ExceptionOrderItem, ExceptionOrder.ExceptionLevel> levelCol = new TableColumn<>("级别");
        levelCol.setCellValueFactory(new PropertyValueFactory<>("exceptionLevel"));
        levelCol.setPrefWidth(80);
        
        TableColumn<ExceptionOrderItem, java.math.BigDecimal> amountCol = new TableColumn<>("金额");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(100);
        
        TableColumn<ExceptionOrderItem, ExceptionOrder.Status> statusCol = new TableColumn<>("状态");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        
        TableColumn<ExceptionOrderItem, Boolean> blockCol = new TableColumn<>("是否阻断");
        blockCol.setCellValueFactory(new PropertyValueFactory<>("blockFlag"));
        blockCol.setPrefWidth(80);
        
        TableColumn<ExceptionOrderItem, Timestamp> createCol = new TableColumn<>("创建时间");
        createCol.setCellValueFactory(new PropertyValueFactory<>("createTime"));
        createCol.setPrefWidth(160);
        
        table.getColumns().addAll(idCol, transNoCol, channelCol, typeCol, levelCol, 
                                   amountCol, statusCol, blockCol, createCol);
        
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                showDetail(newVal);
            }
        });
        
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.getChildren().add(table);
        
        return new TitledPane("异常订单列表", box);
    }
    
    private TitledPane createDetailPane() {
        detailArea = new TextArea();
        detailArea.setEditable(false);
        detailArea.setPrefRowCount(8);
        detailArea.setWrapText(true);
        
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));
        
        Button resolveButton = new Button("标记已解决");
        resolveButton.getStyleClass().add("button-success");
        resolveButton.setOnAction(e -> resolveSelected());
        
        Button ignoreButton = new Button("忽略异常");
        ignoreButton.getStyleClass().add("button-warning");
        ignoreButton.setOnAction(e -> ignoreSelected());
        
        Button blockButton = new Button("阻断订单");
        blockButton.getStyleClass().add("button-danger");
        blockButton.setOnAction(e -> blockSelected());
        
        Button unblockButton = new Button("解除阻断");
        unblockButton.setOnAction(e -> unblockSelected());
        
        buttonBox.getChildren().addAll(resolveButton, ignoreButton, new Separator(), 
                                         blockButton, unblockButton);
        
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));
        box.getChildren().addAll(detailArea, buttonBox);
        
        return new TitledPane("订单详情", box);
    }
    
    private void loadData() {
        data.clear();
        
        new Thread(() -> {
            try {
                List<ExceptionOrder> exceptions;
                
                if (statusFilter.getValue() != null) {
                    exceptions = exceptionDAO.findByStatus(statusFilter.getValue());
                } else {
                    exceptions = exceptionHandler.getPendingExceptions();
                }
                
                if (typeFilter.getValue() != null) {
                    exceptions = exceptions.stream()
                        .filter(e -> e.getExceptionType() == typeFilter.getValue())
                        .collect(java.util.stream.Collectors.toList());
                }
                
                List<ExceptionOrderItem> items = exceptions.stream()
                    .map(ExceptionOrderItem::new)
                    .collect(java.util.stream.Collectors.toList());
                
                Platform.runLater(() -> {
                    data.addAll(items);
                });
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private void showDetail(ExceptionOrderItem item) {
        StringBuilder sb = new StringBuilder();
        sb.append("流水号: ").append(item.getTransNo()).append("\n");
        sb.append("渠道: ").append(item.getChannel()).append("\n");
        sb.append("异常类型: ").append(item.getExceptionType()).append("\n");
        sb.append("异常级别: ").append(item.getExceptionLevel()).append("\n");
        sb.append("涉及金额: ").append(item.getAmount()).append("\n");
        sb.append("状态: ").append(item.getStatus()).append("\n");
        sb.append("是否阻断: ").append(item.getBlockFlag() ? "是" : "否").append("\n");
        sb.append("创建时间: ").append(item.getCreateTime()).append("\n\n");
        sb.append("异常描述: ").append(item.getExceptionDesc()).append("\n");
        
        detailArea.setText(sb.toString());
    }
    
    private void processSelected() {
        // 预留批量处理功能
        showAlert("提示", "批量处理功能开发中...", Alert.AlertType.INFORMATION);
    }
    
    private void resolveSelected() {
        ExceptionOrderItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("警告", "请先选择一个订单！", Alert.AlertType.WARNING);
            return;
        }
        
        try {
            exceptionHandler.resolveException(selected.getId());
            showAlert("成功", "订单已标记为已解决！", Alert.AlertType.INFORMATION);
            loadData();
        } catch (Exception e) {
            showAlert("错误", "操作失败: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void ignoreSelected() {
        ExceptionOrderItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("警告", "请先选择一个订单！", Alert.AlertType.WARNING);
            return;
        }
        
        try {
            exceptionHandler.ignoreException(selected.getId());
            showAlert("成功", "订单已标记为忽略！", Alert.AlertType.INFORMATION);
            loadData();
        } catch (Exception e) {
            showAlert("错误", "操作失败: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void blockSelected() {
        ExceptionOrderItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("警告", "请先选择一个订单！", Alert.AlertType.WARNING);
            return;
        }
        
        try {
            exceptionHandler.blockOrder(selected.getId());
            showAlert("成功", "订单已阻断！", Alert.AlertType.INFORMATION);
            loadData();
        } catch (Exception e) {
            showAlert("错误", "操作失败: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void unblockSelected() {
        ExceptionOrderItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("警告", "请先选择一个订单！", Alert.AlertType.WARNING);
            return;
        }
        
        try {
            exceptionHandler.unblockOrder(selected.getId());
            showAlert("成功", "订单已解除阻断！", Alert.AlertType.INFORMATION);
            loadData();
        } catch (Exception e) {
            showAlert("错误", "操作失败: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    public static class ExceptionOrderItem {
        private final SimpleObjectProperty<Long> id;
        private final SimpleStringProperty transNo;
        private final SimpleStringProperty channel;
        private final SimpleObjectProperty<ExceptionOrder.ExceptionType> exceptionType;
        private final SimpleObjectProperty<ExceptionOrder.ExceptionLevel> exceptionLevel;
        private final SimpleStringProperty exceptionDesc;
        private final SimpleObjectProperty<java.math.BigDecimal> amount;
        private final SimpleObjectProperty<ExceptionOrder.Status> status;
        private final SimpleBooleanProperty blockFlag;
        private final SimpleObjectProperty<Timestamp> createTime;
        
        public ExceptionOrderItem(ExceptionOrder order) {
            this.id = new SimpleObjectProperty<>(order.getId());
            this.transNo = new SimpleStringProperty(order.getTransNo());
            this.channel = new SimpleStringProperty(order.getChannel());
            this.exceptionType = new SimpleObjectProperty<>(order.getExceptionType());
            this.exceptionLevel = new SimpleObjectProperty<>(order.getExceptionLevel());
            this.exceptionDesc = new SimpleStringProperty(order.getExceptionDesc());
            this.amount = new SimpleObjectProperty<>(order.getAmount());
            this.status = new SimpleObjectProperty<>(order.getStatus());
            this.blockFlag = new SimpleBooleanProperty(order.getBlockFlag());
            this.createTime = new SimpleObjectProperty<>(order.getCreateTime());
        }
        
        public Long getId() { return id.get(); }
        public String getTransNo() { return transNo.get(); }
        public String getChannel() { return channel.get(); }
        public ExceptionOrder.ExceptionType getExceptionType() { return exceptionType.get(); }
        public ExceptionOrder.ExceptionLevel getExceptionLevel() { return exceptionLevel.get(); }
        public String getExceptionDesc() { return exceptionDesc.get(); }
        public java.math.BigDecimal getAmount() { return amount.get(); }
        public ExceptionOrder.Status getStatus() { return status.get(); }
        public Boolean getBlockFlag() { return blockFlag.get(); }
        public Timestamp getCreateTime() { return createTime.get(); }
    }
}
