package org.serpent.timer_front

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.serpent.timer_front.common.constant.ConstantValue
import org.serpent.timer_front.common.entity.CommonResponseDTO
import org.serpent.timer_front.net.NetService
import org.serpent.timer_front.setting.SettingsFactory

import org.serpent.timer_front.ui.auth.LoginScreen
import org.serpent.timer_front.ui.auth.RegisterScreen
import org.serpent.timer_front.ui.todo.TodoListScreen
import org.serpent.timer_front.ui.settings.SettingsScreen
import org.serpent.timer_front.ui.home.HomeScreen
import org.serpent.timer_front.ui.calendar.CalendarScreen
import org.serpent.timer_front.ui.focus.FocusScreen

suspend fun loginSuccess(): Boolean {
    return try {
        val responseDTO = NetService.get<CommonResponseDTO<String>>(ConstantValue.LOGIN_VERIFY, null)
        responseDTO.code == "0"
    } catch (e: Exception) {
        false
    }
}

sealed class Screen {
    data object Login : Screen()
    data object Register : Screen()
    data object Home : Screen()
}

@Composable
@Preview
fun App() {
    MaterialTheme {
        val initialScreen = if (SettingsFactory.isLogged()) Screen.Home else Screen.Login
        var currentScreen by remember { mutableStateOf<Screen>(initialScreen) }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                is Screen.Login -> {
                    LoginScreen(
                        onLoginSuccess = { currentScreen = Screen.Home },
                        onNavigateToRegister = { currentScreen = Screen.Register }
                    )
                }
                is Screen.Register -> {
                    RegisterScreen(
                        onRegisterSuccess = { currentScreen = Screen.Home },
                        onNavigateBack = { currentScreen = Screen.Login }
                    )
                }
                is Screen.Home -> {
                    HomeScreen(
                        onTokenExpired = { currentScreen = Screen.Login },
                        onLogout = { 
                            SettingsFactory.clearToken()
                            currentScreen = Screen.Login 
                        }
                    )
                }
            }
        }
    }
}