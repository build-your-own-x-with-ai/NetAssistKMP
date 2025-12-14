package com.iosdevlog.netassist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.ProtocolType
import com.iosdevlog.netassist.viewmodel.NetworkAssistantViewModel

@Composable
fun NetworkAssistantScreen(
    viewModel: NetworkAssistantViewModel = remember { NetworkAssistantViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Network Assistant",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Protocol selection
        ProtocolSelector(
            selectedProtocol = uiState.protocolType,
            onProtocolSelected = { viewModel.selectProtocol(it) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Configuration panel
        ConfigurationPanel(
            config = uiState.config,
            connectionState = uiState.connectionState,
            onConfigChange = { viewModel.updateConfig(it) },
            onStart = { viewModel.startConnection() },
            onStop = { viewModel.stopConnection() }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Send panel
        SendPanel(
            sendText = uiState.sendText,
            sendMode = uiState.sendMode,
            onSendTextChange = { viewModel.updateSendText(it) },
            onSendModeChange = { viewModel.updateSendMode(it) },
            onSend = { viewModel.sendData(uiState.sendText) },
            isConnected = uiState.connectionState !is com.iosdevlog.netassist.model.ConnectionState.Disconnected,
            protocolType = uiState.protocolType,
            udpRemoteAddress = uiState.udpRemoteAddress,
            udpRemotePort = uiState.udpRemotePort,
            onUdpRemoteAddressChange = { viewModel.updateUdpRemoteAddress(it) },
            onUdpRemotePortChange = { viewModel.updateUdpRemotePort(it) },
            connectedClients = uiState.connectedClients,
            selectedClient = uiState.selectedClient,
            onClientSelected = { viewModel.selectClient(it) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Receive settings panel
        ReceiveSettingsPanel(
            receiveMode = uiState.receiveMode,
            onReceiveModeChange = { viewModel.updateReceiveMode(it) },
            receiveSettings = uiState.receiveSettings,
            onReceiveSettingsChange = { viewModel.updateReceiveSettings(it) }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Log view
        DataLogView(
            logEntries = uiState.logEntries,
            modifier = Modifier.weight(1f)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Statistics
        StatisticsBar(
            statistics = uiState.statistics,
            onReset = { viewModel.resetStatistics() }
        )
    }
}

@Composable
fun ProtocolSelector(
    selectedProtocol: ProtocolType,
    onProtocolSelected: (ProtocolType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ProtocolType.values().forEach { protocol ->
            Button(
                onClick = { onProtocolSelected(protocol) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedProtocol == protocol) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.surface
                )
            ) {
                Text(protocol.name.replace("_", " "))
            }
        }
    }
}
