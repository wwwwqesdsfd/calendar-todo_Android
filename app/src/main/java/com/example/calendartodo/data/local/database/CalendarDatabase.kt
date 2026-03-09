package com.example.calendartodo.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.calendartodo.data.local.dao.CalendarEventDao
import com.example.calendartodo.data.local.entity.CalendarEventEntity

/**
 * ========================================
 * 日历数据库 - CalendarDatabase
 * ========================================
 * Room 数据库配置
 * 版本管理：未来可通过 Migration 进行升级
 */
@Database(
    entities = [CalendarEventEntity::class],
    version = 1,
    exportSchema = true
)
abstract class CalendarDatabase : RoomDatabase() {
    
    /**
     * 获取日历事件 DAO
     */
    abstract fun calendarEventDao(): CalendarEventDao
    
    companion object {
        const val DATABASE_NAME = "calendar_todo_db"
    }
}
