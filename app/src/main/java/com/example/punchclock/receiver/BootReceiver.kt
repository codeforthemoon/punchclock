package com.example.punchclock.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.punchclock.util.MidnightAlarmScheduler
import com.example.punchclock.util.ReminderScheduler
import com.example.punchclock.util.AppSettings

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                MidnightAlarmScheduler.scheduleNextMidnight(context)
                if (AppSettings.isReminderEnabled(context)) {
                    ReminderScheduler.scheduleNext(context)
                }
            }
        }
    }

}
