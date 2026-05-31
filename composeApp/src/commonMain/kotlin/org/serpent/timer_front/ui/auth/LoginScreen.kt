package org.serpent.timer_front.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.serpent.timer_front.auth.OneClickLoginHelper
import org.serpent.timer_front.auth.OneClickLoginResult
import org.serpent.timer_front.net.NetService
import org.serpent.timer_front.user.entity.UserLoginDTO
import org.serpent.timer_front.user.entity.LoginTokenResponseDTO
import org.serpent.timer_front.common.entity.CommonResponseDTO
import org.serpent.timer_front.setting.SettingsFactory
import org.serpent.timer_front.ui.common.Loading
import kotlinx.coroutines.launch

suspend fun requestLoginCode(phoneNumber: String) {
    val url = "/api/auth/fetchVerifyCode"
    try {
        val response = NetService.post<CommonResponseDTO<Map<String, String>>, Map<String, String>>(
            url = url,
            // 默认验证码登录 TODO -- 其他的后面再支持吧
            body = mapOf("phone" to phoneNumber, "loginType" to "1")
        )
        var dataMap = response.data
        if (dataMap != null) {
            println("真正的验证码为 ${dataMap.get("verifyCode")}")
        }
        println("验证码返回, ${response.code}")
    } catch (e: Exception) {
        println("发送验证码失败: ${e.message}")
    }
}

suspend fun loginOperation(phoneNumber: String, verifyCode: String): Boolean {
    val url = "/api/auth/login"
    return try {
        val response = NetService.post<CommonResponseDTO<LoginTokenResponseDTO>, UserLoginDTO>(
            url = url,
            body = UserLoginDTO(phone = phoneNumber, verifyCode = verifyCode, loginType = 1)
        )
        val data = response.data
        if (response.code == "0" && data != null) {
            SettingsFactory.saveToken(data.token)
            println("登录成功并已保存 Token ${data.token}")
            true
        } else {
            println("登录失败: ${response.message}")
            false
        }
    } catch (e: Exception) {
        println("登录异常: ${e.message}")
        false
    }
}

suspend fun loginWithOneClickToken(verifyToken: String): Boolean {
    val url = "/api/auth/login"
    return try {
        val response = NetService.post<CommonResponseDTO<LoginTokenResponseDTO>, UserLoginDTO>(
            url = url,
            body = UserLoginDTO(verifyCode = verifyToken, loginType = 2)
        )
        val data = response.data
        if (response.code == "0" && data != null) {
            SettingsFactory.saveToken(data.token)
            println("一键登录成功并已保存 Token ${data.token}")
            true
        } else {
            println("一键登录失败: ${response.message}")
            false
        }
    } catch (e: Exception) {
        println("一键登录异常: ${e.message}")
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var countdown by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "欢迎登录",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            try {
                                val result = OneClickLoginHelper.startOneClickLogin(
                                    privacyPolicyUrl = "https://example.com/privacy"
                                )
                                when (result) {
                                    is OneClickLoginResult.Success -> {
                                        val success = loginWithOneClickToken(result.verifyToken)
                                        if (success) {
                                            onLoginSuccess()
                                        } else {
                                            snackbarHostState.showSnackbar("一键登录失败，请使用验证码登录")
                                        }
                                    }
                                    is OneClickLoginResult.Failed -> {
                                        snackbarHostState.showSnackbar("一键登录不可用: ${result.message}")
                                    }
                                    is OneClickLoginResult.Cancelled -> {
                                        snackbarHostState.showSnackbar("已取消一键登录")
                                    }
                                    is OneClickLoginResult.FallbackToSms -> {
                                        snackbarHostState.showSnackbar("当前网络不支持一键登录，请使用验证码")
                                    }
                                }
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("一键登录异常: ${e.message}")
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("本机号码一键登录")
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = "或",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("手机号") },
                    placeholder = { Text("请输入手机号") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = verificationCode,
                        onValueChange = { verificationCode = it },
                        label = { Text("验证码") },
                        placeholder = { Text("请输入验证码") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                try {
                                    requestLoginCode(phoneNumber)
                                    snackbarHostState.showSnackbar("验证码已发送")
                                } catch (e: Exception) {
                                    snackbarHostState.showSnackbar("发送失败: ${e.message}")
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        enabled = phoneNumber.length == 11 && countdown == 0,
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text(if (countdown > 0) "${countdown}s" else "获取验证码")
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            try {
                                val success = loginOperation(phoneNumber, verificationCode)
                                if (success) {
                                    onLoginSuccess()
                                } else {
                                    snackbarHostState.showSnackbar("登录失败，请检查验证码")
                                }
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("登录异常: ${e.message}")
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = phoneNumber.length == 11 && verificationCode.isNotEmpty()
                ) {
                    Text("登录")
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onNavigateToRegister) {
                    Text("没有账号？立即注册", fontSize = 14.sp)
                }
            }
        }

        if (isLoading) {
            Loading()
        }
    }
}
