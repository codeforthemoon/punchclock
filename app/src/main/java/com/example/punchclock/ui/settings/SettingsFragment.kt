package com.example.punchclock.ui.settings

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.TimePicker
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.punchclock.R
import com.example.punchclock.databinding.SettingsFragmentBinding
import com.example.punchclock.util.AppSettings
import com.example.punchclock.util.ReminderScheduler

class SettingsFragment : Fragment(R.layout.settings_fragment) {

    private var _vb: SettingsFragmentBinding? = null
    private val vb get() = _vb!!

    private var pendingEnableReminder: Boolean = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _vb = SettingsFragmentBinding.bind(view)

        // 预填按钮显示名
        vb.editButton1Name.setText(AppSettings.getBtn1Label(requireContext()))
        vb.editButton2Name.setText(AppSettings.getBtn2Label(requireContext()))

        // 预填提醒设置
        vb.switchReminder.isChecked = AppSettings.isReminderEnabled(requireContext())
        vb.timePicker.setIs24HourView(true)
        setTimeCompat(
            vb.timePicker,
            AppSettings.getReminderHour(requireContext()),
            AppSettings.getReminderMinute(requireContext())
        )

        vb.saveButton.setOnClickListener {
            val ctx = requireContext()

            // 1) 保存显示名（空则保持原值）
            val name1 = vb.editButton1Name.text.toString().trim()
            val name2 = vb.editButton2Name.text.toString().trim()
            val final1 = if (name1.isBlank()) AppSettings.getBtn1Label(ctx) else name1
            val final2 = if (name2.isBlank()) AppSettings.getBtn2Label(ctx) else name2
            AppSettings.saveLabels(ctx, final1, final2)

            // 2) 保存提醒时间
            val hour = getHourCompat(vb.timePicker)
            val min = getMinuteCompat(vb.timePicker)
            AppSettings.saveReminderTime(ctx, hour, min)

            // 3) 根据开关启用/取消
            val enable = vb.switchReminder.isChecked
            if (!enable) {
                AppSettings.setReminderEnabled(ctx, false)
                ReminderScheduler.cancel(ctx)
                Toast.makeText(ctx, "已关闭提醒", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
                return@setOnClickListener
            }

            // enable == true：先处理 Android 13+ 通知权限
            pendingEnableReminder = true
            if (needsPostNotificationsPermission() && !hasPostNotificationsPermission()) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_POST_NOTI)
                return@setOnClickListener
            }

            // 有权限：直接启用并安排
            enableAndSchedule()
        }
    }

    override fun onResume() {
        super.onResume()
        // 用户从系统设置回来（比如刚打开了“闹钟和提醒”权限），立刻重新排一次闹钟
        if (AppSettings.isReminderEnabled(requireContext())) {
            ReminderScheduler.scheduleNext(requireContext())
        }
    }

    private fun enableAndSchedule() {
        val ctx = requireContext()

        AppSettings.setReminderEnabled(ctx, true)

        // ✅ 只在需要且未授权时，引导去开启“闹钟和提醒”(精确闹钟)
        val launched = ensureExactAlarmPermissionIfNeeded()

        // ✅ 先排一次（若未获精确权限，ReminderScheduler 会退化为不精确；授权后 onResume 会再排一次）
        ReminderScheduler.scheduleNext(ctx)

        Toast.makeText(ctx, "已开启提醒", Toast.LENGTH_SHORT).show()

        // 如果刚跳转系统设置，也可以不返回，让用户更清楚；这里我保持你原来的体验：保存后返回上一页
        // 但注意：startActivity 必须在 popBackStack 之前（否则 Fragment detach 后可能无效）
        if (!launched) {
            findNavController().popBackStack()
        } else {
            // 已经跳系统设置了，返回也OK；你更想立即返回Home就取消下面注释：
            findNavController().popBackStack()
        }
    }

    private fun ensureExactAlarmPermissionIfNeeded(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false

        val am = requireContext().getSystemService(AlarmManager::class.java)
        if (am.canScheduleExactAlarms()) return false

        Toast.makeText(
            requireContext(),
            "为保证准时提醒，请在系统中允许“闹钟和提醒”权限",
            Toast.LENGTH_LONG
        ).show()

        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
            data = Uri.parse("package:${requireContext().packageName}")
        }
        startActivity(intent)
        return true
    }

    private fun needsPostNotificationsPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    private fun hasPostNotificationsPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQ_POST_NOTI) {
            val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (granted && pendingEnableReminder) {
                enableAndSchedule()
            } else {
                AppSettings.setReminderEnabled(requireContext(), false)
                ReminderScheduler.cancel(requireContext())
                vb.switchReminder.isChecked = false
                Toast.makeText(requireContext(), "未授予通知权限，提醒无法开启", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _vb = null
    }

    private fun getHourCompat(tp: TimePicker): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) tp.hour else @Suppress("DEPRECATION") tp.currentHour

    private fun getMinuteCompat(tp: TimePicker): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) tp.minute else @Suppress("DEPRECATION") tp.currentMinute

    private fun setTimeCompat(tp: TimePicker, hour: Int, minute: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            tp.hour = hour
            tp.minute = minute
        } else {
            @Suppress("DEPRECATION")
            tp.currentHour = hour
            @Suppress("DEPRECATION")
            tp.currentMinute = minute
        }
    }

    companion object {
        private const val REQ_POST_NOTI = 7001
    }
}
