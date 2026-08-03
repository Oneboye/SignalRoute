package com.example.signalroute.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.signalroute.data.entity.Categorie
import kotlinx.coroutines.flow.Flow

@Dao
interface CategorieDao {

    @Query("SELECT * FROM categories ORDER BY nom ASC")
    fun obtenirToutesLesCategories(): Flow<List<Categorie>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererCategorie(categorie: Categorie)

    @Update
    suspend fun modifierCategorie(categorie: Categorie)

    @Delete
    suspend fun supprimerCategorie(categorie: Categorie)
}
