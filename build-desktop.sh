#!/bin/bash

# NetAssist Desktop Build Script
# 自动检测操作系统并构建对应的桌面应用

set -e

echo "======================================"
echo "NetAssist Desktop Build Script"
echo "======================================"
echo ""

# 检测操作系统
OS="$(uname -s)"
case "${OS}" in
    Linux*)     PLATFORM=Linux;;
    Darwin*)    PLATFORM=macOS;;
    CYGWIN*)    PLATFORM=Windows;;
    MINGW*)     PLATFORM=Windows;;
    MSYS*)      PLATFORM=Windows;;
    *)          PLATFORM="UNKNOWN:${OS}"
esac

echo "检测到操作系统: ${PLATFORM}"
echo ""

# 清理之前的构建
echo "清理之前的构建..."
./gradlew clean
echo ""

# 根据平台构建
case "${PLATFORM}" in
    macOS)
        echo "构建 macOS DMG 安装包..."
        ./gradlew :composeApp:packageDmg
        echo ""
        echo "✅ 构建完成！"
        echo "输出文件: composeApp/build/compose/binaries/main/dmg/NetAssist-1.0.0.dmg"
        ;;
    Linux)
        echo "构建 Linux DEB 安装包..."
        ./gradlew :composeApp:packageDeb
        echo ""
        echo "✅ 构建完成！"
        echo "输出文件: composeApp/build/compose/binaries/main/deb/netassist_1.0.0-1_amd64.deb"
        echo ""
        echo "安装命令: sudo dpkg -i composeApp/build/compose/binaries/main/deb/netassist_1.0.0-1_amd64.deb"
        ;;
    Windows)
        echo "构建 Windows MSI 安装包..."
        ./gradlew :composeApp:packageMsi
        echo ""
        echo "✅ 构建完成！"
        echo "输出文件: composeApp/build/compose/binaries/main/msi/NetAssist-1.0.0.msi"
        ;;
    *)
        echo "❌ 不支持的操作系统: ${PLATFORM}"
        exit 1
        ;;
esac

echo ""
echo "======================================"
echo "构建成功完成！"
echo "======================================"
