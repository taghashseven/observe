package co.zw.floki.observe.ui.habit

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.Screen
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineDay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayViewScreen(
    onBack: () -> Unit,
    onEditDay: (LocalDate) -> Unit,
    routineViewModel: RoutineViewModel ,
    routineDayViewModel: RoutineDayViewModel
) {
    val currentDay by routineDayViewModel.currentDay.collectAsState()
    val uiState by routineDayViewModel.uiState.collectAsState()

    var showRoutine by remember { mutableStateOf(false) }

    var selectedRoutine by remember { mutableStateOf<Routine>(Routine()) }
    var showTimePicker by remember { mutableStateOf(false) }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = currentDay.date.format(DateTimeFormatter.ofPattern("EEE, d MMM, yyyy")),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            routineViewModel.navigateTo(RoutineScreen.DayTemplateEdit)
                            onEditDay(currentDay.date)
                            Log.d("nav to day edit " ,"to day edit")
                        }
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Day")
                    }
                }
            )
        } ,
        floatingActionButton = {
            IconButton(
                onClick = {
                    selectedRoutine = Routine()
                    Log.d("DayViewScreen", "onEditDay: $currentDay")
                    showRoutine = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Edit Day"
                )
            }
        }

    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.eachDayLoading.isNotEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                currentDay.routine.isEmpty() -> {
                    EmptyDayView(
                        toDayEdit = {
                            routineViewModel.navigateTo(RoutineScreen.EditDay)
                        }
                    )
                }
                else -> {
                    DayRoutineList(
                        routineDay = currentDay,
                        onToggleRoutine = { routine, isDone ->
                            val currentRoutineDay = currentDay

                            val updatedDoneList = if (isDone) {
                                currentRoutineDay.routineDone + routine.id.toString()
                            } else {
                                currentRoutineDay.routineDone - routine.id.toString()
                            }

                            val updatedRoutineDay = currentRoutineDay.copy(
                                routineDone = updatedDoneList
                            )

                            routineDayViewModel.insert(updatedRoutineDay)
                        },
                        isLoading = uiState.eachDayLoading.isNotEmpty() ,
                        onSelectRoutine = {
                            selectedRoutine = it
                            showRoutine = true
                        }
                    )
                }
            }
        }
    }

    AnimatedVisibility(showRoutine) {
        Scaffold (
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Routine",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            // save the routine
                            showRoutine = false
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ){ paddingValues ->
            RoutineEditForm(
                name = selectedRoutine.name,
                description = selectedRoutine.description,
                weight = selectedRoutine.weight.toString(),
                reminder = selectedRoutine.reminder,
                onNameChange = {
                    selectedRoutine = selectedRoutine.copy(name = it)
                },
                onDescriptionChange = {
                    selectedRoutine = selectedRoutine.copy(description = it)
                },
                onWeightChange = {
                    selectedRoutine = selectedRoutine.copy(weight = it.toIntOrNull() ?: 1)
                },
                onReminderChange = {
                    selectedRoutine = selectedRoutine.copy(reminder = it)
                },
                onShowTimePicker = {
                    showTimePicker = true
                },
                onSave = {

                },
                isLoading = false ,
                modifier = Modifier.padding(paddingValues)

            )
        }
    }
}

@Composable
fun DayRoutineList(
    routineDay: RoutineDay?,
    onToggleRoutine: (Routine, Boolean) -> Unit,
    onSelectRoutine :  (Routine) -> Unit = {} ,
    isLoading: Boolean
) {
    val completedRoutines = routineDay?.routine?.filter { routine ->
        routineDay.routineDone.contains(routine.id.toString())
    } ?: emptyList()

    val pendingRoutines = routineDay?.routine?.filter { routine ->
        !routineDay.routineDone.contains(routine.id.toString())
    } ?: emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DaySummaryCard(
                totalRoutines = routineDay?.routine?.size ?: 0,
                completedCount = completedRoutines.size,
                pendingCount = pendingRoutines.size,
                isLoading = isLoading
            )
        }

        if (completedRoutines.isNotEmpty()) {
            item {
                Text(
                    text = "Completed (${completedRoutines.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(completedRoutines, ) { routine ->
                DayRoutineItem(
                    routine = routine,
                    isCompleted = true,
                    onToggle = { onToggleRoutine(routine, false) },
                    isLoading = isLoading
                )
            }
        }

        if (pendingRoutines.isNotEmpty()) {
            item {
                Text(
                    text = "Pending (${pendingRoutines.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        top = if (completedRoutines.isNotEmpty()) 16.dp else 8.dp
                    )
                )
            }
            items(pendingRoutines) { routine ->
                DayRoutineItem(
                    routine = routine,
                    isCompleted = false,
                    onToggle = { onToggleRoutine(routine, true) },
                    isLoading = isLoading  ,
                    onSelectRoutine = { onSelectRoutine(routine) }
                )
            }
        }
    }
}

@Composable
fun DaySummaryCard(
    totalRoutines: Int,
    completedCount: Int,
    pendingCount: Int,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Daily Progress",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DayProgressStat("Total", totalRoutines.toString(), isLoading)
                DayProgressStat("Completed", completedCount.toString(), isLoading)
                DayProgressStat("Pending", pendingCount.toString(), isLoading)
            }

            Spacer(modifier = Modifier.height(12.dp))

            val progress = if (totalRoutines > 0) completedCount.toFloat() / totalRoutines else 0f
            DayProgressBar(progress = progress, isLoading = isLoading)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${(progress * 100).toInt()}% complete",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun DayProgressStat(label: String, value: String, isLoading: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun DayProgressBar(progress: Float, isLoading: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small
            )
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        shape = MaterialTheme.shapes.small
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(12.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small
                    )
            )
        }
    }
}

@Composable
fun DayRoutineItem(
    routine: Routine,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    isLoading: Boolean ,
    onSelectRoutine : () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable{
                    onSelectRoutine()
                }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                IconButton(
                    onClick = onToggle,
                    enabled = !isLoading
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Mark as not done" else "Mark as done",
                        tint = if (isCompleted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = routine.name.ifEmpty { "Unnamed Routine" },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (isCompleted) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )

                if (routine.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = routine.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isCompleted) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Weight: ${routine.weight}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCompleted) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    routine.reminder?.let { reminder ->
                        Text(
                            text = "Reminder: ${reminder.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a"))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCompleted) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun EmptyDayView(
    toDayEdit  : () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "No routines for day",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No Routines Scheduled",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "This day doesn't have any routines scheduled yet",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        androidx.compose.material3.Button(
            onClick = toDayEdit
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text("Add Routines to Day")
        }
    }
}


@Preview
@Composable
private fun PreviewDayScree() {
    DayViewScreen(
        routineDayViewModel = mockRoutineDayViewModel ,
        routineViewModel = mockRoutineViewModel ,
        onBack = {} ,
        onEditDay = {}
    )
}