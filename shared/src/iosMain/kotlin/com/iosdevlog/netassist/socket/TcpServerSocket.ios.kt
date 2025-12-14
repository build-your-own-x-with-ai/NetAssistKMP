package com.iosdevlog.netassist.socket

import kotlinx.cinterop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.posix.*
import platform.darwin.*

@OptIn(ExperimentalForeignApi::class)
actual class TcpServerSocket {
    private var serverSocketFd: Int = -1
    private var isBound = false
    
    actual fun bind(address: String, port: Int) {
        // Create TCP socket
        serverSocketFd = socket(AF_INET, SOCK_STREAM, 0)
        if (serverSocketFd < 0) {
            throw IllegalStateException("Failed to create TCP server socket")
        }
        
        // Set socket options to reuse address
        memScoped {
            val optval = alloc<IntVar>()
            optval.value = 1
            setsockopt(
                serverSocketFd,
                SOL_SOCKET,
                SO_REUSEADDR,
                optval.ptr,
                sizeOf<IntVar>().convert()
            )
        }
        
        // Bind socket to address and port
        memScoped {
            val serverAddr = alloc<sockaddr_in>()
            serverAddr.sin_family = AF_INET.convert()
            // Convert port to network byte order (big-endian)
            val portBytes = port.toUShort()
            serverAddr.sin_port = ((portBytes.toInt() shl 8) or (portBytes.toInt() shr 8)).toUShort()
            
            if (address == "0.0.0.0" || address.isEmpty()) {
                serverAddr.sin_addr.s_addr = INADDR_ANY.convert()
            } else {
                inet_pton(AF_INET, address, serverAddr.sin_addr.ptr)
            }
            
            val bindResult = platform.posix.bind(
                serverSocketFd,
                serverAddr.ptr.reinterpret(),
                sizeOf<sockaddr_in>().convert()
            )
            
            if (bindResult < 0) {
                platform.posix.close(serverSocketFd)
                throw IllegalStateException("Failed to bind TCP server socket to $address:$port")
            }
        }
        
        // Listen for connections (backlog of 50)
        val listenResult = listen(serverSocketFd, 50)
        if (listenResult < 0) {
            platform.posix.close(serverSocketFd)
            throw IllegalStateException("Failed to listen on TCP server socket")
        }
        
        isBound = true
    }
    
    actual suspend fun accept(): TcpClientSocket = withContext(Dispatchers.Default) {
        if (!isBound) {
            throw IllegalStateException("Server socket not bound")
        }
        
        memScoped {
            val clientAddr = alloc<sockaddr_in>()
            val addrLen = alloc<socklen_tVar>()
            addrLen.value = sizeOf<sockaddr_in>().convert()
            
            val clientSocketFd = platform.posix.accept(
                serverSocketFd,
                clientAddr.ptr.reinterpret(),
                addrLen.ptr
            )
            
            if (clientSocketFd < 0) {
                throw IllegalStateException("Failed to accept client connection")
            }
            
            // Convert client address to string
            val addrBuffer = ByteArray(INET_ADDRSTRLEN.toInt())
            addrBuffer.usePinned { addrPinned ->
                inet_ntop(
                    AF_INET,
                    clientAddr.sin_addr.ptr,
                    addrPinned.addressOf(0)?.reinterpret(),
                    INET_ADDRSTRLEN.convert()
                )
            }
            val clientIp = addrBuffer.decodeToString().trimEnd('\u0000')
            // Convert port from network byte order to host byte order
            val networkPort = clientAddr.sin_port.toInt()
            val clientPort = ((networkPort shl 8) or (networkPort shr 8)) and 0xFFFF
            
            // Create TcpClientSocket and set its socket
            val tcpClientSocket = TcpClientSocket()
            tcpClientSocket.setSocket(clientSocketFd, clientIp, clientPort)
            tcpClientSocket
        }
    }
    
    actual fun close() {
        if (serverSocketFd >= 0) {
            platform.posix.close(serverSocketFd)
            serverSocketFd = -1
        }
        isBound = false
    }
}
