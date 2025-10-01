package co.zw.floki.observe.ui.test

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.zw.floki.observe.business.AlarmSchedulerHelper
import co.zw.floki.observe.ui.habit.TimePickerDialog
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestAlarm  (modifier: Modifier = Modifier) {
    Scaffold (
        modifier = modifier

    ){
        val context = LocalContext.current
        val showTimPicker = remember { mutableStateOf(false) }
        val timePickerState = rememberTimePickerState()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally ,
            modifier = Modifier.padding(it).fillMaxSize()
        ) {
            Text(text = "alarm testing")


            Text(text = "Set at : ${timePickerState.hour}:${timePickerState.minute}")

            Button(
                onClick = {
                    showTimPicker.value = true
                }
            ) {
                Text(text = "set time")
            }

            // time picker
            AnimatedVisibility(showTimPicker.value) {

                Column (
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(
                        state = timePickerState
                    )

                    Button(
                        onClick = {showTimPicker.value = false}
                    ) {
                        Text("dismiss")
                    }
                }

            }

            Row (
                verticalAlignment = Alignment.CenterVertically ,
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 5.dp)

            ){
                IconButton(

                    onClick = {
                        Log.d("testAlarm" , "Alarm set for ${timePickerState.hour}:${timePickerState.minute}")
                        AlarmSchedulerHelper.setAlarm(
                            context = context ,
                            time = LocalTime.of(timePickerState.hour , timePickerState.minute)
                        )

                        Toast.makeText(
                            context ,
                            "Alarm set for ${timePickerState.hour}:${timePickerState.minute}" ,
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.d("testAlarm" , "Alarm set for ${timePickerState.hour}:${timePickerState.minute}")
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.AlarmOn ,
                        contentDescription = "set alarm"
                    )
                }
                Text(text = "set alarm" , modifier.padding(end = 10.dp))
            }
        }
    }
}


@Preview
@Composable
private fun PreviewTestAlar() {
    TestAlarm()
}