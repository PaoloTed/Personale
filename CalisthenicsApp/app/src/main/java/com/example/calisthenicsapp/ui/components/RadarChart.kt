package com.example.calisthenicsapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calisthenicsapp.ui.theme.NeonLime
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalTextApi::class)
@Composable
fun RadarChart(
    data: Map<String, Float>,
    modifier: Modifier = Modifier,
    maxValue: Float = 1f
) {
    val textMeasurer = rememberTextMeasurer()
    val labels = data.keys.toList()
    val values = data.values.toList()
    val n = labels.size

    if (n < 3) return // Need at least 3 points for a polygon

    Box(modifier = modifier.padding(16.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = (size.minDimension / 2f) * 0.8f
            val center = Offset(size.width / 2f, size.height / 2f)
            val angleStep = (2 * Math.PI / n).toFloat()

            // Draw concentric background circles
            val numCircles = 5
            for (i in 1..numCircles) {
                val r = radius * (i.toFloat() / numCircles)
                drawCircle(
                    color = Color.White.copy(alpha = 0.2f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 1f)
                )
            }

            // Draw spokes and labels
            for (i in 0 until n) {
                val angle = i * angleStep - (Math.PI / 2).toFloat()
                val endX = center.x + radius * cos(angle)
                val endY = center.y + radius * sin(angle)

                drawLine(
                    color = Color.White.copy(alpha = 0.2f),
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 1f
                )

                // Draw Label
                val labelRadius = radius * 1.2f
                val labelX = center.x + labelRadius * cos(angle)
                val labelY = center.y + labelRadius * sin(angle)
                val textLayoutResult = textMeasurer.measure(
                    text = labels[i],
                    style = TextStyle(color = Color.White, fontSize = 12.sp)
                )
                drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(
                        labelX - textLayoutResult.size.width / 2f,
                        labelY - textLayoutResult.size.height / 2f
                    )
                )
            }

            // Draw Data Polygon
            val path = Path()
            for (i in 0 until n) {
                val angle = i * angleStep - (Math.PI / 2).toFloat()
                val value = (values[i] / maxValue).coerceIn(0f, 1f)
                val valRadius = radius * value
                val x = center.x + valRadius * cos(angle)
                val y = center.y + valRadius * sin(angle)

                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            path.close()

            drawPath(
                path = path,
                color = NeonLime.copy(alpha = 0.5f)
            )
            drawPath(
                path = path,
                color = NeonLime,
                style = Stroke(width = 3f)
            )
        }
    }
}
