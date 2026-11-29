package com.anuragkanojiya.myhealthpassport.data.local.database

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anuragkanojiya.myhealthpassport.domain.repository.EmergencyContactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EmergencyContactViewModel(private val repository: EmergencyContactRepository) : ViewModel() {

    val contacts = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addContact(name: String, phone: String) {
        viewModelScope.launch {
            repository.insert(EmergencyContactEntity(name = name, phone = phone))
        }
    }

    fun removeContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            repository.delete(contact)
        }
    }
}
