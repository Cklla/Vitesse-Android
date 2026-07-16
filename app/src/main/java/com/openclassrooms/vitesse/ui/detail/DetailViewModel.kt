package com.openclassrooms.vitesse.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import com.openclassrooms.vitesse.domain.model.Candidate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState (
    val candidate: Candidate? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false, // true une fois la suppression effectuée, pour déclencher la navigation retour
    val gbpRate: Double? = null // taux de conversion EUR -> GBP, null si pas encore chargé ou erreur réseau
    )

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: CandidateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    // Appelée par l'écran une seule fois, avec l'id récupéré depuis la navigation
    fun loadCandidate(id: Long) {
        viewModelScope.launch {
            repository.getCandidateById(id).collect { candidate ->
                _uiState.update { it.copy(candidate = candidate, isLoading = false) }
            }
        }
    }

    fun toggleFavorite() {
        val candidate = _uiState.value.candidate ?: return
        viewModelScope.launch {
            repository.updateCandidate(candidate.copy(isFavorite = !candidate.isFavorite))
        }
    }

    fun deletedCandidate() {
        val candidate = _uiState.value.candidate ?: return
        viewModelScope.launch {
            repository.deleteCandidate(candidate)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    fun loadGbpRate() {
        viewModelScope.launch {
            val rate = repository.getEurToGbpRate()
            _uiState.update { it.copy(gbpRate = rate) }
        }
    }
}