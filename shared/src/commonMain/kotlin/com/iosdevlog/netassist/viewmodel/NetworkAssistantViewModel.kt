package com.iosdevlog.netassist.viewmodel

import com.iosdevlog.netassist.manager.FileLogger
import com.iosdevlog.netassist.manager.LogManager
import com.iosdevlog.netassist.manager.StatisticsManager
import com.iosdevlog.netassist.model.ConnectionState
import com.iosdevlog.netassist.model.DataMode
import com.iosdevlog.netassist.model.Direction
import com.iosdevlog.netassist.model.NetworkAssistantUiState
import com.iosdevlog.netassist.model.NetworkConfig
import com.iosdevlog.netassist.model.ProtocolType
import com.iosdevlog.netassist.model.ReceiveSettings
import com.iosdevlog.netassist.service.NetworkService
import com.iosdevlog.netassist.service.TcpClientService
import com.iosdevlog.netassist.service.TcpServerService
import com.iosdevlog.netassist.service.UdpService
import com.iosdevlog.netassist.util.decodeAscii
import com.iosdevlog.netassist.util.decodeHex
import com.iosdevlog.netassist.util.encodeAscii
import com.iosdevlog.netassist.util.encodeHex
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NetworkAssistantViewModel {
    // 全局异常处理器
    private val exceptionHandler = CoroutineExceptionHandler { _, exception ->
        println("ViewModel caught exception: ${exception.message}")
        exception.printStackTrace()
        logManager.addLogEntry(
            Direction.SYSTEM,
            "Error: ${exception.message ?: "Unknown error"}"
        )
        updateUiState()
    }
    private val _uiState = MutableStateFlow(NetworkAssistantUiState())
    val uiState: StateFlow<NetworkAssistantUiState> = _uiState.asStateFlow()
    
    private val logManager = LogManager()
    private val statisticsManager = StatisticsManager()
    private var currentService: NetworkService? = null
    private var fileLogger: FileLogger? = null
    
    private val viewModelScope = CoroutineScope(Dispatchers.Default + exceptionHandler)
    private var receiveJob: Job? = null
    private var stateJob: Job? = null
    
    fun selectProtocol(protocol: ProtocolType) {
        val newConfig = when (protocol) {
            ProtocolType.UDP -> NetworkConfig(
                protocolType = protocol,
                localAddress = "0.0.0.0",
                localPort = 8080
            )
            ProtocolType.TCP_SERVER -> NetworkConfig(
                protocolType = protocol,
                localAddress = "0.0.0.0",
                localPort = 8080
            )
            ProtocolType.TCP_CLIENT -> NetworkConfig(
                protocolType = protocol,
                remoteAddress = "127.0.0.1",
                remotePort = 8080
            )
        }
        
        logManager.addLogEntry(
            Direction.SYSTEM,
            "Switched to ${protocol.name.replace("_", " ")} mode"
        )
        
        _uiState.update { it.copy(protocolType = protocol, config = newConfig) }
        updateUiState()
    }
    
    fun updateConfig(config: NetworkConfig) {
        logManager.addLogEntry(
            Direction.SYSTEM,
            "Configuration updated: ${config.protocolType.name} - " +
            if (config.protocolType == ProtocolType.TCP_CLIENT) {
                "${config.remoteAddress}:${config.remotePort}"
            } else {
                "${config.localAddress}:${config.localPort}"
            }
        )
        _uiState.update { it.copy(config = config) }
        updateUiState()
    }
    
    fun startConnection() {
        viewModelScope.launch {
            try {
                // Stop any existing connection first
                if (currentService != null) {
                    try {
                        currentService?.stop()
                    } catch (e: Exception) {
                        println("Error stopping existing service: ${e.message}")
                    }
                    receiveJob?.cancel()
                    receiveJob = null
                    stateJob?.cancel()
                    stateJob = null
                    currentService = null
                }
                
                val config = _uiState.value.config
                
                // Create appropriate service
                currentService = when (config.protocolType) {
                    ProtocolType.UDP -> UdpService()
                    ProtocolType.TCP_SERVER -> TcpServerService()
                    ProtocolType.TCP_CLIENT -> TcpClientService()
                }
                
                // Log connection attempt with details
                val connectionDetails = when (config.protocolType) {
                    ProtocolType.UDP -> "UDP on ${config.localAddress}:${config.localPort}"
                    ProtocolType.TCP_SERVER -> "TCP Server on ${config.localAddress}:${config.localPort}"
                    ProtocolType.TCP_CLIENT -> "TCP Client to ${config.remoteAddress}:${config.remotePort}"
                }
                logManager.addLogEntry(
                    Direction.SYSTEM,
                    "Starting $connectionDetails..."
                )
                updateUiState()
                
                // Start the service
                currentService?.start(config)
                
                // Subscribe to received data
                receiveJob = viewModelScope.launch {
                    currentService?.receivedData?.collect { receivedData ->
                        // Decode based on receive mode
                        var decodedData = when (_uiState.value.receiveMode) {
                            DataMode.ASCII -> decodeAscii(receivedData.data)
                            DataMode.HEX -> decodeHex(receivedData.data)
                        }
                        
                        // Add auto line break if enabled
                        if (_uiState.value.receiveSettings.autoLineBreak) {
                            decodedData += "\n"
                        }
                        
                        // Add to log
                        logManager.addLogEntry(
                            Direction.RECEIVE,
                            decodedData,
                            "${receivedData.sourceAddress}:${receivedData.sourcePort}"
                        )
                        
                        // Update statistics
                        statisticsManager.incrementRxBytes(receivedData.data.size)
                        
                        // Save to file if enabled
                        if (_uiState.value.receiveSettings.saveToFile) {
                            fileLogger?.write(decodedData)
                        }
                        
                        updateUiState()
                    }
                }
                
                // Subscribe to connection state
                stateJob = viewModelScope.launch {
                    currentService?.connectionState?.collect { state ->
                        _uiState.update { it.copy(connectionState = state) }
                        
                        // Log state changes
                        val stateMessage = when (state) {
                            is ConnectionState.Connected -> "Connected"
                            is ConnectionState.Connecting -> "Connecting..."
                            is ConnectionState.Disconnected -> "Disconnected"
                            is ConnectionState.Listening -> "Listening on port ${state.port}"
                            is ConnectionState.Error -> "Error: ${state.message}"
                        }
                        logManager.addLogEntry(Direction.SYSTEM, stateMessage)
                        updateUiState()
                    }
                }
                
                // Subscribe to TCP Server client list
                if (currentService is TcpServerService) {
                    viewModelScope.launch {
                        (currentService as TcpServerService).connectedClientsList.collect { clients ->
                            _uiState.update { it.copy(connectedClients = clients) }
                        }
                    }
                }
                
                updateUiState()
            } catch (e: Exception) {
                logManager.addLogEntry(
                    Direction.SYSTEM,
                    "Error: ${e.message ?: "Unknown error"}"
                )
                updateUiState()
            }
        }
    }
    
    fun stopConnection() {
        viewModelScope.launch {
            try {
                // Stop the service first (this will update connection state to Disconnected)
                currentService?.stop()
                
                // Then cancel the jobs
                receiveJob?.cancel()
                receiveJob = null
                stateJob?.cancel()
                stateJob = null
                
                currentService = null
                
                // Manually update UI state to ensure it's disconnected
                _uiState.update { it.copy(connectionState = ConnectionState.Disconnected) }
                
                logManager.addLogEntry(Direction.SYSTEM, "Connection stopped")
                updateUiState()
            } catch (e: Exception) {
                logManager.addLogEntry(
                    Direction.SYSTEM,
                    "Error stopping: ${e.message ?: "Unknown error"}"
                )
                // Ensure state is set to disconnected even on error
                _uiState.update { it.copy(connectionState = ConnectionState.Disconnected) }
                updateUiState()
            }
        }
    }
    
    fun sendData(data: String) {
        viewModelScope.launch {
            try {
                var dataToSend = data
                
                // Auto parse file if enabled and data looks like a file path
                if (_uiState.value.sendSettings.autoParseFile && data.isNotEmpty()) {
                    try {
                        dataToSend = com.iosdevlog.netassist.util.FileReader.readFile(data)
                        logManager.addLogEntry(Direction.SYSTEM, "Loaded file: $data")
                    } catch (e: Exception) {
                        // If file reading fails, use the original data
                        logManager.addLogEntry(
                            Direction.SYSTEM,
                            "File not found or error reading: ${e.message}"
                        )
                    }
                }
                
                // Encode based on send mode
                val encodedData = when (_uiState.value.sendMode) {
                    DataMode.ASCII -> {
                        var text = dataToSend
                        // Add CR+LF if AT command mode is enabled
                        if (_uiState.value.sendSettings.atCommandAutoReturn) {
                            text += "\r\n"
                        }
                        encodeAscii(text)
                    }
                    DataMode.HEX -> encodeHex(dataToSend)
                }
                
                // Log sending attempt
                val sendTarget = when (_uiState.value.protocolType) {
                    ProtocolType.UDP -> {
                        if (_uiState.value.udpRemoteAddress.isNotEmpty()) {
                            "to ${_uiState.value.udpRemoteAddress}:${_uiState.value.udpRemotePort}"
                        } else {
                            "via UDP"
                        }
                    }
                    ProtocolType.TCP_SERVER -> {
                        _uiState.value.selectedClient?.let { "to client $it" } ?: "to all clients"
                    }
                    ProtocolType.TCP_CLIENT -> "via TCP"
                }
                logManager.addLogEntry(
                    Direction.SYSTEM,
                    "Sending ${encodedData.size} bytes $sendTarget..."
                )
                updateUiState()
                
                // Send data based on protocol type
                when (_uiState.value.protocolType) {
                    ProtocolType.UDP -> {
                        // For UDP, use specified remote address if available
                        if (_uiState.value.udpRemoteAddress.isNotEmpty()) {
                            currentService?.sendTo(
                                encodedData,
                                _uiState.value.udpRemoteAddress,
                                _uiState.value.udpRemotePort
                            )
                            logManager.addLogEntry(
                                Direction.SYSTEM,
                                "Sent to ${_uiState.value.udpRemoteAddress}:${_uiState.value.udpRemotePort}"
                            )
                        } else {
                            currentService?.send(encodedData)
                            logManager.addLogEntry(Direction.SYSTEM, "Sent via UDP")
                        }
                    }
                    ProtocolType.TCP_SERVER -> {
                        // For TCP Server, send to selected client or all clients
                        val selectedClient = _uiState.value.selectedClient
                        if (selectedClient != null) {
                            currentService?.sendTo(encodedData, selectedClient, 0)
                            logManager.addLogEntry(Direction.SYSTEM, "Sent to client $selectedClient")
                        } else {
                            currentService?.send(encodedData)
                            logManager.addLogEntry(Direction.SYSTEM, "Sent to all clients")
                        }
                    }
                    ProtocolType.TCP_CLIENT -> {
                        // For TCP Client, just send
                        currentService?.send(encodedData)
                        logManager.addLogEntry(Direction.SYSTEM, "Sent via TCP")
                    }
                }
                
                // Log sent data
                logManager.addLogEntry(Direction.SEND, dataToSend)
                
                // Update statistics
                statisticsManager.incrementTxBytes(encodedData.size)
                
                updateUiState()
            } catch (e: Exception) {
                logManager.addLogEntry(
                    Direction.SYSTEM,
                    "Send error: ${e.message ?: "Unknown error"}"
                )
                updateUiState()
            }
        }
    }
    
    fun updateSendText(text: String) {
        _uiState.update { it.copy(sendText = text) }
    }
    
    fun updateSendMode(mode: DataMode) {
        logManager.addLogEntry(Direction.SYSTEM, "Send mode changed to ${mode.name}")
        _uiState.update { it.copy(sendMode = mode) }
        updateUiState()
    }
    
    fun updateReceiveMode(mode: DataMode) {
        logManager.addLogEntry(Direction.SYSTEM, "Receive mode changed to ${mode.name}")
        _uiState.update { it.copy(receiveMode = mode) }
        updateUiState()
    }
    
    fun updateUdpRemoteAddress(address: String) {
        _uiState.update { it.copy(udpRemoteAddress = address) }
    }
    
    fun updateUdpRemotePort(port: Int) {
        _uiState.update { it.copy(udpRemotePort = port) }
    }
    
    fun selectClient(client: String?) {
        val clientName = client ?: "All Clients"
        logManager.addLogEntry(Direction.SYSTEM, "Selected target: $clientName")
        _uiState.update { it.copy(selectedClient = client) }
        updateUiState()
    }
    
    fun clearLog() {
        logManager.clearLog()
        logManager.addLogEntry(Direction.SYSTEM, "Log cleared")
        updateUiState()
    }
    
    fun resetStatistics() {
        statisticsManager.reset()
        logManager.addLogEntry(Direction.SYSTEM, "Statistics reset")
        updateUiState()
    }
    
    fun enableFileSaving(enabled: Boolean, filePath: String = "") {
        if (enabled && filePath.isNotEmpty()) {
            try {
                fileLogger = FileLogger(filePath)
                _uiState.update {
                    it.copy(
                        receiveSettings = it.receiveSettings.copy(
                            saveToFile = true,
                            filePath = filePath
                        )
                    )
                }
            } catch (e: Exception) {
                logManager.addLogEntry(
                    Direction.SYSTEM,
                    "Error opening file: ${e.message}"
                )
            }
        } else {
            fileLogger?.close()
            fileLogger = null
            _uiState.update {
                it.copy(
                    receiveSettings = it.receiveSettings.copy(saveToFile = false)
                )
            }
        }
        updateUiState()
    }
    
    private fun updateUiState() {
        _uiState.update {
            it.copy(
                logEntries = logManager.logEntries,
                statistics = statisticsManager.statistics
            )
        }
    }
    
    fun updateReceiveSettings(settings: ReceiveSettings) {
        _uiState.update { it.copy(receiveSettings = settings) }
        
        // Handle file logging enable/disable
        if (settings.saveToFile && settings.filePath.isNotEmpty()) {
            enableFileSaving(true, settings.filePath)
        } else if (!settings.saveToFile) {
            enableFileSaving(false)
        }
    }
    
    fun cleanup() {
        receiveJob?.cancel()
        stateJob?.cancel()
        fileLogger?.close()
        viewModelScope.launch {
            currentService?.stop()
        }
    }
}
