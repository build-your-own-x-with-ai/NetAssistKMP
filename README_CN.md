# NetAssist - 网络调试助手

一个功能强大的跨平台网络调试工具

## 📱 简介

NetAssist 是一个专业的网络调试助手，支持 UDP、TCP Server 和 TCP Client 三种协议模式。采用 Kotlin Multiplatform 和 Compose Multiplatform 技术构建，实现了真正的跨平台：一套代码，多端运行。

### 支持平台

- 🖥️ **桌面应用**: macOS, Windows, Linux
- 📱 **移动应用**: Android, iOS

## ✨ 主要功能

### 网络协议

- **UDP 通信**
  - 发送和接收 UDP 数据包
  - 指定远程地址和端口
  - 实时数据显示

- **TCP Server**
  - 监听指定端口
  - 支持多客户端同时连接
  - 可选择特定客户端发送消息
  - 或向所有客户端广播

- **TCP Client**
  - 连接到远程服务器
  - 双向数据传输
  - 自动重连（可选）

### 数据处理

- **数据模式**
  - ASCII 模式：文本数据
  - HEX 模式：十六进制数据
  - 发送和接收可独立设置

- **数据显示**
  - 实时日志显示
  - 颜色区分发送/接收/系统消息
  - 显示源地址和端口
  - 支持清除日志

- **数据统计**
  - 发送字节数
  - 接收字节数
  - 可重置统计

### 高级功能

- **接收设置**
  - 自动换行
  - 保存到文件
  - 日志格式化显示

- **发送设置**
  - AT 命令自动添加回车换行
  - 文件内容自动解析

- **用户体验**
  - 点击空白区域收起键盘
  - 实时连接状态显示
  - 直观的操作界面

## 📸 应用截图

### 桌面应用

![macOS](screenshots/macOS.png)

### 移动应用

![iOS](screenshots/iOS.png)


> 💡 提示：运行应用后截图，将图片放在 `screenshots/` 目录

## 🚀 快速开始

### 前置要求

- Java 11 或更高版本
- 对于 Android：Android SDK
- 对于 iOS：Xcode 和 macOS
- 对于图标生成：Python 3 和 Pillow

### 运行开发版本

#### 桌面应用

```bash
./gradlew :composeApp:run
```

#### Android 应用

```bash
# 安装到连接的设备
./gradlew :composeApp:installDebug

# 或在 Android Studio 中运行
```

#### iOS 应用

```bash
# 在 Xcode 中打开项目
open iosApp/iosApp.xcodeproj

# 然后在 Xcode 中运行
```

### 构建发布版本

#### 使用构建脚本（推荐）

```bash
# macOS/Linux
./build-desktop.sh      # 桌面应用
./build-android.sh      # Android 应用

# Windows
build-desktop.bat       # 桌面应用
build-android.bat       # Android 应用
```

#### 使用 Gradle 命令

```bash
# macOS DMG
./gradlew :composeApp:packageDmg

# Windows MSI
./gradlew :composeApp:packageMsi

# Linux DEB
./gradlew :composeApp:packageDeb

# Android APK
./gradlew :composeApp:assembleRelease
```

### 输出文件位置

```
composeApp/build/
├── compose/binaries/main/
│   ├── dmg/NetAssist-1.0.0.dmg          # macOS
│   ├── msi/NetAssist-1.0.0.msi          # Windows
│   └── deb/netassist_1.0.0-1_amd64.deb  # Linux
└── outputs/apk/
    └── release/composeApp-release.apk    # Android
```

## 📖 使用说明

### UDP 模式

1. 选择 "UDP" 标签
2. 设置本地地址和端口（例如：0.0.0.0:8080）
3. 点击 "Start" 开始监听
4. 在发送面板设置远程地址和端口
5. 输入数据并点击 "Send"

### TCP Server 模式

1. 选择 "TCP Server" 标签
2. 设置监听地址和端口（例如：0.0.0.0:8080）
3. 点击 "Start" 开始监听
4. 等待客户端连接
5. 选择目标客户端（或"All Clients"）
6. 输入数据并点击 "Send"

### TCP Client 模式

1. 选择 "TCP Client" 标签
2. 设置服务器地址和端口（例如：127.0.0.1:8080）
3. 点击 "Start" 连接服务器
4. 输入数据并点击 "Send"

## 🏗️ 项目架构

### 目录结构

```
NetAssist/
├── composeApp/              # Compose Multiplatform 应用
│   ├── src/
│   │   ├── commonMain/      # 共享 UI 代码
│   │   │   └── kotlin/
│   │   │       └── ui/      # UI 组件
│   │   ├── androidMain/     # Android 特定代码
│   │   ├── iosMain/         # iOS 特定代码
│   │   └── jvmMain/         # 桌面应用代码
│   └── build.gradle.kts
├── shared/                  # 共享业务逻辑
│   ├── src/
│   │   ├── commonMain/      # 跨平台代码
│   │   │   └── kotlin/
│   │   │       ├── model/   # 数据模型
│   │   │       ├── service/ # 网络服务
│   │   │       ├── manager/ # 管理器
│   │   │       └── util/    # 工具类
│   │   ├── androidMain/     # Android Socket 实现
│   │   ├── iosMain/         # iOS Socket 实现
│   │   └── jvmMain/         # JVM Socket 实现
│   └── build.gradle.kts
├── iosApp/                  # iOS 应用入口
│   └── iosApp.xcodeproj
├── screenshots/             # 应用截图
├── build-desktop.sh         # 桌面构建脚本
├── build-android.sh         # Android 构建脚本
└── generate-all-icons.py    # 图标生成脚本
```

### 核心组件

- **UI 层** (`composeApp/src/commonMain/kotlin/ui/`)
  - `NetworkAssistantScreen.kt` - 主界面
  - `ConfigurationPanel.kt` - 配置面板
  - `SendPanel.kt` - 发送面板
  - `DataLogView.kt` - 日志视图
  - `ReceiveSettingsPanel.kt` - 接收设置

- **业务逻辑层** (`shared/src/commonMain/kotlin/`)
  - `NetworkAssistantViewModel.kt` - 视图模型
  - `UdpService.kt` - UDP 服务
  - `TcpServerService.kt` - TCP Server 服务
  - `TcpClientService.kt` - TCP Client 服务

- **平台实现层** (`shared/src/{platform}Main/kotlin/socket/`)
  - `UdpSocket.{platform}.kt` - UDP Socket 实现
  - `TcpClientSocket.{platform}.kt` - TCP Client Socket 实现
  - `TcpServerSocket.{platform}.kt` - TCP Server Socket 实现

## 🛠️ 技术栈

- **Kotlin Multiplatform** - 跨平台开发框架
- **Compose Multiplatform** - 声明式 UI 框架
- **Kotlin Coroutines** - 异步编程
- **Kotlin Flow** - 响应式数据流
- **Material 3** - Material Design 3 设计系统
- **Gradle** - 构建工具

## 🎨 应用图标

应用包含为所有平台定制的精美图标：

- **桌面应用**
  - macOS: icon.icns (70 KB)
  - Windows: icon.ico (15 KB)
  - Linux: icon.png (5.5 KB)

- **Android**: 5 种密度 (mdpi 到 xxxhdpi)
- **iOS**: 15 种尺寸 (20x20 到 1024x1024)

### 重新生成图标

```bash
# 生成所有平台图标
python3 generate-all-icons.py

# 或使用简化版本
python3 create-simple-icon.py
```

详细说明请查看 [ICON_README.md](ICON_README.md)

## 📚 文档

- [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md) - 详细构建说明
- [BUILD_SUMMARY.md](BUILD_SUMMARY.md) - 构建总结
- [QUICK_BUILD.md](QUICK_BUILD.md) - 快速构建指南
- [QUICK_REFERENCE.md](QUICK_REFERENCE.md) - 命令速查
- [FEATURES.md](FEATURES.md) - 功能详细说明
- [DEBUGGING.md](DEBUGGING.md) - 调试指南
- [ICON_README.md](ICON_README.md) - 图标自定义指南
- [TCP_CONNECTION_TROUBLESHOOTING.md](TCP_CONNECTION_TROUBLESHOOTING.md) - TCP 连接故障排除
- [ANDROID_PERMISSIONS.md](ANDROID_PERMISSIONS.md) - Android 权限说明

## 🧪 测试工具

- `test-tcp-server.py` - 简单的 TCP 测试服务器，用于测试 Android 客户端连接

## 🐛 故障排除

### 常见问题

1. **构建失败**
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

2. **Android 网络权限错误** ⚠️
   ```
   Error: socket failed: EPERM (Operation not permitted)
   ```
   - **原因**: 缺少网络权限
   - **解决**: 已在 AndroidManifest.xml 中添加必要权限
   - **详见**: [ANDROID_PERMISSIONS.md](ANDROID_PERMISSIONS.md)
   - **重新安装**:
     ```bash
     ./gradlew :composeApp:installDebug
     ```

3. **Android TCP 连接失败** ⚠️
   ```
   Error: connect failed: ECONNREFUSED (Connection refused)
   ```
   - **原因**: 服务器未运行或无法访问
   - **快速测试**: 使用测试服务器
     ```bash
     python3 test-tcp-server.py
     ```
   - **详见**: [TCP_CONNECTION_TROUBLESHOOTING.md](TCP_CONNECTION_TROUBLESHOOTING.md)
   - **注意**: 
     - Android 设备和服务器必须在同一 WiFi 网络
     - 使用实际 IP 地址（如 192.168.1.100），不要使用 127.0.0.1

4. **Stop 按钮无响应**
   - 已修复：添加了超时机制和改进的关闭逻辑
   - 最多 1 秒内关闭连接

5. **iOS 调试器警告**
   - 这是正常的，不影响应用运行
   - 详见 [DEBUGGING.md](DEBUGGING.md)

6. **端口被占用**
   - 更换端口号
   - 或停止占用端口的程序

### 获取帮助

- 查看 [DEBUGGING.md](DEBUGGING.md) 调试指南
- 查看应用内的日志信息
- 提交 Issue 到 GitHub

## 🤝 贡献

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 👨‍💻 作者

iOSDevLog

## 🙏 致谢

- Kotlin Multiplatform 团队
- Compose Multiplatform 团队
- 所有贡献者

---

**使用 ❤️ 和 Kotlin Multiplatform 构建**
