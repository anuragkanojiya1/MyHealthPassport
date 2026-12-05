package com.anuragkanojiya.myhealthpassport.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.anuragkanojiya.myhealthpassport.feature.emergency.data.datasource.local.EmergencyContactDao
import com.anuragkanojiya.myhealthpassport.feature.emergency.data.dto.EmergencyContactEntity
import com.anuragkanojiya.myhealthpassport.feature.medication.data.datasource.local.MedicationDao
import com.anuragkanojiya.myhealthpassport.feature.medication.data.dto.MedicationEntity

@Database(
    entities = [EmergencyContactEntity::class, MedicationEntity::class],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): EmergencyContactDao
    abstract fun medicationDao(): MedicationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_health_passport_db"
                )
                .fallbackToDestructiveMigrationFrom(true, 1, 2)
                .addMigrations(*DatabaseMigrations.ALL)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}