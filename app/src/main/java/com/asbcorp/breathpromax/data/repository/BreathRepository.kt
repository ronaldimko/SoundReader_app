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
        val pageInfo = PdfDocument.PageInfo.Builder(1080, 1800, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 44f
            isFakeBoldText = true
        }
        val sectionPaint = Paint().apply {
            textSize = 28f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            textSize = 22f
        }
        val smallPaint = Paint().apply {
            textSize = 18f
        }
        val gridPaint = Paint().apply {
            strokeWidth = 1f
            alpha = 80
        }
        val dividerPaint = Paint().apply {
            strokeWidth = 2f
            alpha = 120
        }

        fun qualityText(v: Float): String = when {
            v >= 70f -> "высокое"
            v >= 40f -> "среднее"
            else -> "низкое"
        }

        fun format1(v: Float): String = String.format(Locale.US, "%.1f", v)
        fun format2(v: Float): String = String.format(Locale.US, "%.2f", v)

        val avgBpm = session.avgBpm
        val avgEnv = session.avgEnvelope
        val avgVar = session.avgVariability
        val avgQuality = session.avgSignalQuality

        val bpmValues = points.map { it.bpm }.filter { it > 0f }
        val smoothValues = points.map { it.smoothed }

        val minBpm = bpmValues.minOrNull() ?: 0f
        val maxBpm = bpmValues.maxOrNull() ?: 0f
        val minSmooth = smoothValues.minOrNull() ?: 0f
        val maxSmooth = smoothValues.maxOrNull() ?: 0f

        val durationSec = session.durationMs / 1000f
        val pointsCount = points.size

        val extendedSummary = buildString {
            append("Автоанализ: ")
            val notes = mutableListOf<String>()

            when {
                avgBpm > 22f -> notes += "частота дыхания повышена"
                avgBpm in 8f..22f -> notes += "частота дыхания в допустимых пределах"
                avgBpm > 0f -> notes += "частота дыхания снижена"
            }

            when {
                avgVar > 1500f -> notes += "вариабельность высокая"
                avgVar > 500f -> notes += "вариабельность умеренная"
                else -> notes += "ритм относительно ровный"
            }

            when {
                avgQuality < 30f -> notes += "качество сигнала низкое, измерение желательно повторить"
                avgQuality < 60f -> notes += "качество сигнала среднее"
                else -> notes += "качество сигнала хорошее"
            }

            append(notes.joinToString(", "))
        }

        // ===== HEADER =====
        canvas.drawText("Sound Reader Report", 60f, 80f, titlePaint)
        canvas.drawLine(60f, 100f, 1020f, 100f, dividerPaint)

        // ===== SESSION =====
        canvas.drawText("СЕССИЯ", 60f, 150f, sectionPaint)
        canvas.drawText("ID: $sessionId", 60f, 190f, textPaint)
        canvas.drawText("Дата: ${fmtDate(session.startedAt)}", 60f, 220f, textPaint)
        canvas.drawText("Длительность: ${format1(durationSec)} с", 60f, 250f, textPaint)
        canvas.drawText("Точек записано: $pointsCount", 60f, 280f, textPaint)

        // ===== METRICS LEFT =====
        canvas.drawText("ПОКАЗАТЕЛИ", 60f, 350f, sectionPaint)
        canvas.drawText("Средний BPM: ${format2(avgBpm)}", 60f, 390f, textPaint)
        canvas.drawText("Мин BPM: ${format2(minBpm)}", 60f, 420f, textPaint)
        canvas.drawText("Макс BPM: ${format2(maxBpm)}", 60f, 450f, textPaint)
        canvas.drawText("Envelope: ${format2(avgEnv)}", 60f, 480f, textPaint)

        // ===== METRICS RIGHT =====
        canvas.drawText("Variability: ${format2(avgVar)}", 560f, 390f, textPaint)
        canvas.drawText("Качество сигнала: ${format2(avgQuality)}", 560f, 420f, textPaint)
        canvas.drawText("Класс качества: ${qualityText(avgQuality)}", 560f, 450f, textPaint)
        canvas.drawText("Диапазон smoothed: ${format2(minSmooth)} .. ${format2(maxSmooth)}", 560f, 480f, textPaint)

        // ===== AI =====
        canvas.drawText("АНАЛИЗ", 60f, 560f, sectionPaint)
        canvas.drawText("Score: ${session.aiScore}", 60f, 600f, textPaint)
        canvas.drawText("Риск: ${session.riskText}", 60f, 630f, textPaint)
        canvas.drawText(session.summary, 60f, 660f, textPaint)
        canvas.drawText(extendedSummary, 60f, 700f, smallPaint)

        canvas.drawLine(60f, 730f, 1020f, 730f, dividerPaint)

        val visible = points.takeLast(140).ifEmpty { points }

        // =========================
        // GRAPH 1: SMOOTHED SIGNAL
        // =========================
        canvas.drawText("График дыхательного сигнала (smoothed)", 60f, 780f, sectionPaint)

        val g1Left = 120f
        val g1Right = 1000f
        val g1Top = 820f
        val g1Bottom = 1180f
        val g1Width = g1Right - g1Left
        val g1Height = g1Bottom - g1Top

        val smoothedMax = visible.maxOfOrNull { it.smoothed } ?: 1f
        val smoothedMin = visible.minOfOrNull { it.smoothed } ?: -1f
        val smoothedRange = (smoothedMax - smoothedMin).coerceAtLeast(1f)

        for (i in 0..5) {
            val y = g1Bottom - (i * g1Height / 5)
            canvas.drawLine(g1Left, y, g1Right, y, gridPaint)
            val value = smoothedMin + (smoothedRange * i / 5f)
            canvas.drawText(format1(value), 20f, y, smallPaint)
        }

        for (i in 0..4) {
            val x = g1Left + (i * g1Width / 4)
            canvas.drawLine(x, g1Top, x, g1Bottom, gridPaint)
            val sec = durationSec * i / 4f
            canvas.drawText("${format1(sec)}с", x - 20f, g1Bottom + 28f, smallPaint)
        }

        val signalPaint = Paint().apply {
            strokeWidth = 4f
            color = when {
                avgQuality > 70f -> 0xFF00C853.toInt()
                avgQuality > 40f -> 0xFFFFC107.toInt()
                else -> 0xFFD50000.toInt()
            }
        }

        for (i in 1 until visible.size) {
            val p1 = visible[i - 1]
            val p2 = visible[i]

            val x1 = g1Left + g1Width * (i - 1) / visible.size.toFloat()
            val x2 = g1Left + g1Width * i / visible.size.toFloat()

            val y1 = g1Bottom - ((p1.smoothed - smoothedMin) / smoothedRange) * g1Height
            val y2 = g1Bottom - ((p2.smoothed - smoothedMin) / smoothedRange) * g1Height

            canvas.drawLine(x1, y1, x2, y2, signalPaint)
        }

        canvas.drawRect(g1Left, g1Top, g1Right, g1Bottom, dividerPaint)

        // =========================
        // GRAPH 2: BPM
        // =========================
        canvas.drawText("График частоты дыхания (BPM)", 60f, 1280f, sectionPaint)

        val g2Left = 120f
        val g2Right = 1000f
        val g2Top = 1320f
        val g2Bottom = 1680f
        val g2Width = g2Right - g2Left
        val g2Height = g2Bottom - g2Top

        val bpmVisible = visible.map { if (it.bpm > 0f) it.bpm else avgBpm }
        val bpmMax = bpmVisible.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        val bpmMin = bpmVisible.minOrNull() ?: 0f
        val bpmRange = (bpmMax - bpmMin).coerceAtLeast(1f)

        for (i in 0..5) {
            val y = g2Bottom - (i * g2Height / 5)
            canvas.drawLine(g2Left, y, g2Right, y, gridPaint)
            val value = bpmMin + (bpmRange * i / 5f)
            canvas.drawText(format1(value), 20f, y, smallPaint)
        }

        for (i in 0..4) {
            val x = g2Left + (i * g2Width / 4)
            canvas.drawLine(x, g2Top, x, g2Bottom, gridPaint)
            val sec = durationSec * i / 4f
            canvas.drawText("${format1(sec)}с", x - 20f, g2Bottom + 28f, smallPaint)
        }

        val bpmPaint = Paint().apply {
            strokeWidth = 4f
            color = 0xFF2962FF.toInt()
        }

        for (i in 1 until bpmVisible.size) {
            val v1 = bpmVisible[i - 1]
            val v2 = bpmVisible[i]

            val x1 = g2Left + g2Width * (i - 1) / bpmVisible.size.toFloat()
            val x2 = g2Left + g2Width * i / bpmVisible.size.toFloat()

            val y1 = g2Bottom - ((v1 - bpmMin) / bpmRange) * g2Height
            val y2 = g2Bottom - ((v2 - bpmMin) / bpmRange) * g2Height

            canvas.drawLine(x1, y1, x2, y2, bpmPaint)
        }

        canvas.drawRect(g2Left, g2Top, g2Right, g2Bottom, dividerPaint)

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
        if (points.isEmpty()) {
            return SessionAnalysis(0f, 0f, 0f, 0f, 0, "нет данных", "Нет данных")
        }

        fun avg(selector: (BreathPoint) -> Float): Float =
            points.map(selector).average().toFloat()

        val avgBpm = avg { it.bpm }
        val avgEnvelope = avg { it.envelope }
        val avgVar = avg { it.variability }
        val avgQuality = avg { it.signalQuality }

        var score = 100
        val notes = mutableListOf<String>()

        if (avgBpm > 22f) {
            score -= 20
            notes += "Частое дыхание (тахипноэ)"
        } else if (avgBpm in 0.1f..7.9f) {
            score -= 20
            notes += "Редкое дыхание"
        }

        if (avgVar > 1500f) {
            score -= 20
            notes += "Высокая нестабильность дыхания"
        } else if (avgVar > 500f) {
            score -= 10
            notes += "Умеренная вариабельность"
        }

        if (avgQuality < 30f) {
            score -= 35
            notes += "Низкое качество сигнала"
        } else if (avgQuality < 60f) {
            score -= 15
            notes += "Среднее качество сигнала"
        }

        score = score.coerceIn(0, 100)

        val risk = when {
            score < 40 -> "высокий"
            score < 70 -> "средний"
            else -> "низкий"
        }

        val summary = if (notes.isEmpty()) {
            "Дыхание стабильное, выраженных отклонений не обнаружено"
        } else {
            "AI анализ: " + notes.joinToString(", ")
        }

        return SessionAnalysis(
            avgBpm,
            avgEnvelope,
            avgVar,
            avgQuality,
            score,
            risk,
            summary
        )
    }
    private fun fmtDate(ts: Long): String = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(Date(ts))
    private fun String.ensureSlash() = if (endsWith('/')) this else "$this/"
}
