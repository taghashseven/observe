package co.zw.floki.observe.ui.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.delay

@Composable
fun RoutineLauncherScreen() {
    val context = LocalContext.current
    val apps = remember { getInstalledApps(context) }

    // Atomic habits messages that will rotate
    val habitMessages = remember {
        listOf(
            "1% better every day",
            "Make it obvious, attractive, easy, satisfying",
            "Never miss twice",
            "Focus on systems, not goals",
            "Small habits make big differences",
            "Environment shapes behavior",
            "Track your habits",
            "Start with something so easy you can't say no"
        )
    }

    var currentMessageIndex by remember { mutableIntStateOf(0) }

    // Rotate messages every 30 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000L)
            currentMessageIndex = (currentMessageIndex + 1) % habitMessages.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1a1a1a))
            .padding(16.dp)
    ) {
        // Daily Focus Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2a2a2a))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Today's Focus",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = habitMessages[currentMessageIndex],
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF64B5F6),
                    fontStyle = FontStyle.Italic
                )

                // Quick habit tracker
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Daily Habits",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                SimpleHabitTracker()
            }
        }

        // Apps Grid with Routine Categories
        Text(
            text = "Routine Apps",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f)
        ) {
            items(apps.size) { index ->
                val app = apps[index]
                RoutineAppItem(app = app, context = context)
            }
        }
    }
}

@Composable
fun RoutineAppItem(app: ResolveInfo, context: Context) {
    val icon = app.loadIcon(context.packageManager).toBitmap().asImageBitmap()

    Card(
        modifier = Modifier
            .padding(4.dp)
            .clickable {
                val launchIntent = context.packageManager
                    .getLaunchIntentForPackage(app.activityInfo.packageName)
                launchIntent?.let {
                    it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(it)
                }
            },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2a2a2a))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                bitmap = icon,
                contentDescription = app.loadLabel(context.packageManager).toString(),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = app.loadLabel(context.packageManager).toString(),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SimpleHabitTracker() {
    val habits = remember {
        listOf(
            Habit("Morning Routine", false),
            Habit("Exercise", false),
            Habit("Read", false),
            Habit("Meditate", false)
        )
    }

    var habitState by remember { mutableStateOf(habits) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        habitState.forEachIndexed { index, habit ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (habit.completed) Color(0xFF4CAF50) else Color(0xFF555555))
                        .clickable {
                            habitState = habitState.toMutableList().also { list ->
                                list[index] = list[index].copy(completed = !list[index].completed)
                            }
                        }
                        .border(2.dp, Color(0xFF64B5F6), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (habit.completed) {
                        Text(
                            text = "✓",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = habit.name.split(" ").first(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

data class Habit(val name: String, var completed: Boolean)

// Helper extension function for bitmap conversion
fun Drawable.toBitmap(): Bitmap {
    if (this is BitmapDrawable) {
        return bitmap
    }

    val bitmap = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)

    return bitmap
}



fun getInstalledApps(context: Context): List<ResolveInfo> {
    val pm = context.packageManager
    val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    // Query apps
    return pm.queryIntentActivities(mainIntent, 0)
}

