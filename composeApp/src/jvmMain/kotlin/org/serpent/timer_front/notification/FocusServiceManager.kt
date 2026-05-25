package org.serpent.timer_front.notification

actual object FocusServiceManager {
    actual fun startFocusService(type: String, initialTimeSeconds: Long) = Unit
    actual fun stopFocusService() = Unit
    actual fun updateTime(timeLeftSeconds: Long) = Unit
}
