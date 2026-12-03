package com.craftbot.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.craftbot.app.runner.StepRunner
import com.craftbot.app.ui.screens.CalibrationScreen
import com.craftbot.app.ui.screens.HomeScreen
import com.craftbot.app.ui.screens.LogsScreen
import com.craftbot.app.ui.screens.SettingsScreen
import com.craftbot.app.ui.theme.CraftBotTheme
import com.craftbot.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CraftBotTheme {
                var tab by remember { mutableIntStateOf(0) }
                val runnerState by viewModel.runnerState.collectAsState()

                runnerState.pendingApproval?.let { approval ->
                    AlertDialog(
                        onDismissRequest = { StepRunner.resolveApproval(false) },
                        title = { Text("Human Approval Required") },
                        text = { Text("${approval.reason}\n\nAction: ${approval.actionDescription}") },
                        confirmButton = {
                            Button(onClick = { StepRunner.resolveApproval(true) }) {
                                Text("Approve")
                            }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { StepRunner.resolveApproval(false) }) {
                                Text("Reject & Stop")
                            }
                        }
                    )
                }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = tab == 0,
                                onClick = { tab = 0 },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = tab == 1,
                                onClick = { tab = 1 },
                                icon = { Icon(Icons.Default.Straighten, contentDescription = "Calibrate") },
                                label = { Text("Calibrate") }
                            )
                            NavigationBarItem(
                                selected = tab == 2,
                                onClick = { tab = 2 },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                label = { Text("Settings") }
                            )
                            NavigationBarItem(
                                selected = tab == 3,
                                onClick = { tab = 3 },
                                icon = { Icon(Icons.Default.List, contentDescription = "Logs") },
                                label = { Text("Logs") }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (tab) {
                            0 -> HomeScreen(viewModel)
                            1 -> CalibrationScreen(viewModel)
                            2 -> SettingsScreen(viewModel)
                            else -> LogsScreen(viewModel)
                        }
                    }
                }
            }
        }
    }
}
