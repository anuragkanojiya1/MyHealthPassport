package com.anuragkanojiya.myhealthpassport.feature.medication.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity
import com.anuragkanojiya.myhealthpassport.feature.medication.domain.repository.MedicationRepository
import com.anuragkanojiya.myhealthpassport.feature.medication.util.MedicationNotificationHelper
import com.anuragkanojiya.myhealthpassport.feature.medication.util.MedicationScheduler
import com.anuragkanojiya.myhealthpassport.feature.medication.util.MedicationTimeUtils
import com.anuragkanojiya.myhealthpassport.feature.medication.presentation.event.MedicationUiEvent
import com.anuragkanojiya.myhealthpassport.feature.medication.presentation.state.MedicationUiState
import com.anuragkanojiya.myhealthpassport.widget.refreshMedicationWidgets
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicationViewModel @Inject constructor(
    private val repository: MedicationRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicationUiState())
    val uiState: StateFlow<MedicationUiState> = _uiState.asStateFlow()

    init {
        loadMedications()
    }

    private fun loadMedications() {
        viewModelScope.launch {
            repository.allMedications.collect { list ->
                val sortedList = list.sortedBy { MedicationTimeUtils.parseTimeStringToMillis(it.time) }
                val takenCount = sortedList.count { it.isTaken }
                val totalCount = sortedList.size
                val upNext = sortedList.firstOrNull { !it.isTaken } ?: sortedList.firstOrNull()
                val nextTime = upNext?.time ?: "Completed for today"

                _uiState.update {
                    it.copy(
                        medications = sortedList,
                        upNextMedication = upNext,
                        totalDoses = totalCount,
                        takenDoses = takenCount,
                        nextDoseTime = nextTime
                    )
                }
                updateWidgets()
            }
        }
    }

    private fun updateWidgets() {
        viewModelScope.launch(Dispatchers.IO) {
            refreshMedicationWidgets(context)
        }
    }

    fun onEvent(event: MedicationUiEvent) {
        when (event) {
            is MedicationUiEvent.MarkAsTaken -> {
                viewModelScope.launch {
                    repository.update(event.medication.copy(isTaken = true))
                    MedicationNotificationHelper.dismissNotification(context, event.medication.id)
                    MedicationScheduler.cancelReminder(context, event.medication.id)
                    updateWidgets()
                }
            }
            is MedicationUiEvent.Snooze -> {
                viewModelScope.launch {
                    val snoozedTime = MedicationTimeUtils.getSnoozedTimeString(event.minutes)
                    val updatedMed = event.medication.copy(time = snoozedTime, isTaken = false)
                    repository.update(updatedMed)
                    MedicationNotificationHelper.dismissNotification(context, updatedMed.id)
                    MedicationScheduler.scheduleSnoozeReminder(context, updatedMed, event.minutes)
                    updateWidgets()
                }
            }
            is MedicationUiEvent.AddMedication -> {
                viewModelScope.launch {
                    val newMed = MedicationEntity(
                        medicationName = event.name,
                        dosage = event.dosage,
                        time = event.time,
                        instructions = event.instructions,
                        isTaken = false,
                        iconType = event.iconType,
                        days = event.days
                    )
                    repository.insert(newMed)
                    MedicationScheduler.scheduleMedicationReminder(context, newMed)
                    _uiState.update { it.copy(showAddDialog = false) }
                    updateWidgets()
                }
            }
            is MedicationUiEvent.DeleteMedication -> {
                viewModelScope.launch {
                    repository.delete(event.medication)
                    MedicationNotificationHelper.dismissNotification(context, event.medication.id)
                    MedicationScheduler.cancelReminder(context, event.medication.id)
                    updateWidgets()
                }
            }
            MedicationUiEvent.ToggleAddDialog -> {
                _uiState.update { it.copy(showAddDialog = !it.showAddDialog) }
            }
        }
    }
}