package org.serpent.timer_front.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.serpent.timer_front.setting.SettingsFactory

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var isDarkMode by remember { mutableStateOf(SettingsFactory.isDarkMode()) }
    
    val themeColors = listOf(
        Color(0xFF6200EE), // Purple
        Color(0xFF03DAC5), // Teal
        Color(0xFFF44336), // Red
        Color(0xFF2196F3), // Blue
        Color(0xFF4CAF50), // Green
        Color(0xFFFF9800)  // Orange
    )
    
    var selectedColorHex by remember { 
        mutableStateOf(SettingsFactory.getThemeColor() ?: "FF6200EE") 
    }

    if (showAbout) {
        AboutScreen(onNavigateBack = { showAbout = false })
    } else if (showFeedback) {
        FeedbackScreen(onNavigateBack = { showFeedback = false })
    } else {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                // 用户头像和信息
                item {
                    UserHeaderSection()
                }

                // 通用设置组
                item { SettingGroupTitle("通用设置") }
                item {
                    SettingItem(
                        icon = Icons.Default.Palette,
                        title = "外观设置",
                        subtitle = if (isDarkMode) "深色模式" else "浅色模式",
                        onClick = { showAppearanceDialog = true }
                    )
                }
                item {
                    SettingItem(
                        icon = Icons.Default.Notifications,
                        title = "通知设置",
                        onClick = { /* TODO */ }
                    )
                }
                item {
                    SettingItem(
                        icon = Icons.Default.Language,
                        title = "语言",
                        subtitle = "简体中文",
                        onClick = { /* TODO */ }
                    )
                }

                // 安全与隐私
                item { SettingGroupTitle("安全与隐私") }
                item {
                    SettingItem(
                        icon = Icons.Default.Lock,
                        title = "修改密码",
                        onClick = { /* TODO */ }
                    )
                }
                item {
                    SettingItem(
                        icon = Icons.Default.PrivacyTip,
                        title = "隐私政策",
                        onClick = { /* TODO */ }
                    )
                }

                // 支持与反馈
                item { SettingGroupTitle("支持与反馈") }
                item {
                    SettingItem(
                        icon = Icons.Default.Feedback,
                        title = "用户反馈",
                        onClick = { showFeedback = true }
                    )
                }
                item {
                    SettingItem(
                        icon = Icons.Default.Info,
                        title = "关于",
                        subtitle = "版本 1.0.0",
                        onClick = { showAbout = true }
                    )
                }

                // 底部操作
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = {
                            SettingsFactory.clearToken()
                            onLogout()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("退出登录", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // 外观设置对话框
            if (showAppearanceDialog) {
                AlertDialog(
                    onDismissRequest = { showAppearanceDialog = false },
                    title = { Text("外观设置") },
                    text = {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("深色模式")
                                Switch(
                                    checked = isDarkMode,
                                    onCheckedChange = { 
                                        isDarkMode = it
                                        SettingsFactory.saveDarkMode(it)
                                    }
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("主题颜色", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                themeColors.forEach { color ->
                                    val hex = colorToHex(color)
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(color)
//                                            .border(
//                                                width = if (selectedColorHex == hex) 2.dp else 0.dp,
//                                                color = if (selectedColorHex == hex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
//                                                shape = CircleShape
//                                            )
                                            .clickable {
                                                selectedColorHex = hex
                                                SettingsFactory.saveThemeColor(hex)
                                            }
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showAppearanceDialog = false }) {
                            Text("确定")
                        }
                    }
                )
            }
        }
    }
    }
}

private fun colorToHex(color: Color): String {
    return "FF%06X".format(0xFFFFFF and color.toArgb())
}

@Composable
fun UserHeaderSection() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 头像占位符
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "头像",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "用户名",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "138****8888",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun SettingGroupTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun SettingItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
