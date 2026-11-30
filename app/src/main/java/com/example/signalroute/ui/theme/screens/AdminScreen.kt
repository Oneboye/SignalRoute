package com.example.signalroute.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.signalroute.ui.theme.*
import com.example.signalroute.viewmodel.IncidentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    navController: NavHostController,
    incidentViewModel: IncidentViewModel
) {
    val incidents by incidentViewModel.allIncidents.collectAsState(initial = emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var selectedIncidentId by remember { mutableStateOf<Long?>(null) }

    val servicesDisponibles = listOf(
        "Service Technique & Voirie",
        "Service Éclairage Public",
        "Service Hygiène & Assainissement",
        "Brigade Environnementale"
    )

    val totalCount = incidents.size
    val recuCount = incidents.count { it.statut.lowercase() == "reçu" || it.statut.isEmpty() }
    val enCoursCount = incidents.count { it.statut.lowercase() == "en cours" }
    val resoluCount = incidents.count { it.statut.lowercase() == "résolu" || it.statut.lowercase() == "resolu" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administration", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryGreen)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = CardBackground) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Accueil") },
                    label = { Text("Accueil") },
                    selected = false,
                    onClick = { navController.navigate("home") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Mes signalements") },
                    label = { Text("Mes signalements") },
                    selected = false,
                    onClick = { navController.navigate("my_incidents") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = "Carte") },
                    label = { Text("Carte") },
                    selected = false,
                    onClick = { navController.navigate("map") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                    label = { Text("Profil") },
                    selected = false,
                    onClick = { navController.navigate("profile/Admin") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundLight)
                .padding(16.dp)
        ) {
            Text(
                text = "Tableau de statistiques",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(title = "Total", count = totalCount, color = PrimaryGreen, modifier = Modifier.weight(1f))
                StatCard(title = "Reçus", count = recuCount, color = BadgeRecuText, modifier = Modifier.weight(1f))
                StatCard(title = "En cours", count = enCoursCount, color = BadgeEnCoursText, modifier = Modifier.weight(1f))
                StatCard(title = "Résolus", count = resoluCount, color = BadgeResoluText, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Liste des signalements",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (incidents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucun signalement reçu pour le moment.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(incidents) { incident ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!incident.photoUrl.isNullOrEmpty()) {
                                        AsyncImage(
                                            model = incident.photoUrl,
                                            contentDescription = "Photo du signalement",
                                            modifier = Modifier
                                                .size(55.dp)
                                                .clip(RoundedCornerShape(6.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = incident.titre,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = TextDark
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = incident.description,
                                            fontSize = 13.sp,
                                            color = Color.DarkGray
                                        )
                                    }

                                    val statutActuel = incident.statut.ifEmpty { "Reçu" }
                                    val (bgColor, textColor) = when (statutActuel.lowercase()) {
                                        "en cours" -> Pair(BadgeEnCoursBg, BadgeEnCoursText)
                                        "résolu", "resolu" -> Pair(BadgeResoluBg, BadgeResoluText)
                                        else -> Pair(BadgeRecuBg, BadgeRecuText)
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(bgColor)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = statutActuel,
                                            color = textColor,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val nouveauStatut = when (incident.statut.lowercase()) {
                                                "reçu", "" -> "En cours"
                                                "en cours" -> "Résolu"
                                                else -> "Reçu"
                                            }
                                            incidentViewModel.modifierStatut(incident.id, nouveauStatut)
                                        },
                                        modifier = Modifier.height(32.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                    ) {
                                        Text("Modifier statut", fontSize = 11.sp, color = Color.DarkGray)
                                    }

                                    Button(
                                        onClick = {
                                            selectedIncidentId = incident.id
                                            showDialog = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                        modifier = Modifier.height(32.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                    ) {
                                        Text("Affecter", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDialog && selectedIncidentId != null) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Affecter à un service", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Choisissez le service compétent pour ce signalement :", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        servicesDisponibles.forEach { service ->
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    incidentViewModel.assignerService(selectedIncidentId!!, service)
                                    incidentViewModel.modifierStatut(selectedIncidentId!!, "En cours")
                                    showDialog = false
                                    selectedIncidentId = null
                                }
                            ) {
                                Text(service, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Annuler", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun StatCard(title: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = count.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}