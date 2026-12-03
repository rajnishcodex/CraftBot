package com.craftbot.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.craftbot.app.R
import com.craftbot.app.runner.RunnerStatus
import com.craftbot.app.viewmodel.MainViewModel

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val specFiles by viewModel.specFiles.collectAsState()
    val selectedName by viewModel.selectedSpecName.collectAsState()
    val selectedSpec by viewModel.selectedSpec.collectAsState()
    val validation by viewModel.validation.collectAsState()
    val service by viewModel.serviceInstance.collectAsState()
    val runnerState by viewModel.runnerState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("CraftBot", style = MaterialTheme.typography.headlineMedium)

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Text(
                text = stringResource(R.string.disclaimer_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(12.dp)
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Permissions", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (service != null) "AccessibilityService: CONNECTED" else "AccessibilityService: OFF",
                    color = if (service != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                OutlinedButton(onClick = { viewModel.openAccessibilitySettings() }) {
                    Text("Open Accessibility Settings")
                }

                val overlayOk = viewModel.canDrawOverlays()
                Text(
                    text = if (overlayOk) "Overlay Permission: GRANTED" else "Overlay Permission: OFF",
                    color = if (overlayOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                if (!overlayOk) {
                    OutlinedButton(onClick = { viewModel.openOverlaySettings() }) {
                        Text("Grant Overlay Permission")
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Map Spec (Bundled Assets)", style = MaterialTheme.typography.titleMedium)
                specFiles.forEach { file ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { viewModel.selectSpec(file) }) {
                            Text(if (file == selectedName) "✓ $file" else file)
                        }
                    }
                }

                selectedSpec?.let { spec ->
                    Text(
                        "Name: ${spec.name}\nMode: ${spec.mode}\nTeams: ${spec.teams.count} | Spawns: ${spec.spawns.size} | Objects: ${spec.objects.size}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(onClick = { viewModel.validateCurrentSpec() }) {
                    Text("Validate Spec")
                }

                validation?.let { res ->
                    if (res.isValid && res.notes.isEmpty()) {
                        Text("Validation: OK", color = MaterialTheme.colorScheme.primary)
                    } else {
                        res.errors.forEach { err ->
                            Text("ERROR: $err", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        res.notes.forEach { note ->
                            Text(note, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Runner: ${runnerState.status}", style = MaterialTheme.typography.titleMedium)
                Text(runnerState.statusMessage, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        enabled = selectedSpec != null && (validation?.isValid != false) && runnerState.status != RunnerStatus.RUNNING,
                        onClick = { viewModel.startOverlayAndRunner() }
                    ) {
                        Text("Start")
                    }
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = { viewModel.stopAll() }
                    ) {
                        Text("Stop")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
