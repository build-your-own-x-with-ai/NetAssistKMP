package com.iosdevlog.netassist.socket

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.ServerSocket

actual class TcpServerSocket {
    private var serverSocket: ServerSocket? = null
    
    actual fun bind(address: String, port: Int) {
        serverSocket = ServerSocket(port, 50, InetAddress.getByName(address))
    }
    
    actual suspend fun accept(): TcpClientSocket = withContext(Dispatchers.IO) {
        val serverSocket = this@TcpServerSocket.serverSocket 
            ?: throw IllegalStateException("Server socket not bound")
        
        val clientSocket = serverSocket.accept()
        val tcpClientSocket = TcpClientSocket()
        tcpClientSocket.setSocket(clientSocket)
        tcpClientSocket
    }
    
    actual fun close() {
        serverSocket?.close()
        serverSocket = null
    }
}
