package com.example.signalroute.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.signalroute.data.database.MonAppStockDatabase
import com.example.signalroute.data.entity.Utilisateur
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UtilisateurViewModel(application: Application) : AndroidViewModel(application) {

    // 1. Récupération du DAO via MonAppStockDatabase
    private val utilisateurDao = MonAppStockDatabase.getDatabase(application).utilisateurDao()

    // 2. Flux des utilisateurs
    val allUtilisateurs: StateFlow<List<Utilisateur>> = utilisateurDao.obtenirTousLesUtilisateurs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Bloc d'initialisation qui s'exécute au lancement
    init {
        initialiserAdminParDefaut()
    }

    // 3. Fonction d'insertion
    fun insererUtilisateur(utilisateur: Utilisateur) {
        viewModelScope.launch {
            utilisateurDao.insererUtilisateur(utilisateur)
        }
    }

    // 4. Fonction de suppression corrigée avec le type 'Utilisateur'
    fun supprimer(utilisateur: Utilisateur) {
        viewModelScope.launch {
            utilisateurDao.supprimerUtilisateur(utilisateur)
        }
    }

    // 5. Fonction de connexion asynchrone pour récupérer l'objet Utilisateur complet (Prénom et Nom)
    suspend fun verifierConnexion(email: String, motDePasse: String): Utilisateur? {
        return try {
            utilisateurDao.connecter(email, motDePasse)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // 6. Ancienne fonction de connexion (gardée si vous l'utilisez ailleurs dans l'app)
    fun tenterConnexion(email: String, motDePasse: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val utilisateur = utilisateurDao.connecter(email, motDePasse)
                if (utilisateur != null) {
                    onResult(true, utilisateur.role)
                } else {
                    onResult(false, "Email ou mot de passe incorrect")
                }
            } catch (e: Exception) {
                onResult(false, "Erreur de connexion : ${e.localizedMessage}")
            }
        }
    }

    // Fonction pour insérer un Admin de test
    private fun initialiserAdminParDefaut() {
        viewModelScope.launch {
            try {
                val adminExistant = utilisateurDao.connecter("admin@signalroute.com", "admin123")

                if (adminExistant == null) {
                    val admin = Utilisateur(
                        nom = "Super",
                        prenom = "Admin",
                        telephone = "770000000",
                        email = "admin@signalroute.com",
                        motDePasse = "admin123",
                        role = "Admin"
                    )
                    utilisateurDao.insererUtilisateur(admin)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}