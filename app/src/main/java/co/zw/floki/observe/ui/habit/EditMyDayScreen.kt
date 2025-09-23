package co.zw.floki.observe.ui.habit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Badge
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.zw.floki.observe.data.habits.Routine
import co.zw.floki.observe.data.habits.RoutineDay
import co.zw.floki.observe.data.habits.sampleRoutines
import co.zw.floki.observe.ui.theme.ObserveTheme
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    viewModel: HabitViewModel,
    onBack: () -> Unit
) {
    val allRoutines by viewModel.routines.collectAsState()
    val todayRoutineDay by viewModel.currentSelectedDay.collectAsState(RoutineDay(date = LocalDate.now()))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Today's Routines") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onBack()
                }
            ) {
                Icon(Icons.Default.Save, contentDescription = "Save")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (allRoutines.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No routines available",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Create routines first in the routines screen",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(allRoutines.toList()) { routine ->
                        val isSelected = todayRoutineDay!!.routine.any { it.name == routine.name }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isSelected){
                                        // remove it
                                        viewModel.updateSelectedDay(
                                            todayRoutineDay!!.copy(
                                                routine = todayRoutineDay!!.routine.filter { it.name != routine.name }
                                            )
                                        )
                                    }
                                    else {
                                        // add it
                                        viewModel.updateSelectedDay(
                                            todayRoutineDay!!.copy(
                                                routine = todayRoutineDay!!.routine + routine
                                            )
                                        )
                                    }
                                }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    if (checked){
                                        // add it
                                        viewModel.updateSelectedDay(
                                            todayRoutineDay!!.copy(
                                                routine = todayRoutineDay!!.routine + routine
                                            )
                                        )
                                    }
                                    else {
                                        // remove it
                                        viewModel.updateSelectedDay(
                                            todayRoutineDay!!.copy(
                                                routine = todayRoutineDay!!.routine.filter { it.name != routine.name }
                                            )
                                        )
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = routine.name,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                if (routine.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = routine.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            if (routine.weight > 0) {
                                Badge {
                                    Text("${routine.weight} pts")
                                }
                            }
                        }
                        HorizontalDivider(
                            color = DividerDefaults.color,
                            thickness = DividerDefaults.Thickness
                        )
                    }
                }
            }
        }
    }
}

/**
 * Helper function to handle routine selection/deselection logic
 */


@Preview
@Composable
fun PreviewEditDayScreen() {
    ObserveTheme {
        EditScreen(
            viewModel = mockHabitViewMode,
            onBack = {}
        )
    }
}

