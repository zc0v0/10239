@echo off
chcp 65001 >nul
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8
setlocal

set SCRIPT_DIR=%~dp0
set JAVAFX_LIB=%SCRIPT_DIR%lib\javafx-sdk-25.0.1\lib
set H2_LIB=%SCRIPT_DIR%lib\h2-2.4.240.jar
set TARGET_CLASSES=%SCRIPT_DIR%target\classes
set RESOURCES=%SCRIPT_DIR%src\main\resources

echo ========================================
echo   核心交易对账与异常清算系统 - GUI模式
echo ========================================
echo.

java --module-path "%JAVAFX_LIB%" ^
     --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base,javafx.swing ^
     -Dfile.encoding=UTF-8 ^
     -Djava.net.preferIPv4Stack=true ^
     -cp "%TARGET_CLASSES%;%H2_LIB%;%RESOURCES%" ^
     com.reconciliation.ui.ReconciliationApp

pause
