package com.kelompok2.hydratrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kelompok2.hydratrack.ui.components.InteractiveHydrationChart
import com.kelompok2.hydratrack.ui.components.DrinkIcon
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// ANALYTICS SCREEN
@Composable
fun AnalyticsScreen(
    vm: HydrationViewModel
) {

    val ringkasan by vm.ringkasan
        .collectAsStateWithLifecycle()

    val catatan by vm.semuaCatatan
        .collectAsStateWithLifecycle()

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
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {

            Text(
                text = "Analytics",
                style = MaterialTheme.typography.headlineMedium,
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
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text("Total konsumsi tercatat")

                    Text(
                        text = "${String.format(Locale("id", "ID"), "%,d", ringkasan.totalCairanMl)} mL",
                        style = MaterialTheme.typography.headlineMedium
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

        item { InteractiveHydrationChart(catatan) }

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
                    containerColor =
                        MaterialTheme.colorScheme.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(data.first, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))

                        Text(
                            text = "${String.format(Locale("id", "ID"), "%,d", data.second)} mL",
                            style = MaterialTheme.typography.titleSmall,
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


// PROFILE SCREEN
@Composable
fun ProfileScreen(
    vm: HydrationViewModel,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    accountLabel: String = "Tamu",
    onLogout: (() -> Unit)? = null
) {

    val ringkasan by vm.ringkasan
        .collectAsStateWithLifecycle()

    var confirmLogout by remember { mutableStateOf(false) }
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Keluar dari sesi?") },
            text = { Text("Catatan tetap tersimpan secara lokal untuk sesi ini.") },
            confirmButton = { TextButton(onClick = { confirmLogout = false; onLogout?.invoke() }) { Text("Keluar") } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Batal") } }
        )
    }

    // Heka: konfirmasi sebelum menambah data contoh
    var tampilDialogSimulasi by remember {
        mutableStateOf(false)
    }

    var mengisiSimulasi by remember {
        mutableStateOf(false)
    }

    if (tampilDialogSimulasi) {
        AlertDialog(
            onDismissRequest = {
                tampilDialogSimulasi = false
            },
            title = {
                Text("Isi data simulasi?")
            },
            text = {
                Text(
                    "Sebanyak 20 catatan contoh untuk 7 hari terakhir akan ditambahkan. " +
                        "Catatan yang sudah ada tidak dihapus."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilDialogSimulasi = false
                        mengisiSimulasi = true
                        vm.isiDataSimulasi {
                            mengisiSimulasi = false
                        }
                    }
                ) {
                    Text("Tambahkan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tampilDialogSimulasi = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // HEADER
        item {

            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Pengaturan aplikasi HydraTrack",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // APPLICATION PROFILE
        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    DrinkIcon("Air putih")
                    Text(
                        text = "HydraTrack",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Personal Hydration Tracker",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Text(
                        text = "Mode penyimpanan lokal",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (onLogout != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Akun", style = MaterialTheme.typography.titleLarge)
                        Text(accountLabel, style = MaterialTheme.typography.bodyMedium)
                        Text("Catatan tersimpan di perangkat ini, bukan di cloud.", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (accountLabel == "Tamu") "Kembali ke halaman masuk" else "Keluar akun")
                        }
                    }
                }
            }
        }

        // APPEARANCE
        item {

            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        // LIGHT AND DARK MODE
        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            text = "Dark Mode",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = if (darkTheme) {
                                "Tema gelap aktif"
                            } else {
                                "Tema terang aktif"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = darkTheme,
                        onCheckedChange = onThemeChange
                    )
                }
            }
        }

        // PERSONAL TARGET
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "Target Pribadi",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "${ringkasan.targetHariIniMl} mL",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Target dapat ditentukan melalui form catatan minum.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // DATA SIMULASI (Heka)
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "Data Demo",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Tambahkan catatan contoh 7 hari terakhir untuk mencoba Dashboard, Riwayat, filter, dan grafik.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !mengisiSimulasi,
                        onClick = {
                            tampilDialogSimulasi = true
                        }
                    ) {
                        Text(
                            if (mengisiSimulasi) {
                                "Menambahkan…"
                            } else {
                                "Isi Data Simulasi"
                            }
                        )
                    }
                }
            }
        }

        // ABOUT APPLICATION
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "Tentang Aplikasi",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("HydraTrack — HT-02")

                    Text("HealthTrack Mobile Suite")

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Text(
                        text = "Aplikasi pencatatan konsumsi minuman berbasis Room Database.",
                        style = MaterialTheme.typography.bodyMedium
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
