
package com.example.tp6_persistancelocale.data.repository

import com.example.tp6_persistancelocale.data.local.*
import com.example.tp6_persistancelocale.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface PatientRepository {
    fun observePatients(): Flow<List<Patient>>
    suspend fun refresh()
    suspend fun ajouterPatient(patient: Patient)
}

class OfflinePatientRepository(
    private val api: PatientApiService,
    private val dao: PatientDao,
    private val prefs: UserPreferencesRepository
) : PatientRepository {

    override fun observePatients(): Flow<List<Patient>> =
        dao.observerTous().map { rows ->
            rows.map {
                Patient(it.id, it.nom, it.prenom, it.age)
            }
        }

    override suspend fun ajouterPatient(patient: Patient) {
        dao.ajouter(
            PatientEntity(
                id = patient.id,
                nom = patient.nom,
                prenom = patient.prenom,
                age = patient.age
            )
        )
    }

    override suspend fun refresh() {
        val distants = api.getPatients()

        dao.remplacerTout(
            distants.map {
                PatientEntity(
                    id = it.id,
                    nom = it.nom,
                    prenom = it.prenom,
                    age = it.age
                )
            }
        )

        prefs.setDerniereSynchro(System.currentTimeMillis())
    }
}
