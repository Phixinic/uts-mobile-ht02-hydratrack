
package com.kelompok2.hydratrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .height(100.dp)
    ) {

        // Custom navy navigation background
        Canvas(
            modifier = Modifier.matchParentSize()
        ) {
            val w = size.width
            val h = size.height

            val top = 26.dp.toPx()
            val radius = 30.dp.toPx()
            val center = w / 2f
            val notch = 42.dp.toPx()

            val navigationPath = Path().apply {

                moveTo(radius, top)

                lineTo(center - notch, top)

                cubicTo(
                    center - 28.dp.toPx(), top,
                    center - 28.dp.toPx(), top + 19.dp.toPx(),
                    center, top + 19.dp.toPx()
                )

                cubicTo(
                    center + 28.dp.toPx(), top + 19.dp.toPx(),
                    center + 28.dp.toPx(), top,
                    center + notch, top
                )

                lineTo(w - radius, top)

                cubicTo(
                    w, top,
                    w, top + radius,
                    w, top + radius
                )

                lineTo(w, h - radius)

                cubicTo(
                    w, h,
                    w - radius, h,
                    w - radius, h
                )

                lineTo(radius, h)

                cubicTo(
                    0f, h,
                    0f, h - radius,
                    0f, h - radius
                )

                lineTo(0f, top + radius)

                cubicTo(
                    0f, top,
                    radius, top,
                    radius, top
                )

                close()
            }

            drawPath(
                path = navigationPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF194478),
                        NavigationBackground,
                        Color(0xFF102550)
                    ),
                    startY = top,
                    endY = h
                )
            )
        }

        // Navigation menu items
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(70.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            HydraNavigationItem(
                label = "Home",
                icon = "home",
                selected = currentRoute == "dashboard",
                onClick = onHomeClick,
                modifier = Modifier.weight(1f)
            )

            HydraNavigationItem(
                label = "Analytics",
                icon = "analytics",
                selected = currentRoute == "analytics",
                onClick = onAnalyticsClick,
                modifier = Modifier.weight(1f)
            )

            Spacer(
                modifier = Modifier.width(66.dp)
            )

            HydraNavigationItem(
                label = "Records",
                icon = "records",
                selected = currentRoute == "riwayat",
                onClick = onRecordsClick,
                modifier = Modifier.weight(1f)
            )

            HydraNavigationItem(
                label = "Profile",
                icon = "profile",
                selected = currentRoute == "profile",
                onClick = onProfileClick,
                modifier = Modifier.weight(1f)
            )
        }

        // Floating water-drop button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(64.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            CyanBlue,
                            SkyBlue,
                            PrimaryBlue
                        )
                    )
                )
                .border(
                    width = 2.5.dp,
                    color = Color.White,
                    shape = CircleShape
                )
                .semantics {
                    contentDescription = "Tambah catatan minum"
                }
                .clickable(
                    role = Role.Button,
                    onClick = onAddClick
                ),
            contentAlignment = Alignment.Center
        ) {
            HydraWaterDropIcon(
                modifier = Modifier.size(34.dp),
                color = Color.White
            )
        }
    }
}

@Composable
private fun HydraNavigationItem(
    label: String,
    icon: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconColor = if (selected) {
        SkyBlue
    } else {
        NavigationInactive
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        HydraNavigationIcon(
            icon = icon,
            color = iconColor,
            modifier = Modifier.size(23.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 10.sp,
            maxLines = 1,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            color = if (selected) {
                NavigationActive
            } else {
                NavigationInactive
            }
        )

        Spacer(modifier = Modifier.height(5.dp))

        Box(
            modifier = Modifier
                .width(20.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (selected) {
                        NavigationHighlight
                    } else {
                        Color.Transparent
                    }
                )
        )
    }
}

@Composable
private fun HydraWaterDropIcon(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        val drop = Path().apply {

            moveTo(w * 0.5f, h * 0.08f)

            cubicTo(
                w * 0.40f, h * 0.25f,
                w * 0.14f, h * 0.47f,
                w * 0.14f, h * 0.65f
            )

            cubicTo(
                w * 0.14f, h * 1.01f,
                w * 0.86f, h * 1.01f,
                w * 0.86f, h * 0.65f
            )

            cubicTo(
                w * 0.86f, h * 0.47f,
                w * 0.60f, h * 0.25f,
                w * 0.5f, h * 0.08f
            )

            close()
        }

        drawPath(
            path = drop,
            color = color,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun HydraNavigationIcon(
    icon: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        val path = Path()

        when (icon) {

            "home" -> {
                path.apply {
                    moveTo(w * 0.10f, h * 0.45f)
                    lineTo(w * 0.5f, h * 0.10f)
                    lineTo(w * 0.90f, h * 0.45f)
                    lineTo(w * 0.90f, h * 0.88f)
                    lineTo(w * 0.62f, h * 0.88f)
                    lineTo(w * 0.62f, h * 0.62f)
                    lineTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.38f, h * 0.88f)
                    lineTo(w * 0.10f, h * 0.88f)
                    close()
                }
            }

            "analytics" -> {
                path.apply {
                    moveTo(w * 0.20f, h * 0.88f)
                    lineTo(w * 0.20f, h * 0.58f)

                    moveTo(w * 0.50f, h * 0.88f)
                    lineTo(w * 0.50f, h * 0.34f)

                    moveTo(w * 0.80f, h * 0.88f)
                    lineTo(w * 0.80f, h * 0.10f)
                }
            }

            "records" -> {
                path.apply {
                    moveTo(w * 0.50f, h * 0.10f)
                    lineTo(w * 0.92f, h * 0.35f)
                    lineTo(w * 0.50f, h * 0.60f)
                    lineTo(w * 0.08f, h * 0.35f)
                    close()

                    moveTo(w * 0.08f, h * 0.58f)
                    lineTo(w * 0.50f, h * 0.83f)
                    lineTo(w * 0.92f, h * 0.58f)
                }
            }

            "profile" -> {

                drawCircle(
                    color = color,
                    radius = w * 0.19f,
                    center = Offset(
                        w * 0.50f,
                        h * 0.28f
                    ),
                    style = Stroke(strokeWidth)
                )

                path.apply {
                    moveTo(w * 0.12f, h * 0.90f)

                    cubicTo(
                        w * 0.12f, h * 0.45f,
                        w * 0.88f, h * 0.45f,
                        w * 0.88f, h * 0.90f
                    )
                }
            }
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 390,
    heightDp = 150
)
@Composable
private fun HydraBottomBarPreview() {

    HydraTrackTheme(
        darkTheme = false
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.background
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            HydraBottomBar(
                currentRoute = "dashboard",
                onHomeClick = {},
                onAnalyticsClick = {},
                onAddClick = {},
                onRecordsClick = {},
                onProfileClick = {}
            )
        }
    }
}
