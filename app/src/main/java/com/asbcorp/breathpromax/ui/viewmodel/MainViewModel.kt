package com.asbcorp.breathpromax.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.asbcorp.breathpromax.data.model.BreathPoint
import com.asbcorp.breathpromax.data.model.PatientEntity
import com.asbcorp.breathpromax.data.model.SessionEntity
import com.asbcorp.breathpromax.data.repository.BreathRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UiState(
    val baseUrl: String = "http://192.168.4.1",
    val deviceStatus: String = "Ожидание подключения",
    val lastError: String = "",
    val selectedPatientId: Long? = null,
    val currentPoint: BreathPoint? = null,
    val livePoints: List<BreathPoint> = emptyList(),
    val isRunning: Boolean = false,
    val startedAt: Long? = null,
    val pollMs: Long = 140,
    val selectedHistoryPatientId: Long? = null,
    val selectedSessionId: Long? = null,
    val busy: Boolean = false,
    val toast: String = ""
)

class MainViewModel(
    private val repository: BreathRepository
) : ViewModel() {
    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    val patients = repository.observePatients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val historyPatientId = MutableStateFlow<Long?>(null)
    val sessions = historyPatientId.flatMapLatest { repository.observeSessions(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var pollingJob: Job? = null

    init {
        viewModelScope.launch {
            val url = repository.currentBaseUrl()
            _ui.value = _ui.value.copy(baseUrl = url)
            val existing = patients.value
            if (existing.isEmpty()) {
                repository.addPatient("Пациент 1")
            }
        }
    }

    fun setBaseUrl(url: String) {
        _ui.value = _ui.value.copy(baseUrl = url)
        viewModelScope.launch { repository.saveBaseUrl(url) }
    }

    fun addPatient(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addPatient(name)
            _ui.value = _ui.value.copy(toast = "Пациент добавлен")
        }
    }

    fun choosePatient(id: Long?) {
        _ui.value = _ui.value.copy(selectedPatientId = id)
    }

    fun setHistoryFilter(id: Long?) {
        historyPatientId.value = id
        _ui.value = _ui.value.copy(selectedHistoryPatientId = id)
    }

    fun autoFindDevice() {
        viewModelScope.launch {
            _ui.value = _ui.value.copy(busy = true, deviceStatus = "Поиск ESP32...")
            val found = repository.discoverDevice { status ->
                _ui.value = _ui.value.copy(deviceStatus = status)
            }
            _ui.value = _ui.value.copy(
                busy = false,
                baseUrl = found ?: _ui.value.baseUrl,
                deviceStatus = found?.let { "Найдено: $it" } ?: "ESP32 не найден"
            )
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            try {
                val point = repository.fetchPoint(_ui.value.baseUrl)
                _ui.value = _ui.value.copy(
                    currentPoint = point,
                    deviceStatus = "Подключено",
                    lastError = ""
                )
            } catch (e: Exception) {
                _ui.value = _ui.value.copy(deviceStatus = "Ошибка связи", lastError = e.message.orEmpty())
            }
        }
    }

    fun startSession() {
        val patientId = _ui.value.selectedPatientId ?: patients.value.firstOrNull()?.id ?: return
        _ui.value = _ui.value.copy(
            selectedPatientId = patientId,
            isRunning = true,
            startedAt = System.currentTimeMillis(),
            livePoints = emptyList(),
            toast = ""
        )
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                try {
                    val point = repository.fetchPoint(_ui.value.baseUrl)
                    val updated = (_ui.value.livePoints + point).takeLast(500)
                    _ui.value = _ui.value.copy(
                        currentPoint = point,
                        livePoints = updated,
                        deviceStatus = "Сессия идет",
                        lastError = ""
                    )
                } catch (e: Exception) {
                    _ui.value = _ui.value.copy(lastError = e.message.orEmpty(), deviceStatus = "Сигнал потерян")
                }
                delay(_ui.value.pollMs)
            }
        }
    }

    fun stopSession() {
        val startedAt = _ui.value.startedAt ?: return
        val points = _ui.value.livePoints
        val patientId = _ui.value.selectedPatientId ?: return
        pollingJob?.cancel()
        viewModelScope.launch {
            if (points.isNotEmpty()) {
                val sessionId = repository.saveSession(
                    patientId = patientId,
                    deviceUrl = _ui.value.baseUrl,
                    startedAt = startedAt,
                    endedAt = System.currentTimeMillis(),
                    points = points
                )
                _ui.value = _ui.value.copy(selectedSessionId = sessionId, toast = "Сессия сохранена")
            }
            _ui.value = _ui.value.copy(isRunning = false, startedAt = null, deviceStatus = "Сессия остановлена")
        }
    }

    fun selectSession(id: Long) {
        _ui.value = _ui.value.copy(selectedSessionId = id)
    }

    fun exportCsv(onReady: (android.net.Uri) -> Unit) {
        val id = _ui.value.selectedSessionId ?: return
        viewModelScope.launch { onReady(repository.exportSessionCsv(id)) }
    }

    fun exportPdf(onReady: (android.net.Uri) -> Unit) {
        val id = _ui.value.selectedSessionId ?: return
        viewModelScope.launch { onReady(repository.exportSessionPdf(id)) }
    }

    fun consumeToast() {
        if (_ui.value.toast.isNotEmpty()) _ui.value = _ui.value.copy(toast = "")
    }
}

class MainViewModelFactory(
    private val repository: BreathRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(repository) as T
    }
}
