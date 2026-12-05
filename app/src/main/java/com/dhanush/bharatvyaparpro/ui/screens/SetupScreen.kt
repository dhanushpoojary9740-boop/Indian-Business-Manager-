package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel

@Composable
fun SetupScreen(vm: GameViewModel) {
    var playerName by remember { mutableStateOf("Dhanush") }
    var cityName by remember { mutableStateOf("Brahmavara, Karnataka") }
    var companyName by remember { mutableStateOf("Coastal Bharat Enterprises") }
    var selectedCapitalIdx by remember { mutableIntStateOf(0) }
    var selectedBizId by remember { mutableStateOf("tiffin_cart") }

    val capitalTiers = listOf(
        Triple("₹15,000 Cash", "Zero Debt • Self-Made Hustler", 15_000L to 0L),
        Triple("₹75,000 Cash", "Zero Debt • Family Savings", 75_000L to 0L),
        Triple("₹2.50 Lakh Cash", "₹1.50 Lakh Mudra Loan @ 11%", 250_000L to 150_000L)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = EmeraldPrimary.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
        ) {
            Text(
                text = "BHARAT VYAPAR PRO • NATIVE KOTLIN SIM",
                color = EmeraldPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Text("Start Your Business Journey", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
        Text(
            "Start from zero in your hometown, manage daily customers, raw materials, GST, staff, loans, and cash flow—week by week.",
            fontSize = 13.sp,
            color = TextMuted
        )

        OutlinedTextField(
            value = playerName,
            onValueChange = { playerName = it },
            label = { Text("Your Name (Founder)") },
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

        Text("Choose Starting Capital Background", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        capitalTiers.forEachIndexed { idx, (title, sub, _) ->
            val active = selectedCapitalIdx == idx
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedCapitalIdx = idx },
                shape = RoundedCornerShape(10.dp),
                color = if (active) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                border = BorderStroke(1.5.dp, if (active) EmeraldPrimary else BorderSlate)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                    Text(sub, fontSize = 12.sp, color = TextMuted)
                }
            }
        }

        Text("Select Your First Hometown Business", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        GameCatalog.businesses.filter { it.isStarter }.forEach { biz ->
            val active = selectedBizId == biz.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedBizId = biz.id },
                shape = RoundedCornerShape(10.dp),
                color = if (active) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                border = BorderStroke(1.5.dp, if (active) EmeraldPrimary else BorderSlate)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(biz.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text(BusinessEngine.formatINR(biz.setupCost), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(biz.tagline, fontSize = 12.sp, color = TextMuted)
                }
            }
        }

        Button(
            onClick = {
                val (cash, debt) = capitalTiers[selectedCapitalIdx].third
                vm.startNewCampaign(playerName, cityName, companyName, cash, debt, selectedBizId)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Launch My Business →", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }

        if (vm.hasExistingSave) {
            OutlinedButton(
                onClick = { vm.continueSavedCampaign() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Continue Saved Empire", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
