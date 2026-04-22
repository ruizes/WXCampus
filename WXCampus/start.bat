@echo off
setlocal enabledelayedexpansion

echo ========================================
echo   校园跑腿服务 - 启动服务器
echo ========================================

set "LIB_DIR=WebRoot\WEB-INF\lib"
set "CLASS_DIR=WebRoot\WEB-INF\classes"

echo.
echo [1/3] 检查编译文件...
if not exist "%CLASS_DIR%\com\wxcampus\common\WXCampusConfig.class" (
    echo [错误] 请先运行 compile.bat 编译项目
    pause
    exit /b 1
)

echo.
echo [2/3] 构建Classpath...
set "CLASSPATH=%CLASS_DIR%"
for %%j in ("%LIB_DIR%\*.jar") do (
    set "CLASSPATH=!CLASSPATH!;%%j"
)

echo.
echo [3/3] 启动JFinal服务器...
echo.
echo ========================================
echo   服务器启动信息
echo ========================================
echo   访问地址: http://localhost:8080/
echo   跑腿服务: http://localhost:8080/errand
echo   主页:     http://localhost:8080/index
echo ========================================
echo.
echo 按 Ctrl+C 停止服务器
echo.

java -cp "%CLASSPATH%" com.wxcampus.common.WXCampusConfig

if %errorlevel% neq 0 (
    echo.
    echo [错误] 服务器启动失败！
    pause
    exit /b 1
)

pause
