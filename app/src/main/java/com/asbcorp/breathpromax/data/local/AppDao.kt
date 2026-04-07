package com.asbcorp.breathpromax.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.asbcorp.breathpromax.data.model.PatientEntity
import com.asbcorp.breathpromax.data.model.SessionEntity
import com.asbcorp.breathpromax.data.model.SessionPointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM patients ORDER BY name ASC")
    fun observePatients(): Flow<List<PatientEntity>>

    @Insert
    suspend fun insertPatient(patient: PatientEntity): Long

    @Query("SELECT * FROM patients ORDER BY name ASC")
    suspend fun getPatientsOnce(): List<PatientEntity>

    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Insert
    suspend fun insertSessionPoints(points: List<SessionPointEntity>)

    @Query(
        """
        SELECT s.* FROM sessions s
        WHERE (:patientId IS NULL OR s.patientId = :patientId)
        ORDER BY s.startedAt DESC
        """
    )
    fun observeSessions(patientId: Long?): Flow<List<SessionEntity>>

    @Query("SELECT * FROM session_points WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getSessionPoints(sessionId: Long): List<SessionPointEntity>

    @Query("SELECT * FROM sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSession(sessionId: Long): SessionEntity?
}
