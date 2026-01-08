package com.example.punchclock.ui.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.punchclock.PunchApp
import com.example.punchclock.data.PunchRecord
import com.example.punchclock.util.DateTimeUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

class CalendarViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = (app as PunchApp).db.punchDao()

    val monthFlow = MutableStateFlow(YearMonth.now())

    val monthRecords = monthFlow
        .flatMapLatest { ym ->
            val start = ym.atDay(1)
            val end = ym.atEndOfMonth()
            dao.observeBetween(DateTimeUtil.dateKey(start), DateTimeUtil.dateKey(end))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun prevMonth() {
        monthFlow.value = monthFlow.value.minusMonths(1)
    }

    fun nextMonth() {
        monthFlow.value = monthFlow.value.plusMonths(1)
    }

    fun refreshMonthIfNeeded() {
        // 用于午夜tick后：如果当前显示的是“本月”，刷新一下
        val current = monthFlow.value
        val now = YearMonth.now()
        if (current == now) monthFlow.value = now
    }
}
