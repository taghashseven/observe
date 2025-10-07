package co.zw.floki.observe.ui.habit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.zw.floki.observe.business.AlarmSchedulerHelper
import co.zw.floki.observe.util.getAlarmTime
import co.zw.floki.observe.util.saveAlarmTime
import kotlinx.coroutines.launch
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Current saved alarm time
    val setTimeFlow = remember { getAlarmTime(context) }
    val setTime = setTimeFlow.collectAsState(initial = null)

    // Time picker state
    val showTimePicker = remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(
        initialHour = LocalTime.now().hour,
        initialMinute = LocalTime.now().minute
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Alarm Settings",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "Alarm at:",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = setTime.value?.toString() ?: "Not set",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Button(
            onClick = { showTimePicker.value = true },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Set Time")
        }
    }

    // Time picker dialog
    AnimatedVisibility(showTimePicker.value) {
        Surface(
            tonalElevation = 6.dp,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "Pick Alarm Time",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )

                TimePicker(
                    state = timePickerState,
                    modifier = Modifier.padding(16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { showTimePicker.value = false }
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = "Cancel")
                        Spacer(Modifier.width(8.dp))
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val pickedTime = LocalTime.of(
                                timePickerState.hour,
                                timePickerState.minute
                            )
                            coroutineScope.launch {
                                saveAlarmTime(context, pickedTime)
                                AlarmSchedulerHelper.setAlarm(
                                    context,
                                    pickedTime
                                )
                            }
                            showTimePicker.value = false
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                        Spacer(Modifier.width(8.dp))
                        Text("Save")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSettingsPage() {
    MaterialTheme {
        SettingsPage()
    }
}
