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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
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
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.IpoState
import com.dhanush.bharatvyaparpro.model.VyaparAchievement
import com.dhanush.bharatvyaparpro.model.WeeklyPnL
import com.dhanush.bharatvyaparpro.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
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
fun LiveCibilGaugeBar(
    cibilScore: Int,
    interestRate: Double,
    modifier: Modifier = Modifier
) {
    val normalized = ((cibilScore - 300).coerceIn(0, 600).toFloat() / 600f)
    val animatedProgress by animateFloatAsState(
        targetValue = normalized,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "cibil_gauge"
    )
    val scoreColor = when {
        cibilScore >= 780 -> EmeraldBright
        cibilScore >= 700 -> SkyInfo
        cibilScore >= 630 -> GoldAccent
        else -> RedLoss
    }
    val ratePct = String.format(Locale.US, "%.2f%%", interestRate * 100.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Business CIBIL Score: ${BusinessEngine.getCibilTierLabel(cibilScore)}",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = scoreColor
            )
            Text(
                text = "Rate: $ratePct / yr",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = GoldChampagne
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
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
                            colors = listOf(RedLoss, GoldAccent, EmeraldBright)
                        )
                    )
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("300 (Poor)", fontSize = 9.5.sp, color = TextMuted)
            Text("650 (Fair)", fontSize = 9.5.sp, color = TextMuted)
            Text("900 (Prime)", fontSize = 9.5.sp, color = TextMuted)
        }
    }
}

@Composable
fun UnitEconomicsBreakdownBar(
    pnl: WeeklyPnL,
    modifier: Modifier = Modifier
) {
    val sales = pnl.grossSales.coerceAtLeast(1L).toFloat()
    val materialFrac = ((pnl.cogs + pnl.spoilage).toFloat() / sales).coerceIn(0.05f, 0.85f)
    val taxFrac = ((pnl.netGstPayable + pnl.incomeTaxProvision).toFloat() / sales).coerceIn(0.02f, 0.40f)
    val profitFrac = (pnl.netProfit.coerceAtLeast(0L).toFloat() / sales).coerceIn(0f, 0.80f)
    val opexFrac = (1f - materialFrac - taxFrac - profitFrac).coerceAtLeast(0.05f)

    val matPct = (materialFrac * 100f).roundToInt()
    val opexPct = (opexFrac * 100f).roundToInt()
    val taxPct = (taxFrac * 100f).roundToInt()
    val patPct = max(0, 100 - matPct - opexPct - taxPct)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Where Every ₹100 of Customer Sales Goes",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(50))
                .background(BgDark)
        ) {
            Box(modifier = Modifier.weight(materialFrac).fillMaxHeight().background(GoldAccent))
            Box(modifier = Modifier.weight(opexFrac).fillMaxHeight().background(SkyInfo))
            Box(modifier = Modifier.weight(taxFrac).fillMaxHeight().background(PurpleRoyal))
            if (profitFrac > 0.01f) {
                Box(modifier = Modifier.weight(profitFrac).fillMaxHeight().background(EmeraldBright))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Materials $matPct%", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = GoldAccent)
            Text("Shop & Staff $opexPct%", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = SkyInfo)
            Text("GST/Tax $taxPct%", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = PurpleRoyal)
            Text("Net Profit $patPct%", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
        }
    }
}

@Composable
fun LiveCitySkylineBanner(
    cityName: String,
    activeBizName: String,
    branchCount: Int,
    dailyCustomers: Int,
    dayProgress: Float,
    isNight: Boolean,
    isFlashSaleActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "city_skyline")
    val trafficPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "traffic_flow"
    )
    val windowTwinkle by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "window_glow"
    )

    val skyColors = if (isNight) {
        listOf(Color(0xFF0A1324), Color(0xFF132238))
    } else {
        listOf(Color(0xFF102436), Color(0xFF1B3547))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = BgCard,
        border = BorderStroke(1.dp, if (isFlashSaleActive) GoldAccent.copy(alpha = 0.7f) else BorderSlate)
    ) {
        Box(modifier = Modifier.height(54.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                drawRect(brush = Brush.verticalGradient(skyColors))

                val celestialX = w * (0.12f + 0.76f * dayProgress.coerceIn(0f, 1f))
                val arcHeight = sin(dayProgress.coerceIn(0f, 1f) * PI.toFloat())
                val celestialY = h * (0.58f - 0.36f * arcHeight)
                val orbColor = if (isNight) Color(0xFFE2E8F0) else GoldAccent
                drawCircle(
                    color = orbColor.copy(alpha = 0.25f),
                    radius = 12.dp.toPx(),
                    center = Offset(celestialX, celestialY)
                )
                drawCircle(
                    color = orbColor,
                    radius = 5.5.dp.toPx(),
                    center = Offset(celestialX, celestialY)
                )

                val cloudX1 = ((w * 0.25f + w * trafficPhase * 0.6f) % (w + 40f)) - 20f
                drawRoundRect(
                    color = Color.White.copy(alpha = if (isNight) 0.06f else 0.14f),
                    topLeft = Offset(cloudX1, h * 0.18f),
                    size = Size(28.dp.toPx(), 7.dp.toPx()),
                    cornerRadius = CornerRadius(10f, 10f)
                )

                val buildingSpecs = listOf(
                    Triple(0.05f, 0.42f, 0.11f),
                    Triple(0.18f, 0.56f, 0.13f),
                    Triple(0.34f, 0.48f, 0.12f),
                    Triple(0.50f, 0.62f, 0.14f),
                    Triple(0.67f, 0.46f, 0.12f),
                    Triple(0.82f, 0.54f, 0.13f)
                )
                buildingSpecs.forEachIndexed { idx, (xFrac, heightFrac, widthFrac) ->
                    val bx = w * xFrac
                    val bw = w * widthFrac
                    val bh = h * heightFrac
                    val by = h - bh - 5.dp.toPx()
                    val isLitBranch = idx < branchCount.coerceIn(1, 6)

                    drawRoundRect(
                        color = if (isLitBranch) Color(0xFF1A2F42) else Color(0xFF0E1A26),
                        topLeft = Offset(bx, by),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(4f, 4f)
                    )

                    val winColor = if (isLitBranch) {
                        GoldAccent.copy(alpha = windowTwinkle)
                    } else {
                        SkyInfo.copy(alpha = if (isNight) 0.45f else 0.20f)
                    }
                    drawRect(
                        color = winColor,
                        topLeft = Offset(bx + bw * 0.22f, by + 5.dp.toPx()),
                        size = Size(bw * 0.22f, 4.dp.toPx())
                    )
                    drawRect(
                        color = winColor,
                        topLeft = Offset(bx + bw * 0.56f, by + 5.dp.toPx()),
                        size = Size(bw * 0.22f, 4.dp.toPx())
                    )
                }

                drawRect(
                    color = Color(0xFF090E14),
                    topLeft = Offset(0f, h - 5.dp.toPx()),
                    size = Size(w, 5.dp.toPx())
                )
                val dotCount = (dailyCustomers / 22).coerceIn(2, 6)
                for (d in 0 until dotCount) {
                    val offsetFrac = (trafficPhase + d.toFloat() / dotCount.toFloat()) % 1f
                    val dx = if (d % 2 == 0) w * offsetFrac else w * (1f - offsetFrac)
                    val dotColor = if (d % 2 == 0) EmeraldBright else GoldChampagne
                    drawCircle(
                        color = dotColor,
                        radius = 2.2.dp.toPx(),
                        center = Offset(dx, h - 2.5.dp.toPx())
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "$cityName • $activeBizName ($branchCount ${if (branchCount == 1) "Branch" else "Branches"})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isFlashSaleActive) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent
                    ) {
                        Text(
                            text = "FLASH OFFER +25%",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BgDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveCityNetworkRadar(
    hqCityName: String,
    unlockedCityIds: List<String>,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "trade_radar")
    val routePulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cargo_packet"
    )
    val beaconRadius by infinite.animateFloat(
        initialValue = 5f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hub_beacon"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF0A1219))
    ) {
        val w = size.width
        val h = size.height

        val hqOffset = Offset(w * 0.24f, h * 0.64f)
        for (r in 1..3) {
            drawCircle(
                color = EmeraldPrimary.copy(alpha = 0.14f),
                radius = (w * 0.22f * r),
                center = hqOffset,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        GameCatalog.expansionCities.forEach { city ->
            val target = Offset(w * (0.18f + city.mapX * 1.35f).coerceIn(0.15f, 0.92f), h * city.mapY.coerceIn(0.16f, 0.86f))
            val isUnlocked = city.id in unlockedCityIds

            drawLine(
                color = if (isUnlocked) GoldAccent.copy(alpha = 0.65f) else BorderSlate.copy(alpha = 0.5f),
                start = hqOffset,
                end = target,
                strokeWidth = if (isUnlocked) 2.dp.toPx() else 1.dp.toPx()
            )

            if (isUnlocked) {
                val packetX = hqOffset.x + (target.x - hqOffset.x) * routePulse
                val packetY = hqOffset.y + (target.y - hqOffset.y) * routePulse
                drawCircle(
                    color = GoldChampagne,
                    radius = 3.dp.toPx(),
                    center = Offset(packetX, packetY)
                )
            }

            drawCircle(
                color = if (isUnlocked) EmeraldBright.copy(alpha = 0.28f) else Color.Transparent,
                radius = beaconRadius.dp.toPx(),
                center = target
            )
            drawCircle(
                color = if (isUnlocked) EmeraldBright else TextMuted.copy(alpha = 0.55f),
                radius = if (isUnlocked) 4.5.dp.toPx() else 3.2.dp.toPx(),
                center = target
            )
        }

        drawCircle(
            color = GoldAccent.copy(alpha = 0.30f),
            radius = (beaconRadius + 2f).dp.toPx(),
            center = hqOffset
        )
        drawCircle(
            color = GoldAccent,
            radius = 5.5.dp.toPx(),
            center = hqOffset
        )
    }
}

@Composable
fun LiveProfitLossSparkBars(
    dailyProfits: List<Long>,
    modifier: Modifier = Modifier
) {
    val recent = if (dailyProfits.isEmpty()) listOf(1_200L, 1_450L, 1_380L, 1_620L) else dailyProfits.takeLast(14)
    val maxAbs = recent.maxOf { abs(it) }.coerceAtLeast(1L).toFloat()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        val w = size.width
        val h = size.height
        val count = recent.size
        val slotW = w / count.coerceAtLeast(1)
        val barW = (slotW * 0.62f).coerceIn(6.dp.toPx(), 22.dp.toPx())

        recent.forEachIndexed { idx, value ->
            val ratio = (abs(value).toFloat() / maxAbs).coerceIn(0.12f, 1f)
            val barH = (h - 10.dp.toPx()) * ratio
            val x = idx * slotW + (slotW - barW) / 2f
            val y = h - barH - 4.dp.toPx()
            val color = if (value >= 0L) EmeraldBright else RedLoss

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(color, color.copy(alpha = 0.45f)),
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
fun LiveGoalProgressCard(
    goalStatus: BusinessEngine.GoalStatus,
    onClaim: () -> Unit
) {
    val g = goalStatus.goal
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (goalStatus.isReadyToClaim) Color(0xFF10281E) else BgPanel,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (goalStatus.isReadyToClaim) EmeraldBright else BorderSlate
        )
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = if (goalStatus.isReadyToClaim) EmeraldBright else GoldAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "NEXT GOAL: ${g.title}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = goalStatus.progressLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (goalStatus.isReadyToClaim) EmeraldBright else GoldAccent
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = g.hint, fontSize = 11.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedMetricBar(
                progress = goalStatus.progress,
                barColor = if (goalStatus.isReadyToClaim) EmeraldBright else GoldAccent
            )
            if (goalStatus.isReadyToClaim) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onClaim,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = BgDark)
                ) {
                    Text(
                        text = "Claim Goal Reward (+${BusinessEngine.formatINR(g.cashReward)})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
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
fun LiveMarketTickerMarquee(
    ipoState: IpoState,
    treasuryPrices: Map<String, Double>,
    onClickTicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        while (true) {
            delay(28L)
            if (scrollState.maxValue > 0) {
                val next = scrollState.value + 1
                if (next >= scrollState.maxValue) {
                    scrollState.scrollTo(0)
                } else {
                    scrollState.scrollTo(next)
                }
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClickTicker() },
        shape = RoundedCornerShape(8.dp),
        color = BgCard.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(13.dp)
                )
                Text("LIVE STOCK MARKET:", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            }

            if (ipoState.isListed) {
                val diffPct = if (ipoState.previousSharePrice > 0.0) {
                    ((ipoState.sharePrice - ipoState.previousSharePrice) / ipoState.previousSharePrice) * 100.0
                } else 0.0
                val up = diffPct >= 0.0
                Text(
                    text = String.format(
                        Locale.US,
                        "%s %s (%s%.1f%%)",
                        ipoState.tickerSymbol,
                        BusinessEngine.formatPrice(ipoState.sharePrice),
                        if (up) "+" else "",
                        diffPct
                    ),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (up) EmeraldBright else RedLoss
                )
            } else {
                Text(
                    text = "${ipoState.tickerSymbol.ifEmpty { "YOUR.NS" }} (IPO Ready at ₹15L Net Worth)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SkyInfo
                )
            }

            GameCatalog.treasuryStocks.forEach { stock ->
                val cur = treasuryPrices[stock.symbol] ?: stock.basePrice
                val pct = ((cur - stock.basePrice) / stock.basePrice) * 100.0
                val up = pct >= 0.0
                Text(
                    text = String.format(
                        Locale.US,
                        "%s %s (%s%.1f%%)",
                        stock.symbol,
                        BusinessEngine.formatPrice(cur),
                        if (up) "+" else "",
                        pct
                    ),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (up) EmeraldBright else RedLoss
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
            .height(24.dp)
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
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "chart_reveal"
    )
    val isGrowing = points.last() >= points.first()
    val strokeColor = if (isGrowing) EmeraldBright else GoldAccent

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val w = size.width
        val h = size.height
        val pad = 10.dp.toPx()
        val plotW = w - pad * 2f
        val plotH = h - pad * 2f

        for (g in 0..2) {
            val gy = pad + (plotH * g / 2f)
            drawLine(
                color = BorderSlate.copy(alpha = 0.55f),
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
                colors = listOf(strokeColor.copy(alpha = 0.25f), Color.Transparent)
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
                radius = 7.dp.toPx(),
                center = lastPt
            )
            drawCircle(
                color = strokeColor,
                radius = 3.5.dp.toPx(),
                center = lastPt
            )
        }
    }
}

@Composable
fun AchievementUnlockCard(
    achievement: VyaparAchievement,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1D1A0F)),
        border = BorderStroke(1.6.dp, GoldChampagne)
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(GoldAccent.copy(alpha = 0.22f), Color(0xFF16130B))
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = GoldChampagne,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NEW MILESTONE UNLOCKED!",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldAccent
                    )
                    Text(
                        text = achievement.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = achievement.subtitle, fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Bonus Added: +${BusinessEngine.formatINR(achievement.cashReward)} • Reputation +${achievement.reputationReward}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldBright
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
            ) {
                Text("Awesome, Continue!", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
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
            .height(42.dp)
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
        pts.forEachIndexed { idx, p ->
            val x = pad + (idx.toFloat() / (pts.size - 1).toFloat()) * plotW
            val y = (pad + plotH * (1f - ((p - minP) / span).toFloat())).coerceIn(pad, h - pad)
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
    }
}
