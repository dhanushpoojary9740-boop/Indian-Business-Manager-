package com.dhanush.bharatvyaparpro.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.dhanush.bharatvyaparpro.ui.theme.*
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiveProfitLossSparkBars(
    dailyProfits: List<Long>,
    modifier: Modifier = Modifier
) {
    val recent = if (dailyProfits.isEmpty()) listOf(1_200L, 1_450L, 1_380L, 1_620L) else dailyProfits.takeLast(14)
    val maxAbs = recent.maxOf { abs(it) }.coerceAtLeast(1L).toFloat()
    val riseAnim by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "bars_rise"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
    ) {
        val w = size.width
        val h = size.height
        val count = recent.size
        val slotW = w / count.coerceAtLeast(1)
        val barW = (slotW * 0.60f).coerceIn(6.dp.toPx(), 20.dp.toPx())

        recent.forEachIndexed { idx, value ->
            val ratio = (abs(value).toFloat() / maxAbs).coerceIn(0.14f, 1f) * riseAnim
            val barH = (h - 10.dp.toPx()) * ratio
            val x = idx * slotW + (slotW - barW) / 2f
            val y = h - barH - 4.dp.toPx()
            val color = if (value >= 0L) EmeraldBright else RedLoss

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(color, color.copy(alpha = 0.40f)),
                    startY = y,
                    endY = h
                ),
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
    }
}

@Composable
fun LiveCashflowPulseGraph(
    isProfitable: Boolean,
    capacityPct: Int,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "cashflow_wave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val glowRadius by infinite.animateFloat(
        initialValue = 4f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tip_glow"
    )

    val lineColor = if (isProfitable) EmeraldBright else RedLoss
    val amplitudeScale = (0.35f + (capacityPct.coerceIn(10, 100) / 100f) * 0.65f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        val w = size.width
        val h = size.height
        val midY = h * 0.55f
        val path = Path()
        val fillPath = Path()

        val steps = 48
        for (i in 0..steps) {
            val progress = i.toFloat() / steps.toFloat()
            val x = w * progress
            val wave1 = sin(progress * 4.5f * PI.toFloat() - phase)
            val wave2 = cos(progress * 9.0f * PI.toFloat() - phase * 1.4f) * 0.35f
            val trend = if (isProfitable) -progress * h * 0.22f else progress * h * 0.16f
            val y = (midY + (wave1 + wave2) * (h * 0.24f * amplitudeScale) + trend)
                .coerceIn(4f, h - 4f)

            if (i == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (i == steps) {
                fillPath.lineTo(w, h)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val endWave = sin(4.5f * PI.toFloat() - phase) + cos(9.0f * PI.toFloat() - phase * 1.4f) * 0.35f
        val endTrend = if (isProfitable) -h * 0.22f else h * 0.16f
        val endY = (midY + endWave * (h * 0.24f * amplitudeScale) + endTrend).coerceIn(4f, h - 4f)

        drawCircle(
            color = lineColor.copy(alpha = 0.32f),
            radius = glowRadius.dp.toPx(),
            center = Offset(w - 3.dp.toPx(), endY)
        )
        drawCircle(
            color = lineColor,
            radius = 3.2.dp.toPx(),
            center = Offset(w - 3.dp.toPx(), endY)
        )
    }
}

@Composable
fun LivePerformanceChart(
    history: List<Long>,
    modifier: Modifier = Modifier
) {
    val points = if (history.size >= 2) history else listOf(history.firstOrNull() ?: 15_000L, history.firstOrNull() ?: 15_000L)
    val revealProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "chart_reveal"
    )
    val infinite = rememberInfiniteTransition(label = "chart_dot_pulse")
    val pulseR by infinite.animateFloat(
        initialValue = 5.5f,
        targetValue = 10.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chart_tip"
    )
    val isGrowing = points.last() >= points.first()
    val strokeColor = if (isGrowing) EmeraldBright else GoldAccent

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
    ) {
        val w = size.width
        val h = size.height
        val pad = 10.dp.toPx()
        val plotW = w - pad * 2f
        val plotH = h - pad * 2f

        for (g in 0..2) {
            val gy = pad + (plotH * g / 2f)
            drawLine(
                color = BorderSlate.copy(alpha = 0.50f),
                start = Offset(pad, gy),
                end = Offset(w - pad, gy),
                strokeWidth = 1.dp.toPx()
            )
        }

        val minVal = points.min()
        val maxVal = points.max()
        val span = (maxVal - minVal).coerceAtLeast(1L).toFloat()

        val linePath = Path()
        val fillPath = Path()
        val coords = mutableListOf<Offset>()

        points.forEachIndexed { idx, value ->
            val xFrac = idx.toFloat() / (points.size - 1).toFloat()
            val yFrac = ((value - minVal).toFloat() / span) * revealProgress
            val x = pad + xFrac * plotW
            val y = (pad + plotH * (1f - yFrac)).coerceIn(pad, h - pad)
            coords.add(Offset(x, y))

            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h - pad)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (idx == points.lastIndex) {
                fillPath.lineTo(x, h - pad)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(strokeColor.copy(alpha = 0.24f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = strokeColor,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        coords.lastOrNull()?.let { lastPt ->
            drawCircle(
                color = strokeColor.copy(alpha = 0.28f),
                radius = pulseR.dp.toPx(),
                center = lastPt
            )
            drawCircle(
                color = strokeColor,
                radius = 3.6.dp.toPx(),
                center = lastPt
            )
        }
    }
}

@Composable
fun InteractiveStockSparkline(
    prices: List<Double>,
    modifier: Modifier = Modifier
) {
    val pts = if (prices.size >= 2) prices else listOf(prices.firstOrNull() ?: 100.0, prices.firstOrNull() ?: 100.0)
    val isUp = pts.last() >= pts.first()
    val strokeColor = if (isUp) EmeraldBright else RedLoss

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        val w = size.width
        val h = size.height
        val pad = 4.dp.toPx()
        val plotW = w - pad * 2f
        val plotH = h - pad * 2f
        val minP = pts.min()
        val maxP = pts.max()
        val span = (maxP - minP).coerceAtLeast(0.5)

        val linePath = Path()
        val fillPath = Path()
        var lastOffset = Offset(pad, h / 2f)
        pts.forEachIndexed { idx, p ->
            val x = pad + (idx.toFloat() / (pts.size - 1).toFloat()) * plotW
            val y = (pad + plotH * (1f - ((p - minP) / span).toFloat())).coerceIn(pad, h - pad)
            lastOffset = Offset(x, y)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h - pad)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (idx == pts.lastIndex) {
                fillPath.lineTo(x, h - pad)
                fillPath.close()
            }
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(strokeColor.copy(alpha = 0.22f), Color.Transparent))
        )
        drawPath(
            path = linePath,
            color = strokeColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(color = strokeColor.copy(alpha = 0.30f), radius = 5.5.dp.toPx(), center = lastOffset)
        drawCircle(color = strokeColor, radius = 2.6.dp.toPx(), center = lastOffset)
    }
}
