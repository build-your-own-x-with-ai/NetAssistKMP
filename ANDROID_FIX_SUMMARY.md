# Android 权限修复总结

## 🐛 问题描述

从截图中看到 Android 应用出现错误：

```
Error: socket failed: EPERM (Operation not permitted)
```

**原因**: AndroidManifest.xml 缺少网络权限

## ✅ 已修复

### 1. 添加网络权限

在 `composeApp/src/androidMain/AndroidManifest.xml` 中添加：

```xml
<!-- 网络权限 -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
```

**权限说明**:
- **INTERNET**: 必需 - 允许应用访问网络
- **ACCESS_NETWORK_STATE**: 推荐 - 检查网络连接状态
- **ACCESS_WIFI_STATE**: 推荐 - 获取 WiFi 信息

### 2. 启用明文流量

添加 `usesCleartextTraffic` 属性：

```xml
<application
    ...
    android:usesCleartextTraffic="true">
```

**说明**:
- Android 9 (API 28) 及以上版本默认禁止明文 HTTP 流量
- 网络调试工具需要支持原始 TCP/UDP 数据传输
- 这是网络调试工具的标准配置

## 📦 完整的 AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- 网络权限 -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar"
        android:usesCleartextTraffic="true">
        <activity
            android:exported="true"
            android:name=".MainActivity">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

## 🔧 如何应用修复

### 方法 1: 重新构建并安装（推荐）

```bash
# 清理旧版本
./gradlew clean

# 构建并安装新版本
./gradlew :composeApp:installDebug
```

### 方法 2: 卸载后重新安装

```bash
# 卸载旧版本
adb uninstall com.iosdevlog.netassist

# 安装新版本
./gradlew :composeApp:installDebug
```

### 方法 3: 使用 Android Studio

1. 在 Android Studio 中打开项目
2. 选择 "Build" → "Clean Project"
3. 选择 "Run" → "Run 'composeApp'"

## ✅ 验证修复

### 1. 检查权限

```bash
# 查看应用权限
adb shell dumpsys package com.iosdevlog.netassist | grep permission
```

应该看到：
```
android.permission.INTERNET: granted=true
android.permission.ACCESS_NETWORK_STATE: granted=true
android.permission.ACCESS_WIFI_STATE: granted=true
```

### 2. 测试网络功能

1. 启动应用
2. 选择 UDP 或 TCP 模式
3. 配置本地地址和端口
4. 点击 "Start"
5. 应该看到 "Listening" 或 "Connected" 状态

### 3. 检查日志

应该看到：
```
[SYS] Starting UDP on 0.0.0.0:8080...
[SYS] Listening on port 8080
```

而不是：
```
[SYS] Error: socket failed: EPERM (Operation not permitted)
```

## 📚 创建的文档

1. **ANDROID_PERMISSIONS.md** - 详细的权限说明文档
   - 每个权限的用途
   - 必需性说明
   - 故障排除指南
   - 完整配置示例

2. **README_CN.md** - 更新了故障排除部分
   - 添加 Android 权限错误说明
   - 提供解决方案
   - 链接到详细文档

## 🎯 为什么需要这些权限

### INTERNET 权限

**必需性**: ✅ 绝对必需

**用途**:
- 创建 Socket (UDP/TCP)
- 绑定端口
- 发送和接收数据
- 建立网络连接

**没有此权限会发生什么**:
- Socket 创建失败
- 显示 EPERM 错误
- 应用无法进行任何网络操作

### ACCESS_NETWORK_STATE 权限

**必需性**: ⚠️ 推荐但非必需

**用途**:
- 检查网络是否可用
- 判断网络类型（WiFi/移动数据）
- 提供更好的用户体验

### ACCESS_WIFI_STATE 权限

**必需性**: ⚠️ 推荐但非必需

**用途**:
- 获取 WiFi 连接信息
- 检查 WiFi 状态
- 优化网络连接

### usesCleartextTraffic

**必需性**: ✅ Android 9+ 必需

**说明**:
- Android 9 开始默认禁止明文流量
- 网络调试工具需要支持原始数据
- 不影响 HTTPS 连接

## 🔒 隐私和安全

### 这些权限安全吗？

✅ **是的，完全安全**

**原因**:
1. 这些都是"正常"权限，不涉及用户隐私
2. 安装时自动授予，无需用户手动批准
3. 应用不会收集或上传任何数据
4. 所有网络操作都在本地进行

### 应用不会

- ❌ 收集用户数据
- ❌ 上传网络流量
- ❌ 追踪用户行为
- ❌ 访问个人信息
- ❌ 后台运行网络操作

### 应用只会

- ✅ 在用户操作时进行网络通信
- ✅ 显示用户发送/接收的数据
- ✅ 保存日志到用户指定位置（可选）

## 📦 Git 提交

```
Commit: d154833
Message: fix: Add Android network permissions
Files: 4 files changed, 458 insertions(+), 4 deletions(-)
```

**修改的文件**:
- AndroidManifest.xml - 添加权限
- ANDROID_PERMISSIONS.md - 新建文档
- README_CN.md - 更新故障排除
- ANDROID_FIX_SUMMARY.md - 本文档

## 🎉 问题已解决

现在 Android 应用应该可以正常工作了！

**测试步骤**:
1. 重新安装应用
2. 启动应用
3. 配置网络参数
4. 点击 Start
5. 验证连接成功

如果仍有问题，请查看 [ANDROID_PERMISSIONS.md](ANDROID_PERMISSIONS.md) 获取更多帮助。

---

**修复完成！** 🎊 Android 应用现在有完整的网络权限。
