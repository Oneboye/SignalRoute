package com.example.signalroute.ui.theme.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.signalroute.data.entity.Incident
import com.example.signalroute.utils.CameraUtils
import com.example.signalroute.utils.ClassifierUtils
import com.example.signalroute.viewmodel.IncidentViewModel
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIncidentScreen(
    incidentViewModel: IncidentViewModel,
    utilisateurId: Long = 1L,
    onIncidentAdded: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var titre by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quartier by remember { mutableStateOf("Médina Baye, Kaolack") }
    var categorieId by remember { mutableLongStateOf(1L) }
    var priorite by remember { mutableStateOf("Moyenne") }
    var photoUrl by remember { mutableStateOf<String?>(null) }
    var latitude by remember { mutableDoubleStateOf(0.0) }
    var longitude by remember { mutableDoubleStateOf(0.0) }
    var locationStatus by remember { mutableStateOf("Position non récupérée") }

    val categoriesMap = mapOf(
        "Route endommagée" to 1L,
        "Éclairage public" to 2L,
        "Inondation" to 3L,
        "Dépôt d'ordures" to 4L,
        "Autre" to 5L
    )
    val categoriesList = categoriesMap.keys.toList()
    var expandedCategorie by remember { mutableStateOf(false) }
    var selectedCategorieText by remember { mutableStateOf(categoriesList[0]) }

    val prioritesList = listOf("Faible", "Moyenne", "Urgente")
    var expandedPriorite by remember { mutableStateOf(false) }

    var afficherAlerteDoublon by remember { mutableStateOf(false) }
    var incidentDoublonTrouve by remember { mutableStateOf<Incident?>(null) }

    val allIncidents by incidentViewModel.allIncidents.collectAsState(initial = emptyList())
    var currentPhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoUri != null) {
            photoUrl = currentPhotoUri.toString()
            incidentViewModel.setImageUri(currentPhotoUri!!)

            ClassifierUtils.classifierImageIncident(context, currentPhotoUri!!) { categorieAI ->
                if (categoriesMap.containsKey(categorieAI)) {
                    selectedCategorieText = categorieAI
                    categorieId = categoriesMap[categorieAI] ?: 1L
                }
                Toast.makeText(context, "🤖 IA - Détecté : $categorieAI", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                currentPhotoUri = CameraUtils.createImageUri(context)
                if (currentPhotoUri != null) cameraLauncher.launch(currentPhotoUri!!)
            } catch (e: Exception) {
                Toast.makeText(context, "Erreur caméra", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Nouveau signalement",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF1B5E20)
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Photo de l'incident", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    .background(Color.White)
                    .clickable {
                        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                            try {
                                currentPhotoUri = CameraUtils.createImageUri(context)
                                if (currentPhotoUri != null) cameraLauncher.launch(currentPhotoUri!!)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Erreur", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (photoUrl == null) "Ajouter une photo" else "Photo ajoutée avec succès ✓",
                        color = if (photoUrl == null) Color.Gray else Color(0xFF1B5E20),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        OutlinedTextField(
            value = titre,
            onValueChange = { titre = it },
            label = { Text("Titre de l'incident") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Décrivez votre incident...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            minLines = 3
        )

        OutlinedTextField(
            value = quartier,
            onValueChange = { quartier = it },
            label = { Text("Quartier") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        )

        Text(text = "Catégorie", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        ExposedDropdownMenuBox(
            expanded = expandedCategorie,
            onExpandedChange = { expandedCategorie = !expandedCategorie }
        ) {
            OutlinedTextField(
                value = selectedCategorieText,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                shape = RoundedCornerShape(8.dp),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategorie) }
            )
            ExposedDropdownMenu(
                expanded = expandedCategorie,
                onDismissRequest = { expandedCategorie = false }
            ) {
                categoriesList.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            selectedCategorieText = cat
                            categorieId = categoriesMap[cat] ?: 1L
                            expandedCategorie = false
                        }
                    )
                }
            }
        }

        Text(text = "Priorité", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        ExposedDropdownMenuBox(
            expanded = expandedPriorite,
            onExpandedChange = { expandedPriorite = !expandedPriorite }
        ) {
            OutlinedTextField(
                value = priorite,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                shape = RoundedCornerShape(8.dp),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPriorite) }
            )
            ExposedDropdownMenu(
                expanded = expandedPriorite,
                onDismissRequest = { expandedPriorite = false }
            ) {
                prioritesList.forEach { prio ->
                    DropdownMenuItem(
                        text = { Text(prio) },
                        onClick = {
                            priorite = prio
                            expandedPriorite = false
                        }
                    )
                }
            }
        }

        Text(text = "Localisation", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    obtenirDernierePosition(context) { lat, lng ->
                        latitude = lat
                        longitude = lng
                        locationStatus = "Lat: $lat, Lng: $lng"
                    }
                },
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF1B5E20))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = locationStatus, style = MaterialTheme.typography.bodySmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (titre.isNotBlank() && quartier.isNotBlank()) {
                    incidentViewModel.verifierEtAjouterIncident(
                        nouvelleLatitude = latitude,
                        nouvelleLongitude = longitude,
                        categorieId = categorieId,
                        listeIncidentsExistants = allIncidents,
                        onDoublonDetecte = { doublon ->
                            incidentDoublonTrouve = doublon
                            afficherAlerteDoublon = true
                        },
                        onAjoutReussi = {
                            val nouvelIncident = Incident(
                                titre = titre,
                                description = description,
                                categorieId = categorieId,
                                utilisateurId = utilisateurId,
                                photoUrl = photoUrl,
                                priorite = priorite,
                                quartier = quartier,
                                latitude = latitude,
                                longitude = longitude,
                                statut = "En cours",
                                dateSignalement = System.currentTimeMillis()
                            )
                            incidentViewModel.insererIncident(nouvelIncident)
                            onIncidentAdded()
                        }
                    )
                } else {
                    Toast.makeText(context, "Veuillez remplir le titre et le quartier", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Envoyer le signalement", color = Color.White, style = MaterialTheme.typography.bodyLarge)
        }
    }

    if (afficherAlerteDoublon && incidentDoublonTrouve != null) {
        AlertDialog(
            onDismissRequest = { afficherAlerteDoublon = false },
            title = { Text("Signalement similaire détecté") },
            text = { Text("Un incident existe déjà à proximité. Voulez-vous soutenir ce signalement ?") },
            confirmButton = {
                TextButton(onClick = {
                    incidentDoublonTrouve?.id?.let { id -> incidentViewModel.voterPourIncident(id) }
                    afficherAlerteDoublon = false
                    Toast.makeText(context, "Vote enregistré !", Toast.LENGTH_SHORT).show()
                    onIncidentAdded()
                }) {
                    Text("Soutenir")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    afficherAlerteDoublon = false
                    val nouvelIncident = Incident(
                        titre = titre,
                        description = description,
                        categorieId = categorieId,
                        utilisateurId = utilisateurId,
                        photoUrl = photoUrl,
                        priorite = priorite,
                        quartier = quartier,
                        latitude = latitude,
                        longitude = longitude,
                        statut = "En cours",
                        dateSignalement = System.currentTimeMillis()
                    )
                    incidentViewModel.insererIncident(nouvelIncident)
                    onIncidentAdded()
                }) {
                    Text("Créer quand même")
                }
            }
        )
    }
}

@SuppressLint("MissingPermission")
fun obtenirDernierePosition(context: Context, onLocationReceived: (Double, Double) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
        if (location != null) {
            onLocationReceived(location.latitude, location.longitude)
        } else {
            Toast.makeText(context, "Position introuvable, activez le GPS", Toast.LENGTH_SHORT).show()
        }
    }.addOnFailureListener {
        Toast.makeText(context, "Erreur de récupération GPS", Toast.LENGTH_SHORT).show()
    }
}