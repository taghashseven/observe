package co.zw.floki.observe.ui.habit

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TabRowDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import co.zw.floki.observe.data.habits.DayTemplate
import co.zw.floki.observe.data.habits.Routine


@Composable
fun DayEdit(
    modifier: Modifier = Modifier,
    routineDayViewModel: RoutineDayViewModel,
    routineViewModel: RoutineViewModel,
    dayTemplateViewModel: DayTemplateViewModel
) {

    val templates = dayTemplateViewModel.dayTemplates.collectAsState()
    val currentDay = routineDayViewModel.currentDay.collectAsState()
    val routines = routineViewModel.routines.collectAsState()
    val tabs = listOf("Routines", "Templates")
    val selectedTab = remember { mutableStateOf(0) }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {

        // Header section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentDay.value.date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        routineDayViewModel.insert(currentDay.value)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Save Day",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Tab section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                TabRow(
                    selectedTabIndex = selectedTab.value,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,


                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedTab.value == index) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            selected = selectedTab.value == index,
                            onClick = { selectedTab.value = index },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Content section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            when (selectedTab.value) {
                // Routines tab
                0 -> {
                    if (routines.value.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No routines available",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        ) {
                            items(routines.value) { routine ->
                                val isChecked = routine.name in currentDay.value.routine.map { it.name }

                                RoutineItem(
                                    routine = routine,
                                    isChecked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            routineDayViewModel.setCurrentDay(
                                                currentDay.value.copy(
                                                    routine = (currentDay.value.routine + routine).toSet().toList()
                                                )
                                            )
                                        } else {
                                            routineDayViewModel.setCurrentDay(
                                                currentDay.value.copy(
                                                    routine = (currentDay.value.routine - routine).toSet().toList()
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Templates tab
                1 -> {
                    if (templates.value.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No templates available",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 16.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        ) {
                            items(templates.value) { template ->
                                val routineNames = template.routine.mapNotNull { id ->
                                    routines.value.find { it.id == id }?.name
                                }
                                val dayRoutine = currentDay.value.routine.map { it.name }
                                val isChecked = routineNames.toSet().all { it in dayRoutine }

                                TemplateItem(
                                    template = template,
                                    routineNames = routineNames,
                                    isChecked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            routines.value
                                                .filter { template.routine.contains(it.id) }
                                                .forEach { routine ->
                                                    routineDayViewModel.setCurrentDay(
                                                        currentDay.value.copy(
                                                            routine = (currentDay.value.routine + routine).toSet().toList()
                                                        )
                                                    )
                                                }
                                        } else {
                                            routines.value
                                                .filter { template.routine.contains(it.id) }
                                                .forEach { routine ->
                                                    routineDayViewModel.setCurrentDay(
                                                        currentDay.value.copy(
                                                            routine = (currentDay.value.routine - routine).toSet().toList()
                                                        )
                                                    )
                                                }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineItem(
    routine: Routine,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isChecked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = routine.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (routine.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = routine.description,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateItem(
    template: DayTemplate,
    routineNames: List<String>,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = template.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (routineNames.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(

                        ) {
                            routineNames.forEach { routineName ->
                                Chip(
                                    label = routineName,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Chip(
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PrevDayEdit() {
    MaterialTheme {
        DayEdit(
            modifier = Modifier,
            routineDayViewModel = mockRoutineDayViewModel,
            routineViewModel = mockRoutineViewModel,
            dayTemplateViewModel = mockDayTemplateViewModel
        )
    }
}



