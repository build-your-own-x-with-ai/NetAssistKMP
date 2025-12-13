package com.iosdevlog.netassist.model

import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
data class LogEntry(
    val timestamp: kotlin.time.Instant,
    val direction: Direction,
    val data: String,
    val address: String? = null
)
