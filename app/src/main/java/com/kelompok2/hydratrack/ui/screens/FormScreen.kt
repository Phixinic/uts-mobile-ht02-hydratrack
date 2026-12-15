
package com.kelompok2.hydratrack.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kelompok2.hydratrack.ui.components.DrinkIcon
import com.kelompok2.hydratrack.ErrorForm
import com.kelompok2.hydratrack.FormCatatan
import com.kelompok2.hydratrack.daftarJenisMinuman
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun FormScreen(
    vm: HydrationViewModel,
    recordId: Int,
    onNavigateBack: () -> Unit
) {
    if (recordId == 0) {

        val initialForm = remember(vm) {
            vm.formBaru()
        }

        HydrationFormContent(
            vm = vm,
            recordId = recordId,
            initialForm = initialForm,
            onNavigateBack = onNavigateBack
        )

    } else {

        val catatanFlow = remember(vm, recordId) {
            vm.catatanById(recordId)
        }

        val catatan by catatanFlow
            .collectAsStateWithLifecycle(
                initialValue = null
            )

        val record = catatan

        if (record == null) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    "Memuat catatan atau catatan tidak ditemukan."
                )

                TextButton(
                    onClick = onNavigateBack
                ) {
                    Text("Kembali")
                }
            }

        } else {

            val initialForm = remember(record) {
                vm.formDari(record)
            }

            HydrationFormContent(
                vm = vm,
                recordId = recordId,
                initialForm = initialForm,
                onNavigateBack = onNavigateBack
            )
        }
    }
}

@Composable
private fun HydrationFormContent(
    vm: HydrationViewModel,
    recordId: Int,
    initialForm: FormCatatan,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEdit = recordId > 0

    var form by remember(recordId) {
        mutableStateOf(initialForm)
    }

    var error by remember(recordId) {
        mutableStateOf(ErrorForm())
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    // Heka: cegah perubahan hilang tanpa sengaja dan cegah simpan ganda
    var menyimpan by remember(recordId) {
        mutableStateOf(false)
    }

    var tampilDialogBatal by remember {
        mutableStateOf(false)
    }

    val adaPerubahan = form != initialForm

    val mintaKeluar: () -> Unit = {
        if (adaPerubahan && !menyimpan) {
            tampilDialogBatal = true
        } else {
            onNavigateBack()
        }
    }

    BackHandler(enabled = adaPerubahan && !menyimpan) {
        tampilDialogBatal = true
    }

    if (tampilDialogBatal) {
        AlertDialog(
            onDismissRequest = {
                tampilDialogBatal = false
            },
            title = {
                Text("Buang perubahan?")
            },
            text = {
                Text(
                    if (isEdit) {
                        "Perubahan pada catatan ini belum disimpan dan akan hilang."
                    } else {
                        "Data yang sudah kamu isi belum disimpan dan akan hilang."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilDialogBatal = false
                        onNavigateBack()
                    }
                ) {
                    Text(
                        text = "Buang",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tampilDialogBatal = false
                    }
                ) {
                    Text("Lanjut mengisi")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        item {
            TextButton(
                onClick = mintaKeluar
            ) {
                Text("‹ Kembali")
            }

            Text(
                text = if (isEdit) {
                    "Ubah Catatan"
                } else {
                    "Tambah Catatan"
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Lengkapi informasi konsumsi minumanmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text("Waktu konsumsi", style = MaterialTheme.typography.titleMedium)

                    // TANGGAL
                    HydraFormField(
                        value = form.tanggal,
                        label = "Tanggal konsumsi",
                        errorText = error.tanggal,
                        onValueChange = {
                            form = form.copy(tanggal = it)
                        }
                    )

                    OutlinedButton(
                        onClick = {
                            val calendar = Calendar.getInstance()

                            DatePickerDialog(
                                context,
                                { _, year, month, day ->

                                    form = form.copy(
                                        tanggal = String.format(
                                            Locale.US,
                                            "%04d-%02d-%02d",
                                            year,
                                            month + 1,
                                            day
                                        )
                                    )
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pilih Tanggal")
                    }

                    // WAKTU
                    HydraFormField(
                        value = form.waktu,
                        label = "Waktu konsumsi (JJ:MM)",
                        errorText = error.waktu,
                        onValueChange = {
                            form = form.copy(waktu = it)
                        }
                    )

                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val calendar = Calendar.getInstance()

                            TimePickerDialog(
                                context,
                                { _, hour, minute ->

                                    form = form.copy(
                                        waktu = String.format(
                                            Locale.US,
                                            "%02d:%02d",
                                            hour,
                                            minute
                                        )
                                    )
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                            ).show()
                        }
                    ) {
                        Text("Pilih Jam")
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Informasi minuman", style = MaterialTheme.typography.titleMedium)

                    // JUMLAH MINUMAN
                    HydraFormField(
                        value = form.jumlah,
                        label = "Jumlah minuman (mL)",
                        errorText = error.jumlah,
                        numeric = true,
                        onValueChange = {
                            form = form.copy(jumlah = it)
                        }
                    )

                    LazyRow(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            listOf(
                                "50", "100", "200",
                                "250", "300", "500"
                            )
                        ) { jumlah ->

                            FilterChip(
                                selected = form.jumlah == jumlah,
                                onClick = {
                                    form = form.copy(
                                        jumlah = jumlah
                                    )
                                },
                                label = {
                                    Text("$jumlah mL")
                                }
                            )
                        }
                    }

                    // JENIS MINUMAN
                    Text(
                        text = "Jenis minuman",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                expanded = true
                            }
                        ) {
                            Text(
                                form.jenis.ifBlank {
                                    "Pilih jenis minuman"
                                }
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = {
                                expanded = false
                            }
                        ) {

                            daftarJenisMinuman.forEach { jenis ->

                                DropdownMenuItem(
                                    text = { Text(jenis) },
                                    leadingIcon = { DrinkIcon(jenis) },
                                    onClick = {
                                        form = form.copy(
                                            jenis = jenis
                                        )

                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    error.jenis?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text("Target dan catatan", style = MaterialTheme.typography.titleMedium)

                    // TARGET PRIBADI
                    HydraFormField(
                        value = form.target,
                        label = "Target pribadi (mL)",
                        errorText = error.target,
                        numeric = true,
                        onValueChange = {
                            form = form.copy(target = it)
                        }
                    )

                    // CATATAN OPSIONAL
                    OutlinedTextField(
                        value = form.catatan,
                        onValueChange = {
                            if (it.length <= 100) {
                                form = form.copy(
                                    catatan = it
                                )
                            }
                        },
                        label = {
                            Text("Catatan (opsional)")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        minLines = 3,
                        maxLines = 4,
                        isError = error.catatan != null,
                        supportingText = {
                            Text(
                                error.catatan
                                    ?: "${form.catatan.length}/100 karakter"
                            )
                        }
                    )

                    LazyRow(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            listOf(
                                "Bangun tidur",
                                "Setelah olahraga",
                                "Habis makan",
                                "Cuaca panas",
                                "Sebelum tidur"
                            )
                        ) { catatan ->

                            FilterChip(
                                selected = form.catatan == catatan,
                                onClick = {
                                    form = form.copy(
                                        catatan = catatan
                                    )
                                },
                                label = {
                                    Text(catatan)
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(18.dp),
                enabled = !menyimpan,
                onClick = {
                    val hasil = vm.simpan(
                        id = recordId,
                        form = form
                    ) {
                        onNavigateBack()
                    }
                    error = hasil
                    menyimpan = !hasil.adaError
                }
            ) {
                Text(
                    if (menyimpan) {
                        "Menyimpan…"
                    } else if (isEdit) {
                        "Simpan Perubahan"
                    } else {
                        "Simpan Catatan"
                    }
                )
            }
        }

        item {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    form = initialForm
                    error = ErrorForm()
                }
            ) {
                Text("Reset Form")
            }

            TextButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = !menyimpan,
                onClick = mintaKeluar
            ) {
                Text("Batal")
            }
        }
    }
}

@Composable
private fun HydraFormField(
    value: String,
    label: String,
    errorText: String?,
    numeric: Boolean = false,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        isError = errorText != null,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) {
                KeyboardType.Number
            } else {
                KeyboardType.Text
            }
        ),
        supportingText = {
            errorText?.let {
                Text(it)
            }
        }
    )
}
