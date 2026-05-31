package org.serpent.timer_front.ui.todo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

import org.serpent.timer_front.todo.impl.TodoServiceImpl
import org.serpent.timer_front.todo.entity.Todo
import org.serpent.timer_front.notification.NotificationManager
import kotlinx.coroutines.launch
import org.serpent.timer_front.ui.common.DraggableFloatingActionButton
import org.serpent.timer_front.ui.common.Loading
import kotlin.time.Clock;

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    onNavigateToCalendar: () -> Unit
) {
    var todoList by remember { mutableStateOf(listOf<Todo>()) }
    var newTaskText by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val todoService = remember { TodoServiceImpl() }

    // 初始化加载待办列表
    LaunchedEffect(Unit) {
        try {
            isLoading = true
            val items = todoService.queryAllTodoItem()
            todoList = items
            
            // 为即将到期的任务安排通知（示例：仅为未完成且有截止时间的安排）
            val now = Clock.System.now().toEpochMilliseconds()
            items.forEach { todo ->
                if (todo.status != "COMPLETED" && todo.deadline > now) {
                    NotificationManager.scheduleTodoNotification(
                        id = todo.id,
                        title = "待办提醒",
                        content = todo.content,
                        triggerAtMillis = todo.deadline
                    )
                }
            }
        } catch (e: Exception) {
            println("加载待办列表失败: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的待办") },
                actions = {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "更多")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("日历") },
                                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    onNavigateToCalendar()
                                }
                            )
                        }
                    }
                }
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (todoList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "暂无待办事项，点击右下角添加",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(todoList, key = { it.id }) { item ->
                        TodoItemRow(
                            item = item,
                            onToggleComplete = {
                                val newStatus = if (item.status == "COMPLETED") "PENDING" else "COMPLETED"
                                // TODO: 这里也可以调用后台接口更新状态
                                todoList = todoList.map {
                                    if (it.id == item.id) {
                                        it.apply { status = newStatus }
                                    } else it
                                }
                            },
                            onDelete = {
                                // TODO: 这里也可以调用后台接口删除
                                todoList = todoList.filter { it.id != item.id }
                            }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("添加新任务") },
                text = {
                    OutlinedTextField(
                        value = newTaskText,
                        onValueChange = { newTaskText = it },
                        placeholder = { Text("输入任务内容...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newTaskText.isNotBlank()) {
                                scope.launch {
                                    try {
                                        isLoading = true
                                        val newTodo = Todo().apply {
                                            content = newTaskText
                                            status = "PENDING"
                                            // 默认设置 1 分钟后提醒，用于演示通知功能
                                            deadline = Clock.System.now().toEpochMilliseconds() + 60000 
                                        }
                                        val newId = todoService.addTodoItem(newTodo)
                                        newTodo.id = newId
                                        
                                        // 安排通知
                                        NotificationManager.scheduleTodoNotification(
                                            id = newTodo.id,
                                            title = "待办提醒",
                                            content = newTodo.content,
                                            triggerAtMillis = newTodo.deadline
                                        )

                                        todoList = todoList + newTodo
                                        newTaskText = ""
                                        showAddDialog = false
                                    } catch (e: Exception) {
                                        println("添加待办失败: ${e.message}")
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        }
                    ) {
                        Text("确定")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }

        // Loading 浮层
        if (isLoading) {
            Loading()
        }

        DraggableFloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "添加待办")
        }
        }
    }
}

@Composable
fun TodoItemRow(
    item: Todo,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.status == "COMPLETED",
                onCheckedChange = { onToggleComplete() }
            )
            
            Text(
                text = item.content,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (item.status == "COMPLETED") TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (item.status == "COMPLETED") MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
            )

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
