package com.anuragkanojiya.myhealthpassport.feature.medication.presentation.state

import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity

data class MedicationUiState(
    val medications: List<MedicationEntity> = emptyList(),
    val upNextMedication: MedicationEntity? = null,
    val totalDoses: Int = 0,
    val takenDoses: Int = 0,
    val nextDoseTime: String = "",
    val isLoading: Boolean = false,
    val showAddDialog: Boolean = false
)