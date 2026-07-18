package com.openclassrooms.vitesse.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.util.Calendar
import java.util.Locale
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.openclassrooms.vitesse.R
import com.openclassrooms.vitesse.ui.theme.RoseClair
import com.openclassrooms.vitesse.ui.theme.GrisLisere

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    candidateId: Long,
    onNavigateBack: () -> Unit,
    onEditClick: (Long) -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    // On s'abonne au state du ViewModel
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Ne s'exécute qu'une fois : candidateId ne change jamais pendant que l'écran est affiché
    LaunchedEffect(candidateId) {
        viewModel.loadCandidate(candidateId)
        viewModel.loadGbpRate()
    }

    // Ne s'exécute qu'une fois quand uiState.isDeleted change de valeur
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) {
            onNavigateBack()
        }
    }

    if (uiState.isLoading || uiState.candidate == null) {
        // Écran de chargement (ou candidat introuvable)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        // uiState.candidate est garanti non-null ici grâce au if
        val candidate = uiState.candidate!!

        var showDeleteDialog by remember { mutableStateOf(false) }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text(stringResource(R.string.detail_delete_title)) },
                text = { Text(stringResource(R.string.detail_delete_message)) },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        viewModel.deletedCandidate()
                    }) {
                        Text(stringResource(R.string.detail_confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text(stringResource(R.string.common_cancel))
                    }
                }
            )
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("${candidate.firstName} ${candidate.lastName}") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.common_back))
                        }
                    },
                    actions = {
                        // Favori en premier (étoile)
                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                imageVector = if (candidate.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = stringResource(R.string.detail_favorite)
                            )
                        }
                        // Puis modifier (crayon)
                        IconButton(onClick = { onEditClick(candidate.id) }) {
                            Icon(Icons.Default.Edit, stringResource(R.string.detail_edit))
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, stringResource(R.string.detail_delete))
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Photo (ou placeholder) en pleine largeur
                if (candidate.photoUri != null) {
                    AsyncImage(
                        model = candidate.photoUri,
                        contentDescription = stringResource(R.string.add_edit_photo_description),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp)),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = stringResource(R.string.detail_no_photo),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                }

                val context = LocalContext.current

                // Boutons d'action ronds : Appel / SMS / E-mail
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    if (candidate.phone != null) {
                        DetailActionButton(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Call,
                            label = stringResource(R.string.detail_call),
                            onClick = {
                                val intent =
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${candidate.phone}"))
                                context.startActivity(intent)
                            }
                        )
                        DetailActionButton(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Sms,
                            label = stringResource(R.string.detail_sms),
                            onClick = {
                                val intent =
                                    Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${candidate.phone}"))
                                context.startActivity(intent)
                            }
                        )
                    }

                    if (candidate.email != null) {
                        DetailActionButton(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Email,
                            label = stringResource(R.string.detail_email),
                            onClick = {
                                val intent =
                                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${candidate.email}"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Section "À propos"
                    DetailSectionCard(title = stringResource(R.string.detail_about)) {
                        val age = calculateAge(candidate.dateOfBirth)
                        Text(
                            text = if (age != null) {
                                stringResource(R.string.detail_dob_age, formatDate(candidate.dateOfBirth), age)
                            } else {
                                formatDate(candidate.dateOfBirth)
                            }
                        )
                        if (isBirthdayToday(candidate.dateOfBirth)) {
                            Text(text = stringResource(R.string.detail_birthday_today))
                        }
                    }

                    // Section "Prétentions salariales"
                    DetailSectionCard(title = stringResource(R.string.detail_salary_title)) {
                        Text(
                            text = candidate.salaryExpectation?.let { stringResource(R.string.detail_salary_value, it) }
                                ?: stringResource(R.string.detail_no_salary)
                        )
                        val gbpAmount = candidate.salaryExpectation?.let { salary ->
                            uiState.gbpRate?.let { rate -> salary * rate }
                        }
                        gbpAmount?.let {
                            Text(text = stringResource(R.string.detail_salary_gbp, it))
                        }
                    }

                    // Section "Notes"
                    DetailSectionCard(title = stringResource(R.string.detail_notes_title)) {
                        Text(text = candidate.notes ?: stringResource(R.string.detail_no_notes))
                    }
                }
            }
        }
    }
}

// Encadré réutilisable pour une section du détail (titre + contenu)
@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = RoseClair),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GrisLisere)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

// Bouton d'action rond (Appel / SMS / E-mail) avec son libellé en dessous
@Composable
private fun DetailActionButton(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            IconButton(onClick = onClick) {
                Icon(imageVector = icon, contentDescription = label)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// Calcule l'âge en années à partir du timestamp de naissance
private fun calculateAge(dateOfBirthMillis: Long?): Int? {
    if (dateOfBirthMillis == null) return null

    val birthCalendar = Calendar.getInstance().apply { timeInMillis = dateOfBirthMillis }
    val todayCalendar = Calendar.getInstance()

    var age = todayCalendar.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)

    // Si l'anniversaire n'est pas encore passé cette année, on retire 1 an
    if (todayCalendar.get(Calendar.DAY_OF_YEAR) < birthCalendar.get(Calendar.DAY_OF_YEAR)) {
        age--
    }

    return age
}

private fun isBirthdayToday(dateOfBirthMillis: Long?): Boolean {
    if (dateOfBirthMillis == null) return false

    val birthCalendar = Calendar.getInstance().apply { timeInMillis = dateOfBirthMillis}
    val todayCalendar = Calendar.getInstance()

    return birthCalendar.get(Calendar.DAY_OF_MONTH) == todayCalendar.get(Calendar.DAY_OF_MONTH) && birthCalendar.get(Calendar.MONTH) == todayCalendar.get(
        Calendar.MONTH)
}

private fun formatDate(millis: Long?): String {
    if (millis == null) return ""
    val formater = java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formater.format(millis)
}
