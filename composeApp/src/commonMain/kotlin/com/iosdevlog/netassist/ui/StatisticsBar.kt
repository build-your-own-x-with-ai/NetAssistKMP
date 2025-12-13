package com.iosdevlog.netassist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.NetworkStatistics

@Composable
fun StatisticsBar(
    statistics: NetworkStatistics,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "RX: ${statistics.rxBytes} bytes",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "TX: ${statistics.txBytes} bytes",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Button(onClick = onReset) {
                Text("Reset")
            }
        }
    }
}
