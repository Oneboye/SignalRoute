package com.example.signalroute.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.signalroute.data.entity.Incident
import kotlinx.coroutines.flow.Flow

@Suppress("SpellCheckingInspection")
@Dao
interface IncidentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererIncident(incident: Incident)

    @Query("SELECT * FROM incidents ORDER BY id DESC")
    fun obtenirTousLesIncidents(): Flow<List<Incident>>

    @Query("SELECT * FROM incidents WHERE id = :incidentId")
    suspend fun obtenirIncidentParId(incidentId: Long): Incident?

    @Query("SELECT * FROM incidents WHERE statut = :statut ORDER BY id DESC")
    fun obtenirIncidentsParStatut(statut: String): Flow<List<Incident>>

    @Delete
    suspend fun supprimerIncident(incident: Incident)

    // --- Actions Administrateur ---

    @Query("UPDATE incidents SET statut = :nouveauStatut WHERE id = :incidentId")
    suspend fun mettreAJourStatut(incidentId: Long, nouveauStatut: String)

    @Query("UPDATE incidents SET assignedService = :service WHERE id = :incidentId")
    suspend fun assignerService(incidentId: Long, service: String)

    @Query("UPDATE incidents SET nombreVotes = nombreVotes + 1 WHERE id = :incidentId")
    suspend fun incrementerVote(incidentId: Long)
}