package com.iosdevlog.netassist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.DataMode
import com.iosdevlog.netassist.model.ReceiveSettings

/**
 * Panel for configuring receive settings
 * Requirements: 5.4, 5.5, 7.1, 7.2, 7.3, 7.4, 7.5
 */
@Composable
fun ReceiveSettingsPanel(
    receiveMode: DataMode,
    onReceiveModeChange: (DataMode) -> Unit,
    receiveSettings: ReceiveSettings,
    onReceiveSettingsChange: (ReceiveSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Receive Settings",
                style = MaterialTheme.typography.titleLarge
            )
            
            // Receive mode selector (ASCII/HEX)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Receive Mode:")
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onReceiveModeChange(DataMode.ASCII) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (receiveMode == DataMode.ASCII) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (receiveMode == DataMode.ASCII)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("ASCII")
                    }
                    
                    Button(
                        onClick = { onReceiveModeChange(DataMode.HEX) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (receiveMode == DataMode.HEX) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (receiveMode == DataMode.HEX)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("HEX")
                    }
                }
            }
            
            HorizontalDivider()
            
            // Show log in mode format checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = receiveSettings.showLogInModeFormat,
                    onCheckedChange = { 
                        onReceiveSettingsChange(
                            receiveSettings.copy(showLogInModeFormat = it)
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Show log in mode format")
            }
            
            // Auto line break on receive checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = receiveSettings.autoLineBreak,
                    onCheckedChange = { 
                        onReceiveSettingsChange(
                            receiveSettings.copy(autoLineBreak = it)
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Auto line break on receive")
            }
            
            // Save received to file checkbox and file path input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = receiveSettings.saveToFile,
                    onCheckedChange = { 
                        onReceiveSettingsChange(
                            receiveSettings.copy(saveToFile = it)
                        )
                    }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save received to file")
            }
            
            // File path input (only shown when save to file is enabled)
            if (receiveSettings.saveToFile) {
                OutlinedTextField(
                    value = receiveSettings.filePath,
                    onValueChange = { 
                        onReceiveSettingsChange(
                            receiveSettings.copy(filePath = it)
                        )
                    },
                    label = { Text("File Path") },
                    placeholder = { Text("/path/to/output.log") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }
    }
}
