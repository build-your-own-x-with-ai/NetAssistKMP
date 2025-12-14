# 截图指南

## 📸 需要的截图

### 桌面应用 (Desktop)

1. **desktop-main.png** - 主界面（UDP 模式）
   - 显示配置面板
   - 显示数据日志
   - 显示发送面板
   - 显示接收设置
   - 显示统计信息

2. **desktop-tcp-server.png** - TCP Server 模式
   - 显示监听状态
   - 显示已连接的客户端
   - 显示客户端选择下拉菜单

3. **desktop-tcp-client.png** - TCP Client 模式
   - 显示连接状态
   - 显示数据收发

4. **desktop-hex-mode.png** - HEX 模式
   - 显示 HEX 数据格式

### Android 应用

1. **android-main.png** - 主界面
2. **android-tcp-server.png** - TCP Server 模式
3. **android-portrait.png** - 竖屏模式
4. **android-landscape.png** - 横屏模式

### iOS 应用

1. **ios-main.png** - 主界面
2. **ios-tcp-server.png** - TCP Server 模式
3. **ios-portrait.png** - 竖屏模式
4. **ios-landscape.png** - 横屏模式

## 🎯 截图要求

### 分辨率

- **桌面应用**: 1280x800 或更高
- **Android**: 实际设备分辨率（推荐 1080x1920）
- **iOS**: 实际设备分辨率（推荐 iPhone 14 Pro）

### 格式

- 格式：PNG
- 压缩：适度压缩，保持清晰度
- 文件大小：< 500 KB

### 内容要求

1. **显示真实数据**
   - 使用有意义的测试数据
   - 显示实际的 IP 地址和端口
   - 显示数据收发记录

2. **界面完整**
   - 包含所有主要功能区域
   - 显示连接状态
   - 显示统计信息

3. **美观整洁**
   - 窗口大小适中
   - 没有多余的窗口或通知
   - 背景简洁

## 📝 截图步骤

### macOS

1. 运行应用
   ```bash
   ./gradlew :composeApp:run
   ```

2. 设置测试场景
   - UDP: 本地 8080 端口
   - 发送一些测试数据
   - 接收一些测试数据

3. 截图
   - 全窗口：`⌘ + Shift + 4` 然后按空格键点击窗口
   - 或使用截图工具

4. 保存到 `screenshots/` 目录

### Windows

1. 运行应用
   ```bash
   .\gradlew.bat :composeApp:run
   ```

2. 设置测试场景

3. 截图
   - `Win + Shift + S` 选择区域
   - 或使用 Snipping Tool

4. 保存到 `screenshots/` 目录

### Linux

1. 运行应用
   ```bash
   ./gradlew :composeApp:run
   ```

2. 设置测试场景

3. 截图
   - 使用 `gnome-screenshot` 或 `scrot`
   - 或按 `PrtScn` 键

4. 保存到 `screenshots/` 目录

### Android

1. 在 Android Studio 中运行应用

2. 设置测试场景

3. 截图
   - 使用 Android Studio 的截图工具
   - 或设备的截图功能（通常是电源键 + 音量减）

4. 传输到电脑并保存到 `screenshots/` 目录

### iOS

1. 在 Xcode 中运行应用

2. 设置测试场景

3. 截图
   - 模拟器：`⌘ + S`
   - 真机：侧边按钮 + 音量加

4. 保存到 `screenshots/` 目录

## 🎨 后期处理

### 推荐工具

- **macOS**: Preview, Pixelmator
- **Windows**: Paint, GIMP
- **Linux**: GIMP, Krita
- **在线**: TinyPNG (压缩)

### 处理步骤

1. **裁剪**
   - 去除多余的边缘
   - 保持 16:10 或 16:9 比例

2. **调整大小**
   - 桌面：1280x800
   - 移动：保持原始比例

3. **压缩**
   - 使用 TinyPNG 或类似工具
   - 目标：< 500 KB

4. **命名**
   - 使用描述性名称
   - 小写字母，用连字符分隔
   - 例如：`desktop-tcp-server.png`

## 📋 检查清单

在提交截图前，请确认：

- [ ] 所有必需的截图都已拍摄
- [ ] 截图清晰，分辨率足够
- [ ] 文件大小合理（< 500 KB）
- [ ] 文件名正确
- [ ] 保存在 `screenshots/` 目录
- [ ] 在 README.md 中取消注释相应的图片链接
- [ ] 测试图片链接是否正常显示

## 🔄 更新 README

拍摄截图后，在 README.md 中取消注释：

```markdown
<!-- 取消注释这些行
![桌面应用](screenshots/desktop-main.png)
![Android 应用](screenshots/android-main.png)
![iOS 应用](screenshots/ios-main.png)
-->
```

改为：

```markdown
![桌面应用](screenshots/desktop-main.png)
*主界面 - UDP 模式*

![Android 应用](screenshots/android-main.png)
*Android 应用*

![iOS 应用](screenshots/ios-main.png)
*iOS 应用*
```

## 💡 提示

1. **使用真实场景**
   - 连接到实际的服务器
   - 发送和接收真实数据
   - 显示有意义的日志

2. **保持一致性**
   - 所有截图使用相同的测试数据
   - 相同的窗口大小
   - 相同的主题设置

3. **突出特色功能**
   - TCP Server 的客户端选择
   - 数据日志的颜色区分
   - 清除日志按钮
   - 统计信息

4. **多拍几张**
   - 从不同角度展示功能
   - 选择最好的一张

---

**准备好后，运行应用并开始截图吧！** 📸
