package com.iosdevlog.netassist.manager

import com.iosdevlog.netassist.model.Direction
import com.iosdevlog.netassist.model.LogEntry
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class LogManager(
    private val maxLogEntries: Int = 10000
) {
    private val _logEntries = mutableListOf<LogEntry>()
    val logEntries: List<LogEntry> get() = _logEntries.toList()
    
    /**
     * Adds a log entry with the current timestamp.
     */
    fun addLogEntry(direction: Direction, data: String, address: String? = null) {
        val entry = LogEntry(
            timestamp = kotlin.time.Clock.System.now(),
            direction = direction,
            data = data,
            address = address
        )
        
        _logEntries.add(entry)
        
        // Maintain size limit
        if (_logEntries.size > maxLogEntries) {
            _logEntries.removeAt(0)
        }
    }
    
    /**
     * Formats a log entry with timestamp and optional mode indicators.
     */
    fun formatLogEntry(entry: LogEntry, showModeFormat: Boolean = true): String {
        val timestamp = formatTimestamp(entry.timestamp)
        val direction = when (entry.direction) {
            Direction.SEND -> "SEND"
            Direction.RECEIVE -> "RECV"
            Direction.SYSTEM -> "SYS"
        }
        
        val prefix = if (showModeFormat) "[$timestamp] $direction" else "[$timestamp]"
        val addressPart = entry.address?.let { " from $it" } ?: ""
        
        return "$prefix$addressPart: ${entry.data}"
    }
    
    /**
     * Formats a timestamp in the format [YYYY-MM-DD HH:MM:SS.mmm]
     */
    fun formatTimestamp(instant: kotlin.time.Instant): String {
        // Convert to ISO string and format
        val isoString = instant.toString()
        
        // Parse ISO format: 2024-01-15T10:30:45.123Z
        // Target format: 2024-01-15 10:30:45.123
        return isoString
            .replace("T", " ")
            .replace("Z", "")
            .substringBefore(".")
            .let { base ->
                val millis = isoString.substringAfter(".").substringBefore("Z").take(3).padEnd(3, '0')
                "$base.$millis"
            }
    }
    
    /**
     * Clears all log entries.
     */
    fun clearLog() {
        _logEntries.clear()
    }
    
    /**
     * Gets the current number of log entries.
     */
    fun getLogCount(): Int = _logEntries.size
}
