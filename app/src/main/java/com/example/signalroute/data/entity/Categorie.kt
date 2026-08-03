package com.example.signalroute.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Categorie(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nom: String,
    val description: String? = null
)
