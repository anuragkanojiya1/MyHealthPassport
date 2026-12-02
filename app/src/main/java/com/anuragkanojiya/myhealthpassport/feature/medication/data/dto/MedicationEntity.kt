package com.anuragkanojiya.myhealthpassport.feature.medication.data.dto

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicationName: String,
    val dosage: String = "",
    val time: String = "08:00 AM",
    val instructions: String = "",
    val isTaken: Boolean = false,
    val iconType: String = "sun",
    val days: String = "Everyday"
)