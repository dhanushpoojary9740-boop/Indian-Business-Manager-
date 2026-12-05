package com.dhanush.bharatvyaparpro.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin

@Composable
fun LiveAmbientBackdrop(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "ambient_backdrop")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_drift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val emeraldCenter = Offset(
            x = w * (0.22f + 0.08f * cos(drift)),
            y = h * (0.12f + 0.05f * sin(drift))
        )
        val goldCenter = Offset(
            x = w * (0.82f + 0.07f * sin(drift)),
            y = h * (0.24f + 0.06f * cos(drift))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(EmeraldPrimary.copy(alpha = 0.12f), Color.Transparent),
                center = emeraldCenter,
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = emeraldCenter
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldAccent.copy(alpha = 0.09f), Color.Transparent),
                center = goldCenter,
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = goldCenter
        )
    }
}

@Composable
fun AnimatedCurrencyText(
    targetValue: Long,
    color: Color,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier
) {
    var displayedValue by remember { mutableLongStateOf(targetValue) }

    LaunchedEffect(targetValue) {
        val start = displayedValue
        val diff = targetValue - start
        if (diff == 0L) return@LaunchedEffect
        val steps = 16
        for (i in 1..steps) {
            val t = i.toFloat() / steps.toFloat()
            // FastOutSlowIn cubic ease
            val eased = 1f - (1f - t) * (1f - t) * (1f - t)
            displayedValue = start + (diff * eased).roundToLong()
            delay(18L)
        }
        displayedValue = targetValue
    }

    Text(
        text = BusinessEngine.formatINR(displayedValue),
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun LiveGameClockBadge(
    dayNumber: Long,
    timeOfDayText: String,
    countdownText: String,
    dayProgress: Float,
    isNight: Boolean,
    isRunning: Boolean,
    onToggleClock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "live_clock_pulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beacon_alpha"
    )
    val animatedSweep by animateFloatAsState(
        targetValue = (dayProgress.coerceIn(0f, 1f)) * 360f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "clock_arc_sweep"
    )

    val phaseColor = if (isNight) SkyInfo else GoldAccent

    Surface(
        modifier = modifier.clickable { onToggleClock() },
        shape = RoundedCornerShape(12.dp),
        color = BgCardElevated,
        border = BorderStroke(1.dp, if (isRunning) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 3.2.dp.toPx()
                    drawArc(
                        color = BorderSlate,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(EmeraldPrimary, phaseColor, EmeraldBright)),
                        startAngle = -90f,
                        sweepAngle = animatedSweep.coerceAtLeast(8f),
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) EmeraldBright.copy(alpha = pulseAlpha) else GoldAccent)
                )
            }

            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "DAY $dayNumber • $timeOfDayText",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isRunning) EmeraldPrimary.copy(alpha = 0.18f) else GoldAccent.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = if (isRunning) "LIVE 2H=1D" else "PAUSED",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isRunning) EmeraldBright else GoldAccent,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = if (isRunning) "Next day in $countdownText (tap to pause)" else "Tap to resume live clock",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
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
            .height(34.dp)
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

        // Glowing live terminal dot at right edge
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
fun AnimatedMetricBar(
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "metric_bar_progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(50))
            .background(BgDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(barColor.copy(alpha = 0.75f), barColor)
                    )
                )
        )
    }
}

@Composable
fun FloatingCashDeltaBadge(
    delta: Long,
    sequence: Int,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(sequence) {
        if (sequence > 0 && delta != 0L) {
            visible = true
            delay(2200L)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 2 },
        exit = fadeOut(tween(420)) + slideOutVertically(tween(420)) { -it / 2 },
        modifier = modifier
    ) {
        val isPositive = delta >= 0L
        val badgeColor = if (isPositive) EmeraldBright else RedLoss
        val prefix = if (isPositive) "+" else ""
        Surface(
            shape = RoundedCornerShape(50),
            color = badgeColor.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.65f))
        ) {
            Text(
                text = "$prefix${BusinessEngine.formatINR(delta)}",
                color = badgeColor,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }
}
