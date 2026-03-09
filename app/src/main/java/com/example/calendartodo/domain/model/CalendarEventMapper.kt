package com.example.calendartodo.domain.model

import com.example.calendartodo.data.local.entity.CalendarEventEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * ========================================
 * 实体与领域模型映射工具
 * ========================================
 * 提供 Entity <-> Domain 之间的转换
 */
object CalendarEventMapper {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    
    /**
     * Entity 转换为 Domain 模型
     */
    fun toDomain(entity: CalendarEventEntity): CalendarEvent {
        return CalendarEvent(
            id = entity.id,
            title = entity.title,
            date = LocalDate.parse(entity.date, dateFormatter),
            startTime = entity.startTime?.let { LocalTime.parse(it, timeFormatter) },
            endDate = entity.endDate?.let { LocalDate.parse(it, dateFormatter) },
            isCompleted = entity.isCompleted,
            priority = Priority.valueOf(entity.priority.uppercase()),
            eventType = EventType.valueOf(entity.eventType.uppercase()),
            progress = entity.progress,
            reminderTime = entity.reminderTime,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
    
    /**
     * Domain 模型转换为 Entity
     */
    fun toEntity(event: CalendarEvent): CalendarEventEntity {
        return CalendarEventEntity(
            id = event.id,
            title = event.title,
            date = event.date.format(dateFormatter),
            startTime = event.startTime?.format(timeFormatter),
            endDate = event.endDate?.format(dateFormatter),
            isCompleted = event.isCompleted,
            priority = event.priority.name.lowercase(),
            eventType = event.eventType.name.lowercase(),
            progress = event.progress,
            reminderTime = event.reminderTime,
            createdAt = event.createdAt,
            updatedAt = event.updatedAt
        )
    }
    
    /**
     * 批量转换 Entity 列表为 Domain 列表
     */
    fun toDomainList(entities: List<CalendarEventEntity>): List<CalendarEvent> {
        return entities.map { toDomain(it) }
    }
    
    /**
     * 批量转换 Domain 列表为 Entity 列表
     */
    fun toEntityList(events: List<CalendarEvent>): List<CalendarEventEntity> {
        return events.map { toEntity(it) }
    }
}
