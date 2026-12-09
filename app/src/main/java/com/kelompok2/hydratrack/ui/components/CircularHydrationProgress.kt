package com.kelompok2.hydratrack.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CircularHydrationProgress(percent: Float, modifier: Modifier = Modifier) {
    val safePercent = if (percent.isFinite()) percent.coerceAtLeast(0f) else 0f
    val progress by animateFloatAsState(
        targetValue = (safePercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "hydrationProgress"
    )
    Box(modifier = modifier.size(92.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = Color.White,
            trackColor = Color.White.copy(alpha = .28f),
            strokeWidth = 7.dp,
            strokeCap = StrokeCap.Round
        )
        Text("${safePercent.toInt()}%", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
