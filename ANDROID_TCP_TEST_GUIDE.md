# Android TCP 连接测试指南

## 问题描述

Android TCP Client 显示错误：
```
Error: connect failed: ECONNREFUSED (Connection refused)
```

这个错误表示：
- ✅ 网络权限正常（不再是 EPERM）
- ✅ 应用可以访问网络
- ❌ 无法连接到目标服务器

## 最简单的测试方法

### 步骤 1: 启动测试服务器

在你的电脑上运行：

```bash
python3 test-tcp-server.py
```

你会看到类似这样的输出：

```
============================================================
TCP 测试服务器已启动
============================================================
监听端口: 8080
本机 IP: 192.168.1.100

在 Android NetAssist 中使用以下配置:
  - 协议: TCP Client
  - 远程地址: 192.168.1.100
  - 端口: 8080

等待客户端连接...
按 Ctrl+C 停止服务器
============================================================
```

**重要**: 记下显示的 IP 地址（例如 `192.168.1.100`）

### 步骤 2: 确保设备在同一网络

- Android 设备和电脑必须连接到**同一个 WiFi 网络**
- 不要使用移动数据
- 不要使用 VPN

### 步骤 3: 在 Android 上连接

1. 打开 NetAssist Android 应用
2. 选择 "TCP Client" 标签
3. 输入配置：
   - **远程地址**: `192.168.1.100`（使用步骤 1 中显示的 IP）
   - **端口**: `8080`
4. 点击 "Start"

### 步骤 4: 发送测试消息

1. 在发送框输入: `Hello from Android`
2. 点击 "Send"
3. 查看结果：
   - **成功**: 会看到服务器的回显消息
   - **失败**: 继续查看下面的故障排除

## 如果还是无法连接

### 检查清单

- [ ] 服务器正在运行（看到 "等待客户端连接..." 消息）
- [ ] Android 和电脑在同一 WiFi 网络
- [ ] 使用了正确的 IP 地址（不是 127.0.0.1）
- [ ] 端口号正确（8080）
- [ ] 防火墙没有阻止连接
- [ ] 已重新安装 Android 应用（包含权限修复）

### 测试网络连通性

#### 方法 1: 使用 telnet（在另一台电脑或 Android 上）

```bash
telnet 192.168.1.100 8080
```

如果成功，会看到：
```
Trying 192.168.1.100...
Connected to 192.168.1.100.
```

#### 方法 2: 使用 nc (netcat)

```bash
nc -zv 192.168.1.100 8080
```

成功输出：
```
Connection to 192.168.1.100 8080 port [tcp/http-alt] succeeded!
```

### 检查防火墙

#### macOS

临时关闭防火墙测试：

```bash
# 关闭
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --setglobalstate off

# 测试后重新启用
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --setglobalstate on
```

#### Linux

```bash
# 检查防火墙状态
sudo ufw status

# 允许端口 8080
sudo ufw allow 8080/tcp
```

#### Windows

1. 打开 "Windows Defender 防火墙"
2. 点击 "高级设置"
3. 选择 "入站规则" → "新建规则"
4. 允许端口 8080

## 使用 NetAssist 桌面版作为服务器

如果 Python 测试服务器工作正常，你也可以使用 NetAssist 桌面版：

1. 在电脑上运行 NetAssist 桌面版
2. 选择 "TCP Server" 标签
3. 配置：
   - 本地地址: `0.0.0.0`
   - 端口: `8080`
4. 点击 "Start"
5. 在 Android 上使用相同的 IP 和端口连接

## 常见错误原因

### 1. 使用了 127.0.0.1 或 localhost

❌ **错误**:
```
远程地址: 127.0.0.1
```

✅ **正确**:
```
远程地址: 192.168.1.100  (实际的局域网 IP)
```

`127.0.0.1` 只能在同一设备上使用，Android 设备无法通过这个地址访问电脑。

### 2. 设备不在同一网络

- Android 连接到 WiFi A
- 电脑连接到 WiFi B
- 结果：无法连接

**解决**: 确保都连接到同一个 WiFi

### 3. 服务器没有运行

在启动 Android 客户端之前，必须先启动服务器。

### 4. 防火墙阻止连接

即使服务器在运行，防火墙也可能阻止外部连接。

## 获取更多帮助

- 详细故障排除: [TCP_CONNECTION_TROUBLESHOOTING.md](TCP_CONNECTION_TROUBLESHOOTING.md)
- Android 权限说明: [ANDROID_PERMISSIONS.md](ANDROID_PERMISSIONS.md)
- 调试指南: [DEBUGGING.md](DEBUGGING.md)

## 测试服务器源码

测试服务器的完整源码在 `test-tcp-server.py`，你可以根据需要修改它。

主要功能：
- 监听指定端口
- 自动显示本机 IP
- 接受多个客户端连接
- 回显接收到的数据
- 显示详细的连接日志

---

**提示**: 如果 Python 测试服务器能够成功连接，说明你的 Android 应用和网络配置都是正常的。然后你就可以用同样的方式连接其他 TCP 服务器了。
