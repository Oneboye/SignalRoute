package com.example.signalroute.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "votes")
data class Vote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val incidentId: Long,
    val utilisateurId: Long,
    val typeVote: String // "Pour" ou "Contre"
)