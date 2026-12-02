package com.anuragkanojiya.myhealthpassport.feature.medication.domain.repository

import com.anuragkanojiya.myhealthpassport.feature.medication.data.datasource.local.MedicationDao
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity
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