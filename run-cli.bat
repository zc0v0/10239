@echo off
chcp 65001 >nul
set JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8
setlocal

set SCRIPT_DIR=%~dp0
set H2_LIB=%SCRIPT_DIR%lib\h2-2.4.240.jar
set TARGET_CLASSES=%SCRIPT_DIR%target\classes
set RESOURCES=%SCRIPT_DIR%src\main\resources

echo ========================================
echo   核心交易对账与异常清算系统 - 命令行模式
echo ========================================
echo.

java -Dfile.encoding=UTF-8 ^
     -Djava.net.preferIPv4Stack=true ^
     -cp "%TARGET_CLASSES%;%H2_LIB%;%RESOURCES%" ^
     com.reconciliation.Main

pause
