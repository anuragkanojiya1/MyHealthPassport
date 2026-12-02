package com.anuragkanojiya.myhealthpassport.feature.settings.presenation.viewmodel

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anuragkanojiya.myhealthpassport.BuildConfig
import com.anuragkanojiya.myhealthpassport.feature.settings.data.repository.UserPreferencesRepository
import com.anuragkanojiya.myhealthpassport.di.IoDispatcher
import com.anuragkanojiya.myhealthpassport.feature.settings.presenation.event.SettingsEvent
import com.anuragkanojiya.myhealthpassport.feature.settings.presenation.state.SettingsUiState
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: UserPreferencesRepository,
    private val auth: FirebaseAuth,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = combine(
        repository.isDarkModeFlow,
        repository.apiKeyFlow,
        repository.appLanguageFlow,
        _uiState
    ) { isDarkMode, apiKey, appLanguage, localUi ->
        // Merge repository-driven values with UI-only state (dialog, tempName, etc.)
        localUi.copy(
            userEmail = auth.currentUser?.email ?: "No Email",
            isDarkMode = isDarkMode,
            hasApiKey = !apiKey.isNullOrBlank(),
            selectedLanguageTag = appLanguage,
            appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.BUILD_TYPE})"
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.ToggleDarkMode -> {
                viewModelScope.launch(ioDispatcher) { repository.setDarkMode(event.enabled) }
            }

            is SettingsEvent.SignOut -> auth.signOut()
            is SettingsEvent.ClearApiKey -> {
                viewModelScope.launch(ioDispatcher) { repository.clearApiKey() }
            }
            is SettingsEvent.ShowNameDialog -> {
                _uiState.update { it.copy(
                    isNameDialogOpen = event.show,
                    // Initialize temp name with current name when opening
                    tempUserName = if (event.show) it.userName else ""
                ) }
            }
            is SettingsEvent.UpdateTempName -> {
                _uiState.update { it.copy(tempUserName = event.name) }
            }
            is SettingsEvent.SaveUserName -> {
                val newName = _uiState.value.tempUserName
                _uiState.update {
                    it.copy(
                        userName = newName,
                        isNameDialogOpen = false
                    )
                }
                viewModelScope.launch(ioDispatcher) {
                    repository.saveUserName(newName)
                }
            }
            is SettingsEvent.ShowLanguageDialog -> {
                _uiState.update { it.copy(isLanguageDialogOpen = event.show) }
            }
            is SettingsEvent.SelectLanguage -> {
                val tag = event.languageTag
                _uiState.update { it.copy(selectedLanguageTag = tag, isLanguageDialogOpen = false) }
                viewModelScope.launch(ioDispatcher) {
                    repository.saveAppLanguage(tag)
                }
                val localeList = if (tag.isEmpty()) {
                    LocaleListCompat.getEmptyLocaleList()
                } else {
                    LocaleListCompat.forLanguageTags(tag)
                }
                AppCompatDelegate.setApplicationLocales(localeList)
            }

            else -> {}
        }
    }

    fun saveUserName(userName: String){
        viewModelScope.launch(ioDispatcher) {
            repository.saveUserName(userName)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch(ioDispatcher) {
            repository.setDarkMode(enabled)
        }
    }

    fun signOut() {
        auth.signOut()
    }

    fun clearApiKey() {
        viewModelScope.launch(ioDispatcher) {
            repository.clearApiKey()
        }
    }
}