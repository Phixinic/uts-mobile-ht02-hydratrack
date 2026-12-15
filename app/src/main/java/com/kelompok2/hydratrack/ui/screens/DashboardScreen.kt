package com.kelompok2.hydratrack.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kelompok2.hydratrack.data.HydrationRecordEntity
import com.kelompok2.hydratrack.ui.components.CircularHydrationProgress
import com.kelompok2.hydratrack.ui.components.DrinkIcon
import com.kelompok2.hydratrack.ui.components.InteractiveHydrationChart
import com.kelompok2.hydratrack.ui.theme.*
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    vm: HydrationViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val summary by vm.ringkasan.collectAsStateWithLifecycle()
    val records by vm.semuaCatatan.collectAsStateWithLifecycle()
    DashboardContent(
        totalToday = summary.totalHariIniMl,
        targetToday = summary.targetHariIniMl,
        percent = summary.persenTarget.toFloat(),
        totalAll = summary.totalCairanMl,
        countAll = summary.jumlahCatatan,
        mostFrequent = summary.jenisTerbanyak,
        message = summary.pesan,
        records = records,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToForm = onNavigateToForm,
        onNavigateToDetail = onNavigateToDetail
    )
}

@Composable
private fun DashboardContent(
    totalToday: Int,
    targetToday: Int,
    percent: Float,
    totalAll: Int,
    countAll: Int,
    mostFrequent: String,
    message: String,
    records: List<HydrationRecordEntity>,
    onNavigateToHistory: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val todayRecords = records.filter { it.tanggal == today }.sortedWith(compareByDescending<HydrationRecordEntity> { it.waktu }.thenByDescending { it.id })
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { DashboardHeader() }
        item { InteractiveHydrationChart(records) }
        item { TodayCard(totalToday, targetToday, percent, message) }
        item {
            Text("Ringkasan Konsumsi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardSummary("Total tercatat", "${formatMl(totalAll)} mL", Modifier.weight(1f))
                DashboardSummary("Total aktivitas", "$countAll kali", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            DashboardSummary("Minuman paling sering", if (countAll == 0) "Belum ada" else mostFrequent.ifBlank { "Belum ada" }, Modifier.fillMaxWidth())
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Catatan Hari Ini", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = onNavigateToHistory) { Text("Lihat semua ›") }
            }
        }
        if (todayRecords.isEmpty()) {
            item { DashboardSummary("Belum ada catatan hari ini", "Mulai catat minumanmu.", Modifier.fillMaxWidth()) }
        } else {
            items(todayRecords.take(3), key = { it.id }) { record ->
                DashboardRecord(record) { onNavigateToDetail(record.id) }
            }
        }
        item {
            Button(onClick = onNavigateToForm, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(16.dp)) { Text("+ Tambah Catatan") }
        }
        item {
            Text("HydraTrack bersifat edukatif dan bukan penentu kebutuhan cairan medis.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DashboardHeader() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(Modifier.size(42.dp)) {
            val w = size.width; val h = size.height
            val drop = Path().apply {
                moveTo(w*.50f,h*.04f)
                cubicTo(w*.35f,h*.30f,w*.10f,h*.48f,w*.10f,h*.66f)
                cubicTo(w*.10f,h*1.04f,w*.90f,h*1.04f,w*.90f,h*.66f)
                cubicTo(w*.90f,h*.48f,w*.65f,h*.30f,w*.50f,h*.04f); close()
            }
            drawPath(drop, Brush.verticalGradient(listOf(PrimaryBlue, CyanBlue)))
            drawCircle(Color.White.copy(alpha = .60f), w*.085f, Offset(w*.34f,h*.63f))
        }
        Column(Modifier.weight(1f)) {
            Row {
                Text("Hydra", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                Text("Track", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            // Keep this label for the existing navigation test.
            Text("Pantau hidrasi harianmu", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TodayCard(total: Int, target: Int, percent: Float, message: String) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF233DB1), Color(0xFF12658D))))) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(CyanBlue.copy(alpha = .17f), size.width*.33f, Offset(size.width*.97f, size.height*.10f))
            drawCircle(SkyBlue.copy(alpha = .10f), size.width*.25f, Offset(size.width*.97f, size.height*.10f))
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Hidrasi Hari Ini", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Text("${formatMl(total)} mL", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text("Target ${formatMl(target)} mL", color = Color.White, style = MaterialTheme.typography.bodySmall)
                Text("Sisa ${formatMl((target - total).coerceAtLeast(0))} mL", color = Color.White, style = MaterialTheme.typography.bodySmall)
                Text(message, color = Color.White, style = MaterialTheme.typography.bodySmall)
            }
            CircularHydrationProgress(percent, Modifier.size(84.dp))
        }
    }
}

@Composable
private fun DashboardSummary(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DashboardRecord(record: HydrationRecordEntity, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DrinkIcon(record.jenisMinuman)
            Column(Modifier.weight(1f)) {
                Text(record.jenisMinuman, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(record.waktu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${formatMl(record.jumlahMl)} mL", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatMl(value: Int): String = String.format(Locale("id", "ID"), "%,d", value)

@Preview(showBackground = true, widthDp = 390, heightDp = 850)
@Composable
private fun DashboardPreview() {
    HydraTrackTheme(darkTheme = false, dynamicColor = false) {
        DashboardContent(0, 2000, 0f, 0, 0, "Belum ada", "Mulai catat minumanmu.", emptyList(), {}, {}, {})
    }
}
