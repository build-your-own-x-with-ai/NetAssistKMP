package com.iosdevlog.netassist.util

/**
 * Platform-specific file reader for reading file contents.
 */
expect object FileReader {
    /**
     * Reads the entire contents of a file as a string.
     */
    suspend fun readFile(filePath: String): String
}
