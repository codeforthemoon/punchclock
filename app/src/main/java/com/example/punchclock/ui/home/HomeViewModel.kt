package com.example.punchclock.ui.home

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
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = (app as PunchApp).db.punchDao()

    private val todayKeyFlow = MutableStateFlow(DateTimeUtil.todayKey())

    val todayRecords = todayKeyFlow
        .flatMapLatest { dao.observeByDate(it) }
        .stateIn(viewModelScope, SharingStarted.Companion.WhileSubscribed(5000), emptyList())

    fun refreshToday() {
        todayKeyFlow.value = DateTimeUtil.todayKey()
    }

    fun punch(buttonName: String) {
        val dateKey = DateTimeUtil.todayKey()
        val display = DateTimeUtil.displayNow()
        val ts = System.currentTimeMillis()

        viewModelScope.launch {
            val exists = dao.getOne(dateKey, buttonName)
            if (exists == null) {
                dao.insert(
                    PunchRecord(
                        dateKey = dateKey,
                        buttonName = buttonName,
                        timestamp = ts,
                        displayDateTime = display
                    )
                )
            }
        }
    }

    companion object {
        const val ACTION_MIDNIGHT_TICK = "com.example.punchclock.ACTION_MIDNIGHT_TICK"
    }
}