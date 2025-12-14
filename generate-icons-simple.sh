#!/bin/bash

# NetAssist 图标生成脚本（简化版）
# 使用 macOS 自带的 sips 工具

set -e

echo "======================================"
echo "NetAssist 图标生成工具"
echo "======================================"
echo ""

SVG_FILE="icon-source.svg"
OUTPUT_DIR="composeApp/src/jvmMain/resources"
TEMP_DIR="temp_icons"

# 检查 SVG 文件
if [ ! -f "$SVG_FILE" ]; then
    echo "错误: 找不到 $SVG_FILE"
    exit 1
fi

# 创建输出目录
mkdir -p "$OUTPUT_DIR"
mkdir -p "$TEMP_DIR"

echo "步骤 1: 转换 SVG 到 PNG..."

# 检查是否有 rsvg-convert (需要安装 librsvg)
if command -v rsvg-convert &> /dev/null; then
    echo "使用 rsvg-convert 转换..."
    rsvg-convert -w 1024 -h 1024 "$SVG_FILE" -o "$TEMP_DIR/icon_1024.png"
    rsvg-convert -w 512 -h 512 "$SVG_FILE" -o "$TEMP_DIR/icon_512.png"
    rsvg-convert -w 256 -h 256 "$SVG_FILE" -o "$TEMP_DIR/icon_256.png"
    rsvg-convert -w 128 -h 128 "$SVG_FILE" -o "$TEMP_DIR/icon_128.png"
    rsvg-convert -w 64 -h 64 "$SVG_FILE" -o "$TEMP_DIR/icon_64.png"
    rsvg-convert -w 32 -h 32 "$SVG_FILE" -o "$TEMP_DIR/icon_32.png"
    rsvg-convert -w 16 -h 16 "$SVG_FILE" -o "$TEMP_DIR/icon_16.png"
elif command -v qlmanage &> /dev/null; then
    echo "使用 qlmanage 转换..."
    # macOS 自带工具，但质量较低
    qlmanage -t -s 1024 -o "$TEMP_DIR" "$SVG_FILE" 2>/dev/null
    mv "$TEMP_DIR/${SVG_FILE}.png" "$TEMP_DIR/icon_1024.png" 2>/dev/null || true
else
    echo "警告: 未找到 SVG 转换工具"
    echo "请安装 librsvg: brew install librsvg"
    echo ""
    echo "或者手动提供 PNG 文件:"
    echo "  - 将 1024x1024 的 PNG 保存为 $TEMP_DIR/icon_1024.png"
    exit 1
fi

echo ""
echo "步骤 2: 生成各平台图标..."

# 生成 PNG (Linux)
echo "生成 icon.png (Linux)..."
cp "$TEMP_DIR/icon_512.png" "$OUTPUT_DIR/icon.png"

# 生成 ICNS (macOS)
if [ "$(uname)" = "Darwin" ]; then
    echo "生成 icon.icns (macOS)..."
    
    # 创建 iconset
    ICONSET="$TEMP_DIR/icon.iconset"
    mkdir -p "$ICONSET"
    
    # 使用 sips 调整大小
    sips -z 16 16 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_16x16.png" >/dev/null 2>&1
    sips -z 32 32 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_16x16@2x.png" >/dev/null 2>&1
    sips -z 32 32 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_32x32.png" >/dev/null 2>&1
    sips -z 64 64 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_32x32@2x.png" >/dev/null 2>&1
    sips -z 128 128 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_128x128.png" >/dev/null 2>&1
    sips -z 256 256 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_128x128@2x.png" >/dev/null 2>&1
    sips -z 256 256 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_256x256.png" >/dev/null 2>&1
    sips -z 512 512 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_256x256@2x.png" >/dev/null 2>&1
    sips -z 512 512 "$TEMP_DIR/icon_1024.png" --out "$ICONSET/icon_512x512.png" >/dev/null 2>&1
    cp "$TEMP_DIR/icon_1024.png" "$ICONSET/icon_512x512@2x.png"
    
    # 生成 icns
    iconutil -c icns "$ICONSET" -o "$OUTPUT_DIR/icon.icns"
    echo "✅ 已生成 icon.icns"
else
    echo "⚠️  跳过 ICNS 生成 (需要在 macOS 上运行)"
fi

# 生成 ICO (Windows)
echo "生成 icon.ico (Windows)..."
if command -v convert &> /dev/null; then
    # 使用 ImageMagick
    convert "$TEMP_DIR/icon_256.png" "$TEMP_DIR/icon_128.png" "$TEMP_DIR/icon_64.png" "$TEMP_DIR/icon_32.png" "$TEMP_DIR/icon_16.png" "$OUTPUT_DIR/icon.ico"
    echo "✅ 已生成 icon.ico"
else
    echo "⚠️  跳过 ICO 生成 (需要安装 ImageMagick: brew install imagemagick)"
    echo "    可以使用在线工具转换: https://convertio.co/png-ico/"
fi

# 清理临时文件
rm -rf "$TEMP_DIR"

echo ""
echo "======================================"
echo "✅ 图标生成完成！"
echo "======================================"
echo ""
echo "生成的文件:"
echo "  - $OUTPUT_DIR/icon.png (Linux)"
echo "  - $OUTPUT_DIR/icon.ico (Windows)"
echo "  - $OUTPUT_DIR/icon.icns (macOS)"
echo ""
