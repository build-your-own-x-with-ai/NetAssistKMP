package com.iosdevlog.netassist.socket

import kotlinx.coroutines.flow.Flow

/**
 * Platform-specific TCP client socket implementation.
 */
expect class TcpClientSocket() {
    /**
     * Connects to the specified remote address and port.
     */
    suspend fun connect(address: String, port: Int)
    
    /**
     * Sends data through the socket.
     */
    suspend fun send(data: ByteArray)
    
    /**
     * Receives data from the socket as a Flow.
     */
    fun receive(): Flow<ByteArray>
    
    /**
     * Closes the socket and releases resources.
     */
    fun close()
    
    /**
     * Gets the remote address of the connected socket.
     */
    fun getRemoteAddress(): SocketAddress?
}
