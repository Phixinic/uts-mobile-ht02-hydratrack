
package com.kelompok2.hydratrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FormScreen(
    recordId: Int,
    onNavigateBack: () -> Unit
) {
    val isEditMode = recordId > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isEditMode) {
                "Ubah Catatan"
            } else {
                "Tambah Catatan"
            },
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Form pencatatan konsumsi minuman."
        )

        if (isEditMode) {
            Text("ID catatan: $recordId")
        }

        TextButton(
            onClick = onNavigateBack
        ) {
            Text("Kembali")
        }
    }
}
