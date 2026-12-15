
package com.kelompok2.hydratrack.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.LazyRow
import com.kelompok2.hydratrack.UrutanRiwayat
import com.kelompok2.hydratrack.daftarJenisMinuman
import com.kelompok2.hydratrack.data.HydrationRecordEntity
import com.kelompok2.hydratrack.ui.components.DrinkIcon
import androidx.compose.ui.text.style.TextOverflow
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun HistoryScreen(
    vm: HydrationViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val daftar by vm.riwayat.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val urutan by vm.urutan.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var expanded by remember {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            TextButton(onClick = onNavigateBack) { Text("‹ Kembali") }
            Text(
                text = "Records",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Riwayat konsumsi minumanmu",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF233DB1),
                                    Color(0xFF12658D)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Total konsumsi terfilter",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )

                    Text(
                        text = "${String.format(Locale("id", "ID"), "%,d", daftar.sumOf { it.jumlahMl.toLong() })} mL",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "${daftar.size} catatan minum",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Filter Catatan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val calendar = Calendar.getInstance()

                            DatePickerDialog(
                                context,
                                { _, year, month, day ->

                                    val tanggal = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        year,
                                        month + 1,
                                        day
                                    )

                                    vm.aturFilterTanggal(tanggal)
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                    ) {
                        Text(
                            filter.tanggal ?: "Pilih tanggal"
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { expanded = true }
                        ) {
                            Text(
                                filter.jenis ?: "Semua jenis minuman"
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = {
                                expanded = false
                            }
                        ) {

                            DropdownMenuItem(
                                text = {
                                    Text("Semua jenis minuman")
                                },
                                onClick = {
                                    vm.aturFilterJenis(null)
                                    expanded = false
                                }
                            )

                            daftarJenisMinuman.forEach { jenis ->

                                DropdownMenuItem(
                                    text = { Text(jenis) },
                                    onClick = {
                                        vm.aturFilterJenis(jenis)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    TextButton(
                        enabled = filter.tanggal != null || filter.jenis != null,
                        onClick = {
                            vm.hapusFilter()
                        }
                    ) {
                        Text("Reset semua filter")
                    }
                }
            }
        }

        item {
            Text(
                text = "Daftar Catatan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            // Heka: pilihan urutan daftar
            LazyRow(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(UrutanRiwayat.entries) { pilihan ->
                    FilterChip(
                        selected = urutan == pilihan,
                        onClick = {
                            vm.aturUrutan(pilihan)
                        },
                        label = {
                            Text(pilihan.label)
                        }
                    )
                }
            }
        }

        if (daftar.isEmpty()) {

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        DrinkIcon("Air putih")
                        Text("Belum ada catatan", style = MaterialTheme.typography.titleMedium)

                        Text(
                            text = "Tambahkan catatan atau ubah filter.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Button(
                            onClick = onNavigateToForm
                        ) {
                            Text("Tambah Catatan")
                        }
                    }
                }
            }

        } else {

            items(
                items = daftar,
                key = { it.id }
            ) { record ->

                HistoryRecordCard(
                    record = record,
                    onClick = {
                        onNavigateToDetail(record.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(
    record: HydrationRecordEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            DrinkIcon(record.jenisMinuman)

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = record.jenisMinuman,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${record.tanggal} • ${record.waktu}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (record.catatan.isNotBlank()) {
                    Text(
                        text = record.catatan,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "${String.format(Locale("id", "ID"), "%,d", record.jumlahMl)} mL",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
