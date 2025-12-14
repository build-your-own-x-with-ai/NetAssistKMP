# 新功能和修复说明

## 修复：STOP 按钮无法关闭连接

### 问题描述
点击 STOP 按钮后，UDP 和 TCP 连接无法立即关闭，因为 socket 的 `receive()` 和 `accept()` 操作是阻塞的。

### 解决方案（第一阶段 - Socket 层）
为所有 socket 实现添加了超时机制和关闭标志：

1. **添加超时设置**：所有 socket 操作设置 1 秒超时（`soTimeout = 1000`）
2. **添加关闭标志**：使用 `@Volatile` 标记的 `isClosed` 标志
3. **优雅退出循环**：在接收循环中捕获超时异常，检查关闭标志后继续或退出

### 解决方案（第二阶段 - Service 层）
优化服务层的关闭顺序：

1. **先关闭 Socket**：在取消协程之前先关闭 socket，触发阻塞操作抛出异常
2. **再取消协程**：取消接收/接受连接的协程
3. **清理资源**：清理客户端连接和状态
4. **更新状态**：最后设置为 Disconnected 状态

### 修改的文件

**Socket 层：**
- `UdpSocket.jvm.kt` / `UdpSocket.android.kt`
- `TcpClientSocket.jvm.kt` / `TcpClientSocket.android.kt`
- `TcpServerSocket.jvm.kt` / `TcpServerSocket.android.kt`

**Service 层：**
- `UdpService.kt`
- `TcpClientService.kt`
- `TcpServerService.kt`

### 解决方案（第三阶段 - ViewModel 层）
修复 UI 状态更新问题：

1. **调整停止顺序**：先调用 `service.stop()` 再取消协程
2. **手动更新状态**：在 ViewModel 中手动设置 `ConnectionState.Disconnected`
3. **防止重复启动**：在 `startConnection()` 中先检查并停止现有连接

### 修改的文件（第三阶段）
- `NetworkAssistantViewModel.kt`

### 工作原理
- 当调用 `stop()` 时，先关闭 socket，使阻塞的 I/O 操作立即抛出异常
- Socket 层的超时机制确保即使异常未被正确处理，最多 1 秒后也会退出
- 协程被取消，所有资源被清理
- ViewModel 手动更新 UI 状态为 Disconnected，确保按钮状态正确更新

## 修复：HEX/ASCII 按钮颜色问题

### 问题描述
在 Send Data 和 Receive Settings 面板中，未选中的 HEX/ASCII 按钮背景和文字都是白色，无法分辨。

### 解决方案
修改按钮颜色配置：

1. **未选中状态**：使用 `surfaceVariant` 作为背景色，`onSurfaceVariant` 作为文字颜色
2. **选中状态**：使用 `primary` 作为背景色，`onPrimary` 作为文字颜色

### 修改的文件
- `SendPanel.kt`
- `ReceiveSettingsPanel.kt`

## 改进：调整界面布局顺序

### 变更说明
将 Data Log 视图移到 Send Data 面板之前显示，使日志更容易查看。

### 新的布局顺序
1. Configuration Panel（配置面板）
2. Data Log View（数据日志）
3. Send Panel（发送面板）
4. Receive Settings Panel（接收设置面板）
5. Statistics Bar（统计栏）

### 修改的文件
- `NetworkAssistantScreen.kt`

---

# 新功能说明

## 1. 点击空白区域收起键盘

在主界面的任何空白区域点击，都会自动收起键盘。这个功能通过以下方式实现：

- 在 `NetworkAssistantScreen` 的根 `Column` 上添加了 `clickable` 修饰符
- 使用 `LocalFocusManager.current.clearFocus()` 来清除焦点，从而收起键盘
- 使用 `MutableInteractionSource` 和 `indication = null` 来避免点击时的视觉反馈

### 使用方法
- 在任何输入框输入完成后，点击界面的空白区域即可收起键盘

## 2. TCP Server 选择客户端发送消息

当使用 TCP Server 模式时，可以选择向特定客户端或所有客户端发送消息。

### 功能特点
- 当有客户端连接时，会在发送面板显示一个下拉菜单
- 下拉菜单包含 "All Clients" 选项和所有已连接的客户端列表
- 客户端以 "IP:Port" 格式显示（例如：192.168.1.100:54321）
- 默认选择 "All Clients"，会向所有连接的客户端广播消息

### 使用方法
1. 启动 TCP Server 并等待客户端连接
2. 在发送面板中，会看到 "Send to" 下拉菜单
3. 点击下拉菜单，选择：
   - "All Clients" - 向所有客户端发送消息
   - 特定客户端 - 只向选中的客户端发送消息
4. 输入要发送的数据，点击 "Send" 按钮

### 实现细节
- ViewModel 中的 `connectedClients` 字段存储所有连接的客户端列表
- `selectedClient` 字段存储当前选中的客户端（null 表示所有客户端）
- `TcpServerService` 提供 `sendTo()` 方法用于向特定客户端发送数据
- `send()` 方法用于向所有客户端广播数据

### 日志记录
系统会记录以下操作：
- 客户端连接/断开
- 选择发送目标（"All Clients" 或特定客户端）
- 发送成功/失败的消息
