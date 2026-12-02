package com.anuragkanojiya.myhealthpassport.feature.emergency.domain.repository

import com.anuragkanojiya.myhealthpassport.feature.emergency.data.datasource.local.EmergencyContactDao
import com.anuragkanojiya.myhealthpassport.feature.emergency.data.dto.EmergencyContactEntity
import kotlinx.coroutines.flow.Flow

class EmergencyContactRepository(private val dao: EmergencyContactDao) {

    val allContacts: Flow<List<EmergencyContactEntity>> = dao.getAllContacts()

    suspend fun insert(contact: EmergencyContactEntity) {
        dao.insertContact(contact)
    }

    suspend fun delete(contact: EmergencyContactEntity) {
        dao.deleteContact(contact)
    }
}