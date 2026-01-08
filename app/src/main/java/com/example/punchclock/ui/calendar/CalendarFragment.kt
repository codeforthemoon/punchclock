package com.example.punchclock.ui.calendar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.punchclock.R
import com.example.punchclock.databinding.FragmentCalendarBinding
import com.example.punchclock.ui.home.HomeViewModel
import com.example.punchclock.util.DateTimeUtil
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class CalendarFragment : Fragment(R.layout.fragment_calendar) {

    private var _vb: FragmentCalendarBinding? = null
    private val vb get() = _vb!!

    private val vm: CalendarViewModel by viewModels()
    private val adapter = CalendarAdapter()

    private val monthTitleFormatter = DateTimeFormatter.ofPattern("yyyy年MM月")

    private val midnightReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            vm.refreshMonthIfNeeded()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _vb = FragmentCalendarBinding.bind(view)

        val glm = GridLayoutManager(requireContext(), 7)
        vb.recycler.layoutManager = glm
        vb.recycler.adapter = adapter

        vb.btnPrev.setOnClickListener { vm.prevMonth() }
        vb.btnNext.setOnClickListener { vm.nextMonth() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                launch {
                    vm.monthFlow.collect { ym ->
                        vb.tvMonth.text = ym.atDay(1).format(monthTitleFormatter)
                    }
                }
                launch {
                    vm.monthRecords.collect { records ->
                        val ym = vm.monthFlow.value
                        val cells = buildCellsForMonth(ym)
                        adapter.submit(cells, records)
                    }
                }
            }
        }
    }

    private fun buildCellsForMonth(ym: YearMonth): List<CalendarCell> {
        val list = mutableListOf<CalendarCell>()

        // Weekday header (Mon..Sun)
        val labels = listOf("一", "二", "三", "四", "五", "六", "日")
        labels.forEach { w ->
            list.add(CalendarCell(CalendarCell.TYPE_WEEKDAY, label = w))
        }

        val firstDay = ym.atDay(1)
        val firstDow = firstDay.dayOfWeek // MON..SUN
        val offset = ((firstDow.value + 6) % 7) // Monday->0 ... Sunday->6

        repeat(offset) {
            list.add(CalendarCell(CalendarCell.TYPE_DAY, dayNumber = null, dateKey = null))
        }

        val end = ym.atEndOfMonth().dayOfMonth
        for (d in 1..end) {
            val date: LocalDate = ym.atDay(d)
            val key = DateTimeUtil.dateKey(date)
            list.add(CalendarCell(CalendarCell.TYPE_DAY, dayNumber = d, dateKey = key))
        }

        // 补齐到整行（可选，让网格更整齐）
        while (list.size % 7 != 0) {
            list.add(CalendarCell(CalendarCell.TYPE_DAY, dayNumber = null, dateKey = null))
        }

        return list
    }

    override fun onStart() {
        super.onStart()
        requireContext().registerReceiver(
            midnightReceiver,
            IntentFilter(HomeViewModel.ACTION_MIDNIGHT_TICK)
        )
        vm.refreshMonthIfNeeded()
    }

    override fun onStop() {
        super.onStop()
        runCatching { requireContext().unregisterReceiver(midnightReceiver) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _vb = null
    }
}
