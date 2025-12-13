package com.iosdevlog.netassist.manager

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-based tests for StatisticsManager
 */
class StatisticsManagerPropertyTest {
    
    /**
     * Feature: network-assistant, Property 26: RX counter increments by received bytes
     * Validates: Requirements 9.1
     * 
     * For any received data, the RX counter should increase by exactly 
     * the number of bytes received
     */
    @Test
    fun testRxCounterIncrementsCorrectly() {
        // Run 100 iterations
        repeat(100) {
            val statsManager = StatisticsManager()
            
            // Generate random byte counts
            val byteCounts = List(10) { Random.nextInt(1, 1000) }
            
            var expectedTotal = 0L
            
            for (byteCount in byteCounts) {
                statsManager.incrementRxBytes(byteCount)
                expectedTotal += byteCount
                
                // Verify the counter matches expected
                assertEquals(
                    expectedTotal,
                    statsManager.statistics.rxBytes,
                    "RX counter should increment by exactly the number of bytes received"
                )
            }
        }
    }
    
    /**
     * Feature: network-assistant, Property 27: TX counter increments by sent bytes
     * Validates: Requirements 9.2
     * 
     * For any sent data, the TX counter should increase by exactly 
     * the number of bytes sent
     */
    @Test
    fun testTxCounterIncrementsCorrectly() {
        // Run 100 iterations
        repeat(100) {
            val statsManager = StatisticsManager()
            
            // Generate random byte counts
            val byteCounts = List(10) { Random.nextInt(1, 1000) }
            
            var expectedTotal = 0L
            
            for (byteCount in byteCounts) {
                statsManager.incrementTxBytes(byteCount)
                expectedTotal += byteCount
                
                // Verify the counter matches expected
                assertEquals(
                    expectedTotal,
                    statsManager.statistics.txBytes,
                    "TX counter should increment by exactly the number of bytes sent"
                )
            }
        }
    }
    
    /**
     * Feature: network-assistant, Property 28: Statistics reset zeros counters
     * Validates: Requirements 9.3
     * 
     * For any RX and TX counter values, clicking reset statistics 
     * should set both counters to zero
     */
    @Test
    fun testStatisticsResetZerosCounters() {
        // Run 100 iterations
        repeat(100) {
            val statsManager = StatisticsManager()
            
            // Add random amounts to both counters
            val rxBytes = Random.nextInt(1000, 10000)
            val txBytes = Random.nextInt(1000, 10000)
            
            statsManager.incrementRxBytes(rxBytes)
            statsManager.incrementTxBytes(txBytes)
            
            // Verify counters have values
            val statsBefore = statsManager.statistics
            assertEquals(rxBytes.toLong(), statsBefore.rxBytes)
            assertEquals(txBytes.toLong(), statsBefore.txBytes)
            
            // Reset statistics
            statsManager.reset()
            
            // Verify both counters are zero
            val statsAfter = statsManager.statistics
            assertEquals(
                0L,
                statsAfter.rxBytes,
                "RX counter should be zero after reset"
            )
            assertEquals(
                0L,
                statsAfter.txBytes,
                "TX counter should be zero after reset"
            )
        }
    }
}
