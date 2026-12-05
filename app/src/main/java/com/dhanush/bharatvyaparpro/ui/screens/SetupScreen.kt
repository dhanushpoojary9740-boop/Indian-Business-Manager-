package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.ui.components.LiveAmbientBackdrop
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import kotlin.math.roundToInt

@Composable
fun SetupScreen(vm: GameViewModel) {
    val haptics = LocalHapticFeedback.current
    var playerName by remember { mutableStateOf("Dhanush") }
    var cityName by remember { mutableStateOf("Brahmavara, Karnataka") }
    var companyName by remember { mutableStateOf("Coastal Bharat Enterprises") }
    var selectedCapitalIdx by remember { mutableIntStateOf(0) }
    var selectedBizId by remember { mutableStateOf("tiffin_cart") }

    val capitalTiers = listOf(
        Triple("₹15,000 Cash", "Zero Debt • Self-Made Street Hustler", 15_000L to 0L),
        Triple("₹75,000 Cash", "Zero Debt • Family Savings Seed", 75_000L to 0L),
        Triple("₹2.50 Lakh Cash", "₹1.50 Lakh Mudra Loan @ 11% p.a.", 250_000L to 150_000L)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        LiveAmbientBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BusinessCenter,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "BHARAT VYAPAR PRO • EXECUTIVE EDITION",
                            color = EmeraldBright,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = GoldAccent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, BorderGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "LIVE CLOCK: 2 HOURS REAL = 1 GAME DAY + 1W / 1M SKIP",
                        color = GoldChampagne,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                "Build Your Indian Business Empire",
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                "Scale from a hometown venture to a ₹50 Cr conglomerate. Manage real-time cash flow, Udhaar credit, GST ITC, staff, and 40+ dynamic market scenarios.",
                fontSize = 13.sp,
                color = TextMuted
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = BgPanel),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("FOUNDER & ENTERPRISE PROFILE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { playerName = it },
                        label = { Text("Founder Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = cityName,
                        onValueChange = { cityName = it },
                        label = { Text("Starting Hometown / City") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Enterprise / Group Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Text("1. CHOOSE STARTING CAPITAL TIER", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            capitalTiers.forEachIndexed { idx, (title, sub, _) ->
                val active = selectedCapitalIdx == idx
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCapitalIdx = idx
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) BgCardElevated else BgCard,
                    border = BorderStroke(1.5.dp, if (active) EmeraldPrimary else BorderSlate)
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                brush = if (active) {
                                    Brush.horizontalGradient(listOf(EmeraldPrimary.copy(alpha = 0.16f), BgCardElevated))
                                } else {
                                    Brush.horizontalGradient(listOf(BgCard, BgCard))
                                }
                            )
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                            Text(sub, fontSize = 12.sp, color = TextMuted)
                        }
                        if (active) {
                            Surface(shape = RoundedCornerShape(50), color = EmeraldPrimary) {
                                Text(
                                    "SELECTED",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = BgDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text("2. SELECT LAUNCH VENTURE", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            GameCatalog.businesses.filter { it.isStarter }.forEach { biz ->
                val active = selectedBizId == biz.id
                val marginPct = (((biz.basePrice - biz.baseUnitCost).toDouble() / biz.basePrice.toDouble()) * 100.0).roundToInt()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedBizId = biz.id
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) BgCardElevated else BgCard,
                    border = BorderStroke(1.5.dp, if (active) EmeraldPrimary else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(biz.name, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text(BusinessEngine.formatINR(biz.setupCost), fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(biz.tagline, fontSize = 12.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Est. ${biz.baseDailyCustomers} daily buyers • ~$marginPct% gross margin • ${(biz.gstRate * 100).roundToInt()}% GST",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SkyInfo
                        )
                    }
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val (cash, debt) = capitalTiers[selectedCapitalIdx].third
                    vm.startNewCampaign(playerName, cityName, companyName, cash, debt, selectedBizId)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Launch My Business Empire →", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }

            if (vm.hasExistingSave) {
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.continueSavedCampaign()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f))
                ) {
                    Text("Continue Saved Empire", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = GoldChampagne)
                }
            }
        }
    }
}
