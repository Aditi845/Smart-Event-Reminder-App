package com.android.eventeaseproject.utils

// CO3: Notification channels + implementation
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.android.eventeaseproject.receivers.AlarmReceiver
import com.android.eventeaseproject.workers.EventReminderWorker
import java.util.concurrent.TimeUnit

const val CHANNEL_EVENTS = "event_channel"
const val CHANNEL_REMINDERS = "reminder_channel"

fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(NotificationManager::class.java)

        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_EVENTS, "Event Updates", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Notifications when events are added or edited" }
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, "Event Reminders", NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Reminders before events start" }
        )
    }
}

fun showEventSavedNotification(context: Context, eventTitle: String) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val notification = NotificationCompat.Builder(context, CHANNEL_EVENTS)
        .setContentTitle("✅ Event Saved!")
        .setContentText("\"$eventTitle\" has been added to your schedule.")
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()
    manager.notify(System.currentTimeMillis().toInt(), notification)
}

// CO2: AlarmManager scheduling
fun scheduleAlarmReminder(context: Context, eventTitle: String, triggerAtMillis: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, AlarmReceiver::class.java).apply {
        putExtra("event_title", eventTitle)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        eventTitle.hashCode(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    } else {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }
}

// CO2: WorkManager scheduling
fun scheduleWorkManagerReminder(context: Context, eventTitle: String, delayMinutes: Long = 1) {
    val data = workDataOf("event_title" to eventTitle)
    val request = OneTimeWorkRequestBuilder<EventReminderWorker>()
        .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
        .setInputData(data)
        .build()
    WorkManager.getInstance(context).enqueue(request)
}
