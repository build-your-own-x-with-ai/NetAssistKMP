package com.iosdevlog.netassist.manager

import com.iosdevlog.netassist.model.Direction
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

/**
 * Property-based tests for LogManager
 */
@OptIn(ExperimentalTime::class)
class LogManagerPropertyTest {
    
    /**
     * Feature: network-assistant, Property 17: Timestamp format is consistent
     * Validates: Requirements 6.1
     * 
     * For any log entry, the timestamp should match the format [YYYY-MM-DD HH:MM:SS.mmm]
     */
    @Test
    fun testTimestampFormatIsConsistent() {
        val logManager = LogManager()
        
        // Run 100 iterations
        repeat(100) {
            // Add a log entry
            logManager.addLogEntry(Direction.SEND, "Test data $it")
            
            // Get the last entry
            val entry = logManager.logEntries.last()
            
            // Format the timestamp
            val formatted = logManager.formatTimestamp(entry.timestamp)
            
            // Verify format: YYYY-MM-DD HH:MM:SS.mmm
            // Pattern: 4 digits - 2 digits - 2 digits space 2 digits : 2 digits : 2 digits . 3 digits
            val timestampRegex = Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{3}$""")
            
            assertTrue(
                timestampRegex.matches(formatted),
                "Timestamp format should match YYYY-MM-DD HH:MM:SS.mmm, got: $formatted"
            )
            
            // Verify the formatted log entry also contains the timestamp in brackets
            val formattedEntry = logManager.formatLogEntry(entry)
            assertTrue(
                formattedEntry.startsWith("[") && formattedEntry.contains("]"),
                "Formatted log entry should contain timestamp in brackets"
            )
        }
    }
    
    /**
     * Feature: network-assistant, Property 19: Log size is bounded
     * Validates: Requirements 6.5
     * 
     * For any sequence of log entries, when the count exceeds 10000, 
     * the oldest entries should be removed to maintain the limit
     */
    @Test
    fun testLogSizeIsBounded() {
        val maxEntries = 10000
        val logManager = LogManager(maxLogEntries = maxEntries)
        
        // Add more than maxEntries
        val entriesToAdd = maxEntries + 100
        
        for (i in 0 until entriesToAdd) {
            logManager.addLogEntry(Direction.SEND, "Test data $i")
        }
        
        // Verify the log size is bounded
        assertTrue(
            logManager.getLogCount() == maxEntries,
            "Log size should be bounded to $maxEntries, got: ${logManager.getLogCount()}"
        )
        
        // Verify oldest entries were removed (first entry should be entry 100, not entry 0)
        val firstEntry = logManager.logEntries.first()
        assertTrue(
            firstEntry.data == "Test data 100",
            "Oldest entries should be removed, first entry should be 'Test data 100', got: ${firstEntry.data}"
        )
        
        // Verify newest entries are retained
        val lastEntry = logManager.logEntries.last()
        assertTrue(
            lastEntry.data == "Test data ${entriesToAdd - 1}",
            "Newest entries should be retained, last entry should be 'Test data ${entriesToAdd - 1}', got: ${lastEntry.data}"
        )
    }
}
