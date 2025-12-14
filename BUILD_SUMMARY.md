# NetAssist 构建总结

## 📋 项目信息

- **应用名称**: NetAssist
- **包名**: com.iosdevlog.netassist
- **版本**: 1.0.0
- **主类**: com.iosdevlog.netassist.MainKt

## 🎯 支持的平台

✅ **桌面应用**
- macOS (DMG)
- Windows (MSI)
- Linux (DEB)

✅ **移动应用**
- Android (APK/AAB)
- iOS (Framework)

## 🚀 快速开始

### 方式一：使用构建脚本（推荐）

#### macOS/Linux
```bash
# 桌面应用
./build-desktop.sh

# Android 应用
./build-android.sh
```

#### Windows
```cmd
# 桌面应用
build-desktop.bat

# Android 应用
build-android.bat
```

### 方式二：使用 Gradle 命令

#### 运行开发版本
```bash
./gradlew :composeApp:run
```

#### 构建当前平台的可执行文件
```bash
# macOS
./gradlew :composeApp:packageDmg

# Windows
./gradlew :composeApp:packageMsi

# Linux
./gradlew :composeApp:packageDeb
```

#### 构建 Android APK
```bash
./gradlew :composeApp:assembleDebug
```

## 📦 构建输出位置

### 桌面应用
```
composeApp/build/compose/binaries/main/
├── dmg/NetAssist-1.0.0.dmg          (macOS)
├── msi/NetAssist-1.0.0.msi          (Windows)
└── deb/netassist_1.0.0-1_amd64.deb  (Linux)
```

### Android 应用
```
composeApp/build/outputs/
├── apk/
│   ├── debug/composeApp-debug.apk
│   └── release/composeApp-release.apk
└── bundle/
    └── release/composeApp-release.aab
```

## 🛠️ 构建要求

### 必需
- ✅ Java 11 或更高版本
- ✅ Gradle 8.x（项目自带 wrapper）

### 可选
- macOS 构建：Xcode Command Line Tools
- Windows 构建：WiX Toolset (用于 MSI)
- Android 构建：Android SDK
- iOS 构建：Xcode

## 📝 构建步骤

### 1. 清理项目
```bash
./gradlew clean
```

### 2. 构建项目
```bash
./gradlew build
```

### 3. 生成可执行文件
```bash
# 根据你的平台选择
./gradlew :composeApp:packageDmg      # macOS
./gradlew :composeApp:packageMsi      # Windows
./gradlew :composeApp:packageDeb      # Linux
./gradlew :composeApp:assembleDebug   # Android
```

## 🎨 应用图标

应用图标已自动生成并配置：

- ✅ **macOS**: `composeApp/src/jvmMain/resources/icon.icns`
- ✅ **Windows**: `composeApp/src/jvmMain/resources/icon.ico`
- ✅ **Linux**: `composeApp/src/jvmMain/resources/icon.png`

### 重新生成图标

如需自定义图标，运行：
```bash
python3 create-simple-icon.py
```

详细说明请查看 [ICON_README.md](ICON_README.md)

## 🔧 修改版本信息

编辑 `composeApp/build.gradle.kts`：

```kotlin
nativeDistributions {
    packageName = "NetAssist"
    packageVersion = "1.0.0"  // 修改这里
    description = "Network Assistant"
    vendor = "iOSDevLog"
}
```

## 📚 详细文档

- [详细构建说明](BUILD_INSTRUCTIONS.md)
- [快速构建指南](QUICK_BUILD.md)
- [功能说明](FEATURES.md)
- [项目说明](README.md)

## ⚡ 常用命令速查

```bash
# 运行开发版本
./gradlew :composeApp:run

# 清理构建
./gradlew clean

# 查看所有任务
./gradlew tasks

# 构建所有模块
./gradlew build

# 运行测试
./gradlew test

# 检查依赖更新
./gradlew dependencyUpdates
```

## 🐛 故障排除

### 构建失败
1. 清理并重新构建：`./gradlew clean build`
2. 检查 Java 版本：`java -version`
3. 更新 Gradle：`./gradlew wrapper --gradle-version=8.5`

### macOS 无法打开应用
```bash
xattr -cr /Applications/NetAssist.app
```

### Windows 需要 WiX Toolset
下载安装：https://wixtoolset.org/

### Android SDK 未找到
创建 `local.properties`：
```properties
sdk.dir=/path/to/android/sdk
```

## 📞 支持

如有问题，请查看：
1. [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md) - 详细构建说明
2. [QUICK_BUILD.md](QUICK_BUILD.md) - 快速构建指南
3. GitHub Issues - 报告问题

---

**祝构建顺利！** 🎉
