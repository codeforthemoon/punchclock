package com.example.punchclock

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.punchclock.databinding.ActivityMainBinding
import com.example.punchclock.util.MidnightAlarmScheduler

class MainActivity : AppCompatActivity() {

    private lateinit var vb: ActivityMainBinding
    private lateinit var navController: NavController

    private val pendingHighlightKeys = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        vb = ActivityMainBinding.inflate(layoutInflater)
        setContentView(vb.root)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        vb.bottomNav.setupWithNavController(navController)

        MidnightAlarmScheduler.scheduleNextMidnight(this)

        handleHighlightIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleHighlightIntent(intent)
    }

    private fun handleHighlightIntent(intent: Intent?) {
        val keys = intent
            ?.getStringArrayListExtra(EXTRA_HIGHLIGHT_KEYS)
            ?.toList()
            .orEmpty()

        if (keys.isEmpty()) return

        pendingHighlightKeys.clear()
        pendingHighlightKeys.addAll(keys)

        val homeId = R.id.homeFragment
        if (vb.bottomNav.selectedItemId != homeId) {
            vb.bottomNav.selectedItemId = homeId
        }
    }

    fun consumeHighlightKeys(): List<String> {
        val copy = pendingHighlightKeys.toList()
        pendingHighlightKeys.clear()
        return copy
    }

    companion object {
        const val EXTRA_HIGHLIGHT_KEYS = "extra_highlight_keys"
    }
}
