# NetAssist 快速构建指南

## 🚀 一键构建

### macOS / Linux

#### 桌面应用
```bash
./build-desktop.sh
```

#### Android 应用
```bash
./build-android.sh
```

### Windows

#### 桌面应用
```cmd
build-desktop.bat
```

#### Android 应用
```cmd
build-android.bat
```

---

## 📦 构建输出

### 桌面应用

| 平台 | 文件格式 | 输出路径 |
|------|---------|---------|
| macOS | DMG | `composeApp/build/compose/binaries/main/dmg/NetAssist-1.0.0.dmg` |
| Windows | MSI | `composeApp/build/compose/binaries/main/msi/NetAssist-1.0.0.msi` |
| Linux | DEB | `composeApp/build/compose/binaries/main/deb/netassist_1.0.0-1_amd64.deb` |

### Android 应用

| 类型 | 文件格式 | 输出路径 |
|------|---------|---------|
| Debug | APK | `composeApp/build/outputs/apk/debug/composeApp-debug.apk` |
| Release | APK | `composeApp/build/outputs/apk/release/composeApp-release.apk` |
| Release | AAB | `composeApp/build/outputs/bundle/release/composeApp-release.aab` |

---

## 🏃 运行开发版本

### 桌面应用（JVM）
```bash
./gradlew :composeApp:run
```

### Android 应用
```bash
./gradlew :composeApp:installDebug
```
或使用 Android Studio 运行

---

## 🛠️ 手动构建命令

### 桌面应用

```bash
# macOS
./gradlew :composeApp:packageDmg

# Windows
./gradlew :composeApp:packageMsi

# Linux
./gradlew :composeApp:packageDeb
```

### Android 应用

```bash
# Debug APK
./gradlew :composeApp:assembleDebug

# Release APK
./gradlew :composeApp:assembleRelease

# Release AAB (Google Play)
./gradlew :composeApp:bundleRelease
```

---

## ✅ 构建前检查

### 1. Java 版本
```bash
java -version
```
需要 Java 11 或更高版本

### 2. Gradle 版本
```bash
./gradlew --version
```

### 3. 清理构建缓存
```bash
./gradlew clean
```

---

## 📱 安装应用

### macOS
```bash
# 打开 DMG 文件，拖拽到 Applications 文件夹
open composeApp/build/compose/binaries/main/dmg/NetAssist-1.0.0.dmg
```

### Windows
```cmd
# 双击 MSI 文件运行安装向导
start composeApp\build\compose\binaries\main\msi\NetAssist-1.0.0.msi
```

### Linux
```bash
# 安装 DEB 包
sudo dpkg -i composeApp/build/compose/binaries/main/deb/netassist_1.0.0-1_amd64.deb
```

### Android
```bash
# 安装 APK 到连接的设备
adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

---

## 🐛 常见问题

### 构建失败

1. **清理并重新构建**
   ```bash
   ./gradlew clean
   ./gradlew :composeApp:build
   ```

2. **检查 Java 版本**
   ```bash
   java -version
   # 应该是 Java 11 或更高
   ```

3. **更新 Gradle**
   ```bash
   ./gradlew wrapper --gradle-version=8.5
   ```

### macOS 签名问题

如果遇到"无法打开，因为无法验证开发者"的错误：

```bash
# 允许运行未签名的应用
xattr -cr /Applications/NetAssist.app
```

或在系统偏好设置 → 安全性与隐私 → 通用 中点击"仍要打开"

### Windows WiX Toolset

构建 MSI 需要 WiX Toolset：
- 下载：https://wixtoolset.org/
- 安装后重启终端

### Android SDK 路径

在项目根目录创建 `local.properties` 文件：
```properties
sdk.dir=/path/to/android/sdk
```

---

## 📚 更多信息

详细构建说明请查看 [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md)
