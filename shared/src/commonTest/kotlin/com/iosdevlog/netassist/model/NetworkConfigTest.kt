package com.iosdevlog.netassist.model

import kotlin.test.Test
import kotlin.test.assertEquals

class NetworkConfigTest {
    
    @Test
    fun testNetworkConfigCreation() {
        val config = NetworkConfig(
            protocolType = ProtocolType.UDP,
            localAddress = "192.168.1.1",
            localPort = 9000
        )
        
        assertEquals(ProtocolType.UDP, config.protocolType)
        assertEquals("192.168.1.1", config.localAddress)
        assertEquals(9000, config.localPort)
    }
    
    @Test
    fun testNetworkConfigDefaults() {
        val config = NetworkConfig(protocolType = ProtocolType.TCP_SERVER)
        
        assertEquals("0.0.0.0", config.localAddress)
        assertEquals(8080, config.localPort)
        assertEquals("", config.remoteAddress)
        assertEquals(8080, config.remotePort)
    }
}
