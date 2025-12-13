package com.iosdevlog.netassist.service

import com.iosdevlog.netassist.model.ConnectionState
import com.iosdevlog.netassist.model.NetworkConfig
import com.iosdevlog.netassist.model.ProtocolType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Property-based tests for TcpServerService
 */
class TcpServerServicePropertyTest {
    
    /**
     * Feature: network-assistant, Property 5: TCP Server listening succeeds with valid configuration
     * Validates: Requirements 3.2
     * 
     * For any valid TCP Server configuration (valid IP and port), starting the connection 
     * should successfully listen on the specified address and port
     */
    @Test
    fun testTcpServerListeningSucceedsWithValidConfiguration() = runBlocking {
        // Run 100 iterations with random valid ports
        repeat(100) {
            // Generate valid port numbers in the range 10000-65535 to avoid privileged ports
            val port = Random.nextInt(10000, 65536)
            
            val config = NetworkConfig(
                protocolType = ProtocolType.TCP_SERVER,
                localAddress = "127.0.0.1",
                localPort = port
            )
            
            val service = TcpServerService()
            
            try {
                // Start the service
                service.start(config)
                
                // Verify that the connection state indicates listening
                withTimeout(1000) {
                    val state = service.connectionState.first()
                    assertTrue(
                        state is ConnectionState.Listening,
                        "TCP Server should be listening with valid configuration on port $port"
                    )
                }
            } finally {
                service.stop()
            }
        }
    }
}
