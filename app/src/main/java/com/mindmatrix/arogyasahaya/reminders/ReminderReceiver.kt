package com.mindmatrix.arogyasahaya.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mindmatrix.arogyasahaya.ArogyaApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_MEDICINE_ID, 0L)
        val name = intent.getStringExtra(EXTRA_MEDICINE_NAME).orEmpty()
        val dosage = intent.getStringExtra(EXTRA_DOSAGE).orEmpty()

        NotificationHelper.showMedicineReminder(context, name.ifBlank { "medicine" }, dosage, id.toInt())

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val app = context.applicationContext as ArogyaApp
            val medicine = app.repository.medicineById(id)
            if (medicine != null && medicine.active) {
                ReminderScheduler(context).schedule(medicine)
            }
            pendingResult.finish()
        }
    }

    companion object {
        const val EXTRA_MEDICINE_ID = "medicine_id"
        const val EXTRA_MEDICINE_NAME = "medicine_name"
        const val EXTRA_DOSAGE = "dosage"
    }
}
