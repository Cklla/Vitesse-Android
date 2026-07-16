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
import androidx.compose.ui.res.stringResource
import com.openclassrooms.vitesse.R
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.filled.Delete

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

    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                // On demande à Android de garder le droit de lecture après la fermeture de l'app
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                // Certaines URI du PhotoPicker gèrent déjà la persistance et refusent qu'on la redemande, on ignore ce cas précis
            }
            viewModel.onPhotoUriChanged(uri.toString())
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (candidateId != null) stringResource(R.string.add_edit_title_edit) else stringResource(R.string.add_edit_title_add)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.common_back))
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
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                            contentDescription = stringResource(R.string.add_edit_photo_description),
                            modifier = Modifier.size(120.dp)
                        )
                    } else {
                        // Aucune photo : on affiche une icône placeholder
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = stringResource(R.string.add_edit_add_photo)
                            )
                        }
                    }
                }

                if (uiState.photoUri != null) {
                    IconButton(onClick = { viewModel.onPhotoUriChanged(null) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.add_edit_delete_photo)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.firstName,
                onValueChange = { viewModel.onFirstNameChanged(it) },
                label = { Text(stringResource(R.string.add_edit_first_name)) },
                isError = uiState.firstNameError,
                supportingText = {
                    if (uiState.firstNameError) {
                        Text(stringResource(R.string.common_required_field))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.lastName,
                onValueChange = { viewModel.onLastNameChanged(it) },
                label = { Text(stringResource(R.string.add_edit_last_name)) },
                isError = uiState.lastNameError,
                supportingText = {
                    if (uiState.lastNameError) {
                        Text(stringResource(R.string.common_required_field))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.phone,
                onValueChange = { viewModel.onPhoneChanged(it) },
                label = { Text(stringResource(R.string.add_edit_phone)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formatDate(uiState.dateOfBirth),
                onValueChange = {}, // Pas de saisie clavier : lecture seule
                readOnly = true,
                label = { Text(stringResource(R.string.add_edit_date_of_birth)) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.add_edit_choose_date))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.email,
                onValueChange = { viewModel.onEmailChanged(it) },
                label = { Text(stringResource(R.string.add_edit_email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = uiState.emailError,
                supportingText = {
                    if (uiState.emailError) {
                        Text(stringResource(R.string.common_invalid_email))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.salaryExpectation,
                onValueChange = { viewModel.onSalaryExpectationChanged(it) },
                label = { Text(stringResource(R.string.add_edit_salary)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onNotesChanged(it) },
                label = { Text(stringResource(R.string.add_edit_notes)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.saveCandidate() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.add_edit_save))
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
                    Text(stringResource(R.string.common_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.common_cancel))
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
