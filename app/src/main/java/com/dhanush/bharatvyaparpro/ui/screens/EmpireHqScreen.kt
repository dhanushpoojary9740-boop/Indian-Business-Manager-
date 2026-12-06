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
import com.dhanush.bharatvyaparpro.engine.EconomyEngine
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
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
    vm: GameViewModel,
    onNavigateTab: (Int) -> Unit
) {


    // UPDATE v29: Live NSE/BSE & IPO Ticker Marquee (tap to jump to Bank & NSE)
    item(key = "hq_live_market_ticker") {
        LiveMarketTickerMarquee(
            ipoState = s.ipoState,
            treasuryPrices = s.treasuryPrices,
            onClickTicker = { onNavigateTab(4) }
        )
    }

    // UPDATE v26: Executive Pending Decisions Inbox & Universal Quick Search
    item(key = "hq_terminal_inbox_search_card") {
        var searchQuery by remember { mutableStateOf("") }
        val openComplaintsTotal = s.ownedBusinesses.sumOf { it.openComplaints }
        val refiQuote = AccountingEngine.getRefinanceQuote(s)
        val goalReady = BusinessEngine.getCurrentBusinessGoal(s)?.isReadyToClaim == true
        val boardReady = s.corporateOffice.officeLevel >= 1 && (s.lastBoardVoteDay == 0L || (s.totalDays - s.lastBoardVoteDay) >= 7L)

        val pendingItems = buildList {
            if (s.activeEvent != null) add(Triple("DECISION", "Resolve active scenario: ${s.activeEvent.title}", 0))
            if (s.activeLegalCase != null) add(Triple("LEGAL", "Active ${s.activeLegalCase.category}: ${s.activeLegalCase.title}", 2))
            if (s.macroEconomy.activeShockTitle.isNotBlank()) add(Triple("ECONOMY", "Live Shock: ${s.macroEconomy.activeShockTitle}", 2))
            if (openComplaintsTotal > 0) add(Triple("OPS SLA", "$openComplaintsTotal open client complaint(s) hurting demand", 1))
            if (refiQuote.canRefinance) add(Triple("FINANCE", "Refinance debt to save ~${BusinessEngine.formatINR(refiQuote.annualInterestSavings)}/yr", 4))
            if (boardReady) add(Triple("BOARD", "Board of Directors vote is open for a new resolution", 2))
            if (goalReady) add(Triple("MILESTONE", "Goal reward ready to claim in HQ!", 0))
        }

        SectionCard(
            title = "Executive Terminal — Inbox & Search",
            badge = if (pendingItems.isEmpty()) "All Clear ✓" else "${pendingItems.size} Action(s)",
            badgeColor = if (pendingItems.isEmpty()) EmeraldBright else GoldAccent,
            subtitle = "Market Regime: ${EconomyEngine.getMarketRegimeLabel(s.macroEconomy.marketRegime)}",
            accentBorder = true
        ) {
            if (pendingItems.isNotEmpty()) {
                pendingItems.forEach { (tag, text, destTab) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable { onNavigateTab(destTab) },
                        shape = RoundedCornerShape(9.dp),
                        color = GoldAccent.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, BorderGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("[$tag] $text", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text("OPEN →", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search companies, patents, stocks, cities, execs...", fontSize = 11.5.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim()
                val matches = buildList {
                    GameCatalog.businesses.filter { it.name.contains(q, true) || it.sector.contains(q, true) }
                        .forEach { add(Triple("COMPANY", it.name, 1)) }
                    GameCatalog.patentCatalog.filter { it.name.contains(q, true) || it.sectorTag.contains(q, true) }
                        .forEach { add(Triple("PATENT", it.name, 1)) }
                    GameCatalog.executiveRoles.filter { it.title.contains(q, true) }
                        .forEach { add(Triple("C-SUITE", it.title, 2)) }
                    GameCatalog.realEstateCatalog.filter { it.name.contains(q, true) || it.cityTag.contains(q, true) }
                        .forEach { add(Triple("REAL ESTATE", it.name, 2)) }
                    GameCatalog.expansionCities.filter { it.name.contains(q, true) }
                        .forEach { add(Triple("CITY HUB", it.name, 3)) }
                    GameCatalog.worldZones.filter { it.name.contains(q, true) }
                        .forEach { add(Triple("GLOBAL HUB", it.name, 3)) }
                    GameCatalog.treasuryStocks.filter { it.symbol.contains(q, true) || it.name.contains(q, true) }
                        .forEach { add(Triple("NSE STOCK", "${it.symbol} • ${it.name}", 4)) }
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (matches.isEmpty()) {
                    Text("No matching empire assets found for '$q'.", fontSize = 11.5.sp, color = TextMuted)
                } else {
                    matches.take(5).forEach { (cat, label, tabIdx) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable { onNavigateTab(tabIdx) },
                            shape = RoundedCornerShape(8.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("$cat • $label", fontSize = 11.5.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                                Text("GO →", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                            }
                        }
                    }
                }
            }
        }
    }

    // 1. Road to World No. 1
    item(key = "hq_world_rank_card") {
        SectionCard(
            title = "Road to World No. 1 Businessman",
            badge = "World Rank #${standing.worldRank}",
            badgeColor = if (standing.isWorldNo1) EmeraldBright else GoldAccent,
            subtitle = "Start small, build profitable businesses, expand globally, and become World No. 1.",
            accentBorder = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatTile("World Rank", "#${standing.worldRank}", if (standing.isWorldNo1) EmeraldBright else GoldAccent, Modifier.fillMaxWidth())
                    StatTile("Global Share", String.format(Locale.US, "%.2f%%", standing.globalSharePct), SkyInfo, Modifier.fillMaxWidth())
                }
                ExecutiveMomentumGauge(
                    score = BusinessEngine.getWorkingCapitalHealthScore(s),
                    label = "Capital Health",
                    modifier = Modifier.weight(0.9f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            AnimatedMetricBar(
                progress = standing.progressToWorldNo1,
                barColor = if (standing.isWorldNo1) EmeraldBright else GoldAccent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(standing.nextMilestoneText, fontSize = 11.5.sp, color = GoldChampagne)
            if (standing.isWorldNo1 && !s.worldCrownClaimed) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { vm.claimWorldNo1Crown() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                ) {
                    Text("Claim World No. 1 Crown Bonus (+₹50,00,000)", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }


    // UPDATE v24: Live Business News Channel & Solvency Radar
    item(key = "hq_news_channel_card") {
        val risk = AccountingEngine.evaluateFinancialRisk(s)
        val riskCol = when (risk.statusLabel) {
            "INSOLVENCY RISK" -> RedLoss
            "LIQUIDITY TIGHT", "HIGH LEVERAGE" -> GoldAccent
            else -> EmeraldBright
        }
        SectionCard(
            title = "Bharat Business Wire & Solvency Pulse",
            badge = risk.statusLabel,
            badgeColor = riskCol,
            subtitle = risk.advisoryNote
        ) {
            val headlines = s.newsFeed.ifEmpty {
                listOf(com.dhanush.bharatvyaparpro.model.BusinessNewsItem(s.totalDays, "MARKET", "Markets steady across Indian hubs • RBI Repo ${String.format(Locale.US, "%.2f%%", s.macroEconomy.rbiRepoRatePct)}."))
            }
            headlines.take(3).forEach { itemNews ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Text("DAY ${itemNews.dayNumber} • ${itemNews.category}", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        Text(itemNews.headline, fontSize = 11.5.sp, color = TextPrimary)
                    }
                }
            }
        }
    }

    // 2. Corporate Hub Quick-Navigation Grid
    item(key = "hq_corporate_grid_card") {
        SectionCard(
            title = "Corporate Command Hub",
            badge = "Quick Access",
            badgeColor = SkyInfo,
            subtitle = "Jump directly to any department of your business empire."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HubTile(
                    title = "My Companies",
                    subtitle = "${s.ownedBusinesses.size} Ventures • Revenue & Ops",
                    accent = EmeraldBright,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(1) }
                )
                HubTile(
                    title = "Corporate & Real Estate",
                    subtitle = "HQ Lvl ${s.corporateOffice.officeLevel} • ${s.ownedRealEstate.size} Props",
                    accent = GoldAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(2) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HubTile(
                    title = "World Empire",
                    subtitle = "${1 + s.unlockedCities.size} Cities • ${s.unlockedWorldZoneIds.size} Global",
                    accent = SkyInfo,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(3) }
                )
                HubTile(
                    title = "Accounts, Bank & IPO",
                    subtitle = "P&L • Loans • CIBIL ${s.cibilScore}",
                    accent = PurpleRoyal,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(4) }
                )
            }
        }
    }

    // 3. Portfolio Health & Action Radar
    item(key = "hq_portfolio_radar_card") {
        val summaries = BusinessEngine.getPortfolioHealthSummaries(s)
        SectionCard(
            title = "Portfolio Health & Action Radar",
            badge = "${summaries.size} ${if (summaries.size == 1) "Business" else "Businesses"}",
            badgeColor = EmeraldBright,
            subtitle = "Compare every business you own side by side and spot issues early.",
            accentBorder = true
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
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) BgCardElevated else BgCard,
                    border = BorderStroke(1.2.dp, if (isSelected) GoldAccent else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(11.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(itemSummary.template.name, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                Text(
                                    "Lvl ${itemSummary.biz.level} • ${itemSummary.biz.branches} Br • Eff ${itemSummary.biz.shopCondition}% • Health ${itemSummary.healthScore}/100",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                            Text(
                                itemSummary.statusLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeCol
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            "Wk Profit: ${BusinessEngine.formatINR(itemSummary.pnl.netProfit)} • Buyers: ${itemSummary.pnl.actualDailyCustomers}/day • Margin: ${String.format(Locale.US, "%.1f%%", itemSummary.pnl.grossMarginPct)}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (itemSummary.pnl.netProfit >= 0L) EmeraldBright else RedLoss
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text("Next Step: ${itemSummary.mainTip}", fontSize = 11.sp, color = GoldChampagne)
                        Spacer(modifier = Modifier.height(7.dp))
                        OutlinedButton(
                            onClick = {
                                vm.selectActiveBusiness(itemSummary.biz.id)
                                onNavigateTab(1)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Open Company Terminal & Controls →", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // 4. Current Goal
    val goalStatus = BusinessEngine.getCurrentBusinessGoal(s)
    if (goalStatus != null) {
        item(key = "hq_goal_card") {
            LiveGoalProgressCard(goalStatus) { vm.claimCurrentGoal() }
        }
    }

    // 5. Daily Check-In & Tune-Up
    item(key = "hq_routine_card") {
        val rt = s.routineTracker
        val checkedToday = rt.lastCheckinDay == s.totalDays
        SectionCard(
            title = "Daily Executive Briefing & Ops Review",
            badge = "Streak ${rt.streakDays}d",
            badgeColor = EmeraldBright,
            subtitle = "Complete your daily CEO briefing for an efficiency bonus, or optimize company systems."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { vm.performDailyRoutineCheckin() },
                    enabled = !checkedToday,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Text(
                        if (checkedToday) "Checked In Today ✓" else "Check-In (+₹2K, -3 Stress)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = { vm.runEquipmentServiceTuneup() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Text("Optimize Ops (₹3.5K • +0.08★)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                }
            }
        }
    }

    // 6. Smart Advisor
    item(key = "hq_advisor_card") {
        val rec = BusinessEngine.getAdvisorRecommendation(s)
        SectionCard(
            title = "Smart Business Advisor",
            badge = rec.priorityBadge,
            badgeColor = GoldAccent,
            subtitle = "Live advice based on your bank cash, Udhaar, season, shop capacity, and CIBIL."
        ) {
            Text(rec.headline, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
            Spacer(modifier = Modifier.height(4.dp))
            Text(rec.reason, fontSize = 12.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(5.dp))
            Text("Action: ${rec.actionHint}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = GoldChampagne)
        }
    }

    // 7. Net Worth & Daily Profit Charts
    item(key = "hq_charts_card") {
        SectionCard(
            title = "Net Worth & Daily Profit Trend",
            badge = "${s.profitStreakDays}d Streak",
            badgeColor = EmeraldBright,
            subtitle = "Top curve: Total Net Worth • Bottom bars: Daily Net Profit"
        ) {
            LivePerformanceChart(history = s.netWorthHistory)
            Spacer(modifier = Modifier.height(8.dp))
            LiveProfitLossSparkBars(dailyProfits = s.dailyProfitHistory)
        }
    }
}

@Composable
private fun HubTile(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.bouncyPressScale().clickable { onClick() },
        shape = RoundedCornerShape(11.dp),
        color = BgCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = accent)
            Spacer(modifier = Modifier.height(3.dp))
            Text(subtitle, fontSize = 10.5.sp, color = TextMuted)
        }
    }
}
