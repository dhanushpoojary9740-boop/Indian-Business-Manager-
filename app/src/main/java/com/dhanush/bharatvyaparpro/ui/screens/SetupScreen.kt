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
import com.dhanush.bharatvyaparpro.ui.components.LiveStatusDot
import com.dhanush.bharatvyaparpro.ui.components.bouncyPressScale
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
    var selectedBizId by remember { mutableStateOf("chai_tiffin_cafe") }

    val capitalTiers = listOf(
        Triple("₹75,000 Starting Cash", "No loan • Personal savings (Chai Cafe or Agency)", 75_000L to 0L),
        Triple("₹2.50 Lakh Starting Cash", "No loan • Family seed fund (Any starter business)", 250_000L to 0L),
        Triple("₹6.00 Lakh Starting Cash", "Includes ₹3.50 Lakh PMMY Mudra Kishore loan @ 11%", 600_000L to 350_000L)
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldPrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.40f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        LiveStatusDot(color = EmeraldBright, sizeDp = 5.dp)
                        Text(
                            text = "BHARAT TYCOON PRO",
                            color = EmeraldBright,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, BorderGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                        Text("2h Real = 1 Day", color = GoldChampagne, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column {
                Text(
                    "Build Your Business Empire",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Start with one Indian business, grow your profits, expand across states and countries, and climb to World Rank #1.",
                    fontSize = 13.sp,
                    color = TextMuted,
                    lineHeight = 18.sp
                )
            }

            if (vm.hasExistingSave) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        vm.continueSavedCampaign()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .bouncyPressScale(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                ) {
                    Icon(Icons.Rounded.BusinessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continue Saved Business", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BgPanel),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("1. YOUR DETAILS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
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
                        label = { Text("Home City / Town") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Company / Group Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            Text("2. PICK STARTING CASH", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            capitalTiers.forEachIndexed { idx, (title, sub, _) ->
                val active = selectedCapitalIdx == idx
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyPressScale(0.98f)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCapitalIdx = idx
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) BgCardElevated else BgCard,
                    border = BorderStroke(1.4.dp, if (active) EmeraldPrimary else BorderSlate)
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                brush = if (active) {
                                    Brush.horizontalGradient(listOf(EmeraldPrimary.copy(alpha = 0.14f), BgCardElevated))
                                } else {
                                    Brush.horizontalGradient(listOf(BgCard, BgCard))
                                }
                            )
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = GoldChampagne)
                            Text(sub, fontSize = 12.sp, color = TextMuted)
                        }
                        if (active) {
                            Surface(shape = RoundedCornerShape(50), color = EmeraldPrimary) {
                                Text(
                                    "CHOSEN",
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

            Text("3. CHOOSE YOUR FIRST BUSINESS", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            GameCatalog.businesses.filter { it.isStarter }.forEach { biz ->
                val active = selectedBizId == biz.id
                val marginPct = (((biz.basePrice - biz.baseUnitCost).toDouble() / biz.basePrice.toDouble()) * 100.0).roundToInt()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bouncyPressScale(0.98f)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedBizId = biz.id
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) BgCardElevated else BgCard,
                    border = BorderStroke(1.4.dp, if (active) EmeraldPrimary else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(biz.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text(BusinessEngine.formatINR(biz.setupCost), fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(biz.tagline, fontSize = 12.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "~${biz.baseDailyCustomers} buyers/day • ~$marginPct% profit margin • ${(biz.gstRate * 100).roundToInt()}% GST",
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
                    .height(52.dp)
                    .bouncyPressScale(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Start New Business →", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
