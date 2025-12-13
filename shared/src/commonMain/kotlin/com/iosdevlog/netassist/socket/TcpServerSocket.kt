package com.iosdevlog.netassist.socket

/**
 * Platform-specific TCP server socket implementation.
 */
expect class TcpServerSocket() {
    /**
     * Binds the server socket to the specified address and port.
     */
    fun bind(address: String, port: Int)
    
    /**
     * Accepts an incoming client connection.
     * This is a suspending function that waits for a client to connect.
     */
    suspend fun accept(): TcpClientSocket
    
    /**
     * Closes the server socket and releases resources.
     */
    fun close()
}
