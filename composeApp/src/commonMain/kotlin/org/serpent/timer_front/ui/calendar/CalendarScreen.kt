package org.serpent.timer_front.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import org.serpent.timer_front.todo.entity.Todo
import org.serpent.timer_front.todo.impl.TodoServiceImpl
import org.serpent.timer_front.ui.todo.TodoItemRow
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val todoService = remember { TodoServiceImpl() }
    var allTodos by remember { mutableStateOf(emptyList<Todo>()) }
    var selectedDate by remember { mutableStateOf(Clock.System.todayIn(TimeZone.currentSystemDefault())) }
    
    // Fetch todos on start
    LaunchedEffect(Unit) {
        try {
            allTodos = todoService.queryAllTodoItem()
        } catch (e: Exception) {
            println("Failed to fetch todos: ${e.message}")
        }
    }

    // Group todos by date
    val todosByDate = remember(allTodos) {
        allTodos.groupBy { todo ->
            try {
                // Assuming createdAt is yyyy-MM-dd...
                todo.createdAt.substring(0, 10).toLocalDate()
            } catch (e: Exception) {
                null
            }
        }
    }

    val currentMonth = remember { selectedDate.yearMonth }
    val startMonth = remember { currentMonth.minusMonths(12) }
    val endMonth = remember { currentMonth.plusMonths(12) }
    val daysOfWeek = remember { daysOfWeek() }

    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = daysOfWeek.first(),
        outDateStyle = OutDateStyle.EndOfGrid,
    )

    val visibleMonth = remember(state.firstVisibleMonth) { state.firstVisibleMonth }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("任务日历") },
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
        ) {
            // Calendar Title / Navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    coroutineScope.launch {
                        state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.minusMonths(1))
                    }
                }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "上个月")
                }
                
                Text(
                    text = "${visibleMonth.yearMonth.year}年 ${visibleMonth.yearMonth.month.number}月",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                IconButton(onClick = {
                    coroutineScope.launch {
                        state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.plusMonths(1))
                    }
                }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "下个月")
                }
            }

            HorizontalCalendar(
                modifier = Modifier.fillMaxWidth(),
                state = state,
                dayContent = { day ->
                    val dateTodos = todosByDate[day.date].orEmpty()
                    Day(
                        day = day,
                        isSelected = selectedDate == day.date,
                        todoCount = dateTodos.size
                    ) { clickedDay ->
                        selectedDate = clickedDay.date
                    }
                },
                monthHeader = {
                    //MonthHeader(daysOfWeek = daysOfWeek)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (day in daysOfWeek) {
                            // 3. 格式化：getDisplayName(SHORT) 得到 "周一" 等，LONG 得到 "星期一"
                            val displayName = when (day) {
                                DayOfWeek.MONDAY -> "一"
                                DayOfWeek.TUESDAY -> "二"
                                DayOfWeek.WEDNESDAY -> "三"
                                DayOfWeek.THURSDAY -> "四"
                                DayOfWeek.FRIDAY -> "五"
                                DayOfWeek.SATURDAY -> "六"
                                DayOfWeek.SUNDAY -> "日"
                            }
                            Text(
                                text = displayName,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Todos for selected date
            val selectedTodos = todosByDate[selectedDate].orEmpty()
            
            if (selectedTodos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${selectedDate} 暂无任务",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = "${selectedDate} 任务列表",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(selectedTodos) { todo ->
                        TodoItemRow(
                            item = todo,
                            onToggleComplete = { /* TODO: Implement in service */ },
                            onDelete = { /* TODO: Implement in service */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(
    day: CalendarDay,
    isSelected: Boolean,
    todoCount: Int,
    onClick: (CalendarDay) -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                shape = MaterialTheme.shapes.small
            )
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = MaterialTheme.shapes.small
            )
            .clickable(
                enabled = day.position == DayPosition.MonthDate,
                onClick = { onClick(day) }
            ),
        contentAlignment = Alignment.Center
    ) {
        val textColor = when (day.position) {
            DayPosition.MonthDate -> if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else Color.Unspecified
            DayPosition.InDate, DayPosition.OutDate -> MaterialTheme.colorScheme.outline
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                color = textColor,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
            
            // Color bars for todos
            if (day.position == DayPosition.MonthDate && todoCount > 0) {
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    // Show up to 4 bars to avoid overcrowding
                    val displayCount = todoCount.coerceAtMost(4)
                    repeat(displayCount) {
                        Box(
                            modifier = Modifier
                                .size(width = 6.dp, height = 2.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = MaterialTheme.shapes.extraSmall
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(daysOfWeek: List<DayOfWeek>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        for (dayOfWeek in daysOfWeek) {
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                text = dayOfWeek.name.take(3),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
