package com.openclassrooms.vitesse.ui.addEdit

import com.openclassrooms.vitesse.domain.model.Candidate
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import kotlinx.coroutines.launch

// Regex simple : jean.dupont@exemple.com
private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

// Représente l'état du formulaire d'ajout/modification d'un candidat
data class AddEditUiState(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val dateOfBirth: Long? = null,
    val salaryExpectation: String = "", // String pour l'instant, plus simple à taper dans un TextField
    val notes: String = "",
    val photoUri: String? = null,
    val isFavorite: Boolean = false, // Conserve le statut favori pendant l'édition
    val firstNameError: Boolean = false, // true si le champ prénom est laissé vide
    val lastNameError: Boolean = false,
    val emailError: Boolean = false, // true si le format de l'email est invalide
    val isSaved: Boolean = false // true une fois l'enregistrement en base terminé (pour déclencher la navigation retour)
)

@HiltViewModel
class AddEditViewModel @Inject constructor(
    private val repository: CandidateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    // Id du candidat en cours de modification, null tant qu'on est mode ajout
    private var editingCandidateId: Long? = null

    // Une fonction par champ modifiable : l'écran appelle celle qui correspond à chaque frappe
    fun onFirstNameChanged(value: String) {
        _uiState.update { it.copy(firstName = value, firstNameError = false) }
    }

    fun onLastNameChanged(value: String) {
        _uiState.update { it.copy(lastName = value, lastNameError = false) }
    }

    fun onPhoneChanged(value: String) {
        _uiState.update { it.copy(phone = value) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = false) }
    }

    fun onSalaryExpectationChanged(value: String) {
        _uiState.update { it.copy(salaryExpectation = value) }
    }

    fun onNotesChanged(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun onPhotoUriChanged(value: String?) {
        _uiState.update { it.copy(photoUri = value) }
    }

    fun onDateOfBirthChanged(value: Long?) {
        _uiState.update { it.copy(dateOfBirth = value) }
    }

    fun saveCandidate() {
        val currentState = _uiState.value

        val isFirstNameValid = currentState.firstName.isNotBlank()
        val isLastNameValid = currentState.lastName.isNotBlank()

        // Validation du format email
        val isEmailValid = currentState.email.isBlank() || EMAIL_REGEX.matches(currentState.email)

        if (!isFirstNameValid || !isLastNameValid || !isEmailValid) {
            _uiState.update {
                it.copy(
                    firstNameError = !isFirstNameValid,
                    lastNameError = !isLastNameValid,
                    emailError = !isEmailValid) }
            return // On arrête la sauvegarde tant que l'email n'est pas valide
        }

        viewModelScope.launch {
            val candidate = Candidate(
                id = editingCandidateId ?: 0,
                firstName = currentState.firstName,
                lastName = currentState.lastName,
                phone = currentState.phone.ifBlank { null },
                email = currentState.email.ifBlank { null },
                dateOfBirth = currentState.dateOfBirth,
                salaryExpectation = currentState.salaryExpectation.toIntOrNull(),
                notes = currentState.notes.ifBlank { null },
                photoUri = currentState.photoUri?.ifBlank { null },
                isFavorite = currentState.isFavorite
            )

            if (editingCandidateId != null) {
                repository.updateCandidate(candidate)
            } else {
                repository.insertCandidate(candidate)
            }
                _uiState.update { it.copy(isSaved = true) }
            }
        }

    fun loadCandidate(id: Long) {
        editingCandidateId = id
        viewModelScope.launch {
            val candidate = repository.getCandidateById(id).first() ?: return@launch
            _uiState.update {
                it.copy(
                    firstName = candidate.firstName,
                    lastName = candidate.lastName,
                    phone = candidate.phone ?: "",
                    email = candidate.email ?: "",
                    dateOfBirth = candidate.dateOfBirth,
                    salaryExpectation = candidate.salaryExpectation?.toString() ?: "",
                    notes = candidate.notes ?: "",
                    photoUri = candidate.photoUri,
                    isFavorite = candidate.isFavorite
                )
            }
        }
    }
}
