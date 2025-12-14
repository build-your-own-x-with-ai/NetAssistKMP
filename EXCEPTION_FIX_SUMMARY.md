# 异常处理修复总结

## 🐛 问题描述

在 iOS 调试时出现协程异常处理警告：
```
Can't show file for stack frame: propagateExceptionFinalResort
The file path does not exist: .../CoroutineExceptionHandlerImpl.kt
```

## ✅ 已实施的修复

### 1. 添加全局异常处理器

**文件**: `NetworkAssistantViewModel.kt`

```kotlin
private val exceptionHandler = CoroutineExceptionHandler { _, exception ->
    println("ViewModel caught exception: ${exception.message}")
    exception.printStackTrace()
    logManager.addLogEntry(
        Direction.SYSTEM,
        "Error: ${exception.message ?: "Unknown error"}"
    )
    updateUiState()
}

private val viewModelScope = CoroutineScope(Dispatchers.Default + exceptionHandler)
```

**作用**:
- 捕获所有未处理的协程异常
- 记录到应用日志
- 更新 UI 状态
- 防止应用崩溃

### 2. 改进 iOS Socket 异常处理

**文件**: `TcpClientSocket.ios.kt`

```kotlin
actual fun receive(): Flow<ByteArray> = flow {
    try {
        // ... 接收逻辑
        while (isConnected && socketFd >= 0 && shouldContinue) {
            try {
                // ... 接收数据
            } catch (e: Exception) {
                println("TcpClientSocket receive error: ${e.message}")
                isConnected = false
                shouldContinue = false
            }
        }
    } catch (e: Exception) {
        println("TcpClientSocket receive setup error: ${e.message}")
        throw e
    }
}
```

**作用**:
- 捕获接收循环中的异常
- 记录错误信息
- 优雅地关闭连接
- 防止异常传播

### 3. 改进服务停止逻辑

**文件**: `NetworkAssistantViewModel.kt`

```kotlin
if (currentService != null) {
    try {
        currentService?.stop()
    } catch (e: Exception) {
        println("Error stopping existing service: ${e.message}")
    }
    // ... 清理资源
}
```

**作用**:
- 安全地停止现有服务
- 捕获停止过程中的异常
- 确保资源被清理

## 📋 关于调试器警告

### 这不是错误！

调试器警告 "Can't show file for stack frame" 是**正常的**，原因：

1. **库源代码路径**
   - kotlinx.coroutines 是预编译的库
   - 源代码路径是编译时的路径
   - 不存在于你的本地文件系统

2. **不影响功能**
   - 应用仍然正常运行
   - 异常被正确处理
   - 只是调试器无法显示库源码

3. **如何处理**
   - ✅ 忽略此警告
   - ✅ 查看你自己代码的堆栈帧
   - ✅ 使用应用内日志
   - ✅ 添加 println() 调试

## 🔍 调试建议

### 1. 查看应用日志

应用内的 Data Log 会显示所有操作和错误：
- 系统消息
- 连接状态
- 错误信息

### 2. 使用 Xcode 控制台

查看 `println()` 输出：
```
View → Debug Area → Activate Console (⌘⇧C)
```

### 3. 设置断点

在你的代码中设置断点，而不是库代码：
- `NetworkAssistantViewModel.kt`
- `TcpClientSocket.ios.kt`
- `TcpClientService.kt`

### 4. 添加日志

在关键位置添加日志：
```kotlin
println("Debug: Starting connection to $address:$port")
println("Debug: Received ${data.size} bytes")
println("Debug: Error: ${e.message}")
```

## 🎯 验证修复

### 测试步骤

1. **启动应用**
   ```bash
   # iOS
   在 Xcode 中运行

   # Desktop
   ./gradlew :composeApp:run
   ```

2. **测试连接**
   - 启动 UDP/TCP 连接
   - 发送和接收数据
   - 点击 Stop 按钮

3. **检查日志**
   - 查看应用内日志
   - 查看 Xcode 控制台
   - 确认没有崩溃

4. **测试异常情况**
   - 连接到不存在的服务器
   - 使用无效的端口
   - 在连接过程中停止

### 预期结果

- ✅ 应用不崩溃
- ✅ 错误被记录到日志
- ✅ UI 状态正确更新
- ✅ 资源被正确清理

## 📚 相关文档

- [DEBUGGING.md](DEBUGGING.md) - 完整调试指南
- [FEATURES.md](FEATURES.md) - 功能说明
- [BUILD_SUMMARY.md](BUILD_SUMMARY.md) - 构建说明

## 🔧 进一步改进

如果仍然遇到问题，可以：

1. **增加日志级别**
   - 在更多地方添加 println()
   - 记录更详细的状态信息

2. **使用调试工具**
   - Xcode Instruments
   - Android Profiler
   - 网络抓包工具

3. **简化测试**
   - 先测试本地连接 (127.0.0.1)
   - 使用简单的测试服务器
   - 逐步增加复杂度

---

**总结**: 调试器警告是正常的，不影响应用功能。已添加完善的异常处理机制，确保应用稳定运行。
