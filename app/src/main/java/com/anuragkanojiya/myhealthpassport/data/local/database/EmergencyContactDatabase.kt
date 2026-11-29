package com.anuragkanojiya.myhealthpassport.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EmergencyContactEntity::class, MedicationEntity::class],
    version = 3,
    exportSchema = false
)
abstract class EmergencyContactDatabase : RoomDatabase() {
    abstract fun contactDao(): EmergencyContactDao
    abstract fun medicationDao(): MedicationDao

    companion object {
        @Volatile
        private var INSTANCE: EmergencyContactDatabase? = null

        fun getDatabase(context: Context): EmergencyContactDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EmergencyContactDatabase::class.java,
                    "emergency_contacts_db"
                )
                .fallbackToDestructiveMigration(true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
