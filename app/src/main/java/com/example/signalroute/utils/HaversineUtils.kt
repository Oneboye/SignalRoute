package com.example.signalroute.utils

import kotlin.math.*

object HaversineUtils {
    private const val EARTH_RADIUS_KM = 6371.0 // Rayon moyen de la Terre en kilomètres

    /**
     * Calcule la distance en mètres entre deux points géographiques (lat/lng).
     */
    fun calculerDistanceMètres(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_KM * c * 1000.0 // Conversion en mètres
    }

    /**
     * Vérifie si un incident similaire existe déjà à proximité dans un rayon donné (ex: 50 mètres).
     */
    fun estUnDoublon(
        nouvelleLat: Double,
        nouvelleLon: Double,
        nouvelleCategorie: String,
        incidentsExistants: List<com.example.signalroute.data.entity.Incident>,
        seuilMetres: Double = 50.0
    ): com.example.signalroute.data.entity.Incident? {
        // Optionnel : Vous pouvez aussi filtrer par catégorie ou statut (ex: uniquement les incidents "En cours")
        return incidentsExistants.find { incident ->
            val distance = calculerDistanceMètres(
                nouvelleLat, nouvelleLon,
                incident.latitude, incident.longitude
            )
            distance <= seuilMetres && incident.statut == "En cours"
        }
    }
}