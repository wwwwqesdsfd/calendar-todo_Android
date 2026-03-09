package com.example.calendartodo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * ========================================
 * 应用入口类
 * ========================================
 * 使用 Hilt 进行依赖注入管理
 */
@HiltAndroidApp
class CalendarTodoApp : Application()
