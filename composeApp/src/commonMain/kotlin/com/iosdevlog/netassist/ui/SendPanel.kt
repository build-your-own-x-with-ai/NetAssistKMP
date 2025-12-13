package com.iosdevlog.netassist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.DataMode

@Composable
fun SendPanel(
    sendText: String,
    sendMode: DataMode,
    onSendTextChange: (String) -> Unit,
    onSendModeChange: (DataMode) -> Unit,
    onSend: () -> Unit,
    isConnected: Boolean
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
                                MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(mode.name)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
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
