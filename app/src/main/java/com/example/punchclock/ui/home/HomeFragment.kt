package com.example.punchclock.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.punchclock.R
import com.example.punchclock.databinding.FragmentHomeBinding
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _vb: FragmentHomeBinding? = null
    private val vb get() = _vb!!

    private val vm: HomeViewModel by viewModels()

    private val midnightReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            vm.refreshToday() // 到新的一天：按钮应恢复可点（因为今天没有记录）
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _vb = FragmentHomeBinding.bind(view)

        vb.btn1.setOnClickListener { vm.punch("高血压1") }
        vb.btn2.setOnClickListener { vm.punch("高血压2") }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.todayRecords.collect { list ->
                        val r1 = list.firstOrNull { it.buttonName == "高血压1" }
                        val r2 = list.firstOrNull { it.buttonName == "高血压2" }

                        bindButton(vb.btn1, "高血压1", r1?.displayDateTime)
                        bindButton(vb.btn2, "高血压2", r2?.displayDateTime)
                    }
                }
            }
        }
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