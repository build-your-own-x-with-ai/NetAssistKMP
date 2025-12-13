package com.iosdevlog.netassist

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform