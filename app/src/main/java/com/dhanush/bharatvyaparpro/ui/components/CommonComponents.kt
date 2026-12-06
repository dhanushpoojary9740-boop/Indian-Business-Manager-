package com.dhanush.bharatvyaparpro.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.TimeJumpReport
import com.dhanush.bharatvyaparpro.ui.theme.*

/**
 * Clean, standard pill sub-tab selector so each topic has its own focused section.
 */
@Composable
fun PremiumSubTabBar(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BgPanel,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        val rowMod = if (tabs.size > 4) {
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(4.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(4.dp)
        }
        Row(
            modifier = rowMod,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                val pillBg by animateColorAsState(
                    targetValue = if (selected) EmeraldPrimary else Color.Transparent,
                    animationSpec = tween(220),
                    label = "subtab_bg"
                )
                val pillText by animateColorAsState(
                    targetValue = if (selected) BgDark else TextMuted,
                    animationSpec = tween(220),
                    label = "subtab_text"
                )
                Box(
                    modifier = (if (tabs.size <= 4) Modifier.weight(1f) else Modifier)
                        .bouncyPressScale(0.97f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(pillBg)
                        .clickable { onSelect(idx) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = pillText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    badge: String? = null,
    badgeColor: Color = EmeraldPrimary,
    subtitle: String? = null,
    accentBorder: Boolean = false,
    shimmer: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .goldShimmerSweep(enabled = shimmer),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BgPanel),
        border = BorderStroke(
            width = if (accentBorder) 1.2.dp else 1.dp,
            color = if (accentBorder) BorderGold else BorderSlate
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            BgCardElevated.copy(alpha = 0.35f),
                            BgPanel
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (badge != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.40f))
                    ) {
                        Text(
                            text = badge,
                            color = badgeColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextMuted,
                    lineHeight = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun SectionLabel(
    text: String,
    color: Color = SkyInfo,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        fontSize = 10.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.6.sp,
        color = color,
        modifier = modifier.padding(top = 4.dp, bottom = 4.dp)
    )
}

@Composable
fun LedgerRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    bold: Boolean = false,
    highlightBg: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (highlightBg) EmeraldPrimary.copy(alpha = 0.11f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(vertical = 7.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (bold) 13.sp else 12.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) TextPrimary else TextMuted,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontSize = if (bold) 13.5.sp else 12.5.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
    HorizontalDivider(color = BorderSlate.copy(alpha = 0.45f), thickness = 0.6.dp)
}

@Composable
fun StatTile(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(text = label, fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = TextMuted)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AnimatedStatTile(
    label: String,
    amount: Long,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    LiveAnimatedStatCard(
        label = label,
        amount = amount,
        valueColor = valueColor,
        modifier = modifier
    )
}

@Composable
fun TimeJumpReportCard(
    report: TimeJumpReport,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1B28)),
        border = BorderStroke(1.4.dp, SkyInfo.copy(alpha = 0.70f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = report.title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyInfo,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SkyInfo.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "+${report.daysAdvanced} Days",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkyInfo,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = "Total Sales",
                    value = BusinessEngine.formatINR(report.totalRevenue),
                    valueColor = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Net Profit",
                    value = BusinessEngine.formatINR(report.totalNetProfit),
                    valueColor = if (report.totalNetProfit >= 0) EmeraldBright else RedLoss,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = "Bills Collected",
                    value = "+${BusinessEngine.formatINR(report.udhaarCollected)}",
                    valueColor = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Cash Change",
                    value = "${if (report.netCashDelta >= 0) "+" else ""}${BusinessEngine.formatINR(report.netCashDelta)}",
                    valueColor = if (report.netCashDelta >= 0) EmeraldBright else RedLoss,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = report.highlightNote, fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyInfo, contentColor = BgDark)
            ) {
                Text("Got It", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
