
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kelompok2.hydratrack.data.HydrationRecordEntity
import com.kelompok2.hydratrack.ui.theme.*
import com.kelompok2.hydratrack.viewmodel.HydrationViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    vm: HydrationViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val ringkasan by vm.ringkasan.collectAsStateWithLifecycle()
    val catatan by vm.semuaCatatan.collectAsStateWithLifecycle()

    DashboardContent(
        totalHariIni = ringkasan.totalHariIniMl,
        targetHariIni = ringkasan.targetHariIniMl,
        persenTarget = ringkasan.persenTarget.toFloat(),
        totalCairan = ringkasan.totalCairanMl,
        jumlahCatatan = ringkasan.jumlahCatatan,
        jenisTerbanyak = ringkasan.jenisTerbanyak?.toString()
            ?: "Belum ada",
        pesan = ringkasan.pesan,
        catatan = catatan,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToForm = onNavigateToForm,
        onNavigateToDetail = onNavigateToDetail
    )
}

@Composable
private fun DashboardContent(
    totalHariIni: Int,
    targetHariIni: Int,
    persenTarget: Float,
    totalCairan: Int,
    jumlahCatatan: Int,
    jenisTerbanyak: String,
    pesan: String,
    catatan: List<HydrationRecordEntity>,
    onNavigateToHistory: () -> Unit,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val tanggalHariIni = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(Date())

    val catatanHariIni = catatan.filter {
        it.tanggal == tanggalHariIni
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            DashboardHeader()
        }

        item {
            HydrationChart(catatan)
        }

        item {
            HydrationProgressCard(
                total = totalHariIni,
                target = targetHariIni,
                persen = persenTarget,
                pesan = pesan
            )
        }

        item {
            Text(
                text = "Ringkasan Konsumsi",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Total tercatat",
                    value = "${formatNumber(totalCairan)} mL",
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Total aktivitas",
                    value = "$jumlahCatatan kali",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SummaryCard(
                title = "Minuman paling sering",
                value = jenisTerbanyak.ifBlank { "Belum ada" },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Catatan Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                TextButton(onClick = onNavigateToHistory) {
                    Text("Lihat semua ›")
                }
            }
        }

        if (catatanHariIni.isEmpty()) {
            item {
                SummaryCard(
                    title = "Belum ada catatan hari ini",
                    value = "Mulai catat minumanmu.",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(
                items = catatanHariIni.take(3),
                key = { it.id }
            ) { record ->
                DashboardRecordCard(
                    record = record,
                    onClick = {
                        onNavigateToDetail(record.id)
                    }
                )
            }
        }

        item {
            Button(
                onClick = onNavigateToForm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("+ Tambah Catatan")
            }
        }

        item {
            Text(
                text = "HydraTrack bersifat edukatif dan bukan penentu kebutuhan cairan medis.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DashboardHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WaterLogo(
            modifier = Modifier.size(44.dp)
        )

        Column {
            Row {
                Text(
                    text = "Hydra",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Track",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Pantau hidrasi harianmu",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WaterLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val drop = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.08f)

            cubicTo(
                size.width * 0.35f,
                size.height * 0.34f,
                size.width * 0.12f,
                size.height * 0.48f,
                size.width * 0.12f,
                size.height * 0.66f
            )

            cubicTo(
                size.width * 0.12f,
                size.height * 1.02f,
                size.width * 0.88f,
                size.height * 1.02f,
                size.width * 0.88f,
                size.height * 0.66f
            )

            cubicTo(
                size.width * 0.88f,
                size.height * 0.48f,
                size.width * 0.65f,
                size.height * 0.34f,
                size.width * 0.5f,
                size.height * 0.08f
            )

            close()
        }

        drawPath(
            path = drop,
            brush = Brush.verticalGradient(
                colors = listOf(PrimaryBlue, CyanBlue)
            )
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = size.width * 0.12f,
            center = Offset(
                size.width * 0.38f,
                size.height * 0.65f
            )
        )
    }
}

@Composable
private fun HydrationChart(
    catatan: List<HydrationRecordEntity>
) {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    )

    val labelFormat = SimpleDateFormat(
        "dd/MM",
        Locale.US
    )

    val days = (6 downTo 0).map { offset ->
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -offset)
        }.time
    }

    val totals = days.map { date ->
        catatan.filter {
            it.tanggal == dateFormat.format(date)
        }.sumOf { it.jumlahMl }
    }

    val maxValue = (totals.maxOrNull() ?: 0)
        .coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Overview",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Konsumsi 7 hari terakhir",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (totals.all { it == 0 }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada data grafik",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val chartHeight = size.height * 0.85f
                    val step = size.width / 6f

                    val points = totals.mapIndexed { index, total ->
                        Offset(
                            x = index * step,
                            y = size.height -
                                    (total.toFloat() / maxValue) *
                                    chartHeight
                        )
                    }

                    val line = Path().apply {
                        moveTo(points.first().x, points.first().y)

                        for (i in 1 until points.size) {
                            val previous = points[i - 1]
                            val current = points[i]
                            val middle = (previous.x + current.x) / 2f

                            cubicTo(
                                middle,
                                previous.y,
                                middle,
                                current.y,
                                current.x,
                                current.y
                            )
                        }
                    }

                    val area = Path().apply {
                        addPath(line)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }

                    drawPath(
                        path = area,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                CyanBlue.copy(alpha = 0.65f),
                                CyanBlue.copy(alpha = 0f)
                            )
                        )
                    )

                    drawPath(
                        path = line,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                PrimaryBlue,
                                SkyBlue
                            )
                        ),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEach { date ->
                    Text(
                        text = labelFormat.format(date),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HydrationProgressCard(
    total: Int,
    target: Int,
    persen: Float,
    pesan: String
) {
    val progress = (persen / 100f).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        GradientStart,
                        GradientMiddle,
                        GradientEnd
                    )
                )
            )
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Hidrasi Hari Ini",
                color = Color.White,
                fontSize = 14.sp
            )

            Text(
                text = "${formatNumber(total)} mL",
                color = Color.White,
                fontSize = 29.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Target ${formatNumber(target)} mL",
                color = Color.White,
                fontSize = 13.sp
            )

            Text(
                text = pesan,
                color = Color.White,
                fontSize = 11.sp
            )
        }

        Box(
            modifier = Modifier.size(90.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxSize(),
                color = DeepBlue,
                trackColor = Color.White.copy(alpha = 0.5f),
                strokeWidth = 9.dp,
                strokeCap = StrokeCap.Round
            )

            Text(
                text = "${persen.toInt()}%",
                color = DeepBlue,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DashboardRecordCard(
    record: HydrationRecordEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(IconBackground),
                contentAlignment = Alignment.Center
            ) {
                WaterLogo(
                    modifier = Modifier.size(25.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = record.jenisMinuman,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${record.waktu} • ${record.jumlahMl} mL",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "›",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 26.sp
            )
        }
    }
}

private fun formatNumber(value: Int): String {
    return String.format(
        Locale("id", "ID"),
        "%,d",
        value
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 850)
@Composable
private fun DashboardPreview() {
    HydraTrackTheme(
        darkTheme = false,
        dynamicColor = false
    ) {
        DashboardContent(
            totalHariIni = 1800,
            targetHariIni = 2000,
            persenTarget = 90f,
            totalCairan = 1800,
            jumlahCatatan = 4,
            jenisTerbanyak = "Air putih",
            pesan = "Hampir mencapai target pribadi.",
            catatan = emptyList(),
            onNavigateToHistory = {},
            onNavigateToForm = {},
            onNavigateToDetail = {}
        )
    }
}
