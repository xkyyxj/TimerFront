package org.serpent.timer_front.ui.checkin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.OutDateStyle
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.minusMonths
import com.kizitonwose.calendar.core.plusMonths
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import org.serpent.timer_front.checkin.CheckInService
import org.serpent.timer_front.checkin.entity.CheckInRecord
import org.serpent.timer_front.checkin.entity.CheckInTask
import org.serpent.timer_front.checkin.impl.CheckInServiceImpl
import org.serpent.timer_front.ui.common.Loading
import kotlin.time.Clock;

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInScreen() {
    val checkInService = remember { CheckInServiceImpl() }
    var taskList by remember { mutableStateOf(listOf<CheckInTask>()) }
    var recordMap by remember { mutableStateOf(mapOf<Long, List<CheckInRecord>>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var calendarTaskId by remember { mutableStateOf<Long?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun refreshData() {
        scope.launch {
            try {
                isLoading = true
                taskList = checkInService.queryAllTasks()
                val map = mutableMapOf<Long, List<CheckInRecord>>()
                for (task in taskList) {
                    map[task.id] = checkInService.queryRecordsByTask(task.id)
                }
                recordMap = map
            } catch (e: Exception) {
                println("Failed to load check-in data: ${e.message}")
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { refreshData() }

    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val todayStr = today.toString()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("每日打卡") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "添加打卡任务")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (taskList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无打卡任务，点击右下角添加",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(taskList, key = { it.id }) { task ->
                        val records = recordMap[task.id].orEmpty()
                        val checkedDates = records.map { it.date }.toSet()
                        CheckInTaskCard(
                            task = task,
                            checkedDates = checkedDates,
                            today = todayStr,
                            onCheckIn = {
                                scope.launch {
                                    checkInService.checkIn(task.id, todayStr)
                                    refreshData()
                                }
                            },
                            onShowCalendar = { calendarTaskId = task.id },
                            onDelete = {
                                scope.launch {
                                    checkInService.deleteTask(task.id)
                                    refreshData()
                                }
                            }
                        )
                    }
                }
            }

            if (isLoading) { Loading() }
        }

        if (showAddDialog) {
            AddCheckInTaskDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { task ->
                    scope.launch {
                        checkInService.addTask(task)
                        refreshData()
                    }
                    showAddDialog = false
                }
            )
        }

        calendarTaskId?.let { taskId ->
            val task = taskList.find { it.id == taskId }
            val records = recordMap[taskId].orEmpty()
            if (task != null) {
                TaskCalendarDialog(
                    taskTitle = task.title,
                    checkedDates = records.map { it.date }.toSet(),
                    onDismiss = { calendarTaskId = null }
                )
            }
        }
    }
}

@Composable
fun CheckInTaskCard(
    task: CheckInTask,
    checkedDates: Set<String>,
    today: String,
    onCheckIn: () -> Unit,
    onShowCalendar: () -> Unit,
    onDelete: () -> Unit
) {
    val todayInCycle = isCheckInDay(task, today)
    val isCheckedToday = today in checkedDates

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SuggestionChip(
                            onClick = {},
                            label = {
                                Text(
                                    text = cycleLabel(task.cycleType),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                        Text(
                            text = "已打卡 ${checkedDates.size} 天",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (todayInCycle) {
                    FilledTonalButton(
                        onClick = onCheckIn,
                        enabled = !isCheckedToday,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isCheckedToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isCheckedToday) "已打卡" else "打卡")
                    }
                }

                IconButton(onClick = onShowCalendar) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = "查看日历",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCheckInTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (CheckInTask) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var cycleType by remember { mutableStateOf("DAILY") }
    var customDays by remember { mutableStateOf(setOf<Int>()) }
    val cycleOptions = listOf("DAILY" to "每天", "WEEKDAY" to "工作日", "HOLIDAY" to "节假日", "CUSTOM" to "自定义")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加打卡任务") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("输入任务名称...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("打卡周期", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cycleOptions.forEach { (value, label) ->
                        FilterChip(
                            selected = cycleType == value,
                            onClick = { cycleType = value },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }

                if (cycleType == "CUSTOM") {
                    Text("选择每月打卡日", style = MaterialTheme.typography.labelLarge)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier.height(180.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items((1..31).toList()) { day ->
                            val selected = day in customDays
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                        CircleShape
                                    )
                                    .clickable {
                                        customDays = if (selected) customDays - day else customDays + day
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    fontSize = 12.sp,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(
                            CheckInTask(
                                title = title,
                                cycleType = cycleType,
                                customDays = customDays.toList().sorted()
                            )
                        )
                    }
                },
                enabled = title.isNotBlank() && (cycleType != "CUSTOM" || customDays.isNotEmpty())
            ) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCalendarDialog(
    taskTitle: String,
    checkedDates: Set<String>,
    onDismiss: () -> Unit
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val currentMonth = remember { today.yearMonth }
    val startMonth = remember { currentMonth.minusMonths(6) }
    val endMonth = remember { currentMonth.plusMonths(6) }
    val daysOfWeek = remember { daysOfWeek() }
    val coroutineScope = rememberCoroutineScope()

    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = daysOfWeek.first(),
        outDateStyle = OutDateStyle.EndOfGrid
    )
    val visibleMonth = remember(state.firstVisibleMonth) { state.firstVisibleMonth }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("$taskTitle - 打卡日历")
                Text(
                    text = "已打卡 ${checkedDates.size} 天",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        coroutineScope.launch {
                            state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.minusMonths(1))
                        }
                    }) { Icon(Icons.Default.ChevronLeft, contentDescription = "上个月") }

                    Text(
                        text = "${visibleMonth.yearMonth.year}年 ${visibleMonth.yearMonth.month.number}月",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(onClick = {
                        coroutineScope.launch {
                            state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.plusMonths(1))
                        }
                    }) { Icon(Icons.Default.ChevronRight, contentDescription = "下个月") }
                }

                HorizontalCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = state,
                    dayContent = { day ->
                        CalendarDayCell(day = day, checkedDates = checkedDates, today = today)
                    },
                    monthHeader = {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            val dayNames = listOf("一", "二", "三", "四", "五", "六", "日")
                            dayNames.forEach { name ->
                                Text(
                                    text = name,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        }
    )
}

@Composable
fun CalendarDayCell(
    day: CalendarDay,
    checkedDates: Set<String>,
    today: LocalDate
) {
    val dateStr = day.date.toString()
    val isChecked = dateStr in checkedDates
    val isToday = day.date == today
    val isCurrentMonth = day.position == DayPosition.MonthDate

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .background(
                color = when {
                    isChecked -> MaterialTheme.colorScheme.primaryContainer
                    isToday -> MaterialTheme.colorScheme.secondaryContainer
                    else -> Color.Transparent
                },
                shape = MaterialTheme.shapes.small
            )
            .border(
                width = if (isToday && !isChecked) 1.dp else 0.dp,
                color = if (isToday && !isChecked) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = MaterialTheme.shapes.small
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                fontSize = 13.sp,
                color = when (day.position) {
                    DayPosition.MonthDate -> when {
                        isChecked -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> Color.Unspecified
                    }
                    else -> MaterialTheme.colorScheme.outline
                },
                fontWeight = if (isToday || isChecked) FontWeight.Bold else FontWeight.Normal
            )
            if (isChecked && isCurrentMonth) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "已打卡",
                    modifier = Modifier.size(10.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun cycleLabel(cycleType: String): String = when (cycleType) {
    "DAILY" -> "每天"
    "WEEKDAY" -> "工作日"
    "HOLIDAY" -> "节假日"
    "CUSTOM" -> "自定义"
    else -> cycleType
}

private fun isCheckInDay(task: CheckInTask, dateStr: String): Boolean {
    val date = try {
        dateStr.toLocalDate()
    } catch (e: Exception) {
        return false
    }
    return when (task.cycleType) {
        "DAILY" -> true
        "WEEKDAY" -> date.dayOfWeek != DayOfWeek.SATURDAY && date.dayOfWeek != DayOfWeek.SUNDAY
        "HOLIDAY" -> isChineseHoliday(date)
        "CUSTOM" -> date.dayOfMonth in task.customDays
        else -> false
    }
}

private fun isChineseHoliday(date: LocalDate): Boolean {
    val holidays = setOf(
        // 2025
        "2025-01-01", "2025-01-28", "2025-01-29", "2025-01-30", "2025-01-31",
        "2025-02-01", "2025-02-02", "2025-02-03", "2025-02-04",
        "2025-04-04", "2025-04-05", "2025-04-06",
        "2025-05-01", "2025-05-02", "2025-05-03", "2025-05-04", "2025-05-05",
        "2025-05-31", "2025-06-01", "2025-06-02",
        "2025-10-01", "2025-10-02", "2025-10-03", "2025-10-04", "2025-10-05",
        "2025-10-06", "2025-10-07",
        // 2026
        "2026-01-01", "2026-01-02",
        "2026-02-16", "2026-02-17", "2026-02-18", "2026-02-19",
        "2026-02-20", "2026-02-21", "2026-02-22",
        "2026-04-05", "2026-04-06", "2026-04-07",
        "2026-05-01", "2026-05-02", "2026-05-03",
        "2026-06-19", "2026-06-20", "2026-06-21",
        "2026-10-01", "2026-10-02", "2026-10-03", "2026-10-04",
        "2026-10-05", "2026-10-06", "2026-10-07"
    )
    return date.toString() in holidays
}
