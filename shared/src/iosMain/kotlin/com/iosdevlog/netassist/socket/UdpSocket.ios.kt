package com.iosdevlog.netassist.socket

import kotlinx.cinterop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import platform.posix.*
import platform.darwin.*

@OptIn(ExperimentalForeignApi::class)
actual class UdpSocket {
    private var socketFd: Int = -1
    private var isBound = false
    
    actual fun bind(address: String, port: Int) {
        // Create UDP socket
        socketFd = socket(AF_INET, SOCK_DGRAM, 0)
        if (socketFd < 0) {
            throw IllegalStateException("Failed to create UDP socket")
        }
        
        // Set socket to non-blocking mode
        val flags = fcntl(socketFd, F_GETFL, 0)
        fcntl(socketFd, F_SETFL, flags or O_NONBLOCK)
        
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
                socketFd,
                serverAddr.ptr.reinterpret(),
                sizeOf<sockaddr_in>().convert()
            )
            
            if (bindResult < 0) {
                platform.posix.close(socketFd)
                throw IllegalStateException("Failed to bind UDP socket to $address:$port")
            }
        }
        
        isBound = true
    }
    
    actual fun send(data: ByteArray, address: String, port: Int) {
        if (!isBound) {
            throw IllegalStateException("Socket not bound")
        }
        
        memScoped {
            val destAddr = alloc<sockaddr_in>()
            destAddr.sin_family = AF_INET.convert()
            // Convert port to network byte order (big-endian)
            val portBytes = port.toUShort()
            destAddr.sin_port = ((portBytes.toInt() shl 8) or (portBytes.toInt() shr 8)).toUShort()
            inet_pton(AF_INET, address, destAddr.sin_addr.ptr)
            
            data.usePinned { pinned ->
                val sent = sendto(
                    socketFd,
                    pinned.addressOf(0),
                    data.size.convert(),
                    0,
                    destAddr.ptr.reinterpret(),
                    sizeOf<sockaddr_in>().convert()
                )
                
                if (sent < 0) {
                    throw IllegalStateException("Failed to send UDP data")
                }
            }
        }
    }
    
    actual fun receive(): Flow<Pair<ByteArray, SocketAddress>> = flow {
        if (!isBound) {
            throw IllegalStateException("Socket not bound")
        }
        
        var shouldContinue = true
        while (isBound && socketFd >= 0 && shouldContinue) {
            withContext(Dispatchers.Default) {
                memScoped {
                    val buffer = ByteArray(65536)
                    val senderAddr = alloc<sockaddr_in>()
                    val addrLen = alloc<socklen_tVar>()
                    addrLen.value = sizeOf<sockaddr_in>().convert()
                    
                    buffer.usePinned { pinned ->
                        val received = recvfrom(
                            socketFd,
                            pinned.addressOf(0),
                            buffer.size.convert(),
                            0,
                            senderAddr.ptr.reinterpret(),
                            addrLen.ptr
                        )
                        
                        if (received > 0) {
                            val data = buffer.copyOfRange(0, received.toInt())
                            
                            // Convert sender address to string
                            val addrBuffer = ByteArray(INET_ADDRSTRLEN.toInt())
                            addrBuffer.usePinned { addrPinned ->
                                inet_ntop(
                                    AF_INET,
                                    senderAddr.sin_addr.ptr,
                                    addrPinned.addressOf(0)?.reinterpret(),
                                    INET_ADDRSTRLEN.convert()
                                )
                            }
                            val senderIp = addrBuffer.decodeToString().trimEnd('\u0000')
                            // Convert port from network byte order to host byte order
                            val networkPort = senderAddr.sin_port.toInt()
                            val senderPort = ((networkPort shl 8) or (networkPort shr 8)) and 0xFFFF
                            
                            emit(Pair(data, SocketAddress(senderIp, senderPort)))
                        } else if (received < 0) {
                            val error = errno
                            if (error != EAGAIN && error != EWOULDBLOCK) {
                                // Real error occurred
                                shouldContinue = false
                            } else {
                                // EAGAIN/EWOULDBLOCK means no data available, continue
                                kotlinx.coroutines.delay(10)
                            }
                        }
                    }
                }
            }
        }
    }
    
    actual fun close() {
        if (socketFd >= 0) {
            platform.posix.close(socketFd)
            socketFd = -1
        }
        isBound = false
    }
}
