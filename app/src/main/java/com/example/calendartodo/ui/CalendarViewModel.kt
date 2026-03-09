package com.example.calendartodo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendartodo.data.preferences.PreferencesManager
import com.example.calendartodo.data.preferences.ThemeMode
import com.example.calendartodo.domain.model.CalendarEvent
import com.example.calendartodo.domain.model.EventType
import com.example.calendartodo.domain.model.Priority
import com.example.calendartodo.domain.repository.EventStatistics
import com.example.calendartodo.domain.usecase.DeleteEventUseCase
import com.example.calendartodo.domain.usecase.ExportEventsUseCase
import com.example.calendartodo.domain.usecase.GetEventsForDateRangeUseCase
import com.example.calendartodo.domain.usecase.GetEventsForMonthUseCase
import com.example.calendartodo.domain.usecase.GetEventsForDateUseCase
import com.example.calendartodo.domain.usecase.GetStatisticsUseCase
import com.example.calendartodo.domain.usecase.ImportEventsUseCase
import com.example.calendartodo.domain.usecase.SaveEventUseCase
import com.example.calendartodo.domain.usecase.SearchEventsUseCase
import com.example.calendartodo.domain.usecase.ToggleEventCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/**
 * ========================================
 * 日历待办状态 - CalendarUiState
 * ========================================
 * UI 层状态封装
 */
data class CalendarUiState(
    // 当前日期
    val selectedDate: LocalDate = LocalDate.now(),
    val currentMonth: YearMonth = YearMonth.now(),
    val currentWeekStart: LocalDate = LocalDate.now().minusDays(LocalDate.now().dayOfWeek.value.toLong() - 1),
    
    // 视图模式
    val viewMode: ViewMode = ViewMode.MONTH,
    
    // 事件数据
    val eventsForMonth: List<CalendarEvent> = emptyList(),
    val eventsForSelectedDate: List<CalendarEvent> = emptyList(),
    val eventsForCurrentWeek: List<CalendarEvent> = emptyList(),
    
    // 搜索
    val searchQuery: String = "",
    val searchResults: List<CalendarEvent> = emptyList(),
    val isSearching: Boolean = false,
    
    // 统计
    val statistics: EventStatistics = EventStatistics(0, 0, 0),
    
    // 主题
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    
    // 编辑状态
    val editingEvent: CalendarEvent? = null,
    val isAddEditDialogVisible: Boolean = false,
    
    // 加载状态
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * ========================================
 * 视图模式枚举
 * ========================================
 */
enum class ViewMode {
    MONTH,  // 月视图
    WEEK,   // 周视图
    DAY     // 日视图
}

/**
 * ========================================
 * 日历 ViewModel - CalendarViewModel
 * ========================================
 * 管理日历 UI 状态和业务逻辑
 */
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getEventsForMonth: GetEventsForMonthUseCase,
    private val getEventsForDate: GetEventsForDateUseCase,
    private val getEventsForDateRange: GetEventsForDateRangeUseCase,
    private val searchEvents: SearchEventsUseCase,
    private val saveEvent: SaveEventUseCase,
    private val deleteEvent: DeleteEventUseCase,
    private val toggleEventCompletion: ToggleEventCompletionUseCase,
    private val getStatistics: GetStatisticsUseCase,
    private val exportEvents: ExportEventsUseCase,
    private val importEvents: ImportEventsUseCase,
    private val preferencesManager: PreferencesManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()
    
    init {
        // 加载主题设置
        viewModelScope.launch {
            preferencesManager.themeMode.collect { theme ->
                _uiState.value = _uiState.value.copy(themeMode = theme)
            }
        }
        
        // 加载初始数据
        loadMonthEvents()
        loadSelectedDateEvents()
        loadStatistics()
    }
    
    // ========================================
    // 日期操作
    // ========================================
    
    /**
     * 选择日期
     */
    fun selectDate(date: LocalDate) {
        _uiState.value = _uiState.value.copy(selectedDate = date)
        loadSelectedDateEvents()
    }
    
    /**
     * 切换视图模式
     */
    fun switchViewMode(mode: ViewMode) {
        _uiState.value = _uiState.value.copy(viewMode = mode)
    }
    
    /**
     * 上一个月
     */
    fun previousMonth() {
        val newMonth = _uiState.value.currentMonth.minusMonths(1)
        _uiState.value = _uiState.value.copy(
            currentMonth = newMonth,
            selectedDate = newMonth.atDay(1)
        )
        loadMonthEvents()
        loadSelectedDateEvents()
    }
    
    /**
     * 下一个月
     */
    fun nextMonth() {
        val newMonth = _uiState.value.currentMonth.plusMonths(1)
        _uiState.value = _uiState.value.copy(
            currentMonth = newMonth,
            selectedDate = newMonth.atDay(1)
        )
        loadMonthEvents()
        loadSelectedDateEvents()
    }
    
    /**
     * 上一周
     */
    fun previousWeek() {
        val newWeekStart = _uiState.value.currentWeekStart.minusWeeks(1)
        _uiState.value = _uiState.value.copy(
            currentWeekStart = newWeekStart,
            selectedDate = newWeekStart
        )
        loadWeekEvents()
        loadSelectedDateEvents()
    }
    
    /**
     * 下一周
     */
    fun nextWeek() {
        val newWeekStart = _uiState.value.currentWeekStart.plusWeeks(1)
        _uiState.value = _uiState.value.copy(
            currentWeekStart = newWeekStart,
            selectedDate = newWeekStart
        )
        loadWeekEvents()
        loadSelectedDateEvents()
    }
    
    /**
     * 跳转到今天
     */
    fun goToToday() {
        val today = LocalDate.now()
        _uiState.value = _uiState.value.copy(
            selectedDate = today,
            currentMonth = YearMonth.from(today),
            currentWeekStart = today.minusDays(today.dayOfWeek.value.toLong() - 1)
        )
        loadMonthEvents()
        loadWeekEvents()
        loadSelectedDateEvents()
    }
    
    // ========================================
    // 事件操作
    // ========================================
    
    /**
     * 加载指定月份的事件
     */
    private fun loadMonthEvents() {
        viewModelScope.launch {
            val month = _uiState.value.currentMonth
            getEventsForMonth(month.year, month.monthValue)
                .collect { events ->
                    _uiState.value = _uiState.value.copy(eventsForMonth = events)
                }
        }
    }
    
    /**
     * 加载当前周的事件
     */
    private fun loadWeekEvents() {
        viewModelScope.launch {
            val weekStart = _uiState.value.currentWeekStart
            val weekEnd = weekStart.plusDays(6)
            getEventsForDateRange(weekStart, weekEnd)
                .collect { events ->
                    _uiState.value = _uiState.value.copy(eventsForCurrentWeek = events)
                }
        }
    }
    
    /**
     * 加载选中日期的事件
     */
    private fun loadSelectedDateEvents() {
        viewModelScope.launch {
            val date = _uiState.value.selectedDate
            getEventsForDate(date)
                .collect { events ->
                    _uiState.value = _uiState.value.copy(eventsForSelectedDate = events)
                }
        }
    }
    
    /**
     * 加载统计信息
     */
    private fun loadStatistics() {
        viewModelScope.launch {
            val stats = getStatistics()
            _uiState.value = _uiState.value.copy(statistics = stats)
        }
    }
    
    /**
     * 添加或更新事件
     */
    fun saveEvent(
        title: String,
        date: LocalDate,
        startTime: String? = null,
        endDate: LocalDate? = null,
        priority: Priority = Priority.MEDIUM,
        eventType: EventType = EventType.SHORT,
        progress: Int = 0,
        existingEventId: Long? = null
    ) {
        viewModelScope.launch {
            val event = CalendarEvent(
                id = existingEventId ?: System.currentTimeMillis(),
                title = title,
                date = date,
                startTime = startTime?.let { java.time.LocalTime.parse(it) },
                endDate = endDate,
                priority = priority,
                eventType = eventType,
                progress = progress
            )
            saveEvent(event)
            hideAddEditDialog()
            loadMonthEvents()
            loadSelectedDateEvents()
            loadStatistics()
        }
    }
    
    /**
     * 删除事件
     */
    fun deleteEvent(eventId: Long) {
        viewModelScope.launch {
            deleteEvent(eventId)
            loadMonthEvents()
            loadSelectedDateEvents()
            loadStatistics()
        }
    }
    
    /**
     * 切换事件完成状态
     */
    fun toggleEventComplete(event: CalendarEvent) {
        viewModelScope.launch {
            toggleEventCompletion(event)
            loadMonthEvents()
            loadSelectedDateEvents()
            loadStatistics()
        }
    }
    
    // ========================================
    // 搜索
    // ========================================
    
    /**
     * 更新搜索查询
     */
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            isSearching = query.isNotEmpty()
        )
        if (query.isNotEmpty()) {
            performSearch(query)
        }
    }
    
    /**
     * 执行搜索
     */
    private fun performSearch(query: String) {
        viewModelScope.launch {
            searchEvents(query).collect { results ->
                _uiState.value = _uiState.value.copy(searchResults = results)
            }
        }
    }
    
    /**
     * 清空搜索
     */
    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            searchResults = emptyList(),
            isSearching = false
        )
    }
    
    // ========================================
    // 主题设置
    // ========================================
    
    /**
     * 设置主题模式
     */
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesManager.setThemeMode(mode)
        }
    }
    
    // ========================================
    // 对话框操作
    // ========================================
    
    /**
     * 显示添加事件对话框
     */
    fun showAddDialog(date: LocalDate = _uiState.value.selectedDate) {
        _uiState.value = _uiState.value.copy(
            editingEvent = CalendarEvent(
                id = System.currentTimeMillis(),
                title = "",
                date = date
            ),
            isAddEditDialogVisible = true
        )
    }
    
    /**
     * 显示编辑事件对话框
     */
    fun showEditDialog(event: CalendarEvent) {
        _uiState.value = _uiState.value.copy(
            editingEvent = event,
            isAddEditDialogVisible = true
        )
    }
    
    /**
     * 隐藏添加/编辑对话框
     */
    fun hideAddEditDialog() {
        _uiState.value = _uiState.value.copy(
            editingEvent = null,
            isAddEditDialogVisible = false
        )
    }
    
    // ========================================
    // 数据导入导出
    // ========================================
    
    /**
     * 导出所有事件
     */
    suspend fun exportAllEvents(): List<CalendarEvent> {
        return exportEvents()
    }
    
    /**
     * 导入事件
     */
    fun importEventsList(events: List<CalendarEvent>) {
        viewModelScope.launch {
            importEvents(events)
            loadMonthEvents()
            loadSelectedDateEvents()
            loadStatistics()
        }
    }
}
