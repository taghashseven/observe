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

@Composable
fun DayEdit(
    modifier: Modifier = Modifier ,
    routineDayViewModel: RoutineDayViewModel ,
    routineViewModel: RoutineViewModel ,
    dayTemplateViewModel: DayTemplateViewModel
) {

    val templates = dayTemplateViewModel.dayTemplates.collectAsState()
    val currentDay = routineDayViewModel.currentDay.collectAsState()
    val routines = routineViewModel.routines.collectAsState()
    val tabs = listOf("Routine" , "Template")
    val selectedTab = remember { mutableStateOf(1) }

    Column(
        modifier = modifier
            .padding(10.dp)
            .fillMaxSize()
    ) {

        // about the day
        Row {
            Text(
                currentDay.value.date.toString(),
                fontSize = 24.sp ,
                fontWeight = FontWeight.Light ,
            )

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = {
                    routineDayViewModel.insert(
                        currentDay.value
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Edit Day"
                )
            }
        }


        Divider()

        TabRow(selectedTabIndex = selectedTab.value) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    text = { Text(title) },
                    selected = selectedTab.value == index,
                    onClick = { selectedTab.value = index }
                )
            }
        }

        when (selectedTab.value) {
            // routines
            0 -> {
                LazyColumn {
                    items(routines.value) { routine ->
                        Card(
                            modifier = Modifier
                                .padding(10.dp)
                                .fillMaxWidth()
                        ) {
                            Row {
                                Checkbox(
                                    checked = routine.name in currentDay.value.routine.map { it.name } ,
                                    onCheckedChange = {
                                        if (it) {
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

                                Column {
                                    Text(routine.name, fontWeight = FontWeight.Bold)
                                    Text(routine.description)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn {
                    items(templates.value) { template ->
                        val routineName = template.routine.mapNotNull { id ->
                            routines.value.find { it.id == id }?.name
                        }
                        val dayRoutine = currentDay.value.routine.map { it.name }


                        Card(
                            modifier = Modifier
                                .padding(10.dp)
                                .fillMaxWidth()
                        ) {
                            Row {
                                Checkbox(
                                    checked = routineName.toSet().all { it in dayRoutine } ,
                                    onCheckedChange = {
                                        if (it) {
                                            val routine = routines.value.find {
                                                template.routine.contains(it.id)
                                            }?.let {
                                                routineDayViewModel.setCurrentDay(
                                                    currentDay.value.copy(
                                                        routine = (currentDay.value.routine + it).toSet().toList()
                                                    )
                                                )
                                            }

                                        }
                                        else {
                                            val routine = routines.value.find {
                                                template.routine.contains(it.id)
                                            }?.let{
                                                routineDayViewModel.setCurrentDay(
                                                    currentDay.value.copy(
                                                        routine = (currentDay.value.routine - it).toSet().toList()
                                                    )
                                                )
                                            }

                                        }
                                    }
                                )
                                Column {
                                    Text(template.name, fontWeight = FontWeight.Bold)
                                    Row {
                                        routineName.forEach {
                                            Text(it, modifier = Modifier.padding(5.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }


        //  templates
    }
}

@Preview(showBackground = true)
@Composable
private fun PrevDayEdit() {
    DayEdit(
        modifier = Modifier ,
        routineDayViewModel = mockRoutineDayViewModel ,
        routineViewModel = mockRoutineViewModel ,
        dayTemplateViewModel = mockDayTemplateViewModel
    )
}