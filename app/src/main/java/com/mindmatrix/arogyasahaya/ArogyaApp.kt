package com.mindmatrix.arogyasahaya

import android.app.Application
import com.mindmatrix.arogyasahaya.data.AppDatabase
import com.mindmatrix.arogyasahaya.data.HealthRepository
import com.mindmatrix.arogyasahaya.reminders.NotificationHelper

class ArogyaApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: HealthRepository by lazy { HealthRepository(database.healthDao()) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
    }
}
