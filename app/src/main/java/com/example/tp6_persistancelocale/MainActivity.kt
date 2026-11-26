
package com.example.tp6_persistancelocale

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tp6_persistancelocale.data.local.Tri
import com.example.tp6_persistancelocale.data.remote.Patient
import com.example.tp6_persistancelocale.viewmodel.*
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as PatientsApplication

        setContent {
            val prefsVm: ParametresViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>
                    ): T {
                        return ParametresViewModel(
                            app.container.preferences,
                            app.container.profil
                        ) as T
                    }
                }
            )

            val p by prefsVm.parametres.collectAsStateWithLifecycle()

            MaterialTheme(
                colorScheme = if (p.themeSombre) {
                    darkColorScheme()
                } else {
                    lightColorScheme()
                }
            ) {
                var page by remember { mutableStateOf(false) }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text("TP6 — Persistance locale")
                            }
                        )
                    }
                ) { pad ->

                    Column(
                        Modifier
                            .padding(pad)
                            .fillMaxSize()
                    ) {

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TextButton(onClick = { page = false }) {
                                Text("Patients")
                            }

                            TextButton(onClick = { page = true }) {
                                Text("Paramètres")
                            }
                        }

                        if (page) {
                            ParametresScreen(prefsVm)
                        } else {

                            val patientsVm: PatientsViewModel = viewModel(
                                factory = object : ViewModelProvider.Factory {
                                    @Suppress("UNCHECKED_CAST")
                                    override fun <T : ViewModel> create(
                                        modelClass: Class<T>
                                    ): T {
                                        return PatientsViewModel(
                                            app.container.patients,
                                            app.container.preferences
                                        ) as T
                                    }
                                }
                            )

                            PatientsScreen(patientsVm)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatientsScreen(vm: PatientsViewModel) {

    val state by vm.uiState.collectAsStateWithLifecycle()

    var afficherFormulaire by remember { mutableStateOf(false) }

    var nom by remember { mutableStateOf("") }
    var prenom by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var erreur by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        if (state.horsLigne) {
            val date = state.derniereSynchro?.let {
                DateFormat.getDateTimeInstance().format(Date(it))
            } ?: "Aucune synchronisation"

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(
                    "Hors ligne — dernière synchro : $date",
                    Modifier.padding(12.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Liste des patients",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = { afficherFormulaire = true }
            ) {
                Text("+ Ajouter")
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = vm::rafraichir,
                enabled = !state.chargement
            ) {
                Text(
                    if (state.chargement) "..." else "Actualiser"
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (state.patients.isEmpty()) {
            Text(
                "Aucun patient en local.",
                Modifier.padding(top = 20.dp)
            )
        }

        LazyColumn {
            items(state.patients, key = { it.id }) { patient ->

                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {

                        Text(
                            "${patient.nom} ${patient.prenom}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            "Âge : ${patient.age} ans  •  ID : ${patient.id}"
                        )
                    }
                }
            }
        }
    }

    // Formulaire d'ajout
    if (afficherFormulaire) {

        AlertDialog(
            onDismissRequest = {
                afficherFormulaire = false
                erreur = ""
            },

            title = {
                Text("Ajouter un patient")
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedTextField(
                        value = nom,
                        onValueChange = { nom = it },
                        label = { Text("Nom") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = prenom,
                        onValueChange = { prenom = it },
                        label = { Text("Prénom") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Âge") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = id,
                        onValueChange = { id = it },
                        label = { Text("ID patient") },
                        singleLine = true
                    )

                    if (erreur.isNotEmpty()) {
                        Text(
                            erreur,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {
                Button(
                    onClick = {

                        val ageValue = age.toIntOrNull()

                        when {
                            nom.isBlank() ||
                                    prenom.isBlank() ||
                                    age.isBlank() ||
                                    id.isBlank() -> {
                                erreur = "Remplissez tous les champs."
                            }

                            ageValue == null || ageValue < 0 -> {
                                erreur = "Âge invalide."
                            }

                            state.patients.any {
                                it.id.equals(id.trim(), ignoreCase = true)
                            } -> {
                                erreur = "Cet ID existe déjà."
                            }

                            else -> {
                                vm.ajouterPatient(
                                    nom = nom,
                                    prenom = prenom,
                                    age = ageValue,
                                    id = id
                                )

                                nom = ""
                                prenom = ""
                                age = ""
                                id = ""
                                erreur = ""
                                afficherFormulaire = false
                            }
                        }
                    }
                ) {
                    Text("Enregistrer")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        afficherFormulaire = false
                        erreur = ""
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun ParametresScreen(vm: ParametresViewModel) {

    val p by vm.parametres.collectAsStateWithLifecycle()
    val profil by vm.profil.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Dr ${profil.nom} — ${profil.specialite}",
            style = MaterialTheme.typography.titleLarge
        )

        OutlinedTextField(
            value = profil.nom,
            onValueChange = vm::changerNom,
            label = { Text("Nom du soignant") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = profil.specialite,
            onValueChange = vm::changerSpecialite,
            label = { Text("Spécialité") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = profil.numeroOrdre,
            onValueChange = vm::changerNumero,
            label = { Text("Numéro d'ordre") },
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        Text("Trier les patients par")

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Tri.entries.forEach { t ->
                FilterChip(
                    selected = p.tri == t,
                    onClick = { vm.choisirTri(t) },
                    label = { Text(t.name) }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {

            Text(
                "Thème sombre",
                Modifier.weight(1f)
            )

            Switch(
                checked = p.themeSombre,
                onCheckedChange = vm::basculerTheme
            )
        }
    }
}
