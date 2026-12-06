package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.AccountingEngine
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.EconomyEngine
import com.dhanush.bharatvyaparpro.model.BusinessNewsItem
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale

fun LazyListScope.empireHqSection(
    s: GameState,
    activeBiz: OwnedBusiness,
    standing: BusinessEngine.WorldEmpireStanding,
    subTab: Int,
    vm: GameViewModel,
    onNavigate: (Int, Int) -> Unit
) {
    when (subTab) {
        // SUB-TAB 0: OVERVIEW
        0 -> {
            item(key = "home_world_rank") {
                SectionCard(
                    title = "Road to World #1",
                    badge = "Rank #${standing.worldRank}",
                    badgeColor = if (standing.isWorldNo1) EmeraldBright else GoldAccent,
                    subtitle = standing.rankTitle,
                    accentBorder = true,
                    shimmer = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatTile("World Rank", "#${standing.worldRank}", if (standing.isWorldNo1) EmeraldBright else GoldAccent, Modifier.fillMaxWidth())
                            StatTile("World Market Share", String.format(Locale.US, "%.2f%%", standing.globalSharePct), SkyInfo, Modifier.fillMaxWidth())
                        }
                        ExecutiveMomentumGauge(
                            score = BusinessEngine.getWorkingCapitalHealthScore(s),
                            label = "Cash Health",
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AnimatedMetricBar(
                        progress = standing.progressToWorldNo1,
                        barColor = if (standing.isWorldNo1) EmeraldBright else GoldAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(standing.nextMilestoneText, fontSize = 11.5.sp, color = GoldChampagne)
                    if (standing.isWorldNo1 && !s.worldCrownClaimed) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { vm.claimWorldNo1Crown() },
                            modifier = Modifier.fillMaxWidth().bouncyPressScale(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                        ) {
                            Text("Claim World #1 Crown Bonus (+₹50,00,000)", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Action Alerts (only shown when something needs your attention)
            val openComplaintsTotal = s.ownedBusinesses.sumOf { it.openComplaints }
            val refiQuote = AccountingEngine.getRefinanceQuote(s)
            val boardReady = s.corporateOffice.officeLevel >= 1 && (s.lastBoardVoteDay == 0L || (s.totalDays - s.lastBoardVoteDay) >= 7L)
            val alerts = buildList {
                if (s.activeLegalCase != null) add(Triple("Legal", "Legal notice needs action: ${s.activeLegalCase.title}", 2 to 0))
                if (s.macroEconomy.activeShockTitle.isNotBlank()) add(Triple("Economy", "Active event: ${s.macroEconomy.activeShockTitle}", 2 to 3))
                if (openComplaintsTotal > 0) add(Triple("Support", "$openComplaintsTotal customer complaint(s) need fixing", 1 to 0))
                if (refiQuote.canRefinance) add(Triple("Loan", "Lower your loan rate to save ~${BusinessEngine.formatINR(refiQuote.annualInterestSavings)}/yr", 4 to 1))
                if (boardReady) add(Triple("Board", "Your Board of Directors is ready for a new vote", 2 to 0))
            }
            if (alerts.isNotEmpty()) {
                item(key = "home_alerts") {
                    SectionCard(
                        title = "Needs Your Attention",
                        badge = "${alerts.size} Alert${if (alerts.size == 1) "" else "s"}",
                        badgeColor = GoldAccent
                    ) {
                        alerts.forEach { (tag, text, dest) ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .bouncyPressScale(0.98f)
                                    .clickable { onNavigate(dest.first, dest.second) },
                                shape = RoundedCornerShape(10.dp),
                                color = GoldAccent.copy(alpha = 0.09f),
                                border = BorderStroke(1.dp, BorderGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$tag • $text", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextPrimary, modifier = Modifier.weight(1f))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open →", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                }
                            }
                        }
                    }
                }
            }

            // Current Goal
            val goalStatus = BusinessEngine.getCurrentBusinessGoal(s)
            if (goalStatus != null) {
                item(key = "home_goal") {
                    LiveGoalProgressCard(goalStatus) { vm.claimCurrentGoal() }
                }
            }

            // Daily Routine & Quick Navigation
            item(key = "home_daily_routine") {
                val rt = s.routineTracker
                val checkedToday = rt.lastCheckinDay == s.totalDays
                SectionCard(
                    title = "Daily Routine",
                    badge = "${rt.streakDays}d Streak",
                    badgeColor = EmeraldBright,
                    subtitle = "Check in each day for a quick cash bonus and lower stress."
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.performDailyRoutineCheckin() },
                            enabled = !checkedToday,
                            modifier = Modifier.weight(1f).bouncyPressScale(0.97f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (checkedToday) "Checked In ✓" else "Check-In (+₹2K)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = { vm.runEquipmentServiceTuneup() },
                            modifier = Modifier.weight(1f).bouncyPressScale(0.97f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Tune-Up (₹3.5K)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                        }
                    }
                }
            }

            item(key = "home_quick_shortcuts") {
                SectionCard(
                    title = "Quick Shortcuts",
                    subtitle = "Jump straight to any part of your business."
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickShortcutTile("My Businesses", "${s.ownedBusinesses.size} Active", EmeraldBright, Modifier.weight(1f)) { onNavigate(1, 0) }
                        QuickShortcutTile("Office & Leaders", "HQ Lvl ${s.corporateOffice.officeLevel}", GoldAccent, Modifier.weight(1f)) { onNavigate(2, 0) }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickShortcutTile("India & Global", "${s.unlockedStateIds.size} States • ${s.unlockedWorldZoneIds.size} Global", SkyInfo, Modifier.weight(1f)) { onNavigate(3, 0) }
                        QuickShortcutTile("Bank & Accounts", "CIBIL ${s.cibilScore}", PurpleRoyal, Modifier.weight(1f)) { onNavigate(4, 1) }
                    }
                }
            }
        }

        // SUB-TAB 1: MY COMPANIES & ADVISOR
        1 -> {
            item(key = "home_quick_search") {
                var searchQuery by remember { mutableStateOf("") }
                SectionCard(
                    title = "Quick Search",
                    subtitle = "Find any business, stock, city, leader, or patent."
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search anything...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (searchQuery.isNotBlank()) {
                        val q = searchQuery.trim()
                        val matches = buildList {
                            GameCatalog.businesses.filter { it.name.contains(q, true) || it.sector.contains(q, true) }
                                .forEach { add(Triple("Business", it.name, 1 to 0)) }
                            GameCatalog.patentCatalog.filter { it.name.contains(q, true) || it.sectorTag.contains(q, true) }
                                .forEach { add(Triple("Patent", it.name, 1 to 2)) }
                            GameCatalog.executiveRoles.filter { it.title.contains(q, true) }
                                .forEach { add(Triple("Leader", it.title, 2 to 1)) }
                            GameCatalog.realEstateCatalog.filter { it.name.contains(q, true) || it.cityTag.contains(q, true) }
                                .forEach { add(Triple("Property", it.name, 2 to 2)) }
                            GameCatalog.expansionCities.filter { it.name.contains(q, true) }
                                .forEach { add(Triple("City", it.name, 3 to 0)) }
                            GameCatalog.worldZones.filter { it.name.contains(q, true) }
                                .forEach { add(Triple("Global", it.name, 3 to 1)) }
                            GameCatalog.treasuryStocks.filter { it.symbol.contains(q, true) || it.name.contains(q, true) }
                                .forEach { add(Triple("Stock", "${it.symbol} • ${it.name}", 4 to 2)) }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (matches.isEmpty()) {
                            Text("No matches found for '$q'.", fontSize = 12.sp, color = TextMuted)
                        } else {
                            matches.take(5).forEach { (cat, label, dest) ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { onNavigate(dest.first, dest.second) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = BgCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("$cat • $label", fontSize = 12.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                                        Text("Open →", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "home_companies_health") {
                val summaries = BusinessEngine.getPortfolioHealthSummaries(s)
                SectionCard(
                    title = "Your Companies",
                    badge = "${summaries.size} Owned",
                    badgeColor = EmeraldBright,
                    subtitle = "Check how each business is doing and tap to manage it."
                ) {
                    summaries.forEach { itemSummary ->
                        val isSelected = itemSummary.biz.id == activeBiz.id
                        val badgeCol = when {
                            itemSummary.pnl.netProfit < 0L -> RedLoss
                            itemSummary.pnl.capacityPct >= 85 -> GoldAccent
                            else -> EmeraldBright
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) BgCardElevated else BgCard,
                            border = BorderStroke(1.2.dp, if (isSelected) EmeraldPrimary else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(itemSummary.template.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(
                                            "Level ${itemSummary.biz.level} • ${itemSummary.biz.branches} Branch(es) • Health ${itemSummary.healthScore}/100",
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }
                                    Text(itemSummary.statusLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = badgeCol)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Weekly Profit: ${BusinessEngine.formatINR(itemSummary.pnl.netProfit)} • ${itemSummary.pnl.actualDailyCustomers} buyers/day",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (itemSummary.pnl.netProfit >= 0L) EmeraldBright else RedLoss
                                )
                                Text("Tip: ${itemSummary.mainTip}", fontSize = 11.sp, color = GoldChampagne)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        vm.selectActiveBusiness(itemSummary.biz.id)
                                        onNavigate(1, 0)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Text("Manage Business →", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "home_smart_advisor") {
                val rec = BusinessEngine.getAdvisorRecommendation(s)
                SectionCard(
                    title = "Business Advisor",
                    badge = rec.priorityBadge,
                    badgeColor = GoldAccent
                ) {
                    Text(rec.headline, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(rec.reason, fontSize = 12.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Suggested Step: ${rec.actionHint}", fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = GoldChampagne)
                }
            }
        }

        // SUB-TAB 2: CHARTS & NEWS
        else -> {
            item(key = "home_live_ticker") {
                LiveMarketTickerMarquee(
                    ipoState = s.ipoState,
                    treasuryPrices = s.treasuryPrices,
                    onClickTicker = { onNavigate(4, 2) }
                )
            }

            item(key = "home_charts") {
                SectionCard(
                    title = "Growth & Profit Charts",
                    badge = "${s.profitStreakDays}d Profit Streak",
                    badgeColor = EmeraldBright,
                    subtitle = "Top line shows your Net Worth. Bottom bars show daily profit."
                ) {
                    LivePerformanceChart(history = s.netWorthHistory)
                    Spacer(modifier = Modifier.height(10.dp))
                    LiveProfitLossSparkBars(dailyProfits = s.dailyProfitHistory)
                }
            }

            item(key = "home_news") {
                val risk = AccountingEngine.evaluateFinancialRisk(s)
                val riskCol = when (risk.statusLabel) {
                    "INSOLVENCY RISK", "OPERATING LOSS" -> RedLoss
                    "LIQUIDITY TIGHT", "HIGH LEVERAGE" -> GoldAccent
                    else -> EmeraldBright
                }
                SectionCard(
                    title = "Business News & Safety",
                    badge = risk.statusLabel,
                    badgeColor = riskCol,
                    subtitle = "Market: ${EconomyEngine.getMarketRegimeLabel(s.macroEconomy.marketRegime)}"
                ) {
                    Text(risk.advisoryNote, fontSize = 12.sp, color = GoldChampagne)
                    Spacer(modifier = Modifier.height(8.dp))
                    val headlines = s.newsFeed.ifEmpty {
                        listOf(BusinessNewsItem(s.totalDays, "MARKET", "Indian markets steady • RBI Repo ${String.format(Locale.US, "%.2f%%", s.macroEconomy.rbiRepoRatePct)}"))
                    }
                    headlines.take(5).forEach { itemNews ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Day ${itemNews.dayNumber} • ${itemNews.category}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                Text(itemNews.headline, fontSize = 12.sp, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutTile(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .bouncyPressScale()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = BgCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = accent)
            Spacer(modifier = Modifier.height(3.dp))
            Text(subtitle, fontSize = 11.sp, color = TextMuted)
        }
    }
}
