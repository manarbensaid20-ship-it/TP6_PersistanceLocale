
package com.example.tp6_persistancelocale.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tp6_persistancelocale.data.local.*
import com.example.tp6_persistancelocale.data.remote.Patient
import com.example.tp6_persistancelocale.data.repository.PatientRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

data class PatientsEcranState(
    val patients: List<Patient> = emptyList(),
    val horsLigne: Boolean = false,
    val derniereSynchro: Long? = null,
    val chargement: Boolean = false
)

class PatientsViewModel(
    private val repo: PatientRepository,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val horsLigne = MutableStateFlow(false)
    private val chargement = MutableStateFlow(false)

    val uiState: StateFlow<PatientsEcranState> =
        combine(
            repo.observePatients(),
            prefs.parametres,
            horsLigne,
            chargement
        ) { patients, p, hl, loading ->

            val tries = when (p.tri) {
                Tri.NOM -> patients.sortedBy {
                    "${it.nom} ${it.prenom}".lowercase()
                }

                Tri.AGE -> patients.sortedBy { it.age }
            }

            PatientsEcranState(
                patients = tries,
                horsLigne = hl,
                derniereSynchro = p.derniereSynchro,
                chargement = loading
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            PatientsEcranState()
        )

    init {
        rafraichir()
    }

    fun rafraichir() = viewModelScope.launch {
        chargement.value = true

        try {
            repo.refresh()
            horsLigne.value = false
        } catch (e: IOException) {
            horsLigne.value = true
        } catch (e: HttpException) {
            horsLigne.value = true
        } finally {
            chargement.value = false
        }
    }

    // Ajouter un nouveau patient dans Room
    fun ajouterPatient(
        nom: String,
        prenom: String,
        age: Int,
        id: String
    ) = viewModelScope.launch {

        repo.ajouterPatient(
            Patient(
                id = id.trim(),
                nom = nom.trim(),
                prenom = prenom.trim(),
                age = age
            )
        )
    }
}

class ParametresViewModel(
    private val repo: UserPreferencesRepository,
    private val profilRepo: ProfilRepository
) : ViewModel() {

    val parametres = repo.parametres.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        Parametres()
    )

    val profil = profilRepo.profil.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ProfilSoignant()
    )

    fun choisirTri(t: Tri) = viewModelScope.launch {
        repo.setTri(t)
    }

    fun basculerTheme(v: Boolean) = viewModelScope.launch {
        repo.setThemeSombre(v)
    }

    fun changerSpecialite(v: String) = viewModelScope.launch {
        profilRepo.changerSpecialite(v)
    }

    fun changerNom(v: String) = viewModelScope.launch {
        profilRepo.changerNom(v)
    }

    fun changerNumero(v: String) = viewModelScope.launch {
        profilRepo.changerNumero(v)
    }
}
