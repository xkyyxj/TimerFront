package org.serpent.timer_front.ui.focus

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.serpent.timer_front.notification.FocusServiceManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("番茄钟", "正计时")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("专注时光") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                when (selectedTab) {
                    0 -> PomodoroTimer()
                    1 -> StopwatchTimer()
                }
            }
        }
    }
}

@Composable
fun PomodoroTimer() {
    var timeLeft by remember { mutableLongStateOf(25 * 60L) } // 25 minutes in seconds
    var isRunning by remember { mutableStateOf(false) }
    val totalTime = 25 * 60L

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            isRunning = false
            FocusServiceManager.stopFocusService()
        }
    }

    val progress by animateFloatAsState(
        targetValue = timeLeft.toFloat() / totalTime,
        label = "TimerProgress"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(300.dp)
        ) {
            val primaryColor = MaterialTheme.colorScheme.primary
            val secondaryColor = MaterialTheme.colorScheme.secondaryContainer
            
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = secondaryColor,
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatTime(timeLeft),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 64.sp
                    )
                )
                Text(
                    text = if (isRunning) "专注中..." else "待开始",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    timeLeft = totalTime
                    isRunning = false
                    FocusServiceManager.stopFocusService()
                },
                modifier = Modifier.size(64.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "重置", modifier = Modifier.size(32.dp))
            }

            FloatingActionButton(
                onClick = {
                    isRunning = !isRunning
                    if (isRunning) {
                        FocusServiceManager.startFocusService("POMODORO", timeLeft)
                    } else {
                        FocusServiceManager.stopFocusService()
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(80.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "暂停" else "开始",
                    modifier = Modifier.size(40.dp)
                )
            }

            // Dummy button for symmetry or future settings
            Box(modifier = Modifier.size(64.dp))
        }
    }
}

@Composable
fun StopwatchTimer() {
    var timeElapsed by remember { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (true) {
                delay(1000L)
                timeElapsed++
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = formatTime(timeElapsed),
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 80.sp
            )
        )
        
        Text(
            text = "已专注时长",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(64.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    timeElapsed = 0
                    isRunning = false
                    FocusServiceManager.stopFocusService()
                },
                modifier = Modifier.height(56.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("重置")
            }

            Button(
                onClick = {
                    isRunning = !isRunning
                    if (isRunning) {
                        FocusServiceManager.startFocusService("STOPWATCH", timeElapsed)
                    } else {
                        FocusServiceManager.stopFocusService()
                    }
                },
                modifier = Modifier.height(56.dp).width(140.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(if (isRunning) "暂停" else "开始")
            }
        }
    }
}

private fun formatTime(seconds: Long): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "${minutes.toString().padStart(2, '0')}:${remainingSeconds.toString().padStart(2, '0')}"
}
