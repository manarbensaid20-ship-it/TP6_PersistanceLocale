package com.example.tp6_persistancelocale.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "parametres")
enum class Tri { NOM, AGE }
object Cles {
    val TRI = stringPreferencesKey("tri")
    val THEME_SOMBRE = booleanPreferencesKey("theme_sombre")
    val DERNIERE_SYNCHRO = longPreferencesKey("derniere_synchro")
}
data class Parametres(val tri: Tri = Tri.NOM, val themeSombre: Boolean = false, val derniereSynchro: Long? = null)

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    val parametres: Flow<Parametres> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            val tri = runCatching { Tri.valueOf(p[Cles.TRI] ?: Tri.NOM.name) }.getOrDefault(Tri.NOM)
            Parametres(tri, p[Cles.THEME_SOMBRE] ?: false, p[Cles.DERNIERE_SYNCHRO])
        }
    suspend fun setTri(tri: Tri) { dataStore.edit { it[Cles.TRI] = tri.name } }
    suspend fun setThemeSombre(actif: Boolean) { dataStore.edit { it[Cles.THEME_SOMBRE] = actif } }
    suspend fun setDerniereSynchro(millis: Long) { dataStore.edit { it[Cles.DERNIERE_SYNCHRO] = millis } }
}
