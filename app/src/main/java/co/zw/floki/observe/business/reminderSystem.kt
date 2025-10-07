package co.zw.floki.observe.business

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import co.zw.floki.observe.App
import co.zw.floki.observe.data.habits.NotificationHelper
import co.zw.floki.observe.util.getAlarmTime
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.Calendar
import java.util.concurrent.TimeUnit

// broadcast receiver

class AlarmReceiver : BroadcastReceiver()  {

    override fun onReceive(context: Context?, intent: Intent?) {
        // just send a notification just said i have received the alarm
        Log.d("testAlarm" , "Alarm Received")
        val worker = OneTimeWorkRequestBuilder<DayPlanner>().build()
        WorkManager.getInstance(context!!).enqueue(worker)
    }
}


class DayPlanner (
    applicationContext : Context ,
    params : WorkerParameters
) : CoroutineWorker (applicationContext , params){

    suspend fun setAlarmForTomorrow(){

        val time = getAlarmTime(applicationContext)
            .first()

        time?.let {
            AlarmSchedulerHelper.setAlarm(applicationContext , time)
        }

    }


    override suspend fun doWork(): Result {
        // get the day
        // get all the routines that has reminder set
        // for each of that routine set a worker at that time

        Log.d("testAlarm" ,"day planner in action ")
        setAlarmForTomorrow()
        return try {
            // --- Your existing logic is now inside the try block ---
            val day = App.database.routineDayDao().getDay(LocalDate.now())


            day?.let {
                val routines = it.routine.filter { it.reminder != null }
                routines.forEach { routine ->
                    // set a worker at that time
                    val data = Data.Builder()
                        .putString("routineName", routine.name)
                        .build()

                    // seting the time day from now
                    val calender = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, routine.reminder!!.hour)
                        set(Calendar.MINUTE, routine.reminder.minute)
                    }

                    // Make sure the delay is not negative
                    val delayMillis = calender.timeInMillis - Calendar.getInstance().timeInMillis
                    if (delayMillis > 0) {
                        Log.d("DayPlanner", "Setting worker for ${routine.name} at ${delayMillis}ms from now")

                        val worker = OneTimeWorkRequestBuilder<RoutineReminderWorker>()
                            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                            .setInputData(data)
                            .build()

                        WorkManager.getInstance(applicationContext).enqueue(worker)
                    } else {
                        Log.w("DayPlanner", "Reminder time for ${routine.name} is in the past. Skipping.")
                    }
                }
            }
            // --- End of your logic ---

            Log.d("DayPlanner", "DayPlanner finished successfully.")
            Result.success()

        } catch (e: Exception) {
            // This is the crucial part!
            Log.e("DayPlanner", "Error in DayPlanner doWork", e)
            // You can return failure, or retry if it's a recoverable error
            Result.failure()
        }


    }

}

class RoutineReminderWorker (
    applicationContext : Context ,
    params: WorkerParameters
) : CoroutineWorker(applicationContext , params) {

    override suspend fun doWork(): Result {

        // get the day
        // get the routine that match the name given in the input data
        // check if the routine is not done
        // set a notification that is routine specif

        val getRoutineName = inputData.getString("routineName")
        val day = App.database.routineDayDao().getDay(LocalDate.now())

        if(day == null) return Result.failure()

        val routine = day.routine.find { it.name == getRoutineName }

        if(routine == null) return Result.failure()

        if(day.routineDone.contains(routine.name)) return Result.success()

        // set notificaiton

        NotificationHelper.postRoutineNotification(
            context = applicationContext ,
            title = routine.name,
            message = "You have a routine that needs to be done" ,
            notificationId = routine.id.toInt()
        )

        return Result.success()

    }

}