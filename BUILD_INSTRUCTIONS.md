# NetAssist 构建说明

## 支持的平台

- **桌面应用**：macOS、Windows、Linux
- **移动应用**：Android、iOS

---

## 桌面应用构建

### 1. 运行桌面应用（开发模式）

```bash
./gradlew :composeApp:run
```

### 2. 生成可执行文件

#### macOS (DMG 安装包)
```bash
./gradlew :composeApp:packageDmg
```
生成的文件位置：`composeApp/build/compose/binaries/main/dmg/NetAssist-1.0.0.dmg`

#### Windows (MSI 安装包)
```bash
./gradlew :composeApp:packageMsi
```
生成的文件位置：`composeApp/build/compose/binaries/main/msi/NetAssist-1.0.0.msi`

#### Linux (DEB 安装包)
```bash
./gradlew :composeApp:packageDeb
```
生成的文件位置：`composeApp/build/compose/binaries/main/deb/netassist_1.0.0-1_amd64.deb`

### 3. 生成所有平台的可执行文件

```bash
./gradlew :composeApp:packageDistributionForCurrentOS
```

---

## Android 应用构建

### 1. 运行 Android 应用（开发模式）

使用 Android Studio 打开项目，选择 Android 配置运行。

或使用命令行：
```bash
./gradlew :composeApp:installDebug
```

### 2. 生成 APK

#### Debug APK
```bash
./gradlew :composeApp:assembleDebug
```
生成的文件位置：`composeApp/build/outputs/apk/debug/composeApp-debug.apk`

#### Release APK（需要签名）
```bash
./gradlew :composeApp:assembleRelease
```
生成的文件位置：`composeApp/build/outputs/apk/release/composeApp-release.apk`

### 3. 生成 AAB（Google Play 发布格式）

```bash
./gradlew :composeApp:bundleRelease
```
生成的文件位置：`composeApp/build/outputs/bundle/release/composeApp-release.aab`

---

## iOS 应用构建

### 1. 生成 iOS Framework

```bash
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

### 2. 使用 Xcode 构建

1. 打开 `iosApp/iosApp.xcodeproj`
2. 选择目标设备或模拟器
3. 点击 Run 或 Archive

---

## 快速构建命令

### 当前平台的桌面应用
```bash
# macOS
./gradlew :composeApp:packageDmg

# Windows
./gradlew :composeApp:packageMsi

# Linux
./gradlew :composeApp:packageDeb
```

### Android Debug APK
```bash
./gradlew :composeApp:assembleDebug
```

---

## 构建前准备

### 1. 检查 Java 版本
```bash
java -version
```
需要 Java 11 或更高版本。

### 2. 清理构建缓存
```bash
./gradlew clean
```

### 3. 查看所有可用任务
```bash
./gradlew tasks --all
```

---

## 常见问题

### Q: 构建失败，提示找不到 JDK
**A:** 确保安装了 JDK 11 或更高版本，并设置了 JAVA_HOME 环境变量。

### Q: macOS 构建时提示需要签名
**A:** 对于开发测试，可以在系统偏好设置中允许运行未签名的应用。
对于发布，需要 Apple Developer 账号进行代码签名。

### Q: Windows 构建时提示需要 WiX Toolset
**A:** 下载并安装 WiX Toolset: https://wixtoolset.org/

### Q: Android 构建失败
**A:** 确保安装了 Android SDK，并在 `local.properties` 中设置了正确的 SDK 路径。

---

## 输出文件说明

### 桌面应用
- **DMG (macOS)**：双击安装，拖拽到 Applications 文件夹
- **MSI (Windows)**：双击运行安装向导
- **DEB (Linux)**：使用 `sudo dpkg -i netassist_1.0.0-1_amd64.deb` 安装

### Android 应用
- **APK**：直接安装到 Android 设备
- **AAB**：上传到 Google Play Console

### iOS 应用
- 通过 Xcode Archive 生成 IPA 文件
- 可以通过 TestFlight 或 App Store 分发

---

## 版本信息

- **应用名称**：NetAssist
- **包名**：com.iosdevlog.netassist
- **版本号**：1.0.0
- **版本代码**：1

修改版本信息请编辑 `composeApp/build.gradle.kts` 文件。
