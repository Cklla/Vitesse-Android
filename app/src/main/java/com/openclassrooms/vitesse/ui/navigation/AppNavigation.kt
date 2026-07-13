package com.openclassrooms.vitesse.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.openclassrooms.vitesse.ui.addEdit.AddEditScreen
import com.openclassrooms.vitesse.ui.detail.DetailScreen
import com.openclassrooms.vitesse.ui.home.HomeScreen

// Objet qui centralise toutes les routes de l'application
object Routes {
    const val HOME = "home"
    const val ADD_CANDIDATE = "add_candidate"
    const val DETAIL = "detail/{candidateId}" // {candidateId} sera remplacé par un vrai id

    const val EDIT_CANDIDATE = "edit_candidate/{candidateId}"

    // Fonction utilitaire pour construire la route detail avec un id précis
    // Exemple : detailWithId(42) -> "detail/42"
    fun detailWithId(candidateId: Long) = "detail/$candidateId"

    // Fonction utilitaire pour construire la route edit avec un id précis
    fun editWithId(candidateId: Long) = "edit_candidate/$candidateId"
}

// Fonction principale de navigation, à appeler depuis MainActivity
@Composable
fun AppNavigation() {
    // On crée le NavController et on le mémorise entre les recompositions
    val navController = rememberNavController()

    // NavHost : la carte des destinations
    // startDestination : l'écran affiché au lancement de l'app
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        // Route "home"
        composable(Routes.HOME) {
            HomeScreen(
                onCandidateClick = { candidateId ->
                    navController.navigate(Routes.detailWithId(candidateId))
                },
                onAddClick = {
                    navController.navigate(Routes.ADD_CANDIDATE)
                }
            )
        }

        // Route "add_candidate"
        composable(Routes.ADD_CANDIDATE) {
            AddEditScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        // Route "detail/{candidateId}"
        composable(Routes.DETAIL) { backStackEntry ->
            // On récupère l'argument depuis l'URL de la route
            val candidateId = backStackEntry.arguments?.getString("candidateId")?.toLong() ?: 0L
            DetailScreen(
                candidateId = candidateId,
                onNavigateBack = { navController.navigateUp() },
                onEditClick = { id -> navController.navigate(Routes.editWithId(id))}
            )
        }

        // Route "edit_candidate/{candidateId}
        composable(Routes.EDIT_CANDIDATE) { backStackEntry ->
            val candidateId = backStackEntry.arguments?.getString("candidateId")?.toLong() ?: 0L
            AddEditScreen(
                candidateId = candidateId,
                onNavigateBack = { navController.navigateUp() }
            )
        }
    }
}

