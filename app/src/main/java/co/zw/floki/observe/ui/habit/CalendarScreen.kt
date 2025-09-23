package co.zw.floki.observe.ui.habit

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineDay
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    habitViewModel: HabitViewModel = viewModel()
) {
    // Get the current state from the view model
    val uiState by habitViewModel.uiState.collectAsState()
    val routineDays by habitViewModel.routineDays.collectAsState()

    // State for the currently selected date
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    // Find the routine day for the selected date, if it exists
    val selectedRoutineDay = routineDays.find { it.date == selectedDate } ?: RoutineDay(
        date = selectedDate,
        routine = emptyList()
    )

    // Handle back navigation
    BackHandler {
        habitViewModel.onBackButton()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top app bar
        TopAppBar(
            title = { Text("Calendar") },
            navigationIcon = {
                IconButton(onClick = { habitViewModel.onBackButton() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
        )

        // Calendar section (purple in the image)
        Card(
            modifier = Modifier
                .fillMaxWidth() ,
            colors = CardDefaults.cardColors(containerColor = Color(0xFF9C27B0)), // Purple
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                Text(
                    text = "calendar",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Calendar implementation
                CalendarView(
                    selectedDate = selectedDate,
                    onDateSelected = { date ->
                        selectedDate = date
                    },
                    routineDays = routineDays
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        RoutineDayPreview(
            routineDay = selectedRoutineDay ,
            onClick = {
                habitViewModel.setCurrentSelectedDay(selectedRoutineDay)
                habitViewModel.navTo(RoutineScreen.MyDayScreen)
                Log.d("selected day " , selectedDate.toString())
            }
        )

    }
}

@Preview
@Composable
fun CalendarScreenPreview() {
    CalendarScreen()
}

@Composable
fun CalendarView(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    routineDays: List<RoutineDay>,
    modifier: Modifier = Modifier
) {
    val currentMonth = remember { mutableStateOf(YearMonth.now()) }
    val daysInMonth = remember(currentMonth.value) {
        currentMonth.value.atEndOfMonth().dayOfMonth
    }
    val firstDayOfMonth = remember(currentMonth.value) {
        currentMonth.value.atDay(1).dayOfWeek.value % 7
    }

    Column(
        modifier = modifier
    ) {
        // Month and year header with navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                currentMonth.value = currentMonth.value.minusMonths(1)
            }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Previous month",
                    tint = Color.White
                )
            }

            Text(
                text = currentMonth.value.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = {
                currentMonth.value = currentMonth.value.plusMonths(1)
            }) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Next month",
                    tint = Color.White
                )
            }
        }

        // Days of the week header
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            days.forEach { day ->
                Text(
                    text = day,
                    color = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Calendar grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Empty cells for days before the first day of the month
            items(firstDayOfMonth) {
                Box(modifier = Modifier.padding(4.dp))
            }

            // Days of the month
            items(daysInMonth) { index ->
                val day = index + 1
                val date = currentMonth.value.atDay(day)
                val routineDay = routineDays.find { it.date == date }
                val hasRoutines = routineDay != null
                val isSelected = date == selectedDate
                val isToday = date == LocalDate.now()

                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .aspectRatio(1f)
                        .clickable { onDateSelected(date) }
                        .background(
                            color = when {
                                isSelected -> Color.White
                                hasRoutines -> Color(0xFFE1BEE7) // Light purple
                                else -> Color.Transparent
                            },
                            shape = CircleShape
                        )
                        .border(
                            width = if (isToday) 2.dp else 0.dp,
                            color = Color.White,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = day.toString(),
                            color = when {
                                isSelected -> Color(0xFF3F51B5) // Purple
                                else -> Color.White
                            },
                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                        )

                        // Show a dot if there are routines for this day
                        if (hasRoutines && !isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(Color.White, shape = CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalendarViewPreview() {
    val sampleRoutineDays = listOf(
        RoutineDay(date = LocalDate.now().plusDays(2), routine = listOf(Routine(name = "Exercise"))),
        RoutineDay(date = LocalDate.now().minusDays(1), routine = listOf(Routine(name = "Read")))
    )
    CalendarView(selectedDate = LocalDate.now(), onDateSelected = {}, routineDays = sampleRoutineDays)
}


@Composable
fun RoutineDayPreview(
    routineDay: RoutineDay,
    modifier: Modifier = Modifier ,
    onClick : (routineDay : RoutineDay) -> Unit = {}
) {
    Card(
        modifier.padding(5.dp)
    ) {
        Column(
            modifier = modifier.fillMaxWidth()
                .clickable { onClick(routineDay) },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${routineDay.date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                // Progress indicator
            LinearProgressIndicator(
                progress = if (routineDay.routine.isNotEmpty()) {
                    routineDay.routineDone.size.toFloat() / routineDay.routine.size
                } else {
                    0f
                },
                modifier = Modifier
                    .width(100.dp)
                    .height(8.dp),
                color = Color(0xFF4CAF50), // Green
            )

                Text(
                    text = "${routineDay.routineDone.size}/${routineDay.routine.size}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            if (routineDay.routine.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventBusy,
                            contentDescription = "No routines",
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No routines scheduled",
                            color = Color.White
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(routineDay.routine) { routine ->
                        RoutineItem(routine = routine)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun RoutineDayPreviewPreview() {
    val sampleRoutineDay = RoutineDay(
        date = LocalDate.now(),
        routine = listOf(Routine(name = "Morning Jog"), Routine(name = "Read a book")),
        routineDone = listOf("Morning Jog")
    )
    RoutineDayPreview(routineDay = sampleRoutineDay)
}

@Composable
fun RoutineItem(
    routine: Routine,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // We'll use toString() for the routine since we don't know its structure
            Text(
                text = routine.name ,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview
@Composable
fun RoutineItemPreview() {
    val sampleRoutine = Routine(name = "Workout", description = "30 min cardio", weight = 3)
    RoutineItem(routine = sampleRoutine)
}