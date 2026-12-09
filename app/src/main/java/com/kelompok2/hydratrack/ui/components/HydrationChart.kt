package com.kelompok2.hydratrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kelompok2.hydratrack.data.HydrationRecordEntity
import com.kelompok2.hydratrack.ui.theme.SkyBlue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private data class ChartPoint(val label: String, val detail: String, val ml: Long)

@Composable
fun InteractiveHydrationChart(records: List<HydrationRecordEntity>) {
    var period by rememberSaveable { mutableStateOf("Week") }
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    val points = remember(records, period, today) { buildPoints(records, period, today) }
    var selected by rememberSaveable(period, today) { mutableStateOf(points.lastIndex) }
    val index = selected.coerceIn(0, points.lastIndex)
    val point = points[index]
    val primary = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val surface = MaterialTheme.colorScheme.surface
    val maximum = (points.maxOfOrNull { it.ml } ?: 0L).coerceAtLeast(1L).toFloat()
    val total = points.sumOf { it.ml }
    val subtitle = when (period) {
        "Day" -> "Hari ini · per 4 jam"
        "Month" -> "30 hari terakhir"
        else -> "7 hari terakhir"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = surface)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Day", "Week", "Month").forEach { option ->
                    FilterChip(
                        selected = period == option,
                        onClick = { period = option },
                        label = { Text(option) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${formatChartMl(total)} mL", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            if (total == 0L) {
                Text("Belum ada konsumsi pada periode ini.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { selected = index - 1 }, enabled = index > 0) { Text("‹") }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(point.detail, style = MaterialTheme.typography.bodySmall)
                    Text("${formatChartMl(point.ml)} mL", color = primary, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = { selected = index + 1 }, enabled = index < points.lastIndex) { Text("›") }
            }
            Canvas(
                Modifier.fillMaxWidth().height(138.dp)
                    .pointerInput(points) {
                        detectTapGestures { tap ->
                            val padding = 8.dp.toPx()
                            val span = (size.width - 2 * padding).coerceAtLeast(1f)
                            selected = (((tap.x - padding) / span) * points.lastIndex).roundToInt().coerceIn(0, points.lastIndex)
                        }
                    }
            ) {
                val pad = 8.dp.toPx()
                val bottom = size.height - pad
                val span = (size.width - 2 * pad).coerceAtLeast(1f)
                val height = (size.height - 2 * pad).coerceAtLeast(1f)
                repeat(4) { i ->
                    val y = pad + height * i / 3f
                    drawLine(grid, Offset(pad, y), Offset(size.width - pad, y), strokeWidth = 1.dp.toPx())
                }
                val coords = points.mapIndexed { i, value ->
                    Offset(pad + span * i / points.lastIndex.coerceAtLeast(1), bottom - height * value.ml.toFloat() / maximum)
                }
                val line = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1..coords.lastIndex) {
                        val a = coords[i - 1]; val b = coords[i]
                        val mid = (a.x + b.x) / 2f
                        cubicTo(mid, a.y, mid, b.y, b.x, b.y)
                    }
                }
                val area = Path().apply {
                    addPath(line); lineTo(coords.last().x, bottom); lineTo(coords.first().x, bottom); close()
                }
                drawPath(area, Brush.verticalGradient(listOf(SkyBlue.copy(alpha = .45f), SkyBlue.copy(alpha = 0f))))
                drawPath(line, primary, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                val active = coords[index]
                drawLine(primary.copy(alpha = .5f), Offset(active.x, pad), Offset(active.x, bottom), strokeWidth = 1.dp.toPx())
                drawCircle(surface, 6.dp.toPx(), active)
                drawCircle(primary, 4.dp.toPx(), active)
            }
            val labelIndices = if (points.size <= 7) points.indices.toList() else listOf(0, 7, 14, 21, points.lastIndex)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                labelIndices.forEach { i ->
                    Text(points[i].label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("Ketuk grafik atau gunakan panah untuk melihat nilai.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun buildPoints(records: List<HydrationRecordEntity>, period: String, today: String): List<ChartPoint> {
    if (period == "Day") {
        val totals = LongArray(6)
        records.filter { it.tanggal == today }.forEach { record ->
            val hour = record.waktu.substringBefore(':').toIntOrNull()
            if (hour != null && hour in 0..23) totals[hour / 4] += record.jumlahMl.toLong()
        }
        return (0..5).map { i ->
            val start = i * 4
            val label = String.format(Locale.US, "%02d:00", start)
            ChartPoint(label.substringBefore(':'), "$label–${String.format(Locale.US, "%02d:59", start + 3)}", totals[i])
        }
    }
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val labelFormat = SimpleDateFormat("dd/MM", Locale.US)
    val totalsByDate = records.groupingBy { it.tanggal }.fold(0L) { sum, record -> sum + record.jumlahMl.toLong() }
    val count = if (period == "Month") 30 else 7
    return (count - 1 downTo 0).map { offset ->
        val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }.time
        val key = dateFormat.format(date)
        ChartPoint(labelFormat.format(date), key, totalsByDate[key] ?: 0L)
    }
}

private fun formatChartMl(value: Long): String = String.format(Locale("id", "ID"), "%,d", value)
