package co.zw.floki.observe.ui.habit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.zw.floki.observe.data.habits.Routine
import java.time.LocalTime
import java.time.format.DateTimeFormatter



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditScreen(
    viewModel: RoutineViewModel
) {
    val currentRoutine by viewModel.currentRoutine.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Local state for editing
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("1") }
    var reminder by remember { mutableStateOf<LocalTime?>(null) }
    var showTimePicker by remember { mutableStateOf(false) }
    var enableSaveButton by remember { mutableStateOf(false) }
    var updateCount by remember { mutableIntStateOf(0) }

    // Load routine if editing existing one
    LaunchedEffect(Unit) {
            // Reset for new routine
            name = currentRoutine.name
            description = currentRoutine.description
            weight = currentRoutine.weight.toString()
            reminder = currentRoutine.reminder
    }

    LaunchedEffect (name , description , weight , reminder) {
        if(updateCount < 2){
            updateCount++
            return@LaunchedEffect
        }
        enableSaveButton = true
    }


    // Show error messages
    LaunchedEffect(uiState.eachRoutineError) {
        uiState.eachRoutineError.values.firstOrNull()?.let { errorMessage ->
            snackbarHostState.showSnackbar(errorMessage)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (currentRoutine.name.isEmpty()) "Create Routine"
                        else "Edit Routine"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.navigateTo(RoutineScreen.RoutineList)
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        RoutineEditForm(
            name = name,
            description = description,
            weight = weight,
            reminder = reminder,
            onNameChange = { name = it },
            onDescriptionChange = { description = it },
            onWeightChange = { weight = it },
            onReminderChange = { reminder = it },
            onShowTimePicker = { showTimePicker = true },
            shouldSave = enableSaveButton,
            onSave = {
                val routineToSave = Routine(
                    name = name,
                    description = description,
                    weight = weight.toIntOrNull() ?: 1,
                    reminder = reminder ,
                    id = currentRoutine.id
                )
                viewModel.insert(routineToSave)
                enableSaveButton = false
            },
            isLoading = uiState.eachRoutineLoading.isNotEmpty(),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        )

        // Time Picker Dialog
        if (showTimePicker) {
            TimePickerDialog(
                initialTime = reminder ?: LocalTime.of(9, 0), // Default to 9:00 AM
                onTimeSelected = { time ->
                    reminder = time
                    showTimePicker = false
                },
                onDismiss = { showTimePicker = false }
            )
        }
    }
}

@Composable
fun RoutineEditForm(
    name: String,
    description: String,
    weight: String,
    reminder: LocalTime?,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onReminderChange: (LocalTime?) -> Unit,
    onShowTimePicker: () -> Unit,
    onSave: () -> Unit,
    isLoading: Boolean,
    shouldSave : Boolean = false,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Routine Name") },
            placeholder = { Text("e.g., Morning Exercise") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = name.isEmpty()
        )

        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = { Text("Description") },
            placeholder = { Text("Describe your routine...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            maxLines = 3
        )

        OutlinedTextField(
            value = weight,
            onValueChange = {
                if (it.isEmpty() || it.toIntOrNull() != null) {
                    onWeightChange(it)
                }
            },
            label = { Text("Weight") },
            placeholder = { Text("1-10") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // Reminder Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Daily Reminder",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        if (reminder != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = reminder.format(DateTimeFormatter.ofPattern("hh:mm a")),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "No reminder set",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Row {
                        if (reminder != null) {
                            IconButton(
                                onClick = { onReminderChange(null) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Remove reminder"
                                )
                            }
                        }
                        IconButton(
                            onClick = onShowTimePicker
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Set reminder"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onShowTimePicker,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(if (reminder == null) "Set Reminder" else "Change Reminder")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            enabled = shouldSave
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Save Routine")
            }
        }
    }
}

// Simple Time Picker Dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    initialTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit,
    onDismiss: () -> Unit
) {
    // For a real implementation, you would use Android's TimePickerDialog
    // This is a simplified version - you might want to use a proper time picker library

    // Simple manual time input for demonstration
    var hours by remember { mutableStateOf(initialTime.hour.toString()) }
    var minutes by remember { mutableStateOf(initialTime.minute.toString()) }
    var isAm by remember { mutableStateOf(initialTime.hour < 12) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Reminder Time") },
        text = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = hours,
                        onValueChange = {
                            val newValue = it.toIntOrNull()
                            if (newValue != null && newValue in 1..12) {
                                hours = newValue.toString()
                            } else if (it.isEmpty()) {
                                hours = ""
                            }
                        },
                        label = { Text("Hour") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Text(":", style = MaterialTheme.typography.bodyLarge)
                    OutlinedTextField(
                        value = minutes,
                        onValueChange = {
                            val newValue = it.toIntOrNull()
                            if (newValue != null && newValue in 0..59) {
                                minutes = newValue.toString().padStart(2, '0')
                            } else if (it.isEmpty()) {
                                minutes = ""
                            }
                        },
                        label = { Text("Minute") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Button(
                        onClick = { isAm = !isAm },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isAm) "AM" else "PM")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Selected: ${hours.padStart(2, '0')}:${minutes.padStart(2, '0')} ${if (isAm) "AM" else "PM"}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hour = hours.toIntOrNull() ?: 9
                    val minute = minutes.toIntOrNull() ?: 0
                    val finalHour = if (isAm) {
                        if (hour == 12) 0 else hour
                    } else {
                        if (hour == 12) 12 else hour + 12
                    }
                    onTimeSelected(LocalTime.of(finalHour, minute))
                },
                enabled = hours.isNotEmpty() && minutes.isNotEmpty()
            ) {
                Text("Set Time")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@Composable
fun PerRoutineView(modifier: Modifier = Modifier) {
        RoutineEditForm(
            name = "",
            description = "",
            weight = "",
            reminder = null,
            onNameChange = {},
            onDescriptionChange = {},
            onWeightChange = {},
            onReminderChange = {},
            onShowTimePicker = {},
            onSave = {},
            isLoading = false ,
            modifier = modifier
        )
}

@Preview
@Composable
private fun PreviewTest() {
    PerRoutineView()
}

// Extension function for time formatting
fun LocalTime.formatTime(): String {
    return this.format(DateTimeFormatter.ofPattern("hh:mm a"))
}

@Preview
@Composable
private fun PreviewRoutineEditForm() {

    RoutineEditScreen(
        viewModel = mockRoutineViewModel
    )
    
}