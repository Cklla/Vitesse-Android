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



}


