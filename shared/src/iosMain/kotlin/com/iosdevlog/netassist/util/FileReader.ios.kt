package com.iosdevlog.netassist.util

actual object FileReader {
    actual suspend fun readFile(filePath: String): String {
        // TODO: Implement iOS file reading
        throw NotImplementedError("iOS file reading implementation pending")
    }
}
