package com.iosdevlog.netassist.socket

import kotlinx.coroutines.flow.Flow

/**
 * Platform-specific UDP socket implementation.
 */
expect class UdpSocket() {
    /**
     * Binds the socket to the specified address and port.
     */
    fun bind(address: String, port: Int)
    
    /**
     * Sends data to the specified address and port.
     */
    fun send(data: ByteArray, address: String, port: Int)
    
    /**
     * Receives data from the socket as a Flow.
     * Returns pairs of (data, source address).
     */
    fun receive(): Flow<Pair<ByteArray, SocketAddress>>
    
    /**
     * Closes the socket and releases resources.
     */
    fun close()
}

/**
 * Represents a socket address (IP and port).
 */
data class SocketAddress(
    val address: String,
    val port: Int
)
