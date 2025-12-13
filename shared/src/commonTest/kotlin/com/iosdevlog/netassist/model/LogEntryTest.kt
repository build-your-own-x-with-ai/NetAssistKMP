package com.iosdevlog.netassist.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class LogEntryTest {
    
    @Test
    fun testLogEntryCreation() {
        val timestamp = kotlin.time.Instant.parse("2024-01-15T10:30:45.123Z")
        val entry = LogEntry(
            timestamp = timestamp,
            direction = Direction.SEND,
            data = "Hello World",
            address = "192.168.1.100"
        )
        
        assertEquals(timestamp, entry.timestamp)
        assertEquals(Direction.SEND, entry.direction)
        assertEquals("Hello World", entry.data)
        assertEquals("192.168.1.100", entry.address)
    }
    
    @Test
    fun testLogEntryWithoutAddress() {
        val timestamp = kotlin.time.Instant.parse("2024-01-15T10:30:45.123Z")
        val entry = LogEntry(
            timestamp = timestamp,
            direction = Direction.SYSTEM,
            data = "Connection established"
        )
        
        assertEquals(null, entry.address)
    }
    
    @Test
    fun testTimestampFormatting() {
        val timestamp = kotlin.time.Instant.parse("2024-01-15T10:30:45.123Z")
        val timestampString = timestamp.toString()
        
        assertTrue(timestampString.contains("2024"))
        assertTrue(timestampString.contains("10:30:45"))
    }
}
