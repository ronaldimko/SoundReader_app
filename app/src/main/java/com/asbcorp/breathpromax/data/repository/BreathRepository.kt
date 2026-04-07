package com.asbcorp.breathpromax.data.repository

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.asbcorp.breathpromax.data.local.AppDatabase
import com.asbcorp.breathpromax.data.model.BreathPoint
import com.asbcorp.breathpromax.data.model.BreathPointDto
import com.asbcorp.breathpromax.data.model.PatientEntity
import com.asbcorp.breathpromax.data.model.SessionAnalysis
import com.asbcorp.breathpromax.data.model.SessionEntity
import com.asbcorp.breathpromax.data.model.SessionPointEntity
import com.asbcorp.breathpromax.data.model.toDomain
import com.asbcorp.breathpromax.network.EspApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import retrofit2.converter.gson.GsonConverterFactory

private val Context.dataStore by preferencesDataStore("breath_settings")

class BreathRepository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val baseUrlKey = stringPreferencesKey("base_url")
    private val dao = db.dao()

    fun observePatients(): Flow<List<PatientEntity>> = dao.observePatients()
    fun observeSessions(patientId: Long?): Flow<List<SessionEntity>> = dao.observeSessions(patientId)

    suspend fun addPatient(name: String) {
        dao.insertPatient(PatientEntity(name = name.trim()))
    }

    suspend fun currentBaseUrl(): String {
        return context.dataStore.data.map { it[baseUrlKey] ?: "http://192.168.4.1" }.first()
    }

    suspend fun saveBaseUrl(url: String) {
        context.dataStore.edit { it[baseUrlKey] = url.trim().removeSuffix("/") }
    }

    suspend fun fetchPoint(url: String): BreathPoint {
        return apiFor(url).getData().toDomain()
    }

    suspend fun discoverDevice(onStatus: (String) -> Unit = {}): String? = withContext(Dispatchers.IO) {
        val candidates = buildList {
            add("http://192.168.4.1")
            for (i in 1..10) add("http://192.168.4.$i")
            for (i in 2..15) add("http://192.168.0.$i")
            for (i in 2..15) add("http://192.168.1.$i")
        }.distinct()

        for (candidate in candidates) {
            onStatus("Проверка $candidate")
            try {
                val point = apiFor(candidate).getData()
                if (looksValid(point)) {
                    saveBaseUrl(candidate)
                    return@withContext candidate
                }
            } catch (_: Exception) {
            }
        }
        null
    }

    suspend fun saveSession(
        patientId: Long,
        deviceUrl: String,
        startedAt: Long,
        endedAt: Long,
        points: List<BreathPoint>
    ): Long {
        val analysis = analyze(points)
        val sessionId = dao.insertSession(
            SessionEntity(
                patientId = patientId,
                startedAt = startedAt,
                endedAt = endedAt,
                durationMs = endedAt - startedAt,
                avgBpm = analysis.avgBpm,
                avgEnvelope = analysis.avgEnvelope,
                avgVariability = analysis.avgVariability,
                avgSignalQuality = analysis.avgSignalQuality,
                aiScore = analysis.aiScore,
                riskText = analysis.riskText,
                summary = analysis.summary,
                deviceUrl = deviceUrl
            )
        )
        dao.insertSessionPoints(points.map {
            SessionPointEntity(
                sessionId = sessionId,
                timestamp = it.timestamp,
                level = it.level,
                fast = it.fast,
                slow = it.slow,
                smoothed = it.smoothed,
                envelope = it.envelope,
                threshold = it.threshold,
                bpm = it.bpm,
                variability = it.variability,
                signalQuality = it.signalQuality,
                breathCycleMs = it.breathCycleMs,
                phase = it.phase
            )
        })
        return sessionId
    }

    suspend fun exportSessionCsv(sessionId: Long): Uri = withContext(Dispatchers.IO) {
        val points = dao.getSessionPoints(sessionId)
        val header = "timestamp,level,fast,slow,smoothed,envelope,threshold,bpm,variability,signal_quality,breath_cycle_ms,phase\n"
        val body = points.joinToString("\n") {
            listOf(
                it.timestamp, it.level, it.fast, it.slow, it.smoothed, it.envelope,
                it.threshold, it.bpm, it.variability, it.signalQuality, it.breathCycleMs, it.phase
            ).joinToString(",")
        }
        val file = File(context.cacheDir, "session_${sessionId}.csv")
        file.writeText(header + body)
        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }

    suspend fun exportSessionPdf(sessionId: Long): Uri = withContext(Dispatchers.IO) {
        val session = dao.getSession(sessionId) ?: error("Session not found")
        val points = dao.getSessionPoints(sessionId)
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(1080, 1440, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas
        val title = Paint().apply { textSize = 42f; isFakeBoldText = true }
        val section = Paint().apply { textSize = 28f; isFakeBoldText = true }
        val text = Paint().apply { textSize = 22f }

// ===== HEADER =====
        canvas.drawText("Breath PRO MAX Report", 60f, 80f, title)

// ===== SESSION =====
        canvas.drawText("СЕССИЯ", 60f, 150f, section)
        canvas.drawText("ID: $sessionId", 60f, 190f, text)
        canvas.drawText("Дата: ${fmtDate(session.startedAt)}", 60f, 220f, text)
        canvas.drawText("Длительность: ${session.durationMs / 1000}s", 60f, 250f, text)

// ===== METRICS =====
        canvas.drawText("ПОКАЗАТЕЛИ", 60f, 320f, section)
        canvas.drawText("Средний BPM: ${session.avgBpm}", 60f, 360f, text)
        canvas.drawText("Envelope: ${session.avgEnvelope}", 60f, 390f, text)
        canvas.drawText("Variability: ${session.avgVariability}", 60f, 420f, text)
        canvas.drawText("Качество сигнала: ${session.avgSignalQuality}", 60f, 450f, text)

// ===== AI =====
        canvas.drawText("АНАЛИЗ", 60f, 520f, section)
        canvas.drawText("Score: ${session.aiScore}", 60f, 560f, text)
        canvas.drawText("Риск: ${session.riskText}", 60f, 590f, text)
        canvas.drawText(session.summary, 60f, 620f, text)

        var x = 60f
        val visible = points.takeLast(120)

        val maxLevel = (visible.maxOfOrNull { it.smoothed.toDouble() }?.toFloat() ?: 1f)
            .coerceAtLeast(1f)
        val baseY = 900f
        val h = 300f

        val graphPaint = Paint().apply {
            strokeWidth = 3f
        }

        val gridPaint = Paint().apply {
            strokeWidth = 1f
            alpha = 80
        }

// сетка
        for (i in 0..5) {
            val y = baseY - (i * h / 5)
            canvas.drawLine(60f, y, 960f, y, gridPaint)
        }

// график
        for (i in 1 until visible.size) {
            val p1 = visible[i - 1]
            val p2 = visible[i]

            val step = 900f / visible.size.coerceAtLeast(2)

            val x1 = 60f + step * (i - 1)
            val x2 = 60f + step * i

            val y1 = baseY - (p1.smoothed / maxLevel) * h
            val y2 = baseY - (p2.smoothed / maxLevel) * h

            canvas.drawLine(x1, y1, x2, y2, graphPaint)
        }

        canvas.drawText("График дыхания", 60f, 850f, text)
        canvas.drawText("Smoothed signal preview", 60f, 620f, text)
        pdf.finishPage(page)

        val file = File(context.cacheDir, "session_${sessionId}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    }

    private fun apiFor(url: String): EspApi {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .connectTimeout(1200, TimeUnit.MILLISECONDS)
            .readTimeout(1200, TimeUnit.MILLISECONDS)
            .writeTimeout(1200, TimeUnit.MILLISECONDS)
            .addInterceptor(logging)
            .build()
        return Retrofit.Builder()
            .baseUrl(url.ensureSlash())
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EspApi::class.java)
    }

    private fun looksValid(dto: BreathPointDto): Boolean {
        val values = listOf(dto.level, dto.smoothed, dto.envelope, dto.bpm)
        return values.any { it != null }
    }

    private fun analyze(points: List<BreathPoint>): SessionAnalysis {
        if (points.isEmpty()) return SessionAnalysis(0f, 0f, 0f, 0f, 0, "нет данных", "Нет данных")
        fun avg(selector: (BreathPoint) -> Float): Float = points.map(selector).average().toFloat()
        val avgBpm = avg { it.bpm }
        val avgEnvelope = avg { it.envelope }
        val avgVar = avg { it.variability }
        val avgQuality = avg { it.signalQuality }
        var score = 100
        val notes = mutableListOf<String>()

        if (avgBpm > 22f) notes += "Частое дыхание (тахипноэ)"
        if (avgBpm < 8f) notes += "Редкое дыхание"

        if (avgVar > 1500f) notes += "Высокая нестабильность дыхания"
        else if (avgVar > 500f) notes += "Умеренная вариабельность"

        if (avgQuality < 30f) notes += "Низкое качество сигнала"
        else if (avgQuality < 60f) notes += "Среднее качество сигнала"

        val summary = if (notes.isEmpty())
            "Дыхание стабильное, отклонений не обнаружено"
        else
            "AI анализ: " + notes.joinToString(", ")
        score = score.coerceIn(0, 100)
        val risk = when {
            score < 40 -> "высокий"
            score < 70 -> "средний"
            else -> "низкий"
        }
        return SessionAnalysis(avgBpm, avgEnvelope, avgVar, avgQuality, score, risk, summary)
    }

    private fun fmtDate(ts: Long): String = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date(ts))
    private fun String.ensureSlash() = if (endsWith('/')) this else "$this/"
}
