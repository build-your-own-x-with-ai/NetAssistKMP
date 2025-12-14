#!/usr/bin/env python3
"""
为所有平台生成 NetAssist 图标
- Desktop (macOS, Windows, Linux)
- Android (所有分辨率)
- iOS (所有尺寸)
"""

import sys
import os
import json
from pathlib import Path

try:
    from PIL import Image, ImageDraw
except ImportError:
    print("错误: 需要安装 Pillow")
    print("请运行: pip3 install pillow")
    sys.exit(1)

# 输出目录
DESKTOP_DIR = "composeApp/src/jvmMain/resources"
ANDROID_RES_DIR = "composeApp/src/androidMain/res"
IOS_ASSETS_DIR = "iosApp/iosApp/Assets.xcassets/AppIcon.appiconset"

def create_icon(size=512):
    """创建网络图标"""
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # 渐变背景
    for i in range(size):
        r = int(99 + (139 - 99) * i / size)
        g = int(102 + (92 - 102) * i / size)
        b = int(241 + (246 - 241) * i / size)
        draw.rectangle([(0, i), (size, i+1)], fill=(r, g, b, 255))
    
    # 圆角矩形遮罩
    mask = Image.new('L', (size, size), 0)
    mask_draw = ImageDraw.Draw(mask)
    corner_radius = size // 5
    mask_draw.rounded_rectangle([(0, 0), (size, size)], corner_radius, fill=255)
    img.putalpha(mask)
    
    # 绘制网络图标
    center_x, center_y = size // 2, size // 2
    line_width = max(4, size // 80)
    node_size = size // 10
    
    # 顶部服务器
    top_y = center_y - size // 3
    server_width = size // 3
    server_height = size // 5
    draw.rounded_rectangle(
        [(center_x - server_width//2, top_y - server_height//2),
         (center_x + server_width//2, top_y + server_height//2)],
        radius=size//50,
        fill=(255, 255, 255, 255),
        outline=(255, 255, 255, 255),
        width=line_width//2
    )
    
    # 服务器指示灯
    led_y = top_y - server_height//4
    for i, x_offset in enumerate([-server_width//4, 0, server_width//4]):
        color = (99, 102, 241, 255) if i % 2 == 0 else (139, 92, 246, 255)
        draw.ellipse(
            [(center_x + x_offset - node_size//3, led_y - node_size//3),
             (center_x + x_offset + node_size//3, led_y + node_size//3)],
            fill=color
        )
    
    # 中心路由器
    draw.ellipse(
        [(center_x - node_size, center_y - node_size),
         (center_x + node_size, center_y + node_size)],
        fill=(255, 255, 255, 255),
        outline=(99, 102, 241, 255),
        width=line_width
    )
    draw.ellipse(
        [(center_x - node_size//2, center_y - node_size//2),
         (center_x + node_size//2, center_y + node_size//2)],
        fill=(99, 102, 241, 255)
    )
    
    # 连接线
    draw.line([(center_x, top_y + server_height//2), (center_x, center_y - node_size)],
              fill=(255, 255, 255, 255), width=line_width)
    
    # 底部客户端
    bottom_y = center_y + size // 3
    client_width = size // 5
    client_height = size // 7
    
    # 左侧客户端
    left_x = center_x - size // 4
    draw.rounded_rectangle(
        [(left_x - client_width//2, bottom_y - client_height//2),
         (left_x + client_width//2, bottom_y + client_height//2)],
        radius=size//60,
        fill=(255, 255, 255, 255),
        outline=(255, 255, 255, 255),
        width=line_width//2
    )
    for i, x_offset in enumerate([-client_width//4, client_width//4]):
        color = (99, 102, 241, 255) if i % 2 == 0 else (139, 92, 246, 255)
        draw.ellipse(
            [(left_x + x_offset - node_size//4, bottom_y - client_height//4 - node_size//4),
             (left_x + x_offset + node_size//4, bottom_y - client_height//4 + node_size//4)],
            fill=color
        )
    
    # 右侧客户端
    right_x = center_x + size // 4
    draw.rounded_rectangle(
        [(right_x - client_width//2, bottom_y - client_height//2),
         (right_x + client_width//2, bottom_y + client_height//2)],
        radius=size//60,
        fill=(255, 255, 255, 255),
        outline=(255, 255, 255, 255),
        width=line_width//2
    )
    for i, x_offset in enumerate([-client_width//4, client_width//4]):
        color = (99, 102, 241, 255) if i % 2 == 0 else (139, 92, 246, 255)
        draw.ellipse(
            [(right_x + x_offset - node_size//4, bottom_y - client_height//4 - node_size//4),
             (right_x + x_offset + node_size//4, bottom_y - client_height//4 + node_size//4)],
            fill=color
        )
    
    # 连接线到客户端
    draw.line([(center_x, center_y + node_size), (left_x, bottom_y - client_height//2)],
              fill=(255, 255, 255, 255), width=line_width)
    draw.line([(center_x, center_y + node_size), (right_x, bottom_y - client_height//2)],
              fill=(255, 255, 255, 255), width=line_width)
    
    return img

def generate_desktop_icons():
    """生成桌面应用图标"""
    print("\n📱 生成桌面应用图标...")
    print("-" * 50)
    
    Path(DESKTOP_DIR).mkdir(parents=True, exist_ok=True)
    
    # PNG (Linux)
    img = create_icon(512)
    png_path = os.path.join(DESKTOP_DIR, 'icon.png')
    img.save(png_path, 'PNG')
    print(f"✓ {png_path}")
    
    # ICO (Windows)
    ico_sizes = [(256, 256), (128, 128), (64, 64), (32, 32), (16, 16)]
    ico_images = [create_icon(w) for w, h in ico_sizes]
    ico_path = os.path.join(DESKTOP_DIR, 'icon.ico')
    ico_images[0].save(ico_path, format='ICO', sizes=ico_sizes)
    print(f"✓ {ico_path}")
    
    # ICNS (macOS)
    if sys.platform == 'darwin':
        iconset_dir = "icon.iconset"
        Path(iconset_dir).mkdir(exist_ok=True)
        
        icns_sizes = [
            (16, "16x16"), (32, "16x16@2x"), (32, "32x32"), (64, "32x32@2x"),
            (128, "128x128"), (256, "128x128@2x"), (256, "256x256"),
            (512, "256x256@2x"), (512, "512x512"), (1024, "512x512@2x"),
        ]
        
        for size, name in icns_sizes:
            img = create_icon(size)
            img.save(f"{iconset_dir}/icon_{name}.png", 'PNG')
        
        icns_path = os.path.join(DESKTOP_DIR, 'icon.icns')
        os.system(f"iconutil -c icns {iconset_dir} -o {icns_path}")
        print(f"✓ {icns_path}")
        
        import shutil
        shutil.rmtree(iconset_dir)

def generate_android_icons():
    """生成 Android 图标"""
    print("\n🤖 生成 Android 图标...")
    print("-" * 50)
    
    android_sizes = {
        'mipmap-mdpi': 48,
        'mipmap-hdpi': 72,
        'mipmap-xhdpi': 96,
        'mipmap-xxhdpi': 144,
        'mipmap-xxxhdpi': 192,
    }
    
    for folder, size in android_sizes.items():
        output_dir = os.path.join(ANDROID_RES_DIR, folder)
        Path(output_dir).mkdir(parents=True, exist_ok=True)
        
        # ic_launcher.png
        img = create_icon(size)
        output_file = os.path.join(output_dir, "ic_launcher.png")
        img.save(output_file, 'PNG')
        print(f"✓ {folder}/ic_launcher.png ({size}x{size})")

def generate_ios_icons():
    """生成 iOS 图标"""
    print("\n🍎 生成 iOS 图标...")
    print("-" * 50)
    
    Path(IOS_ASSETS_DIR).mkdir(parents=True, exist_ok=True)
    
    # iOS 需要的尺寸
    ios_sizes = [
        (20, "20x20", "iphone", "2x,3x"),
        (29, "29x29", "iphone", "2x,3x"),
        (40, "40x40", "iphone", "2x,3x"),
        (60, "60x60", "iphone", "2x,3x"),
        (20, "20x20", "ipad", "1x,2x"),
        (29, "29x29", "ipad", "1x,2x"),
        (40, "40x40", "ipad", "1x,2x"),
        (76, "76x76", "ipad", "1x,2x"),
        (83.5, "83.5x83.5", "ipad", "2x"),
        (1024, "1024x1024", "ios-marketing", "1x"),
    ]
    
    contents = {
        "images": [],
        "info": {
            "author": "xcode",
            "version": 1
        }
    }
    
    generated_files = set()
    
    for base_size, size_str, idiom, scales in ios_sizes:
        for scale in scales.split(','):
            scale_multiplier = float(scale.replace('x', ''))
            actual_size = int(base_size * scale_multiplier)
            
            filename = f"icon-{size_str}@{scale}.png"
            
            # 避免重复生成相同尺寸的文件
            if (actual_size, filename) not in generated_files:
                img = create_icon(actual_size)
                filepath = os.path.join(IOS_ASSETS_DIR, filename)
                img.save(filepath, 'PNG')
                print(f"✓ {filename} ({actual_size}x{actual_size})")
                generated_files.add((actual_size, filename))
            
            contents["images"].append({
                "filename": filename,
                "idiom": idiom,
                "scale": scale,
                "size": size_str
            })
    
    # 写入 Contents.json
    contents_path = os.path.join(IOS_ASSETS_DIR, "Contents.json")
    with open(contents_path, 'w') as f:
        json.dump(contents, f, indent=2)
    print(f"✓ Contents.json")

def main():
    print("=" * 50)
    print("NetAssist 全平台图标生成工具")
    print("=" * 50)
    
    generate_desktop_icons()
    generate_android_icons()
    generate_ios_icons()
    
    print("\n" + "=" * 50)
    print("✅ 所有图标生成完成！")
    print("=" * 50)
    print("\n生成的图标:")
    print(f"  📱 Desktop: {DESKTOP_DIR}/")
    print(f"  🤖 Android: {ANDROID_RES_DIR}/mipmap-*/")
    print(f"  🍎 iOS: {IOS_ASSETS_DIR}/")
    print()

if __name__ == "__main__":
    main()
