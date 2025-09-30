package co.zw.floki.observe.ui.habit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import co.zw.floki.observe.data.habits.DayTemplate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayTemplateEditScreen(
    templateName: String? = null,
    onBack: () -> Unit,
    onSave: () -> Unit,
    viewModel: DayTemplateViewModel ,
    routineViewModel : RoutineViewModel  ,
) {
    val isEditing = templateName != null
    val currentTemplate by viewModel.currentTemplate.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var routines  = routineViewModel.routines.collectAsState()


    // Show snackbar for errors
    LaunchedEffect(uiState.eachTemplateError) {
        uiState.eachTemplateError[currentTemplate]?.let { error ->
            snackbarHostState.showSnackbar("Error: $error")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Template" else "New Template") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {  },
                        enabled = uiState.eachTemplateLoading.isEmpty()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
            }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (uiState.eachTemplateLoading.isEmpty()) {
                Button(
                    onClick = {
                        viewModel.insert(currentTemplate)
                        onBack()
                    },
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save")
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text("Save")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Template Name Field
                OutlinedTextField(
                    value = currentTemplate.name,
                    onValueChange = {
                        viewModel.setCurrentTemplate(currentTemplate.copy(name = it))
                    },
                    label = { Text("Template Name") },
                    placeholder = { Text("Enter template name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isEditing && uiState.eachTemplateLoading.isEmpty()
                )

                Spacer(modifier = Modifier.height(16.dp))


                // list routines
                LazyColumn {
                    items(routines.value) { routine ->
                        Card (
                            modifier = Modifier.fillMaxWidth()
                                .padding(vertical = 5.dp),
                            shape = RoundedCornerShape(5.dp)
                        ){
                            Row(
                                verticalAlignment = Alignment.CenterVertically ,
                            ){
                                Checkbox(
                                    checked = currentTemplate.routine.contains(routine.id),
                                    onCheckedChange = { value ->
                                        val updatedTemplate = if(value){
                                            currentTemplate.routine.plus(routine.id)
                                        }else{
                                            currentTemplate.routine.minus(routine.id)
                                        }
                                        viewModel.setCurrentTemplate(
                                            currentTemplate.copy(routine = updatedTemplate )
                                        )
                                    }
                                )
                               Column {
                                   Text(text = routine.name ,
                                       modifier = Modifier ,
                                       fontSize = 24.sp ,
                                       fontWeight = FontWeight.Bold ,
                                       fontStyle = FontStyle.Italic
                                   )
                                   Text(
                                       text = routine.description ,
                                       modifier = Modifier
                                   )
                               }
                            }
                        }
                    }
                }
            }

            // Loading Indicator
            if (uiState.eachTemplateLoading.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }


}

@Composable
private fun RoutineIdsList(
    routineIds: List<Long>,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        if (routineIds.isEmpty()) {
            Text(
                text = "No valid routine IDs entered",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                items(routineIds, key = { it }) { routineId ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Routine #$routineId",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "ID: $routineId",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun DayTemplateEditScreenPreview() {
    MaterialTheme {
        DayTemplateEditScreen(
            templateName = null,
            onBack = { },
            onSave = { } ,
            viewModel = mockDayTemplateViewModel ,
            routineViewModel = mockRoutineViewModel
        )
    }
}

@Preview
@Composable
fun DayTemplateEditScreenEditingPreview() {
    MaterialTheme {
        DayTemplateEditScreen(
            templateName = "Morning Routine",
            onBack = { },
            onSave = { } ,
            viewModel = mockDayTemplateViewModel ,
            routineViewModel = mockRoutineViewModel
        )
    }
}