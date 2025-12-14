# Android 权限说明

## 🔐 必需的权限

NetAssist Android 应用需要以下权限才能正常工作：

### 1. INTERNET (互联网权限)

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

**用途**:
- 创建 Socket 连接
- 发送和接收网络数据
- UDP/TCP 通信

**必需性**: ✅ 必需 - 没有此权限应用无法进行任何网络操作

### 2. ACCESS_NETWORK_STATE (网络状态权限)

```xml
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

**用途**:
- 检查网络连接状态
- 判断是否有可用的网络
- 提供更好的用户体验

**必需性**: ⚠️ 推荐 - 用于检测网络状态

### 3. ACCESS_WIFI_STATE (WiFi 状态权限)

```xml
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
```

**用途**:
- 获取 WiFi 连接信息
- 检查 WiFi 状态
- 优化网络连接

**必需性**: ⚠️ 推荐 - 用于 WiFi 网络检测

## 🔓 应用配置

### 明文流量支持

```xml
android:usesCleartextTraffic="true"
```

**说明**:
- Android 9 (API 28) 及以上版本默认禁止明文 HTTP 流量
- 网络调试工具需要支持明文流量
- 用于 TCP/UDP 原始数据传输

**安全性**:
- 仅用于调试和测试
- 不涉及敏感数据传输
- 用户完全控制发送的数据

## 📱 权限请求

### 自动授予的权限

以下权限在安装时自动授予，无需用户手动批准：

- ✅ INTERNET
- ✅ ACCESS_NETWORK_STATE
- ✅ ACCESS_WIFI_STATE

这些都是"正常"权限，不涉及用户隐私。

### 无需运行时权限

NetAssist 不需要任何运行时权限（危险权限），因为：

- 不访问位置信息
- 不访问相机或麦克风
- 不访问联系人或短信
- 不访问存储（除非用户选择保存日志）

## 🛡️ 隐私说明

### 我们不会

- ❌ 收集用户数据
- ❌ 上传网络流量
- ❌ 追踪用户行为
- ❌ 访问个人信息

### 我们只会

- ✅ 在本地处理网络数据
- ✅ 显示用户发送/接收的数据
- ✅ 保存日志到用户指定的位置（可选）

## 🔧 故障排除

### 问题：应用无法连接网络

**错误信息**:
```
Error: socket failed: EPERM (Operation not permitted)
```

**原因**: 缺少 INTERNET 权限

**解决方案**:
1. 确认 `AndroidManifest.xml` 包含 INTERNET 权限
2. 重新构建应用
3. 卸载旧版本并重新安装

```bash
# 重新构建并安装
./gradlew :composeApp:installDebug
```

### 问题：Android 9+ 无法连接

**错误信息**:
```
Cleartext HTTP traffic not permitted
```

**原因**: Android 9+ 默认禁止明文流量

**解决方案**:
确认 `AndroidManifest.xml` 包含：
```xml
android:usesCleartextTraffic="true"
```

### 问题：权限被拒绝

**检查步骤**:

1. **查看应用信息**
   - 设置 → 应用 → NetAssist → 权限
   - 确认权限已授予

2. **重新安装应用**
   ```bash
   adb uninstall com.iosdevlog.netassist
   ./gradlew :composeApp:installDebug
   ```

3. **检查 Android 版本**
   - Android 6.0+ 可能需要额外配置
   - Android 9.0+ 需要明文流量支持

## 📋 完整的 AndroidManifest.xml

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

## 🔍 验证权限

### 使用 ADB 检查

```bash
# 查看应用权限
adb shell dumpsys package com.iosdevlog.netassist | grep permission

# 查看已授予的权限
adb shell pm list permissions -g
```

### 使用 Android Studio

1. 打开 Device File Explorer
2. 导航到 `/data/data/com.iosdevlog.netassist/`
3. 检查应用是否有网络访问权限

## 📚 相关文档

- [Android 权限官方文档](https://developer.android.com/guide/topics/permissions/overview)
- [网络安全配置](https://developer.android.com/training/articles/security-config)
- [明文流量说明](https://developer.android.com/training/articles/security-config#CleartextTrafficPermitted)

## ✅ 检查清单

在发布应用前，确认：

- [ ] AndroidManifest.xml 包含所有必需权限
- [ ] 设置了 `usesCleartextTraffic="true"`
- [ ] 在真机上测试网络功能
- [ ] 在不同 Android 版本上测试
- [ ] 验证权限请求流程
- [ ] 检查网络连接错误处理

---

**注意**: 所有权限都已正确配置在 `composeApp/src/androidMain/AndroidManifest.xml` 中。
