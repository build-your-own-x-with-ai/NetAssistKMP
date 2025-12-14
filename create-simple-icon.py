#!/usr/bin/env python3
"""
创建简单的 NetAssist 图标
只需要 PIL (Pillow)
"""

import sys
import os
from pathlib import Path

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    print("错误: 需要安装 Pillow")
    print("请运行: pip3 install pillow")
    sys.exit(1)

OUTPUT_DIR = "composeApp/src/jvmMain/resources"

def create_icon(size=512):
    """创建网络图标"""
    # 创建图像
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # 渐变背景色
    for i in range(size):
        # 从紫色到蓝色的渐变
        r = int(99 + (139 - 99) * i / size)
        g = int(102 + (92 - 102) * i / size)
        b = int(241 + (246 - 241) * i / size)
        draw.rectangle([(0, i), (size, i+1)], fill=(r, g, b, 255))
    
    # 圆角矩形遮罩
    mask = Image.new('L', (size, size), 0)
    mask_draw = ImageDraw.Draw(mask)
    corner_radius = size // 5
    mask_draw.rounded_rectangle([(0, 0), (size, size)], corner_radius, fill=255)
    
    # 应用遮罩
    img.putalpha(mask)
    
    # 绘制网络图标
    center_x, center_y = size // 2, size // 2
    
    # 线条宽度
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
    
    # 中心路由器/集线器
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
    # 顶部到中心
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
    # 客户端指示灯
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
    # 客户端指示灯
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

def main():
    print("=" * 50)
    print("NetAssist 图标生成工具")
    print("=" * 50)
    print()
    
    # 确保输出目录存在
    Path(OUTPUT_DIR).mkdir(parents=True, exist_ok=True)
    
    # 生成不同尺寸的图标
    sizes = {
        'icon_1024.png': 1024,
        'icon_512.png': 512,
        'icon_256.png': 256,
        'icon_128.png': 128,
        'icon_64.png': 64,
        'icon_32.png': 32,
        'icon_16.png': 16,
    }
    
    temp_dir = "temp_icons"
    Path(temp_dir).mkdir(exist_ok=True)
    
    print("生成 PNG 图标...")
    for filename, size in sizes.items():
        img = create_icon(size)
        filepath = os.path.join(temp_dir, filename)
        img.save(filepath, 'PNG')
        print(f"  ✓ {filename} ({size}x{size})")
    
    # 主图标 (512x512)
    main_icon = create_icon(512)
    main_icon.save(os.path.join(OUTPUT_DIR, 'icon.png'), 'PNG')
    print(f"\n✓ 已生成 {OUTPUT_DIR}/icon.png")
    
    # 生成 ICO (Windows)
    print("\n生成 Windows ICO...")
    ico_sizes = [(256, 256), (128, 128), (64, 64), (32, 32), (16, 16)]
    ico_images = []
    for width, height in ico_sizes:
        img = create_icon(width)
        ico_images.append(img)
    
    ico_path = os.path.join(OUTPUT_DIR, 'icon.ico')
    ico_images[0].save(ico_path, format='ICO', sizes=ico_sizes)
    print(f"  ✓ {ico_path}")
    
    # 生成 ICNS (macOS) - 需要在 macOS 上运行
    if sys.platform == 'darwin':
        print("\n生成 macOS ICNS...")
        iconset_dir = "icon.iconset"
        Path(iconset_dir).mkdir(exist_ok=True)
        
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
        
        for size, name in icns_sizes:
            img = create_icon(size)
            img.save(f"{iconset_dir}/icon_{name}.png", 'PNG')
        
        # 使用 iconutil 生成 icns
        icns_path = os.path.join(OUTPUT_DIR, 'icon.icns')
        os.system(f"iconutil -c icns {iconset_dir} -o {icns_path}")
        print(f"  ✓ {icns_path}")
        
        # 清理
        import shutil
        shutil.rmtree(iconset_dir)
    else:
        print("\n⚠️  跳过 ICNS 生成 (需要在 macOS 上运行)")
    
    # 清理临时文件
    import shutil
    if os.path.exists(temp_dir):
        shutil.rmtree(temp_dir)
    
    print("\n" + "=" * 50)
    print("✅ 图标生成完成！")
    print("=" * 50)
    print("\n生成的文件:")
    print(f"  - {OUTPUT_DIR}/icon.png (Linux)")
    print(f"  - {OUTPUT_DIR}/icon.ico (Windows)")
    if sys.platform == 'darwin':
        print(f"  - {OUTPUT_DIR}/icon.icns (macOS)")
    print()

if __name__ == "__main__":
    main()
