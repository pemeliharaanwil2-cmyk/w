package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MonitoringDao {
    @Query("SELECT * FROM monitoring_records ORDER BY tanggal DESC")
    fun getAllRecords(): Flow<List<MonitoringRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: MonitoringRecord)

    @Update
    suspend fun updateRecord(record: MonitoringRecord)

    @Delete
    suspend fun deleteRecord(record: MonitoringRecord)

    @Query("DELETE FROM monitoring_records")
    suspend fun deleteAll()
}
