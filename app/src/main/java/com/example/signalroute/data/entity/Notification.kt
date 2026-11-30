package com.example.signalroute.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Suppress("SpellCheckingInspection")
@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val utilisateurId: Long,
    val titre: String,
    val message: String,
    val dateCreation: Long = System.currentTimeMillis(),
    val estLue: Boolean = false
)