package com.anuragkanojiya.myhealthpassport.feature.medication.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.anuragkanojiya.myhealthpassport.MainActivity
import com.anuragkanojiya.myhealthpassport.R
import com.anuragkanojiya.myhealthpassport.feature.medication.receiver.MedicationReceiver
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity

object MedicationNotificationHelper {

    const val CHANNEL_ID = "medication_reminders_channel"
    const val CHANNEL_NAME = "Medication Reminders"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for scheduled medication doses and snoozes"
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showMedicationNotification(context: Context, medication: MedicationEntity) {
        createNotificationChannel(context)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Content intent: Opens MainActivity when notification is tapped
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            medication.id,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 1: Mark as Taken
        val markTakenIntent = Intent(context, MedicationReceiver::class.java).apply {
            action = MedicationReceiver.ACTION_MARK_TAKEN
            putExtra(MedicationReceiver.EXTRA_MEDICATION_ID, medication.id)
        }
        val markTakenPendingIntent = PendingIntent.getBroadcast(
            context,
            medication.id * 10 + 1,
            markTakenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action 2: Snooze 10 min
        val snoozeIntent = Intent(context, MedicationReceiver::class.java).apply {
            action = MedicationReceiver.ACTION_SNOOZE
            putExtra(MedicationReceiver.EXTRA_MEDICATION_ID, medication.id)
            putExtra(MedicationReceiver.EXTRA_MED_NAME, medication.medicationName)
            putExtra(MedicationReceiver.EXTRA_MED_DOSAGE, medication.dosage)
            putExtra(MedicationReceiver.EXTRA_MED_TIME, medication.time)
            putExtra(MedicationReceiver.EXTRA_MED_INSTRUCTIONS, medication.instructions)
            putExtra(MedicationReceiver.EXTRA_MED_ICON, medication.iconType)
            putExtra(MedicationReceiver.EXTRA_MED_DAYS, medication.days)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            medication.id * 10 + 2,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = buildString {
            if (medication.dosage.isNotBlank()) append("Dose: ${medication.dosage}")
            if (medication.instructions.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(medication.instructions)
            }
            if (isEmpty()) append("Time to take your medicine")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("💊 Medication Reminder: ${medication.medicationName}")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .addAction(R.drawable.logo_transparent, "✓ Mark as Taken", markTakenPendingIntent)
            .addAction(R.drawable.logo_transparent, "Snooze 10 min", snoozePendingIntent)
            .build()

        notificationManager.notify(medication.id, notification)
    }

    fun dismissNotification(context: Context, medicationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(medicationId)
    }
}
