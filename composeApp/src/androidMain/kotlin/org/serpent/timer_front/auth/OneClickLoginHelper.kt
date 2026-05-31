package org.serpent.timer_front.auth

import android.app.Activity
import android.content.Context
import com.mobile.auth.gatewayauth.PhoneNumberAuthHelper
import com.mobile.auth.gatewayauth.ResultCode
import com.mobile.auth.gatewayauth.TokenResultListener
import com.mobile.auth.gatewayauth.model.TokenRet
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

actual object OneClickLoginHelper {
    private var appContext: Context? = null
    private var phoneNumberAuthHelper: PhoneNumberAuthHelper? = null
    private var currentActivity: Activity? = null

    fun setContext(context: Context) {
        appContext = context.applicationContext
    }

    fun setActivity(activity: Activity) {
        currentActivity = activity
    }

    actual fun init(accessKeyId: String, accessKeySecret: String) {
        val context = appContext ?: return
        phoneNumberAuthHelper = PhoneNumberAuthHelper.getInstance(context, object : TokenResultListener {
            override fun onTokenSuccess(ret: String?) {}
            override fun onTokenFailed(ret: String?) {}
        })
        phoneNumberAuthHelper?.getReporter()?.setLoggerEnable(true)
        phoneNumberAuthHelper?.setAuthSDKInfo(accessKeySecret)
    }

    actual suspend fun startOneClickLogin(
        privacyPolicyUrl: String,
        timeout: Long
    ): OneClickLoginResult = suspendCancellableCoroutine { cont ->
        val helper = phoneNumberAuthHelper ?: run {
            cont.resume(OneClickLoginResult.FallbackToSms)
            return@suspendCancellableCoroutine
        }
        val activity = currentActivity ?: run {
            cont.resume(OneClickLoginResult.FallbackToSms)
            return@suspendCancellableCoroutine
        }

        val authListener = object : TokenResultListener {
            override fun onTokenSuccess(s: String?) {
                if (!cont.isActive) return
                try {
                    val tokenRet = TokenRet.fromJson(s)
                    if (ResultCode.CODE_START_AUTHPAGE_SUCCESS == tokenRet.code) {
                        // 授权页唤起成功，等待用户操作
                        return
                    }
                    if (ResultCode.CODE_SUCCESS == tokenRet.code && !tokenRet.token.isNullOrEmpty()) {
                        helper.setAuthListener(null)
                        cont.resume(OneClickLoginResult.Success(tokenRet.token))
                    }
                } catch (e: Exception) {
                    if (cont.isActive) {
                        cont.resume(OneClickLoginResult.Failed(-1, e.message ?: "解析失败"))
                    }
                }
            }

            override fun onTokenFailed(s: String?) {
                if (!cont.isActive) return
                try {
                    val tokenRet = TokenRet.fromJson(s)
                    val result = when (tokenRet.code) {
                        ResultCode.CODE_ERROR_USER_CANCEL -> OneClickLoginResult.Cancelled
                        else -> OneClickLoginResult.FallbackToSms
                    }
                    helper.setAuthListener(null)
                    helper.quitLoginPage()
                    cont.resume(result)
                } catch (e: Exception) {
                    helper.setAuthListener(null)
                    cont.resume(OneClickLoginResult.FallbackToSms)
                }
            }
        }

        helper.setAuthListener(authListener)
        helper.checkEnvAvailable()

        val uiConfig = com.mobile.auth.gatewayauth.AuthUIConfig.Builder()
            .setPrivacyBefore("已阅读并同意")
            .setAppPrivacyOne("《用户协议》", privacyPolicyUrl)
            .setAppPrivacyTwo("《隐私政策》", privacyPolicyUrl)
            .setSwitchAccHidden(true)
            .setNavHidden(true)
            .setLightColor(true)
            .create()

        helper.setAuthUIConfig(uiConfig)
        helper.getLoginToken(activity, timeout.toInt())
    }
}
