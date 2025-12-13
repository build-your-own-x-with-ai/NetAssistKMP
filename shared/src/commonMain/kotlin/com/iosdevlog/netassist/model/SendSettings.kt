package com.iosdevlog.netassist.model

data class SendSettings(
    val autoParseFile: Boolean = false,
    val atCommandAutoReturn: Boolean = false,
    val autoSendCheckPosition: Boolean = false,
    val cyclicSendEnabled: Boolean = false,
    val cyclicSendInterval: Int = 1000
)
