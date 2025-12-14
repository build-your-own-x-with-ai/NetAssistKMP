package com.iosdevlog.netassist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.ProtocolType
import com.iosdevlog.netassist.viewmodel.NetworkAssistantViewModel

@Composable
fun NetworkAssistantScreen(
    viewModel: NetworkAssistantViewModel = remember { NetworkAssistantViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTabIndex by remember { mutableStateOf(0) }
    val focusManager = LocalFocusManager.current
    
    val tabs = listOf("UDP", "TCP Server", "TCP Client")
    val protocols = listOf(ProtocolType.UDP, ProtocolType.TCP_SERVER, ProtocolType.TCP_CLIENT)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                focusManager.clearFocus()
            }
    ) {
        Text(
            text = "Network Assistant",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        
        // Tab Row
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = {
                        selectedTabIndex = index
                        viewModel.selectProtocol(protocols[index])
                    },
                    text = { Text(title) }
                )
            }
        }
        
        // Tab Content
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            when (selectedTabIndex) {
                0 -> ProtocolContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    protocolType = ProtocolType.UDP
                )
                1 -> ProtocolContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    protocolType = ProtocolType.TCP_SERVER
                )
                2 -> ProtocolContent(
                    viewModel = viewModel,
                    uiState = uiState,
                    protocolType = ProtocolType.TCP_CLIENT
                )
            }
        }
    }
}

@Composable
fun ProtocolContent(
    viewModel: NetworkAssistantViewModel,
    uiState: com.iosdevlog.netassist.model.NetworkAssistantUiState,
    protocolType: ProtocolType
) {
    // Configuration panel
    ConfigurationPanel(
        config = uiState.config,
        connectionState = uiState.connectionState,
        onConfigChange = { viewModel.updateConfig(it) },
        onStart = { viewModel.startConnection() },
        onStop = { viewModel.stopConnection() }
    )
    
    Spacer(modifier = Modifier.height(16.dp))
    
    // Log view - moved before Send panel
    DataLogView(
        logEntries = uiState.logEntries,
        onClearLog = { viewModel.clearLog() },
        modifier = Modifier.height(300.dp)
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
        protocolType = protocolType,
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
    
    Spacer(modifier = Modifier.height(8.dp))
    
    // Statistics
    StatisticsBar(
        statistics = uiState.statistics,
        onReset = { viewModel.resetStatistics() }
    )
}
