package com.iosdevlog.netassist.socket

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.Socket

actual class TcpClientSocket {
    private var socket: Socket? = null
    @Volatile
    private var isClosed = false
    
    actual suspend fun connect(address: String, port: Int) = withContext(Dispatchers.IO) {
        isClosed = false
        socket = Socket(InetAddress.getByName(address), port).apply {
            soTimeout = 1000 // Set 1 second timeout for read operations
        }
    }
    
    actual suspend fun send(data: ByteArray) = withContext(Dispatchers.IO) {
        val socket = this@TcpClientSocket.socket 
            ?: throw IllegalStateException("Socket not connected")
        socket.getOutputStream().write(data)
        socket.getOutputStream().flush()
    }
    
    actual fun receive(): Flow<ByteArray> = flow {
        val socket = this@TcpClientSocket.socket 
            ?: throw IllegalStateException("Socket not connected")
        
        val inputStream = socket.getInputStream()
        val buffer = ByteArray(8192)
        
        while (!isClosed && !socket.isClosed) {
            try {
                val bytesRead = withContext(Dispatchers.IO) {
                    inputStream.read(buffer)
                }
                
                if (bytesRead == -1) break
                
                emit(buffer.copyOfRange(0, bytesRead))
            } catch (e: java.net.SocketTimeoutException) {
                // Timeout is expected, continue loop to check isClosed flag
                continue
            } catch (e: java.net.SocketException) {
                // Socket closed, exit loop
                break
            }
        }
    }
    
    actual fun close() {
        isClosed = true
        socket?.close()
        socket = null
    }
    
    actual fun getRemoteAddress(): SocketAddress? {
        val socket = this.socket ?: return null
        val inetAddress = socket.inetAddress ?: return null
        return SocketAddress(
            inetAddress.hostAddress ?: "",
            socket.port
        )
    }
    
    // Internal method for TcpServerSocket to set the socket
    internal fun setSocket(socket: Socket) {
        isClosed = false
        this.socket = socket.apply {
            soTimeout = 1000 // Set 1 second timeout for read operations
        }
    }
}
