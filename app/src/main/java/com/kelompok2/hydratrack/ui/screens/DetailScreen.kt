
package com.kelompok2.hydratrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kelompok2.hydratrack.ui.theme.*
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel

@Composable
fun DetailScreen(
    vm: HydrationViewModel,
    recordId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    val catatanFlow = remember(vm, recordId) {
        vm.catatanById(recordId)
    }

    val catatan by catatanFlow
        .collectAsStateWithLifecycle(
            initialValue = null
        )

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    val record = catatan

    if (record == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Memuat catatan atau catatan tidak ditemukan.")

            TextButton(
                onClick = onNavigateBack
            ) {
                Text("Kembali")
            }
        }

        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        item {
            TextButton(
                onClick = onNavigateBack
            ) {
                Text("‹ Kembali")
            }

            Text(
                text = "Detail Catatan",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    GradientStart,
                                    GradientMiddle,
                                    GradientEnd
                                )
                            )
                        )
                        .padding(30.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = record.jenisMinuman,
                        color = Color.White
                    )

                    Text(
                        text = "${record.jumlahMl} mL",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Konsumsi tercatat",
                        color = Color.White
                    )
                }
            }
        }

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
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    DetailInformation(
                        label = "ID Catatan",
                        value = "#${record.id}"
                    )

                    HorizontalDivider()

                    DetailInformation(
                        label = "Tanggal",
                        value = record.tanggal
                    )

                    HorizontalDivider()

                    DetailInformation(
                        label = "Waktu",
                        value = record.waktu
                    )

                    HorizontalDivider()

                    DetailInformation(
                        label = "Jenis Minuman",
                        value = record.jenisMinuman
                    )

                    HorizontalDivider()

                    DetailInformation(
                        label = "Target Pribadi",
                        value = "${record.targetPribadi} mL"
                    )

                    HorizontalDivider()

                    Text(
                        text = "Catatan",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = record.catatan.ifBlank {
                            "Tidak ada catatan"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                onClick = {
                    onNavigateToEdit(record.id)
                }
            ) {
                Text("Ubah Catatan")
            }
        }

        item {
            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor =
                        MaterialTheme.colorScheme.error
                ),
                onClick = {
                    showDeleteDialog = true
                }
            ) {
                Text("Hapus Catatan")
            }
        }
    }

    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Hapus Catatan?")
            },
            text = {
                Text(
                    "Catatan ini akan dihapus secara permanen. Apakah kamu yakin?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false

                        vm.hapus(record) {
                            onNavigateBack()
                        }
                    }
                ) {
                    Text(
                        text = "Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DetailInformation(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value,
            fontWeight = FontWeight.Medium
        )
    }
}
