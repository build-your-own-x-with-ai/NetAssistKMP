@echo off
REM NetAssist Desktop Build Script for Windows
REM 构建 Windows MSI 安装包

echo ======================================
echo NetAssist Desktop Build Script
echo ======================================
echo.

echo 检测到操作系统: Windows
echo.

echo 清理之前的构建...
call gradlew.bat clean
echo.

echo 构建 Windows MSI 安装包...
call gradlew.bat :composeApp:packageMsi
echo.

if %ERRORLEVEL% EQU 0 (
    echo ✅ 构建完成！
    echo 输出文件: composeApp\build\compose\binaries\main\msi\NetAssist-1.0.0.msi
) else (
    echo ❌ 构建失败！
    exit /b %ERRORLEVEL%
)

echo.
echo ======================================
echo 构建成功完成！
echo ======================================
pause
