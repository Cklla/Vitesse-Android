package com.openclassrooms.vitesse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Le schéma de couleurs de l'application (mode clair uniquement)
private val VitesseColorScheme = lightColorScheme(
    primary = RoseSaumon,
    onPrimary = Blanc,
    secondary = JauneOr,
    onSecondary = Blanc,
    background = GrisClair,
    onBackground = GrisFonce,
    surface = Blanc,
    onSurface = GrisFonce
)

// La fonction qui enveloppe toute l'UI de l'application avec notre thème
@Composable
fun VitesseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VitesseColorScheme,
        typography = Typography,
        content = content
    )
}