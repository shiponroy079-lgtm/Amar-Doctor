package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.HealthcareRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NoakhaliHealthApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: HealthcareRepository by lazy { HealthcareRepository(database) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
