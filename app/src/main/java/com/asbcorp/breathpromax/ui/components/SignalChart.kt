package com.asbcorp.breathpromax.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.asbcorp.breathpromax.data.model.BreathPoint

@Composable
fun SignalChart(
    points: List<BreathPoint>,
    modifier: Modifier = Modifier
) {
    var zoom by remember { mutableFloatStateOf(1f) }
    val bg = Brush.verticalGradient(listOf(Color(0xFF0A1324), Color(0xFF111F36)))

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(bg, RoundedCornerShape(22.dp))
            .pointerInput(points) {
                detectTransformGestures { _, _, zoomChange, _ ->
                    zoom = (zoom * zoomChange).coerceIn(1f, 4f)
                }
            }
    ) {
        if (points.size < 2) return@Canvas
        val visibleCount = (points.size / zoom).toInt().coerceAtLeast(20)
        val visible = points.takeLast(visibleCount)
        val maxY = visible.maxOf { it.smoothed }.coerceAtLeast(1f)
        val minY = visible.minOf { it.smoothed }
        val range = (maxY - minY).coerceAtLeast(1f)

        for (i in 0..4) {
            val y = size.height * i / 4f
            drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }

        val path = Path()
        visible.forEachIndexed { index, point ->
            val x = size.width * index / (visible.lastIndex.coerceAtLeast(1))
            val y = size.height - ((point.smoothed - minY) / range) * size.height
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, Color(0xFF5CE1E6), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
    }
}
