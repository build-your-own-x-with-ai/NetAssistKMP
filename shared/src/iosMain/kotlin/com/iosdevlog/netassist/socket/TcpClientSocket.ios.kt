package com.iosdevlog.netassist.socket

import kotlinx.cinterop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import platform.posix.*
import platform.darwin.*

@OptIn(ExperimentalForeignApi::class)
actual class TcpClientSocket {
    private var socketFd: Int = -1
    private var isConnected = false
    private var remoteAddress: SocketAddress? = null
    
    actual suspend fun connect(address: String, port: Int) = withContext(Dispatchers.Default) {
        // Create TCP socket
        socketFd = socket(AF_INET, SOCK_STREAM, 0)
        if (socketFd < 0) {
            throw IllegalStateException("Failed to create TCP client socket")
        }
        
        // Connect to server
        memScoped {
            val serverAddr = alloc<sockaddr_in>()
            serverAddr.sin_family = AF_INET.convert()
            // Convert port to network byte order (big-endian)
            val portBytes = port.toUShort()
            serverAddr.sin_port = ((portBytes.toInt() shl 8) or (portBytes.toInt() shr 8)).toUShort()
            inet_pton(AF_INET, address, serverAddr.sin_addr.ptr)
            
            val connectResult = platform.posix.connect(
                socketFd,
                serverAddr.ptr.reinterpret(),
                sizeOf<sockaddr_in>().convert()
            )
            
            if (connectResult < 0) {
                platform.posix.close(socketFd)
                throw IllegalStateException("Failed to connect to $address:$port")
            }
        }
        
        isConnected = true
        remoteAddress = SocketAddress(address, port)
    }
    
    actual suspend fun send(data: ByteArray) = withContext(Dispatchers.Default) {
        if (!isConnected) {
            throw IllegalStateException("Socket not connected")
        }
        
        data.usePinned { pinned ->
            val sent = platform.posix.send(socketFd, pinned.addressOf(0), data.size.convert(), 0)
            if (sent < 0) {
                throw IllegalStateException("Failed to send TCP data")
            }
        }
    }
    
    actual fun receive(): Flow<ByteArray> = flow {
        if (!isConnected) {
            throw IllegalStateException("Socket not connected")
        }
        
        try {
            // Set socket to non-blocking mode
            val flags = fcntl(socketFd, F_GETFL, 0)
            fcntl(socketFd, F_SETFL, flags or O_NONBLOCK)
            
            var shouldContinue = true
            while (isConnected && socketFd >= 0 && shouldContinue) {
                try {
                    withContext(Dispatchers.Default) {
                        val buffer = ByteArray(8192)
                        buffer.usePinned { pinned ->
                            val received = recv(socketFd, pinned.addressOf(0), buffer.size.convert(), 0)
                            
                            if (received > 0) {
                                val data = buffer.copyOfRange(0, received.toInt())
                                emit(data)
                            } else if (received == 0L) {
                                // Connection closed by peer
                                isConnected = false
                                shouldContinue = false
                            } else {
                                val error = errno
                                if (error != EAGAIN && error != EWOULDBLOCK) {
                                    // Real error occurred
                                    isConnected = false
                                    shouldContinue = false
                                } else {
                                    // No data available, wait a bit
                                    kotlinx.coroutines.delay(10)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Log error but don't crash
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
    
    actual fun close() {
        if (socketFd >= 0) {
            platform.posix.close(socketFd)
            socketFd = -1
        }
        isConnected = false
        remoteAddress = null
    }
    
    actual fun getRemoteAddress(): SocketAddress? {
        return remoteAddress
    }
    
    // Internal method used by TcpServerSocket to set an accepted socket
    internal fun setSocket(fd: Int, address: String, port: Int) {
        socketFd = fd
        isConnected = true
        remoteAddress = SocketAddress(address, port)
    }
}
