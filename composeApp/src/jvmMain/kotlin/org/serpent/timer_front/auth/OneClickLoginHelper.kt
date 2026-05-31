package org.serpent.timer_front.auth

actual object OneClickLoginHelper {
    actual fun init(accessKeyId: String, accessKeySecret: String) = Unit

    actual suspend fun startOneClickLogin(
        privacyPolicyUrl: String,
        timeout: Long
    ): OneClickLoginResult = OneClickLoginResult.FallbackToSms
}
