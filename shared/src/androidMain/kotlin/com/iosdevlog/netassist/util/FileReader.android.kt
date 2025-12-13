package com.iosdevlog.netassist.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

actual object FileReader {
    actual suspend fun readFile(filePath: String): String = withContext(Dispatchers.IO) {
        File(filePath).readText()
    }
}
