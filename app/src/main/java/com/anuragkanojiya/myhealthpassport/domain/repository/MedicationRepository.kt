package com.anuragkanojiya.myhealthpassport.domain.repository

import com.anuragkanojiya.myhealthpassport.data.local.database.MedicationDao
import com.anuragkanojiya.myhealthpassport.data.local.database.MedicationEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicationRepository @Inject constructor(
    private val medicationDao: MedicationDao
) {

    val allMedications: Flow<List<MedicationEntity>> = medicationDao.getAllMedications()

    suspend fun insert(medication: MedicationEntity) {
        medicationDao.insertMedication(medication)
    }

    suspend fun update(medication: MedicationEntity) {
        medicationDao.updateMedication(medication)
    }

    suspend fun delete(medication: MedicationEntity) {
        medicationDao.deleteMedication(medication)
    }
}
