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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.IndianStateRegion
import com.dhanush.bharatvyaparpro.model.OwnedFactory
import com.dhanush.bharatvyaparpro.ui.theme.*
import kotlin.math.hypot

@Composable
fun InteractiveIndiaBusinessMap(
    unlockedStateIds: List<String>,
    ownedFactories: List<OwnedFactory>,
    selectedStateId: String,
    onSelectState: (IndianStateRegion) -> Unit,
    modifier: Modifier = Modifier
) {
    val states = GameCatalog.indianStates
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

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF09131F), Color(0xFF0E1D2D)))
            )
            .pointerInput(states) {
                detectTapGestures { tapOffset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val nearest = states.minByOrNull { st ->
                        val px = st.mapX * w
                        val py = st.mapY * h
                        hypot((tapOffset.x - px).toDouble(), (tapOffset.y - py).toDouble())
                    }
                    if (nearest != null) {
                        onSelectState(nearest)
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height

        // Stylized India silhouette polygon
        val indiaPath = Path().apply {
            moveTo(w * 0.36f, h * 0.08f) // J&K North
            lineTo(w * 0.45f, h * 0.14f) // Himachal/Uttarakhand
            lineTo(w * 0.56f, h * 0.28f) // UP / Bihar
            lineTo(w * 0.72f, h * 0.34f) // Bengal / NE entry
            lineTo(w * 0.84f, h * 0.32f) // Northeast
            lineTo(w * 0.75f, h * 0.46f) // Kolkata Coast
            lineTo(w * 0.62f, h * 0.56f) // Odisha
            lineTo(w * 0.52f, h * 0.74f) // Andhra/TN Coast
            lineTo(w * 0.41f, h * 0.93f) // Kanyakumari Tip
            lineTo(w * 0.32f, h * 0.82f) // Kerala Coast
            lineTo(w * 0.25f, h * 0.62f) // Goa/Konkan
            lineTo(w * 0.22f, h * 0.50f) // Mumbai
            lineTo(w * 0.14f, h * 0.44f) // Gujarat Kutch
            lineTo(w * 0.22f, h * 0.32f) // Rajasthan
            lineTo(w * 0.30f, h * 0.18f) // Punjab
            close()
        }

        drawPath(
            path = indiaPath,
            brush = Brush.verticalGradient(listOf(Color(0xFF13263B), Color(0xFF0E1D2E)))
        )
        drawPath(
            path = indiaPath,
            color = SkyInfo.copy(alpha = 0.42f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val hqState = states.firstOrNull { it.id == "st_karnataka" } ?: states.first()
        val hqPt = Offset(hqState.mapX * w, hqState.mapY * h)

        // Draw corridors from Karnataka HQ to every state
        states.forEach { st ->
            if (st.id == hqState.id) return@forEach
            val target = Offset(st.mapX * w, st.mapY * h)
            val unlocked = st.id in unlockedStateIds
            drawLine(
                color = if (unlocked) EmeraldBright.copy(alpha = 0.70f) else BorderSlate.copy(alpha = 0.45f),
                start = hqPt,
                end = target,
                strokeWidth = if (unlocked) 2.dp.toPx() else 1.dp.toPx()
            )
            if (unlocked) {
                val px = hqPt.x + (target.x - hqPt.x) * routePulse
                val py = hqPt.y + (target.y - hqPt.y) * routePulse
                drawCircle(color = GoldChampagne, radius = 2.8.dp.toPx(), center = Offset(px, py))
            }
        }

        // Draw interactive state hubs
        states.forEach { st ->
            val pt = Offset(st.mapX * w, st.mapY * h)
            val unlocked = st.id in unlockedStateIds
            val selected = st.id == selectedStateId
            val hasFactory = ownedFactories.any { it.stateId == st.id }

            if (selected) {
                drawCircle(
                    color = GoldAccent.copy(alpha = 0.28f),
                    radius = 15.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = GoldAccent,
                    radius = 10.dp.toPx(),
                    center = pt,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }

            if (hasFactory) {
                drawCircle(
                    color = PurpleRoyal.copy(alpha = 0.85f),
                    radius = 8.dp.toPx(),
                    center = pt,
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }

            drawCircle(
                color = when {
                    st.id == "st_karnataka" -> GoldAccent
                    unlocked -> EmeraldBright
                    else -> TextMuted.copy(alpha = 0.65f)
                },
                radius = if (selected) 6.dp.toPx() else 4.8.dp.toPx(),
                center = pt
            )
        }
    }
}
