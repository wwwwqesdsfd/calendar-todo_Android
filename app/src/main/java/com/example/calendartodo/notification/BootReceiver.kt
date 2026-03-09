package com.example.calendartodo.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * ========================================
 * 开机广播接收器 - BootReceiver
 * ========================================
 * 设备重启后重新设置待办提醒
 */
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // TODO: 重新安排所有未完成的提醒
            // reminderScheduler.rescheduleAllReminders()
        }
    }
}
