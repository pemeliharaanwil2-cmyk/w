package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MonitoringDatabase
import com.example.data.MonitoringRecord
import com.example.data.MonitoringRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class MonitoringViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MonitoringRepository

    init {
        val dao = MonitoringDatabase.getDatabase(application).monitoringDao()
        repository = MonitoringRepository(dao)
        
        // Seed initial sample data if empty
        viewModelScope.launch {
            // Check if we need initial seeding
            // We can collect once or check if repo has records. Let's do a simple check or seed if needed.
        }
    }

    val allRecords: StateFlow<List<MonitoringRecord>> = repository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insert(record: MonitoringRecord) = viewModelScope.launch {
        repository.insert(record)
    }

    fun update(record: MonitoringRecord) = viewModelScope.launch {
        repository.update(record)
    }

    fun delete(record: MonitoringRecord) = viewModelScope.launch {
        repository.delete(record)
    }

    fun seedSampleData() = viewModelScope.launch {
        val sample1 = MonitoringRecord(
            nama = "PT Mandiri Sukses Sejahtera",
            tanggal = LocalDate.now().minusDays(5).toString(),
            lokasi = "Jl. Raya Serang Km 12, Cikupa",
            hasil = "Sesuai dengan ketentuan PBG",
            keterangan = "Bangunan sesuai izin yang diterbitkan.",
            ukur = 1250.00,
            imb = 1200.00
        )
        val sample2 = MonitoringRecord(
            nama = "PT Tangerang Logistik Perkasa",
            tanggal = LocalDate.now().minusDays(2).toString(),
            lokasi = "Kawasan Industri Millenium Blok O",
            hasil = "Ada penambahan bangunan tanpa izin",
            keterangan = "Perlu pengajuan revisi PBG untuk penambahan gudang belakang.",
            ukur = 3400.50,
            imb = 2800.00
        )
        val sample3 = MonitoringRecord(
            nama = "CV Surya Abadi Mandiri",
            tanggal = LocalDate.now().toString(),
            lokasi = "Jl. Boulevard Suvarna Sutera",
            hasil = "Sesuai IMB/PBG",
            keterangan = "Monitoring rutin triwulan II",
            ukur = 850.00,
            imb = 850.00
        )
        repository.insert(sample1)
        repository.insert(sample2)
        repository.insert(sample3)
    }
}
