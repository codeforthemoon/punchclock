package com.example.punchclock.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.edit
import com.example.punchclock.ui.home.HomeViewModel
import com.example.punchclock.util.MidnightAlarmScheduler

class MidnightAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        // 增加一个 tick，让前台页面收到“已到新的一天”
        val sp = context.getSharedPreferences("punch_prefs", Context.MODE_PRIVATE)
        sp.edit { putLong("midnight_tick", System.currentTimeMillis()) }

        // 再安排下一次午夜
        MidnightAlarmScheduler.scheduleNextMidnight(context)

        // 发送应用内广播（显式包名，避免隐式限制）
        val tickIntent = Intent(HomeViewModel.ACTION_MIDNIGHT_TICK).apply {
            `package` = context.packageName
        }
        context.sendBroadcast(tickIntent)
    }
}
