package com.example.punchclock


import android.app.Application
import com.example.punchclock.data.AppDatabase

class PunchApp : Application() {
    val db: AppDatabase by lazy { AppDatabase.getInstance(this) }
}
