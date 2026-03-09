package com.example.calendartodo.domain.usecase

import com.example.calendartodo.domain.model.CalendarEvent
import com.example.calendartodo.domain.repository.CalendarRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

/**
 * ========================================
 * 用例基类
 * ========================================
 * 提供通用的依赖注入
 */
abstract class UseCase<Params, Result> {
    abstract suspend fun execute(params: Params): Result
}

class Params

/**
 * ========================================
 * 获取指定日期事件用例 - GetEventsForDateUseCase
 * ========================================
 */
class GetEventsForDateUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    operator fun invoke(date: LocalDate): Flow<List<CalendarEvent>> {
        return repository.getEventsForDate(date)
    }
}

/**
 * ========================================
 * 获取月份事件用例 - GetEventsForMonthUseCase
 * ========================================
 */
class GetEventsForMonthUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    operator fun invoke(year: Int, month: Int): Flow<List<CalendarEvent>> {
        return repository.getEventsForMonth(year, month)
    }
}

/**
 * ========================================
 * 获取日期范围事件用例 - GetEventsForDateRangeUseCase
 * ========================================
 */
class GetEventsForDateRangeUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    operator fun invoke(startDate: LocalDate, endDate: LocalDate): Flow<List<CalendarEvent>> {
        return repository.getEventsForDateRange(startDate, endDate)
    }
}

/**
 * ========================================
 * 搜索事件用例 - SearchEventsUseCase
 * ========================================
 */
class SearchEventsUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    operator fun invoke(query: String): Flow<List<CalendarEvent>> {
        return repository.searchEvents(query)
    }
}

/**
 * ========================================
 * 保存事件用例 - SaveEventUseCase
 * ========================================
 */
class SaveEventUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(event: CalendarEvent) {
        repository.saveEvent(event.copy(updatedAt = System.currentTimeMillis()))
    }
}

/**
 * ========================================
 * 删除事件用例 - DeleteEventUseCase
 * ========================================
 */
class DeleteEventUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(eventId: Long) {
        repository.deleteEventById(eventId)
    }
}

/**
 * ========================================
 * 切换完成状态用例 - ToggleEventCompletionUseCase
 * ========================================
 */
class ToggleEventCompletionUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(event: CalendarEvent) {
        val updatedEvent = event.copy(
            isCompleted = !event.isCompleted,
            progress = if (!event.isCompleted && event.isLongTerm) 100 else event.progress,
            updatedAt = System.currentTimeMillis()
        )
        repository.saveEvent(updatedEvent)
    }
}

/**
 * ========================================
 * 获取统计信息用例 - GetStatisticsUseCase
 * ========================================
 */
class GetStatisticsUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke() = repository.getStatistics()
}

/**
 * ========================================
 * 导入事件用例 - ImportEventsUseCase
 * ========================================
 */
class ImportEventsUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(events: List<CalendarEvent>) {
        repository.importEvents(events)
    }
}

/**
 * ========================================
 * 导出事件用例 - ExportEventsUseCase
 * ========================================
 */
class ExportEventsUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(): List<CalendarEvent> {
        return repository.getAllEvents()
    }
}
