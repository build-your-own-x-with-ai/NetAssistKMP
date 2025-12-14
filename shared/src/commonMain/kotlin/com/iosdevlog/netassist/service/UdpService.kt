package com.iosdevlog.netassist.service

import com.iosdevlog.netassist.model.ConnectionState
import com.iosdevlog.netassist.model.NetworkConfig
import com.iosdevlog.netassist.model.ReceivedData
import com.iosdevlog.netassist.socket.UdpSocket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class UdpService(
    private val socket: UdpSocket = UdpSocket()
) : NetworkService {
    
    private val _receivedData = MutableSharedFlow<ReceivedData>()
    override val receivedData: Flow<ReceivedData> = _receivedData.asSharedFlow()
    
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: Flow<ConnectionState> = _connectionState.asStateFlow()
    
    private var receiveJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Default)
    private var currentConfig: NetworkConfig? = null
    
    override suspend fun start(config: NetworkConfig) {
        try {
            _connectionState.value = ConnectionState.Connecting
            
            socket.bind(config.localAddress, config.localPort)
            currentConfig = config
            
            _connectionState.value = ConnectionState.Listening(config.localPort)
            
            // Start receiving data
            receiveJob = serviceScope.launch {
                socket.receive()
                    .catch { e ->
                        _connectionState.value = ConnectionState.Error(
                            e.message ?: "Unknown error receiving data"
                        )
                    }
                    .collect { (data, sourceAddress) ->
                        _receivedData.emit(
                            ReceivedData(
                                data = data,
                                sourceAddress = sourceAddress.address,
                                sourcePort = sourceAddress.port
                            )
                        )
                    }
            }
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to bind UDP socket"
            )
            throw e
        }
    }
    
    override suspend fun stop() {
        // First close the socket to stop receiving
        socket.close()
        
        // Then cancel the receive job
        receiveJob?.cancel()
        receiveJob = null
        
        currentConfig = null
        _connectionState.value = ConnectionState.Disconnected
    }
    
    override suspend fun send(data: ByteArray) {
        val config = currentConfig ?: throw IllegalStateException("Service not started")
        
        try {
            // For UDP, we need a target address. Use remote address from config if available
            val targetAddress = config.remoteAddress.ifEmpty { config.localAddress }
            val targetPort = config.remotePort
            
            socket.send(data, targetAddress, targetPort)
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to send data"
            )
            throw e
        }
    }
    
    override suspend fun sendTo(data: ByteArray, targetAddress: String, targetPort: Int) {
        if (currentConfig == null) throw IllegalStateException("Service not started")
        
        try {
            socket.send(data, targetAddress, targetPort)
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to send data"
            )
            throw e
        }
    }
}
