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
 * Property-based tests for UdpService
 */
class UdpServicePropertyTest {
    
    /**
     * Feature: network-assistant, Property 4: UDP binding succeeds with valid configuration
     * Validates: Requirements 3.1
     * 
     * For any valid UDP configuration (valid IP and port), starting the connection 
     * should successfully bind to the specified address and port
     */
    @Test
    fun testUdpBindingSucceedsWithValidConfiguration() = runBlocking {
        // Run 100 iterations with random valid ports
        repeat(100) {
            // Generate valid port numbers in the range 10000-65535 to avoid privileged ports
            val port = Random.nextInt(10000, 65536)
            
            val config = NetworkConfig(
                protocolType = ProtocolType.UDP,
                localAddress = "127.0.0.1",
                localPort = port
            )
            
            val service = UdpService()
            
            try {
                // Start the service
                service.start(config)
                
                // Verify that the connection state indicates success
                // The service should either be in Connected or Listening state
                withTimeout(1000) {
                    val state = service.connectionState.first()
                    assertTrue(
                        state is ConnectionState.Connected || state is ConnectionState.Listening,
                        "UDP service should bind successfully with valid configuration on port $port"
                    )
                }
            } finally {
                service.stop()
            }
        }
    }
    
    /**
     * Feature: network-assistant, Property 7: Stop releases network resources
     * Validates: Requirements 3.4
     * 
     * For any active connection, stopping the connection should close the socket 
     * and release all network resources
     */
    @Test
    fun testStopReleasesNetworkResources() = runBlocking {
        // Run 100 iterations with random valid ports
        repeat(100) {
            val port = Random.nextInt(10000, 65536)
            
            val config = NetworkConfig(
                protocolType = ProtocolType.UDP,
                localAddress = "127.0.0.1",
                localPort = port
            )
            
            val service = UdpService()
            
            // Start the service
            service.start(config)
            
            // Verify it's running
            withTimeout(1000) {
                val state = service.connectionState.first()
                assertTrue(
                    state is ConnectionState.Connected || state is ConnectionState.Listening,
                    "Service should be running before stop"
                )
            }
            
            // Stop the service
            service.stop()
            
            // Verify that we can bind to the same port again (resources were released)
            val service2 = UdpService()
            try {
                service2.start(config)
                
                withTimeout(1000) {
                    val state = service2.connectionState.first()
                    assertTrue(
                        state is ConnectionState.Connected || state is ConnectionState.Listening,
                        "Should be able to bind to port $port after previous service stopped (resources released)"
                    )
                }
            } finally {
                service2.stop()
            }
        }
    }
}
