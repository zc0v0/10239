package com.reconciliation.ui;

import com.reconciliation.dao.ChannelTransactionDAO;
import com.reconciliation.dao.InternalTransactionDAO;
import com.reconciliation.model.ChannelTransaction;
import com.reconciliation.model.InternalTransaction;
import com.reconciliation.parser.ParserFactory;
import com.reconciliation.parser.TransactionParser;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

public class ImportPanel extends BorderPane {
    
    private final InternalTransactionDAO internalDAO = new InternalTransactionDAO();
    private final ChannelTransactionDAO channelDAO = new ChannelTransactionDAO();
    
    private TextArea logArea;
    private Label internalFileLabel;
    private Label channelFileLabel;
    private ComboBox<String> channelComboBox;
    private ProgressBar progressBar;
    private Button importButton;
    
    private File selectedInternalFile;
    private File selectedChannelFile;
    
    public ImportPanel() {
        initUI();
    }
    
    private void initUI() {
        setPadding(new Insets(20));
        
        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(10));
        
        TitledPane internalPane = createInternalImportPane();
        TitledPane channelPane = createChannelImportPane();
        
        HBox buttonBox = createButtonBox();
        
        TitledPane logPane = createLogPane();
        
        mainBox.getChildren().addAll(internalPane, channelPane, buttonBox, logPane);
        
        setCenter(mainBox);
    }
    
    private TitledPane createInternalImportPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        
        Label descLabel = new Label("导入内部系统交易流水文件（CSV格式）");
        descLabel.getStyleClass().add("label-info");
        
        internalFileLabel = new Label("未选择文件");
        internalFileLabel.getStyleClass().add("label-info");
        
        Button browseButton = new Button("选择文件");
        browseButton.setOnAction(e -> browseInternalFile());
        
        grid.add(descLabel, 0, 0, 3, 1);
        grid.add(new Label("文件路径:"), 0, 1);
        grid.add(internalFileLabel, 1, 1);
        grid.add(browseButton, 2, 1);
        
        ColumnConstraints col1 = new ColumnConstraints(80);
        ColumnConstraints col2 = new ColumnConstraints(400);
        ColumnConstraints col3 = new ColumnConstraints(100);
        grid.getColumnConstraints().addAll(col1, col2, col3);
        
        return new TitledPane("内部流水导入", grid);
    }
    
    private TitledPane createChannelImportPane() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(15));
        
        Label descLabel = new Label("导入渠道交易流水文件（CSV格式）");
        descLabel.getStyleClass().add("label-info");
        
        channelFileLabel = new Label("未选择文件");
        channelFileLabel.getStyleClass().add("label-info");
        
        Button browseButton = new Button("选择文件");
        browseButton.setOnAction(e -> browseChannelFile());
        
        channelComboBox = new ComboBox<>();
        channelComboBox.getItems().addAll("alipay", "wechat", "unionpay");
        channelComboBox.setValue("alipay");
        
        grid.add(descLabel, 0, 0, 3, 1);
        grid.add(new Label("选择渠道:"), 0, 1);
        grid.add(channelComboBox, 1, 1);
        grid.add(new Label("文件路径:"), 0, 2);
        grid.add(channelFileLabel, 1, 2);
        grid.add(browseButton, 2, 2);
        
        ColumnConstraints col1 = new ColumnConstraints(80);
        ColumnConstraints col2 = new ColumnConstraints(400);
        ColumnConstraints col3 = new ColumnConstraints(100);
        grid.getColumnConstraints().addAll(col1, col2, col3);
        
        return new TitledPane("渠道流水导入", grid);
    }
    
    private HBox createButtonBox() {
        HBox box = new HBox(15);
        box.setPadding(new Insets(10, 0, 10, 0));
        
        importButton = new Button("开始导入");
        importButton.getStyleClass().add("button-success");
        importButton.setOnAction(e -> startImport());
        
        Button clearButton = new Button("清空日志");
        clearButton.setOnAction(e -> logArea.clear());
        
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(300);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        box.getChildren().addAll(importButton, clearButton, spacer, progressBar);
        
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
        
        TitledPane pane = new TitledPane("导入日志", box);
        pane.setExpanded(true);
        
        return pane;
    }
    
    private void browseInternalFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择内部流水文件");
        chooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = chooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            selectedInternalFile = file;
            internalFileLabel.setText(file.getAbsolutePath());
        }
    }
    
    private void browseChannelFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择渠道流水文件");
        chooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        File file = chooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            selectedChannelFile = file;
            channelFileLabel.setText(file.getAbsolutePath());
        }
    }
    
    private void startImport() {
        if (selectedInternalFile == null && selectedChannelFile == null) {
            showAlert("警告", "请至少选择一个文件进行导入！", Alert.AlertType.WARNING);
            return;
        }
        
        importButton.setDisable(true);
        progressBar.setProgress(0);
        log("开始导入数据...\n");
        
        new Thread(() -> {
            try {
                if (selectedInternalFile != null) {
                    importInternalFile();
                }
                
                if (selectedChannelFile != null) {
                    importChannelFile();
                }
                
                Platform.runLater(() -> {
                    progressBar.setProgress(1);
                    log("数据导入完成！");
                    showAlert("成功", "数据导入成功！", Alert.AlertType.INFORMATION);
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    log("导入失败: " + e.getMessage());
                    showAlert("错误", "导入失败: " + e.getMessage(), Alert.AlertType.ERROR);
                });
            } finally {
                Platform.runLater(() -> importButton.setDisable(false));
            }
        }).start();
    }
    
    private void importInternalFile() throws Exception {
        log("解析内部流水文件: " + selectedInternalFile.getName());
        
        TransactionParser parser = ParserFactory.getParser(selectedInternalFile);
        if (parser == null) {
            throw new Exception("不支持的文件格式");
        }
        
        List<InternalTransaction> transactions = parser.parseInternalTransactions(selectedInternalFile);
        log("解析完成，共 " + transactions.size() + " 条记录");
        
        int count = internalDAO.batchInsert(transactions);
        log("成功导入 " + count + " 条内部流水记录");
        
        Platform.runLater(() -> progressBar.setProgress(0.5));
    }
    
    private void importChannelFile() throws Exception {
        String channel = channelComboBox.getValue();
        log("解析渠道流水文件: " + selectedChannelFile.getName() + " (渠道: " + channel + ")");
        
        TransactionParser parser = ParserFactory.getParser(selectedChannelFile);
        if (parser == null) {
            throw new Exception("不支持的文件格式");
        }
        
        List<ChannelTransaction> transactions = parser.parseChannelTransactions(selectedChannelFile, channel);
        log("解析完成，共 " + transactions.size() + " 条记录");
        
        int count = channelDAO.batchInsert(transactions);
        log("成功导入 " + count + " 条渠道流水记录");
        
        Platform.runLater(() -> progressBar.setProgress(1));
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
