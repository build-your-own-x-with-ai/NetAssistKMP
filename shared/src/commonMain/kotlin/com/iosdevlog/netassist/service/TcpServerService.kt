package com.iosdevlog.netassist.service

import com.iosdevlog.netassist.model.ConnectionState
import com.iosdevlog.netassist.model.NetworkConfig
import com.iosdevlog.netassist.model.ReceivedData
import com.iosdevlog.netassist.socket.TcpClientSocket
import com.iosdevlog.netassist.socket.TcpServerSocket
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

class TcpServerService(
    private val serverSocket: TcpServerSocket = TcpServerSocket()
) : NetworkService {
    
    private val _receivedData = MutableSharedFlow<ReceivedData>()
    override val receivedData: Flow<ReceivedData> = _receivedData.asSharedFlow()
    
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: Flow<ConnectionState> = _connectionState.asStateFlow()
    
    private val _connectedClients = MutableStateFlow<List<String>>(emptyList())
    val connectedClientsList: Flow<List<String>> = _connectedClients.asStateFlow()
    
    private var acceptJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Default)
    private val connectedClients = mutableMapOf<String, TcpClientSocket>()
    private val clientJobs = mutableListOf<Job>()
    
    override suspend fun start(config: NetworkConfig) {
        try {
            _connectionState.value = ConnectionState.Connecting
            
            serverSocket.bind(config.localAddress, config.localPort)
            
            _connectionState.value = ConnectionState.Listening(config.localPort)
            
            // Start accepting connections
            acceptJob = serviceScope.launch {
                try {
                    while (true) {
                        try {
                            val clientSocket = serverSocket.accept()
                            val remoteAddr = clientSocket.getRemoteAddress()
                            val clientId = "${remoteAddr?.address}:${remoteAddr?.port}"
                            
                            connectedClients[clientId] = clientSocket
                            updateClientsList()
                            
                            // Start receiving from this client
                            val clientJob = launch {
                                clientSocket.receive()
                                    .catch { e ->
                                        // Client disconnected or error
                                        connectedClients.remove(clientId)
                                        updateClientsList()
                                    }
                                    .collect { data ->
                                        _receivedData.emit(
                                            ReceivedData(
                                                data = data,
                                                sourceAddress = remoteAddr?.address ?: "unknown",
                                                sourcePort = remoteAddr?.port ?: 0
                                            )
                                        )
                                    }
                            }
                            clientJobs.add(clientJob)
                        } catch (e: IllegalStateException) {
                            // Server socket closed, exit loop
                            break
                        }
                    }
                } catch (e: Exception) {
                    // Only set error state if it's not a normal shutdown
                    if (_connectionState.value !is ConnectionState.Disconnected) {
                        _connectionState.value = ConnectionState.Error(
                            e.message ?: "Error accepting connections"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to bind TCP server socket"
            )
            throw e
        }
    }
    
    override suspend fun stop() {
        // First close the server socket to stop accepting new connections
        serverSocket.close()
        
        // Then cancel the accept job
        acceptJob?.cancel()
        acceptJob = null
        
        // Cancel all client jobs
        clientJobs.forEach { it.cancel() }
        clientJobs.clear()
        
        // Close all client connections
        connectedClients.values.forEach { it.close() }
        connectedClients.clear()
        updateClientsList()
        
        _connectionState.value = ConnectionState.Disconnected
    }
    
    override suspend fun send(data: ByteArray) {
        if (connectedClients.isEmpty()) {
            throw IllegalStateException("No clients connected")
        }
        
        try {
            // Send to all connected clients
            connectedClients.values.forEach { client ->
                try {
                    client.send(data)
                } catch (e: Exception) {
                    // Client may have disconnected, continue with others
                }
            }
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to send data"
            )
            throw e
        }
    }
    
    override suspend fun sendTo(data: ByteArray, targetAddress: String, targetPort: Int) {
        // For TCP Server, targetAddress is the client ID (address:port)
        val client = connectedClients[targetAddress]
            ?: throw IllegalStateException("Client $targetAddress not found")
        
        try {
            client.send(data)
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(
                e.message ?: "Failed to send data to client"
            )
            throw e
        }
    }
    
    private fun updateClientsList() {
        _connectedClients.value = connectedClients.keys.toList()
    }
    
    fun getConnectedClients(): List<String> {
        return connectedClients.keys.toList()
    }
}
