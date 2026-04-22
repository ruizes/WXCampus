<# : batch portion
@echo off
setlocal enabledelayedexpansion
goto main

:init
echo ========================================
echo   校园跑腿服务 - 启动服务器 (Jetty)
echo ========================================

set "SCRIPT_DIR=%~dp0"
set "PROJECT_DIR=%SCRIPT_DIR:~0,-1%"
set "WEBROOT=%PROJECT_DIR%\WebRoot"
set "CLASSES_DIR=%WEBROOT%\WEB-INF\classes"
set "LIB_DIR=%WEBROOT%\WEB-INF\lib"

echo.
echo [1/5] 检查目录...
if not exist "%CLASSES_DIR%\com" (
    echo [错误] 请先运行 compile.bat 编译项目
    pause
    exit /b 1
)

echo.
echo [2/5] 构建Classpath...
set "CLASSPATH=%CLASSES_DIR%"
for %%j in ("%LIB_DIR%\*.jar") do (
    set "CLASSPATH=!CLASSPATH!;%%j"
)

echo.
echo [3/5] 检查配置文件...
if not exist "%CLASSES_DIR%\a_little_config.txt" (
    echo [复制] 复制配置文件到classes目录...
    copy "%PROJECT_DIR%\src\a_little_config.txt" "%CLASSES_DIR%\" >nul
)

if exist "%PROJECT_DIR%\res\log4j.properties" (
    copy "%PROJECT_DIR%\res\log4j.properties" "%CLASSES_DIR%\" >nul
)

echo.
echo [4/5] 设置工作目录...
cd /d "%PROJECT_DIR%"

echo.
echo ========================================
echo   服务器启动信息
echo ========================================
echo   访问地址: http://localhost:8080/
echo   跑腿服务: http://localhost:8080/errand
echo   项目目录: %PROJECT_DIR%
echo ========================================
echo.
echo 按 Ctrl+C 停止服务器
echo.

echo [5/5] 启动JFinal服务器...
echo.

java -cp "%CLASSPATH%" com.wxcampus.common.WXCampusConfig

if %errorlevel% neq 0 (
    echo.
    echo [错误] 服务器启动失败！
    echo.
    echo 可能的原因:
    echo 1. 数据库未启动
    echo 2. 数据库账号密码不正确
    echo 3. 数据库表不存在
    echo 4. Java版本不兼容（JFinal 2.0推荐JDK 8）
    echo.
    pause
    exit /b 1
)

pause
exit /b

:main
if "%~1"=="" (
    echo 启动JFinal服务器...
    call :init
    exit /b
)

echo 参数: %*
