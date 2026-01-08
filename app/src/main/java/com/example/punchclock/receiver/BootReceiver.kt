package com.example.punchclock.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.punchclock.util.MidnightAlarmScheduler

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            MidnightAlarmScheduler.scheduleNextMidnight(context)
        }
    }
}
