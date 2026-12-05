package com.dhanush.bharatvyaparpro.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.LogType
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun MainGameScreen(vm: GameViewModel) {
    val s = vm.state
    val haptics = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Empire HQ",
        "My Businesses",
        "World Empire",
        "Accounts & Cash",
        "Team & Permits",
        "Bank, IPO & Founder"
    )

    LaunchedEffect(s.isLiveClockRunning) {
        while (s.isLiveClockRunning) {
            delay(1000L)
            vm.tickLiveClock()
        }
    }

    val activeBiz = s.ownedBusinesses.firstOrNull { it.id == s.selectedBizId } ?: s.ownedBusinesses.first()
    val activeTpl = BusinessEngine.getTemplate(activeBiz.id)
    val pnl = activeBiz.lastPnL ?: BusinessEngine.calculateBusinessWeek(s, activeBiz, false)
    val totalAllProfit = s.ownedBusinesses.sumOf { it.lastPnL?.netProfit ?: 0L }
    val dayProgress = BusinessEngine.getDayProgressFraction(s)
    val isNight = BusinessEngine.isNightTimeInGame(s)
    val seasonNow = BusinessEngine.getCurrentSeason(s)
    val econNow = BusinessEngine.getEconomy(s)
    val standing = BusinessEngine.getWorldEmpireStanding(s)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        LiveAmbientBackdrop()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(BgPanel, BgPanel.copy(alpha = 0.97f))
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    // Header with World Rank & Live Cash Delta
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.companyName,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${s.playerName} • World #${standing.worldRank} • ${1 + s.unlockedCities.size} Cities • ${s.unlockedWorldZoneIds.size} Global Hubs • Wk ${s.week}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                        FloatingCashDeltaBadge(
                            delta = vm.lastCashDelta,
                            sequence = vm.deltaSequence
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    // Stage, CIBIL & Season/Market Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${standing.rankTitle} • CIBIL ${s.cibilScore}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, BorderGold)
                            ) {
                                Text(
                                    text = seasonNow.name.substringBefore(" ("),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldChampagne,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SkyInfo.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, SkyInfo.copy(alpha = 0.38f))
                            ) {
                                Text(
                                    text = econNow.name,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyInfo,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Live Clock Badge
                    LiveGameClockBadge(
                        dayNumber = s.totalDays,
                        timeOfDayText = BusinessEngine.formatInGameTimeOfDay(s),
                        countdownText = BusinessEngine.formatRealCountdownToNextDay(s),
                        dayProgress = dayProgress,
                        isNight = isNight,
                        isRunning = s.isLiveClockRunning,
                        onToggleClock = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            vm.toggleLiveClock()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Time Controls: +1 Day | +1 Week | +1 Month
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        OutlinedButton(
                            onClick = { vm.advanceDay() },
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp),
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp), tint = TextPrimary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("+1 Day", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        Button(
                            onClick = { vm.advanceWeek() },
                            modifier = Modifier
                                .weight(1.15f)
                                .height(34.dp),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = BgDark),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+1 Week", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = { vm.advanceMonth() },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(34.dp),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+1 Month", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Core KPI Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        AnimatedStatTile(
                            label = "Bank Cash",
                            amount = s.cash,
                            valueColor = if (s.cash >= 0) EmeraldBright else RedLoss,
                            modifier = Modifier.weight(1f)
                        )
                        AnimatedStatTile(
                            label = "Wk Profit",
                            amount = totalAllProfit,
                            valueColor = if (totalAllProfit >= 0) EmeraldBright else RedLoss,
                            modifier = Modifier.weight(1f)
                        )
                        AnimatedStatTile(
                            label = "Udhaar",
                            amount = s.udhaarReceivable,
                            valueColor = GoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        AnimatedStatTile(
                            label = "Net Worth",
                            amount = BusinessEngine.getNetWorth(s),
                            valueColor = SkyInfo,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    LiveMarketTickerMarquee(
                        ipoState = s.ipoState,
                        treasuryPrices = s.treasuryPrices,
                        onClickTicker = { selectedTab = 5 }
                    )

                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = EmeraldBright,
                        edgePadding = 0.dp,
                        divider = { HorizontalDivider(color = BorderSlate) }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedTab = index
                                },
                                text = {
                                    Text(
                                        text = title,
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedTab == index) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (selectedTab == index) EmeraldBright else TextMuted
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(170))
                },
                label = "empire_tab_transition",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { currentTab ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "ach_banner") {
                        AnimatedVisibility(
                            visible = s.latestUnlockedAchievement != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            s.latestUnlockedAchievement?.let { ach ->
                                AchievementUnlockCard(ach) { vm.dismissAchievementBanner() }
                            }
                        }
                    }

                    item(key = "time_jump_banner") {
                        AnimatedVisibility(
                            visible = s.lastTimeJumpReport != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            s.lastTimeJumpReport?.let { rep ->
                                TimeJumpReportCard(rep) { vm.dismissTimeJumpReport() }
                            }
                        }
                    }

                    item(key = "active_event_banner") {
                        AnimatedVisibility(
                            visible = s.activeEvent != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            s.activeEvent?.let { evt ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF211A0E)),
                                    border = BorderStroke(1.6.dp, GoldAccent)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                                                Text("DECISION NEEDED", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                            }
                                            Surface(shape = RoundedCornerShape(50), color = GoldAccent.copy(alpha = 0.20f)) {
                                                Text(evt.category, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldChampagne, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                            }
                                        }
                                        if (s.activeEventSituationLabel.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(s.activeEventSituationLabel, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                                        }
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(evt.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(evt.description, fontSize = 12.5.sp, color = GoldChampagne.copy(alpha = 0.90f))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        evt.choices.forEachIndexed { idx, ch ->
                                            Button(
                                                onClick = { vm.resolveEvent(idx) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = if (idx == 0) {
                                                    ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                                } else {
                                                    ButtonDefaults.buttonColors(containerColor = BgCardElevated, contentColor = TextPrimary)
                                                }
                                            ) {
                                                Text(ch.label, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedButton(
                                            onClick = { vm.consultAdvisorForNewScenario() },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(9.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = SkyInfo)
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text("Ask Advisor for Another Option (₹1,000)", fontSize = 11.5.sp, color = SkyInfo)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (currentTab) {
                        0 -> {
                            // TAB 1: EMPIRE HQ (ROAD TO WORLD NO. 1 + PORTFOLIO RADAR + CHECK-IN + ADVISOR + CHARTS)
                            item(key = "hq_world_rank_card") {
                                SectionCard(
                                    title = "Road to World No. 1 Businessman",
                                    badge = "World Rank #${standing.worldRank}",
                                    badgeColor = if (standing.isWorldNo1) EmeraldBright else GoldAccent,
                                    subtitle = "Start small in one town, grow into a multi-city brand, and expand into global hubs to rule the world.",
                                    accentBorder = true
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("World Rank", "#${standing.worldRank}", if (standing.isWorldNo1) EmeraldBright else GoldAccent, Modifier.weight(1f))
                                        StatTile("Global Share", String.format(Locale.US, "%.2f%%", standing.globalSharePct), SkyInfo, Modifier.weight(1f))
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

                            item(key = "hq_portfolio_radar_card") {
                                val summaries = BusinessEngine.getPortfolioHealthSummaries(s)
                                SectionCard(
                                    title = "Portfolio Health & Action Radar",
                                    badge = "${summaries.size} ${if (summaries.size == 1) "Business" else "Businesses"}",
                                    badgeColor = EmeraldBright,
                                    subtitle = "See how every business you own is performing and what action to take next.",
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
                                                            "Lvl ${itemSummary.biz.level} • ${itemSummary.biz.branches} Br • Health ${itemSummary.healthScore}/100",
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
                                                        selectedTab = 1
                                                    },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Open Business Details & Controls →", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val goalStatus = BusinessEngine.getCurrentBusinessGoal(s)
                            if (goalStatus != null) {
                                item(key = "hq_goal_card") {
                                    LiveGoalProgressCard(goalStatus) { vm.claimCurrentGoal() }
                                }
                            }

                            item(key = "hq_routine_card") {
                                val rt = s.routineTracker
                                val checkedToday = rt.lastCheckinDay == s.totalDays
                                SectionCard(
                                    title = "Daily Founder Check-In & Tune-Up",
                                    badge = "Streak ${rt.streakDays}d",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Log your daily check-in for a cash bonus and stress relief, or service shop equipment."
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
                                            Text("Tune-Up (₹3.5K • +0.08★)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                        }
                                    }
                                }
                            }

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

                        1 -> {
                            // TAB 2: MY BUSINESSES (FULL DETAILS, STEP-BY-STEP WORKING & LIVE CONTROLS)
                            item(key = "biz_picker_card") {
                                SectionCard(
                                    title = "Your Active Businesses",
                                    badge = "${s.ownedBusinesses.size} Owned",
                                    badgeColor = SkyInfo,
                                    subtitle = "Select a business to view complete details, step-by-step working, and controls.",
                                    accentBorder = true
                                ) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(s.ownedBusinesses) { _, bizItem ->
                                            val bizTpl = BusinessEngine.getTemplate(bizItem.id)
                                            FilterChip(
                                                selected = bizItem.id == activeBiz.id,
                                                onClick = { vm.selectActiveBusiness(bizItem.id) },
                                                label = { Text("${bizTpl.name} (Lvl ${bizItem.level})") }
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "biz_live_status_card") {
                                val isProfitable = pnl.netProfit >= 0L
                                val bridge = activeBiz.lastCashBridge
                                val totalDemandBonusPct = ((BusinessEngine.getCityDemandMultiplier(s) - 1.0) * 100.0).roundToInt()
                                val seasonDemPct = (seasonNow.demandMult * 100.0).roundToInt()
                                val dailyGross = (pnl.grossSales / 7.0).roundToLong()
                                val dailyNetPat = (pnl.netProfit / 7.0).roundToLong()

                                SectionCard(
                                    title = "${activeTpl.name} — Live Status",
                                    badge = if (isProfitable) "Profitable" else "Loss Making",
                                    badgeColor = if (isProfitable) EmeraldBright else RedLoss,
                                    subtitle = "${activeTpl.sector} • Level ${activeBiz.level} • ${activeBiz.branches} ${if (activeBiz.branches == 1) "Branch" else "Branches"}",
                                    accentBorder = true
                                ) {
                                    LiveCitySkylineBanner(
                                        cityName = s.cityName,
                                        activeBizName = activeTpl.name,
                                        branchCount = activeBiz.branches,
                                        dailyCustomers = pnl.actualDailyCustomers,
                                        dayProgress = dayProgress,
                                        isNight = isNight,
                                        isFlashSaleActive = activeBiz.flashSaleDaysRemaining > 0
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Daily Buyers", "${pnl.actualDailyCustomers} / day", TextPrimary, Modifier.weight(1f))
                                        StatTile("Est. Daily Sales", BusinessEngine.formatINR(dailyGross), SkyInfo, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Est. Daily Profit", BusinessEngine.formatINR(dailyNetPat), if (dailyNetPat >= 0L) EmeraldBright else RedLoss, Modifier.weight(1f))
                                        StatTile("Weekly Profit", BusinessEngine.formatINR(pnl.netProfit), if (pnl.netProfit >= 0L) EmeraldBright else RedLoss, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    UnitEconomicsBreakdownBar(pnl = pnl)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    LedgerRow("Capacity Used", "${pnl.actualDailyCustomers} / ${pnl.maxCapacity} (${pnl.capacityPct}%)", if (pnl.capacityPct >= 85) GoldAccent else EmeraldBright)
                                    LedgerRow("Customer Rating", String.format(Locale.US, "★ %.2f / 5.00", activeBiz.rating), GoldChampagne)
                                    LedgerRow("Price vs. Unit Cost", "${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} vs. ${BusinessEngine.formatINR(pnl.unitCost.toLong())} (${String.format(Locale.US, "%.1f%%", pnl.grossMarginPct)} GM)", EmeraldBright)
                                    LedgerRow("Break-Even Weekly Sales", "${BusinessEngine.formatINR(pnl.breakEvenWeeklySales)} / wk", GoldAccent)
                                    LedgerRow("Season & Market", "${seasonNow.name.substringBefore(" (")} (${seasonDemPct}% dem) • ${econNow.name}", SkyInfo)
                                    LedgerRow("City + World Demand Bonus", "+$totalDemandBonusPct% buyers", EmeraldBright)
                                    LedgerRow("Udhaar Credit Share", "${activeBiz.udhaarPercent}% (${BusinessEngine.formatINR(pnl.newUdhaarGiven)}/wk new credit)", GoldAccent)
                                    if (bridge != null) {
                                        LedgerRow("Net Cash Impact", BusinessEngine.formatINR(bridge.netCashImpact), if (bridge.netCashImpact >= 0L) EmeraldBright else RedLoss, bold = true)
                                    }
                                }
                            }

                            item(key = "biz_controls_card") {
                                val upgradeCost = (activeTpl.setupCost * 0.65 * activeBiz.level).roundToLong()
                                val branchCost = (activeTpl.setupCost * 0.85 * activeBiz.branches).roundToLong()
                                val bulkCost = activeTpl.baseUnitCost.toLong() * activeTpl.baseDailyCustomers.toLong() * 14L
                                val flashCost = max(1_500L, (activeTpl.setupCost * 0.08).roundToLong())

                                SectionCard(
                                    title = "Daily Controls & Scaling",
                                    badge = "Live Effect",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Tune price, quality, ads, and Udhaar or expand this business."
                                ) {
                                    Text("Selling Price: ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} (${(activeBiz.priceMultiplier * 100).roundToInt()}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(value = activeBiz.priceMultiplier, onValueChange = { vm.updateBusinessControls(priceMult = it) }, valueRange = 0.60f..1.80f)

                                    Text("Quality Level: ${(activeBiz.qualityMultiplier * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(value = activeBiz.qualityMultiplier, onValueChange = { vm.updateBusinessControls(qualityMult = it) }, valueRange = 0.75f..1.40f)

                                    Text("Weekly Marketing: ${BusinessEngine.formatINR(activeBiz.weeklyMarketing)}/wk", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(value = activeBiz.weeklyMarketing.toFloat(), onValueChange = { vm.updateBusinessControls(marketing = (it / 500f).roundToLong() * 500L) }, valueRange = 0f..50_000f)

                                    Text("Udhaar Credit Share: ${activeBiz.udhaarPercent}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(value = activeBiz.udhaarPercent.toFloat(), onValueChange = { vm.updateBusinessControls(udhaarPct = it.roundToInt()) }, valueRange = 0f..50f)

                                    Button(onClick = { vm.upgradeBusinessCapacity() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Upgrade to Level ${activeBiz.level + 1} (${BusinessEngine.formatINR(upgradeCost)})")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = { vm.openNewBranch() },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                    ) {
                                        Text("Open Branch #${activeBiz.branches + 1} (${BusinessEngine.formatINR(branchCost)})", fontWeight = FontWeight.ExtraBold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(onClick = { vm.startFlashSale() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text(
                                            if (activeBiz.flashSaleDaysRemaining > 0)
                                                "Flash Offer Active (+25% Buyers • ${activeBiz.flashSaleDaysRemaining}d left)"
                                            else
                                                "Start 3-Day Flash Offer (${BusinessEngine.formatINR(flashCost)} • +25% Buyers)"
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(onClick = { vm.buyBulkInventory() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text(
                                            if (activeBiz.bulkStockDiscountWeeks > 0)
                                                "Bulk Stock Active (${activeBiz.bulkStockDiscountWeeks} wks left)"
                                            else
                                                "Buy Bulk Stock (${BusinessEngine.formatINR(bulkCost)} • 10% Lower Cost)"
                                        )
                                    }
                                }
                            }

                            item(key = "biz_complete_guide_card") {
                                SectionCard(
                                    title = "Complete Business Details & Step-by-Step Working",
                                    badge = "Full Guide",
                                    badgeColor = SkyInfo,
                                    subtitle = "Working hours, inputs, permits, daily steps, and tips for ${activeTpl.name}."
                                ) {
                                    Text("OVERVIEW", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                    Text(activeTpl.tagline, fontSize = 12.sp, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("WORKING HOURS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                    Text(activeTpl.workingHours, fontSize = 12.sp, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("KEY RAW MATERIALS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    Text(activeTpl.keyRawMaterials, fontSize = 11.5.sp, color = TextMuted)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("PER-ORDER COST & MARGIN", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                    Text(activeTpl.unitBreakdownNote, fontSize = 11.5.sp, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("REQUIRED PERMITS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldChampagne)
                                    Text(activeTpl.requiredPermitsNote, fontSize = 11.5.sp, color = TextMuted)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text("STEP-BY-STEP WORKING", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    activeTpl.blueprint.forEach { step ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(step.stepLabel, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                                Text(step.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text(step.description, fontSize = 11.5.sp, color = TextMuted)
                                            }
                                        }
                                    }

                                    if (activeTpl.realLifeTips.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("TIPS FOR STEADY PROFIT", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                        activeTpl.realLifeTips.forEach { tip ->
                                            Text("• $tip", fontSize = 11.5.sp, color = TextPrimary, modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // TAB 3: WORLD EMPIRE (GLOBAL HUBS + EMPIRE DIRECTIVES + CITIES + WAREHOUSES + FRANCHISES + NEW BUSINESSES)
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

                            item(key = "world_wh_fr_card") {
                                val royToday = BusinessEngine.getFranchiseDailyRoyalty(s)
                                SectionCard(
                                    title = "Warehouses & Franchise Deals",
                                    badge = "+${BusinessEngine.formatINR(royToday)}/d Royalty",
                                    badgeColor = GoldAccent
                                ) {
                                    GameCatalog.warehouseTiers.forEach { wh ->
                                        val isUnlocked = wh.id in s.unlockedWarehouseIds
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${wh.name} (${wh.capacityTag})", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                                    Text("${wh.description} • Hold: ${BusinessEngine.formatINR(wh.weeklyHoldCost)}/wk", fontSize = 11.sp, color = TextMuted)
                                                }
                                                if (isUnlocked) {
                                                    Text("ACTIVE ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                } else {
                                                    Button(onClick = { vm.toggleWarehouseTier(wh.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                                        Text(BusinessEngine.formatINR(wh.setupCost), fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    GameCatalog.franchiseDeals.forEach { deal ->
                                        val signed = deal.id in s.activeFranchiseIds
                                        val hasBiz = s.ownedBusinesses.any { it.id == deal.requiredBizId }
                                        val repOk = s.founder.reputation >= deal.minReputation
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
                                                    Text(deal.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                    Text("+${BusinessEngine.formatINR(deal.dailyRoyalty)}/d", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                }
                                                Text("${deal.partnerCity} • Fee: +${BusinessEngine.formatINR(deal.upfrontFee)} • Needs ${deal.minReputation} Rep", fontSize = 11.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(5.dp))
                                                Button(
                                                    onClick = { vm.launchFranchisePartner(deal.id) },
                                                    enabled = !signed && hasBiz && repOk,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        when {
                                                            signed -> "Franchise Active ✓"
                                                            !hasBiz -> "Own ${BusinessEngine.getTemplate(deal.requiredBizId).name} First"
                                                            !repOk -> "Need ${deal.minReputation} Reputation"
                                                            else -> "Sign Franchise (+${BusinessEngine.formatINR(deal.upfrontFee)} Fee)"
                                                        },
                                                        fontSize = 11.sp
                                                    )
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
                                                selectedTab = 1
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("View in My Businesses")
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

                        3 -> {
                            // TAB 4: ACCOUNTS & CASH (P&L + CASH BRIDGE + BALANCE SHEET + TAX + AUDIT + CASH BOOK)
                            item(key = "acc_pnl_card") {
                                SectionCard(
                                    title = "Weekly Profit & Loss Statement (P&L)",
                                    badge = "${pnl.weeklyUnits} orders/wk",
                                    subtitle = "Shows sales, costs, rent, wages, GST, loan interest, and net profit for ${activeTpl.name}.",
                                    accentBorder = true
                                ) {
                                    Text("1. SALES", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Cash & UPI Sales", BusinessEngine.formatINR(pnl.cashUpiSales), EmeraldBright)
                                    LedgerRow("Udhaar Credit Sales", BusinessEngine.formatINR(pnl.newUdhaarGiven), GoldAccent)
                                    LedgerRow("Total Gross Sales", BusinessEngine.formatINR(pnl.grossSales), bold = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("2. DIRECT STOCK & SPOILAGE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Raw Materials & Stock", "-${BusinessEngine.formatINR(pnl.cogs)}")
                                    LedgerRow("Spoilage & Wastage", "-${BusinessEngine.formatINR(pnl.spoilage)}")
                                    LedgerRow(String.format(Locale.US, "Gross Profit (%.1f%%)", pnl.grossMarginPct), BusinessEngine.formatINR(pnl.grossProfit), EmeraldBright, bold = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("3. RUNNING COSTS & GST", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Staff Wages", "-${BusinessEngine.formatINR(pnl.allocatedWages)}")
                                    if (pnl.staffPfEsic > 0L) {
                                        LedgerRow("Staff EPF & ESIC", "-${BusinessEngine.formatINR(pnl.staffPfEsic)}")
                                    }
                                    LedgerRow("Rent", "-${BusinessEngine.formatINR(pnl.rent)}")
                                    LedgerRow("Power, Fuel & Utilities", "-${BusinessEngine.formatINR(pnl.utilities)}")
                                    LedgerRow("Marketing", "-${BusinessEngine.formatINR(pnl.marketing)}")
                                    LedgerRow("Maintenance & Holding", "-${BusinessEngine.formatINR(pnl.maintenance)}")
                                    LedgerRow("POS / Payment / App Fees", "-${BusinessEngine.formatINR(pnl.platformAndPosFees)}")
                                    LedgerRow("Net GST Payable", "-${BusinessEngine.formatINR(pnl.netGstPayable)}")
                                    LedgerRow("EBITDA", BusinessEngine.formatINR(pnl.ebitda), SkyInfo, bold = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("4. DEPRECIATION, INTEREST & INCOME TAX", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Equipment Depreciation", "-${BusinessEngine.formatINR(pnl.equipmentDepreciation)}")
                                    LedgerRow("Loan Interest", "-${BusinessEngine.formatINR(pnl.allocatedInterest)}")
                                    LedgerRow("Profit Before Tax", BusinessEngine.formatINR(pnl.profitBeforeTax), bold = true)
                                    LedgerRow("Income Tax Provision", "-${BusinessEngine.formatINR(pnl.incomeTaxProvision)}")
                                    LedgerRow(
                                        String.format(Locale.US, "NET PROFIT AFTER TAX (₹%.1f/order)", pnl.netProfitPerOrder),
                                        BusinessEngine.formatINR(pnl.netProfit),
                                        valueColor = if (pnl.netProfit >= 0) EmeraldBright else RedLoss,
                                        bold = true,
                                        highlightBg = true
                                    )
                                }
                            }

                            item(key = "acc_cash_bridge_card") {
                                val bridge = activeBiz.lastCashBridge
                                SectionCard(
                                    title = "Bank Cash vs. Profit Bridge",
                                    badge = "Cash Flow",
                                    badgeColor = SkyInfo,
                                    subtitle = "Explains why bank cash moves differently from accounting profit."
                                ) {
                                    if (bridge != null) {
                                        LedgerRow("Net Profit After Tax", BusinessEngine.formatINR(bridge.netProfit))
                                        LedgerRow("Add Back Depreciation", "+${BusinessEngine.formatINR(bridge.addBackDepreciation)}", SkyInfo)
                                        LedgerRow("New Udhaar Given", BusinessEngine.formatINR(bridge.lessNewUdhaar), GoldAccent)
                                        LedgerRow("Old Udhaar Collected", "+${BusinessEngine.formatINR(bridge.udhaarCollected)}", EmeraldBright)
                                        LedgerRow(
                                            "Net Cash Effect",
                                            BusinessEngine.formatINR(bridge.netCashImpact),
                                            valueColor = if (bridge.netCashImpact >= 0) EmeraldBright else RedLoss,
                                            bold = true,
                                            highlightBg = true
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = { vm.collectUdhaarManually() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Collect Pending Udhaar (${BusinessEngine.formatINR(s.udhaarReceivable)})")
                                    }
                                }
                            }

                            item(key = "acc_balance_sheet_card") {
                                val bs = BusinessEngine.calculateBalanceSheet(s)
                                val (bLoan, wPay, supCred) = BusinessEngine.getLiabilitiesBreakdown(s)
                                SectionCard(
                                    title = "Company Balance Sheet",
                                    badge = "Net Worth = Assets − Debt",
                                    badgeColor = GoldAccent,
                                    subtitle = "Net Worth can be negative if loans and supplier dues are higher than total assets."
                                ) {
                                    Text("ASSETS (WHAT YOU OWN)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                    LedgerRow("Bank Cash", BusinessEngine.formatINR(bs.bankCash), if (bs.bankCash >= 0) EmeraldBright else RedLoss)
                                    LedgerRow("Customer Udhaar", BusinessEngine.formatINR(bs.customerUdhaar), GoldAccent)
                                    LedgerRow("Stock Inventory", BusinessEngine.formatINR(bs.inventoryOnHand))
                                    LedgerRow("Shop & Equipment (Net)", BusinessEngine.formatINR(bs.fixedAssetsNet))
                                    LedgerRow("City, World Hubs, Stocks & Personal Assets", BusinessEngine.formatINR(bs.cityHubsAndStocks))
                                    LedgerRow("TOTAL ASSETS", BusinessEngine.formatINR(bs.totalAssets), SkyInfo, bold = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("LIABILITIES (WHAT YOU OWE)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RedLoss)
                                    LedgerRow("Bank Loans", "-${BusinessEngine.formatINR(bLoan)}", RedLoss)
                                    LedgerRow("Unpaid Wholesaler Bills", "-${BusinessEngine.formatINR(wPay)}", GoldAccent)
                                    LedgerRow("Supplier Credit Lines Owed", "-${BusinessEngine.formatINR(supCred)}", GoldAccent)
                                    LedgerRow("TOTAL LIABILITIES", "-${BusinessEngine.formatINR(bs.totalLiabilities)}", bold = true)
                                    LedgerRow(
                                        "OWNER NET WORTH",
                                        BusinessEngine.formatINR(bs.ownerNetEquity),
                                        valueColor = if (bs.ownerNetEquity >= 0) EmeraldBright else RedLoss,
                                        bold = true,
                                        highlightBg = true
                                    )
                                }
                            }

                            item(key = "acc_tax_audit_card") {
                                val tt = s.taxTracker
                                val daysSinceTax = s.totalDays - tt.lastAdvanceTaxDay
                                val canFileTax = tt.lastAdvanceTaxDay == 0L || daysSinceTax >= 14L
                                val readiness = BusinessEngine.getAuditReadinessScore(s)
                                SectionCard(
                                    title = "Advance Tax & Books Audit",
                                    badge = "$readiness% Audit Ready",
                                    badgeColor = EmeraldBright,
                                    subtitle = "File advance tax and run audits to keep clean records and raise CIBIL."
                                ) {
                                    Button(
                                        onClick = { vm.payAdvanceTaxBundle() },
                                        enabled = canFileTax,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(9.dp)
                                    ) {
                                        Text(
                                            if (canFileTax) "File Advance Tax (₹15,000 • +6 CIBIL)"
                                            else "Next Advance Tax in ${14L - daysSinceTax}d",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { vm.runAuditCheck(isDeepCaAudit = false) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(9.dp)) {
                                            Text("Quick Check (₹1.5K)", fontSize = 11.5.sp)
                                        }
                                        Button(
                                            onClick = { vm.runAuditCheck(isDeepCaAudit = true) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(9.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                        ) {
                                            Text("CA Audit (₹4.5K)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }

                            item(key = "acc_txn_book_card") {
                                var filterMode by remember { mutableIntStateOf(0) }
                                val filteredTxns = when (filterMode) {
                                    1 -> s.cashTransactions.filter { it.isInflow }
                                    2 -> s.cashTransactions.filter { !it.isInflow }
                                    else -> s.cashTransactions
                                }
                                SectionCard(
                                    title = "Cash Transaction Book",
                                    badge = "${filteredTxns.size} Entries",
                                    badgeColor = SkyInfo,
                                    subtitle = "Every money inflow (+₹) and outflow (-₹) recorded by day."
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(selected = filterMode == 0, onClick = { filterMode = 0 }, label = { Text("All", fontSize = 11.sp) })
                                        FilterChip(selected = filterMode == 1, onClick = { filterMode = 1 }, label = { Text("Inflows (+₹)", fontSize = 11.sp) })
                                        FilterChip(selected = filterMode == 2, onClick = { filterMode = 2 }, label = { Text("Outflows (-₹)", fontSize = 11.sp) })
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    filteredTxns.take(20).forEach { txn ->
                                        val amtColor = if (txn.isInflow) EmeraldBright else RedLoss
                                        val signPrefix = if (txn.isInflow) "+" else ""
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Day ${txn.dayNumber} • ${txn.category}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                                    Text(txn.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                    Text(txn.detail, fontSize = 11.sp, color = TextMuted)
                                                }
                                                Text(
                                                    "$signPrefix${BusinessEngine.formatINR(txn.amountDelta)}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = amtColor
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        4 -> {
                            // TAB 5: TEAM & PERMITS (STAFF + WELFARE + GRANTS + LICENSES)
                            item(key = "team_staff_card") {
                                val staffSum = BusinessEngine.getStaffSummary(s)
                                SectionCard(
                                    title = "Hire & Manage Staff",
                                    badge = "${staffSum.count} Staff • ${BusinessEngine.formatINR(staffSum.totalWages)}/wk",
                                    subtitle = "Staff increase daily shop capacity, support sales, and reduce your workload.",
                                    accentBorder = true
                                ) {
                                    GameCatalog.staffRoles.forEach { role ->
                                        val qty = s.staffCounts[role.id] ?: 0
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${role.title} ($qty)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                                    Text("${role.description} Wage: ${BusinessEngine.formatINR(role.weeklyWage)}/wk", fontSize = 11.5.sp, color = TextMuted)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Button(onClick = { vm.hireStaff(role.id) }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                                        Text("+ Hire", fontSize = 12.sp)
                                                    }
                                                    if (qty > 0) {
                                                        OutlinedButton(onClick = { vm.releaseStaff(role.id) }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                                            Text("-", fontSize = 12.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "team_welfare_card") {
                                SectionCard(
                                    title = "Staff Welfare Programs",
                                    badge = "${s.activeWelfareIds.size} Active",
                                    badgeColor = SkyInfo,
                                    subtitle = "Meals, bus pass, and health support keep your team strong and cut stress."
                                ) {
                                    GameCatalog.staffWelfarePrograms.forEach { wp ->
                                        val isOn = wp.id in s.activeWelfareIds
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(wp.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                                    Text("${wp.description} (+${wp.capacityGain} cap, -${wp.stressDropWeekly} stress/wk, ${BusinessEngine.formatINR(wp.weeklyCost)}/wk)", fontSize = 11.sp, color = TextMuted)
                                                }
                                                OutlinedButton(onClick = { vm.toggleWelfareProgram(wp.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                                    Text(if (isOn) "Active ✓" else "Enable", fontSize = 11.sp, color = if (isOn) EmeraldBright else GoldAccent)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "team_grants_card") {
                                val compScore = BusinessEngine.getComplianceScore(s)
                                SectionCard(
                                    title = "Government MSME Grants",
                                    badge = "Compliance $compScore%",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Higher license compliance unlocks periodic government grants."
                                ) {
                                    GameCatalog.govtSchemeGrants.forEach { gr ->
                                        val lastDay = s.claimedGrantDays[gr.id] ?: -999L
                                        val elapsed = s.totalDays - lastDay
                                        val onCooldown = elapsed < gr.cooldownDays
                                        val eligible = compScore >= gr.minComplianceScore && !onCooldown
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(gr.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                    Text("+${BusinessEngine.formatINR(gr.grantAmount)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                }
                                                Text("${gr.bodyTag} • Every ${gr.cooldownDays}d • ${gr.description}", fontSize = 11.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Button(
                                                    onClick = { vm.claimGovtSchemeGrant(gr.id) },
                                                    enabled = eligible,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        when {
                                                            compScore < gr.minComplianceScore -> "Needs ${gr.minComplianceScore}% License Score"
                                                            onCooldown -> "Next Claim in ${gr.cooldownDays - elapsed}d"
                                                            else -> "Claim Grant (+${BusinessEngine.formatINR(gr.grantAmount)})"
                                                        },
                                                        fontSize = 11.5.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "team_licenses_card") {
                                val compScore = BusinessEngine.getComplianceScore(s)
                                SectionCard(
                                    title = "Licenses & Permits",
                                    badge = "Score $compScore%",
                                    badgeColor = GoldAccent
                                ) {
                                    AnimatedMetricBar(progress = compScore / 100f, barColor = GoldAccent)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    GameCatalog.licenses.forEach { lic ->
                                        val active = s.licenses.contains(lic.id)
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(lic.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                                    Text(lic.description, fontSize = 11.5.sp, color = TextMuted)
                                                }
                                                if (active) {
                                                    Text("APPROVED", color = EmeraldBright, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                                } else {
                                                    Button(onClick = { vm.obtainLicense(lic.id) }) {
                                                        Text(BusinessEngine.formatINR(lic.cost), fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        5 -> {
                            // TAB 6: BANK, IPO & FOUNDER
                            item(key = "bank_loans_card") {
                                val weeklyInterest = (s.totalDebt * (s.loanInterestRate / 52.0)).roundToLong()
                                SectionCard(
                                    title = "CIBIL & Bank Loans",
                                    badge = "Debt: ${BusinessEngine.formatINR(s.totalDebt)}",
                                    badgeColor = if (s.totalDebt > 0) RedLoss else EmeraldBright,
                                    accentBorder = true
                                ) {
                                    LiveCibilGaugeBar(cibilScore = s.cibilScore, interestRate = s.loanInterestRate)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Loan Balance", BusinessEngine.formatINR(s.totalDebt), RedLoss, Modifier.weight(1f))
                                        StatTile("Weekly Interest", "${BusinessEngine.formatINR(weeklyInterest)}/wk", modifier = Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(onClick = { vm.takeLoan(50_000L) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Take ₹50,000 Mudra Loan")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(onClick = { vm.takeLoan(250_000L) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Take ₹2.50 Lakh Business Loan")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { vm.repayLoan(25_000L) }, modifier = Modifier.weight(1f)) { Text("Pay ₹25K", fontSize = 12.sp) }
                                        OutlinedButton(onClick = { vm.repayLoan(100_000L) }, modifier = Modifier.weight(1f)) { Text("Pay ₹1L", fontSize = 12.sp) }
                                        OutlinedButton(onClick = { vm.repayLoan(Long.MAX_VALUE) }, modifier = Modifier.weight(1f)) { Text("Pay Full", fontSize = 12.sp) }
                                    }
                                }
                            }

                            item(key = "bank_fd_card") {
                                val fdTotal = BusinessEngine.getFixedDepositTotalValue(s)
                                SectionCard(
                                    title = "Bank Fixed Deposits",
                                    badge = "FDs: ${BusinessEngine.formatINR(fdTotal)}",
                                    badgeColor = EmeraldBright
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { vm.bookFixedDeposit(25_000L, 14) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(9.dp)) {
                                            Text("₹25K • 14d (7.0%)", fontSize = 11.sp)
                                        }
                                        Button(
                                            onClick = { vm.bookFixedDeposit(100_000L, 30) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(9.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                        ) {
                                            Text("₹1L • 30d (7.75%)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    if (s.fixedDeposits.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        s.fixedDeposits.forEach { fd ->
                                            val daysLeft = max(0L, fd.maturityDay - s.totalDays)
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp),
                                                shape = RoundedCornerShape(9.dp),
                                                color = BgCard,
                                                border = BorderStroke(1.dp, BorderSlate)
                                            ) {
                                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(fd.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                                        Text("Principal: ${BusinessEngine.formatINR(fd.principal)} • Matures in ${daysLeft}d", fontSize = 11.sp, color = EmeraldBright)
                                                    }
                                                    OutlinedButton(onClick = { vm.breakFixedDepositEarly(fd.id) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                                        Text("Break", fontSize = 11.sp, color = GoldAccent)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "bank_ipo_card") {
                                val ipo = s.ipoState
                                SectionCard(
                                    title = "Stock Market IPO",
                                    badge = if (ipo.isListed) ipo.tickerSymbol else "Private",
                                    badgeColor = if (ipo.isListed) EmeraldBright else GoldAccent
                                ) {
                                    if (ipo.isListed) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatTile("Share Price", BusinessEngine.formatPrice(ipo.sharePrice), EmeraldBright, Modifier.weight(1f))
                                            StatTile("Market Cap", BusinessEngine.formatINR(BusinessEngine.getMarketCap(s)), GoldAccent, Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = { vm.issueSecondaryShares() }, modifier = Modifier.weight(1f)) { Text("Issue Shares", fontSize = 11.5.sp) }
                                            OutlinedButton(onClick = { vm.buyBackShares() }, modifier = Modifier.weight(1f)) { Text("Buy Back", fontSize = 11.5.sp) }
                                        }
                                    } else {
                                        Button(onClick = { vm.launchIpo(isMainboard = false) }, modifier = Modifier.fillMaxWidth()) {
                                            Text("Launch SME IPO (₹15L+ Net Worth)", fontSize = 12.sp)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = { vm.launchIpo(isMainboard = true) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                        ) {
                                            Text("Launch Main NSE/BSE IPO (₹50L+ Net Worth)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }

                            item(key = "bank_founder_backup_card") {
                                val context = LocalContext.current
                                val f = s.founder
                                var saveCodeInput by remember { mutableStateOf("") }
                                SectionCard(
                                    title = "Founder Health & Save Backup",
                                    badge = "Age ${f.age}",
                                    accentBorder = true
                                ) {
                                    LedgerRow("Health / Stress", "${f.health}/100 • Stress ${f.stress}/100")
                                    LedgerRow("Reputation / Personal Assets", "${f.reputation}/100 • ${BusinessEngine.formatINR(f.personalAssetsValue)}", GoldAccent)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = { vm.founderAction("rest") }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Take Rest Break (₹3,000 • -25 Stress)")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(onClick = { vm.founderAction("gold") }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Buy Gold / Index Savings (₹25,000)")
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = saveCodeInput,
                                        onValueChange = { saveCodeInput = it },
                                        label = { Text("Save Backup Code") },
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                val code = vm.exportSaveCode()
                                                saveCodeInput = code
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cb.setPrimaryClip(ClipData.newPlainText("BharatVyaparSave", code))
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Copy Code", fontSize = 12.sp) }
                                        OutlinedButton(onClick = { vm.importSaveCode(saveCodeInput) }, modifier = Modifier.weight(1f)) {
                                            Text("Load Code", fontSize = 12.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(onClick = { vm.resetToSetup() }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Start Brand New Game", color = RedLoss)
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}
