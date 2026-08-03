package com.example.signalroute.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlin.math.*

@SuppressLint("MissingPermission")
fun obtenirPositionActuelle(
    context: Context,
    onSuccess: (latitude: Double, longitude: Double) -> Unit,
    onError: (String) -> Unit
) {
    // 1. Vérifier si le GPS ou la localisation est activée sur le téléphone
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

    if (!isGpsEnabled && !isNetworkEnabled) {
        onError("Veuillez activer le GPS ou la localisation dans les paramètres.")
        return
    }

    // 2. Récupérer la dernière position ou demander une position actuelle
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
        if (location != null) {
            onSuccess(location.latitude, location.longitude)
        } else {
            // Si la dernière position est nulle, on demande une actualisation précise
            val cancellationTokenSource = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { currentLocation ->
                if (currentLocation != null) {
                    onSuccess(currentLocation.latitude, currentLocation.longitude)
                } else {
                    onError("Impossible de récupérer la position GPS. Réessayez à l'extérieur.")
                }
            }.addOnFailureListener {
                onError("Erreur GPS : ${it.localizedMessage}")
            }
        }
    }.addOnFailureListener {
        onError("Erreur GPS : ${it.localizedMessage}")
    }
}

/**
 * Calcule la distance en mètres entre deux points GPS en utilisant la formule de Haversine.
 * Utile pour la détection des signalements en doublon.
 */
fun calculerDistanceEnMetres(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371000.0 // Rayon de la Terre en mètres
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}