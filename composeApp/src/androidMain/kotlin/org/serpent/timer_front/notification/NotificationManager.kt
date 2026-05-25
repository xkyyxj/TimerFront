package org.serpent.timer_front.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.app.NotificationManager as AndroidNotificationManager

actual object NotificationManager {
    private var appContext: Context? = null

    fun setContext(context: Context) {
        appContext = context.applicationContext
        createNotificationChannel()
    }

    actual fun init() {
        // Handled by setContext in Android
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Todo Notifications"
            val descriptionText = "Notifications for upcoming todo items"
            val importance = AndroidNotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("TODO_CHANNEL", name, importance).apply {
                description = descriptionText
            }
            val notificationManager =
                appContext?.getSystemService(Context.NOTIFICATION_SERVICE) as AndroidNotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    actual fun scheduleTodoNotification(id: Long, title: String, content: String, triggerAtMillis: Long) {
        val context = appContext ?: return
        val intent = Intent(context, TodoNotificationReceiver::class.java).apply {
            putExtra("TODO_ID", id)
            putExtra("TODO_TITLE", title)
            putExtra("TODO_CONTENT", content)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    actual fun cancelTodoNotification(id: Long) {
        val context = appContext ?: return
        val intent = Intent(context, TodoNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
        }
    }
}
