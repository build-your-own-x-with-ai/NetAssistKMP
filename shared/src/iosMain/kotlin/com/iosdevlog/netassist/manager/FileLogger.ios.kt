package com.iosdevlog.netassist.manager

import kotlinx.cinterop.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
actual class FileLogger actual constructor(filePath: String) {
    private val fileHandle: NSFileHandle?
    private val path: String = filePath
    
    init {
        // Ensure the file exists, create if it doesn't
        val fileManager = NSFileManager.defaultManager
        val nsPath = filePath as NSString
        
        if (!fileManager.fileExistsAtPath(filePath)) {
            // Create empty file
            fileManager.createFileAtPath(
                filePath,
                contents = null,
                attributes = null
            )
        }
        
        // Open file for appending
        fileHandle = NSFileHandle.fileHandleForWritingAtPath(filePath)
        fileHandle?.seekToEndOfFile()
    }
    
    actual suspend fun write(data: String) {
        withContext(Dispatchers.Default) {
            try {
                fileHandle?.let { handle ->
                    val dataWithNewline = "$data\n"
                    val nsData = (dataWithNewline as NSString).dataUsingEncoding(NSUTF8StringEncoding)
                    
                    nsData?.let {
                        handle.writeData(it)
                        handle.synchronizeFile()
                    }
                }
            } catch (e: Exception) {
                // Log error but don't block
                println("Error writing to file: ${e.message}")
            }
        }
    }
    
    actual fun close() {
        try {
            fileHandle?.closeFile()
        } catch (e: Exception) {
            // Ignore close errors
        }
    }
}
