package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "monitoring_records")
data class MonitoringRecord(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val nama: String,
    val tanggal: String,
    val lokasi: String,
    val hasil: String,
    val keterangan: String,
    val ukur: Double,
    val imb: Double
) {
    val potensiPBG: Double
        get() = ukur - imb
}
