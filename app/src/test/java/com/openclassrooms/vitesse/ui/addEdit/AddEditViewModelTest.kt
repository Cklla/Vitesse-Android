package com.openclassrooms.vitesse.ui.addEdit

import com.openclassrooms.vitesse.MainDispatcherRule
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import com.openclassrooms.vitesse.domain.model.Candidate
import io.mockk.every
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import junit.framework.TestCase.assertEquals

class AddEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<CandidateRepository>()

    private lateinit var viewModel: AddEditViewModel

    @Before
    fun setup() {
        viewModel = AddEditViewModel(repository)
    }

    @Test
    fun email_invalide_bloque_la_sauvegarde() = runTest {
        // GIVEN : on simule la saisie d'un email mal formé
        viewModel.onEmailChanged("pas-un-email")

        // WHEN : l'utilisateur clique sur sauvegarder
        viewModel.saveCandidate()

        // THEN : l'état doit signaler une erreur d'email
        assertTrue(viewModel.uiState.value.emailError)

        // THEN : le repository ne doit jamais avoir été appelé
        coVerify(exactly = 0) { repository.insertCandidate(any()) }
    }

    @Test
    fun prenom_vide_bloque_la_sauvegarde() = runTest {
        // GIVEN : on simule un champ prénom vide et on met un nom
        viewModel.onFirstNameChanged("")
        viewModel.onLastNameChanged("Dupont")

        // WHEN : l'utilisateur clique sur sauvegarder
        viewModel.saveCandidate()

        // THEN : l'état doit signaler que le champ prénom est vide
        assertTrue(viewModel.uiState.value.firstNameError)

        // THEN : le repository ne doit jamais avoir été appelé
        coVerify(exactly = 0) { repository.insertCandidate(any()) }
    }

    @Test
    fun nom_vide_bloque_la_sauvegarde() = runTest {
        // GIVEN : on simule un champ nom vide et on met un prénom
        viewModel.onFirstNameChanged("Jean")
        viewModel.onLastNameChanged("")

        // WHEN : l'utilisateur clique sur sauvegarder
        viewModel.saveCandidate()

        // THEN : l'état doit signaler que le champ nom est vide
        assertTrue(viewModel.uiState.value.lastNameError)

        // THEN : le repository ne doit jamais avoir été appelé
        coVerify(exactly = 0) { repository.insertCandidate(any()) }
    }

    @Test
    fun donnees_valides_sauvegarde_le_candidat() = runTest {
        // GIVEN : on simule un nom et un prénom
        viewModel.onFirstNameChanged("Jean")
        viewModel.onLastNameChanged("Dupont")
        coEvery { repository.insertCandidate(any()) } returns Unit

        // WHEN : l'utilisateur clique sur sauvegarder
        viewModel.saveCandidate()

        // On laisse les coroutines s'exécuter
        advanceUntilIdle()

        // THEN : les données doivent se sauvegarder
        assertTrue(viewModel.uiState.value.isSaved)

        // THEN : le repository doit avoir été appelé
        coVerify { repository.insertCandidate(any()) }


    }

    @Test
    fun loadCandidate_pre_remplit_le_formulaire() = runTest {
        // GIVEN : un candidat existant en base, avec toutes ses infos
        val candidateExistant = Candidate(
            id = 1L,
            firstName = "Marie",
            lastName = "Curie",
            phone = "0600000000",
            email = "marie.curie@exemple.fr",
            salaryExpectation = 3000,
            notes = "Excellente candidate",
            isFavorite = true
        )
        every { repository.getCandidateById(1L) } returns flowOf(candidateExistant)

        // WHEN : on charge ce candidat dans le formulaire
        viewModel.loadCandidate(1L)
        advanceUntilIdle()

        // THEN : le formulaire est pré-rempli avec ses données
        val state = viewModel.uiState.value
        assertEquals("Marie", state.firstName)
        assertEquals("Curie", state.lastName)
        assertEquals("3000", state.salaryExpectation)
        assertTrue(state.isFavorite)
    }

    @Test
    fun sauvegarde_en_mode_edition_appelle_updateCandidate() = runTest {
        // GIVEN : un candidat existant chargé dans le formulaire
        val candidateExistant = Candidate(id = 1L, firstName = "Marie", lastName = "Curie")
        every { repository.getCandidateById(1L) } returns flowOf(candidateExistant)
        coEvery { repository.updateCandidate(any()) } returns Unit

        viewModel.loadCandidate(1L)
        advanceUntilIdle()

        // WHEN : on modifie un champ puis on sauvegarde
        viewModel.onNotesChanged("Nouvelle note")
        viewModel.saveCandidate()
        advanceUntilIdle()

        // THEN : c'est updateCandidate qui est appelé, pas insertCandidate
        coVerify { repository.updateCandidate(any()) }
        coVerify(exactly = 0) { repository.insertCandidate(any()) }
    }

    @Test
    fun sauvegarde_en_mode_edition_conserve_le_favori() = runTest {
        // GIVEN : un candidat existant marqué comme favori
        val candidateFavori = Candidate(id = 1L, firstName = "Marie", lastName = "Curie", isFavorite = true)
        every { repository.getCandidateById(1L) } returns flowOf(candidateFavori)
        val candidateSauvegarde = slot<Candidate>()
        coEvery { repository.updateCandidate(capture(candidateSauvegarde)) } returns Unit

        viewModel.loadCandidate(1L)
        advanceUntilIdle()

        // WHEN : on sauvegarde sans avoir touché au statut favori
        viewModel.saveCandidate()
        advanceUntilIdle()

        // THEN : le candidat sauvegardé est toujours favori
        assertTrue(candidateSauvegarde.captured.isFavorite)
    }
}