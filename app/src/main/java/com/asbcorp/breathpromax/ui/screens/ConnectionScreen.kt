package com.asbcorp.breathpromax.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.asbcorp.breathpromax.data.model.PatientEntity
import com.asbcorp.breathpromax.ui.components.AppCard
import com.asbcorp.breathpromax.ui.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConnectionScreen(
    ui: UiState,
    patients: List<PatientEntity>,
    onUrlChange: (String) -> Unit,
    onAutoFind: () -> Unit,
    onTest: () -> Unit,
    onChoosePatient: (Long?) -> Unit,
    onAddPatient: (String) -> Unit,
    onStart: () -> Unit
) {
    var newName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AppCard("Подключение") {
            OutlinedTextField(
                value = ui.baseUrl,
                onValueChange = onUrlChange,
                label = { Text("URL ESP32") },
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(onClick = onTest, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("Проверить связь")
                }
                Button(onClick = onAutoFind, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("Автопоиск")
                }
            }
            if (ui.busy) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 12.dp))
            }
            Text("Статус: ${ui.deviceStatus}", modifier = Modifier.padding(top = 12.dp))
            if (ui.lastError.isNotBlank()) {
                Text("Ошибка: ${ui.lastError}", modifier = Modifier.padding(top = 6.dp))
            }
        }

        AppCard("Пациенты") {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("Новый пациент") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onAddPatient(newName)
                    newName = ""
                },
                modifier = Modifier.padding(top = 12.dp)
            ) { Text("Добавить") }
            FlowRow(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                patients.forEach { patient ->
                    AssistChip(
                        onClick = { onChoosePatient(patient.id) },
                        label = { Text(patient.name) }
                    )
                }
            }
        }

        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("Старт сессии")
        }
    }
}
