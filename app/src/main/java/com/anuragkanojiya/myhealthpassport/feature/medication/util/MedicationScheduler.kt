package com.anuragkanojiya.myhealthpassport.feature.medication.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.anuragkanojiya.myhealthpassport.feature.medication.receiver.MedicationReceiver
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity
import java.util.Calendar
import java.util.Locale

object MedicationScheduler {

    fun scheduleMedicationReminder(context: Context, medication: MedicationEntity) {
        val triggerTime = parseTimeStringToMillis(medication.time)
        scheduleExactAlarm(context, medication, triggerTime)
    }

    fun scheduleSnoozeReminder(context: Context, medication: MedicationEntity, snoozeMinutes: Int = 10) {
        val triggerTime = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000L)
        scheduleExactAlarm(context, medication, triggerTime)
    }

    private fun scheduleExactAlarm(context: Context, medication: MedicationEntity, timeInMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, MedicationReceiver::class.java).apply {
            action = MedicationReceiver.ACTION_MEDICATION_REMINDER
            putExtra(MedicationReceiver.EXTRA_MEDICATION_ID, medication.id)
            putExtra(MedicationReceiver.EXTRA_MED_NAME, medication.medicationName)
            putExtra(MedicationReceiver.EXTRA_MED_DOSAGE, medication.dosage)
            putExtra(MedicationReceiver.EXTRA_MED_TIME, medication.time)
            putExtra(MedicationReceiver.EXTRA_MED_INSTRUCTIONS, medication.instructions)
            putExtra(MedicationReceiver.EXTRA_MED_ICON, medication.iconType)
            putExtra(MedicationReceiver.EXTRA_MED_DAYS, medication.days)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medication.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        }
    }

    fun cancelReminder(context: Context, medicationId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MedicationReceiver::class.java).apply {
            action = MedicationReceiver.ACTION_MEDICATION_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicationId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun parseTimeStringToMillis(timeStr: String): Long {
        val calendar = Calendar.getInstance()
        try {
            val parts = timeStr.trim().split(" ")
            if (parts.size == 2) {
                val timeParts = parts[0].split(":")
                var hour = timeParts[0].toInt()
                val minute = timeParts[1].toInt()
                val amPm = parts[1].uppercase(Locale.getDefault())

                if (amPm == "PM" && hour < 12) hour += 12
                if (amPm == "AM" && hour == 12) hour = 0

                calendar.set(Calendar.HOUR_OF_DAY, hour)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)

                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        } catch (e: Exception) {
            calendar.add(Calendar.MINUTE, 5)
        }
        return calendar.timeInMillis
    }
}
