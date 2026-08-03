package com.example.signalroute.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.signalroute.ui.theme.CardBackground
import com.example.signalroute.ui.theme.screens.*
import com.example.signalroute.viewmodel.IncidentViewModel
import com.example.signalroute.viewmodel.UtilisateurViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val utilisateurViewModel: UtilisateurViewModel = viewModel()
    val incidentViewModel: IncidentViewModel = viewModel()

    var nomUtilisateur by remember { mutableStateOf("Utilisateur") }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Définir précisément les routes qui affichent la barre du bas
    val showBottomBar = currentRoute in listOf("home", "my_incidents", "map") || currentRoute?.startsWith("profile") == true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = CardBackground) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Accueil") },
                        label = { Text("Accueil") },
                        selected = currentRoute == "home",
                        onClick = {
                            if (currentRoute != "home") {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = false; saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Mes signalements") },
                        label = { Text("Mes signalements") },
                        selected = currentRoute == "my_incidents",
                        onClick = {
                            if (currentRoute != "my_incidents") {
                                navController.navigate("my_incidents") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.LocationOn, contentDescription = "Carte") },
                        label = { Text("Carte") },
                        selected = currentRoute == "map",
                        onClick = {
                            if (currentRoute != "map") {
                                navController.navigate("map") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                        label = { Text("Profil") },
                        selected = currentRoute?.startsWith("profile") == true,
                        onClick = {
                            if (currentRoute?.startsWith("profile") != true) {
                                navController.navigate("profile/$nomUtilisateur") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("login") {
                LoginScreen(
                    onLoginSuccess = { nom ->
                        nomUtilisateur = nom
                        if (nom.lowercase() == "admin") {
                            navController.navigate("admin_accueil") { popUpTo("login") { inclusive = true } }
                        } else {
                            navController.navigate("home") { popUpTo("login") { inclusive = true } }
                        }
                    },
                    onNavigateToRegister = { navController.navigate("register") },
                    onNavigateToForgotPassword = { navController.navigate("forgot_password") },
                    utilisateurViewModel = utilisateurViewModel // <--- Ajouté ici pour faire le lien avec la base de données
                )
            }
            composable("register") { RegisterScreen(navController = navController, utilisateurViewModel = utilisateurViewModel) }
            composable("forgot_password") { ForgotPasswordScreen(navController = navController) }
            composable("home") { HomeScreen(nomUtilisateur = nomUtilisateur, navController = navController, incidentViewModel = incidentViewModel) }
            composable("admin_accueil") { AdminScreen(navController = navController, incidentViewModel = incidentViewModel) }
            composable("my_incidents") { MyIncidentsScreen(navController = navController, incidentViewModel = incidentViewModel) }
            composable("map") { MapScreen(navController = navController, incidentViewModel = incidentViewModel) }
            composable("profile/{name}") { backStackEntry ->
                val name = backStackEntry.arguments?.getString("name") ?: nomUtilisateur
                ProfileScreen(nomUtilisateur = name, navController = navController)
            }
            composable("notifications") { NotificationsScreen(navController = navController, incidentViewModel = incidentViewModel) }
            composable("add_incident") {
                AddIncidentScreen(incidentViewModel = incidentViewModel, onIncidentAdded = { navController.popBackStack() })
            }
        }
    }
}