package com.example.punchclock.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.punchclock.MainActivity
import com.example.punchclock.R
import com.example.punchclock.data.PunchRecord
import com.example.punchclock.databinding.FragmentHomeBinding
import com.example.punchclock.util.AppSettings
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _vb: FragmentHomeBinding? = null
    private val vb get() = _vb!!

    private val vm: HomeViewModel by viewModels()

    private val midnightReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            vm.refreshToday()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _vb = FragmentHomeBinding.bind(view)

        // ✅ 打卡：固定Key（不受显示名影响）
        vb.btn1.setOnClickListener { vm.punch(AppSettings.BTN1_KEY) }
        vb.btn2.setOnClickListener { vm.punch(AppSettings.BTN2_KEY) }

        // ✅ 设置按钮：必须绑定点击事件
        vb.settingsButton.setOnClickListener {
            findNavController().navigate(R.id.settingsFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.todayRecords.collect { list ->
                        renderButtons(list)
                        tryConsumeAndHighlight(list)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        renderButtons(vm.todayRecords.value)
        tryConsumeAndHighlight(vm.todayRecords.value)
    }

    private fun renderButtons(list: List<PunchRecord>) {
        val label1 = AppSettings.getBtn1Label(requireContext())
        val label2 = AppSettings.getBtn2Label(requireContext())

        val r1 = list.firstOrNull { it.buttonName == AppSettings.BTN1_KEY }
        val r2 = list.firstOrNull { it.buttonName == AppSettings.BTN2_KEY }

        bindButton(vb.btn1, label1, r1?.displayDateTime)
        bindButton(vb.btn2, label2, r2?.displayDateTime)
    }

    private fun bindButton(btn: MaterialButton, name: String, time: String?) {
        if (time == null) {
            btn.isEnabled = true
            btn.text = name
        } else {
            btn.isEnabled = false
            btn.text = "$name\n$time"
        }
    }

    private fun tryConsumeAndHighlight(todayList: List<PunchRecord>) {
        val keys = (activity as? MainActivity)?.consumeHighlightKeys().orEmpty()
        if (keys.isEmpty()) return

        val punched = todayList.map { it.buttonName }.toSet()
        keys.forEach { key ->
            if (punched.contains(key)) return@forEach
            when (key) {
                AppSettings.BTN1_KEY -> flashHighlight(vb.btn1)
                AppSettings.BTN2_KEY -> flashHighlight(vb.btn2)
            }
        }
    }

    private fun flashHighlight(btn: MaterialButton) {
        if (!btn.isEnabled) return

        val oldStrokeWidth = btn.strokeWidth
        val oldStrokeColor = btn.strokeColor

        val strokePx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 3f, resources.displayMetrics
        ).toInt()
        val highlightColor = ContextCompat.getColor(requireContext(), android.R.color.holo_orange_light)

        btn.strokeWidth = strokePx
        btn.strokeColor = ColorStateList.valueOf(highlightColor)

        btn.animate().cancel()
        btn.animate().scaleX(1.06f).scaleY(1.06f).setDuration(160)
            .withEndAction { btn.animate().scaleX(1f).scaleY(1f).setDuration(160).start() }
            .start()

        viewLifecycleOwner.lifecycleScope.launch {
            delay(2000)
            btn.strokeWidth = oldStrokeWidth
            btn.strokeColor = oldStrokeColor
        }
    }

    override fun onStart() {
        super.onStart()
        requireContext().registerReceiver(
            midnightReceiver,
            IntentFilter(HomeViewModel.ACTION_MIDNIGHT_TICK)
        )
        vm.refreshToday()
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
