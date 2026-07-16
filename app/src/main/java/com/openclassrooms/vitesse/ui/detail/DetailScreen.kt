package com.openclassrooms.vitesse.ui.detail

import android.R.attr.text
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.text.DateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.openclassrooms.vitesse.R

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
                            Icon(Icons.Default.ArrowBack, stringResource(R.string.common_back))
                        }
                    },

                    actions = {
                        IconButton(onClick = { onEditClick(candidate.id)} ) {
                            Icon(Icons.Default.Edit, stringResource(R.string.detail_edit))
                        }
                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                imageVector = if (candidate.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = stringResource(R.string.detail_favorite)
                            )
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
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Photo du candidat
                if (candidate.photoUri != null) {
                    AsyncImage(
                        model = candidate.photoUri,
                        contentDescription = stringResource(R.string.add_edit_photo_description),
                        modifier = Modifier
                            .padding(16.dp)
                            .size(120.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = stringResource(R.string.detail_no_photo),
                        modifier = Modifier
                            .padding(16.dp)
                            .size(120.dp)
                    )
                }

                val context = LocalContext.current

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    if (candidate.phone  != null ) {
                        IconButton(onClick = {
                            val intent =
                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:${candidate.phone}"))
                            context.startActivity(intent)
                        }) {
                            Icon(Icons.Default.Call, contentDescription = stringResource(R.string.detail_call))
                        }

                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${candidate.phone}"))
                            context.startActivity(intent)
                        }) {
                            Icon(Icons.Default.Sms, contentDescription = stringResource(R.string.detail_sms))
                        }
                    }

                    if (candidate.email != null) {
                        IconButton(onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${candidate.email}"))
                            context.startActivity(intent)
                        }) {
                            Icon(Icons.Default.Email, contentDescription = stringResource(R.string.detail_email))
                        }
                    }
                }

                // Section "À propos"
                Text(text = stringResource(R.string.detail_about), style = MaterialTheme.typography.titleLarge)
                Text(text = stringResource(R.string.detail_date_of_birth, formatDate(candidate.dateOfBirth)))
                calculateAge(candidate.dateOfBirth)?.let { age ->
                    Text(text = stringResource(R.string.detail_age, age))
                }
                if (isBirthdayToday(candidate.dateOfBirth)) {
                    Text(text = stringResource(R.string.detail_birthday_today))
                }

                // Section "Prétentions salariales"
                Text(text = stringResource(R.string.detail_salary_title), style = MaterialTheme.typography.titleLarge)
                Text(text = candidate.salaryExpectation?.let {  stringResource(R.string.detail_salary_value, it) }
                    ?: stringResource(R.string.detail_no_salary))
                val gbpAmount = candidate.salaryExpectation?.let { salary ->
                    uiState.gbpRate?.let { rate -> salary * rate}
                }
                gbpAmount?.let {
                    Text(text = stringResource(R.string.detail_salary_gbp, it))
                }

                // Section "Notes"
                Text(text = stringResource(R.string.detail_notes_title), style = MaterialTheme.typography.titleLarge)
                Text(text = candidate.notes ?: stringResource(R.string.detail_no_notes))
            }
        }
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
    val formater = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
    return formater.format(millis)
}