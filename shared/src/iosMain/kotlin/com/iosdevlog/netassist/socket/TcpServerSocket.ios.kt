package com.iosdevlog.netassist.socket

actual class TcpServerSocket {
    actual fun bind(address: String, port: Int) {
        // TODO: Implement iOS TCP server socket binding using NSStream or CFSocket
        throw NotImplementedError("iOS TCP server socket implementation pending")
    }
    
    actual suspend fun accept(): TcpClientSocket {
        // TODO: Implement iOS TCP server socket accept using NSStream or CFSocket
        throw NotImplementedError("iOS TCP server socket implementation pending")
    }
    
    actual fun close() {
        // TODO: Implement iOS TCP server socket close
    }
}
