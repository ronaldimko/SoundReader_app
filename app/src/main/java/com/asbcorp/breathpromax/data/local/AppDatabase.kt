package com.asbcorp.breathpromax.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.asbcorp.breathpromax.data.model.PatientEntity
import com.asbcorp.breathpromax.data.model.SessionEntity
import com.asbcorp.breathpromax.data.model.SessionPointEntity

@Database(
    entities = [PatientEntity::class, SessionEntity::class, SessionPointEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "breath_pro_max.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
