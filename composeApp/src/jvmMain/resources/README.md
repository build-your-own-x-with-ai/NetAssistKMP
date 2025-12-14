# 应用图标

将应用图标文件放在此目录：

- **macOS**: `icon.icns` (512x512 或更高分辨率)
- **Windows**: `icon.ico` (256x256 或更高分辨率)
- **Linux**: `icon.png` (512x512 或更高分辨率)

## 创建图标

### macOS (.icns)
使用 `iconutil` 命令：
```bash
iconutil -c icns icon.iconset
```

### Windows (.ico)
使用在线工具或 ImageMagick：
```bash
convert icon.png -define icon:auto-resize=256,128,64,48,32,16 icon.ico
```

### Linux (.png)
直接使用 PNG 格式，推荐 512x512 像素。

## 临时方案

如果没有图标文件，构建过程会使用默认图标。
