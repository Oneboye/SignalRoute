package com.example.signalroute.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    navController: NavHostController
) {
    var email by remember { mutableStateOf("") }
    var messageEnvoye by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mot de passe oublié") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Réinitialisation du mot de passe",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Entrez votre email pour recevoir les instructions de réinitialisation.",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Votre email") },
                modifier = Modifier.fillMaxWidth()
            )

            if (messageEnvoye) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "✓ Un lien de réinitialisation a été envoyé à cet email.",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (email.isNotBlank()) {
                        messageEnvoye = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Envoyer les instructions")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bouton pour retourner à la connexion une fois terminé
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Retour à la connexion")
            }
        }
    }
}