import UserNotifications

struct NotificationHelper {
    static func requestPermission() async -> Bool {
        do {
            return try await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge])
        } catch {
            return false
        }
    }

    static func scheduleTodoNotification(id: Int64, title: String, content: String, triggerAtMillis: Int64) {
        let center = UNUserNotificationCenter.current()
        let triggerDate = Date(timeIntervalSince1970: TimeInterval(triggerAtMillis) / 1000.0)

        guard triggerDate > Date() else { return }

        let trigger = UNCalendarNotificationTrigger(
            dateMatching: Calendar.current.dateComponents([.year, .month, .day, .hour, .minute], from: triggerDate),
            repeats: false
        )

        let notificationContent = UNMutableNotificationContent()
        notificationContent.title = title
        notificationContent.body = content
        notificationContent.sound = .default

        let request = UNNotificationRequest(
            identifier: "todo_\(id)",
            content: notificationContent,
            trigger: trigger
        )

        center.add(request)
    }

    static func cancelNotification(id: Int64) {
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: ["todo_\(id)"])
    }
}
