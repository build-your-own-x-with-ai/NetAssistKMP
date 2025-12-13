package com.iosdevlog.netassist.model

import kotlin.test.Test
import kotlin.test.assertEquals

class NetworkStatisticsTest {
    
    @Test
    fun testNetworkStatisticsDefaults() {
        val stats = NetworkStatistics()
        
        assertEquals(0L, stats.rxBytes)
        assertEquals(0L, stats.txBytes)
    }
    
    @Test
    fun testNetworkStatisticsIncrement() {
        val stats = NetworkStatistics(rxBytes = 100, txBytes = 200)
        val updated = stats.copy(rxBytes = stats.rxBytes + 50, txBytes = stats.txBytes + 75)
        
        assertEquals(150L, updated.rxBytes)
        assertEquals(275L, updated.txBytes)
    }
    
    @Test
    fun testNetworkStatisticsReset() {
        val stats = NetworkStatistics(rxBytes = 1000, txBytes = 2000)
        val reset = stats.copy(rxBytes = 0, txBytes = 0)
        
        assertEquals(0L, reset.rxBytes)
        assertEquals(0L, reset.txBytes)
    }
}
