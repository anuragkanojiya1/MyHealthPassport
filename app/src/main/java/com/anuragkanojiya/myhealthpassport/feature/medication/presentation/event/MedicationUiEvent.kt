package com.anuragkanojiya.myhealthpassport.feature.medication.presentation.event

import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity

sealed interface MedicationUiEvent {
    data class MarkAsTaken(val medication: MedicationEntity) : MedicationUiEvent
    data class Snooze(val medication: MedicationEntity, val minutes: Int = 10) : MedicationUiEvent
    data class AddMedication(
        val name: String,
        val dosage: String,
        val time: String,
        val instructions: String,
        val iconType: String,
        val days: String = "Everyday"
    ) : MedicationUiEvent
    data class DeleteMedication(val medication: MedicationEntity) : MedicationUiEvent
    object ToggleAddDialog : MedicationUiEvent
}