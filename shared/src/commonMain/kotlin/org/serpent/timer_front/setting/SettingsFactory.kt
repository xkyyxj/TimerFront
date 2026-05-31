package org.serpent.timer_front.setting

/**
 * 认证管理类，负责 JWT Token 的存储与读取
 */
expect object SettingsFactory {
    fun saveToken(token: String)
    fun getToken(): String?
    fun clearToken()
    fun isLogged(): Boolean

    // 外观设置相关
    fun saveDarkMode(enabled: Boolean)
    fun isDarkMode(): Boolean
    fun saveThemeColor(colorHex: String)
    fun getThemeColor(): String?

    // 头像URL
    fun saveAvatarUrl(url: String)
    fun getAvatarUrl(): String?
}
