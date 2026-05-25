package org.serpent.timer_front.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import org.serpent.timer_front.MainActivity

class TodoNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("TODO_ID", 0L)
        val title = intent.getStringExtra("TODO_TITLE") ?: "待办提醒"
        val content = intent.getStringExtra("TODO_CONTENT") ?: "您有一个待办事项即将到期"

        showNotification(context, id, title, content)
    }

    private fun showNotification(context: Context, id: Long, title: String, content: String) {
        val notificationIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 
            id.toInt(), 
            notificationIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, "TODO_CHANNEL")
            .setSmallIcon(android.R.drawable.ic_dialog_info) // 使用系统默认图标
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(id.toInt(), builder.build())
    }
}
