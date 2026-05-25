package org.serpent.timer_front.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import org.serpent.timer_front.MainActivity
import org.serpent.timer_front.R

class TimerForegroundService : Service() {

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val ACTION_UPDATE = "ACTION_UPDATE"

        const val EXTRA_TYPE = "EXTRA_TYPE"
        const val EXTRA_INITIAL_TIME = "EXTRA_INITIAL_TIME"
        const val EXTRA_TIME_LEFT = "EXTRA_TIME_LEFT"

        const val TYPE_POMODORO = "POMODORO"
        const val TYPE_STOPWATCH = "STOPWATCH"

        private const val CHANNEL_ID = "FOCUS_TIMER_CHANNEL"
        private const val NOTIFICATION_ID = 1001
    }

    private var currentType: String = TYPE_POMODORO
    private var baseSeconds: Long = 0
    private var startAtMillis: Long = 0L

    private val handler = Handler(Looper.getMainLooper())
    private var isTicking: Boolean = false
    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isTicking) return
            val displaySeconds = computeDisplaySeconds()
            updateNotification(displaySeconds)
            if (currentType == TYPE_POMODORO && displaySeconds <= 0L) {
                stopForeground(true)
                stopSelf()
                return
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                currentType = intent.getStringExtra(EXTRA_TYPE) ?: TYPE_POMODORO
                baseSeconds = intent.getLongExtra(EXTRA_INITIAL_TIME, 0L)
                startAtMillis = System.currentTimeMillis()
                val displaySeconds = computeDisplaySeconds()
                startForeground(NOTIFICATION_ID, createNotification(displaySeconds))
                startTicker()
            }
            ACTION_UPDATE -> {
                baseSeconds = intent.getLongExtra(EXTRA_TIME_LEFT, baseSeconds)
                startAtMillis = System.currentTimeMillis()
                updateNotification(computeDisplaySeconds())
            }
            ACTION_STOP -> {
                stopTicker()
                stopForeground(true)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopTicker()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "专注计时提醒",
                NotificationManager.IMPORTANCE_LOW // 使用 LOW 避免每次更新都发出响声
            ).apply {
                description = "展示番茄钟或正计时的实时进度"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(displaySeconds: Long): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val remoteViews = RemoteViews(packageName, R.layout.notification_focus_timer).apply {
            setTextViewText(R.id.tv_title, notificationTitle())
            setTextViewText(R.id.tv_time, formatTime(displaySeconds))
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setCustomContentView(remoteViews)
            .setCustomBigContentView(remoteViews)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // 锁屏可见
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateNotification(displaySeconds: Long) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification(displaySeconds))
    }

    private fun startTicker() {
        if (isTicking) return
        isTicking = true
        handler.removeCallbacks(tickRunnable)
        handler.post(tickRunnable)
    }

    private fun stopTicker() {
        isTicking = false
        handler.removeCallbacks(tickRunnable)
    }

    private fun computeDisplaySeconds(): Long {
        val elapsedSeconds = ((System.currentTimeMillis() - startAtMillis) / 1000L).coerceAtLeast(0L)
        return if (currentType == TYPE_POMODORO) {
            (baseSeconds - elapsedSeconds).coerceAtLeast(0L)
        } else {
            baseSeconds + elapsedSeconds
        }
    }

    private fun notificationTitle(): String {
        return if (currentType == TYPE_POMODORO) "番茄专注" else "正计时"
    }

    private fun formatTime(seconds: Long): String {
        val m = seconds / 60
        val s = seconds % 60
        return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    }
}
