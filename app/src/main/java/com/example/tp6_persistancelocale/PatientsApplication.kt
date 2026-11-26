package com.example.tp6_persistancelocale

import android.app.Application
import androidx.room.Room
import com.example.tp6_persistancelocale.data.local.*
import com.example.tp6_persistancelocale.data.remote.ApiClient
import com.example.tp6_persistancelocale.data.repository.OfflinePatientRepository

class AppContainer(context: android.content.Context) {
    private val database by lazy { Room.databaseBuilder(context, AppDatabase::class.java, "patients.db").build() }
    val preferences by lazy { UserPreferencesRepository(context.dataStore) }
    val profil by lazy { ProfilRepository(context.profilDataStore) }
    val patients by lazy { OfflinePatientRepository(ApiClient.service, database.patientDao(), preferences) }
}
class PatientsApplication : Application() {
    lateinit var container: AppContainer
        private set
    override fun onCreate() { super.onCreate(); container = AppContainer(this) }
}
