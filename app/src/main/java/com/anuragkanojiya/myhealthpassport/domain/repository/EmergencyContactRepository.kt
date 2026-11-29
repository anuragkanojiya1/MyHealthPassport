package com.anuragkanojiya.myhealthpassport.domain.repository

import com.anuragkanojiya.myhealthpassport.data.local.database.EmergencyContactDao
import com.anuragkanojiya.myhealthpassport.data.local.database.EmergencyContactEntity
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