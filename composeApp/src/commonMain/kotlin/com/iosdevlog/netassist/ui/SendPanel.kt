package com.iosdevlog.netassist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.DataMode
import com.iosdevlog.netassist.model.ProtocolType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendPanel(
    sendText: String,
    sendMode: DataMode,
    onSendTextChange: (String) -> Unit,
    onSendModeChange: (DataMode) -> Unit,
    onSend: () -> Unit,
    isConnected: Boolean,
    protocolType: ProtocolType = ProtocolType.UDP,
    // UDP specific
    udpRemoteAddress: String = "",
    udpRemotePort: Int = 8080,
    onUdpRemoteAddressChange: (String) -> Unit = {},
    onUdpRemotePortChange: (Int) -> Unit = {},
    // TCP Server specific
    connectedClients: List<String> = emptyList(),
    selectedClient: String? = null,
    onClientSelected: (String?) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Send Data", style = MaterialTheme.typography.titleLarge)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DataMode.values().forEach { mode ->
                    Button(
                        onClick = { onSendModeChange(mode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sendMode == mode) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (sendMode == mode)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text(mode.name)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // UDP Remote Address fields
            if (protocolType == ProtocolType.UDP) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = udpRemoteAddress,
                        onValueChange = onUdpRemoteAddressChange,
                        label = { Text("Remote Address") },
                        modifier = Modifier.weight(2f),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = udpRemotePort.toString(),
                        onValueChange = { 
                            it.toIntOrNull()?.let { port -> onUdpRemotePortChange(port) }
                        },
                        label = { Text("Port") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // TCP Server Client Selection
            if (protocolType == ProtocolType.TCP_SERVER && connectedClients.isNotEmpty()) {
                var expanded by remember { mutableStateOf(false) }
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedClient ?: "All Clients",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Send to") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Clients") },
                            onClick = {
                                onClientSelected(null)
                                expanded = false
                            }
                        )
                        
                        connectedClients.forEach { client ->
                            DropdownMenuItem(
                                text = { Text(client) },
                                onClick = {
                                    onClientSelected(client)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            OutlinedTextField(
                value = sendText,
                onValueChange = onSendTextChange,
                label = { Text("Data to send") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = onSend,
                enabled = isConnected && sendText.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Send")
            }
        }
    }
}
