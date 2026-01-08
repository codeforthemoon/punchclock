package com.example.punchclock.ui.calendar

data class CalendarCell(
    val viewType: Int,
    val label: String? = null,     // weekday
    val dayNumber: Int? = null,    // 1..31
    val dateKey: String? = null    // yyyy-MM-dd
) {
    companion object {
        const val TYPE_WEEKDAY = 0
        const val TYPE_DAY = 1
    }
}
