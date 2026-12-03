package com.craftbot.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.craftbot.app.ai.AntigravityClient
import com.craftbot.app.data.BotPreferences
import com.craftbot.app.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val prefs = viewModel.preferences
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bridgeUrl by remember { mutableStateOf(prefs.getBridgeUrl()) }
    var bridgeToken by remember { mutableStateOf(prefs.getBridgeToken()) }
    var aiEnabled by remember { mutableStateOf(prefs.isAiModeEnabled()) }
    var speed by remember { mutableFloatStateOf(prefs.getSpeedMultiplier()) }
    var accountStatus by remember {
        val savedEmail = prefs.getAgyEmail()
        mutableStateOf(if (savedEmail.isNotBlank()) "Saved account: $savedEmail" else "Not checked yet")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Optional AI Mode (Antigravity)", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Uses your AgentOS Antigravity login via local bridge. When OFF, only Spec Runner runs.",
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

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Antigravity Login (AgentOS Bridge)", style = MaterialTheme.typography.titleMedium)
                Text(accountStatus, style = MaterialTheme.typography.bodySmall)

                OutlinedTextField(
                    value = bridgeUrl,
                    onValueChange = { bridgeUrl = it },
                    label = { Text("AgentOS Bridge URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { bridgeUrl = BotPreferences.DEFAULT_BRIDGE_URL }) {
                        Text("Release (1236)")
                    }
                    OutlinedButton(onClick = { bridgeUrl = BotPreferences.DEBUG_BRIDGE_URL }) {
                        Text("Debug (1238)")
                    }
                }

                OutlinedTextField(
                    value = bridgeToken,
                    onValueChange = { bridgeToken = it },
                    label = { Text("Bridge Token (optional, Encrypted)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        prefs.setBridgeUrl(bridgeUrl)
                        prefs.setBridgeToken(bridgeToken)
                        accountStatus = "Checking AgentOS bridge..."
                        scope.launch {
                            val res = AntigravityClient.checkAccountStatus(bridgeUrl, bridgeToken)
                            accountStatus = when {
                                !res.bridgeOnline -> "Offline: ${res.error}"
                                res.signedIn -> {
                                    prefs.setAgyEmail(res.email)
                                    "Signed in as: ${res.email}"
                                }
                                else -> "Bridge online, not signed in (${res.error ?: "tap Login"})"
                            }
                        }
                    }) {
                        Text("Check Login")
                    }

                    OutlinedButton(onClick = {
                        prefs.setBridgeUrl(bridgeUrl)
                        prefs.setBridgeToken(bridgeToken)
                        scope.launch {
                            AntigravityClient.getLoginUrl(bridgeUrl, bridgeToken)
                                .onSuccess { url ->
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    accountStatus = "Opened Google OAuth in browser — finish sign-in, then tap Check Login"
                                }
                                .onFailure { err ->
                                    accountStatus = "Login failed: ${err.message}"
                                }
                        }
                    }) {
                        Text("Login with Antigravity")
                    }
                }
            }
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
    }
}
