package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.ui.components.LiveCityNetworkRadar
import com.dhanush.bharatvyaparpro.ui.components.SectionCard
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale
import kotlin.math.roundToInt

fun LazyListScope.worldEmpireSection(
    s: GameState,
    vm: GameViewModel,
    onOpenMyBusinesses: () -> Unit
) {
    item(key = "world_hubs_card") {
        val worldDaily = BusinessEngine.getWorldZoneDailyPayout(s)
        SectionCard(
            title = "Global Trade Hubs (Rule the World)",
            badge = "+${BusinessEngine.formatINR(worldDaily)}/d",
            badgeColor = GoldAccent,
            subtitle = "Expand beyond India into global trade hubs for international buyers and daily global income.",
            accentBorder = true
        ) {
            GameCatalog.worldZones.forEach { wz ->
                val isUnlocked = wz.id in s.unlockedWorldZoneIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isUnlocked) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, if (isUnlocked) EmeraldPrimary.copy(alpha = 0.5f) else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${wz.name} (${wz.regionLabel})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${wz.demandBonusPct}% • +${BusinessEngine.formatINR(wz.dailyGlobalPayout)}/d", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text(wz.description, fontSize = 11.5.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (isUnlocked) {
                            Text("GLOBAL HUB ACTIVE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(onClick = { vm.unlockWorldZone(wz.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                                Text("Unlock ${wz.name} (${BusinessEngine.formatINR(wz.unlockCost)})", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }


    // PHASE 5: Global Subsidiaries
    item(key = "world_subsidiaries_card") {
        val subDaily = BusinessEngine.getSubsidiaryDailyIncome(s)
        SectionCard(
            title = "Global Subsidiaries (International Companies)",
            badge = "+${BusinessEngine.formatINR(subDaily)}/d",
            badgeColor = EmeraldBright,
            subtitle = "Incorporate full international subsidiaries inside unlocked Global Hubs to surge toward World No. 1.",
            accentBorder = true
        ) {
            GameCatalog.globalSubsidiaries.forEach { sub ->
                val owned = sub.id in s.ownedSubsidiaryIds
                val hubReady = sub.zoneId in s.unlockedWorldZoneIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (owned) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, if (owned) EmeraldPrimary.copy(alpha = 0.5f) else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${sub.name} (${sub.regionLabel})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${BusinessEngine.formatINR(sub.dailyIncome)}/d", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text("${sub.description} (+${sub.worldScoreBonus} World Rank pts)", fontSize = 11.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (owned) {
                            Text("SUBSIDIARY OPERATING ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(
                                onClick = { vm.launchGlobalSubsidiary(sub.id) },
                                enabled = hubReady,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (hubReady) "Launch Subsidiary (${BusinessEngine.formatINR(sub.setupCost)})"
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

    // PHASE 5: Active Rivals, Price Wars & Mergers (M&A)
    item(key = "world_rivals_ma_card") {
        val acquiredCount = s.rivals.count { it.acquired }
        SectionCard(
            title = "Rival Tycoons — Price Wars & Mergers (M&A)",
            badge = "$acquiredCount / ${s.rivals.size} Acquired",
            badgeColor = GoldAccent,
            subtitle = "Launch a 7-day Price War to cut a rival's valuation by 15%, then buy them out into your empire.",
            accentBorder = true
        ) {
            s.rivals.forEachIndexed { idx, rival ->
                val isWarTarget = s.activeRivalWarIndex == idx
                val buyoutCost = (rival.netWorth * 1.25).toLong()
                val warCost = BusinessEngine.getRivalWarCost(rival)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (rival.acquired) EmeraldPrimary.copy(alpha = 0.10f) else BgCard,
                    border = BorderStroke(1.dp, if (isWarTarget) RedLoss else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rival.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(BusinessEngine.formatINR(rival.netWorth), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        }
                        val mktShare = BusinessEngine.getRivalMarketSharePct(s, rival)
                        val hostileCost = (rival.netWorth * 1.40).toLong()
                        Text(
                            if (isWarTarget) "PRICE WAR ACTIVE (${s.rivalWarDaysRemaining}d left) • Share: ${String.format(Locale.US, "%.1f%%", mktShare)} • ${rival.style}"
                            else "Market Share: ${String.format(Locale.US, "%.1f%%", mktShare)} • ${rival.style}",
                            fontSize = 11.sp,
                            color = if (isWarTarget) RedLoss else TextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (rival.acquired) {
                            Text("MERGED INTO YOUR EMPIRE ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { vm.launchRivalPriceWar(idx) },
                                    enabled = s.activeRivalWarIndex == null,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Text("War ${BusinessEngine.formatINR(warCost)}", fontSize = 10.sp, color = RedLoss)
                                }
                                Button(
                                    onClick = { vm.acquireRival(idx) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Text("Buy ${BusinessEngine.formatINR(buyoutCost)}", fontSize = 10.sp)
                                }
                                Button(
                                    onClick = { vm.hostileTakeoverRival(idx) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Text("Hostile ${BusinessEngine.formatINR(hostileCost)}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    item(key = "world_directives_card") {
        val nw = BusinessEngine.getNetWorth(s)
        SectionCard(
            title = "Empire Expansion Moves",
            badge = "${s.completedDirectiveIds.size} / ${GameCatalog.empireDirectives.size} Done",
            badgeColor = SkyInfo,
            subtitle = "Big strategic moves as your net worth grows."
        ) {
            GameCatalog.empireDirectives.forEach { dir ->
                val done = dir.id in s.completedDirectiveIds
                val ok = nw >= dir.minNetWorth
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(dir.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${BusinessEngine.formatINR(dir.cashImpact)}", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text("${dir.categoryTag} • ${dir.description}", fontSize = 11.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(5.dp))
                        Button(
                            onClick = { vm.executeEmpireDirective(dir.id) },
                            enabled = !done && ok,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                when {
                                    done -> "Completed ✓"
                                    !ok -> "Needs ${BusinessEngine.formatINR(dir.minNetWorth)} Net Worth"
                                    else -> "Execute Move (+${BusinessEngine.formatINR(dir.cashImpact)})"
                                },
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    item(key = "world_cities_card") {
        val bonusPct = ((BusinessEngine.getCityDemandMultiplier(s) - 1.0) * 100.0).roundToInt()
        SectionCard(
            title = "Expand Into New Cities",
            badge = "+$bonusPct% Total Demand",
            badgeColor = GoldAccent,
            subtitle = "Open hubs across India to boost daily customer traffic."
        ) {
            LiveCityNetworkRadar(hqCityName = s.cityName, unlockedCityIds = s.unlockedCities)
            Spacer(modifier = Modifier.height(10.dp))
            GameCatalog.expansionCities.forEach { city ->
                val isUnlocked = city.id in s.unlockedCities
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (isUnlocked) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, if (isUnlocked) EmeraldPrimary.copy(alpha = 0.5f) else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${city.name} (${city.regionTag})", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${city.demandBonusPct}%", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        }
                        Text(city.specialty, fontSize = 11.5.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (isUnlocked) {
                            Text("ACTIVE HUB", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(onClick = { vm.unlockExpansionCity(city.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                                Text("Enter ${city.name} (${BusinessEngine.formatINR(city.unlockCost)})", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    itemsIndexed(GameCatalog.businesses) { _, tpl ->
        val owned = s.ownedBusinesses.firstOrNull { it.id == tpl.id }
        SectionCard(
            title = tpl.name,
            badge = if (owned != null) "Owned" else BusinessEngine.formatINR(tpl.setupCost),
            badgeColor = if (owned != null) EmeraldBright else GoldAccent,
            subtitle = tpl.tagline
        ) {
            Text(
                "Avg Bill: ${BusinessEngine.formatINR(tpl.basePrice.toLong())} • Unit Cost: ${BusinessEngine.formatINR(tpl.baseUnitCost.toLong())} • GST: ${(tpl.gstRate * 100).roundToInt()}%",
                fontSize = 11.5.sp,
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
                    Text("Manage in My Businesses")
                }
            } else {
                Button(
                    onClick = { vm.launchNewBusiness(tpl.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Start Business (${BusinessEngine.formatINR(tpl.setupCost)})")
                }
            }
        }
    }
}
