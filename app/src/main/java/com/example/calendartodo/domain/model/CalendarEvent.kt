package com.example.calendartodo.domain.model

import java.time.LocalDate
import java.time.LocalTime

/**
 * ========================================
 * 日历事件领域模型 - CalendarEvent
 * ========================================
 * 业务层使用的领域模型
 * 与数据层实体分离，便于后期扩展
 */
data class CalendarEvent(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val date: LocalDate,
    val startTime: LocalTime? = null,  // 短事项专用
    val endDate: LocalDate? = null,    // 长事项专用
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val eventType: EventType = EventType.SHORT,
    val progress: Int = 0,  // 0-100 长事项进度
    val reminderTime: Long? = null,  // 提醒时间戳
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * 判断是否为长事项
     */
    val isLongTerm: Boolean
        get() = eventType == EventType.LONG
    
    /**
     * 判断是否已过期（未完成的过去事件）
     */
    val isExpired: Boolean
        get() = !isCompleted && date.isBefore(LocalDate.now())
    
    /**
     * 判断是否有时间
     */
    val hasTime: Boolean
        get() = startTime != null
}

/**
 * ========================================
 * 优先级枚举 - Priority
 * ========================================
 */
enum class Priority {
    HIGH,    // 高优先级 - 红色
    MEDIUM,  // 中优先级 - 橙色
    LOW      // 低优先级 - 蓝色
}

/**
 * ========================================
 * 事件类型枚举 - EventType
 * ========================================
 */
enum class EventType {
    SHORT,  // 短事项 - 单日事件
    LONG    // 长事项 - 跨多天
}
