package com.anuragkanojiya.myhealthpassport.feature.health.presentation.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.anuragkanojiya.myhealthpassport.R
import com.anuragkanojiya.myhealthpassport.feature.health.domain.model.HealthInfoState
import com.anuragkanojiya.myhealthpassport.feature.health.domain.model.UserHealthData
import com.anuragkanojiya.myhealthpassport.feature.health.domain.repository.HealthRepository
import com.anuragkanojiya.myhealthpassport.widget.HealthChartWidget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HealthViewModel @Inject constructor(
    private val repository: HealthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthInfoState())
    val uiState = _uiState.asStateFlow()

    fun updateState(newState: HealthInfoState) {
        _uiState.value = newState
    }

    fun saveHealthData(
        userHealthData: UserHealthData,
        context: Context
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.saveHealthData(userHealthData)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                Toast.makeText(context, context.getString(R.string.health_saved_successfully), Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                Toast.makeText(context, e.message ?: context.getString(R.string.health_save_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun fetchMedicalIDs(
        context: Context,
        onResult: (List<String>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.fetchMedicalIDs()
            result.onSuccess { ids ->
                onResult(ids)
            }.onFailure { e ->
                Toast.makeText(context, context.getString(R.string.health_fetch_ids_error, e.message ?: ""), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun retrieveHealthData(
        medicalID: String,
        context: Context,
        onData: (UserHealthData) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.retrieveHealthData(medicalID)
            result.onSuccess { data ->
                onData(data)
            }.onFailure { e ->
                Toast.makeText(context, e.message ?: context.getString(R.string.health_retrieval_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun delete(
        medicalID: String,
        context: Context,
        navController: NavController
    ) {
        viewModelScope.launch {
            val result = repository.deleteHealthData(medicalID)
            result.onSuccess {
                Toast.makeText(context, context.getString(R.string.health_deleted_successfully), Toast.LENGTH_SHORT).show()
                try {
                    HealthChartWidget.updateAll(context)
                } catch (exception: Exception) {
                    Log.e("HealthViewModel", "Unable to refresh health widget", exception)
                }
                navController.popBackStack()
            }.onFailure { e ->
                Toast.makeText(context, e.message ?: context.getString(R.string.health_delete_error), Toast.LENGTH_SHORT).show()
            }
        }
    }

    suspend fun getLatestHealthData(context: Context): UserHealthData? {
        return repository.getLatestHealthData()
    }

    fun fetchAllHealthData(
        context: Context,
        onResult: (List<UserHealthData>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.fetchAllHealthData()
            result.onSuccess { data ->
                onResult(data)
            }.onFailure { e ->
                Toast.makeText(context, context.getString(R.string.health_fetch_records_error, e.message ?: ""), Toast.LENGTH_SHORT).show()
                onResult(emptyList()) // Signal end of loading even on failure
            }
        }
    }
}