package org.serpent.timer_front.notification

actual object NotificationManager {
    actual fun init() = Unit

    actual fun scheduleTodoNotification(id: Long, title: String, content: String, triggerAtMillis: Long) = Unit

    actual fun cancelTodoNotification(id: Long) = Unit
}
