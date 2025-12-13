package com.iosdevlog.netassist.socket

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.Socket

actual class TcpClientSocket {
    private var socket: Socket? = null
    
    actual suspend fun connect(address: String, port: Int) = withContext(Dispatchers.IO) {
        socket = Socket(InetAddress.getByName(address), port)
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
        
        while (!socket.isClosed) {
            val bytesRead = withContext(Dispatchers.IO) {
                inputStream.read(buffer)
            }
            
            if (bytesRead == -1) break
            
            emit(buffer.copyOfRange(0, bytesRead))
        }
    }
    
    actual fun close() {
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
        this.socket = socket
    }
}
