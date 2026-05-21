//package com.android.eventeaseproject.receivers
//
//// CO2: AlarmManager + Pending Intents + BroadcastReceiver
//import android.app.NotificationChannel
//import android.app.NotificationManager
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.os.Build
//import androidx.core.app.NotificationCompat
//
//class AlarmReceiver : BroadcastReceiver() {
//    override fun onReceive(context: Context, intent: Intent) {
//        val eventTitle = intent.getStringExtra("event_title") ?: "Your Event"
//        showReminderNotification(context, eventTitle)
//    }
//
//    private fun showReminderNotification(context: Context, title: String) {
//        val channelId = "reminder_channel"
//        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
//
//
//
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            val channel = NotificationChannel(
//                channelId,
//                "Event Reminders",
//                NotificationManager.IMPORTANCE_HIGH
//            ).apply { description = "Reminders for upcoming events" }
//            manager.createNotificationChannel(channel)
//        }
//
//        val notification = NotificationCompat.Builder(context, channelId)
//            .setContentTitle("⏰ Upcoming Event Reminder")
//            .setContentText("\"$title\" is starting soon!")
//            .setSmallIcon(android.R.drawable.ic_dialog_info)
//            .setPriority(NotificationCompat.PRIORITY_HIGH)
//            .setAutoCancel(true)
//            .setDefaults(NotificationCompat.DEFAULT_ALL)
//            .build()
////            .setContentTitle("⏰ Upcoming Event Reminder")
////            .setContentText("\"$title\" is starting soon!")
////            .setSmallIcon(android.R.drawable.ic_dialog_info)
////            .setPriority(NotificationCompat.PRIORITY_HIGH)
////            .setAutoCancel(true)
////            .build()
//
//        manager.notify(System.currentTimeMillis().toInt(), notification)
//    }
//}


package com.android.eventeaseproject.receivers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.android.eventeaseproject.MainActivity
import com.android.eventeaseproject.R

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val eventTitle = intent.getStringExtra("event_title") ?: "Your Event"

        showReminderNotification(context, eventTitle)
    }

    private fun showReminderNotification(context: Context, title: String) {

        val channelId = "reminder_channel"

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Open app when notification clicked
        val openIntent = Intent(context, MainActivity::class.java)

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Notification Channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Event Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for upcoming events"
            }

            manager.createNotificationChannel(channel)
        }

        // Notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⏰ Upcoming Event Reminder")
            .setContentText("\"$title\" is starting soon!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent) // IMPORTANT
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
