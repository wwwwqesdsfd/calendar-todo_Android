package com.example.calendartodo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.calendartodo.data.local.entity.CalendarEventEntity
import kotlinx.coroutines.flow.Flow

/**
 * ========================================
 * 日历事件 DAO - CalendarEventDao
 * ========================================
 * 数据访问对象
 * 提供对 calendar_events 表的 CRUD 操作
 */
@Dao
interface CalendarEventDao {
    
    /**
     * 获取指定日期的所有事件
     */
    @Query("SELECT * FROM calendar_events WHERE date = :date ORDER BY start_time ASC")
    fun getEventsForDate(date: String): Flow<List<CalendarEventEntity>>
    
    /**
     * 获取指定月份的所有事件
     */
    @Query("""
        SELECT * FROM calendar_events 
        WHERE substr(date, 1, 7) = :yearMonth 
        ORDER BY date ASC, start_time ASC
    """)
    fun getEventsForMonth(yearMonth: String): Flow<List<CalendarEventEntity>>
    
    /**
     * 获取指定日期范围的所有事件
     */
    @Query("""
        SELECT * FROM calendar_events 
        WHERE date BETWEEN :startDate AND :endDate 
        ORDER BY date ASC, start_time ASC
    """)
    fun getEventsForDateRange(startDate: String, endDate: String): Flow<List<CalendarEventEntity>>
    
    /**
     * 搜索事件（按标题模糊匹配）
     */
    @Query("SELECT * FROM calendar_events WHERE title LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchEvents(query: String): Flow<List<CalendarEventEntity>>
    
    /**
     * 获取所有事件
     */
    @Query("SELECT * FROM calendar_events ORDER BY date DESC")
    suspend fun getAllEvents(): List<CalendarEventEntity>
    
    /**
     * 根据 ID 获取单个事件
     */
    @Query("SELECT * FROM calendar_events WHERE id = :id")
    suspend fun getEventById(id: Long): CalendarEventEntity?
    
    /**
     * 获取今日待办数量
     */
    @Query("SELECT COUNT(*) FROM calendar_events WHERE date = :date AND is_completed = 0")
    suspend fun getPendingCountForDate(date: String): Int
    
    /**
     * 插入单个事件
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CalendarEventEntity)
    
    /**
     * 批量插入事件
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<CalendarEventEntity>)
    
    /**
     * 更新事件
     */
    @Update
    suspend fun update(event: CalendarEventEntity)
    
    /**
     * 删除事件
     */
    @Delete
    suspend fun delete(event: CalendarEventEntity)
    
    /**
     * 根据 ID 删除事件
     */
    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    /**
     * 删除指定日期的所有事件
     */
    @Query("DELETE FROM calendar_events WHERE date = :date")
    suspend fun deleteEventsForDate(date: String)
    
    /**
     * 获取统计信息
     */
    @Query("SELECT COUNT(*) FROM calendar_events")
    suspend fun getTotalCount(): Int
    
    @Query("SELECT COUNT(*) FROM calendar_events WHERE is_completed = 1")
    suspend fun getCompletedCount(): Int
    
    @Query("SELECT COUNT(*) FROM calendar_events WHERE is_completed = 0")
    suspend fun getPendingCount(): Int
    
    /**
     * 获取需要提醒的事件
     */
    @Query("SELECT * FROM calendar_events WHERE reminder_time IS NOT NULL AND reminder_time > :currentTime AND is_completed = 0")
    suspend fun getEventsWithReminder(currentTime: Long): List<CalendarEventEntity>
}
