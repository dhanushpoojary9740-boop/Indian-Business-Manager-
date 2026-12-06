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
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 90FPS GPU-accelerated tactile spring press modifier.
 * Uses graphicsLayer (RenderThread) so pressing cards/tiles never triggers layout recomposition.
 */
fun Modifier.bouncyPressScale(pressedScale: Float = 0.965f): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
}

/**
 * 90FPS metallic gold specular light sweep across premium cards (World #1, IPO, Milestones).
 */
fun Modifier.goldShimmerSweep(
    enabled: Boolean = true,
    shimmerColor: Color = GoldChampagne
): Modifier = composed {
    if (!enabled) return@composed this
    val infinite = rememberInfiniteTransition(label = "gold_shimmer")
    val sweep by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val bandW = w * 0.35f
        val startX = w * sweep
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    shimmerColor.copy(alpha = 0.11f),
                    Color.Transparent
                ),
                start = Offset(startX - bandW, 0f),
                end = Offset(startX + bandW, h)
            )
        )
    }
}

/**
 * 90FPS Physics-Based Confetti & Gold Particle Celebration Overlay.
 * Fires smoothly on Achievement Unlocks, IPO Listing, or big cash windfalls (+₹50K+).
 */
private data class BurstParticle(
    val x0: Float,
    val y0: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val spinSpeed: Float
)

@Composable
fun CelebrationParticleOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    var activeBurst by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    val particles = remember(triggerKey) {
        if (triggerKey <= 0) emptyList()
        else {
            val palette = listOf(GoldAccent, GoldChampagne, EmeraldBright, SkyInfo, PurpleRoyal)
            val rng = Random(triggerKey * 9973)
            List(38) {
                val angle = rng.nextDouble(-PI * 0.92, -PI * 0.08)
                val speed = rng.nextDouble(280.0, 820.0)
                BurstParticle(
                    x0 = rng.nextFloat() * 0.6f + 0.2f,
                    y0 = 0.26f,
                    vx = (cos(angle) * speed).toFloat(),
                    vy = (sin(angle) * speed).toFloat(),
                    radius = rng.nextFloat() * 4.5f + 3f,
                    color = palette[it % palette.size],
                    spinSpeed = rng.nextFloat() * 8f - 4f
                )
            }
        }
    }

    LaunchedEffect(triggerKey) {
        if (triggerKey <= 0) return@LaunchedEffect
        activeBurst = true
        elapsedSec = 0f
        var startNanos = 0L
        while (elapsedSec < 1.65f) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                elapsedSec = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
        activeBurst = false
    }

    if (!activeBurst || particles.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = elapsedSec
        val alpha = (1f - (t / 1.65f)).coerceIn(0f, 1f)
        val gravity = 980f
        particles.forEach { p ->
            val px = size.width * p.x0 + p.vx * t
            val py = size.height * p.y0 + p.vy * t + 0.5f * gravity * t * t
            if (px in -20f..(size.width + 20f) && py in -20f..(size.height + 20f)) {
                val shimmerScale = (0.65f + 0.35f * sin(t * 14f + p.spinSpeed))
                drawCircle(
                    color = p.color.copy(alpha = alpha * 0.92f),
                    radius = (p.radius * shimmerScale).dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }
    }
}

/**
 * 90FPS Live 3D-Projection Rotating Global Empire Wireframe Globe.
 * Renders smoothly on GPU Canvas with orbiting trade packets and glowing hub beacons.
 */
@Composable
fun WorldEmpireLiveGlobe(
    unlockedZonesCount: Int,
    worldRank: Int,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "world_globe_90fps")
    val spinRad by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "globe_spin"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "globe_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF08121E), Color(0xFF0E1D2F), Color(0xFF08121E)))
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.25f
            val cy = size.height * 0.50f
            val r = (size.height * 0.39f)

            // Outer atmosphere glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SkyInfo.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.45f
                ),
                radius = r * 1.45f,
                center = Offset(cx, cy)
            )

            // Main sphere rim
            drawCircle(
                color = Color(0xFF0D2036),
                radius = r,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = SkyInfo.copy(alpha = 0.65f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // Latitude rings
            for (lat in listOf(-0.48f, 0f, 0.48f)) {
                val ly = cy + r * lat
                val halfW = r * kotlin.math.sqrt((1f - lat * lat).coerceAtLeast(0.01f))
                drawOval(
                    color = SkyInfo.copy(alpha = 0.25f),
                    topLeft = Offset(cx - halfW, ly - r * 0.14f),
                    size = Size(halfW * 2f, r * 0.28f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Rotating 3D longitude meridians
            for (m in 0 until 6) {
                val angle = spinRad + (m * PI.toFloat() / 6f)
                val rx = kotlin.math.abs(cos(angle)) * r
                drawOval(
                    color = EmeraldBright.copy(alpha = 0.24f),
                    topLeft = Offset(cx - rx, cy - r),
                    size = Size((rx * 2f).coerceAtLeast(2f), r * 2f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Orbiting global trade nodes
            val hubCount = (unlockedZonesCount + 1).coerceIn(1, 5)
            for (i in 0 until hubCount) {
                val a = spinRad * 1.3f + (i * 2f * PI.toFloat() / hubCount)
                val ox = cx + cos(a) * (r * 0.78f)
                val oy = cy + sin(a) * (r * 0.46f)
                val isFront = sin(a) >= -0.25f
                if (isFront) {
                    val col = if (i == 0) GoldAccent else EmeraldBright
                    drawCircle(
                        color = col.copy(alpha = 0.30f * pulse),
                        radius = 7.dp.toPx(),
                        center = Offset(ox, oy)
                    )
                    drawCircle(
                        color = col,
                        radius = 3.2.dp.toPx(),
                        center = Offset(ox, oy)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(0.95f))
            Column(modifier = Modifier.weight(1.25f)) {
                Text(
                    text = "LIVE GLOBAL NETWORK",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyInfo
                )
                Text(
                    text = "World Rank #$worldRank",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (worldRank == 1) EmeraldBright else GoldChampagne
                )
                Text(
                    text = "${unlockedZonesCount + 1} Active Trade Corridors • 90FPS Live Telemetry",
                    fontSize = 10.5.sp,
                    color = TextMuted
                )
            }
        }
    }
}

/**
 * 90FPS Spring-Animated Semicircular Executive Momentum / Working Capital Gauge.
 */
@Composable
fun ExecutiveMomentumGauge(
    score: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    val targetFrac = (score.coerceIn(0, 100) / 100f)
    val animatedFrac by animateFloatAsState(
        targetValue = targetFrac,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "momentum_gauge_sweep"
    )
    val gaugeColor = when {
        score >= 75 -> EmeraldBright
        score >= 50 -> GoldAccent
        else -> RedLoss
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(68.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 8.dp.toPx()
                val arcSize = Size(size.width - strokeW, (size.width - strokeW))
                val topLeft = Offset(strokeW / 2f, strokeW / 2f)

                drawArc(
                    color = BorderSlate,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.horizontalGradient(listOf(RedLoss, GoldAccent, EmeraldBright)),
                    startAngle = 180f,
                    sweepAngle = 180f * animatedFrac,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                // Glowing tip dot at end of arc
                val angleRad = PI * (1.0 - animatedFrac)
                val radius = arcSize.width / 2f
                val cx = size.width / 2f
                val cy = topLeft.y + radius
                val tipX = cx + (cos(angleRad) * radius).toFloat()
                val tipY = cy - (sin(angleRad) * radius).toFloat()
                drawCircle(color = gaugeColor.copy(alpha = 0.35f), radius = 9.dp.toPx(), center = Offset(tipX, tipY))
                drawCircle(color = gaugeColor, radius = 4.dp.toPx(), center = Offset(tipX, tipY))
            }
            Text(
                text = "$score%",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = gaugeColor
            )
        }
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
    }
}
