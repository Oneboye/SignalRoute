package com.example.signalroute.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class Incident(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val titre: String,
    val description: String,
    val categorieId: Long,
    val utilisateurId: Long,
    val photoUrl: String?,
    val priorite: String,
    val quartier: String,
    val latitude: Double,
    val longitude: Double,

    // Statut mis à jour pour supporter les étapes admin ("Reçu", "En cours", "Résolu", "Clos")
    var statut: String = "Reçu",

    // Nouveau champ pour l'affectation à un service par l'administrateur (ex: "Voirie", "Assainissement")
    var assignedService: String? = null,

    val dateSignalement: Long = System.currentTimeMillis(),
    val nombreVotes: Int = 0
)