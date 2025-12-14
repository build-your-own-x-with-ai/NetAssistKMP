# NetAssist 应用图标

## 📱 已生成的图标

### 桌面应用图标
- ✅ **macOS**: `composeApp/src/jvmMain/resources/icon.icns`
- ✅ **Windows**: `composeApp/src/jvmMain/resources/icon.ico`
- ✅ **Linux**: `composeApp/src/jvmMain/resources/icon.png`

### 图标设计
图标采用网络主题设计，包含：
- 渐变紫蓝色背景
- 顶部服务器/主机
- 中心路由器/集线器
- 底部两个客户端设备
- 连接线表示网络连接

## 🎨 重新生成图标

如果需要重新生成或自定义图标，有以下几种方式：

### 方式一：使用 Python 脚本（推荐）

```bash
# 使用简单的 Python 脚本（只需要 Pillow）
python3 create-simple-icon.py

# 或使用完整版本（需要 cairosvg）
pip3 install pillow cairosvg
python3 generate-icons.py
```

### 方式二：使用 Shell 脚本

```bash
# macOS/Linux
./generate-icons-simple.sh
```

### 方式三：手动创建

1. 创建或编辑 `icon-source.svg` 文件
2. 使用图像编辑软件（如 Inkscape、Figma）导出为不同尺寸的 PNG
3. 使用以下工具转换：

#### macOS (ICNS)
```bash
# 创建 iconset 目录结构
mkdir icon.iconset
# 添加各种尺寸的 PNG 文件
# icon_16x16.png, icon_32x32.png, 等等
iconutil -c icns icon.iconset -o icon.icns
```

#### Windows (ICO)
```bash
# 使用 ImageMagick
convert icon_256.png icon_128.png icon_64.png icon_32.png icon_16.png icon.ico

# 或使用在线工具
# https://convertio.co/png-ico/
```

#### Linux (PNG)
直接使用 512x512 的 PNG 文件即可。

## 📐 图标尺寸要求

### macOS (ICNS)
- 16x16, 32x32, 64x64, 128x128, 256x256, 512x512, 1024x1024
- 每个尺寸需要 @1x 和 @2x 版本

### Windows (ICO)
- 16x16, 32x32, 48x48, 64x64, 128x128, 256x256

### Linux (PNG)
- 推荐 512x512 或更高

### Android
- mdpi: 48x48
- hdpi: 72x72
- xhdpi: 96x96
- xxhdpi: 144x144
- xxxhdpi: 192x192

### iOS
- 需要在 Xcode 中配置 Assets.xcassets

## 🎨 自定义图标

### 修改颜色
编辑 `create-simple-icon.py` 中的颜色值：

```python
# 渐变背景色
r = int(99 + (139 - 99) * i / size)   # 红色分量
g = int(102 + (92 - 102) * i / size)  # 绿色分量
b = int(241 + (246 - 241) * i / size) # 蓝色分量
```

### 修改设计
编辑 `icon-source.svg` 文件，使用任何 SVG 编辑器（如 Inkscape、Figma、Adobe Illustrator）。

## 🔧 构建配置

图标已在 `composeApp/build.gradle.kts` 中配置：

```kotlin
compose.desktop {
    application {
        nativeDistributions {
            macOS {
                iconFile.set(project.file("src/jvmMain/resources/icon.icns"))
            }
            windows {
                iconFile.set(project.file("src/jvmMain/resources/icon.ico"))
            }
            linux {
                iconFile.set(project.file("src/jvmMain/resources/icon.png"))
            }
        }
    }
}
```

## 📦 构建应用

生成图标后，可以构建应用：

```bash
# macOS
./gradlew :composeApp:packageDmg

# Windows
./gradlew :composeApp:packageMsi

# Linux
./gradlew :composeApp:packageDeb
```

构建的应用将包含相应的图标。

## 🐛 故障排除

### Python 脚本失败
```bash
# 安装 Pillow
pip3 install pillow

# 如果使用 generate-icons.py
pip3 install pillow cairosvg
```

### macOS iconutil 失败
确保安装了 Xcode Command Line Tools：
```bash
xcode-select --install
```

### Windows ICO 生成失败
安装 ImageMagick：
```bash
# macOS
brew install imagemagick

# Windows
# 从 https://imagemagick.org/ 下载安装
```

## 📚 相关资源

- [Apple Human Interface Guidelines - App Icons](https://developer.apple.com/design/human-interface-guidelines/app-icons)
- [Windows App Icon Guidelines](https://docs.microsoft.com/en-us/windows/apps/design/style/iconography/app-icon-design)
- [Material Design - Product Icons](https://material.io/design/iconography/product-icons.html)

---

**提示**: 如果需要专业的图标设计，可以考虑使用 Figma、Sketch 或 Adobe Illustrator 创建，然后导出为所需格式。
