package com.example.punchclock.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "punch_records",
    indices = [Index(value = ["dateKey", "buttonName"], unique = true)]
)
data class PunchRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,          // yyyy-MM-dd
    val buttonName: String,       // number1 / number2
    val timestamp: Long,          // epoch millis
    val displayDateTime: String   // yyyy/MM/dd/HH：mm (全角冒号)
)
