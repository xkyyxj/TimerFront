package org.serpent.timer_front.notification

expect object FocusServiceManager {
    fun startFocusService(type: String, initialTimeSeconds: Long)
    fun stopFocusService()
    fun updateTime(timeLeftSeconds: Long)
}
