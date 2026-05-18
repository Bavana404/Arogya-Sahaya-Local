package com.mindmatrix.arogyasahaya.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mindmatrix.arogyasahaya.ArogyaApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val app = context.applicationContext as ArogyaApp
            val scheduler = ReminderScheduler(context)
            app.repository.activeMedicines().forEach { scheduler.schedule(it) }
            pendingResult.finish()
        }
    }
}
