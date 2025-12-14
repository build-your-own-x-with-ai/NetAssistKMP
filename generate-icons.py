#!/usr/bin/env python3
"""
生成各平台的应用图标
需要安装: pip install pillow cairosvg
"""

import os
import sys
from pathlib import Path

try:
    from PIL import Image
    import cairosvg
except ImportError:
    print("错误: 需要安装依赖库")
    print("请运行: pip install pillow cairosvg")
    sys.exit(1)

# 配置
SVG_FILE = "icon-source.svg"
OUTPUT_DIR = "composeApp/src/jvmMain/resources"
ANDROID_RES_DIR = "composeApp/src/androidMain/res"

# 图标尺寸
SIZES = {
    'png': [16, 32, 48, 64, 128, 256, 512, 1024],
    'ico': [16, 32, 48, 64, 128, 256],
}

def ensure_dir(path):
    """确保目录存在"""
    Path(path).mkdir(parents=True, exist_ok=True)

def svg_to_png(svg_file, output_file, size):
    """将 SVG 转换为 PNG"""
    print(f"生成 {size}x{size} PNG: {output_file}")
    cairosvg.svg2png(
        url=svg_file,
        write_to=output_file,
        output_width=size,
        output_height=size
    )

def create_ico(png_files, output_file):
    """从多个 PNG 创建 ICO 文件"""
    print(f"生成 ICO: {output_file}")
    images = []
    for png_file in png_files:
        if os.path.exists(png_file):
            img = Image.open(png_file)
            images.append(img)
    
    if images:
        images[0].save(output_file, format='ICO', sizes=[(img.width, img.height) for img in images])

def create_icns(png_file, output_file):
    """创建 macOS ICNS 文件"""
    print(f"生成 ICNS: {output_file}")
    
    # 创建临时 iconset 目录
    iconset_dir = "icon.iconset"
    ensure_dir(iconset_dir)
    
    # ICNS 需要的尺寸
    icns_sizes = [
        (16, "16x16"),
        (32, "16x16@2x"),
        (32, "32x32"),
        (64, "32x32@2x"),
        (128, "128x128"),
        (256, "128x128@2x"),
        (256, "256x256"),
        (512, "256x256@2x"),
        (512, "512x512"),
        (1024, "512x512@2x"),
    ]
    
    # 生成各个尺寸
    img = Image.open(png_file)
    for size, name in icns_sizes:
        resized = img.resize((size, size), Image.Resampling.LANCZOS)
        resized.save(f"{iconset_dir}/icon_{name}.png")
    
    # 使用 iconutil 生成 icns (仅 macOS)
    if sys.platform == 'darwin':
        os.system(f"iconutil -c icns {iconset_dir} -o {output_file}")
        print(f"✅ 已生成 ICNS 文件")
    else:
        print(f"⚠️  跳过 ICNS 生成 (需要在 macOS 上运行)")
    
    # 清理临时文件
    import shutil
    if os.path.exists(iconset_dir):
        shutil.rmtree(iconset_dir)

def create_android_icons(base_png):
    """创建 Android 各种分辨率的图标"""
    print("生成 Android 图标...")
    
    android_sizes = {
        'mipmap-mdpi': 48,
        'mipmap-hdpi': 72,
        'mipmap-xhdpi': 96,
        'mipmap-xxhdpi': 144,
        'mipmap-xxxhdpi': 192,
    }
    
    img = Image.open(base_png)
    
    for folder, size in android_sizes.items():
        output_dir = os.path.join(ANDROID_RES_DIR, folder)
        ensure_dir(output_dir)
        output_file = os.path.join(output_dir, "ic_launcher.png")
        
        resized = img.resize((size, size), Image.Resampling.LANCZOS)
        resized.save(output_file)
        print(f"  生成 {folder}/ic_launcher.png ({size}x{size})")

def main():
    print("=" * 50)
    print("NetAssist 图标生成工具")
    print("=" * 50)
    print()
    
    if not os.path.exists(SVG_FILE):
        print(f"错误: 找不到 {SVG_FILE}")
        sys.exit(1)
    
    # 确保输出目录存在
    ensure_dir(OUTPUT_DIR)
    
    # 生成临时 PNG 文件
    temp_dir = "temp_icons"
    ensure_dir(temp_dir)
    
    png_files = []
    for size in SIZES['png']:
        png_file = os.path.join(temp_dir, f"icon_{size}.png")
        svg_to_png(SVG_FILE, png_file, size)
        png_files.append(png_file)
    
    print()
    print("生成桌面应用图标...")
    print("-" * 50)
    
    # 生成主 PNG (512x512)
    main_png = os.path.join(OUTPUT_DIR, "icon.png")
    svg_to_png(SVG_FILE, main_png, 512)
    
    # 生成 ICO (Windows)
    ico_file = os.path.join(OUTPUT_DIR, "icon.ico")
    ico_pngs = [os.path.join(temp_dir, f"icon_{size}.png") for size in SIZES['ico']]
    create_ico(ico_pngs, ico_file)
    
    # 生成 ICNS (macOS)
    icns_file = os.path.join(OUTPUT_DIR, "icon.icns")
    create_icns(os.path.join(temp_dir, "icon_1024.png"), icns_file)
    
    print()
    print("生成 Android 图标...")
    print("-" * 50)
    create_android_icons(main_png)
    
    # 清理临时文件
    import shutil
    if os.path.exists(temp_dir):
        shutil.rmtree(temp_dir)
    
    print()
    print("=" * 50)
    print("✅ 图标生成完成！")
    print("=" * 50)
    print()
    print("生成的文件:")
    print(f"  - {OUTPUT_DIR}/icon.png (Linux)")
    print(f"  - {OUTPUT_DIR}/icon.ico (Windows)")
    print(f"  - {OUTPUT_DIR}/icon.icns (macOS)")
    print(f"  - {ANDROID_RES_DIR}/mipmap-*/ic_launcher.png (Android)")
    print()

if __name__ == "__main__":
    main()
