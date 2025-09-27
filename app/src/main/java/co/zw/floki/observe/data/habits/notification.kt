package co.zw.floki.observe.data.habits

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import co.zw.floki.observe.R

object NotificationHelper {

    val routineChannelId = "routine"


    fun postRoutineNotification (context : Context , title : String , message : String , notificationId : Int = 1 ){
        createRoutineChannel(context)
        val notification = NotificationCompat.Builder(context, routineChannelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(R.drawable.place_holder, "Open", null)
            .addAction(R.drawable.place_holder, "Done", null)
            .build()

        val notificationPermission = context.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED

        if(notificationPermission) {
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, notification)
            }
        }
    }


    private fun createNotificationChannel(
        context: Context,
        channelId: String ,
        channelName: String ,
        channelDesc: String
    ) {

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(channelId) == null) {

            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDesc
                vibrationPattern = longArrayOf(0, 500, 250, 500)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                enableLights(true)
                setBypassDnd(true)
                importance = NotificationManager.IMPORTANCE_HIGH
            }

            val manager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

    }

    private fun createRoutineChannel(context: Context ) {
        val channelName = "Routine Notifications"
        val channelDescription = "Notifications for scheduled routines"

        createNotificationChannel(
            context = context,
            channelId = routineChannelId,
            channelName = channelName,
            channelDescription
        )

    }

}
