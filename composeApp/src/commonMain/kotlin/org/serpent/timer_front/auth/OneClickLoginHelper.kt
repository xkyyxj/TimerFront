package org.serpent.timer_front.auth

sealed class OneClickLoginResult {
    data class Success(val verifyToken: String) : OneClickLoginResult()
    data class Failed(val code: Int, val message: String) : OneClickLoginResult()
    data object FallbackToSms : OneClickLoginResult()
    data object Cancelled : OneClickLoginResult()
}

expect object OneClickLoginHelper {
    fun init(accessKeyId: String, accessKeySecret: String)
    suspend fun startOneClickLogin(
        privacyPolicyUrl: String,
        timeout: Long = 5000
    ): OneClickLoginResult
}
