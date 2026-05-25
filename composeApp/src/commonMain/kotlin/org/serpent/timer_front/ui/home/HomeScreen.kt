package org.serpent.timer_front.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import org.serpent.timer_front.loginSuccess
import org.serpent.timer_front.setting.SettingsFactory
import org.serpent.timer_front.ui.common.Loading

import org.serpent.timer_front.ui.todo.TodoListScreen
import org.serpent.timer_front.ui.calendar.CalendarScreen
import org.serpent.timer_front.ui.focus.FocusScreen
import org.serpent.timer_front.ui.checkin.CheckInScreen
import org.serpent.timer_front.ui.settings.SettingsScreen

sealed class HomeTab(val title: String, val icon: ImageVector) {
    data object Todo : HomeTab("待办", Icons.Default.ListAlt)
    data object Focus : HomeTab("专注", Icons.Default.Timer)
    data object CheckIn : HomeTab("打卡", Icons.Default.CheckCircle)
    data object Settings : HomeTab("设置", Icons.Default.Settings)
}

@Composable
fun HomeScreen(
    onTokenExpired: () -> Unit,
    onLogout: () -> Unit
) {
    var isValidatingToken by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf<HomeTab>(HomeTab.Todo) }
    var showTodoCalendar by remember { mutableStateOf(false) }

    // 进入页面时校验 Token 有效性
    LaunchedEffect(Unit) {
        val success = loginSuccess()
        if (!success) {
            SettingsFactory.clearToken()
            onTokenExpired()
        }
        isValidatingToken = false
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab != HomeTab.Todo) {
            showTodoCalendar = false
        }
    }

    if (isValidatingToken) {
        Loading()
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val tabs = listOf(HomeTab.Todo, HomeTab.CheckIn, HomeTab.Focus, HomeTab.Settings)
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title) },
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (selectedTab) {
                    HomeTab.Todo -> {
                        if (showTodoCalendar) {
                            CalendarScreen(
                                onNavigateBack = { showTodoCalendar = false }
                            )
                        } else {
                            TodoListScreen(
                                onNavigateToCalendar = { showTodoCalendar = true }
                            )
                        }
                    }
                    HomeTab.Focus -> FocusScreen(
                        onNavigateBack = { /* 已经在 Tab 中，不需要返回 */ }
                    )
                    HomeTab.CheckIn -> CheckInScreen()
                    HomeTab.Settings -> SettingsScreen(
                        onNavigateBack = { /* 已经在 Tab 中，不需要返回 */ },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
