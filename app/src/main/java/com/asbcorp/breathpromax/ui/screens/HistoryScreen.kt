package com.asbcorp.breathpromax.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.asbcorp.breathpromax.data.model.PatientEntity
import com.asbcorp.breathpromax.data.model.SessionEntity
import com.asbcorp.breathpromax.ui.components.AppCard
import com.asbcorp.breathpromax.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    ui: UiState,
    patients: List<PatientEntity>,
    sessions: List<SessionEntity>,
    onFilter: (Long?) -> Unit,
    onSelectSession: (Long) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AppCard("Фильтр") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { onFilter(null) }, label = { Text("Все") })
                patients.forEach { patient ->
                    AssistChip(onClick = { onFilter(patient.id) }, label = { Text(patient.name) })
                }
            }
        }
        AppCard("Экспорт") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onExportCsv) { Text("CSV") }
                Button(onClick = onExportPdf) { Text("PDF") }
            }
            Text("Сначала выбери нужную сессию из списка ниже.", modifier = Modifier.padding(top = 8.dp))
        }
        AppCard("Список сессий", modifier = Modifier.weight(1f)) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(sessions) { session ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSession(session.id) }
                            .padding(vertical = 6.dp)
                    ) {
                        Text("${fmt(session.startedAt)} • ${session.durationMs / 1000}s")
                        Text("AI: ${session.aiScore} • Риск: ${session.riskText}")
                        Text(session.summary)
                    }
                }
            }
        }
    }
}

private fun fmt(ts: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(ts))
