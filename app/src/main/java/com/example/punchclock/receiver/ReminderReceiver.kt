package com.example.punchclock.receiver

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.punchclock.MainActivity
import com.example.punchclock.R
import com.example.punchclock.data.AppDatabase
import com.example.punchclock.util.AppSettings
import com.example.punchclock.util.DateTimeUtil
import com.example.punchclock.util.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_REMINDER) return

        if (!AppSettings.isReminderEnabled(context)) {
            ReminderScheduler.cancel(context)
            return
        }

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val todayKey = DateTimeUtil.todayKey()
                val dao = AppDatabase.getInstance(context).punchDao()

                val r1 = dao.getOne(todayKey, AppSettings.BTN1_KEY)
                val r2 = dao.getOne(todayKey, AppSettings.BTN2_KEY)

                // ✅ 未打卡的固定Key（用于 Home 高亮）
                val missingKeys = buildList {
                    if (r1 == null) add(AppSettings.BTN1_KEY)
                    if (r2 == null) add(AppSettings.BTN2_KEY)
                }

                // ✅ 通知内容用“用户自定义名称”
                val missingLabels = buildList {
                    if (r1 == null) add(AppSettings.getBtn1Label(context))
                    if (r2 == null) add(AppSettings.getBtn2Label(context))
                }

                if (missingKeys.isNotEmpty()) {
                    postNotification(context, missingLabels, missingKeys)
                }
            } finally {
                ReminderScheduler.scheduleNext(context)
                pending.finish()
            }
        }
    }

    private fun postNotification(
        context: Context,
        missingLabels: List<String>,
        missingKeys: List<String>
    ) {
        // Android 13+ 未授权通知权限就不发
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val content = if (missingLabels.size == 1) {
            "还未打卡：${missingLabels[0]}"
        } else {
            "还未打卡：${missingLabels.joinToString(" / ")}"
        }

        // ✅ 点击通知：打开 MainActivity，并带上“需要高亮的Key”
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putStringArrayListExtra(
                MainActivity.EXTRA_HIGHLIGHT_KEYS,
                ArrayList(missingKeys)
            )
        }

        val openPi = PendingIntent.getActivity(
            context,
            3001,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, AppSettings.REMINDER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("打卡提醒")
            .setContentText(content)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openPi)

        if (missingLabels.size > 1) {
            val style = NotificationCompat.InboxStyle()
                .setBigContentTitle("还未打卡：")
            missingLabels.forEach { style.addLine("• $it") }
            builder.setStyle(style)
        }

        NotificationManagerCompat.from(context).notify(9001, builder.build())
    }

    companion object {
        const val ACTION_REMINDER = "com.example.punchclock.ACTION_REMINDER"
    }
}
