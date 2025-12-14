package com.iosdevlog.netassist.model

data class NetworkAssistantUiState(
    val protocolType: ProtocolType = ProtocolType.UDP,
    val config: NetworkConfig = NetworkConfig(ProtocolType.UDP),
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val logEntries: List<LogEntry> = emptyList(),
    val sendText: String = "",
    val sendMode: DataMode = DataMode.ASCII,
    val receiveMode: DataMode = DataMode.ASCII,
    val statistics: NetworkStatistics = NetworkStatistics(),
    val receiveSettings: ReceiveSettings = ReceiveSettings(),
    val sendSettings: SendSettings = SendSettings(),
    // UDP remote address for sending
    val udpRemoteAddress: String = "",
    val udpRemotePort: Int = 8080,
    // TCP Server connected clients
    val connectedClients: List<String> = emptyList(),
    val selectedClient: String? = null // null means send to all clients
)
