package com.dhanush.bharatvyaparpro.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.IndianStateRegion
import com.dhanush.bharatvyaparpro.model.OwnedFactory
import com.dhanush.bharatvyaparpro.ui.theme.*
import kotlin.math.hypot

/**
 * Geographic normalized polygon outlines for India's 8 major business states
 * supporting true point-in-polygon hit-testing, state boundary rendering, and pinch-to-zoom/pan.
 */
private val statePolygonsNormalized: Map<String, List<Pair<Float, Float>>> = mapOf(
    "st_delhi_ncr" to listOf(0.35f to 0.23f, 0.43f to 0.23f, 0.44f to 0.31f, 0.35f to 0.31f),
    "st_gujarat" to listOf(0.13f to 0.39f, 0.24f to 0.38f, 0.26f to 0.49f, 0.17f to 0.51f, 0.13f to 0.45f),
    "st_maharashtra" to listOf(0.22f to 0.49f, 0.41f to 0.49f, 0.40f to 0.62f, 0.24f to 0.64f, 0.21f to 0.56f),
    "st_telangana" to listOf(0.39f to 0.57f, 0.50f to 0.57f, 0.50f to 0.68f, 0.39f to 0.68f),
    "st_karnataka" to listOf(0.26f to 0.64f, 0.40f to 0.65f, 0.41f to 0.78f, 0.32f to 0.80f, 0.27f to 0.73f),
    "st_kerala" to listOf(0.30f to 0.79f, 0.37f to 0.80f, 0.40f to 0.91f, 0.34f to 0.90f),
    "st_tamil_nadu" to listOf(0.39f to 0.75f, 0.51f to 0.75f, 0.46f to 0.92f, 0.39f to 0.88f),
    "st_west_bengal" to listOf(0.62f to 0.39f, 0.73f to 0.38f, 0.73f to 0.54f, 0.62f to 0.54f)
)

private fun isPointInPolygon(px: Float, py: Float, poly: List<Pair<Float, Float>>): Boolean {
    var inside = false
    var j = poly.lastIndex
    for (i in poly.indices) {
        val xi = poly[i].first
        val yi = poly[i].second
        val xj = poly[j].first
        val yj = poly[j].second
        val intersect = ((yi > py) != (yj > py)) &&
            (px < (xj - xi) * (py - yi) / ((yj - yi).takeIf { it != 0f } ?: 0.0001f) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

@Composable
fun InteractiveIndiaBusinessMap(
    unlockedStateIds: List<String>,
    ownedFactories: List<OwnedFactory>,
    selectedStateId: String,
    onSelectState: (IndianStateRegion) -> Unit,
    modifier: Modifier = Modifier
) {
    val states = GameCatalog.indianStates
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    val infinite = rememberInfiniteTransition(label = "india_map_pulse")
    val routePulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "india_cargo"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF08121E), Color(0xFF0D1C2C))))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, panChange, zoomChange, _ ->
                        val nextZoom = (zoom * zoomChange).coerceIn(1f, 2.4f)
                        zoom = nextZoom
                        pan = if (nextZoom <= 1.02f) {
                            Offset.Zero
                        } else {
                            Offset(
                                (pan.x + panChange.x).coerceIn(-160f, 160f),
                                (pan.y + panChange.y).coerceIn(-140f, 140f)
                            )
                        }
                    }
                }
                .pointerInput(states, zoom, pan) {
                    detectTapGestures { tapOffset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        // Convert screen tap back into normalized map coordinates accounting for zoom & pan
                        val mapX = ((tapOffset.x - pan.x - (w * (1f - zoom) / 2f)) / (w * zoom)).coerceIn(0f, 1f)
                        val mapY = ((tapOffset.y - pan.y - (h * (1f - zoom) / 2f)) / (h * zoom)).coerceIn(0f, 1f)

                        // 1. Exact polygon hit-testing first
                        val polyHit = states.firstOrNull { st ->
                            val poly = statePolygonsNormalized[st.id]
                            poly != null && isPointInPolygon(mapX, mapY, poly)
                        }
                        if (polyHit != null) {
                            onSelectState(polyHit)
                            return@detectTapGestures
                        }

                        // 2. Bounded proximity radius fallback (strictly rejects distant ocean taps!)
                        val nearHit = states.minByOrNull { st ->
                            hypot((mapX - st.mapX).toDouble(), (mapY - st.mapY).toDouble())
                        }
                        if (nearHit != null && hypot((mapX - nearHit.mapX).toDouble(), (mapY - nearHit.mapY).toDouble()) <= 0.085) {
                            onSelectState(nearHit)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            withTransform({
                translate(left = pan.x + (w * (1f - zoom) / 2f), top = pan.y + (h * (1f - zoom) / 2f))
                scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
            }) {
                // Full India geographic landmass silhouette
                val indiaPath = Path().apply {
                    moveTo(w * 0.35f, h * 0.06f)
                    lineTo(w * 0.45f, h * 0.13f)
                    lineTo(w * 0.57f, h * 0.27f)
                    lineTo(w * 0.72f, h * 0.33f)
                    lineTo(w * 0.85f, h * 0.31f)
                    lineTo(w * 0.76f, h * 0.46f)
                    lineTo(w * 0.62f, h * 0.56f)
                    lineTo(w * 0.52f, h * 0.74f)
                    lineTo(w * 0.42f, h * 0.94f)
                    lineTo(w * 0.32f, h * 0.84f)
                    lineTo(w * 0.24f, h * 0.63f)
                    lineTo(w * 0.21f, h * 0.50f)
                    lineTo(w * 0.12f, h * 0.44f)
                    lineTo(w * 0.21f, h * 0.31f)
                    lineTo(w * 0.29f, h * 0.17f)
                    close()
                }
                drawPath(path = indiaPath, brush = Brush.verticalGradient(listOf(Color(0xFF102235), Color(0xFF0C1A29))))
                drawPath(path = indiaPath, color = SkyInfo.copy(alpha = 0.38f), style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

                // Draw distinct state boundary polygons
                states.forEach { st ->
                    val poly = statePolygonsNormalized[st.id] ?: return@forEach
                    val unlocked = st.id in unlockedStateIds
                    val selected = st.id == selectedStateId
                    val p = Path().apply {
                        poly.forEachIndexed { idx, (nx, ny) ->
                            if (idx == 0) moveTo(nx * w, ny * h) else lineTo(nx * w, ny * h)
                        }
                        close()
                    }
                    val fillColor = when {
                        selected -> GoldAccent.copy(alpha = 0.32f)
                        st.id == "st_karnataka" -> GoldAccent.copy(alpha = 0.20f)
                        unlocked -> EmeraldPrimary.copy(alpha = 0.24f)
                        else -> Color(0xFF1A2F45).copy(alpha = 0.45f)
                    }
                    val strokeColor = when {
                        selected -> GoldAccent
                        unlocked -> EmeraldBright.copy(alpha = 0.75f)
                        else -> BorderSlate
                    }
                    drawPath(path = p, color = fillColor)
                    drawPath(path = p, color = strokeColor, style = Stroke(width = if (selected) 1.8.dp.toPx() else 1.dp.toPx()))
                }

                // Draw animated trade corridors from Karnataka HQ
                val hqState = states.firstOrNull { it.id == "st_karnataka" } ?: states.first()
                val hqPt = Offset(hqState.mapX * w, hqState.mapY * h)
                states.forEach { st ->
                    if (st.id == hqState.id) return@forEach
                    val target = Offset(st.mapX * w, st.mapY * h)
                    val unlocked = st.id in unlockedStateIds
                    if (unlocked) {
                        drawLine(
                            color = EmeraldBright.copy(alpha = 0.65f),
                            start = hqPt,
                            end = target,
                            strokeWidth = 1.6.dp.toPx()
                        )
                        val px = hqPt.x + (target.x - hqPt.x) * routePulse
                        val py = hqPt.y + (target.y - hqPt.y) * routePulse
                        drawCircle(color = GoldChampagne, radius = 2.5.dp.toPx(), center = Offset(px, py))
                    }
                }

                // Draw state markers & factory rings
                states.forEach { st ->
                    val pt = Offset(st.mapX * w, st.mapY * h)
                    val unlocked = st.id in unlockedStateIds
                    val selected = st.id == selectedStateId
                    val hasFactory = ownedFactories.any { it.stateId == st.id }

                    if (hasFactory) {
                        drawCircle(color = PurpleRoyal, radius = 7.5.dp.toPx(), center = pt, style = Stroke(width = 1.6.dp.toPx()))
                    }
                    drawCircle(
                        color = when {
                            selected -> GoldChampagne
                            st.id == "st_karnataka" -> GoldAccent
                            unlocked -> EmeraldBright
                            else -> TextMuted.copy(alpha = 0.75f)
                        },
                        radius = if (selected) 5.2.dp.toPx() else 4.dp.toPx(),
                        center = pt
                    )
                }
            }
        }

        // Compact zoom status badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            shape = RoundedCornerShape(6.dp),
            color = BgDark.copy(alpha = 0.75f)
        ) {
            Text(
                text = if (zoom > 1.05f) "Zoom ${String.format(java.util.Locale.US, "%.1fx", zoom)} • Pinch/Drag" else "Tap State • Pinch to Zoom",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = SkyInfo,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}
