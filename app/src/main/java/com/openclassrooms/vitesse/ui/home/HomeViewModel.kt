package com.openclassrooms.vitesse.ui.home

import androidx.compose.ui.graphics.Path.Companion.combine
import androidx.compose.ui.text.style.TextDecoration.Companion.combine
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.vitesse.data.repository.CandidateRepository
import com.openclassrooms.vitesse.domain.model.Candidate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Représente tout ce que l'écran d'accueil a besoin de savoir à un instant T
data class HomeUiState(
    val isLoading: Boolean = true,
    val allCandidates: List<Candidate> = emptyList(),
    val favoriteCandidates: List<Candidate> = emptyList(),
    val searchQuery: String = ""
)

// @HiltViewModel permet à Hilt d'injecter le Repository automatiquement
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: CandidateRepository
) : ViewModel() {

    // _uiState est privé : seul le ViewModel peut le modifier
    private val _uiState = MutableStateFlow(HomeUiState())

    // uiState est public en lecture seule : l'écran ne peut qu'observer
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Listes brutes conservées pour pouvoir réappliquer le filtre depuis le début
    private var rawAllCandidates: List<Candidate> = emptyList()
    private var rawFavoriteCandidates: List<Candidate> = emptyList()

    init {
        // Dès que le ViewModel est créé, on charge les candidats
        loadCandidates()
    }

    private fun loadCandidates() {
        viewModelScope.launch {
            // combine écoute deux Flows en même temps et réagit quand l'un ou l'autre change
            combine(
                repository.getAllCandidates(),
                repository.getFavoriteCandidates()
            ) { all, favorites ->
                Pair(all, favorites)
            }.collect { (all, favorites) ->
                // On sauvegarde les listes originales
                rawAllCandidates = all
                rawFavoriteCandidates = favorites
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        allCandidates = filterCandidats(all, currentState.searchQuery),
                        favoriteCandidates = filterCandidats(favorites, currentState.searchQuery)
                    )
                }
            }
        }
    }

    // Appelée quand l'utilisateur tape dans la barre de recherche
    fun onSearchQueryChanged(query: String) {
        _uiState.update { currentState ->
            currentState.copy(
                searchQuery = query,
                // On filtre depuis les listes originales, pas depuis l'état actuel
                allCandidates = filterCandidats(rawAllCandidates, query),
                favoriteCandidates = filterCandidats(rawFavoriteCandidates, query)
            )
        }
    }

    // Filtre la liste par prénom ou nom (insensible à la casse)
    private fun filterCandidats(candidates: List<Candidate>, query: String): List<Candidate> {
        if (query.isBlank()) return candidates
        return candidates.filter { candidate ->
            candidate.firstName.contains(query, ignoreCase = true) ||
            candidate.lastName.contains(query, ignoreCase = true)

        }
    }
}

