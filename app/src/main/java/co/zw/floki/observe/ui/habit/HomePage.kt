package co.zw.floki.observe.ui.habit

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.data.habits.RoutineDay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToRoutines: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToAddRoutine: () -> Unit,
    onNavigateToToday: () -> Unit,
    routineViewModel: RoutineViewModel = viewModel(factory = RoutineViewModelFactory()),
    routineDayViewModel: RoutineDayViewModel = viewModel(factory = RoutineDayViewModelFactory())
) {
    val routines by routineViewModel.routines.collectAsState()
    val routineDays by routineDayViewModel.routineDays.collectAsState()
    val todayRoutine = routineDays.find { it.date == LocalDate.now() }



    LaunchedEffect(Unit) {
        // Set current day to today
        val today = RoutineDay(date = LocalDate.now(), routine = routines)
        routineDayViewModel.setCurrentDay(today)
    }

    Scaffold(

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Welcome Section
            WelcomeSection()

            Spacer(modifier = Modifier.height(24.dp))

            // Today's Progress
            TodayProgressSection(
                todayRoutine = todayRoutine,
                onNavigateToToday = onNavigateToToday
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Actions
            QuickActionsSection(
                onNavigateToRoutines = onNavigateToRoutines,
                onNavigateToCalendar = onNavigateToCalendar,
                onNavigateToAddRoutine = onNavigateToAddRoutine,
                onNavigateToToday = {
                    routineViewModel.navigateTo(RoutineScreen.DayView)
                } ,
                navigateTo = routineViewModel::navigateTo
            )


            Spacer(modifier = Modifier.height(24.dp))

            // Recent Activity
            RecentActivitySection(routineDays = routineDays)
        }
    }
}

@Composable
fun WelcomeSection() {
    val currentHour = LocalDate.now().atTime(java.time.LocalTime.now()).hour
    val greeting = when (currentHour) {
        in 5..11 -> "Good Morning"
        in 12..17 -> "Good Afternoon"
        in 18..21 -> "Good Evening"
        else -> "Good Night"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(4.dp))
            AtomicHabitsMotivation()

        }
    }
}

@Composable
fun AtomicHabitsMotivation() {
    val motivations = listOf(
        "You should be far more concerned with your current trajectory than with your current results.",
        "The most effective way to change your habits is to focus not on what you want to achieve, but on who you wish to become.",
        "Every day, in every way, I am getting better and better.",
        "The goal is not to read a book, the goal is to become a reader.",
        "True behavior change is identity change.",
        "The most practical way to change who you are is to change what you do.",
        "Your behaviors are usually a reflection of your identity.",
        "The real reason habits matter is because they can change your beliefs about yourself.",
        "The process of building habits is actually the process of becoming yourself.",
        "The biggest barrier to positive change at any level is identity conflict.",
        "Improvements are only temporary until they become part of who you are.",
        "The more you repeat a behavior, the more you reinforce the identity associated with that behavior.",
        "Your identity emerges out of your habits.",
        "Each habit not only gets results but also teaches you something far more important: to trust yourself.",
        "You start to believe you can actually accomplish these things.",
        "The focus should always be on becoming that type of person, not getting a particular outcome.",
        "Behavior that is incongruent with the self will not last.",
        "It is a simple two-step process: Decide the type of person you want to be. Prove it to yourself with small wins.",
        "Your identity is literally your 'repeated beingness'.",
        "The more deeply a thought or action is tied to your identity, the more difficult it is to change it.",
        "Progress requires unlearning. Becoming the best version of yourself requires you to continuously edit your beliefs.",
        "The ultimate form of intrinsic motivation is when a habit becomes part of your identity.",
        "It is one thing to say I'm the type of person who wants this. It's something very different to say I'm the type of person who is this.",
        "The biggest and most common mistake people make is not changing the underlying identity behind their habits.",
        "Your habits shape your identity, and your identity shapes your habits.",
        "The more you let a belief define you, the less capable you become of changing it.",
        "You are what you repeatedly do, and thus your identity is formed by your habits.",
        "The most powerful outcomes of any habit are the beliefs it instills in you.",
        "When your behavior and your identity are fully aligned, you are no longer pursuing behavior change.",
        "You are simply acting like the person you already believe yourself to be."
    )

    val randomMotivation = motivations.random()

    Text(
        text = randomMotivation,
        style = MaterialTheme.typography.bodyMedium,
        fontStyle = FontStyle.Italic,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .padding( vertical = 8.dp)
    )
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(100.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun QuickActionsSection(
    onNavigateToRoutines: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToAddRoutine: () -> Unit,
    onNavigateToToday: () -> Unit ,
    navigateTo : (RoutineScreen) -> Unit
) {
    Text(
        text = "Quick Actions",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp)
    )

    Spacer(modifier = Modifier.height(12.dp))

    LazyRow(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            QuickActionCard(
                title = "Today",
                icon = Icons.Default.Schedule,
                onClick = onNavigateToToday
            )
        }

        item {
            QuickActionCard(
                title = "My Routines",
                icon = Icons.Default.PlaylistAdd,
                onClick = onNavigateToRoutines
            )
        }
        item {
            QuickActionCard(
                title = "Calendar",
                icon = Icons.Default.CalendarMonth,
                onClick = onNavigateToCalendar
            )
        }
        item {
            QuickActionCard(
                title = "Add Routine",
                icon = Icons.Default.PlaylistAdd,
                onClick = onNavigateToAddRoutine
            )
        }

        item {
            QuickActionCard(
                title = "Templates",
                icon = Icons.Default.Schedule,
                onClick = {
                    navigateTo(RoutineScreen.TemplateList)
                }
            )
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .height(100.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TodayProgressSection(
    todayRoutine: RoutineDay?,
    onNavigateToToday: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onNavigateToToday),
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
                    text = "Today's Progress",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Today",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val totalRoutines = todayRoutine?.routine?.size ?: 0
            val completedRoutines = todayRoutine?.routineDone?.size ?: 0
            val progress = if (totalRoutines > 0) completedRoutines.toFloat() / totalRoutines else 0f

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small
                    )
            ) {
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

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$completedRoutines/$totalRoutines completed",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (totalRoutines == 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No routines scheduled for today",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun RecentActivitySection(routineDays: List<RoutineDay>) {
    val recentDays = routineDays
        .filter { it.routine.isNotEmpty() }
        .sortedByDescending { it.date }
        .take(5)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Recent Activity",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (recentDays.isEmpty()) {
                Text(
                    text = "No recent activity",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                recentDays.forEach { day ->
                    val completed = day.routineDone.size
                    val total = day.routine.size
                    val progress = if (total > 0) completed.toFloat() / total else 0f

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = day.date.format(DateTimeFormatter.ofPattern("MMM d")),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(progress * 100).toInt()}% completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        Text(
                            text = "$completed/$total",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}


@Preview
@Composable
private fun PreviewHomeScreen() {
    HomeScreen(
        onNavigateToRoutines = {},
        onNavigateToCalendar = {},
        onNavigateToAddRoutine = {},
        onNavigateToToday = {} ,
        routineViewModel = mockRoutineViewModel ,
        routineDayViewModel = mockRoutineDayViewModel
    )
}
