package org.serpent.timer_front.setting

interface AuthStorage {
    fun saveToken(token: String)
    fun getToken(): String?
    fun clearToken()
}