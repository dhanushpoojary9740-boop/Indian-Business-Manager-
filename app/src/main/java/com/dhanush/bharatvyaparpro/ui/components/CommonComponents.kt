package com.dhanush.bharatvyaparpro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.TimeJumpReport
import com.dhanush.bharatvyaparpro.ui.theme.*

@Composable
fun SectionCard(
    title: String,
    badge: String? = null,
    badgeColor: Color = EmeraldPrimary,
    subtitle: String? = null,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().goldShimmerSweep(enabled = accentBorder),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BgPanel),
        border = BorderStroke(
            width = if (accentBorder) 1.3.dp else 1.dp,
            color = if (accentBorder) BorderGold else BorderSlate
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            BgCardElevated.copy(alpha = 0.45f),
                            BgPanel
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (badge != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = badge,
                            color = badgeColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, fontSize = 12.sp, color = TextMuted)
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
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
                if (highlightBg) EmeraldPrimary.copy(alpha = 0.12f) else Color.Transparent,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(vertical = 6.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (bold) 13.5.sp else 12.5.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) TextPrimary else TextMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = if (bold) 14.sp else 13.sp,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = valueColor
        )
    }
    HorizontalDivider(color = BorderSlate.copy(alpha = 0.55f), thickness = 0.7.dp)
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
        shape = RoundedCornerShape(10.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)) {
            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = BgCard,
        border = BorderStroke(1.dp, BorderSlate)
    ) {
        Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)) {
            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            AnimatedCurrencyText(
                targetValue = amount,
                color = valueColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun TimeJumpReportCard(
    report: TimeJumpReport,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101C26)),
        border = BorderStroke(1.5.dp, SkyInfo.copy(alpha = 0.75f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                        text = "+${report.daysAdvanced} DAYS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyInfo,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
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
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(
                    label = "Udhaar Collected",
                    value = "+${BusinessEngine.formatINR(report.udhaarCollected)}",
                    valueColor = GoldAccent,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Net Cash Change",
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
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyInfo, contentColor = BgDark)
            ) {
                Text("Got It", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
