package com.example.calendartodo.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ========================================
 * 用户偏好设置管理器 - PreferencesManager
 * ========================================
 * 使用 DataStore 存储用户偏好设置
 * 包括主题、通知开关等
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calendar_preferences")
    
    companion object {
        // 主题模式
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        
        // 通知开关
        private val NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
        
        // 默认提醒时间（分钟）
        private val DEFAULT_REMINDER_MINUTES = stringPreferencesKey("default_reminder_minutes")
        
        // 首次启动
        private val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }
    
    // ========================================
    // 主题模式
    // ========================================
    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { preferences ->
        when (preferences[THEME_MODE]) {
            "light" -> ThemeMode.LIGHT
            "dark" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }
    
    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = when (mode) {
                ThemeMode.LIGHT -> "light"
                ThemeMode.DARK -> "dark"
                ThemeMode.SYSTEM -> "system"
            }
        }
    }
    
    // ========================================
    // 通知设置
    // ========================================
    val notificationEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATION_ENABLED] ?: true
    }
    
    suspend fun setNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATION_ENABLED] = enabled
        }
    }
    
    // ========================================
    // 默认提醒时间
    // ========================================
    val defaultReminderMinutes: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[DEFAULT_REMINDER_MINUTES]?.toIntOrNull() ?: 30
    }
    
    suspend fun setDefaultReminderMinutes(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[DEFAULT_REMINDER_MINUTES] = minutes.toString()
        }
    }
    
    // ========================================
    // 首次启动
    // ========================================
    val isFirstLaunch: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[FIRST_LAUNCH] ?: true
    }
    
    suspend fun setFirstLaunchComplete() {
        context.dataStore.edit { preferences ->
            preferences[FIRST_LAUNCH] = false
        }
    }
}

/**
 * ========================================
 * 主题模式枚举
 * ========================================
 */
enum class ThemeMode {
    LIGHT,   // 亮色主题
    DARK,    // 暗色主题
    SYSTEM   // 跟随系统
}
