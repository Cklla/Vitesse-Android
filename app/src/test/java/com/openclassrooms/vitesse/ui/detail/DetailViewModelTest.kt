package com.openclassrooms.vitesse.ui.detail

import com.openclassrooms.vitesse.MainDispatcherRule
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import com.openclassrooms.vitesse.domain.model.Candidate
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi

class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<CandidateRepository>()

    private lateinit var viewModel: DetailViewModel

    @Before
    fun setup() {
        viewModel = DetailViewModel(repository)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun loadCandidate_remplit_le_state_avec_le_candidat() = runTest {
        // GIVEN : un candidat existant en base
        val candidateExistant = Candidate(
            id = 1L,
            firstName = "Marie",
            lastName = "Curie"
        )
        every { repository.getCandidateById(1L) } returns flowOf(candidateExistant)

        // WHEN : on charge ce candidat
        viewModel.loadCandidate(1L)
        advanceUntilIdle()

        // THEN : le state contient le candidat et n'est plus en chargement
        val state = viewModel.uiState.value
        assertEquals(candidateExistant, state.candidate)
        assertFalse(state.isLoading)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun toggleFavorite_inverse_le_statut_favori() = runTest {
        // GIVEN : un candidat chargé, non favori
        val candidateExistant = Candidate(id = 1L, firstName = "Marie", lastName = "Curie", isFavorite = false)
        every { repository.getCandidateById(1L) } returns flowOf(candidateExistant)
        val candidateSauvegarde = slot<Candidate>()
        coEvery { repository.updateCandidate((capture(candidateSauvegarde))) } returns Unit

        viewModel.loadCandidate(1L)
        advanceUntilIdle()

        // WHEN : on bascule le statut favori
        viewModel.toggleFavorite()
        advanceUntilIdle()

        // THEN : le candidat sauvegardé est désormais favori
        assertTrue(candidateSauvegarde.captured.isFavorite)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun deletedCandidate_supprime_et_met_isDeleted_a_true() = runTest {
        // GIVEN : un candidat chargé
        val candidateExistant = Candidate(id = 1L, firstName = "Marie", lastName = "Curie")
        every { repository.getCandidateById(1L) } returns flowOf(candidateExistant)
        coEvery { repository.deleteCandidate(candidateExistant) } returns Unit

        viewModel.loadCandidate(1L)
        advanceUntilIdle()

        // WHEN : on supprime le candidat
        viewModel.deletedCandidate()
        advanceUntilIdle()

        // THEN : le repository a bien été appelé pour supprimer
        coVerify { repository.deleteCandidate(candidateExistant) }

        // THEN : le state signale que la suppression a eu lieu
        assertTrue(viewModel.uiState.value.isDeleted)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun loadGbpRate_met_a_jour_le_taux_dans_le_state() = runTest {
        // GIVEN : le repository renvoie un taux de conversion
        coEvery { repository.getEurToGbpRate() } returns 0.85

        // WHEN : on charge le taux
        viewModel.loadGbpRate()
        advanceUntilIdle()

        // THEN : le state contient le taux récupéré
        assertEquals(0.85, viewModel.uiState.value.gbpRate)
    }
}