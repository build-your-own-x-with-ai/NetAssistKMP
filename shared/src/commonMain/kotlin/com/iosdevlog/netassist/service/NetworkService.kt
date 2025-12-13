package com.iosdevlog.netassist.service

import com.iosdevlog.netassist.model.ConnectionState
import com.iosdevlog.netassist.model.NetworkConfig
import com.iosdevlog.netassist.model.ReceivedData
import kotlinx.coroutines.flow.Flow

/**
 * Common interface for all network services (UDP, TCP Server, TCP Client).
 */
interface NetworkService {
    /**
     * Starts the network service with the given configuration.
     */
    suspend fun start(config: NetworkConfig)
    
    /**
     * Stops the network service and releases resources.
     */
    suspend fun stop()
    
    /**
     * Sends data through the network connection.
     */
    suspend fun send(data: ByteArray)
    
    /**
     * Flow of received data from the network.
     */
    val receivedData: Flow<ReceivedData>
    
    /**
     * Flow of connection state changes.
     */
    val connectionState: Flow<ConnectionState>
}
