package com.iosdevlog.netassist.socket

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

actual class TcpClientSocket {
    actual suspend fun connect(address: String, port: Int) {
        // TODO: Implement iOS TCP client socket connect using NSStream or CFSocket
        throw NotImplementedError("iOS TCP client socket implementation pending")
    }
    
    actual suspend fun send(data: ByteArray) {
        // TODO: Implement iOS TCP client socket send using NSStream or CFSocket
        throw NotImplementedError("iOS TCP client socket implementation pending")
    }
    
    actual fun receive(): Flow<ByteArray> = flow {
        // TODO: Implement iOS TCP client socket receive using NSStream or CFSocket
        throw NotImplementedError("iOS TCP client socket implementation pending")
    }
    
    actual fun close() {
        // TODO: Implement iOS TCP client socket close
    }
    
    actual fun getRemoteAddress(): SocketAddress? {
        // TODO: Implement iOS TCP client socket getRemoteAddress
        return null
    }
}
