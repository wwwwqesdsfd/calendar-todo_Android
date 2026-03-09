package com.example.calendartodo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ========================================
 * 日历事件实体 - CalendarEventEntity
 * ========================================
 * 对应数据库表 calendar_events
 * 用于 Room 数据库存储
 */
@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey
    val id: Long,
    
    @ColumnInfo(name = "title")
    val title: String,
    
    @ColumnInfo(name = "date")
    val date: String,  // 格式: "yyyy-MM-dd"
    
    @ColumnInfo(name = "start_time")
    val startTime: String?,  // 格式: "HH:mm" 短事项专用
    
    @ColumnInfo(name = "end_date")
    val endDate: String?,  // 格式: "yyyy-MM-dd" 长事项专用
    
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    
    @ColumnInfo(name = "priority")
    val priority: String = "medium",  // high, medium, low
    
    @ColumnInfo(name = "event_type")
    val eventType: String = "short",  // short, long
    
    @ColumnInfo(name = "progress")
    val progress: Int = 0,  // 0-100 长事项进度
    
    @ColumnInfo(name = "reminder_time")
    val reminderTime: Long? = null,  // 提醒时间戳
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
