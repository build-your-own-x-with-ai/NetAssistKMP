package com.iosdevlog.netassist.manager

actual class FileLogger actual constructor(filePath: String) {
    actual suspend fun write(data: String) {
        // TODO: Implement iOS file writing
        throw NotImplementedError("iOS file logging implementation pending")
    }
    
    actual fun close() {
        // TODO: Implement iOS file close
    }
}
