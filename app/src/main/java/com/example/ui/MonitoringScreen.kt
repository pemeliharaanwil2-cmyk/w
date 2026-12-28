package com.example.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MonitoringRecord
import com.example.ui.theme.*
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoringScreen(viewModel: MonitoringViewModel) {
    val context = LocalContext.current
    val records by viewModel.allRecords.collectAsState(initial = emptyList())

    // Form state
    var editingId by remember { mutableStateOf<String?>(null) }
    var nama by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf(LocalDate.now().toString()) }
    var lokasi by remember { mutableStateOf("") }
    var hasil by remember { mutableStateOf("") }
    var keterangan by remember { mutableStateOf("") }
    var ukurInput by remember { mutableStateOf("0") }
    var imbInput by remember { mutableStateOf("0") }

    // Search query
    var searchQuery by remember { mutableStateOf("") }

    val ukurVal = ukurInput.toDoubleOrNull() ?: 0.0
    val imbVal = imbInput.toDoubleOrNull() ?: 0.0
    val potensiVal = ukurVal - imbVal

    val numberFormat = remember {
        NumberFormat.getInstance(Locale("id", "ID")).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    val filteredRecords = remember(records, searchQuery) {
        if (searchQuery.isBlank()) records
        else records.filter {
            it.nama.contains(searchQuery, true) ||
            it.lokasi.contains(searchQuery, true) ||
            it.hasil.contains(searchQuery, true) ||
            it.keterangan.contains(searchQuery, true) ||
            it.tanggal.contains(searchQuery, true)
        }
    }

    val totalPerusahaan = records.size
    val totalUkur = records.sumOf { it.ukur }
    val totalImb = records.sumOf { it.imb }
    val totalPotensi = records.sumOf { it.potensiPBG }

    fun resetForm() {
        editingId = null
        nama = ""
        tanggal = LocalDate.now().toString()
        lokasi = ""
        hasil = ""
        keterangan = ""
        ukurInput = "0"
        imbInput = "0"
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF102B4D), Color(0xFF1E568D))
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REKAPAN MONITORING & PENATAAN BANGUNAN",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Potensi Persetujuan Bangunan Gedung (PBG)",
                                color = Color(0xFFDCE9F7),
                                fontSize = 13.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "UPTD WILAYAH II",
                                color = Color(0xFFDCE9F7),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Dinas Tata Ruang & Bangunan\nKabupaten Tangerang",
                                color = Color(0xFFDCE9F7),
                                fontSize = 10.sp,
                                lineHeight = 12.sp
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(PaleBackground)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Cards Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Perusahaan", color = MutedColor, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("$totalPerusahaan", color = NavyPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Hasil Ukur", color = MutedColor, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${numberFormat.format(totalUkur)} m²", color = NavyPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Sesuai IMB/PBG", color = MutedColor, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${numberFormat.format(totalImb)} m²", color = NavyPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Potensi PBG", color = MutedColor, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${numberFormat.format(totalPotensi)} m²", color = SuccessGreen, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Form Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (editingId == null) "Input Data Monitoring" else "Edit Data Monitoring",
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Surface(
                                color = PaleBackground,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = if (editingId == null) "FORM BARU" else "MODE EDIT",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BlueSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            label = { Text("Nama Perusahaan *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tanggal,
                                onValueChange = { tanggal = it },
                                label = { Text("Tanggal (YYYY-MM-DD)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = lokasi,
                                onValueChange = { lokasi = it },
                                label = { Text("Lokasi / Alamat") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = hasil,
                            onValueChange = { hasil = it },
                            label = { Text("Hasil Monitoring") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = keterangan,
                            onValueChange = { keterangan = it },
                            label = { Text("Keterangan / Catatan") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ukurInput,
                                onValueChange = { ukurInput = it },
                                label = { Text("Hasil Ukur (m²)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = imbInput,
                                onValueChange = { imbInput = it },
                                label = { Text("Sesuai IMB/PBG (m²)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = numberFormat.format(potensiVal) + " m²",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Potensi PBG (Otomatis: Ukur - IMB)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (nama.isBlank()) return@Button
                                    val record = MonitoringRecord(
                                        id = editingId ?: java.util.UUID.randomUUID().toString(),
                                        nama = nama.trim(),
                                        tanggal = tanggal.ifBlank { LocalDate.now().toString() },
                                        lokasi = lokasi.trim(),
                                        hasil = hasil.trim(),
                                        keterangan = keterangan.trim(),
                                        ukur = ukurVal,
                                        imb = imbVal
                                    )
                                    if (editingId == null) {
                                        viewModel.insert(record)
                                    } else {
                                        viewModel.update(record)
                                    }
                                    resetForm()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (editingId == null) "Simpan Data" else "Simpan Perubahan")
                            }

                            OutlinedButton(
                                onClick = { resetForm() },
                                modifier = Modifier.weight(0.5f)
                            ) {
                                Text(if (editingId != null) "Batal" else "Reset")
                            }
                        }
                    }
                }
            }

            // Toolbar & Search & Actions
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Data Rekapan Monitoring", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 15.sp)
                            Text("${filteredRecords.size} DATA", fontSize = 11.sp, color = BlueSecondary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Cari perusahaan, lokasi, keterangan...") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val csvBuilder = StringBuilder()
                                    csvBuilder.append("No;Nama Perusahaan;Tanggal;Lokasi;Hasil Monitoring;Keterangan;Hasil Ukur Lapangan (m2);Sesuai IMB/PBG (m2);Potensi PBG (m2)\r\n")
                                    records.forEachIndexed { index, r ->
                                        csvBuilder.append("${index + 1};\"${r.nama}\";\"${r.tanggal}\";\"${r.lokasi}\";\"${r.hasil}\";\"${r.keterangan}\";${r.ukur};${r.imb};${r.potensiPBG}\r\n")
                                    }
                                    try {
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Rekapan Monitoring Potensi PBG")
                                            putExtra(Intent.EXTRA_TEXT, csvBuilder.toString())
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Ekspor CSV Rekapan PBG"))
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ekspor & Bagikan CSV")
                            }

                            if (records.isEmpty()) {
                                OutlinedButton(
                                    onClick = { viewModel.seedSampleData() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Isi Data Contoh")
                                }
                            }
                        }
                    }
                }
            }

            // Records List
            if (filteredRecords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (records.isEmpty()) "Belum ada data monitoring. Silakan isi formulir di atas atau ketuk 'Isi Data Contoh'." else "Data tidak ditemukan.",
                                color = MutedColor,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(filteredRecords) { index, record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}. ${record.nama}",
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = record.tanggal.ifBlank { "-" },
                                    fontSize = 12.sp,
                                    color = MutedColor
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Lokasi: ${record.lokasi.ifBlank { "-" }}", fontSize = 12.sp, color = InkColor)
                            Text(text = "Hasil: ${record.hasil.ifBlank { "-" }}", fontSize = 12.sp, color = BlueSecondary, fontWeight = FontWeight.Medium)
                            if (record.keterangan.isNotBlank()) {
                                Text(text = "Ket: ${record.keterangan}", fontSize = 12.sp, color = MutedColor)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = LineColor, thickness = 0.5.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Hasil Ukur", fontSize = 10.sp, color = MutedColor)
                                    Text("${numberFormat.format(record.ukur)} m²", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text("Sesuai IMB/PBG", fontSize = 10.sp, color = MutedColor)
                                    Text("${numberFormat.format(record.imb)} m²", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Potensi PBG", fontSize = 10.sp, color = MutedColor)
                                    Text("${numberFormat.format(record.potensiPBG)} m²", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        editingId = record.id
                                        nama = record.nama
                                        tanggal = record.tanggal
                                        lokasi = record.lokasi
                                        hasil = record.hasil
                                        keterangan = record.keterangan
                                        ukurInput = record.ukur.toString()
                                        imbInput = record.imb.toString()
                                    }
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit", fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = { viewModel.delete(record) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Hapus", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Summary Footer Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, NavyPrimary)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("REKAPITULASI POTENSI PBG", fontWeight = FontWeight.Bold, color = NavyPrimary, fontSize = 13.sp)
                            Text("${numberFormat.format(totalPotensi)} m²", fontWeight = FontWeight.Bold, color = SuccessGreen, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Rumus Potensi PBG = Hasil Ukur Lapangan − Sesuai IMB/PBG. Data disimpan secara lokal pada perangkat Anda.",
                            fontSize = 11.sp,
                            color = MutedColor
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
