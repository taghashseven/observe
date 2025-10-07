package co.zw.floki.observe.ui.habit

import android.util.Log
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineDay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    routineViewModel: RoutineViewModel = viewModel(factory = RoutineViewModelFactory()),
    routineDayViewModel: RoutineDayViewModel = viewModel(factory = RoutineDayViewModelFactory())
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }

    val routineDays by routineDayViewModel.routineDays.collectAsState()
    var selectedDayRoutine = routineDays.find { it.date == selectedDate } ?: RoutineDay(
        date = selectedDate,
    )

    LaunchedEffect(selectedDate) {
        // Set current day when date changes selectedDayRoutine?.let {
        selectedDayRoutine = routineDays.find { it.date == selectedDate } ?: RoutineDay(
            date = selectedDate,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Month Navigation
            MonthNavigation(
                currentMonth = currentMonth,
                onPreviousMonth = { currentMonth = currentMonth.minusMonths(1) },
                onNextMonth = { currentMonth = currentMonth.plusMonths(1) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Grid
            CalendarGrid(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                routineDays = routineDays,
                onDateSelected = { date ->
                    selectedDate = date
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Day Preview Card
            DayPreviewCard(
                routineDay = selectedDayRoutine,
                selectedDate = selectedDate,
                onViewDay = {
                    routineViewModel.navigateTo(RoutineScreen.DayView)
                    routineDayViewModel.setCurrentDay(selectedDayRoutine)
                }
            )
        }
    }
}

@Composable
fun MonthNavigation(
    currentMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
        }

        Text(
            text = currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + currentMonth.year,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        IconButton(onClick = onNextMonth) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
        }
    }
}

@Composable
fun CalendarGrid(
    modifier: Modifier = Modifier ,
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    routineDays: List<RoutineDay>,
    onDateSelected: (LocalDate) -> Unit ,
) {
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfMonth = currentMonth.atDay(1)
    val startOffset = firstDayOfMonth.dayOfWeek.value % 7
    val totalCells = (daysInMonth + startOffset + 6) / 7 * 7
    val weeks = totalCells / 7

    Column(
        modifier = modifier.padding(16.dp)
    ) {
        // Day headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            DayOfWeek.entries.forEach { dayOfWeek ->
                Text(
                    text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar days grid - Fixed alignment
        Column {
            repeat(weeks) { weekIndex ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    for (dayIndex in 0..6) {
                        val cellIndex = weekIndex * 7 + dayIndex
                        val dayNumber = cellIndex - startOffset +2
                        val isInMonth = dayNumber in 1..daysInMonth

                        if (isInMonth) {
                            val date = currentMonth.atDay(dayNumber)
                            val routineDay = routineDays.find { it.date == date }
                            val completedCount = routineDay?.routineDone?.size ?: 0
                            val totalRoutines = routineDay?.routine?.size ?: 0

                            CalendarDay(
                                modifier = Modifier.weight(1f),
                                dayNumber = dayNumber,
                                isSelected = date == selectedDate,
                                isToday = date == LocalDate.now(),
                                completedCount = completedCount,
                                totalRoutines = totalRoutines,
                                onClick = { onDateSelected(date) }
                            )
                        } else {
                            // Empty cell for days outside current month - fixed size to match CalendarDay
                            Box(
                                modifier = Modifier
                                    .padding(2.dp)
                                    .size(40.dp)
                                    .weight(1f)
                            )
                        }
                    }
                }
                // Add consistent spacing between weeks
                if (weekIndex < weeks - 1) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
fun CalendarDay(
    modifier: Modifier = Modifier ,
    dayNumber: Int,
    isSelected: Boolean,
    isToday: Boolean,
    completedCount: Int,
    totalRoutines: Int,
    onClick: () -> Unit ,
) {
    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }

    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }


    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),

    ) {
        Text(
            text = dayNumber.toString(),
            color = textColor,
            fontSize = 14.sp,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
        )

        if (totalRoutines > 0) {
            // Progress indicator
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(4.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    )
            ) {
                if (completedCount > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(completedCount.toFloat() / totalRoutines)
                            .height(4.dp)
                            .background(
                                color = if (completedCount == totalRoutines)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                shape = MaterialTheme.shapes.small
                            )
                    )
                }
            }

            // Completion text
            if (totalRoutines > 0) {
                Text(
                    text = "$completedCount/$totalRoutines",
                    color = textColor.copy(alpha = 0.8f),
                    fontSize = 8.sp,
                    lineHeight = 8.sp
                )
            }
        }
    }
}

@Composable
fun DayPreviewCard(
    routineDay: RoutineDay?,
    selectedDate: LocalDate,
    onViewDay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable(onClick = onViewDay),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedDate.format(DateTimeFormatter.ofPattern("d, EEE, MMM ")),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onViewDay) {
                    Icon(Icons.Default.Edit, contentDescription = "View Day Details")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (routineDay != null && routineDay.routine.isNotEmpty()) {
                val completedRoutines = routineDay.routine.filter { routine ->
                    routineDay.routineDone.contains(routine.id.toString())
                }
                val pendingRoutines = routineDay.routine.filter { routine ->
                    !routineDay.routineDone.contains(routine.id.toString())
                }

                // Progress summary
                Text(
                    text = "Progress: ${completedRoutines.size}/${routineDay.routine.size} completed",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small
                        )
                ) {
                    val progress = if (routineDay.routine.size > 0)
                        completedRoutines.size.toFloat() / routineDay.routine.size
                    else 0f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = MaterialTheme.shapes.small
                            )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Completed routines preview
                if (completedRoutines.isNotEmpty()) {
                    Text(
                        text = "Completed:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    completedRoutines.take(3).forEach { routine ->
                        Text(
                            text = "✓ ${routine.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (completedRoutines.size > 3) {
                        Text(
                            text = "... and ${completedRoutines.size - 3} more",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                // Pending routines preview
                if (pendingRoutines.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pending:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    pendingRoutines.take(3).forEach { routine ->
                        Text(
                            text = "○ ${routine.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    if (pendingRoutines.size > 3) {
                        Text(
                            text = "... and ${pendingRoutines.size - 3} more",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                // Empty day state
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "No routines scheduled for this day",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tap to add routines",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun CalendarScreenPreview() {
    MaterialTheme {
        CalendarScreen(
            routineDayViewModel = mockRoutineDayViewModel,
            routineViewModel = mockRoutineViewModel
        )
    }
}


@Preview(showBackground = true )
@Composable
private fun PreviewDayPreview() {
    val routineDay  = RoutineDay(
        date = LocalDate.now() ,
        routine = listOf(
            Routine(
                name = "always look good",
                id = 1,
                description = "if you want to use people",
                reminder = LocalTime.of(9, 40)
            ) ,
            Routine(
                name = "tired the room",
                id = 1,
                description = "its make you think you are responsable",
                reminder = LocalTime.of(9, 40)
            )
        ) ,
        routineDone = listOf("tired the room")
    )
    DayPreviewCard(
        routineDay = routineDay ,
        selectedDate = LocalDate.now() ,
        onViewDay = {}
    )
}