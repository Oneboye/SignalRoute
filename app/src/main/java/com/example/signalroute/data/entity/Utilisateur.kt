package com.example.signalroute.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "utilisateurs")
data class Utilisateur(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nom: String,
    val prenom: String,
    val email: String,
    val telephone: String,
    val motDePasse: String,
    val role: String = "Citoyen" // "Citoyen", "Agent", "Administrateur"
)