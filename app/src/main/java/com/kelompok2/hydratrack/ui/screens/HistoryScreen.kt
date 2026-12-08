
package com.kelompok2.hydratrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Riwayat Konsumsi",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Daftar catatan konsumsi minuman."
        )

        Button(
            onClick = onNavigateToForm,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Tambah Catatan")
        }

        // Temporary button for navigation testing.
        OutlinedButton(
            onClick = { onNavigateToDetail(1) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Uji Navigasi Detail")
        }

        TextButton(
            onClick = onNavigateBack
        ) {
            Text("Kembali")
        }
    }
}
