# NetAssist 调试指南

## 常见调试问题

### iOS 调试器警告：找不到源文件

**错误信息**:
```
Can't show file for stack frame: <DBGLLDBStackFrame>
The file path does not exist on the file system:
/opt/buildAgent/work/.../kotlinx-coroutines-core/native/src/internal/CoroutineExceptionHandlerImpl.kt
```

**原因**:
- 这是 Xcode 调试器的警告，不是代码错误
- kotlinx.coroutines 库的源代码路径是编译时的路径，不在你的本地文件系统中
- 调试器无法显示库的源代码

**解决方案**:
1. **忽略此警告** - 这不影响应用运行
2. **查看实际异常** - 在调试器中查看异常的详细信息
3. **添加日志** - 在代码中添加 `println()` 或日志记录
4. **使用断点** - 在你的代码中设置断点，而不是库代码中

### 协程异常处理

**问题**: 协程中的异常没有被正确捕获

**已实现的解决方案**:

1. **全局异常处理器**
   ```kotlin
   private val exceptionHandler = CoroutineExceptionHandler { _, exception ->
       println("ViewModel caught exception: ${exception.message}")
       logManager.addLogEntry(Direction.SYSTEM, "Error: ${exception.message}")
   }
   ```

2. **ViewModel 作用域**
   ```kotlin
   private val viewModelScope = CoroutineScope(Dispatchers.Default + exceptionHandler)
   ```

3. **Try-Catch 包装**
   - 所有网络操作都包装在 try-catch 中
   - 异常会被记录到日志中
   - UI 状态会正确更新

## 调试技巧

### 1. 启用详细日志

在代码中添加日志输出：

```kotlin
println("Debug: Starting connection...")
println("Debug: Config = $config")
println("Debug: Exception = ${e.message}")
```

### 2. 使用 Xcode 控制台

在 Xcode 中查看控制台输出：
- View → Debug Area → Activate Console (⌘⇧C)
- 所有 `println()` 输出都会显示在这里

### 3. 设置断点

在你的代码中设置断点：
- 点击行号左侧添加断点
- 运行应用时会在断点处暂停
- 可以检查变量值和调用栈

### 4. 查看应用日志

应用内的日志系统会记录所有操作：
- 系统消息（连接、断开、错误）
- 发送的数据
- 接收的数据

### 5. 异常断点

在 Xcode 中添加异常断点：
1. 打开 Breakpoint Navigator (⌘8)
2. 点击左下角的 "+"
3. 选择 "Exception Breakpoint"
4. 设置为 "All Exceptions"

## 常见问题排查

### 问题 1: 应用崩溃

**检查步骤**:
1. 查看 Xcode 控制台的错误信息
2. 检查应用内的日志
3. 确认网络配置是否正确
4. 验证端口是否被占用

**解决方案**:
- 添加更多日志输出
- 使用 try-catch 包装可能失败的操作
- 检查网络权限配置

### 问题 2: 连接失败

**检查步骤**:
1. 验证 IP 地址和端口
2. 检查防火墙设置
3. 确认服务器是否在运行
4. 查看应用日志中的错误信息

**解决方案**:
- 使用 `127.0.0.1` 或 `localhost` 测试本地连接
- 检查网络权限（iOS 需要在 Info.plist 中配置）
- 尝试不同的端口

### 问题 3: Stop 按钮无响应

**已修复**:
- Socket 添加了超时机制
- 改进了关闭顺序
- 添加了状态更新

**验证**:
- 点击 Stop 后查看日志
- 状态应该变为 "Disconnected"
- 按钮应该变为禁用状态

## iOS 特定问题

### 网络权限

确保 `Info.plist` 包含网络权限：

```xml
<key>NSAppTransportSecurity</key>
<dict>
    <key>NSAllowsArbitraryLoads</key>
    <true/>
</dict>
```

### 后台运行

如果需要后台网络操作，添加：

```xml
<key>UIBackgroundModes</key>
<array>
    <string>fetch</string>
    <string>processing</string>
</array>
```

### Socket 权限

iOS 应用默认有 socket 权限，但需要：
- 在真机上测试网络功能
- 确保网络可达性
- 处理网络状态变化

## Android 特定问题

### 网络权限

确保 `AndroidManifest.xml` 包含：

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### 明文流量

Android 9+ 需要允许明文流量：

```xml
<application
    android:usesCleartextTraffic="true"
    ...>
```

## 性能调试

### 内存泄漏

检查是否正确清理资源：
- Socket 是否关闭
- 协程是否取消
- Flow 订阅是否取消

### CPU 使用

监控 CPU 使用情况：
- 避免在主线程进行网络操作
- 使用 `Dispatchers.IO` 或 `Dispatchers.Default`
- 限制接收循环的频率

## 日志级别

应用使用以下日志级别：

1. **SYSTEM** - 系统消息（连接、断开、配置）
2. **SEND** - 发送的数据
3. **RECEIVE** - 接收的数据
4. **ERROR** - 错误信息（自动添加）

## 获取帮助

如果问题仍然存在：

1. **查看日志** - 应用内的 Data Log 视图
2. **检查文档** - README.md, FEATURES.md
3. **查看代码** - 相关的 Service 和 Socket 实现
4. **提交 Issue** - 包含日志和重现步骤

## 调试清单

- [ ] 检查 Xcode/Android Studio 控制台输出
- [ ] 查看应用内日志
- [ ] 验证网络配置
- [ ] 确认权限设置
- [ ] 测试网络连接
- [ ] 检查防火墙设置
- [ ] 尝试不同的端口
- [ ] 查看异常堆栈
- [ ] 添加更多日志
- [ ] 使用断点调试

---

**提示**: 大多数调试问题可以通过查看应用内的日志和 Xcode 控制台输出来解决。
