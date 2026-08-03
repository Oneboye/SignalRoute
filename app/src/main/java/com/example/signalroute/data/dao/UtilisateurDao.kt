package com.example.signalroute.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.signalroute.data.entity.Utilisateur
import kotlinx.coroutines.flow.Flow

@Dao
interface UtilisateurDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererUtilisateur(utilisateur: Utilisateur)

    @Delete
    suspend fun supprimerUtilisateur(utilisateur: Utilisateur)

    @Query("SELECT * FROM utilisateurs")
    fun obtenirTousLesUtilisateurs(): Flow<List<Utilisateur>>

    @Query("SELECT * FROM utilisateurs WHERE id = :utilisateurId")
    suspend fun obtenirUtilisateurParId(utilisateurId: Long): Utilisateur?

    @Query("SELECT * FROM utilisateurs WHERE email = :email AND motDePasse = :password LIMIT 1")
    suspend fun connecter(email: String, password: String): Utilisateur?
}