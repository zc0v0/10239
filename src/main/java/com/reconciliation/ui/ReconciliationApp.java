package com.reconciliation.ui;

import com.reconciliation.util.DBInitializer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class ReconciliationApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        DBInitializer.initialize();
        
        primaryStage.setTitle("核心交易对账与异常清算系统");
        
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        Tab importTab = new Tab("数据导入", new ImportPanel());
        Tab reconcileTab = new Tab("对账执行", new ReconcilePanel());
        Tab exceptionTab = new Tab("异常处理", new ExceptionPanel());
        Tab reportTab = new Tab("报表查看", new ReportPanel());
        Tab settingTab = new Tab("系统设置", new SettingPanel());
        
        tabPane.getTabs().addAll(importTab, reconcileTab, exceptionTab, reportTab, settingTab);
        
        BorderPane root = new BorderPane();
        root.setCenter(tabPane);
        
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
