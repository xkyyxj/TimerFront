package org.serpent.timer_front.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.serpent.timer_front.feedback.entity.FeedbackDTO
import org.serpent.timer_front.feedback.impl.FeedbackServiceImpl

private val SoftCorner = RoundedCornerShape(20.dp)
private val SmallCorner = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FeedbackScreen(
    onNavigateBack: () -> Unit
) {
    var feedbackText by remember { mutableStateOf("") }
    var contactInfo by remember { mutableStateOf("") }
    var feedbackType by remember { mutableStateOf("BUG") }
    var isSubmitting by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val feedbackService = remember { FeedbackServiceImpl() }

    val typeOptions = listOf(
        "BUG" to "问题反馈",
        "FEATURE" to "功能建议",
        "OTHER" to "其他"
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("用户反馈", fontWeight = FontWeight.SemiBold) },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header hint
                Card(
                    shape = SmallCorner,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "你的反馈对我们非常重要，我们会认真对待每一条建议",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 20.sp
                        )
                    }
                }

                // Feedback type selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "反馈类型",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        typeOptions.forEach { (value, label) ->
                            val selected = feedbackType == value
                            Surface(
                                onClick = { feedbackType = value },
                                shape = SmallCorner,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Feedback content
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "问题描述",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val feedbackScrollState = rememberScrollState()
                    LaunchedEffect(feedbackText) {
                        feedbackScrollState.animateScrollTo(feedbackScrollState.maxValue)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surface,
                                shape = SmallCorner
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                shape = SmallCorner
                            )
                            .verticalScroll(feedbackScrollState)
                            .padding(16.dp)
                    ) {
                        BasicTextField(
                            value = feedbackText,
                            onValueChange = { if (it.length <= 500) feedbackText = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 118.dp),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            decorationBox = { innerTextField ->
                                Box {
                                    if (feedbackText.isEmpty()) {
                                        Text(
                                            text = "请详细描述你遇到的问题或建议...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                    Text(
                        text = "${feedbackText.length} / 500",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (feedbackText.length > 500) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.align(Alignment.End)
                    )
                }

                // Contact info
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "联系方式（选填）",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = contactInfo,
                        onValueChange = { if (it.length <= 40) contactInfo = it },
                        placeholder = { Text("手机号或邮箱，方便我们联系你") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = SmallCorner,
                        leadingIcon = {
                            Icon(
                                Icons.Default.ContactMail,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Submit button
                Button(
                    onClick = {
                        if (feedbackText.isNotBlank() && feedbackText.length <= 500) {
                            isSubmitting = true
                            scope.launch {
                                try {
                                    val success = feedbackService.submitFeedback(
                                        FeedbackDTO(
                                            type = feedbackType,
                                            content = feedbackText,
                                            contactInfo = contactInfo.ifBlank { null }
                                        )
                                    )
                                    isSubmitting = false
                                    if (success) {
                                        showSuccess = true
                                    } else {
                                        snackbarHostState.showSnackbar("提交失败，请稍后再试")
                                    }
                                } catch (e: Exception) {
                                    isSubmitting = false
                                    snackbarHostState.showSnackbar("网络异常，请检查网络连接")
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = feedbackText.isNotBlank() && feedbackText.length <= 500 && !isSubmitting,
                    shape = SmallCorner,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("提交中...")
                    } else {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("提交反馈", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Success overlay
            AnimatedVisibility(
                visible = showSuccess,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = SoftCorner,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = "感谢你的反馈！",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "我们会尽快处理你的反馈，\n感谢你帮助我们变得更好",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 22.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = onNavigateBack,
                                shape = SmallCorner,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("返回", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
