package com.example.calendartodo.data.repository

import com.example.calendartodo.data.local.dao.CalendarEventDao
import com.example.calendartodo.domain.model.CalendarEvent
import com.example.calendartodo.domain.model.CalendarEventMapper.toDomain
import com.example.calendartodo.domain.model.CalendarEventMapper.toDomainList
import com.example.calendartodo.domain.model.CalendarEventMapper.toEntity
import com.example.calendartodo.domain.model.CalendarEventMapper.toEntityList
import com.example.calendartodo.domain.repository.CalendarRepository
import com.example.calendartodo.domain.repository.EventStatistics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ========================================
 * 日历仓库实现 - CalendarRepositoryImpl
 * ========================================
 * 实现 CalendarRepository 接口
 * 负责数据层与领域层的桥接
 */
@Singleton
class CalendarRepositoryImpl @Inject constructor(
    private val calendarEventDao: CalendarEventDao
) : CalendarRepository {
    
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    override fun getEventsForDate(date: LocalDate): Flow<List<CalendarEvent>> {
        return calendarEventDao.getEventsForDate(date.format(dateFormatter))
            .map { toDomainList(it) }
    }
    
    override fun getEventsForMonth(year: Int, month: Int): Flow<List<CalendarEvent>> {
        val yearMonth = String.format("%04d-%02d", year, month)
        return calendarEventDao.getEventsForMonth(yearMonth)
            .map { toDomainList(it) }
    }
    
    override fun getEventsForDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<CalendarEvent>> {
        return calendarEventDao.getEventsForDateRange(
            startDate.format(dateFormatter),
            endDate.format(dateFormatter)
        ).map { toDomainList(it) }
    }
    
    override fun searchEvents(query: String): Flow<List<CalendarEvent>> {
        return calendarEventDao.searchEvents(query)
            .map { toDomainList(it) }
    }
    
    override suspend fun getAllEvents(): List<CalendarEvent> {
        return toDomainList(calendarEventDao.getAllEvents())
    }
    
    override suspend fun getEventById(id: Long): CalendarEvent? {
        return calendarEventDao.getEventById(id)?.let { toDomain(it) }
    }
    
    override suspend fun getPendingCountForDate(date: LocalDate): Int {
        return calendarEventDao.getPendingCountForDate(date.format(dateFormatter))
    }
    
    override suspend fun saveEvent(event: CalendarEvent) {
        calendarEventDao.insert(toEntity(event))
    }
    
    override suspend fun deleteEvent(event: CalendarEvent) {
        calendarEventDao.delete(toEntity(event))
    }
    
    override suspend fun deleteEventById(id: Long) {
        calendarEventDao.deleteById(id)
    }
    
    override suspend fun importEvents(events: List<CalendarEvent>) {
        calendarEventDao.insertAll(toEntityList(events))
    }
    
    override suspend fun getStatistics(): EventStatistics {
        return EventStatistics(
            totalCount = calendarEventDao.getTotalCount(),
            completedCount = calendarEventDao.getCompletedCount(),
            pendingCount = calendarEventDao.getPendingCount()
        )
    }
    
    override suspend fun getEventsWithReminder(): List<CalendarEvent> {
        return toDomainList(calendarEventDao.getEventsWithReminder(System.currentTimeMillis()))
    }
}
