package com.iosdevlog.netassist.manager

/**
 * Platform-specific file logger for saving received data to files.
 */
expect class FileLogger(filePath: String) {
    /**
     * Writes data to the file.
     */
    suspend fun write(data: String)
    
    /**
     * Closes the file logger and releases resources.
     */
    fun close()
}
