package org.serpent.timer_front.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons;
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import org.serpent.timer_front.net.NetService
import org.serpent.timer_front.user.entity.UserLoginDTO
import org.serpent.timer_front.user.entity.LoginTokenResponseDTO
import org.serpent.timer_front.common.entity.CommonResponseDTO
import org.serpent.timer_front.setting.SettingsFactory
import org.serpent.timer_front.ui.common.Loading
import kotlinx.coroutines.launch

suspend fun requestRegisterCode(phoneNumber: String) {
    val url = "/api/auth/fetchVerifyCode"
    try {
        val response = NetService.post<CommonResponseDTO<Map<String, String>>, Map<String, String>>(
            url = url,
            body = mapOf("phone" to phoneNumber)
        )
        println("验证码返回, ${response.code}")
        println("发送验证码成功: ${response.data}")
    } catch (e: Exception) {
        println("发送验证码失败: ${e.message}")
    }
}

suspend fun registerOperation(phoneNumber: String, verifyCode: String): Boolean {
    val url = "/api/auth/register"
    return try {
        val response = NetService.post<CommonResponseDTO<LoginTokenResponseDTO>, UserLoginDTO>(
            url = url,
            body = UserLoginDTO(phone = phoneNumber, verifyCode = verifyCode)
        )
        val data = response.data
        if (response.code == "200" && data != null) {
            SettingsFactory.saveToken(data.token)
            println("注册成功并已保存 Token: ${response.message}")
            true
        } else {
            println("注册失败: ${response.message}")
            false
        }
    } catch (e: Exception) {
        println("注册失败: ${e.message}")
        false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit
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
            topBar = {
                TopAppBar(
                    title = { Text("注册") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "创建新账号",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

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
                                    requestRegisterCode(phoneNumber)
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
                                val success = registerOperation(phoneNumber, verificationCode)
                                if (success) {
                                    snackbarHostState.showSnackbar("注册成功")
                                    onRegisterSuccess()
                                } else {
                                    snackbarHostState.showSnackbar("注册失败，请检查验证码")
                                }
                            } catch (e: Exception) {
                                snackbarHostState.showSnackbar("注册出错: ${e.message}")
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = phoneNumber.length == 11 && verificationCode.isNotEmpty()
                ) {
                    Text("立即注册")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "注册即代表您同意我们的用户协议和隐私政策",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Loading 浮层
        if (isLoading) {
            Loading()
        }
    }
}
