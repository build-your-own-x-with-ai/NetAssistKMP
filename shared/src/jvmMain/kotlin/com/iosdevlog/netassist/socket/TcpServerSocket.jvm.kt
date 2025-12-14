package com.iosdevlog.netassist.socket

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.ServerSocket

actual class TcpServerSocket {
    private var serverSocket: ServerSocket? = null
    @Volatile
    private var isClosed = false
    
    actual fun bind(address: String, port: Int) {
        isClosed = false
        serverSocket = ServerSocket(port, 50, InetAddress.getByName(address)).apply {
            soTimeout = 1000 // Set 1 second timeout for accept operations
        }
    }
    
    actual suspend fun accept(): TcpClientSocket = withContext(Dispatchers.IO) {
        val serverSocket = this@TcpServerSocket.serverSocket 
            ?: throw IllegalStateException("Server socket not bound")
        
        while (!isClosed && !serverSocket.isClosed) {
            try {
                val clientSocket = serverSocket.accept()
                val tcpClientSocket = TcpClientSocket()
                tcpClientSocket.setSocket(clientSocket)
                return@withContext tcpClientSocket
            } catch (e: java.net.SocketTimeoutException) {
                // Timeout is expected, continue loop to check isClosed flag
                continue
            } catch (e: java.net.SocketException) {
                // Socket closed
                throw IllegalStateException("Server socket closed")
            }
        }
        throw IllegalStateException("Server socket closed")
    }
    
    actual fun close() {
        isClosed = true
        serverSocket?.close()
        serverSocket = null
    }
}
