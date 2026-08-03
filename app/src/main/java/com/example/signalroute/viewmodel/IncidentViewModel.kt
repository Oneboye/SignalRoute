package com.example.signalroute.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.signalroute.data.database.AppDatabase
import com.example.signalroute.data.entity.Categorie
import com.example.signalroute.data.entity.Incident
import com.example.signalroute.data.entity.Utilisateur
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.*

class IncidentViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val incidentDao = database.incidentDao()
    private val categorieDao = database.categorieDao()
    private val utilisateurDao = database.utilisateurDao()

    var positionTexte: String by mutableStateOf("Position non récupérée")
        private set

    private var _imageUri by mutableStateOf<Uri?>(null)
    val imageUri: Uri? get() = _imageUri

    fun setImageUri(uri: Uri?) {
        _imageUri = uri
    }

    val imageUriState get() = imageUri

    fun recupererLocalisation(context: Context) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    positionTexte = "Lat: ${location.latitude}, Lng: ${location.longitude}"
                } else {
                    positionTexte = "Position introuvable, activez le GPS"
                }
            }.addOnFailureListener {
                positionTexte = "Erreur de récupération GPS"
            }
        } else {
            positionTexte = "Permission de localisation refusée"
        }
    }

    val allIncidents: StateFlow<List<Incident>> = incidentDao.obtenirTousLesIncidents()
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insererIncident(incident: Incident) {
        viewModelScope.launch {
            incidentDao.insererIncident(incident)
        }
    }

    fun supprimerIncident(incident: Incident) {
        viewModelScope.launch {
            incidentDao.supprimerIncident(incident)
        }
    }

    fun modifierStatut(incidentId: Long, nouveauStatut: String) {
        viewModelScope.launch {
            incidentDao.mettreAJourStatut(incidentId, nouveauStatut)
        }
    }

    // --- Ajout pour l'espace administrateur ---
    fun assignerService(incidentId: Long, service: String) {
        viewModelScope.launch {
            incidentDao.assignerService(incidentId, service)
        }
    }

    fun voterPourIncident(incidentId: Long) {
        viewModelScope.launch {
            incidentDao.incrementerVote(incidentId)
        }
    }

    // --- Fonction utilitaire pour le calcul de distance (Haversine) ---
    private fun calculerDistanceEnMetres(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0 // Rayon de la Terre en mètres
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    // --- Vérification des doublons avant l'insertion ---
    fun verifierEtAjouterIncident(
        nouvelleLatitude: Double,
        nouvelleLongitude: Double,
        categorieId: Long,
        listeIncidentsExistants: List<Incident>,
        onDoublonDetecte: (Incident) -> Unit,
        onAjoutReussi: () -> Unit
    ) {
        val seuilMetres = 30.0 // Rayon de tolérance pour un doublon

        val doublonExistant = listeIncidentsExistants.find { incident ->
            incident.categorieId == categorieId &&
                    calculerDistanceEnMetres(nouvelleLatitude, nouvelleLongitude, incident.latitude, incident.longitude) <= seuilMetres
        }

        if (doublonExistant != null) {
            // Un doublon est trouvé, on prévient l'UI
            onDoublonDetecte(doublonExistant)
        } else {
            // Pas de doublon, on procède à l'insertion réussie
            onAjoutReussi()
        }
    }

    // --- Gestion des Catégories ---
    val allCategories: StateFlow<List<Categorie>> = categorieDao.obtenirToutesLesCategories()
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insererCategorie(categorie: Categorie) {
        viewModelScope.launch {
            categorieDao.insererCategorie(categorie)
        }
    }

    fun supprimerCategorie(categorie: Categorie) {
        viewModelScope.launch {
            categorieDao.supprimerCategorie(categorie)
        }
    }

    // --- Authentification ---
    fun tenterConnexion(email: String, motDePasse: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val utilisateur = withContext(Dispatchers.IO) {
                    utilisateurDao.connecter(email, motDePasse)
                }

                if (utilisateur != null) {
                    onResult(true, utilisateur.nom)
                } else {
                    onResult(false, "Email ou mot de passe incorrect")
                }
            } catch (e: Exception) {
                onResult(false, "Erreur : ${e.localizedMessage}")
            }
        }
    }
}