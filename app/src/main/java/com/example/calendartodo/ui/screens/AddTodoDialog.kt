package com.example.calendartodo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.calendartodo.domain.model.CalendarEvent
import com.example.calendartodo.domain.model.EventType
import com.example.calendartodo.domain.model.Priority
import com.example.calendartodo.ui.theme.PriorityHigh
import com.example.calendartodo.ui.theme.PriorityLow
import com.example.calendartodo.ui.theme.PriorityMedium
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTodoDialog(
    editingEvent: CalendarEvent? = null,
    selectedDate: LocalDate = LocalDate.now(),
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        date: LocalDate,
        startTime: String?,
        endDate: LocalDate?,
        priority: Priority,
        eventType: EventType,
        progress: Int
    ) -> Unit
) {
    var title by remember { mutableStateOf(editingEvent?.title ?: "") }
    var date by remember { mutableStateOf(editingEvent?.date ?: selectedDate) }
    var startTime by remember { mutableStateOf(editingEvent?.startTime?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "") }
    var endDate by remember { mutableStateOf(editingEvent?.endDate) }
    var priority by remember { mutableIntStateOf(editingEvent?.priority?.ordinal ?: Priority.MEDIUM.ordinal) }
    var eventType by remember { mutableIntStateOf(editingEvent?.eventType?.ordinal ?: EventType.SHORT.ordinal) }
    var progress by remember { mutableFloatStateOf((editingEvent?.progress ?: 0).toFloat()) }
    
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val isEditing = editingEvent != null
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // 标题栏
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) "编辑待办" else "添加待办",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "关闭")
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // 标题输入
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("待办标题") },
                    placeholder = { Text("请输入待办事项") },
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 类型选择
                Text(
                    text = "类型",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TypeChip(
                        text = "短事项",
                        selected = eventType == EventType.SHORT.ordinal,
                        onClick = { eventType = EventType.SHORT.ordinal },
                        modifier = Modifier.weight(1f)
                    )
                    TypeChip(
                        text = "长事项",
                        selected = eventType == EventType.LONG.ordinal,
                        onClick = { eventType = EventType.LONG.ordinal },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 日期选择
                if (eventType == EventType.SHORT.ordinal) {
                    // 短事项：单个日期 + 时间
                    OutlinedTextField(
                        value = date.format(dateFormatter),
                        onValueChange = { /* 日期选择器 */ },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("日期") },
                        readOnly = true,
                        enabled = false
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("时间 (可选，如 14:00)") },
                        placeholder = { Text("HH:mm 格式") },
                        singleLine = true
                    )
                } else {
                    // 长事项：开始日期 + 结束日期
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = date.format(dateFormatter),
                            onValueChange = { },
                            modifier = Modifier.weight(1f),
                            label = { Text("开始日期") },
                            readOnly = true,
                            enabled = false
                        )
                        OutlinedTextField(
                            value = endDate?.format(dateFormatter) ?: "",
                            onValueChange = { },
                            modifier = Modifier.weight(1f),
                            label = { Text("结束日期") },
                            readOnly = true,
                            enabled = false
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 优先级选择
                Text(
                    text = "优先级",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PriorityChip(
                        text = "高",
                        color = PriorityHigh,
                        selected = priority == Priority.HIGH.ordinal,
                        onClick = { priority = Priority.HIGH.ordinal },
                        modifier = Modifier.weight(1f)
                    )
                    PriorityChip(
                        text = "中",
                        color = PriorityMedium,
                        selected = priority == Priority.MEDIUM.ordinal,
                        onClick = { priority = Priority.MEDIUM.ordinal },
                        modifier = Modifier.weight(1f)
                    )
                    PriorityChip(
                        text = "低",
                        color = PriorityLow,
                        selected = priority == Priority.LOW.ordinal,
                        onClick = { priority = Priority.LOW.ordinal },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // 长事项进度条
                AnimatedVisibility(visible = eventType == EventType.LONG.ordinal) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "进度: ${progress.toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = progress,
                            onValueChange = { progress = it },
                            valueRange = 0f..100f,
                            steps = 9,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        LinearProgressIndicator(
                            progress = progress / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("取消")
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val parsedTime = if (startTime.isNotBlank() && eventType == EventType.SHORT.ordinal) {
                                    try {
                                        LocalTime.parse(startTime).format(DateTimeFormatter.ofPattern("HH:mm"))
                                    } catch (e: Exception) {
                                        null
                                    }
                                } else null
                                
                                onConfirm(
                                    title,
                                    date,
                                    parsedTime,
                                    if (eventType == EventType.LONG.ordinal) date.plusDays(7) else null,
                                    Priority.entries[priority],
                                    EventType.entries[eventType],
                                    progress.toInt()
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = title.isNotBlank()
                    ) {
                        Text(if (isEditing) "保存" else "添加")
                    }
                }
            }
        }
    }
}

@Composable
fun TypeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PriorityChip(
    text: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = if (selected) color else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White else color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
