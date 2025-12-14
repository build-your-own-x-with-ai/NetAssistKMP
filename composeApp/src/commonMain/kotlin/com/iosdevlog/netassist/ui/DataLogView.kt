package com.iosdevlog.netassist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.iosdevlog.netassist.model.Direction
import com.iosdevlog.netassist.model.LogEntry

@Composable
fun DataLogView(
    logEntries: List<LogEntry>,
    onClearLog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Data Log", style = MaterialTheme.typography.titleLarge)
                
                Button(
                    onClick = onClearLog,
                    enabled = logEntries.isNotEmpty()
                ) {
                    Text("Clear")
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(logEntries) { entry ->
                    LogEntryItem(entry)
                }
            }
        }
    }
}

@Composable
fun LogEntryItem(entry: LogEntry) {
    val color = when (entry.direction) {
        Direction.SEND -> Color(0xFF4CAF50)
        Direction.RECEIVE -> Color(0xFF2196F3)
        Direction.SYSTEM -> Color(0xFFFF9800)
    }
    
    val directionText = when (entry.direction) {
        Direction.SEND -> "SEND"
        Direction.RECEIVE -> "RECV"
        Direction.SYSTEM -> "SYS"
    }
    
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "[$directionText]",
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(60.dp)
        )
        
        Column {
            val addressValue = entry.address
            if (addressValue != null) {
                Text(
                    text = addressValue,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
            Text(
                text = entry.data,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
