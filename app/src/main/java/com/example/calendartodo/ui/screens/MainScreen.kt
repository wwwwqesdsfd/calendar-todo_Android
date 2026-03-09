package com.example.calendartodo.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.calendartodo.ui.CalendarUiState
import com.example.calendartodo.ui.CalendarViewModel
import com.example.calendartodo.ui.ViewMode
import com.example.calendartodo.ui.theme.GradientEnd
import com.example.calendartodo.ui.theme.GradientStart

/**
 * ========================================
 * 主界面 - MainScreen
 * ========================================
 * 包含底部导航和日历/待办/设置 Tab
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "日历待办",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "日历") },
                    label = { Text("日历") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "待办") },
                    label = { Text("待办") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "设置") },
                    label = { Text("设置") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = { viewModel.showAddDialog() },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "添加待办"
                    )
                }
            }
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = selectedTab,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            label = "tab_content"
        ) { tab ->
            when (tab) {
                0 -> CalendarTabScreen(viewModel = viewModel, uiState = uiState)
                1 -> TodoListScreen(viewModel = viewModel, uiState = uiState)
                2 -> SettingsScreen(viewModel = viewModel, uiState = uiState)
            }
        }
    }
    
    // 添加待办对话框
    if (uiState.isAddEditDialogVisible) {
        AddTodoDialog(
            editingEvent = uiState.editingEvent,
            selectedDate = uiState.selectedDate,
            onDismiss = { viewModel.hideAddEditDialog() },
            onConfirm = { title, date, startTime, endDate, priority, eventType, progress ->
                viewModel.saveEvent(
                    title = title,
                    date = date,
                    startTime = startTime,
                    endDate = endDate,
                    priority = priority,
                    eventType = eventType,
                    progress = progress,
                    existingEventId = uiState.editingEvent?.id
                )
            }
        )
    }
}

/**
 * ========================================
 * 日历 Tab 界面
 * ========================================
 */
@Composable
fun CalendarTabScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 视图模式 Tab
        TabRow(
            selectedTabIndex = uiState.viewMode.ordinal,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = uiState.viewMode == ViewMode.MONTH,
                onClick = { viewModel.switchViewMode(ViewMode.MONTH) },
                text = { Text("月") }
            )
            Tab(
                selected = uiState.viewMode == ViewMode.WEEK,
                onClick = { viewModel.switchViewMode(ViewMode.WEEK) },
                text = { Text("周") }
            )
            Tab(
                selected = uiState.viewMode == ViewMode.DAY,
                onClick = { viewModel.switchViewMode(ViewMode.DAY) },
                text = { Text("日") }
            )
        }
        
        // 根据视图模式显示不同内容
        AnimatedContent(
            targetState = uiState.viewMode,
            modifier = Modifier.fillMaxSize(),
            label = "calendar_view"
        ) { mode ->
            when (mode) {
                ViewMode.MONTH -> MonthViewScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
                ViewMode.WEEK -> WeekViewScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
                ViewMode.DAY -> DayViewScreen(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}

/**
 * ========================================
 * 添加待办对话框
 * ========================================
 */
@Composable
fun AddTodoDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加待办") },
        text = {
            Column {
                Text(
                    text = "输入待办事项标题",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    placeholder = { Text("请输入标题") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("添加")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
