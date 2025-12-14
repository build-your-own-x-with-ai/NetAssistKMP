# NetAssist - 网络调试助手

[English](#english) | [中文](#中文)

---

## 中文

### 📱 简介

NetAssist 是一个跨平台的网络调试工具，支持 UDP、TCP Server 和 TCP Client 三种协议模式。使用 Kotlin Multiplatform 和 Compose Multiplatform 构建，可在 macOS、Windows、Linux、Android 和 iOS 上运行。

### ✨ 主要功能

- 🌐 **多协议支持**
  - UDP 通信
  - TCP Server（支持多客户端连接）
  - TCP Client

- 📊 **数据处理**
  - ASCII 和 HEX 两种数据模式
  - 实时数据日志显示
  - 发送/接收统计
  - 数据保存到文件

- 🎯 **用户体验**
  - 直观的用户界面
  - 实时连接状态显示
  - TCP Server 可选择特定客户端发送消息
  - 点击空白区域收起键盘
  - 清除日志按钮

- 🔧 **高级功能**
  - 自动换行
  - AT 命令自动回车
  - 文件自动解析
  - 日志格式化显示

### 📸 截图

> 注意：请运行应用并截图后放置在 `screenshots/` 目录

<!-- 
![桌面应用](screenshots/desktop-main.png)
![Android 应用](screenshots/android-main.png)
![iOS 应用](screenshots/ios-main.png)
-->

### 🚀 快速开始

#### 运行桌面应用

```bash
./gradlew :composeApp:run
```

#### 构建可执行文件

```bash
# macOS
./build-desktop.sh
# 或
./gradlew :composeApp:packageDmg

# Windows
build-desktop.bat
# 或
.\gradlew.bat :composeApp:packageMsi

# Linux
./build-desktop.sh
# 或
./gradlew :composeApp:packageDeb
```

#### 构建 Android 应用

```bash
# Debug APK
./gradlew :composeApp:assembleDebug

# 或使用脚本
./build-android.sh
```

#### 构建 iOS 应用

在 Xcode 中打开 `iosApp/iosApp.xcodeproj` 并运行。

### 📦 项目结构

```
NetAssist/
├── composeApp/          # Compose Multiplatform 应用
│   ├── src/
│   │   ├── commonMain/  # 共享 UI 代码
│   │   ├── androidMain/ # Android 特定代码
│   │   ├── iosMain/     # iOS 特定代码
│   │   └── jvmMain/     # 桌面应用代码
├── shared/              # 共享业务逻辑
│   ├── src/
│   │   ├── commonMain/  # 跨平台代码
│   │   ├── androidMain/ # Android Socket 实现
│   │   ├── iosMain/     # iOS Socket 实现
│   │   └── jvmMain/     # JVM Socket 实现
├── iosApp/              # iOS 应用入口
└── server/              # Ktor 服务器（可选）
```

### 🛠️ 技术栈

- **Kotlin Multiplatform** - 跨平台开发
- **Compose Multiplatform** - 声明式 UI
- **Kotlin Coroutines** - 异步编程
- **Kotlin Flow** - 响应式数据流
- **Material 3** - 现代化 UI 设计

### 📚 文档

- [构建说明](BUILD_INSTRUCTIONS.md) - 详细的构建指南
- [快速构建](QUICK_BUILD.md) - 快速构建命令
- [功能说明](FEATURES.md) - 功能详细说明
- [调试指南](DEBUGGING.md) - 调试和故障排除
- [图标说明](ICON_README.md) - 应用图标自定义

### 🎨 应用图标

应用包含为所有平台定制的图标：
- macOS (.icns)
- Windows (.ico)
- Linux (.png)
- Android (所有密度)
- iOS (所有尺寸)

重新生成图标：
```bash
python3 generate-all-icons.py
```

### 🤝 贡献

欢迎提交 Issue 和 Pull Request！

### 📄 许可证

[MIT License](LICENSE)

---

## English

### 📱 Introduction

NetAssist is a cross-platform network debugging tool that supports UDP, TCP Server, and TCP Client protocols. Built with Kotlin Multiplatform and Compose Multiplatform, it runs on macOS, Windows, Linux, Android, and iOS.

### ✨ Key Features

- 🌐 **Multi-Protocol Support**
  - UDP communication
  - TCP Server (supports multiple client connections)
  - TCP Client

- 📊 **Data Processing**
  - ASCII and HEX data modes
  - Real-time data logging
  - Send/Receive statistics
  - Save data to file

- 🎯 **User Experience**
  - Intuitive user interface
  - Real-time connection status
  - TCP Server can select specific client to send messages
  - Tap blank area to dismiss keyboard
  - Clear log button

- 🔧 **Advanced Features**
  - Auto line break
  - AT command auto return
  - Auto file parsing
  - Formatted log display

### 📸 Screenshots

> Note: Please run the app, take screenshots, and place them in the `screenshots/` directory

<!-- 
![Desktop App](screenshots/desktop-main.png)
![Android App](screenshots/android-main.png)
![iOS App](screenshots/ios-main.png)
-->

### 🚀 Quick Start

#### Run Desktop App

```bash
./gradlew :composeApp:run
```

#### Build Executables

```bash
# macOS
./build-desktop.sh
# or
./gradlew :composeApp:packageDmg

# Windows
build-desktop.bat
# or
.\gradlew.bat :composeApp:packageMsi

# Linux
./build-desktop.sh
# or
./gradlew :composeApp:packageDeb
```

#### Build Android App

```bash
# Debug APK
./gradlew :composeApp:assembleDebug

# or use script
./build-android.sh
```

#### Build iOS App

Open `iosApp/iosApp.xcodeproj` in Xcode and run.

### 📦 Project Structure

```
NetAssist/
├── composeApp/          # Compose Multiplatform app
│   ├── src/
│   │   ├── commonMain/  # Shared UI code
│   │   ├── androidMain/ # Android-specific code
│   │   ├── iosMain/     # iOS-specific code
│   │   └── jvmMain/     # Desktop app code
├── shared/              # Shared business logic
│   ├── src/
│   │   ├── commonMain/  # Cross-platform code
│   │   ├── androidMain/ # Android Socket implementation
│   │   ├── iosMain/     # iOS Socket implementation
│   │   └── jvmMain/     # JVM Socket implementation
├── iosApp/              # iOS app entry point
└── server/              # Ktor server (optional)
```

### 🛠️ Tech Stack

- **Kotlin Multiplatform** - Cross-platform development
- **Compose Multiplatform** - Declarative UI
- **Kotlin Coroutines** - Asynchronous programming
- **Kotlin Flow** - Reactive data streams
- **Material 3** - Modern UI design

### 📚 Documentation

- [Build Instructions](BUILD_INSTRUCTIONS.md) - Detailed build guide
- [Quick Build](QUICK_BUILD.md) - Quick build commands
- [Features](FEATURES.md) - Feature documentation
- [Debugging](DEBUGGING.md) - Debugging and troubleshooting
- [Icon Guide](ICON_README.md) - App icon customization

### 🎨 App Icons

The app includes custom icons for all platforms:
- macOS (.icns)
- Windows (.ico)
- Linux (.png)
- Android (all densities)
- iOS (all sizes)

Regenerate icons:
```bash
python3 generate-all-icons.py
```

### 🤝 Contributing

Issues and Pull Requests are welcome!

### 📄 License

[MIT License](LICENSE)

---

**Made with ❤️ using Kotlin Multiplatform**
