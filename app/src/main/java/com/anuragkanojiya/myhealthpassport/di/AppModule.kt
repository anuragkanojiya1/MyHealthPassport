package com.anuragkanojiya.myhealthpassport.di

import android.content.Context
import androidx.work.WorkManager
import com.anuragkanojiya.myhealthpassport.core.database.AppDatabase
import com.anuragkanojiya.myhealthpassport.feature.emergency.data.datasource.local.EmergencyContactDao
import com.anuragkanojiya.myhealthpassport.feature.medication.data.datasource.local.MedicationDao
import com.anuragkanojiya.myhealthpassport.feature.health.data.repository.HealthRepositoryImpl
import com.anuragkanojiya.myhealthpassport.feature.health.domain.repository.HealthRepository
import com.anuragkanojiya.myhealthpassport.core.security.CryptoManager
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.JsonSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = Firebase.firestore

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder()
        .registerTypeAdapter(Timestamp::class.java, JsonSerializer<Timestamp> { src, _, _ ->
            com.google.gson.JsonPrimitive(src.seconds)
        })
        .registerTypeAdapter(Timestamp::class.java, JsonDeserializer { json, _, _ ->
            Timestamp(json.asLong, 0)
        })
        .create()

    @Provides
    @Singleton
    fun provideCryptoManager(): CryptoManager = CryptoManager()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager = 
        WorkManager.getInstance(context)

    @Provides
    @Singleton
    fun provideHealthRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth,
        gson: Gson,
        cryptoManager: CryptoManager
    ): HealthRepository = HealthRepositoryImpl(firestore, auth, gson, cryptoManager)

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideEmergencyContactDao(db: AppDatabase): EmergencyContactDao {
        return db.contactDao()
    }

    @Provides
    @Singleton
    fun provideMedicationDao(db: AppDatabase): MedicationDao {
        return db.medicationDao()
    }
}
