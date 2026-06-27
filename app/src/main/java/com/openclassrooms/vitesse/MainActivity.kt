package com.openclassrooms.vitesse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.openclassrooms.vitesse.ui.navigation.AppNavigation
import com.openclassrooms.vitesse.ui.theme.VitesseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitesseTheme {
                // AppNavigation gère tout : elle crée le NavController et affiche le bon écran selon la route active
                AppNavigation()
            }
        }
    }
}