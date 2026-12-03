package com.craftbot.app.ui.screens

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.craftbot.app.calibration.CalibrationData
import com.craftbot.app.calibration.CoordinateMapper
import com.craftbot.app.viewmodel.MainViewModel

@Composable
fun CalibrationScreen(viewModel: MainViewModel) {
    val saved by viewModel.calibration.collectAsState()

    var p1Gx by remember(saved) { mutableStateOf(saved.p1GridX.toString()) }
    var p1Gz by remember(saved) { mutableStateOf(saved.p1GridZ.toString()) }
    var p1Sx by remember(saved) { mutableStateOf(saved.p1ScreenX.toString()) }
    var p1Sy by remember(saved) { mutableStateOf(saved.p1ScreenY.toString()) }

    var p2Gx by remember(saved) { mutableStateOf(saved.p2GridX.toString()) }
    var p2Gz by remember(saved) { mutableStateOf(saved.p2GridZ.toString()) }
    var p2Sx by remember(saved) { mutableStateOf(saved.p2ScreenX.toString()) }
    var p2Sy by remember(saved) { mutableStateOf(saved.p2ScreenY.toString()) }

    var status by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("2-Point Grid Calibration", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Open Craftland editor, enable Developer Options > Pointer Location, and tap 2 known grid points (e.g. (0,0) and (10,10)) to record their screen X/Y pixels.",
            style = MaterialTheme.typography.bodySmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reference Point 1", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(p1Gx, { p1Gx = it }, label = { Text("Grid X") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(p1Gz, { p1Gz = it }, label = { Text("Grid Z") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(p1Sx, { p1Sx = it }, label = { Text("Screen X px") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(p1Sy, { p1Sy = it }, label = { Text("Screen Y px") }, modifier = Modifier.weight(1f))
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reference Point 2", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(p2Gx, { p2Gx = it }, label = { Text("Grid X") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(p2Gz, { p2Gz = it }, label = { Text("Grid Z") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(p2Sx, { p2Sx = it }, label = { Text("Screen X px") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(p2Sy, { p2Sy = it }, label = { Text("Screen Y px") }, modifier = Modifier.weight(1f))
                }
            }
        }

        Button(onClick = {
            val data = CalibrationData(
                p1GridX = p1Gx.toDoubleOrNull() ?: 0.0,
                p1GridZ = p1Gz.toDoubleOrNull() ?: 0.0,
                p1ScreenX = p1Sx.toFloatOrNull() ?: 540f,
                p1ScreenY = p1Sy.toFloatOrNull() ?: 540f,
                p2GridX = p2Gx.toDoubleOrNull() ?: 10.0,
                p2GridZ = p2Gz.toDoubleOrNull() ?: 10.0,
                p2ScreenX = p2Sx.toFloatOrNull() ?: 840f,
                p2ScreenY = p2Sy.toFloatOrNull() ?: 840f,
                isCalibrated = true
            )
            viewModel.saveCalibration(data)
            val preview = CoordinateMapper(data).gridToScreen(5.0, 5.0)
            status = "Saved! Grid (5,5) -> (${preview.x.toInt()}, ${preview.y.toInt()}) px"
        }) {
            Text("Save Calibration")
        }

        if (status.isNotEmpty()) {
            Text(status, color = MaterialTheme.colorScheme.primary)
        }
    }
}
