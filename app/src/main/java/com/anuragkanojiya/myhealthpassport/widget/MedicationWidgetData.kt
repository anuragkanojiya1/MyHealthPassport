package com.anuragkanojiya.myhealthpassport.widget

import android.content.Context
import android.util.Log
import androidx.glance.appwidget.updateAll
import com.anuragkanojiya.myhealthpassport.core.database.AppDatabase
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity
import com.anuragkanojiya.myhealthpassport.feature.medication.util.MedicationTimeUtils

internal data class MedicationWidgetData(
    val medications: List<MedicationEntity>,
    val isAvailable: Boolean
)

internal suspend fun loadMedicationWidgetData(context: Context): MedicationWidgetData =
    try {
        val medications = AppDatabase.getDatabase(context.applicationContext)
            .medicationDao()
            .getAllMedicationsList()
            .sortedBy { MedicationTimeUtils.parseTimeStringToMillis(it.time) }
        MedicationWidgetData(medications = medications, isAvailable = true)
    } catch (exception: Exception) {
        Log.e("MedicationWidget", "Unable to load medication data for widget", exception)
        MedicationWidgetData(medications = emptyList(), isAvailable = false)
    }

internal suspend fun refreshMedicationWidgets(context: Context) {
    val appContext = context.applicationContext
    try {
        MedicationCompactWidget.updateAll(appContext)
    } catch (exception: Exception) {
        Log.e("MedicationWidget", "Unable to refresh compact medication widget", exception)
    }
    try {
        MedicationPlanWidget.updateAll(appContext)
    } catch (exception: Exception) {
        Log.e("MedicationWidget", "Unable to refresh medication plan widget", exception)
    }
    try {
        MedicationAgendaWidget.updateAll(appContext)
    } catch (exception: Exception) {
        Log.e("MedicationWidget", "Unable to refresh medication agenda widget", exception)
    }
}
