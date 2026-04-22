@echo off
setlocal enabledelayedexpansion

echo ========================================
echo   校园跑腿服务 - 编译脚本
echo ========================================

set "SRC_DIR=src"
set "OUT_DIR=WebRoot\WEB-INF\classes"
set "LIB_DIR=WebRoot\WEB-INF\lib"

echo.
echo [1/4] 清理输出目录...
if exist "%OUT_DIR%\com" rmdir /s /q "%OUT_DIR%\com"

echo.
echo [2/4] 构建Classpath...
set "CLASSPATH="
for %%j in ("%LIB_DIR%\*.jar") do (
    set "CLASSPATH=!CLASSPATH!%%j;"
)

echo.
echo [3/4] 编译Java源代码...
javac -encoding UTF-8 -d "%OUT_DIR%" -cp "%CLASSPATH%" ^
    "%SRC_DIR%\com\wxcampus\common\*.java" ^
    "%SRC_DIR%\com\wxcampus\errand\*.java" ^
    "%SRC_DIR%\com\wxcampus\index\*.java" ^
    "%SRC_DIR%\com\wxcampus\items\*.java" ^
    "%SRC_DIR%\com\wxcampus\manage\*.java" ^
    "%SRC_DIR%\com\wxcampus\shop\*.java" ^
    "%SRC_DIR%\com\wxcampus\user\*.java" ^
    "%SRC_DIR%\com\wxcampus\util\*.java" ^
    "%SRC_DIR%\com\wxcampus\wxmsg\*.java" 2>compile_errors.log

if %errorlevel% neq 0 (
    echo.
    echo [错误] 编译失败！查看 compile_errors.log 获取详细信息
    type compile_errors.log
    exit /b 1
)

echo.
echo [4/4] 复制配置文件...
if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"
copy /y "%SRC_DIR%\a_little_config.txt" "%OUT_DIR%\" >nul
copy /y "res\log4j.properties" "%OUT_DIR%\" >nul
copy /y "res\WeixinO2O.sql" "%OUT_DIR%\" >nul 2>nul

echo.
echo ========================================
echo   编译成功！
echo ========================================
echo.
echo 输出目录: %OUT_DIR%
echo.
echo 下一步：运行 start.bat 启动服务器
echo.

pause
