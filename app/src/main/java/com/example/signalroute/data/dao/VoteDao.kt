package com.example.signalroute.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.signalroute.data.entity.Vote
import kotlinx.coroutines.flow.Flow

@Suppress("SpellCheckingInspection")
@Dao
interface VoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererVote(vote: Vote)

    @Query("SELECT * FROM votes WHERE incidentId = :incidentId")
    fun obtenirVotesPourIncident(incidentId: Long): Flow<List<Vote>>
}