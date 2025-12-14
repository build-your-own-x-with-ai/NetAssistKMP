#!/bin/bash

# NetAssist Android Build Script
# 构建 Android APK

set -e

echo "======================================"
echo "NetAssist Android Build Script"
echo "======================================"
echo ""

# 选择构建类型
echo "请选择构建类型："
echo "1) Debug APK (用于测试)"
echo "2) Release APK (用于发布，需要签名)"
echo "3) Release AAB (用于 Google Play)"
echo ""
read -p "请输入选项 (1-3): " choice

case $choice in
    1)
        echo ""
        echo "构建 Debug APK..."
        ./gradlew :composeApp:assembleDebug
        echo ""
        echo "✅ 构建完成！"
        echo "输出文件: composeApp/build/outputs/apk/debug/composeApp-debug.apk"
        echo ""
        echo "安装到设备: adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk"
        ;;
    2)
        echo ""
        echo "构建 Release APK..."
        echo "⚠️  注意：Release APK 需要签名才能安装"
        ./gradlew :composeApp:assembleRelease
        echo ""
        echo "✅ 构建完成！"
        echo "输出文件: composeApp/build/outputs/apk/release/composeApp-release.apk"
        ;;
    3)
        echo ""
        echo "构建 Release AAB..."
        echo "⚠️  注意：AAB 文件用于上传到 Google Play Console"
        ./gradlew :composeApp:bundleRelease
        echo ""
        echo "✅ 构建完成！"
        echo "输出文件: composeApp/build/outputs/bundle/release/composeApp-release.aab"
        ;;
    *)
        echo "❌ 无效的选项"
        exit 1
        ;;
esac

echo ""
echo "======================================"
echo "构建成功完成！"
echo "======================================"
