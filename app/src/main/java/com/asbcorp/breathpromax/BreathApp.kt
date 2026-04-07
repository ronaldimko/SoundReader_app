package com.asbcorp.breathpromax

import android.app.Application
import com.asbcorp.breathpromax.data.local.AppDatabase
import com.asbcorp.breathpromax.data.repository.BreathRepository

class BreathApp : Application() {
    lateinit var repository: BreathRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.build(this)
        repository = BreathRepository(this, db)
    }
}
