package com.example.data

import kotlinx.coroutines.flow.Flow

class MonitoringRepository(private val monitoringDao: MonitoringDao) {
    val allRecords: Flow<List<MonitoringRecord>> = monitoringDao.getAllRecords()

    suspend fun insert(record: MonitoringRecord) {
        monitoringDao.insertRecord(record)
    }

    suspend fun update(record: MonitoringRecord) {
        monitoringDao.updateRecord(record)
    }

    suspend fun delete(record: MonitoringRecord) {
        monitoringDao.deleteRecord(record)
    }
}
