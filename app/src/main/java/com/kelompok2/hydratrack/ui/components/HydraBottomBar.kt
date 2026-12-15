package com.kelompok2.hydratrack.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kelompok2.hydratrack.ui.theme.*

@Composable
fun HydraBottomBar(
    currentRoute: String,
    onHomeClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onAddClick: () -> Unit,
    onRecordsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 5.dp).height(88.dp)) {
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(64.dp).shadow(6.dp, RoundedCornerShape(27.dp)).clip(RoundedCornerShape(27.dp)).background(Brush.verticalGradient(listOf(Color(0xFF194478), NavigationBackground))))
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(64.dp).padding(horizontal = 4.dp).selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
            NavigationItem("Home", "home", currentRoute == "dashboard", onHomeClick, Modifier.weight(1f))
            NavigationItem("Analytics", "analytics", currentRoute == "analytics", onAnalyticsClick, Modifier.weight(1f))
            Spacer(Modifier.width(56.dp))
            NavigationItem("Records", "records", currentRoute == "riwayat", onRecordsClick, Modifier.weight(1f))
            NavigationItem("Profile", "profile", currentRoute == "profile", onProfileClick, Modifier.weight(1f))
        }
        Box(
            Modifier.align(Alignment.TopCenter).size(56.dp).shadow(7.dp, CircleShape).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF3052D4), Color(0xFF0877A5))))
                .border(2.dp, Color.White, CircleShape)
                .semantics { contentDescription = "Tambah catatan minum" }
                .clickable(role = Role.Button, onClick = onAddClick),
            contentAlignment = Alignment.Center
        ) {
            NavigationGlyph("drop", Color.White, Modifier.size(31.dp))
        }
    }
}

@Composable
private fun NavigationItem(label: String, glyph: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val tint by animateColorAsState(if (selected) Color(0xFF83E3FF) else NavigationInactive, label = "navIconColor")
    Column(modifier.fillMaxHeight().clip(RoundedCornerShape(15.dp)).selectable(selected, role = Role.Tab, onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        NavigationGlyph(glyph, tint, Modifier.size(21.dp))
        Spacer(Modifier.height(3.dp))
        Text(label, color = if (selected) NavigationActive else NavigationInactive, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(18.dp).height(3.dp).clip(CircleShape).background(if (selected) Color(0xFF83E3FF) else Color.Transparent))
    }
}

@Composable
private fun NavigationGlyph(glyph: String, tint: Color, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val stroke = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            when (glyph) {
                "home" -> {
                    moveTo(w*.10f,h*.43f); lineTo(w*.50f,h*.10f); lineTo(w*.90f,h*.43f)
                    lineTo(w*.90f,h*.88f); lineTo(w*.62f,h*.88f); lineTo(w*.62f,h*.61f); lineTo(w*.38f,h*.61f); lineTo(w*.38f,h*.88f); lineTo(w*.10f,h*.88f); close()
                }
                "analytics" -> {
                    moveTo(w*.18f,h*.87f); lineTo(w*.18f,h*.58f)
                    moveTo(w*.50f,h*.87f); lineTo(w*.50f,h*.35f)
                    moveTo(w*.82f,h*.87f); lineTo(w*.82f,h*.12f)
                }
                "records" -> {
                    moveTo(w*.50f,h*.10f); lineTo(w*.92f,h*.35f); lineTo(w*.50f,h*.60f); lineTo(w*.08f,h*.35f); close()
                    moveTo(w*.08f,h*.58f); lineTo(w*.50f,h*.84f); lineTo(w*.92f,h*.58f)
                }
                "profile" -> {
                    moveTo(w*.12f,h*.90f); cubicTo(w*.12f,h*.45f,w*.88f,h*.45f,w*.88f,h*.90f)
                }
                "drop" -> {
                    moveTo(w*.50f,h*.06f); cubicTo(w*.37f,h*.29f,w*.14f,h*.48f,w*.14f,h*.65f)
                    cubicTo(w*.14f,h*1.03f,w*.86f,h*1.03f,w*.86f,h*.65f)
                    cubicTo(w*.86f,h*.48f,w*.63f,h*.29f,w*.50f,h*.06f); close()
                    moveTo(w*.39f,h*.66f); lineTo(w*.61f,h*.66f); moveTo(w*.50f,h*.55f); lineTo(w*.50f,h*.77f)
                }
            }
        }
        if (glyph == "profile") drawCircle(tint, w*.18f, Offset(w*.50f,h*.26f), style = stroke)
        drawPath(path, tint, style = stroke)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 120)
@Composable
private fun HydraBottomBarPreview() {
    HydraTrackTheme(darkTheme = false) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.BottomCenter) {
            HydraBottomBar("dashboard", {}, {}, {}, {}, {})
        }
    }
}
