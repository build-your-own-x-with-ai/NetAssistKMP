package com.iosdevlog.netassist.service

import com.iosdevlog.netassist.model.ConnectionState
import com.iosdevlog.netassist.model.NetworkConfig
import com.iosdevlog.netassist.model.ReceivedData
import com.iosdevlog.netassist.socket.TcpClientSocket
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

class TcpClientService(
    private val socket: TcpClientSocket = TcpClientSocket()
) : NetworkService {
    
    private val _receivedData = MutableSharedFlow<ReceivedData>()
    override val receivedData: Flow<ReceivedData> = _receivedData.asSharedFlow()
    
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: Flow<ConnectionState> = _connectionState.asStateFlow()
    
    private var receiveJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Default)
    
    override suspend fun start(config: NetworkConfig) {
        try {
            _connectionState.value = ConnectionState.Connecting
            
            socket.connect(config.remoteAddress, config.remotePort)
            
            _connectionState.value = ConnectionState.Connected
            
            // Start receiving data
            receiveJob = serviceScope.launch {
                socket.receive()
                    .catch { e ->
                        _connectionState.value = ConnectionState.Error(
                            e.message ?: "Connection lost"
                        )
                    }
                    .collect { data ->
                        val remoteAddr = socket.getRemoteAddress()
                        _receivedData.emit(
                            ReceivedData(
                                data = data,
                                sourceAddress = remoteAddr?.address ?: config.remoteAddress,
                                sourcePort = remoteAddr?.port ?: config.remotePort
                            )
                        )
                    }
            }
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to connect to server"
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
        
        _connectionState.value = ConnectionState.Disconnected
    }
    
    override suspend fun send(data: ByteArray) {
        try {
            socket.send(data)
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to send data"
            )
            throw e
        }
    }
}
