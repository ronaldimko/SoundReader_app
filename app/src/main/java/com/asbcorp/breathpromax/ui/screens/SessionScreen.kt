package com.asbcorp.breathpromax.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.asbcorp.breathpromax.ui.components.AppCard
import com.asbcorp.breathpromax.ui.components.SignalChart
import com.asbcorp.breathpromax.ui.viewmodel.UiState

@Composable
fun SessionScreen(
    ui: UiState,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    val point = ui.currentPoint
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AppCard("Живой сигнал") {
            SignalChart(points = ui.livePoints)
        }
        AppCard("Метрики") {
            Text("BPM: ${point?.bpm ?: 0f}")
            Text("Envelope: ${point?.envelope ?: 0f}")
            Text("Variability: ${point?.variability ?: 0f}")
            Text("Signal Quality: ${point?.signalQuality ?: 0f}")
            Text("Phase: ${point?.phase ?: "pause"}")
            Text("Статус: ${ui.deviceStatus}")
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onStart, modifier = Modifier.weight(1f), enabled = !ui.isRunning) {
                Text("Старт")
            }
            Button(onClick = onStop, modifier = Modifier.weight(1f), enabled = ui.isRunning) {
                Text("Стоп")
            }
        }
    }
}
