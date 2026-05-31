package org.serpent.timer_front.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SoftCorner = RoundedCornerShape(20.dp)
private val SmallCorner = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onNavigateBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        topBar = {
            TopAppBar(
                title = { Text("隐私政策", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Last updated
            Text(
                text = "更新日期：2025年5月1日  |  生效日期：2025年5月1日",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Intro
            Card(
                shape = SmallCorner,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = "Timer（以下简称\"我们\"）非常重视你的隐私保护。本隐私政策旨在向你说明我们如何收集、使用、存储和保护你的个人信息。请在使用我们的服务前仔细阅读本政策。",
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sections
            PolicySection(
                title = "一、我们收集的信息",
                items = listOf(
                    "账号信息：注册时提供的手机号码，用于账号创建和登录验证。",
                    "待办与打卡数据：你创建的待办事项、打卡任务及完成记录，用于提供核心服务。",
                    "设备信息：设备型号、操作系统版本、唯一设备标识符，用于保障服务安全和兼容性。",
                    "使用数据：功能使用频率、操作日志等，用于优化产品体验。",
                    "通知权限：用于发送待办提醒和打卡提醒通知。"
                )
            )

            PolicySection(
                title = "二、信息的使用目的",
                items = listOf(
                    "为你提供待办管理、专注计时、每日打卡等核心功能。",
                    "验证身份并保护账号安全。",
                    "发送服务相关的通知和提醒。",
                    "分析和改进我们的产品与服务体验。",
                    "预防和处理安全风险及欺诈行为。"
                )
            )

            PolicySection(
                title = "三、信息的存储与保护",
                items = listOf(
                    "你的数据存储在安全的云服务器中，传输过程采用加密协议（HTTPS）。",
                    "我们采取业界标准的安全措施保护你的个人信息，包括数据加密、访问控制和安全审计。",
                    "你的个人信息存储期限为账号存续期间，注销账号后我们将在30天内删除或匿名化处理你的数据。"
                )
            )

            PolicySection(
                title = "四、信息的共享与披露",
                items = listOf(
                    "未经你的明确同意，我们不会向第三方出售、出租或交换你的个人信息。",
                    "在以下情形中，我们可能会依法共享你的信息：法律法规要求、政府机关依法要求、保护我们或公众的合法权益。",
                    "如发生合并、收购或资产出售，你的信息可能作为交易的一部分被转移，我们会继续遵循本隐私政策的保护标准。"
                )
            )

            PolicySection(
                title = "五、你的权利",
                items = listOf(
                    "查阅与导出：你可以随时查阅和导出你的个人数据。",
                    "更正与更新：你可以随时修改账号信息和内容数据。",
                    "删除：你可以删除特定的待办、打卡记录等数据。",
                    "注销账号：你可以申请注销账号，注销后数据将被不可恢复地删除。",
                    "撤回同意：你可以随时撤回对特定功能的授权同意。"
                )
            )

            PolicySection(
                title = "六、未成年人保护",
                items = listOf(
                    "我们非常重视对未成年人个人信息的保护。如果你是未满18周岁的未成年人，请在监护人的陪同下阅读本政策并使用我们的服务。",
                    "我们不会主动收集未成年人的个人信息。如发现在未获得监护人同意的情况下收集了未成年人信息，我们会尽快删除相关数据。"
                )
            )

            PolicySection(
                title = "七、隐私政策的更新",
                items = listOf(
                    "我们可能会不时更新本隐私政策。更新后的政策将在应用内发布，并标注生效日期。",
                    "对于重大变更，我们会通过应用内通知或其他方式提醒你。继续使用我们的服务即表示你同意更新后的隐私政策。"
                )
            )

            PolicySection(
                title = "八、联系我们",
                items = listOf(
                    "如果你对本隐私政策有任何疑问、意见或建议，请通过以下方式联系我们：",
                    "邮箱：privacy@timer-app.com",
                    "我们将在15个工作日内回复你的请求。"
                )
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PolicySection(
    title: String,
    items: List<String>
) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        items.forEachIndexed { index, text ->
            Row(
                modifier = Modifier.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${index + 1}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.width(24.dp)
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
