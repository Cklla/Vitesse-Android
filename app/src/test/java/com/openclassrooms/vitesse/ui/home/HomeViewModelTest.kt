package com.openclassrooms.vitesse.ui.home

import androidx.lifecycle.viewmodel.compose.viewModel
import com.openclassrooms.vitesse.MainDispatcherRule
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import com.openclassrooms.vitesse.domain.model.Candidate
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    // Installe le dispatcher de test avant chaque test
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // Le faux repository créé par MockK
    private val repository = mockk<CandidateRepository>()

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        // On configure le mock : quand on appelle ces méthodes, retourne des Flows vides
        every { repository.getAllCandidates() } returns flowOf(emptyList())
        every { repository.getFavoriteCandidates() } returns flowOf(emptyList())

        // Maintenant on peut créer le ViewModel avec le faux repository
        viewModel = HomeViewModel(repository)
    }

    @Test
    fun recherche_par_prenom_retourne_les_bons_candidats() = runTest {
        // GIVEN : deux candidats dans la base
        val marie = Candidate(id = 1L, firstName = "Marie", lastName = "Martin", isFavorite = false)
        val jean = Candidate(id = 2L, firstName = "Jean", lastName = "Dupont", isFavorite = false)
        every { repository.getAllCandidates() } returns flowOf(listOf(marie, jean))
        every { repository.getFavoriteCandidates() } returns flowOf(emptyList())
        viewModel = HomeViewModel(repository)

        // On laisse les coroutines s'exécuter
        advanceUntilIdle()

        // WHEN : l'utilisateur tape "mar"
        viewModel.onSearchQueryChanged("mar")

        // THEN : seule Marie apparaît
        assertEquals(listOf(marie), viewModel.uiState.value.allCandidates)
    }

    @Test
    fun recherche_insensible_a_la_casse() = runTest {
        // GIVEN : un candidat
        val marie = Candidate(id = 1L, firstName = "Marie", lastName = "Martin", isFavorite = false)
        every { repository.getAllCandidates() } returns flowOf(listOf(marie))
        every { repository.getFavoriteCandidates() } returns flowOf(emptyList())
        viewModel = HomeViewModel(repository)
        advanceUntilIdle()

        // WHEN : l'utilisateur tape en majuscules
        viewModel.onSearchQueryChanged("MARIE")

        // THEN : Marie est quand même trouvée
        assertEquals(listOf(marie), viewModel.uiState.value.allCandidates)
    }

    @Test
    fun recherche_vide_retourne_tous_les_candidats() = runTest {
        // GIVEN : deux candidats et une recherche active
        val marie = Candidate(id = 1L, firstName = "Marie", lastName = "Martin", isFavorite = false)
        val jean = Candidate(id = 2L, firstName = "Jean", lastName = "Dupont", isFavorite = false)
        every { repository.getAllCandidates() } returns flowOf(listOf(marie, jean))
        every { repository.getFavoriteCandidates() } returns flowOf(emptyList())
        viewModel = HomeViewModel(repository)
        advanceUntilIdle()
        viewModel.onSearchQueryChanged("mar")

        // WHEN : l'utilisateur efface sa recherche
        viewModel.onSearchQueryChanged("")

        // THEN : les deux candidats réapparaissent
        assertEquals(listOf(marie, jean), viewModel.uiState.value.allCandidates)
    }
}