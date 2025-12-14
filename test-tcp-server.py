#!/usr/bin/env python3
"""
简单的 TCP 测试服务器
用于测试 NetAssist Android 客户端连接

使用方法:
    python3 test-tcp-server.py [端口]
    
默认端口: 8080

示例:
    python3 test-tcp-server.py
    python3 test-tcp-server.py 9000
"""

import socket
import sys
import threading
import time
from datetime import datetime

def get_local_ip():
    """获取本机局域网 IP 地址"""
    try:
        # 创建一个 UDP socket 来获取本机 IP
        s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        s.connect(("8.8.8.8", 80))
        ip = s.getsockname()[0]
        s.close()
        return ip
    except:
        return "127.0.0.1"

def handle_client(client_socket, client_address, client_id):
    """处理客户端连接"""
    print(f"[{datetime.now().strftime('%H:%M:%S')}] 客户端 #{client_id} 已连接: {client_address[0]}:{client_address[1]}")
    
    try:
        # 发送欢迎消息
        welcome_msg = f"Welcome to Test Server! You are client #{client_id}\n"
        client_socket.send(welcome_msg.encode('utf-8'))
        
        # 接收数据
        while True:
            data = client_socket.recv(1024)
            if not data:
                break
            
            # 显示接收到的数据
            timestamp = datetime.now().strftime('%H:%M:%S')
            try:
                # 尝试解码为文本
                text = data.decode('utf-8')
                print(f"[{timestamp}] 客户端 #{client_id} 发送: {text.strip()}")
            except:
                # 如果不是文本，显示十六进制
                hex_str = ' '.join(f'{b:02X}' for b in data)
                print(f"[{timestamp}] 客户端 #{client_id} 发送 (HEX): {hex_str}")
            
            # 回显数据
            response = f"Echo from server: {data.decode('utf-8', errors='ignore')}"
            client_socket.send(response.encode('utf-8'))
            
    except Exception as e:
        print(f"[{datetime.now().strftime('%H:%M:%S')}] 客户端 #{client_id} 错误: {e}")
    finally:
        client_socket.close()
        print(f"[{datetime.now().strftime('%H:%M:%S')}] 客户端 #{client_id} 已断开: {client_address[0]}:{client_address[1]}")

def main():
    # 获取端口号
    port = 8080
    if len(sys.argv) > 1:
        try:
            port = int(sys.argv[1])
        except ValueError:
            print(f"错误: 无效的端口号 '{sys.argv[1]}'")
            sys.exit(1)
    
    # 获取本机 IP
    local_ip = get_local_ip()
    
    # 创建服务器 socket
    server_socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server_socket.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    
    try:
        # 绑定到所有网络接口
        server_socket.bind(('0.0.0.0', port))
        server_socket.listen(5)
        
        print("=" * 60)
        print("TCP 测试服务器已启动")
        print("=" * 60)
        print(f"监听端口: {port}")
        print(f"本机 IP: {local_ip}")
        print()
        print("在 Android NetAssist 中使用以下配置:")
        print(f"  - 协议: TCP Client")
        print(f"  - 远程地址: {local_ip}")
        print(f"  - 端口: {port}")
        print()
        print("等待客户端连接...")
        print("按 Ctrl+C 停止服务器")
        print("=" * 60)
        print()
        
        client_id = 0
        
        while True:
            # 接受客户端连接
            client_socket, client_address = server_socket.accept()
            client_id += 1
            
            # 为每个客户端创建新线程
            client_thread = threading.Thread(
                target=handle_client,
                args=(client_socket, client_address, client_id)
            )
            client_thread.daemon = True
            client_thread.start()
            
    except KeyboardInterrupt:
        print("\n\n服务器正在关闭...")
    except Exception as e:
        print(f"\n错误: {e}")
    finally:
        server_socket.close()
        print("服务器已关闭")

if __name__ == "__main__":
    main()
