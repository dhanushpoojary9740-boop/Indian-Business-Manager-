package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.SupplyChainEngine
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale
import kotlin.math.roundToInt

fun LazyListScope.worldEmpireSection(
    s: GameState,
    subTab: Int,
    vm: GameViewModel,
    onOpenMyBusinesses: () -> Unit
) {
    when (subTab) {
        // SUB-TAB 0: INDIA STATES & CITIES
        0 -> {
            item(key = "expand_india_map") {
                var selectedStateId by remember { mutableStateOf("st_karnataka") }
                val selState = GameCatalog.indianStates.firstOrNull { it.id == selectedStateId } ?: GameCatalog.indianStates.first()
                val isUnlocked = selState.id in s.unlockedStateIds
                val factoriesInState = s.ownedFactories.count { it.stateId == selState.id }
                val totalStateDemPct = ((SupplyChainEngine.getStateDemandBonusMultiplier(s) - 1.0) * 100.0).roundToInt()

                SectionCard(
                    title = "India State Expansion Map",
                    badge = "${s.unlockedStateIds.size}/${GameCatalog.indianStates.size} States • +$totalStateDemPct%",
                    badgeColor = EmeraldBright,
                    subtitle = "Tap any state on the map to expand there or build a factory.",
                    accentBorder = true
                ) {
                    InteractiveIndiaBusinessMap(
                        unlockedStateIds = s.unlockedStateIds,
                        ownedFactories = s.ownedFactories,
                        selectedStateId = selectedStateId,
                        onSelectState = { selectedStateId = it.id }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GameCatalog.indianStates.take(4).forEach { st ->
                            FilterChip(
                                selected = selectedStateId == st.id,
                                onClick = { selectedStateId = st.id },
                                label = { Text(st.stateName.take(4), fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GameCatalog.indianStates.drop(4).forEach { st ->
                            FilterChip(
                                selected = selectedStateId == st.id,
                                onClick = { selectedStateId = st.id },
                                label = { Text(st.stateName.take(4), fontSize = 10.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = BgCard,
                        border = BorderStroke(1.dp, if (isUnlocked) EmeraldPrimary.copy(alpha = 0.55f) else BorderGold)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${selState.stateName} (${selState.capitalHub})", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = GoldChampagne, modifier = Modifier.weight(1f))
                                Text(if (isUnlocked) "OPEN ✓" else BusinessEngine.formatINR(selState.entryCost), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = if (isUnlocked) EmeraldBright else GoldAccent)
                            }
                            Text("Best for: ${selState.specialtySector}", fontSize = 11.5.sp, color = SkyInfo)
                            Text("Buyers +${selState.regionalDemandBonusPct}% • Local Cost +${selState.regionalOpexPct}% • Factories here: $factoriesInState", fontSize = 11.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (!isUnlocked) {
                                Button(
                                    onClick = { vm.unlockIndianState(selState.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Text("Expand into ${selState.stateName} (${BusinessEngine.formatINR(selState.entryCost)})", fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = { vm.buildFactoryInState(selState.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(9.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PurpleRoyal, contentColor = BgDark)
                                ) {
                                    Text("Build Factory in ${selState.stateName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "expand_indian_cities") {
                val bonusPct = ((BusinessEngine.getCityDemandMultiplier(s) - 1.0) * 100.0).roundToInt()
                SectionCard(
                    title = "Indian City Hubs",
                    badge = "+$bonusPct% Total Buyers",
                    badgeColor = GoldAccent,
                    subtitle = "Open hubs in major Indian cities to grow daily customer traffic."
                ) {
                    LiveCityNetworkRadar(hqCityName = s.cityName, unlockedCityIds = s.unlockedCities)
                    Spacer(modifier = Modifier.height(10.dp))
                    GameCatalog.expansionCities.forEach { city ->
                        val isUnlocked = city.id in s.unlockedCities
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isUnlocked) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, if (isUnlocked) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${city.name} (${city.regionTag})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${city.demandBonusPct}%", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                }
                                Text(city.specialty, fontSize = 11.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (isUnlocked) {
                                    Text("City Hub Active ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(onClick = { vm.unlockExpansionCity(city.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                                        Text("Open Hub (${BusinessEngine.formatINR(city.unlockCost)})", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SUB-TAB 1: GLOBAL HUBS, SUBSIDIARIES, TRADE & TENDERS
        1 -> {
            item(key = "expand_global_hubs") {
                val worldDaily = BusinessEngine.getWorldZoneDailyPayout(s)
                val wStanding = BusinessEngine.getWorldEmpireStanding(s)
                SectionCard(
                    title = "Global Trade Hubs",
                    badge = "+${BusinessEngine.formatINR(worldDaily)} / day",
                    badgeColor = GoldAccent,
                    subtitle = "Expand outside India to earn daily global income and climb World Rank.",
                    accentBorder = true,
                    shimmer = true
                ) {
                    WorldEmpireLiveGlobe(
                        unlockedZonesCount = s.unlockedWorldZoneIds.size,
                        worldRank = wStanding.worldRank
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GameCatalog.worldZones.forEach { wz ->
                        val isUnlocked = wz.id in s.unlockedWorldZoneIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isUnlocked) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, if (isUnlocked) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${wz.name} (${wz.regionLabel})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(wz.dailyGlobalPayout)}/d", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text(wz.description, fontSize = 11.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (isUnlocked) {
                                    Text("Global Hub Active ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(onClick = { vm.unlockWorldZone(wz.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                                        Text("Unlock (${BusinessEngine.formatINR(wz.unlockCost)})", fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "expand_subsidiaries") {
                val subDaily = BusinessEngine.getSubsidiaryDailyIncome(s)
                SectionCard(
                    title = "Foreign Companies (Subsidiaries)",
                    badge = "+${BusinessEngine.formatINR(subDaily)} / day",
                    badgeColor = EmeraldBright,
                    subtitle = "Open full companies inside your unlocked global hubs."
                ) {
                    GameCatalog.globalSubsidiaries.forEach { sub ->
                        val owned = sub.id in s.ownedSubsidiaryIds
                        val hubReady = sub.zoneId in s.unlockedWorldZoneIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (owned) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${sub.name} (${sub.regionLabel})", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(sub.dailyIncome)}/d", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text(sub.description, fontSize = 11.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (owned) {
                                    Text("Operating ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(
                                        onClick = { vm.launchGlobalSubsidiary(sub.id) },
                                        enabled = hubReady,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            if (hubReady) "Launch (${BusinessEngine.formatINR(sub.setupCost)})"
                                            else "Unlock ${sub.regionLabel} Hub First",
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "expand_trade_tenders") {
                val comp = BusinessEngine.getComplianceScore(s)
                SectionCard(
                    title = "Import / Export & Govt Tenders",
                    badge = "${s.activeTradeContracts.size} Shipments • ${s.completedTenderIds.size} Tenders",
                    badgeColor = SkyInfo,
                    subtitle = "USD/INR ₹${String.format(Locale.US, "%.2f", s.macroEconomy.usdInrRate)} • License Score $comp%"
                ) {
                    if (s.activeTradeContracts.isNotEmpty()) {
                        SectionLabel("Active Shipments", SkyInfo)
                        s.activeTradeContracts.forEach { tc ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(9.dp),
                                color = SkyInfo.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, SkyInfo.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(9.dp)) {
                                    Text("${tc.direction} • ${tc.commodityLabel}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                                    Text("${tc.partnerCountry} • ${tc.daysRemaining}d left • Payout ${BusinessEngine.formatINR(tc.expectedPayout)}", fontSize = 11.sp, color = TextPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    SectionLabel("New Import / Export Deals", GoldAccent)
                    GameCatalog.tradeContractOffers.forEach { offer ->
                        val inFlight = s.activeTradeContracts.any { it.id == offer.id }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${offer.direction}: ${offer.commodityLabel}", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("${offer.durationDays}d", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                }
                                Text("${offer.partnerCountry} • Duty ${offer.customsDutyPct}% • Est. Return +${offer.baseReturnPct}%", fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                Button(
                                    onClick = { vm.launchTradeContract(offer.id) },
                                    enabled = !inFlight,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(if (inFlight) "In Transit ✓" else "Send Shipment (${BusinessEngine.formatINR(offer.capitalRequired)})", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Government Tenders", EmeraldBright)
                    GameCatalog.govtTenders.forEach { ten ->
                        val won = ten.id in s.completedTenderIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (won) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${ten.ministry} — ${ten.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Payout ${BusinessEngine.formatINR(ten.contractPayout)} • Bond ${BusinessEngine.formatINR(ten.bidBondCost)} • Needs ${ten.minComplianceScore}% License Score", fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                Button(
                                    onClick = { vm.bidGovtTender(ten.id) },
                                    enabled = !won,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(if (won) "Tender Won ✓" else "Bid & Win Tender", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Big Empire Milestones", PurpleRoyal)
                    val nw = BusinessEngine.getNetWorth(s)
                    GameCatalog.empireDirectives.forEach { dir ->
                        val done = dir.id in s.completedDirectiveIds
                        val ok = nw >= dir.minNetWorth
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(dir.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(dir.cashImpact)}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text(dir.description, fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                OutlinedButton(
                                    onClick = { vm.executeEmpireDirective(dir.id) },
                                    enabled = !done && ok,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(
                                        when {
                                            done -> "Done ✓"
                                            !ok -> "Needs ${BusinessEngine.formatINR(dir.minNetWorth)} Net Worth"
                                            else -> "Launch Move (+${BusinessEngine.formatINR(dir.cashImpact)})"
                                        },
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SUB-TAB 2: RIVALS & TAKEOVERS
        2 -> {
            item(key = "expand_rivals") {
                val acquiredCount = s.rivals.count { it.acquired }
                SectionCard(
                    title = "Rival Companies & Takeovers",
                    badge = "$acquiredCount / ${s.rivals.size} Bought",
                    badgeColor = GoldAccent,
                    subtitle = "Run a 7-day Price War to cut a rival's price by 15%, then buy them out.",
                    accentBorder = true
                ) {
                    s.rivals.forEachIndexed { idx, rival ->
                        val isWarTarget = s.activeRivalWarIndex == idx
                        val buyoutCost = (rival.netWorth * 1.25).toLong()
                        val hostileCost = (rival.netWorth * 1.40).toLong()
                        val warCost = BusinessEngine.getRivalWarCost(rival)
                        val mktShare = BusinessEngine.getRivalMarketSharePct(s, rival)

                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (rival.acquired) EmeraldPrimary.copy(alpha = 0.10f) else BgCard,
                            border = BorderStroke(1.dp, if (isWarTarget) RedLoss else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(rival.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(BusinessEngine.formatINR(rival.netWorth), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                }
                                Text(
                                    if (isWarTarget) "Price War Active (${s.rivalWarDaysRemaining}d left) • Share ${String.format(Locale.US, "%.1f%%", mktShare)}"
                                    else "Market Share: ${String.format(Locale.US, "%.1f%%", mktShare)} • ${rival.style}",
                                    fontSize = 11.sp,
                                    color = if (isWarTarget) RedLoss else TextMuted
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                if (rival.acquired) {
                                    Text("Owned By Your Group ✓", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { vm.launchRivalPriceWar(idx) },
                                            enabled = s.activeRivalWarIndex == null,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                        ) {
                                            Text("War\n${BusinessEngine.formatINR(warCost)}", fontSize = 10.sp, color = RedLoss)
                                        }
                                        Button(
                                            onClick = { vm.acquireRival(idx) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                        ) {
                                            Text("Buy\n${BusinessEngine.formatINR(buyoutCost)}", fontSize = 10.sp)
                                        }
                                        Button(
                                            onClick = { vm.hostileTakeoverRival(idx) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                        ) {
                                            Text("Takeover\n${BusinessEngine.formatINR(hostileCost)}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SUB-TAB 3: START A NEW BUSINESS (16 Realistic Indian Businesses with Clean Category Filter)
        else -> {
            item(key = "expand_biz_catalog_filtered") {
                var tierFilter by remember { mutableIntStateOf(0) }
                val techItIds = setOf("agency_growth", "it_software_services", "saas_tech_startup", "fintech_payments", "cloud_ai_datacenter", "electronics_semicon")
                val autoBuildIds = setOf("logistics_tech", "building_reconstruction", "auto_dealership_service", "ev_manufacturing", "bike_manufacturing", "infra_construction", "car_manufacturing")
                val filtered = when (tierFilter) {
                    1 -> GameCatalog.businesses.filter { it.id in techItIds }
                    2 -> GameCatalog.businesses.filter { it.id in autoBuildIds }
                    3 -> GameCatalog.businesses.filter { it.id !in techItIds && it.id !in autoBuildIds }
                    else -> GameCatalog.businesses
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PremiumSubTabBar(
                        tabs = listOf("All (${GameCatalog.businesses.size})", "Tech & IT", "Auto & Build", "Retail & More"),
                        selectedIndex = tierFilter,
                        onSelect = { tierFilter = it }
                    )
                    filtered.forEach { tpl ->
                        val owned = s.ownedBusinesses.firstOrNull { it.id == tpl.id }
                        val gstLabel = if (tpl.gstRate == 0.0) "0% GST (Exempt)" else "${(tpl.gstRate * 100).roundToInt()}% GST"
                        SectionCard(
                            title = tpl.name,
                            badge = if (owned != null) "Owned ✓" else BusinessEngine.formatINR(tpl.setupCost),
                            badgeColor = if (owned != null) EmeraldBright else GoldAccent,
                            subtitle = "${tpl.sector} • ${tpl.tagline}"
                        ) {
                            Text(
                                "Avg Bill: ${BusinessEngine.formatINR(tpl.basePrice.toLong())} • Cost: ${BusinessEngine.formatINR(tpl.baseUnitCost.toLong())} • $gstLabel",
                                fontSize = 11.5.sp,
                                color = SkyInfo
                            )
                            Text(
                                "Est. Rent: ${BusinessEngine.formatINR(tpl.weeklyRent * 4L)}/mo • ~${tpl.baseDailyCustomers} buyers/day",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (owned != null) {
                                OutlinedButton(
                                    onClick = {
                                        vm.selectActiveBusiness(tpl.id)
                                        onOpenMyBusinesses()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Open in Business Tab →")
                                }
                            } else {
                                Button(
                                    onClick = { vm.launchNewBusiness(tpl.id) },
                                    modifier = Modifier.fillMaxWidth().bouncyPressScale(0.98f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Start Business (${BusinessEngine.formatINR(tpl.setupCost)})")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
