<# : batch portion
@echo off
setlocal enabledelayedexpansion
goto main

:init
echo ========================================
echo   校园跑腿服务 - 编译脚本
echo ========================================

set "SCRIPT_DIR=%~dp0"
set "PROJECT_DIR=%SCRIPT_DIR:~0,-1%"
set "SRC_DIR=%PROJECT_DIR%\src"
set "WEBROOT=%PROJECT_DIR%\WebRoot"
set "OUT_DIR=%WEBROOT%\WEB-INF\classes"
set "LIB_DIR=%WEBROOT%\WEB-INF\lib"

echo.
echo [1/5] 清理输出目录...
if exist "%OUT_DIR%\com" (
    echo [清理] 删除旧的class文件...
    rmdir /s /q "%OUT_DIR%\com"
)

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"

echo.
echo [2/5] 构建Classpath...
set "CLASSPATH="
for %%j in ("%LIB_DIR%\*.jar") do (
    set "CLASSPATH=!CLASSPATH!%%j;"
)

echo.
echo [3/5] 收集Java源文件...
set "JAVA_FILES="

for /r "%SRC_DIR%" %%f in (*.java) do (
    set "JAVA_FILES=!JAVA_FILES! "%%f""
)

if "!JAVA_FILES!"=="" (
    echo [错误] 没有找到Java源文件
    pause
    exit /b 1
)

echo.
echo [4/5] 编译Java源代码...
echo.
echo 请稍候，正在编译...
echo.

javac -encoding UTF-8 -d "%OUT_DIR%" -cp "%CLASSPATH%" !JAVA_FILES! 2>"%PROJECT_DIR%\compile_errors.log"

if %errorlevel% neq 0 (
    echo.
    echo ========================================
    echo   [错误] 编译失败！
    echo ========================================
    echo.
    echo 错误日志:
    type "%PROJECT_DIR%\compile_errors.log"
    echo.
    pause
    exit /b 1
)

echo.
echo [5/5] 复制配置文件...
if exist "%SRC_DIR%\a_little_config.txt" (
    copy /y "%SRC_DIR%\a_little_config.txt" "%OUT_DIR%\" >nul
    echo [复制] a_little_config.txt
)

if exist "%PROJECT_DIR%\res\log4j.properties" (
    copy /y "%PROJECT_DIR%\res\log4j.properties" "%OUT_DIR%\" >nul
    echo [复制] log4j.properties
)

if exist "%PROJECT_DIR%\res\WeixinO2O.sql" (
    copy /y "%PROJECT_DIR%\res\WeixinO2O.sql" "%OUT_DIR%\" >nul
    echo [复制] WeixinO2O.sql
)

echo.
echo ========================================
echo   编译成功！
echo ========================================
echo.
echo 输出目录: %OUT_DIR%
echo.
echo 下一步：运行 run.bat 启动服务器
echo.

pause
exit /b

:main
if "%~1"=="" (
    echo 开始编译...
    call :init
    exit /b
)

echo 参数: %*
