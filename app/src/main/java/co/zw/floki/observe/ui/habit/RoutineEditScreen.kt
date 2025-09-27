package co.zw.floki.observe.ui.habit


import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.mockRoutineDayRepository
import co.zw.floki.observe.data.habits.mockRoutineRepository
import co.zw.floki.observe.ui.theme.ObserveTheme
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditScreen(
    modifier: Modifier = Modifier,
    viewModel: HabitViewModel,
    routineName: String?,
    onNavigateBack: () -> Unit,
    onSaveComplete: () -> Unit
) {
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val existingRoutine = routines.find { it.name == routineName }

    var name by remember { mutableStateOf(existingRoutine?.name ?: "") }
    var description by remember { mutableStateOf(existingRoutine?.description ?: "") }
    var weight by remember { mutableStateOf(existingRoutine?.weight?.toFloat() ?: 1f) }
    var hasReminder by remember { mutableStateOf(existingRoutine?.reminder != null) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val timePickerState = rememberTimePickerState(
        initialHour = existingRoutine?.reminder?.hour ?: 9,
        initialMinute = existingRoutine?.reminder?.minute ?: 0
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    LaunchedEffect(existingRoutine) {
        if (existingRoutine != null) {
            name = existingRoutine.name
            description = existingRoutine.description
            weight = existingRoutine.weight.toFloat()
            hasReminder = existingRoutine.reminder != null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (existingRoutine != null) "Edit Routine" else "Create Routine")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (existingRoutine != null) {
                        IconButton(
                            onClick = { showDeleteDialog = true }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Routine")
                        }
                    }
                    IconButton(
                        onClick = {
                            if (name.isBlank()) {
                                // Show error
                                return@IconButton
                            }

                            val reminder = if (hasReminder) {
                                LocalDateTime.now().withHour(timePickerState.hour)
                                    .withMinute(timePickerState.minute)
                                    .withSecond(0)
                                    .withNano(0)
                            } else {
                                null
                            }

                            val routine = Routine(
                                name = name,
                                description = description,
                                weight = weight.toInt(),
                                reminder = reminder
                            )

                            viewModel.insertRoutine(routine)
                            onSaveComplete()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward , contentDescription = "Save Routine")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Name Field
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Routine Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = name.isBlank()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Description Field
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (Optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Weight Slider
            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Priority Weight: ${weight.toInt()}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = weight,
                        onValueChange = { weight = it },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Low", style = MaterialTheme.typography.bodySmall)
                        Text("High", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Reminder Section
            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Reminder",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = hasReminder,
                            onCheckedChange = { hasReminder = it }
                        )

                        AskForNotificationPermission()
                    }

                    if (hasReminder) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showTimePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (hasReminder) {
                                    "Time: ${LocalTime.of(timePickerState.hour, timePickerState.minute).format(DateTimeFormatter.ofPattern("HH:mm"))}"
                                } else {
                                    "Set Reminder Time"
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Save Button
            Button(
                onClick = {
                    if (name.isBlank()) {
                        // Show error
                        return@Button
                    }

                    val reminder = if (hasReminder) {
                        LocalDateTime.now().withHour(timePickerState.hour)
                            .withMinute(timePickerState.minute)
                            .withSecond(0)
                            .withNano(0)
                    } else {
                        null
                    }

                    val routine = Routine(
                        name = name,
                        description = description,
                        weight = weight.toInt(),
                        reminder = reminder
                    )

                    viewModel.insertRoutine(routine)
                    viewModel.navTo(RoutineScreen.RoutineListScreen)
                    onSaveComplete()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = if (existingRoutine != null) "Update Routine" else "Create Routine",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Time Picker Dialog
        if (showTimePicker) {
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                title = { Text("Set Reminder Time") },
                text = {
                    TimePicker(state = timePickerState)
                },
                confirmButton = {
                    TextButton(onClick = { showTimePicker = false }) {
                        Text("OK")
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        if (showDeleteDialog && existingRoutine != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Routine") },
                text = {
                    Text("Are you sure you want to delete '${existingRoutine.name}'? This action cannot be undone.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
//                            viewModel.deleteRoutine(existingRoutine.name)
                            onNavigateBack()
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun AskForNotificationPermission(){
    val context = LocalContext.current

    val askForPermissoin = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            // permission granted
        } else {
            // permission denied
        }
    }

    val hasPermission = remember {
        mutableStateOf(
            context.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED
        )
    }

    if (!hasPermission.value) {
        LaunchedEffect(Unit) {
            askForPermissoin.launch("android.permission.POST_NOTIFICATIONS")
        }
    }

}

@Preview
@Composable
fun PreviewRoutineEditScreen() {
  
    ObserveTheme {
      mockHabitViewMode
    }
}

@Preview
@Composable
fun PreviewRoutineEditScreenWithData() {

    ObserveTheme {
        RoutineEditScreen(
            viewModel = mockHabitViewMode,
            routineName = "Morning Routine", // Assuming this exists in mock data
            onNavigateBack = {},
            onSaveComplete = {}
        )
    }
}