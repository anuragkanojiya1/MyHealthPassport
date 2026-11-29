package com.anuragkanojiya.myhealthpassport.feature.medication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.glance.appwidget.updateAll
import com.anuragkanojiya.myhealthpassport.data.local.database.AppDatabase
import com.anuragkanojiya.myhealthpassport.data.local.database.MedicationEntity
import com.anuragkanojiya.myhealthpassport.widget.MedicationAgendaWidget
import com.anuragkanojiya.myhealthpassport.widget.MedicationCompactWidget
import com.anuragkanojiya.myhealthpassport.widget.MedicationPlanWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MedicationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val medId = intent.getIntExtra(EXTRA_MEDICATION_ID, -1)
        val action = intent.action ?: return

        when (action) {
            ACTION_MEDICATION_REMINDER -> {
                val medName = intent.getStringExtra(EXTRA_MED_NAME) ?: "Medication"
                val dosage = intent.getStringExtra(EXTRA_MED_DOSAGE) ?: ""
                val time = intent.getStringExtra(EXTRA_MED_TIME) ?: ""
                val instructions = intent.getStringExtra(EXTRA_MED_INSTRUCTIONS) ?: ""
                val iconType = intent.getStringExtra(EXTRA_MED_ICON) ?: "sun"
                val days = intent.getStringExtra(EXTRA_MED_DAYS) ?: "Everyday"

                val med = MedicationEntity(
                    id = if (medId != -1) medId else 1,
                    medicationName = medName,
                    dosage = dosage,
                    time = time,
                    instructions = instructions,
                    isTaken = false,
                    iconType = iconType,
                    days = days
                )

                MedicationNotificationHelper.showMedicationNotification(context, med)
            }

            ACTION_MARK_TAKEN -> {
                if (medId != -1) {
                    MedicationNotificationHelper.dismissNotification(context, medId)
                    MedicationScheduler.cancelReminder(context, medId)

                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(context)
                        val dao = db.medicationDao()
                        val target = dao.getMedicationById(medId)
                        if (target != null) {
                            dao.updateMedication(target.copy(isTaken = true))
                        }
                        runCatching { MedicationCompactWidget.updateAll(context) }
                        runCatching { MedicationPlanWidget.updateAll(context) }
                        runCatching { MedicationAgendaWidget.updateAll(context) }
                    }
                    Toast.makeText(context, "Dose marked as taken ✓", Toast.LENGTH_SHORT).show()
                }
            }

            ACTION_SNOOZE -> {
                if (medId != -1) {
                    MedicationNotificationHelper.dismissNotification(context, medId)

                    val medName = intent.getStringExtra(EXTRA_MED_NAME) ?: "Medication"
                    val dosage = intent.getStringExtra(EXTRA_MED_DOSAGE) ?: ""
                    val instructions = intent.getStringExtra(EXTRA_MED_INSTRUCTIONS) ?: ""
                    val iconType = intent.getStringExtra(EXTRA_MED_ICON) ?: "sun"
                    val days = intent.getStringExtra(EXTRA_MED_DAYS) ?: "Everyday"
                    val snoozedTime = MedicationTimeUtils.getSnoozedTimeString(10)

                    val med = MedicationEntity(
                        id = medId,
                        medicationName = medName,
                        dosage = dosage,
                        time = snoozedTime,
                        instructions = instructions,
                        isTaken = false,
                        iconType = iconType,
                        days = days
                    )

                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(context)
                        val dao = db.medicationDao()
                        dao.updateMedication(med)
                        runCatching { MedicationCompactWidget.updateAll(context) }
                        runCatching { MedicationPlanWidget.updateAll(context) }
                        runCatching { MedicationAgendaWidget.updateAll(context) }
                    }

                    // Schedule single exact snooze alarm 10 minutes later
                    MedicationScheduler.scheduleSnoozeReminder(context, med, 10)
                    Toast.makeText(context, "Snoozed for 10 min (until $snoozedTime)", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    companion object {
        const val ACTION_MEDICATION_REMINDER = "com.anuragkanojiya.myhealthpassport.ACTION_MEDICATION_REMINDER"
        const val ACTION_MARK_TAKEN = "com.anuragkanojiya.myhealthpassport.ACTION_MARK_TAKEN"
        const val ACTION_SNOOZE = "com.anuragkanojiya.myhealthpassport.ACTION_SNOOZE"

        const val EXTRA_MEDICATION_ID = "extra_medication_id"
        const val EXTRA_MED_NAME = "extra_med_name"
        const val EXTRA_MED_DOSAGE = "extra_med_dosage"
        const val EXTRA_MED_TIME = "extra_med_time"
        const val EXTRA_MED_INSTRUCTIONS = "extra_med_instructions"
        const val EXTRA_MED_ICON = "extra_med_icon"
        const val EXTRA_MED_DAYS = "extra_med_days"
    }
}
