package com.kelompok2.hydratrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun DrinkIcon(drink: String, modifier: Modifier = Modifier) {
    val type = drink.trim().lowercase(Locale.ROOT)
    val tint = MaterialTheme.colorScheme.primary
    Box(modifier = modifier.size(46.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(27.dp)) {
            val w = size.width; val h = size.height
            val stroke = Stroke(1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun point(x: Float, y: Float) = Offset(w * x, h * y)
            when (type) {
                "teh", "kopi" -> {
                    drawRoundRect(tint, point(.14f,.32f), Size(w*.57f,h*.47f), CornerRadius(w*.12f), style = stroke)
                    drawArc(tint,-90f,180f,false,point(.60f,.37f),Size(w*.34f,h*.31f),style=stroke)
                    drawLine(tint,point(.12f,.91f),point(.85f,.91f),strokeWidth=1.9.dp.toPx(),cap=StrokeCap.Round)
                    drawLine(tint,point(.34f,.08f),point(.34f,.20f),strokeWidth=1.9.dp.toPx(),cap=StrokeCap.Round)
                    drawLine(tint,point(.52f,.08f),point(.52f,.20f),strokeWidth=1.9.dp.toPx(),cap=StrokeCap.Round)
                }
                "susu" -> {
                    val carton = Path().apply {
                        moveTo(w*.24f,h*.12f); lineTo(w*.66f,h*.12f); lineTo(w*.78f,h*.35f); lineTo(w*.78f,h*.9f); lineTo(w*.22f,h*.9f); lineTo(w*.22f,h*.35f); close()
                        moveTo(w*.22f,h*.35f); lineTo(w*.78f,h*.35f)
                    }
                    drawPath(carton,tint,style=stroke)
                    drawRoundRect(tint.copy(alpha=.25f),point(.30f,.51f),Size(w*.40f,h*.23f),CornerRadius(w*.05f))
                }
                "jus" -> {
                    val glass = Path().apply {
                        moveTo(w*.19f,h*.26f); lineTo(w*.81f,h*.26f); lineTo(w*.70f,h*.90f); lineTo(w*.30f,h*.90f); close()
                        moveTo(w*.54f,h*.26f); lineTo(w*.63f,h*.06f); lineTo(w*.84f,h*.06f)
                    }
                    drawPath(glass,tint,style=stroke)
                    drawLine(tint,point(.29f,.56f),point(.72f,.56f),strokeWidth=1.9.dp.toPx())
                }
                "air putih", "air", "water" -> {
                    val drop = Path().apply {
                        moveTo(w*.5f,h*.06f); cubicTo(w*.36f,h*.28f,w*.14f,h*.49f,w*.14f,h*.65f)
                        cubicTo(w*.14f,h*1.04f,w*.86f,h*1.04f,w*.86f,h*.65f)
                        cubicTo(w*.86f,h*.49f,w*.64f,h*.28f,w*.5f,h*.06f); close()
                    }
                    drawPath(drop,tint.copy(alpha=.20f)); drawPath(drop,tint,style=stroke)
                    drawCircle(tint,w*.065f,point(.36f,.66f))
                }
                else -> {
                    val glass = Path().apply { moveTo(w*.18f,h*.17f); lineTo(w*.82f,h*.17f); lineTo(w*.70f,h*.90f); lineTo(w*.30f,h*.90f); close() }
                    drawPath(glass,tint,style=stroke)
                    drawLine(tint,point(.25f,.51f),point(.75f,.51f),strokeWidth=1.9.dp.toPx())
                }
            }
        }
    }
}
