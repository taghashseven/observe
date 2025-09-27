package co.zw.floki.observe

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import co.zw.floki.observe.data.habits.NotificationHelper
import org.jetbrains.annotations.TestOnly

@Composable
fun TestOnly(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val id = remember {
        mutableStateOf(2)
    }
    // should test notification
    Column (
        modifier.padding(5.dp)
    ){
        Button(
            onClick = {
            }
        ) {
            Text("Show Notification")
        }


        Button(
            onClick = {

                id.value = id.value + 1
            }
        ) {
            Text("buttons")
        }
    }
}
