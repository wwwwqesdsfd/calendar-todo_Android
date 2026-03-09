package com.example.calendartodo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.calendartodo.domain.model.CalendarEvent
import com.example.calendartodo.domain.model.EventType
import com.example.calendartodo.domain.model.Priority
import com.example.calendartodo.ui.CalendarUiState
import com.example.calendartodo.ui.CalendarViewModel
import com.example.calendartodo.ui.theme.SelectedFill
import com.example.calendartodo.ui.theme.TodayHighlight
import com.example.calendartodo.ui.theme.PriorityHigh
import com.example.calendartodo.ui.theme.PriorityMedium
import com.example.calendartodo.ui.theme.PriorityLow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

// 视觉分隔颜色常量
private val DATE_BORDER_COLOR = Color(0xFFe0e0e0)
private val EVENT_BORDER_COLOR = Color(0xFFf0f0f0)

// 优先级颜色（需要确保这些颜色已定义）
private val PriorityHigh = Color(0xFFE53935)
private val PriorityMedium = Color(0xFFFB8C00)
private val PriorityLow = Color(0xFF43A047)

/**
 * ========================================
 * 月视图 - MonthViewScreen
 * ========================================
 * 显示单月日历网格
 */
@Composable
fun MonthViewScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 月份标题栏
        MonthHeader(
            yearMonth = uiState.currentMonth,
            onPreviousMonth = { viewModel.previousMonth() },
            onNextMonth = { viewModel.nextMonth() },
            onGoToToday = { viewModel.goToToday() }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 星期标题行
        WeekdayHeader()
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // 日历网格（固定高度）
        CalendarGrid(
            yearMonth = uiState.currentMonth,
            selectedDate = uiState.selectedDate,
            events = uiState.eventsForMonth,
            onDateSelected = { viewModel.selectDate(it) },
            modifier = Modifier.height(300.dp)
        )
        
        Divider()
        
        SelectedDateTodos(
            date = uiState.selectedDate,
            events = uiState.eventsForSelectedDate,
            onEventClick = { viewModel.showEditDialog(it) },
            onEventToggle = { viewModel.toggleEventComplete(it) },
            onEventDelete = { viewModel.deleteEvent(it.id) }
        )
    }
}

/**
 * ========================================
 * 月份标题栏
 * ========================================
 */
@Composable
fun MonthHeader(
    yearMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onGoToToday: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "上个月",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${yearMonth.year}年${yearMonth.monthValue}月",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "点击「今天」返回今日",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 今天按钮
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onGoToToday() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "今天",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            IconButton(onClick = onNextMonth) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "下个月",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * ========================================
 * 星期标题行
 * ========================================
 */
@Composable
fun WeekdayHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        val weekdays = listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
            DayOfWeek.SUNDAY
        )
        
        weekdays.forEach { day ->
            Text(
                text = day.getDisplayName(TextStyle.SHORT, Locale.CHINESE),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * ========================================
 * 日历网格
 * ========================================
 */
@Composable
fun CalendarGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    events: List<CalendarEvent>,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        val daysInMonth = getDaysInMonth(yearMonth)
        val firstDayOfMonth = yearMonth.atDay(1)
        val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value // 1 = Monday
        
        // 计算需要补充的空白天数
        val emptyDays = if (firstDayOfWeek == 7) 0 else firstDayOfWeek
        val totalCells = emptyDays + daysInMonth.size
        val rows = (totalCells + 6) / 7
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp)
        ) {
            // 空白单元格
            items(emptyDays) {
                Box(modifier = Modifier.aspectRatio(1f))
            }
            
            // 日期单元格
            items(daysInMonth.size) { index ->
                val date = daysInMonth[index]
                val isToday = date == LocalDate.now()
                val isSelected = date == selectedDate
                val dateEvents = events.filter { it.date == date }
                
                DayCell(
                    date = date,
                    isToday = isToday,
                    isSelected = isSelected,
                    events = dateEvents,
                    onClick = { onDateSelected(date) }
                )
            }
        }
    }
}

/**
 * ========================================
 * 日期单元格
 * ========================================
 */
@Composable
fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    events: List<CalendarEvent>,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> SelectedFill
        isToday -> TodayHighlight
        else -> Color.Transparent
    }
    
    val textColor = when {
        isSelected -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(MaterialTheme.shapes.small)
            .background(backgroundColor)
            .border(
                width = if (isToday) 1.dp else 0.dp,
                color = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = MaterialTheme.shapes.small
            )
            .clickable { onClick() }
            .padding(4.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Column {
            // 日期数字
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = textColor
            )
            
            // 待办预览
            events.take(2).forEach { event ->
                EventPreviewItem(event = event, isSelected = isSelected)
            }
            
            // 更多待办指示
            if (events.size > 2) {
                Text(
                    text = "+${events.size - 2}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * ========================================
 * 事件预览项
 * ========================================
 */
@Composable
fun EventPreviewItem(
    event: CalendarEvent,
    isSelected: Boolean
) {
    val priorityColor = when (event.priority) {
        Priority.HIGH -> PriorityHigh
        Priority.MEDIUM -> PriorityMedium
        Priority.LOW -> PriorityLow
    }
    
    val backgroundColor = if (isSelected) {
        Color.White.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val textColor = if (isSelected) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(backgroundColor)
            .border(
                width = 2.dp,
                color = priorityColor,
                shape = MaterialTheme.shapes.extraSmall
            )
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = event.title,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * ========================================
 * 获取月份所有日期
 * ========================================
 */
private fun getDaysInMonth(yearMonth: YearMonth): List<LocalDate> {
    val days = mutableListOf<LocalDate>()
    val firstDay = yearMonth.atDay(1)
    val lastDay = yearMonth.atEndOfMonth()
    
    var current = firstDay
    while (!current.isAfter(lastDay)) {
        days.add(current)
        current = current.plusDays(1)
    }
    
    return days
}

/**
 * ========================================
 * 选中日期的待办列表（底部面板）
 * ========================================
 */
@Composable
fun SelectedDateTodos(
    date: LocalDate,
    events: List<CalendarEvent>,
    onEventClick: (CalendarEvent) -> Unit,
    onEventToggle: (CalendarEvent) -> Unit,
    onEventDelete: (CalendarEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Text(
            text = "${date.monthValue}月${date.dayOfMonth}日 待办 (${events.size}项)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
        )
        
        if (events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "当日暂无待办事项",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 8.dp,
                    bottom = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(events, key = { index, event -> event.id }) { index, event ->
                    Column {
                        TodoListItemCompact(
                            event = event,
                            onToggleComplete = { onEventToggle(event) },
                            onEdit = { onEventClick(event) },
                            onDelete = { onEventDelete(event) }
                        )
                        // 顶部边框
                        if (index > 0) {
                            Divider(
                                modifier = Modifier.fillMaxWidth(),
                                color = EVENT_BORDER_COLOR,
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }
        }
    }
}  // <-- 添加了闭合括号关闭 SelectedDateTodos 函数

/**
 * ========================================
 * 紧凑型待办列表项
 * ========================================
 */
@Composable
fun TodoListItemCompact(
    event: CalendarEvent,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (event.priority) {
        Priority.HIGH -> PriorityHigh
        Priority.MEDIUM -> PriorityMedium
        Priority.LOW -> PriorityLow
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = EVENT_BORDER_COLOR,
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(priorityColor)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (event.eventType == EventType.LONG) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "长",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (event.isCompleted) TextDecoration.LineThrough else null,
                        color = if (event.isCompleted)
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        else 
                            MaterialTheme.colorScheme.onSurface
                    )
                }
                
                if (event.startTime != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = event.startTime.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (event.isCompleted)
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            TextButton(
                onClick = onToggleComplete,
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = if (event.isCompleted) "撤销" else "完成",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
