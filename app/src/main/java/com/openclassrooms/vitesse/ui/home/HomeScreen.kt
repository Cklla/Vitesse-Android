package com.openclassrooms.vitesse.ui.home

import android.content.Intent
import com.openclassrooms.vitesse.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.openclassrooms.vitesse.domain.model.Candidate
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.openclassrooms.vitesse.AboutActivity

// Point d'entrée de l'écran (reçoit les actions de navigation en paramètre)
@Composable
fun HomeScreen(
    onCandidateClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    // On s'abonne au StateFlow du ViewModel (Compose se redessine à chaque changement)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // État local à l'écran uniquement
    var searchVisible by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            HomeTopAppBar(
                searchVisible = searchVisible,
                searchQuery = uiState.searchQuery,
                onSearchIconClick = { searchVisible = true },
                onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                onCloseSearch = {
                    searchVisible = false
                    viewModel.onSearchQueryChanged("")
                },
                onAboutClick = {
                    context.startActivity(Intent(context, AboutActivity::class.java))
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.home_add_candidate)
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {

            // Onglets Tous / Favoris
            PrimaryTabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text(stringResource(R.string.home_tab_all)) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text(stringResource(R.string.home_tab_favorites)) }
                )
            }
            // On choisit quoi afficher selon l'état
            val candidatesAAfficher = if (selectedTabIndex == 0) {
                uiState.allCandidates
            } else {
                uiState.favoriteCandidates
            }

            when {
                uiState.isLoading -> LoadingState()
                candidatesAAfficher.isEmpty() -> EmptyState()
                else -> CandidateList(
                    candidates = candidatesAAfficher,
                    onCandidateClick = onCandidateClick
                )
            }
        }
    }
}

// Barre du haut : titre normal ou barre de recherche selon searchVisible
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopAppBar(
    searchVisible: Boolean,
    searchQuery: String,
    onSearchIconClick: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onAboutClick: () -> Unit
) {
    TopAppBar(
        title = {
            if (searchVisible) {
                // Champ de saisie qui remplace le titre
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = { Text(stringResource(R.string.home_search_placeholder)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(stringResource(R.string.home_search_title))
            }
        },
        actions = {
            if (searchVisible) {
                IconButton(onClick = onCloseSearch) {
                    Icon(Icons.Default.Close, stringResource(R.string.home_close_search))
                }
            } else {
                IconButton(onClick = onSearchIconClick) {
                    Icon(Icons.Default.Search, contentDescription = stringResource(R.string.home_open_search))
                }
            }
            IconButton(onClick = onAboutClick) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = stringResource(R.string.about_title)
                )
            }
        }
    )
}

// Liste scrollable des candidats
@Composable
private fun CandidateList(
    candidates: List<Candidate>,
    onCandidateClick: (Long) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // key = { it.id } permet à Compose d'optimiser les mises à jour de la liste
        items(candidates, key = { it.id }) { candidate ->
            CandidateItem(
                candidate = candidate,
                onClick = { onCandidateClick(candidate.id) }
            )
        }
    }
}

// Carte représentant un candidat dans la liste
@Composable
private fun CandidateItem(
    candidate: Candidate,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Placeholder pour la photo
            if (candidate.photoUri != null) {
                AsyncImage(
                    model = candidate.photoUri,
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {}
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "${candidate.firstName} ${candidate.lastName}",
                    style = MaterialTheme.typography.titleMedium
                )
                if (!candidate.notes.isNullOrBlank()) {
                    Text(
                        text = candidate.notes,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// Affiché pendant le chargement initial
@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

// Affiché quand la liste est vide
@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.home_empty),
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
