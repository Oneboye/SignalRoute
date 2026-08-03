package com.example.signalroute.ui.theme.screens

import android.app.Application
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.signalroute.data.database.AppDatabase
import com.example.signalroute.data.entity.Incident
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class IncidentViewModel(application: Application) : AndroidViewModel(application) {

    private val incidentDao = AppDatabase.getDatabase(application).incidentDao()

    var positionTexte by mutableStateOf("Position non récupérée")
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
}
