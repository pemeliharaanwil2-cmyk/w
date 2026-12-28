package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MonitoringRecord::class], version = 1, exportSchema = false)
abstract class MonitoringDatabase : RoomDatabase() {
    abstract fun monitoringDao(): MonitoringDao

    companion object {
        @Volatile
        private var INSTANCE: MonitoringDatabase? = null

        fun getDatabase(context: Context): MonitoringDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MonitoringDatabase::class.java,
                    "monitoring_pbg_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
