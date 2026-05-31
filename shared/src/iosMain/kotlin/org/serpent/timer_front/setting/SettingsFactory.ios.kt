package org.serpent.timer_front.setting

import com.russhwolf.settings.NSUserDefaultsSettings
import platform.Foundation.NSUserDefaults

actual object SettingsFactory {
    private val settings = NSUserDefaultsSettings(NSUserDefaults("auth"))

    actual fun saveToken(token: String) {
        settings.putString("TOKEN", token)
    }

    actual fun getToken(): String? {
        return settings.getStringOrNull("TOKEN")
    }

    actual fun clearToken() {
        settings.remove("TOKEN")
    }

    actual fun isLogged(): Boolean {
        return !getToken().isNullOrBlank()
    }

    actual fun saveDarkMode(enabled: Boolean) {
        settings.putBoolean("DARK_MODE", enabled)
    }

    actual fun isDarkMode(): Boolean {
        return settings.getBoolean("DARK_MODE", false)
    }

    actual fun saveThemeColor(colorHex: String) {
        settings.putString("THEME_COLOR", colorHex)
    }

    actual fun getThemeColor(): String? {
        return settings.getStringOrNull("THEME_COLOR")
    }

    actual fun saveAvatarUrl(url: String) {
        settings.putString("AVATAR_URL", url)
    }

    actual fun getAvatarUrl(): String? {
        return settings.getStringOrNull("AVATAR_URL")
    }
}
