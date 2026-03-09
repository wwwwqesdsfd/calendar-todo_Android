package com.example.calendartodo.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.calendartodo.R

/**
 * ========================================
 * 桌面小部件提供者 - CalendarWidgetProvider
 * ========================================
 * 提供日历待办的桌面 Widget
 * 显示当日待办数量和快速入口
 */
class CalendarWidgetProvider : AppWidgetProvider() {
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // 更新所有 Widget 实例
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    override fun onEnabled(context: Context) {
        // 首次创建 Widget
    }
    
    override fun onDisabled(context: Context) {
        // 最后一个 Widget 被删除
    }
}

/**
 * ========================================
 * 更新 Widget 视图
 * ========================================
 */
internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    val views = RemoteViews(context.packageName, R.layout.calendar_widget)
    
    // 设置 Widget 内容
    views.setTextViewText(R.id.widget_title, "日历待办")
    views.setTextViewText(R.id.widget_count, "0 项待办")
    
    // 启动 PendingIntent
    // val intent = Intent(context, MainActivity::class.java)
    // val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
    // views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)
    
    appWidgetManager.updateAppWidget(appWidgetId, views)
}
