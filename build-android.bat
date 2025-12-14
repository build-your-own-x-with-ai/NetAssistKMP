@echo off
REM NetAssist Android Build Script for Windows
REM 构建 Android APK

echo ======================================
echo NetAssist Android Build Script
echo ======================================
echo.

echo 请选择构建类型：
echo 1) Debug APK (用于测试)
echo 2) Release APK (用于发布，需要签名)
echo 3) Release AAB (用于 Google Play)
echo.
set /p choice="请输入选项 (1-3): "

if "%choice%"=="1" (
    echo.
    echo 构建 Debug APK...
    call gradlew.bat :composeApp:assembleDebug
    echo.
    echo ✅ 构建完成！
    echo 输出文件: composeApp\build\outputs\apk\debug\composeApp-debug.apk
    echo.
    echo 安装到设备: adb install composeApp\build\outputs\apk\debug\composeApp-debug.apk
) else if "%choice%"=="2" (
    echo.
    echo 构建 Release APK...
    echo ⚠️  注意：Release APK 需要签名才能安装
    call gradlew.bat :composeApp:assembleRelease
    echo.
    echo ✅ 构建完成！
    echo 输出文件: composeApp\build\outputs\apk\release\composeApp-release.apk
) else if "%choice%"=="3" (
    echo.
    echo 构建 Release AAB...
    echo ⚠️  注意：AAB 文件用于上传到 Google Play Console
    call gradlew.bat :composeApp:bundleRelease
    echo.
    echo ✅ 构建完成！
    echo 输出文件: composeApp\build\outputs\bundle\release\composeApp-release.aab
) else (
    echo ❌ 无效的选项
    exit /b 1
)

echo.
echo ======================================
echo 构建成功完成！
echo ====================================== 
pause
