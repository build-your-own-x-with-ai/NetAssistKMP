# 构建可执行文件指南

## 支持的平台

NetAssist 支持以下平台：
- **macOS** (DMG 安装包)
- **Windows** (MSI 安装包)
- **Linux** (DEB 安装包)
- **Android** (APK)
- **iOS** (通过 Xcode)

## 前置要求

- JDK 11 或更高版本
- Gradle 8.0 或更高版本（项目自带 Gradle Wrapper）

## 构建桌面应用

### 1. 运行开发版本

在项目根目录执行：

```bash
./gradlew :composeApp:run
```

### 2. 生成可执行文件

#### macOS (DMG)

```bash
./gradlew :composeApp:packageDmg
```

生成的文件位置：
```
composeApp/build/compose/binaries/main/dmg/NetAssist-1.0.0.dmg
```

#### Windows (MSI)

```bash
./gradlew :composeApp:packageMsi
```

生成的文件位置：
```
composeApp/build/compose/binaries/main/msi/NetAssist-1.0.0.msi
```

#### Linux (DEB)

```bash
./gradlew :composeApp:packageDeb
```

生成的文件位置：
```
composeApp/build/compose/binaries/main/deb/netassist_1.0.0-1_amd64.deb
```

### 3. 生成所有平台的安装包

```bash
./gradlew :composeApp:packageDistributionForCurrentOS
```

这会为当前操作系统生成相应的安装包。

## 构建 Android 应用

### 1. Debug APK

```bash
./gradlew :composeApp:assembleDebug
```

生成的文件位置：
```
composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### 2. Release APK

首先需要配置签名密钥，然后执行：

```bash
./gradlew :composeApp:assembleRelease
```

生成的文件位置：
```
composeApp/build/outputs/apk/release/composeApp-release.apk
```

## 构建 iOS 应用

iOS 应用需要通过 Xcode 构建：

1. 打开 `iosApp/iosApp.xcodeproj`
2. 选择目标设备或模拟器
3. 点击 Run 或 Archive

## 清理构建

```bash
./gradlew clean
```

## 常见问题

### 1. 内存不足

如果构建过程中遇到内存不足错误，可以在 `gradle.properties` 中增加内存：

```properties
org.gradle.jvmargs=-Xmx4096m
```

### 2. 找不到 JDK

确保 JAVA_HOME 环境变量已正确设置：

```bash
# macOS/Linux
export JAVA_HOME=$(/usr/libexec/java_home -v 11)

# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-11
```

### 3. Gradle 下载慢

可以配置国内镜像，在 `settings.gradle.kts` 中添加：

```kotlin
repositories {
    maven { url = uri("https://maven.aliyun.com/repository/public") }
    maven { url = uri("https://maven.aliyun.com/repository/google") }
    // ... 其他仓库
}
```

## 快速开始

最简单的方式是运行开发版本：

```bash
# macOS/Linux
./gradlew :composeApp:run

# Windows
gradlew.bat :composeApp:run
```

然后根据需要生成对应平台的安装包。
