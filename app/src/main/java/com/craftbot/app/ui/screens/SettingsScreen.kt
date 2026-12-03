package com.craftbot.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.craftbot.app.viewmodel.MainViewModel

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val prefs = viewModel.preferences
    var apiKey by remember { mutableStateOf(prefs.getClaudeApiKey()) }
    var aiEnabled by remember { mutableStateOf(prefs.isAiModeEnabled()) }
    var speed by remember { mutableFloatStateOf(prefs.getSpeedMultiplier()) }
    var savedMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Optional AI Mode (Claude API)", style = MaterialTheme.typography.titleMedium)
                Text(
                    "When OFF, only the deterministic local Spec Runner runs. No network calls are made.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(
                checked = aiEnabled,
                onCheckedChange = {
                    aiEnabled = it
                    prefs.setAiModeEnabled(it)
                }
            )
        }

        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("Claude API Key (EncryptedSharedPreferences)") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            prefs.setClaudeApiKey(apiKey)
            savedMsg = "API key saved securely"
        }) {
            Text("Save API Key")
        }

        Column {
            Text("Step Speed Multiplier: ${"%.1f".format(speed)}x (base 300-700 ms)")
            Slider(
                value = speed,
                onValueChange = {
                    speed = it
                    prefs.setSpeedMultiplier(it)
                },
                valueRange = 0.5f..2.5f
            )
        }

        if (savedMsg.isNotEmpty()) {
            Text(savedMsg, color = MaterialTheme.colorScheme.primary)
        }
    }
}
