package com.example.punchclock

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.punchclock.databinding.ActivityMainBinding
import com.example.punchclock.util.MidnightAlarmScheduler

class MainActivity : AppCompatActivity() {

    private lateinit var vb: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vb = ActivityMainBinding.inflate(layoutInflater)
        setContentView(vb.root)

        // ✅ 更稳：直接从 FragmentManager 拿 NavHostFragment
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        vb.bottomNav.setupWithNavController(navController)

        // 确保安排午夜刷新
        MidnightAlarmScheduler.scheduleNextMidnight(this)
    }
}
