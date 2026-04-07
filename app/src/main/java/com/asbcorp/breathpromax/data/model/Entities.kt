package com.asbcorp.breathpromax.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = PatientEntity::class,
            parentColumns = ["id"],
            childColumns = ["patientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("patientId")]
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientId: Long,
    val startedAt: Long,
    val endedAt: Long,
    val durationMs: Long,
    val avgBpm: Float,
    val avgEnvelope: Float,
    val avgVariability: Float,
    val avgSignalQuality: Float,
    val aiScore: Int,
    val riskText: String,
    val summary: String,
    val deviceUrl: String
)

@Entity(
    tableName = "session_points",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class SessionPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val timestamp: Long,
    val level: Float,
    val fast: Float,
    val slow: Float,
    val smoothed: Float,
    val envelope: Float,
    val threshold: Float,
    val bpm: Float,
    val variability: Float,
    val signalQuality: Float,
    val breathCycleMs: Float,
    val phase: String
)

@Serializable
data class BreathPointDto(
    val timestamp: Long? = null,
    val level: Float? = null,
    val fast: Float? = null,
    val slow: Float? = null,
    val smoothed: Float? = null,
    val envelope: Float? = null,
    val threshold: Float? = null,
    val bpm: Float? = null,
    val variability: Float? = null,
    @SerialName("signal_quality") val signalQuality: Float? = null,
    @SerialName("breath_cycle_ms") val breathCycleMs: Float? = null,
    val phase: String? = null
)

data class BreathPoint(
    val timestamp: Long,
    val level: Float,
    val fast: Float,
    val slow: Float,
    val smoothed: Float,
    val envelope: Float,
    val threshold: Float,
    val bpm: Float,
    val variability: Float,
    val signalQuality: Float,
    val breathCycleMs: Float,
    val phase: String
)

data class SessionAnalysis(
    val avgBpm: Float,
    val avgEnvelope: Float,
    val avgVariability: Float,
    val avgSignalQuality: Float,
    val aiScore: Int,
    val riskText: String,
    val summary: String
)

data class SessionWithPatient(
    val session: SessionEntity,
    val patientName: String
)

fun BreathPointDto.toDomain(): BreathPoint = BreathPoint(
    timestamp = timestamp ?: System.currentTimeMillis(),
    level = level ?: 0f,
    fast = fast ?: 0f,
    slow = slow ?: 0f,
    smoothed = smoothed ?: 0f,
    envelope = envelope ?: 0f,
    threshold = threshold ?: 0f,
    bpm = bpm ?: 0f,
    variability = variability ?: 0f,
    signalQuality = signalQuality ?: 0f,
    breathCycleMs = breathCycleMs ?: 0f,
    phase = phase ?: "pause"
)
