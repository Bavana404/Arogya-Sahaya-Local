package com.mindmatrix.arogyasahaya.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mindmatrix.arogyasahaya.R

object NotificationHelper {
    const val MEDICINE_CHANNEL_ID = "medicine_reminders"
    private const val CHANNEL_NAME = "Medicine reminders"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            MEDICINE_CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts for scheduled medicine doses"
            enableVibration(true)
            setBypassDnd(true)
        }

        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun showMedicineReminder(context: Context, medicineName: String, dosage: String, id: Int) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(context, MEDICINE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Time for $medicineName")
            .setContentText("Dose: $dosage")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Please take $medicineName. Dose: $dosage."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .build()

        NotificationManagerCompat.from(context).notify(id, notification)
    }
}
