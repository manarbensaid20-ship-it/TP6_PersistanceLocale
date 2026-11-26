
package com.example.tp6_persistancelocale.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String,
    val nom: String,
    val prenom: String,
    val age: Int
)

@Dao
interface PatientDao {

    @Query("SELECT * FROM patients")
    fun observerTous(): Flow<List<PatientEntity>>

    @Upsert
    suspend fun ajouter(patient: PatientEntity)

    @Upsert
    suspend fun upsertTous(patients: List<PatientEntity>)

    @Query("DELETE FROM patients")
    suspend fun toutSupprimer()

    @Transaction
    suspend fun remplacerTout(patients: List<PatientEntity>) {
        toutSupprimer()
        upsertTous(patients)
    }
}

@Database(
    entities = [PatientEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
}
