package com.example.punchclock.data


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PunchDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(record: PunchRecord): Long

    @Query("SELECT * FROM punch_records WHERE dateKey = :dateKey")
    fun observeByDate(dateKey: String): Flow<List<PunchRecord>>

    @Query("SELECT * FROM punch_records WHERE dateKey BETWEEN :startKey AND :endKey ORDER BY dateKey ASC, timestamp ASC")
    fun observeBetween(startKey: String, endKey: String): Flow<List<PunchRecord>>

    @Query("SELECT * FROM punch_records WHERE dateKey = :dateKey AND buttonName = :buttonName LIMIT 1")
    suspend fun getOne(dateKey: String, buttonName: String): PunchRecord?
}
