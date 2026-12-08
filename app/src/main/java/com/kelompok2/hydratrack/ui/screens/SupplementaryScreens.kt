
package com.kelompok2.hydratrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AnalyticsScreen(
    vm: HydrationViewModel
) {
    val ringkasan by vm.ringkasan.collectAsStateWithLifecycle()
    val catatan by vm.semuaCatatan.collectAsStateWithLifecycle()

    val formatTanggal = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    )

    val dataMingguan = (6 downTo 0).map { offset ->

        val tanggal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -offset)
        }.time

        val tanggalText = formatTanggal.format(tanggal)

        val total = catatan.filter {
            it.tanggal == tanggalText
        }.sumOf {
            it.jumlahMl
        }

        tanggalText to total
    }

    val maksimum = (
            dataMingguan.maxOfOrNull { it.second } ?: 0
            ).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Analytics",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Statistik konsumsi minumanmu",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Total konsumsi tercatat")

                    Text(
                        text = "${ringkasan.totalCairanMl} mL",
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Text(
                        text = "${ringkasan.jumlahCatatan} aktivitas minum"
                    )

                    Text(
                        text = "Paling sering: ${
                            ringkasan.jenisTerbanyak ?: "Belum ada"
                        }"
                    )
                }
            }
        }

        item {
            Text(
                text = "Konsumsi 7 hari terakhir",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(dataMingguan) { data ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(data.first)

                        Text(
                            text = "${data.second} mL",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LinearProgressIndicator(
                        progress = {
                            data.second.toFloat() / maksimum
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    vm: HydrationViewModel
) {
    val ringkasan by vm.ringkasan.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "HydraTrack",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Text("Personal Hydration Tracker")

                    Text("Mode penyimpanan lokal")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Target Pribadi",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "${ringkasan.targetHariIniMl} mL",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Target dapat ditentukan melalui form catatan minum.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Tentang Aplikasi",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("HydraTrack — HT-02")

                    Text("HealthTrack Mobile Suite")

                    Text(
                        "Aplikasi pencatatan konsumsi minuman berbasis Room Database."
                    )

                    Text(
                        text = "Aplikasi ini bersifat edukatif dan bukan penentu kebutuhan cairan medis.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
