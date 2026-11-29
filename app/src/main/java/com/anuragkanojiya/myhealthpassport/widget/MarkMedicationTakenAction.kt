package com.anuragkanojiya.myhealthpassport.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.anuragkanojiya.myhealthpassport.data.local.database.AppDatabase

class MarkMedicationTakenAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val medId = parameters[medicationIdKey] ?: return
        val db = AppDatabase.getDatabase(context)
        val dao = db.medicationDao()
        val target = dao.getMedicationById(medId)
        if (target != null) {
            dao.updateMedication(target.copy(isTaken = true))
            runCatching { MedicationCompactWidget.updateAll(context) }
            runCatching { MedicationPlanWidget.updateAll(context) }
            runCatching { MedicationAgendaWidget.updateAll(context) }
        }
    }

    companion object {
        val medicationIdKey = ActionParameters.Key<Int>("medication_id")
    }
}
