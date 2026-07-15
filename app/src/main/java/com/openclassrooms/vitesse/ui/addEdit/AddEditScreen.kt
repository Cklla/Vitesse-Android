package com.openclassrooms.vitesse.ui.addEdit

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import coil.compose.AsyncImage
import java.text.DateFormat
import java.util.Locale
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.TextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    candidateId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: AddEditViewModel = hiltViewModel()
) {
    // On s'abonne au state du formulaire
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Si un candidateId est fourni, on est en mode édition : on charge le candidat une seule fois
    LaunchedEffect(candidateId) {
        if (candidateId != null) {
            viewModel.loadCandidate(candidateId)
        }
    }

    // S'exécute uniquement quand uiState.isSaved change de valeur
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onNavigateBack()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) {
        uri ->
        if (uri != null) {
            viewModel.onPhotoUriChanged(uri.toString())
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (candidateId != null) "Modifier un candidat" else "Ajouter un candidat") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Surface(
                modifier = Modifier
                    .size(120.dp)
                    .clickable {
                        photoPickerLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                if (uiState.photoUri != null) {
                    // Une photo a déjà été choisie : on l'affiche via Coil
                    AsyncImage(
                        model = uiState.photoUri,
                        contentDescription = "Photo du candidat",
                        modifier = Modifier.size(120.dp)
                    )
                } else {
                    // Aucune photo : on affiche une icône placeholder, centrée
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Ajouter une photo"
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.firstName,
                onValueChange = { viewModel.onFirstNameChanged(it) },
                label = { Text("Prénom") },
                isError = uiState.firstNameError,
                supportingText = {
                    if (uiState.firstNameError) {
                        Text("Champ obligatoire")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.lastName,
                onValueChange = { viewModel.onLastNameChanged(it) },
                label = { Text("Nom") },
                isError = uiState.lastNameError,
                supportingText = {
                    if (uiState.lastNameError) {
                        Text("Champ obligatoire")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.phone,
                onValueChange = { viewModel.onPhoneChanged(it) },
                label = { Text("Téléphone") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formatDate(uiState.dateOfBirth),
                onValueChange = {}, // Pas de saisie clavier : lecture seule
                readOnly = true,
                label = { Text("Date de naissance") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Choisir une date")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.email,
                onValueChange = { viewModel.onEmailChanged(it) },
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = uiState.emailError,
                supportingText = {
                    if (uiState.emailError) {
                        Text("Format d'email invalide")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.salaryExpectation,
                onValueChange = { viewModel.onSalaryExpectationChanged(it) },
                label = { Text("Prétentions salariales (€)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onNotesChanged(it) },
                label = { Text("Notes") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.saveCandidate() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sauvegarder")
            }
        }
    }
    if(showDatePicker) {
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onDateOfBirthChanged(datePickerState.selectedDateMillis)
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatDate(millis: Long?): String {
    if (millis == null) return ""
    val formater = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
    return formater.format(millis)
}
