package com.example.tp6_persistancelocale.data.local

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class ProfilSoignant(val nom: String = "", val specialite: String = "", val numeroOrdre: String = "")
object ProfilSerializer : Serializer<ProfilSoignant> {
    override val defaultValue = ProfilSoignant()
    override suspend fun readFrom(input: InputStream): ProfilSoignant = try {
        Json.decodeFromString(input.readBytes().decodeToString())
    } catch (e: SerializationException) { throw CorruptionException("Profil illisible", e) }
    override suspend fun writeTo(t: ProfilSoignant, output: OutputStream) {
        output.write(Json.encodeToString(t).encodeToByteArray())
    }
}
val Context.profilDataStore: DataStore<ProfilSoignant> by dataStore(fileName = "profil.json", serializer = ProfilSerializer)
class ProfilRepository(private val store: DataStore<ProfilSoignant>) {
    val profil: Flow<ProfilSoignant> = store.data
    suspend fun changerSpecialite(s: String) { store.updateData { it.copy(specialite = s) } }
    suspend fun changerNom(n: String) { store.updateData { it.copy(nom = n) } }
    suspend fun changerNumero(n: String) { store.updateData { it.copy(numeroOrdre = n) } }
}
