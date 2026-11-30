package com.anuragkanojiya.myhealthpassport.widget

import android.content.Context
import android.util.Log
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.anuragkanojiya.myhealthpassport.data.local.database.AppDatabase

class MarkMedicationTakenAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val medId = parameters[medicationIdKey]
        if (medId == null) {
            Log.w("MedicationWidget", "Mark-taken action received without a medication ID")
            return
        }
        val db = AppDatabase.getDatabase(context)
        val dao = db.medicationDao()
        val target = dao.getMedicationById(medId)
        if (target != null) {
            dao.updateMedication(target.copy(isTaken = true))
            refreshMedicationWidgets(context)
        } else {
            Log.w("MedicationWidget", "Medication $medId no longer exists")
        }
    }

    companion object {
        val medicationIdKey = ActionParameters.Key<Int>("medication_id")
    }
}
