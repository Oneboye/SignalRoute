package com.example.signalroute.utils

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions

object ClassifierUtils {

    /**
     * Analyse une image via ML Kit et tente de deviner la catégorie de l'incident.
     */
    fun classifierImageIncident(
        context: Context,
        imageUri: Uri,
        onCategorieDetectee: (String) -> Unit
    ) {
        try {
            val image = InputImage.fromFilePath(context, imageUri)
            // Utilisation des options par défaut (reconnaissance d'objets, scènes, etc.)
            val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

            labeler.process(image)
                .addOnSuccessListener { labels ->
                    var categorieTrouvee = "Autre"

                    // Analyse des mots-clés renvoyés par l'IA
                    for (label in labels) {
                        val texteLabel = label.text.lowercase()
                        val confiance = label.confidence

                        // On cherche des correspondances avec nos types d'incidents (seuil de confiance > 60%)
                        if (confiance > 0.6f) {
                            when {
                                texteLabel.contains("road") || texteLabel.contains("pavement") || texteLabel.contains("asphalt") || texteLabel.contains("potable") -> {
                                    categorieTrouvee = "Route endommagée"
                                    break
                                }
                                texteLabel.contains("light") || texteLabel.contains("lamp") || texteLabel.contains("streetlight") -> {
                                    categorieTrouvee = "Éclairage public"
                                    break
                                }
                                texteLabel.contains("water") || texteLabel.contains("flood") || texteLabel.contains("puddle") -> {
                                    categorieTrouvee = "Inondation"
                                    break
                                }
                                texteLabel.contains("garbage") || texteLabel.contains("trash") || texteLabel.contains("waste") || texteLabel.contains("bin") -> {
                                    categorieTrouvee = "Dépôt d'ordures"
                                    break
                                }
                            }
                        }
                    }
                    onCategorieDetectee(categorieTrouvee)
                }
                .addOnFailureListener {
                    // En cas d'échec de l'IA, on bascule par défaut sur "Autre"
                    onCategorieDetectee("Autre")
                }
        } catch (e: Exception) {
            onCategorieDetectee("Autre")
        }
    }
}