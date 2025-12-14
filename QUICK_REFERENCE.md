# NetAssist 快速参考

## 🚀 快速开始

### 运行开发版本
```bash
./gradlew :composeApp:run
```

### 构建可执行文件
```bash
# 使用构建脚本（推荐）
./build-desktop.sh      # macOS/Linux
build-desktop.bat       # Windows

# 或使用 Gradle 命令
./gradlew :composeApp:packageDmg    # macOS
./gradlew :composeApp:packageMsi    # Windows
./gradlew :composeApp:packageDeb    # Linux
```

## 📦 输出文件位置

```
composeApp/build/compose/binaries/main/
├── dmg/NetAssist-1.0.0.dmg          # macOS
├── msi/NetAssist-1.0.0.msi          # Windows
└── deb/netassist_1.0.0-1_amd64.deb  # Linux
```

## 🎨 图标文件

```
composeApp/src/jvmMain/resources/
├── icon.icns  # macOS
├── icon.ico   # Windows
└── icon.png   # Linux
```

### 重新生成图标
```bash
python3 create-simple-icon.py
```

## 🛠️ 常用命令

```bash
# 清理构建
./gradlew clean

# 编译检查
./gradlew build

# 运行测试
./gradlew test

# 查看所有任务
./gradlew tasks
```

## 📱 Android 构建

```bash
# Debug APK
./gradlew :composeApp:assembleDebug

# Release APK
./gradlew :composeApp:assembleRelease

# 使用脚本
./build-android.sh      # macOS/Linux
build-android.bat       # Windows
```

## 📚 文档索引

| 文档 | 说明 |
|------|------|
| [README.md](README.md) | 项目说明 |
| [BUILD_SUMMARY.md](BUILD_SUMMARY.md) | 构建总结 |
| [BUILD_INSTRUCTIONS.md](BUILD_INSTRUCTIONS.md) | 详细构建说明 |
| [QUICK_BUILD.md](QUICK_BUILD.md) | 快速构建指南 |
| [ICON_README.md](ICON_README.md) | 图标说明 |
| [ICON_GENERATION_SUMMARY.md](ICON_GENERATION_SUMMARY.md) | 图标生成总结 |
| [FEATURES.md](FEATURES.md) | 功能说明 |

## 🔧 故障排除

### 构建失败
```bash
./gradlew clean
./gradlew build
```

### Java 版本问题
```bash
java -version  # 需要 Java 11+
```

### macOS 无法打开应用
```bash
xattr -cr /Applications/NetAssist.app
```

## 💡 提示

- ✅ 图标已自动配置
- ✅ 支持 macOS、Windows、Linux
- ✅ 支持 Android、iOS
- ✅ 使用 Kotlin Multiplatform
- ✅ Compose Multiplatform UI

---

**快速开始**: `./gradlew :composeApp:run` 🚀
