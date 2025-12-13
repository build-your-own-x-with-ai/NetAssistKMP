package com.iosdevlog.netassist.manager

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedWriter
import java.io.FileWriter

actual class FileLogger actual constructor(filePath: String) {
    private val writer: BufferedWriter = BufferedWriter(FileWriter(filePath, true))
    
    actual suspend fun write(data: String) = withContext(Dispatchers.IO) {
        try {
            writer.write(data)
            writer.newLine()
            writer.flush()
        } catch (e: Exception) {
            // Log error but don't block
            println("Error writing to file: ${e.message}")
        }
    }
    
    actual fun close() {
        try {
            writer.close()
        } catch (e: Exception) {
            // Ignore close errors
        }
    }
}
