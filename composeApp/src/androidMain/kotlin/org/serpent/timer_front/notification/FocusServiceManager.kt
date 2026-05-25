package org.serpent.timer_front.notification

import android.content.Context
import android.content.Intent
import android.os.Build

actual object FocusServiceManager {
    private var appContext: Context? = null

    fun setContext(context: Context) {
        appContext = context.applicationContext
    }

    actual fun startFocusService(type: String, initialTimeSeconds: Long) {
        val context = appContext ?: return
        val intent = Intent(context, TimerForegroundService::class.java).apply {
            action = TimerForegroundService.ACTION_START
            putExtra(TimerForegroundService.EXTRA_TYPE, type)
            putExtra(TimerForegroundService.EXTRA_INITIAL_TIME, initialTimeSeconds)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    actual fun stopFocusService() {
        val context = appContext ?: return
        val intent = Intent(context, TimerForegroundService::class.java).apply {
            action = TimerForegroundService.ACTION_STOP
        }
        context.startService(intent)
    }

    actual fun updateTime(timeLeftSeconds: Long) {
        val context = appContext ?: return
        val intent = Intent(context, TimerForegroundService::class.java).apply {
            action = TimerForegroundService.ACTION_UPDATE
            putExtra(TimerForegroundService.EXTRA_TIME_LEFT, timeLeftSeconds)
        }
        context.startService(intent)
    }
}
