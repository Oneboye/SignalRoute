package com.example.signalroute.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.signalroute.data.entity.Categorie
import com.example.signalroute.viewmodel.IncidentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCategoriesScreen(
    navController: NavHostController,
    incidentViewModel: IncidentViewModel // Vous pouvez créer un CategorieViewModel ou intégrer les fonctions dans le ViewModel existant
) {
    // Supposons que vous récupériez les catégories depuis votre ViewModel
    val categories by incidentViewModel.allCategories.collectAsState(initial = emptyList())

    var showAddDialog by remember { mutableStateOf(false) }
    var nouveauNom by remember { mutableStateOf("") }
    var nouvelleDescription by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestion des catégories") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter une catégorie")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { categorie ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = categorie.nom, style = MaterialTheme.typography.titleMedium)
                            if (!categorie.description.isNullOrEmpty()) {
                                Text(
                                    text = categorie.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { incidentViewModel.supprimerCategorie(categorie) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Supprimer",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        // Boîte de dialogue pour ajouter une catégorie
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Ajouter une catégorie") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = nouveauNom,
                            onValueChange = { nouveauNom = it },
                            label = { Text("Nom de la catégorie") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = nouvelleDescription,
                            onValueChange = { nouvelleDescription = it },
                            label = { Text("Description (optionnelle)") }
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (nouveauNom.isNotBlank()) {
                            incidentViewModel.insererCategorie(
                                Categorie(nom = nouveauNom, description = nouvelleDescription)
                            )
                            nouveauNom = ""
                            nouvelleDescription = ""
                            showAddDialog = false
                        }
                    }) {
                        Text("Ajouter")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Annuler")
                    }
                }
            )
        }
    }
}