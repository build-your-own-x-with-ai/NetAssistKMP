package com.iosdevlog.netassist.model

data class NetworkConfig(
    val protocolType: ProtocolType,
    val localAddress: String = "0.0.0.0",
    val localPort: Int = 8080,
    val remoteAddress: String = "",
    val remotePort: Int = 8080
)
