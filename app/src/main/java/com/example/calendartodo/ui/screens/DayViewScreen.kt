package com.example.calendartodo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.calendartodo.domain.model.CalendarEvent
import com.example.calendartodo.domain.model.Priority
import com.example.calendartodo.ui.CalendarUiState
import com.example.calendartodo.ui.CalendarViewModel
import com.example.calendartodo.ui.theme.PriorityHigh
import com.example.calendartodo.ui.theme.PriorityLow
import com.example.calendartodo.ui.theme.PriorityMedium
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/**
 * ========================================
 * 日视图 - DayViewScreen
 * ========================================
 * 显示单日 24 小时时间轴
 */
@Composable
fun DayViewScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 日期标题
        DayHeader(
            date = uiState.selectedDate,
            eventCount = uiState.eventsForSelectedDate.size
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 时间轴
        DayTimeline(
            date = uiState.selectedDate,
            events = uiState.eventsForSelectedDate,
            onEventClick = { viewModel.showEditDialog(it) },
            onEventToggleComplete = { viewModel.toggleEventComplete(it) },
            onEventDelete = { viewModel.deleteEvent(it.id) }
        )
    }
}

/**
 * ========================================
 * 日期标题
 * ========================================
 */
@Composable
fun DayHeader(
    date: LocalDate,
    eventCount: Int
) {
    val isToday = date == LocalDate.now()
    val dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.CHINESE)
    val formatter = DateTimeFormatter.ofPattern("yyyy年M月d日")
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = date.format(formatter),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayOfWeek,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            if (isToday) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "今天",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = "$eventCount 项待办",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * ========================================
 * 日时间轴
 * ========================================
 */
@Composable
fun DayTimeline(
    date: LocalDate,
    events: List<CalendarEvent>,
    onEventClick: (CalendarEvent) -> Unit,
    onEventToggleComplete: (CalendarEvent) -> Unit,
    onEventDelete: (CalendarEvent) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        // 24 小时时间轴
        items((0..23).toList()) { hour ->
            val hourEvents = events.filter { event ->
                event.startTime?.hour == hour
            }
            
            DayTimelineRow(
                hour = hour,
                events = hourEvents,
                date = date,
                onEventClick = onEventClick,
                onEventToggleComplete = onEventToggleComplete,
                onEventDelete = onEventDelete
            )
        }
    }
}

/**
 * ========================================
 * 日时间轴小时行
 * ========================================
 */
@Composable
fun DayTimelineRow(
    hour: Int,
    events: List<CalendarEvent>,
    date: LocalDate,
    onEventClick: (CalendarEvent) -> Unit,
    onEventToggleComplete: (CalendarEvent) -> Unit,
    onEventDelete: (CalendarEvent) -> Unit
) {
    val isCurrentHour = date == LocalDate.now() && LocalTime.now().hour == hour
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(
                if (isCurrentHour) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else Color.Transparent
            )
    ) {
        // 时间标签
        Box(
            modifier = Modifier
                .width(60.dp)
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Text(
                text = String.format("%02d:00", hour),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // 分割线
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        
        // 事件区域
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            events.forEach { event ->
                EventListItem(
                    event = event,
                    onClick = { onEventClick(event) },
                    onToggleComplete = { onEventToggleComplete(event) },
                    onDelete = { onEventDelete(event) }
                )
            }
        }
    }
}

/**
 * ========================================
 * 事件列表项
 * ========================================
 */
@Composable
fun EventListItem(
    event: CalendarEvent,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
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
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 优先级指示条
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(priorityColor)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // 复选框
            Checkbox(
                checked = event.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )
            
            // 事件内容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (event.isCompleted) TextDecoration.LineThrough else null,
                    color = if (event.isCompleted) 
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.onSurface
                )
                
                if (event.startTime != null) {
                    Text(
                        text = event.startTime.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // 删除按钮
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
