package com.example.calendartodo.domain.repository

import com.example.calendartodo.domain.model.CalendarEvent
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * ========================================
 * 日历仓库接口 - CalendarRepository
 * ========================================
 * 定义数据操作契约
 * 遵循依赖倒置原则
 */
interface CalendarRepository {
    
    /**
     * 获取指定日期的所有事件
     */
    fun getEventsForDate(date: LocalDate): Flow<List<CalendarEvent>>
    
    /**
     * 获取指定月份的所有事件
     */
    fun getEventsForMonth(year: Int, month: Int): Flow<List<CalendarEvent>>
    
    /**
     * 获取指定日期范围的所有事件
     */
    fun getEventsForDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<CalendarEvent>>
    
    /**
     * 搜索事件
     */
    fun searchEvents(query: String): Flow<List<CalendarEvent>>
    
    /**
     * 获取所有事件
     */
    suspend fun getAllEvents(): List<CalendarEvent>
    
    /**
     * 根据 ID 获取单个事件
     */
    suspend fun getEventById(id: Long): CalendarEvent?
    
    /**
     * 获取今日待办数量
     */
    suspend fun getPendingCountForDate(date: LocalDate): Int
    
    /**
     * 插入或更新事件
     */
    suspend fun saveEvent(event: CalendarEvent)
    
    /**
     * 删除事件
     */
    suspend fun deleteEvent(event: CalendarEvent)
    
    /**
     * 根据 ID 删除事件
     */
    suspend fun deleteEventById(id: Long)
    
    /**
     * 批量导入事件
     */
    suspend fun importEvents(events: List<CalendarEvent>)
    
    /**
     * 获取统计信息
     */
    suspend fun getStatistics(): EventStatistics
    
    /**
     * 获取需要提醒的事件
     */
    suspend fun getEventsWithReminder(): List<CalendarEvent>
}

/**
 * ========================================
 * 事件统计信息
 * ========================================
 */
data class EventStatistics(
    val totalCount: Int,
    val completedCount: Int,
    val pendingCount: Int
)
