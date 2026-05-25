package org.serpent.timer_front.notification

expect object NotificationManager {
    fun init()
    fun scheduleTodoNotification(id: Long, title: String, content: String, triggerAtMillis: Long)
    fun cancelTodoNotification(id: Long)
}
