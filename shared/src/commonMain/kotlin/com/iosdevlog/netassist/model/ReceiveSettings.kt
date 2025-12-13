package com.iosdevlog.netassist.model

data class ReceiveSettings(
    val showLogInModeFormat: Boolean = true,
    val autoLineBreak: Boolean = true,
    val saveToFile: Boolean = false,
    val filePath: String = ""
)
