package com.iosdevlog.netassist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.ConnectionState
import com.iosdevlog.netassist.model.NetworkConfig
import com.iosdevlog.netassist.model.ProtocolType

@Composable
fun ConfigurationPanel(
    config: NetworkConfig,
    connectionState: ConnectionState,
    onConfigChange: (NetworkConfig) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Configuration", style = MaterialTheme.typography.titleLarge)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            when (config.protocolType) {
                ProtocolType.UDP, ProtocolType.TCP_SERVER -> {
                    OutlinedTextField(
                        value = config.localAddress,
                        onValueChange = { onConfigChange(config.copy(localAddress = it)) },
                        label = { Text("Local Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = config.localPort.toString(),
                        onValueChange = { 
                            it.toIntOrNull()?.let { port ->
                                onConfigChange(config.copy(localPort = port))
                            }
                        },
                        label = { Text("Local Port") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                ProtocolType.TCP_CLIENT -> {
                    OutlinedTextField(
                        value = config.remoteAddress,
                        onValueChange = { onConfigChange(config.copy(remoteAddress = it)) },
                        label = { Text("Remote Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = config.remotePort.toString(),
                        onValueChange = { 
                            it.toIntOrNull()?.let { port ->
                                onConfigChange(config.copy(remotePort = port))
                            }
                        },
                        label = { Text("Remote Port") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStart,
                    enabled = connectionState is ConnectionState.Disconnected,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Start")
                }
                
                Button(
                    onClick = onStop,
                    enabled = connectionState !is ConnectionState.Disconnected,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Stop")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = when (connectionState) {
                    is ConnectionState.Connected -> "Status: Connected"
                    is ConnectionState.Connecting -> "Status: Connecting..."
                    is ConnectionState.Disconnected -> "Status: Disconnected"
                    is ConnectionState.Listening -> "Status: Listening on port ${connectionState.port}"
                    is ConnectionState.Error -> "Status: Error - ${connectionState.message}"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
