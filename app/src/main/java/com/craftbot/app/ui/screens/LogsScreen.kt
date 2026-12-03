package com.craftbot.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.craftbot.app.data.LogEntry
import com.craftbot.app.data.LogStore
import com.craftbot.app.viewmodel.MainViewModel

@Composable
fun LogsScreen(viewModel: MainViewModel) {
    val logs by viewModel.logs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Logs (${logs.size})", style = MaterialTheme.typography.headlineSmall)
            OutlinedButton(onClick = { LogStore.clear() }) {
                Text("Clear")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(logs.reversed()) { entry ->
                val color = when (entry.level) {
                    LogEntry.Level.INFO -> MaterialTheme.colorScheme.onSurface
                    LogEntry.Level.WARN -> MaterialTheme.colorScheme.tertiary
                    LogEntry.Level.ERROR -> MaterialTheme.colorScheme.error
                }
                Text(
                    text = "${entry.timestamp} [${entry.level}] ${entry.message}",
                    color = color,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
