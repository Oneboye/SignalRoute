package com.example.signalroute.repository

import com.example.signalroute.data.dao.UtilisateurDao
import com.example.signalroute.data.entity.Utilisateur
import kotlinx.coroutines.flow.Flow

class UtilisateurRepository(private val utilisateurDao: UtilisateurDao) {

    // Utilise la fonction définie dans ton DAO
    val allUtilisateurs: Flow<List<Utilisateur>> = utilisateurDao.obtenirTousLesUtilisateurs()

    suspend fun insertUtilisateur(utilisateur: Utilisateur) {
        utilisateurDao.insererUtilisateur(utilisateur)
    }
}