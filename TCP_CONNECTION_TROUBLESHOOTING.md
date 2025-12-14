# TCP 连接故障排除指南

## 🚀 快速测试（推荐）

如果你遇到 TCP 连接问题，最快的测试方法：

1. **启动测试服务器**（在电脑上）:
   ```bash
   python3 test-tcp-server.py
   ```
   服务器会自动显示你的 IP 地址，例如 `192.168.1.100`

2. **在 Android NetAssist 中连接**:
   - 选择 "TCP Client"
   - 远程地址: `192.168.1.100`（使用服务器显示的 IP）
   - 端口: `8080`
   - 点击 "Start"

3. **发送测试消息**:
   - 输入 "Hello"
   - 点击 "Send"
   - 应该能看到服务器的回显消息

如果这个测试成功，说明你的 Android 应用和网络配置都是正常的！

---

## 🔍 错误分析

### ECONNREFUSED (Connection refused)

**错误信息**:
```
Error: failed to connect to /192.168.3.112 (port 8080) from /:: (port 59992): 
connect failed: ECONNREFUSED (Connection refused)
```

**含义**: 
- ✅ 网络权限正常（不再是 EPERM）
- ✅ 可以访问网络
- ❌ 目标服务器拒绝连接

**可能原因**:
1. 服务器没有运行
2. 服务器没有监听该端口
3. 防火墙阻止连接
4. IP 地址或端口错误

## 🛠️ 解决方案

### 1. 验证服务器是否运行

#### 方法 A: 使用 NetAssist 桌面版作为服务器

```bash
# 在电脑上运行 NetAssist
./gradlew :composeApp:run

# 或使用已构建的应用
```

**配置**:
1. 选择 "TCP Server" 标签
2. 设置本地地址：`0.0.0.0`
3. 设置端口：`8080`
4. 点击 "Start"
5. 等待状态显示 "Listening on port 8080"

#### 方法 B: 使用 netcat 作为测试服务器

```bash
# macOS/Linux
nc -l 8080

# 或使用 socat
socat TCP-LISTEN:8080,reuseaddr,fork -
```

#### 方法 C: 使用 Python 测试服务器（推荐）

项目包含了一个简单的测试服务器脚本 `test-tcp-server.py`：

```bash
# 使用默认端口 8080
python3 test-tcp-server.py

# 使用自定义端口
python3 test-tcp-server.py 9000
```

**功能**:
- ✅ 自动显示本机 IP 地址
- ✅ 显示连接的客户端信息
- ✅ 回显接收到的数据
- ✅ 支持多客户端同时连接
- ✅ 显示详细的时间戳和日志

**输出示例**:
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

[14:30:15] 客户端 #1 已连接: 192.168.1.50:54321
[14:30:20] 客户端 #1 发送: Hello from Android
```

### 2. 检查 IP 地址

#### 获取电脑的 IP 地址

**macOS**:
```bash
ifconfig | grep "inet " | grep -v 127.0.0.1
```

**Linux**:
```bash
ip addr show | grep "inet " | grep -v 127.0.0.1
```

**Windows**:
```cmd
ipconfig
```

**常见 IP 地址范围**:
- `192.168.x.x` - 家庭/办公室网络
- `10.x.x.x` - 企业网络
- `172.16.x.x` - 私有网络

#### 确认 Android 设备和服务器在同一网络

1. **检查 WiFi 连接**
   - Android 设备和电脑连接到同一个 WiFi
   - 不要使用移动数据

2. **测试连通性**
   ```bash
   # 在电脑上 ping Android 设备
   ping <android-ip>
   
   # 在 Android 上使用 Termux 或类似工具
   ping <server-ip>
   ```

### 3. 检查端口

#### 验证端口是否被占用

**macOS/Linux**:
```bash
# 检查端口 8080 是否被占用
lsof -i :8080

# 或使用 netstat
netstat -an | grep 8080
```

**Windows**:
```cmd
netstat -an | findstr 8080
```

#### 使用不同的端口

如果 8080 被占用，尝试其他端口：
- `8081`
- `9000`
- `12345`

### 4. 检查防火墙

#### macOS

```bash
# 检查防火墙状态
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --getglobalstate

# 临时关闭防火墙（测试用）
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --setglobalstate off

# 重新启用
sudo /usr/libexec/ApplicationFirewall/socketfilterfw --setglobalstate on
```

#### Linux (iptables)

```bash
# 检查防火墙规则
sudo iptables -L

# 允许端口 8080
sudo iptables -A INPUT -p tcp --dport 8080 -j ACCEPT
```

#### Linux (ufw)

```bash
# 检查状态
sudo ufw status

# 允许端口 8080
sudo ufw allow 8080/tcp
```

#### Windows

1. 打开 "Windows Defender 防火墙"
2. 点击 "高级设置"
3. 选择 "入站规则"
4. 新建规则允许端口 8080

### 5. 测试连接

#### 使用 telnet

```bash
# 从 Android 设备或另一台电脑测试
telnet 192.168.3.112 8080
```

如果连接成功，会看到：
```
Trying 192.168.3.112...
Connected to 192.168.3.112.
```

如果失败，会看到：
```
telnet: Unable to connect to remote host: Connection refused
```

#### 使用 nc (netcat)

```bash
# 测试连接
nc -zv 192.168.3.112 8080
```

成功：
```
Connection to 192.168.3.112 8080 port [tcp/http-alt] succeeded!
```

失败：
```
nc: connect to 192.168.3.112 port 8080 (tcp) failed: Connection refused
```

## 📋 完整测试流程

### 步骤 1: 启动服务器

在电脑上运行 NetAssist 桌面版：

```bash
./gradlew :composeApp:run
```

1. 选择 "TCP Server"
2. 本地地址：`0.0.0.0`
3. 端口：`8080`
4. 点击 "Start"
5. 确认显示 "Listening on port 8080"

### 步骤 2: 获取服务器 IP

```bash
# macOS
ifconfig en0 | grep "inet " | awk '{print $2}'

# 假设得到：192.168.1.100
```

### 步骤 3: 测试连接

```bash
# 在另一台设备或终端测试
telnet 192.168.1.100 8080
```

### 步骤 4: 在 Android 上连接

1. 打开 NetAssist Android 应用
2. 选择 "TCP Client"
3. 远程地址：`192.168.1.100`
4. 端口：`8080`
5. 点击 "Start"

### 步骤 5: 验证连接

**服务器端应该显示**:
```
[SYS] Client connected: 192.168.1.xxx:xxxxx
```

**客户端应该显示**:
```
[SYS] Connected
```

## 🔧 常见问题

### Q1: 为什么显示 "Connection refused"？

**A**: 最常见的原因是服务器没有运行或没有监听该端口。

**解决**:
1. 确认服务器正在运行
2. 确认服务器监听正确的端口
3. 使用 `netstat` 或 `lsof` 验证

### Q2: 服务器在运行，但还是无法连接？

**A**: 可能是防火墙阻止了连接。

**解决**:
1. 临时关闭防火墙测试
2. 添加防火墙规则允许该端口
3. 检查路由器设置

### Q3: 使用 127.0.0.1 或 localhost 无法连接？

**A**: `127.0.0.1` 是本地回环地址，只能在同一设备上使用。

**解决**:
- 使用实际的 IP 地址（如 `192.168.1.100`）
- 不要使用 `localhost` 或 `127.0.0.1`

### Q4: Android 和电脑不在同一网络？

**A**: 设备必须在同一局域网内才能直接连接。

**解决**:
1. 连接到同一个 WiFi
2. 或使用 USB 调试和端口转发：
   ```bash
   adb forward tcp:8080 tcp:8080
   ```

### Q5: 端口被占用？

**A**: 另一个程序正在使用该端口。

**解决**:
1. 使用不同的端口
2. 或停止占用端口的程序：
   ```bash
   # 查找进程
   lsof -i :8080
   
   # 停止进程
   kill -9 <PID>
   ```

## 💡 调试技巧

### 1. 使用日志

在应用中查看详细的日志信息：
- 连接尝试
- 错误消息
- 网络状态

### 2. 逐步测试

1. 先在同一台电脑上测试（127.0.0.1）
2. 再在局域网内测试（192.168.x.x）
3. 最后在不同网络测试

### 3. 使用网络工具

- **Wireshark**: 抓包分析
- **tcpdump**: 命令行抓包
- **nmap**: 端口扫描

```bash
# 扫描端口
nmap -p 8080 192.168.1.100
```

### 4. 检查 Android 日志

```bash
# 查看应用日志
adb logcat | grep NetAssist
```

## 📚 相关文档

- [ANDROID_PERMISSIONS.md](ANDROID_PERMISSIONS.md) - Android 权限说明
- [DEBUGGING.md](DEBUGGING.md) - 调试指南
- [FEATURES.md](FEATURES.md) - 功能说明

## ✅ 检查清单

在报告问题前，请确认：

- [ ] 服务器正在运行
- [ ] 服务器监听正确的端口
- [ ] IP 地址正确
- [ ] Android 和服务器在同一网络
- [ ] 防火墙允许连接
- [ ] 端口没有被占用
- [ ] 使用了实际 IP 地址（不是 127.0.0.1）
- [ ] 已重新安装应用（包含权限修复）

---

**提示**: 最简单的测试方法是在同一台电脑上运行服务器和客户端（桌面版），验证功能正常后再测试 Android 应用。
