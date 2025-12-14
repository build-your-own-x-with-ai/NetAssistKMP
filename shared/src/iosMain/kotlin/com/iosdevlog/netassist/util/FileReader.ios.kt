package com.iosdevlog.netassist.util

import kotlinx.cinterop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class)
actual object FileReader {
    actual suspend fun readFile(filePath: String): String = withContext(Dispatchers.Default) {
        val fileManager = NSFileManager.defaultManager
        
        // Check if file exists
        if (!fileManager.fileExistsAtPath(filePath)) {
            throw IllegalArgumentException("File not found: $filePath")
        }
        
        // Read file contents
        val nsData = NSData.dataWithContentsOfFile(filePath)
            ?: throw IllegalStateException("Failed to read file: $filePath")
        
        // Convert NSData to String
        val nsString = NSString.create(nsData, NSUTF8StringEncoding)
            ?: throw IllegalStateException("Failed to decode file contents: $filePath")
        
        nsString.toString()
    }
}
