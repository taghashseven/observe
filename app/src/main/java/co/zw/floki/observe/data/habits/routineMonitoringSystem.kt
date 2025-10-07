package co.zw.floki.observe.data.habits

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import co.zw.floki.observe.App
import co.zw.floki.observe.util.getAlarmTimeBlocking
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.concurrent.TimeUnit

// the system should run every 5 am
// so i have to make the alarm run every day

class DailyAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val worker = OneTimeWorkRequestBuilder<DailyWorker>()
            .build()
        WorkManager.getInstance(context).enqueue(worker)

        // schedule for tomorrow

    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Make sure this is the boot completed action
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            DailyAlarmScheduler.scheduleAlarm(context)
        }
    }
}


object DailyAlarmScheduler {

    // this only schedule the alarm

    fun scheduleAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val alarmPermission = context.checkSelfPermission("android.permission.SCHEDULE_EXACT_ALARM") == PackageManager.PERMISSION_GRANTED

        val intent = Intent(context, DailyAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmTime = getAlarmTimeBlocking(context)

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarmTime?.hour ?: 5)
            set(Calendar.MINUTE, alarmTime?.minute ?: 0)
            set(Calendar.SECOND, 0 )
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        if (alarmPermission) {
            if (alarmManager.canScheduleExactAlarms()) {
                // Safe to schedule exact alarm
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                // Fallback: use inexact alarm
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        }
    }
}


// work manager
class DailyWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = coroutineScope {
        try {
            // Your coroutine-based task here
            val today = App.database.routineDayDao()
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}

class RoutineWorker(context : Context , params : WorkerParameters) : CoroutineWorker(context , params){

    override suspend fun doWork(): Result {
        val routineName = inputData.getString("routineId")
        val day = App.database.routineDayDao()

        return Result.success()
    }

}

