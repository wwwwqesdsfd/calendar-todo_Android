package com.example.calendartodo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.calendartodo.domain.model.CalendarEvent
import com.example.calendartodo.ui.CalendarUiState
import com.example.calendartodo.ui.CalendarViewModel
import com.example.calendartodo.ui.theme.SelectedFill
import com.example.calendartodo.ui.theme.TodayHighlight
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

/**
 * ========================================
 * 周视图 - WeekViewScreen
 * ========================================
 * 显示一周七天的时间轴视图
 */
@Composable
fun WeekViewScreen(
    viewModel: CalendarViewModel,
    uiState: CalendarUiState
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 周标题栏
        WeekHeader(
            weekStart = uiState.currentWeekStart,
            onPreviousWeek = { viewModel.previousWeek() },
            onNextWeek = { viewModel.nextWeek() },
            onGoToToday = { viewModel.goToToday() }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 周日期行
        WeekDateRow(
            weekStart = uiState.currentWeekStart,
            selectedDate = uiState.selectedDate,
            events = uiState.eventsForCurrentWeek,
            onDateSelected = { viewModel.selectDate(it) }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // 时间轴内容
        WeekTimeline(
            selectedDate = uiState.selectedDate,
            events = uiState.eventsForCurrentWeek.filter { it.date == uiState.selectedDate }
        )
    }
}

/**
 * ========================================
 * 周标题栏
 * ========================================
 */
@Composable
fun WeekHeader(
    weekStart: LocalDate,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onGoToToday: () -> Unit
) {
    val weekEnd = weekStart.plusDays(6)
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousWeek) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "上一周"
            )
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${weekStart.monthValue}月 ${weekStart.dayOfMonth}日 - ${weekEnd.monthValue}月 ${weekEnd.dayOfMonth}日",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onGoToToday() }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "今天",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        
        IconButton(onClick = onNextWeek) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "下一周"
            )
        }
    }
}

/**
 * ========================================
 * 周日期行
 * ========================================
 */
@Composable
fun WeekDateRow(
    weekStart: LocalDate,
    selectedDate: LocalDate,
    events: List<CalendarEvent>,
    onDateSelected: (LocalDate) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(7) { index ->
            val date = weekStart.plusDays(index.toLong())
            val isToday = date == LocalDate.now()
            val isSelected = date == selectedDate
            val dayEvents = events.filter { it.date == date }
            
            WeekDayCell(
                date = date,
                isToday = isToday,
                isSelected = isSelected,
                eventCount = dayEvents.size,
                onClick = { onDateSelected(date) }
            )
        }
    }
}

/**
 * ========================================
 * 周日期单元格
 * ========================================
 */
@Composable
fun WeekDayCell(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    eventCount: Int,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> SelectedFill
        isToday -> TodayHighlight
        else -> Color.Transparent
    }
    
    val textColor = when {
        isSelected -> Color.White
        isToday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    
    Column(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINESE),
            style = MaterialTheme.typography.labelSmall,
            color = textColor.copy(alpha = 0.8f)
        )
        
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
        
        if (eventCount > 0) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) Color.White.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.primary
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = eventCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) Color.White else Color.White
                )
            }
        }
    }
}

/**
 * ========================================
 * 时间轴
 * ========================================
 */
@Composable
fun WeekTimeline(
    selectedDate: LocalDate,
    events: List<CalendarEvent>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        // 24 小时时间轴
        items((0..23).toList()) { hour ->
            val hourEvents = events.filter { 
                it.startTime?.hour == hour 
            }
            
            TimelineHourRow(
                hour = hour,
                events = hourEvents,
                isCurrentHour = selectedDate == LocalDate.now() && LocalTime.now().hour == hour
            )
        }
    }
}

/**
 * ========================================
 * 时间轴小时行
 * ========================================
 */
@Composable
fun TimelineHourRow(
    hour: Int,
    events: List<CalendarEvent>,
    isCurrentHour: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(
                if (isCurrentHour) TodayHighlight.copy(alpha = 0.3f)
                else Color.Transparent
            )
    ) {
        // 时间标签
        Box(
            modifier = Modifier
                .width(60.dp)
                .fillMaxHeight()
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
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        
        // 事件区域
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(4.dp)
        ) {
            events.forEach { event ->
                EventCard(event = event)
            }
        }
    }
}

/**
 * ========================================
 * 事件卡片
 * ========================================
 */
@Composable
fun EventCard(event: CalendarEvent) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(8.dp)
    ) {
        Text(
            text = event.title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

// 圆形形状
private val CircleShape = androidx.compose.foundation.shape.CircleShape
