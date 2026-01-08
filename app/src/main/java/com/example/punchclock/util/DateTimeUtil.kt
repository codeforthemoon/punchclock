package com.example.punchclock.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateTimeUtil {
    private val dateKeyFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val displayFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd/HH\uFF1Amm") // 全角冒号
    private val timeOnlyFormatter = DateTimeFormatter.ofPattern("HH\uFF1Amm") // ✅ 只显示时间

    fun todayKey(): String = LocalDate.now().format(dateKeyFormatter)
    fun dateKey(date: LocalDate): String = date.format(dateKeyFormatter)

    fun displayNow(): String = LocalDateTime.now().format(displayFormatter)

    // ✅ 给日历用：从 timestamp 得到 HH：mm（24小时制）
    fun displayTimeOnly(timestamp: Long): String {
        val ldt = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(timestamp),
            ZoneId.systemDefault()
        )
        return ldt.format(timeOnlyFormatter)
    }
}
