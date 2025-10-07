    package co.zw.floki.observe.business

    import android.app.AlarmManager
    import android.app.PendingIntent
    import android.content.Context
    import android.content.Intent
    import android.util.Log
    import java.time.LocalTime
    import java.util.Calendar

    object AlarmSchedulerHelper {

        fun setAlarm(context : Context, time : LocalTime) {

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, time.hour)
                set(Calendar.MINUTE, time.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if(calendar.timeInMillis < System.currentTimeMillis()) {
                Log.d("testAlarm" , "Alarm set for ${time.hour}:${time.minute} is in the past")
                calendar.add(Calendar.DAY_OF_MONTH , 1)

            }


            try {
                if(alarmManager.canScheduleExactAlarms()){
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                    Log.d("testAlarm" , "Alarm set for ${time.hour}:${time.minute} successfully")
                }
                else {
                    Log.d("testAlarm" , "Alarm set for ${time.hour}:${time.minute} failed")
                }

            }
            catch (e : Exception) {
                Log.d("testAlarm" , "Alarm set for ${time.hour}:${time.minute} failed")
                Log.d("testAlarm" , e.toString() )

            }

        }

    }