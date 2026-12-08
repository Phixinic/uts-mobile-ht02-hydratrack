
package com.kelompok2.hydratrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DetailScreen(
    recordId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Detail Catatan",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "ID catatan: $recordId"
        )

        Button(
            onClick = {
                onNavigateToEdit(recordId)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ubah Catatan")
        }

        TextButton(
            onClick = onNavigateBack
        ) {
            Text("Kembali")
        }
    }
}
