package com.example.punchclock.util

import android.content.Context

object AppSettings {

    // ✅ 固定绑定Key：数据库 / 日历识别永远用它们（不要让用户改）
    const val BTN1_KEY = "打卡1"
    const val BTN2_KEY = "打卡2"

    // ✅ 默认显示名：Home 上按钮显示（用户可改）
    private const val DEFAULT_BTN1_LABEL = "打卡1"
    private const val DEFAULT_BTN2_LABEL = "打卡2"

    // ✅ 通知渠道
    const val REMINDER_CHANNEL_ID = "punch_reminder"

    private const val PREFS = "punch_prefs"
    private const val KEY_BTN1_LABEL = "btn1_label"
    private const val KEY_BTN2_LABEL = "btn2_label"

    private const val KEY_REMINDER_ENABLED = "reminder_enabled"
    private const val KEY_REMINDER_HOUR = "reminder_hour"
    private const val KEY_REMINDER_MIN = "reminder_min"

    private fun sp(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getBtn1Label(context: Context): String =
        sp(context).getString(KEY_BTN1_LABEL, DEFAULT_BTN1_LABEL) ?: DEFAULT_BTN1_LABEL

    fun getBtn2Label(context: Context): String =
        sp(context).getString(KEY_BTN2_LABEL, DEFAULT_BTN2_LABEL) ?: DEFAULT_BTN2_LABEL

    fun saveLabels(context: Context, btn1Label: String, btn2Label: String) {
        sp(context).edit()
            .putString(KEY_BTN1_LABEL, btn1Label)
            .putString(KEY_BTN2_LABEL, btn2Label)
            .apply()
    }

    fun isReminderEnabled(context: Context): Boolean =
        sp(context).getBoolean(KEY_REMINDER_ENABLED, false)

    fun setReminderEnabled(context: Context, enabled: Boolean) {
        sp(context).edit().putBoolean(KEY_REMINDER_ENABLED, enabled).apply()
    }

    fun getReminderHour(context: Context): Int =
        sp(context).getInt(KEY_REMINDER_HOUR, 9)

    fun getReminderMinute(context: Context): Int =
        sp(context).getInt(KEY_REMINDER_MIN, 0)

    fun saveReminderTime(context: Context, hour: Int, minute: Int) {
        sp(context).edit()
            .putInt(KEY_REMINDER_HOUR, hour)
            .putInt(KEY_REMINDER_MIN, minute)
            .apply()
    }
}
