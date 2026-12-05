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
        "My Business",
        "Profit, Cash & Balance",
        "How It Works & Ops",
        "Cities & Ventures",
        "Staff & Licenses",
        "Bank, CIBIL & IPO",
        "Founder"
    )

    // Live clock: 2 real hours = 1 game day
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
                                colors = listOf(BgPanel, BgPanel.copy(alpha = 0.96f))
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    // Top Row: Company Title + Floating Cash Change
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.companyName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${s.playerName} • ${s.cityName} (${1 + s.unlockedCities.size} ${if (s.unlockedCities.isEmpty()) "City" else "Cities"}) • Wk ${s.week}, Yr ${s.year}",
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

                    // Stage & Market Season Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${BusinessEngine.getStageTitle(s)} • CIBIL ${s.cibilScore}",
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
                                    text = BusinessEngine.getCurrentSeason(s).name.substringBefore(" ("),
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
                                    text = BusinessEngine.getEconomy(s).name,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyInfo,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Live Animated City & Branch Skyline Scene
                    LiveCitySkylineBanner(
                        cityName = s.cityName,
                        activeBizName = activeTpl.name,
                        branchCount = activeBiz.branches,
                        dailyCustomers = pnl.actualDailyCustomers,
                        dayProgress = dayProgress,
                        isNight = isNight,
                        isFlashSaleActive = activeBiz.flashSaleDaysRemaining > 0
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Live 2h=1d Clock Gauge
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

                    // Time-Jump Buttons: +1 Day | +1 Week | +1 Month
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                vm.advanceDay()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(35.dp),
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("+1 Day", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                vm.advanceWeek()
                            },
                            modifier = Modifier
                                .weight(1.15f)
                                .height(35.dp),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = BgDark
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+1 Week", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                vm.advanceMonth()
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(35.dp),
                            shape = RoundedCornerShape(9.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = BgDark
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+1 Month", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 4 Animated KPI Tiles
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

                    // Live Stock Market Marquee
                    LiveMarketTickerMarquee(
                        ipoState = s.ipoState,
                        treasuryPrices = s.treasuryPrices,
                        onClickTicker = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTab = 5
                        }
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    // Live Cashflow Heartbeat Pulse Graph
                    LiveCashflowPulseGraph(
                        isProfitable = totalAllProfit >= 0L,
                        capacityPct = pnl.capacityPct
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
                    fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "tab_content_transition",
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
                    // Milestone Unlock Banner
                    item(key = "achievement_unlock_banner") {
                        AnimatedVisibility(
                            visible = s.latestUnlockedAchievement != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            s.latestUnlockedAchievement?.let { ach ->
                                AchievementUnlockCard(
                                    achievement = ach,
                                    onDismiss = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vm.dismissAchievementBanner()
                                    }
                                )
                            }
                        }
                    }

                    // 1-Week / 1-Month / Offline Summary Card
                    item(key = "time_jump_report") {
                        AnimatedVisibility(
                            visible = s.lastTimeJumpReport != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            s.lastTimeJumpReport?.let { report ->
                                TimeJumpReportCard(
                                    report = report,
                                    onDismiss = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vm.dismissTimeJumpReport()
                                    }
                                )
                            }
                        }
                    }

                    // Dynamic Situation-Adaptive Decision Card
                    item(key = "active_scenario_card") {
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
                                    Column(
                                        modifier = Modifier
                                            .background(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        GoldAccent.copy(alpha = 0.16f),
                                                        Color(0xFF1A140B)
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
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bolt,
                                                    contentDescription = null,
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "DECISION NEEDED",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = GoldAccent
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = GoldAccent.copy(alpha = 0.20f),
                                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
                                            ) {
                                                Text(
                                                    text = evt.category,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = GoldChampagne,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        if (s.activeEventSituationLabel.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = s.activeEventSituationLabel,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SkyInfo
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(
                                            text = evt.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = evt.description,
                                            fontSize = 12.5.sp,
                                            color = GoldChampagne.copy(alpha = 0.90f)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        evt.choices.forEachIndexed { idx, choice ->
                                            Button(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.resolveEvent(idx)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = if (idx == 0) {
                                                    ButtonDefaults.buttonColors(
                                                        containerColor = GoldAccent,
                                                        contentColor = BgDark
                                                    )
                                                } else {
                                                    ButtonDefaults.buttonColors(
                                                        containerColor = BgCardElevated,
                                                        contentColor = TextPrimary
                                                    )
                                                }
                                            ) {
                                                Text(
                                                    text = choice.label,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedButton(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                vm.consultAdvisorForNewScenario()
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(9.dp),
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = SkyInfo
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Ask Advisor for Another Option (₹1,000)",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SkyInfo
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (currentTab) {
                        0 -> {
                            // DEDICATED TAB 0: MY BUSINESS (COMPLETE LIVE HEALTH, NUMBERS & DETAILS)
                            if (s.ownedBusinesses.size > 1) {
                                item(key = "my_biz_selector_row") {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(s.ownedBusinesses) { _, bizItem ->
                                            val bizTpl = BusinessEngine.getTemplate(bizItem.id)
                                            FilterChip(
                                                selected = bizItem.id == activeBiz.id,
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    vm.selectActiveBusiness(bizItem.id)
                                                },
                                                label = { Text("${bizTpl.name} (Lvl ${bizItem.level} • ${bizItem.branches} Br)") }
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "my_biz_live_status_card") {
                                val isProfitable = pnl.netProfit >= 0L
                                val statusBadge = when {
                                    !isProfitable -> "LOSS ALERT"
                                    pnl.capacityPct >= 85 -> "NEAR FULL CAPACITY"
                                    else -> "HEALTHY & PROFITABLE"
                                }
                                val statusColor = when {
                                    !isProfitable -> RedLoss
                                    pnl.capacityPct >= 85 -> GoldAccent
                                    else -> EmeraldBright
                                }
                                val bridge = activeBiz.lastCashBridge
                                val cityBonusPct = ((BusinessEngine.getCityDemandMultiplier(s) - 1.0) * 100.0).roundToInt()
                                val seasonNow = BusinessEngine.getCurrentSeason(s)
                                val econNow = BusinessEngine.getEconomy(s)
                                val seasonDemPct = (seasonNow.demandMult * 100.0).roundToInt()
                                val dailyOrders = pnl.actualDailyCustomers
                                val dailyGross = (pnl.grossSales / 7.0).roundToLong()
                                val dailyNetPat = (pnl.netProfit / 7.0).roundToLong()

                                SectionCard(
                                    title = activeTpl.name,
                                    badge = statusBadge,
                                    badgeColor = statusColor,
                                    subtitle = "${activeTpl.sector} • ${s.cityName} • Level ${activeBiz.level} • ${activeBiz.branches} ${if (activeBiz.branches == 1) "Branch" else "Branches"}",
                                    accentBorder = true
                                ) {
                                    Text(
                                        text = if (isProfitable) {
                                            "Your business is generating positive net profit after all direct costs, staff wages, rent, GST, loan interest, and income tax."
                                        } else {
                                            "Your business is currently making a net loss because operating expenses + tax/interest exceed gross profit under current price, cost, or demand conditions."
                                        },
                                        fontSize = 12.sp,
                                        color = if (isProfitable) EmeraldBright else GoldChampagne
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Est. Daily Orders", "$dailyOrders / day", TextPrimary, Modifier.weight(1f))
                                        StatTile("Est. Daily Sales", BusinessEngine.formatINR(dailyGross), SkyInfo, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile(
                                            "Est. Daily Net PAT",
                                            BusinessEngine.formatINR(dailyNetPat),
                                            if (dailyNetPat >= 0L) EmeraldBright else RedLoss,
                                            Modifier.weight(1f)
                                        )
                                        StatTile(
                                            "Weekly Net PAT",
                                            BusinessEngine.formatINR(pnl.netProfit),
                                            if (pnl.netProfit >= 0L) EmeraldBright else RedLoss,
                                            Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    UnitEconomicsBreakdownBar(pnl = pnl)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text("HOW DEMAND & COSTS ARE AFFECTING THIS BUSINESS RIGHT NOW", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LedgerRow("Capacity Utilization", "${pnl.actualDailyCustomers} / ${pnl.maxCapacity} (${pnl.capacityPct}%)", if (pnl.capacityPct >= 85) GoldAccent else EmeraldBright)
                                    LedgerRow("Customer Rating", String.format(Locale.US, "★ %.2f / 5.00", activeBiz.rating), GoldChampagne)
                                    LedgerRow("Selling Price vs. Direct Cost", "${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} vs. ${BusinessEngine.formatINR(pnl.unitCost.toLong())} (${String.format(Locale.US, "%.1f%%", pnl.grossMarginPct)} GM)", EmeraldBright)
                                    LedgerRow("Break-Even Weekly Sales", "${BusinessEngine.formatINR(pnl.breakEvenWeeklySales)} / wk", GoldAccent)
                                    LedgerRow("Season & Market Multiplier", "${seasonNow.name.substringBefore(" (")} (${seasonDemPct}% dem) • ${econNow.name}", SkyInfo)
                                    LedgerRow("City Network Demand Bonus", "+$cityBonusPct% across ${1 + s.unlockedCities.size} city hub(s)", EmeraldBright)
                                    LedgerRow("Udhaar Credit Share", "${activeBiz.udhaarPercent}% credit sales (${BusinessEngine.formatINR(pnl.newUdhaarGiven)}/wk new Udhaar)", GoldAccent)
                                    if (bridge != null) {
                                        LedgerRow(
                                            "Net Cash Impact From This Venture",
                                            BusinessEngine.formatINR(bridge.netCashImpact),
                                            if (bridge.netCashImpact >= 0L) EmeraldBright else RedLoss,
                                            bold = true
                                        )
                                    }
                                }
                            }

                            item(key = "my_biz_complete_dossier_card") {
                                SectionCard(
                                    title = "Complete Business Dossier & Step-by-Step Working",
                                    badge = "Full Details",
                                    badgeColor = SkyInfo,
                                    subtitle = "Exact operating hours, inputs, permits, daily workflow, and practical tips for ${activeTpl.name}."
                                ) {
                                    Text("OVERVIEW", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                    Text(activeTpl.tagline, fontSize = 12.sp, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("WORKING HOURS & SHIFTS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                    Text(activeTpl.workingHours, fontSize = 12.sp, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("KEY RAW MATERIALS & INPUTS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    Text(activeTpl.keyRawMaterials, fontSize = 11.5.sp, color = TextMuted)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("UNIT ECONOMICS BREAKDOWN", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                    Text(activeTpl.unitBreakdownNote, fontSize = 11.5.sp, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text("REQUIRED INDIAN PERMITS & COMPLIANCE", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldChampagne)
                                    Text(activeTpl.requiredPermitsNote, fontSize = 11.5.sp, color = TextMuted)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text("HOW THIS BUSINESS WORKS STEP BY STEP", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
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
                                        Text("PRACTICAL RULES TO STAY PROFITABLE", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                        activeTpl.realLifeTips.forEach { tip ->
                                            Text(
                                                text = "• $tip",
                                                fontSize = 11.5.sp,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "my_biz_quick_actions_card") {
                                val upgradeCost = (activeTpl.setupCost * 0.65 * activeBiz.level).roundToLong()
                                val branchCost = (activeTpl.setupCost * 0.85 * activeBiz.branches).roundToLong()
                                val flashCost = max(1_500L, (activeTpl.setupCost * 0.08).roundToLong())
                                SectionCard(
                                    title = "Quick Actions for ${activeTpl.name}",
                                    badge = "Instant Controls",
                                    badgeColor = EmeraldBright
                                ) {
                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.upgradeBusinessCapacity()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Upgrade to Level ${activeBiz.level + 1} (${BusinessEngine.formatINR(upgradeCost)})")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.openNewBranch()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                    ) {
                                        Text("Open Branch #${activeBiz.branches + 1} (${BusinessEngine.formatINR(branchCost)})", fontWeight = FontWeight.ExtraBold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            vm.startFlashSale()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            if (activeBiz.flashSaleDaysRemaining > 0)
                                                "Flash Offer Active (+25% Crowd • ${activeBiz.flashSaleDaysRemaining}d left)"
                                            else
                                                "Start 3-Day Flash Offer (${BusinessEngine.formatINR(flashCost)} • +25% Crowd)"
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            // TAB 1: NEXT GOAL + NET WORTH CHART + WEEKLY REAL-LIFE P&L + CASH BRIDGE + BALANCE SHEET
                            val goalStatus = BusinessEngine.getCurrentBusinessGoal(s)
                            if (goalStatus != null) {
                                item(key = "live_goal_card") {
                                    LiveGoalProgressCard(
                                        goalStatus = goalStatus,
                                        onClaim = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.claimCurrentGoal()
                                        }
                                    )
                                }
                            }

                            item(key = "daily_routine_tuneup_bundle") {
                                val rt = s.routineTracker
                                val checkedToday = rt.lastCheckinDay == s.totalDays
                                SectionCard(
                                    title = "Daily Founder Check-In & Equipment Tune-Up",
                                    badge = "Streak ${rt.streakDays}d",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Log your daily discipline check-in and run preventive equipment servicing.",
                                    accentBorder = true
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.performDailyRoutineCheckin()
                                            },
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
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                vm.runEquipmentServiceTuneup()
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(9.dp)
                                        ) {
                                            Text("Tune-Up (₹3.5K • +0.08★)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                        }
                                    }
                                }
                            }

                            item(key = "advisor_recommendation_card") {
                                val rec = BusinessEngine.getAdvisorRecommendation(s)
                                SectionCard(
                                    title = "Smart Business Advisor Recommendation",
                                    badge = rec.priorityBadge,
                                    badgeColor = GoldAccent,
                                    subtitle = "Live guidance based on your bank cash, Udhaar, season, capacity, and CIBIL.",
                                    accentBorder = true
                                ) {
                                    Text(
                                        text = rec.headline,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldBright
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = rec.reason, fontSize = 12.sp, color = TextPrimary)
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = "Recommended Action: ${rec.actionHint}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GoldChampagne
                                    )
                                }
                            }

                            item(key = "indian_seasons_card") {
                                val curSeason = BusinessEngine.getCurrentSeason(s)
                                val dayInYear = (((s.totalDays - 1L) % 365L) + 1L).toInt()
                                SectionCard(
                                    title = "Indian Seasons & Weather Cycle",
                                    badge = "Day $dayInYear / 365",
                                    badgeColor = SkyInfo,
                                    subtitle = "4 real-life Indian business seasons cycle every 365 game days and shift demand & costs."
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = BgCardElevated,
                                        border = BorderStroke(1.dp, BorderGold)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(curSeason.name, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                                Text(curSeason.weatherTag, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                                            }
                                            Text(
                                                String.format(
                                                    Locale.US,
                                                    "%s • Demand: %.0f%% • Cost: %.0f%%",
                                                    curSeason.monthsLabel,
                                                    curSeason.demandMult * 100.0,
                                                    curSeason.costMult * 100.0
                                                ),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = EmeraldBright
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(curSeason.description, fontSize = 11.5.sp, color = TextMuted)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Tip: ${curSeason.businessTip}", fontSize = 11.5.sp, color = TextPrimary)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    GameCatalog.indianSeasons.forEach { sn ->
                                        val isNow = sn.id == curSeason.id
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (isNow) "▶ ${sn.name}" else sn.name,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isNow) FontWeight.ExtraBold else FontWeight.Normal,
                                                color = if (isNow) GoldAccent else TextMuted,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = String.format(Locale.US, "Dem %.0f%% • Cost %.0f%%", sn.demandMult * 100.0, sn.costMult * 100.0),
                                                fontSize = 11.sp,
                                                color = if (isNow) EmeraldBright else TextMuted
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "advance_tax_bundle_card") {
                                val tt = s.taxTracker
                                val daysSinceTax = s.totalDays - tt.lastAdvanceTaxDay
                                val canFileTax = tt.lastAdvanceTaxDay == 0L || daysSinceTax >= 14L
                                SectionCard(
                                    title = "Advance Tax & Clean Filing Streak",
                                    badge = "Streak ${tt.cleanFilingStreakWeeks}",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Pay advance tax installments on time to build creditworthiness and boost CIBIL.",
                                    accentBorder = true
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Paid So Far", BusinessEngine.formatINR(tt.advanceTaxPaidQuarter), EmeraldBright, Modifier.weight(1f))
                                        StatTile("Clean Streak", "${tt.cleanFilingStreakWeeks} Filings", GoldAccent, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.payAdvanceTaxBundle()
                                        },
                                        enabled = canFileTax,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(9.dp)
                                    ) {
                                        Text(
                                            if (canFileTax) "File Advance Tax (₹15,000 • +6 CIBIL)"
                                            else "Next Advance Tax Window in ${14L - daysSinceTax}d",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            item(key = "audit_readiness_card") {
                                val readiness = BusinessEngine.getAuditReadinessScore(s)
                                val auditRisk = BusinessEngine.getAuditRiskScore(s)
                                SectionCard(
                                    title = "Books Audit & Compliance Readiness",
                                    badge = "$readiness% Audit Ready",
                                    badgeColor = if (readiness >= 65) EmeraldBright else GoldAccent,
                                    subtitle = "Run internal checks or CA audits to catch Udhaar/GST gaps early and boost CIBIL.",
                                    accentBorder = true
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Audit Readiness", "$readiness / 100", if (readiness >= 65) EmeraldBright else GoldAccent, Modifier.weight(1f))
                                        StatTile("Mismatch Risk", "$auditRisk%", if (auditRisk <= 35) EmeraldBright else RedLoss, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AnimatedMetricBar(
                                        progress = readiness / 100f,
                                        barColor = if (readiness >= 65) EmeraldBright else GoldAccent
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                vm.runAuditCheck(isDeepCaAudit = false)
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(9.dp)
                                        ) {
                                            Text("Quick Check (₹1.5K)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.runAuditCheck(isDeepCaAudit = true)
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(9.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                        ) {
                                            Text("CA Full Audit (₹4.5K)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    if (s.auditHistory.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        s.auditHistory.take(4).forEach { aud ->
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                color = BgCard,
                                                border = BorderStroke(1.dp, if (aud.passed) EmeraldPrimary.copy(alpha = 0.4f) else RedLoss.copy(alpha = 0.4f))
                                            ) {
                                                Column(modifier = Modifier.padding(9.dp)) {
                                                    Text(
                                                        text = "Day ${aud.dayNumber} • ${aud.auditType} • ${aud.outcomeTitle}",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (aud.passed) EmeraldBright else GoldAccent
                                                    )
                                                    Text(text = aud.findingsSummary, fontSize = 11.sp, color = TextMuted)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "cash_runway_health") {
                                val runwayDays = BusinessEngine.getCashRunwayDays(s)
                                val wcScore = BusinessEngine.getWorkingCapitalHealthScore(s)
                                SectionCard(
                                    title = "Cash Runway & Working Capital Health",
                                    badge = "$runwayDays Days Cash Runway",
                                    badgeColor = if (runwayDays >= 10) EmeraldBright else GoldAccent,
                                    subtitle = "How many days your current bank cash covers net daily expenses & bills."
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Cash Runway", "$runwayDays Days", if (runwayDays >= 10) EmeraldBright else GoldAccent, Modifier.weight(1f))
                                        StatTile("Working Capital Score", "$wcScore / 100", SkyInfo, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AnimatedMetricBar(
                                        progress = wcScore / 100f,
                                        barColor = if (wcScore >= 65) EmeraldBright else GoldAccent
                                    )
                                }
                            }

                            item {
                                SectionCard(
                                    title = "Company Net Worth & Daily Profit",
                                    badge = "${s.profitStreakDays}d Profit Streak",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Top curve: Total Owner Net Equity • Bottom bars: Daily Net Profit After Tax"
                                ) {
                                    LivePerformanceChart(history = s.netWorthHistory)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LiveProfitLossSparkBars(dailyProfits = s.dailyProfitHistory)
                                }
                            }

                            item {
                                SectionCard(
                                    title = "Real-Life Weekly Profit & Loss (P&L)",
                                    badge = "${pnl.weeklyUnits} orders/wk",
                                    subtitle = "Complete Indian CA-style weekly statement for ${activeTpl.name} (${activeBiz.branches} ${if (activeBiz.branches == 1) "Branch" else "Branches"})",
                                    accentBorder = true
                                ) {
                                    Text("1. WEEKLY SALES REVENUE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Instant Cash & UPI Sales", BusinessEngine.formatINR(pnl.cashUpiSales), EmeraldBright)
                                    LedgerRow("Credit Sales (Added to Customer Udhaar)", BusinessEngine.formatINR(pnl.newUdhaarGiven), GoldAccent)
                                    LedgerRow("Total Gross Sales (${pnl.weeklyUnits} × ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())})", BusinessEngine.formatINR(pnl.grossSales), bold = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("2. DIRECT COST OF GOODS SOLD (COGS)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Raw Materials & Stock (${pnl.weeklyUnits} × ${BusinessEngine.formatINR(pnl.unitCost.toLong())})", "-${BusinessEngine.formatINR(pnl.cogs)}")
                                    LedgerRow("Spoilage, Wastage & Expiry Loss", "-${BusinessEngine.formatINR(pnl.spoilage)}")
                                    LedgerRow(
                                        String.format(Locale.US, "Gross Profit (Margin: %.1f%%)", pnl.grossMarginPct),
                                        BusinessEngine.formatINR(pnl.grossProfit),
                                        EmeraldBright,
                                        bold = true
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("3. OPERATING EXPENSES, GST & STATUTORY DUES", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Staff Base Salaries", "-${BusinessEngine.formatINR(pnl.allocatedWages)}")
                                    if (pnl.staffPfEsic > 0L) {
                                        LedgerRow("Employer EPF (12%) & ESIC Welfare", "-${BusinessEngine.formatINR(pnl.staffPfEsic)}")
                                    }
                                    LedgerRow("Shop / Building Rent", "-${BusinessEngine.formatINR(pnl.rent)}")
                                    LedgerRow("Electricity, Gas & Diesel Bills", "-${BusinessEngine.formatINR(pnl.utilities)}")
                                    LedgerRow("Ads & Local Marketing", "-${BusinessEngine.formatINR(pnl.marketing)}")
                                    LedgerRow("Repairs & Maintenance", "-${BusinessEngine.formatINR(pnl.maintenance)}")
                                    LedgerRow("UPI POS / Payment Gateway / App Fees", "-${BusinessEngine.formatINR(pnl.platformAndPosFees)}")
                                    LedgerRow(
                                        "Net GST Paid (Output ${BusinessEngine.formatINR(pnl.outputGst)} − ITC ${BusinessEngine.formatINR(pnl.inputTaxCredit)})",
                                        "-${BusinessEngine.formatINR(pnl.netGstPayable)}"
                                    )
                                    LedgerRow(
                                        "EBITDA (Operating Cash Profit)",
                                        BusinessEngine.formatINR(pnl.ebitda),
                                        SkyInfo,
                                        bold = true
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("4. DEPRECIATION, INTEREST & INCOME TAX", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Equipment & Fit-Out Depreciation (Non-Cash)", "-${BusinessEngine.formatINR(pnl.equipmentDepreciation)}")
                                    LedgerRow("Bank Loan Interest (${String.format(Locale.US, "%.2f%%", s.loanInterestRate * 100.0)} p.a.)", "-${BusinessEngine.formatINR(pnl.allocatedInterest)}")
                                    LedgerRow("Profit Before Tax (PBT)", BusinessEngine.formatINR(pnl.profitBeforeTax), bold = true)
                                    LedgerRow("Estimated Income Tax Provision (44AD / Corp)", "-${BusinessEngine.formatINR(pnl.incomeTaxProvision)}")
                                    LedgerRow(
                                        String.format(Locale.US, "NET PROFIT AFTER TAX (₹%.1f/order)", pnl.netProfitPerOrder),
                                        BusinessEngine.formatINR(pnl.netProfit),
                                        valueColor = if (pnl.netProfit >= 0) EmeraldBright else RedLoss,
                                        bold = true,
                                        highlightBg = true
                                    )
                                }
                            }

                            item {
                                val bridge = activeBiz.lastCashBridge
                                SectionCard(
                                    title = "Real Bank Cash vs. Profit (Cash Flow Bridge)",
                                    badge = "CA Cash Check",
                                    badgeColor = SkyInfo,
                                    subtitle = "Shows how non-cash depreciation and pending Udhaar affect actual cash in your bank."
                                ) {
                                    if (bridge != null) {
                                        LedgerRow("1. Net Profit After Tax (PAT)", BusinessEngine.formatINR(bridge.netProfit))
                                        LedgerRow("2. Plus: Non-Cash Depreciation Added Back", "+${BusinessEngine.formatINR(bridge.addBackDepreciation)}", SkyInfo)
                                        LedgerRow("3. Minus: New Customer Udhaar Given", BusinessEngine.formatINR(bridge.lessNewUdhaar), GoldAccent)
                                        LedgerRow("4. Plus: Old Udhaar Collected", "+${BusinessEngine.formatINR(bridge.udhaarCollected)}", EmeraldBright)
                                        LedgerRow(
                                            "REAL BANK CASH GAINED",
                                            BusinessEngine.formatINR(bridge.netCashImpact),
                                            valueColor = if (bridge.netCashImpact >= 0) EmeraldBright else RedLoss,
                                            bold = true,
                                            highlightBg = true
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            vm.collectUdhaarManually()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Collect Pending Udhaar (${BusinessEngine.formatINR(s.udhaarReceivable)})")
                                    }
                                }
                            }

                            item {
                                val bs = BusinessEngine.calculateBalanceSheet(s)
                                SectionCard(
                                    title = "Real-Life Company Balance Sheet",
                                    badge = "Assets = Liabilities + Equity",
                                    badgeColor = GoldAccent,
                                    subtitle = "Complete snapshot of everything your company owns and owes today."
                                ) {
                                    Text("ASSETS (WHAT YOU OWN)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                    LedgerRow("1. Bank & UPI Cash Balance", BusinessEngine.formatINR(bs.bankCash), if (bs.bankCash >= 0) EmeraldBright else RedLoss)
                                    LedgerRow("2. Customer Udhaar Receivable", BusinessEngine.formatINR(bs.customerUdhaar), GoldAccent)
                                    LedgerRow("3. Raw Material & Shop Stock Inventory", BusinessEngine.formatINR(bs.inventoryOnHand))
                                    LedgerRow("4. Shop, Kitchen & Plant Equipment (Net)", BusinessEngine.formatINR(bs.fixedAssetsNet))
                                    LedgerRow("5. City Hubs, Stocks & Founder Assets", BusinessEngine.formatINR(bs.cityHubsAndStocks))
                                    LedgerRow("TOTAL COMPANY ASSETS", BusinessEngine.formatINR(bs.totalAssets), SkyInfo, bold = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    val (bLoan, wPay, supCred) = BusinessEngine.getLiabilitiesBreakdown(s)
                                    Text(
                                        "Why Net Worth can be lower than (or below) Bank Cash: Net Worth = Total Assets − Total Liabilities (Bank Loans + Wholesaler Bills + Supplier Credit).",
                                        fontSize = 11.sp,
                                        color = GoldChampagne
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("LIABILITIES & OWNER'S NET EQUITY", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RedLoss)
                                    LedgerRow("1. Bank Loans & Working Capital Debt", "-${BusinessEngine.formatINR(bLoan)}", RedLoss)
                                    LedgerRow("2. Unpaid Wholesaler Bills (Accounts Payable)", "-${BusinessEngine.formatINR(wPay)}", GoldAccent)
                                    LedgerRow("3. Active Supplier Credit Lines Owed", "-${BusinessEngine.formatINR(supCred)}", GoldAccent)
                                    LedgerRow("TOTAL LIABILITIES", "-${BusinessEngine.formatINR(bs.totalLiabilities)}", bold = true)
                                    LedgerRow(
                                        "OWNER'S NET WORTH (EQUITY)",
                                        BusinessEngine.formatINR(bs.ownerNetEquity),
                                        valueColor = if (bs.ownerNetEquity >= 0) EmeraldBright else RedLoss,
                                        bold = true,
                                        highlightBg = true
                                    )
                                    if (s.supplierPayable > 0L) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                vm.settleSupplierPayables()
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Pay Wholesaler Bills Early (${BusinessEngine.formatINR(s.supplierPayable)} • +4 CIBIL)")
                                        }
                                    }
                                }
                            }

                            item {
                                var filterMode by remember { mutableIntStateOf(0) }
                                val filteredTxns = when (filterMode) {
                                    1 -> s.cashTransactions.filter { it.isInflow }
                                    2 -> s.cashTransactions.filter { !it.isInflow }
                                    else -> s.cashTransactions
                                }
                                SectionCard(
                                    title = "Detailed Cash Transaction Book",
                                    badge = "${filteredTxns.size} Entries",
                                    badgeColor = SkyInfo,
                                    subtitle = "Every cash inflow (+₹) and outflow (-₹) with reason, day, and running bank balance.",
                                    accentBorder = true
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = filterMode == 0,
                                            onClick = { filterMode = 0 },
                                            label = { Text("All", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = filterMode == 1,
                                            onClick = { filterMode = 1 },
                                            label = { Text("Inflows (+₹)", fontSize = 11.sp) }
                                        )
                                        FilterChip(
                                            selected = filterMode == 2,
                                            onClick = { filterMode = 2 },
                                            label = { Text("Outflows (-₹)", fontSize = 11.sp) }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (filteredTxns.isEmpty()) {
                                        Text("Advance time or make a business move to record detailed cash entries.", fontSize = 12.sp, color = TextMuted)
                                    } else {
                                        filteredTxns.take(25).forEach { txn ->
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
                                                        Text(
                                                            text = "Day ${txn.dayNumber} • ${txn.category}",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = GoldAccent
                                                        )
                                                        Text(
                                                            text = txn.title,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = TextPrimary
                                                        )
                                                        Text(
                                                            text = txn.detail,
                                                            fontSize = 11.sp,
                                                            color = TextMuted
                                                        )
                                                        Text(
                                                            text = "Bank Bal After: ${BusinessEngine.formatINR(txn.balanceAfter)}",
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = SkyInfo
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "$signPrefix${BusinessEngine.formatINR(txn.amountDelta)}",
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

                            item {
                                SectionCard(title = "Daily Activity Log", badge = "${s.logs.size} Updates") {
                                    s.logs.take(15).forEach { log ->
                                        val color = when (log.type) {
                                            LogType.GOOD -> EmeraldBright
                                            LogType.WARN -> GoldAccent
                                            LogType.BAD -> RedLoss
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, color.copy(alpha = 0.42f))
                                        ) {
                                            Text(
                                                text = log.text,
                                                fontSize = 12.sp,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // TAB 3: REAL-LIFE DEEP OPERATIONS DOSSIER, TECH UPGRADES, CONTRACTS & CONTROLS
                            if (s.ownedBusinesses.size > 1) {
                                item {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(s.ownedBusinesses) { _, biz ->
                                            val t = BusinessEngine.getTemplate(biz.id)
                                            FilterChip(
                                                selected = biz.id == activeBiz.id,
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    vm.selectActiveBusiness(biz.id)
                                                },
                                                label = { Text("${t.name} (Lvl ${biz.level} • ${biz.branches} Br)") }
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                SectionCard(
                                    title = "Real-Life Operations Guide: ${activeTpl.name}",
                                    badge = "Lvl ${activeBiz.level} • ${activeBiz.branches} Br",
                                    badgeColor = GoldAccent,
                                    subtitle = activeTpl.tagline,
                                    accentBorder = true
                                ) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        color = BgCardElevated,
                                        border = BorderStroke(1.dp, BorderGold)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text("WORKING HOURS & SHIFTS", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                            Text(activeTpl.workingHours, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("KEY RAW MATERIALS & INPUTS", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                            Text(activeTpl.keyRawMaterials, fontSize = 11.5.sp, color = TextMuted)

                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("PER-ORDER COST & MARGIN BREAKDOWN", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                            Text(activeTpl.unitBreakdownNote, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("REQUIRED INDIAN PERMITS", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldChampagne)
                                            Text(activeTpl.requiredPermitsNote, fontSize = 11.5.sp, color = TextMuted)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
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
                                                Text(step.title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                Text(step.description, fontSize = 12.sp, color = TextMuted)
                                            }
                                        }
                                    }

                                    if (activeTpl.realLifeTips.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("REAL-LIFE SUCCESS RULES FOR THIS BUSINESS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                        activeTpl.realLifeTips.forEach { tip ->
                                            Text(
                                                text = "• $tip",
                                                fontSize = 11.5.sp,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Tech & R&D Upgrades Section
                            item {
                                SectionCard(
                                    title = "Business Tech & R&D Upgrades",
                                    badge = "${s.unlockedUpgrades.size} / ${GameCatalog.businessUpgrades.size} Installed",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Permanent upgrades that boost customers, cut power bills, and reduce waste across all shops."
                                ) {
                                    GameCatalog.businessUpgrades.forEach { upg ->
                                        val installed = upg.id in s.unlockedUpgrades
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (installed) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (installed) EmeraldPrimary.copy(alpha = 0.5f) else BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(upg.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                                    Text(upg.benefitBadge, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                                }
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(upg.description, fontSize = 11.5.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                if (installed) {
                                                    Text("INSTALLED & ACTIVE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            vm.buyBusinessUpgrade(upg.id)
                                                        },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text("Install Upgrade (${BusinessEngine.formatINR(upg.cost)})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Client Supply Contracts
                            item(key = "b2b_export_orders_bundle") {
                                val nw = BusinessEngine.getNetWorth(s)
                                SectionCard(
                                    title = "B2B Corridor & Export Supply Orders",
                                    badge = "${s.completedExportOrderIds.size} / ${GameCatalog.b2bExportOrders.size} Done",
                                    badgeColor = GoldAccent,
                                    subtitle = "Complete high-value B2B trade dispatches to boost cash, CIBIL score, and reputation."
                                ) {
                                    GameCatalog.b2bExportOrders.forEach { ord ->
                                        val done = ord.id in s.completedExportOrderIds
                                        val unlocked = nw >= ord.minStageNetWorth
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (done) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (done) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(ord.buyerTitle, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                                    Text("+${BusinessEngine.formatINR(ord.payoutAmount)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                }
                                                Text("${ord.corridorTag} • ${ord.description}", fontSize = 11.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(5.dp))
                                                Button(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.fulfillB2bExportOrder(ord.id)
                                                    },
                                                    enabled = !done && unlocked,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        when {
                                                            done -> "Order Fulfilled ✓"
                                                            !unlocked -> "Needs ${BusinessEngine.formatINR(ord.minStageNetWorth)} Net Worth"
                                                            else -> "Fulfill B2B Order (+${BusinessEngine.formatINR(ord.payoutAmount)})"
                                                        },
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                SectionCard(
                                    title = "Client Supply Contracts",
                                    badge = "${s.activeContracts.size} Running",
                                    badgeColor = SkyInfo,
                                    subtitle = "Sign steady supply orders for guaranteed daily income and completion bonuses."
                                ) {
                                    if (s.activeContracts.isNotEmpty()) {
                                        s.activeContracts.forEach { activeCnt ->
                                            val doneFrac = 1f - (activeCnt.daysRemaining.toFloat() / activeCnt.totalDays.toFloat())
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                color = EmeraldPrimary.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(activeCnt.title, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright, modifier = Modifier.weight(1f))
                                                        Text("${activeCnt.daysRemaining}d left", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldChampagne)
                                                    }
                                                    Text(
                                                        "${activeCnt.clientName} • +${BusinessEngine.formatINR(activeCnt.dailyPayout)}/day • Bonus: ${BusinessEngine.formatINR(activeCnt.completionBonus)}",
                                                        fontSize = 11.5.sp,
                                                        color = TextPrimary
                                                    )
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    AnimatedMetricBar(progress = doneFrac, barColor = EmeraldBright)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }

                                    val relevantContracts = GameCatalog.contracts.filter { cnt ->
                                        s.ownedBusinesses.any { it.id == cnt.requiredBizId }
                                    }
                                    relevantContracts.forEach { cnt ->
                                        val isSigned = s.activeContracts.any { it.templateId == cnt.id }
                                        val reqBiz = s.ownedBusinesses.firstOrNull { it.id == cnt.requiredBizId }
                                        val comp = BusinessEngine.getComplianceScore(s)
                                        val eligible = reqBiz != null && reqBiz.rating >= cnt.minRating && comp >= cnt.minCompliance

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(cnt.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                                    Text("${cnt.durationDays} Days", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                                                }
                                                Text("Client: ${cnt.clientName}", fontSize = 11.5.sp, color = GoldAccent)
                                                Text(
                                                    "Income: +${BusinessEngine.formatINR(cnt.dailyPayout)}/day • Completion Bonus: +${BusinessEngine.formatINR(cnt.completionBonus)}",
                                                    fontSize = 11.5.sp,
                                                    color = EmeraldBright
                                                )
                                                Text(
                                                    String.format(Locale.US, "Needs: ★ %.2f Rating • %d%% License Score • Deposit: %s", cnt.minRating, cnt.minCompliance, BusinessEngine.formatINR(cnt.upfrontDeposit)),
                                                    fontSize = 11.sp,
                                                    color = TextMuted
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                if (isSigned) {
                                                    Text("CONTRACT ACTIVE", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            vm.signSupplyContract(cnt.id)
                                                        },
                                                        enabled = eligible,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            if (eligible) "Sign Contract (${BusinessEngine.formatINR(cnt.upfrontDeposit)} Deposit)"
                                                            else "Raise Rating / Licenses to Unlock",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                SectionCard(
                                    title = "Shop Numbers & Unit Economics",
                                    badge = "GST ${(activeTpl.gstRate * 100).roundToInt()}%",
                                    badgeColor = SkyInfo
                                ) {
                                    UnitEconomicsBreakdownBar(pnl = pnl)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Daily Customers", "${pnl.actualDailyCustomers} / ${pnl.maxCapacity} (${pnl.capacityPct}%)", modifier = Modifier.weight(1f))
                                        StatTile("Selling Price", "${BusinessEngine.formatINR(pnl.sellingPrice.toLong())}/order", modifier = Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AnimatedMetricBar(
                                        progress = pnl.capacityPct / 100f,
                                        barColor = if (pnl.capacityPct >= 85) GoldAccent else EmeraldBright
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Direct Cost", "${BusinessEngine.formatINR(pnl.unitCost.toLong())}/order", modifier = Modifier.weight(1f))
                                        StatTile(
                                            "Net Profit/Order",
                                            String.format(Locale.US, "₹%.1f (%.1f%% GM)", pnl.netProfitPerOrder, pnl.grossMarginPct),
                                            EmeraldBright,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    AnimatedMetricBar(
                                        progress = (pnl.grossMarginPct / 100.0).toFloat(),
                                        barColor = EmeraldBright
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Break-Even Sales", "${BusinessEngine.formatINR(pnl.breakEvenWeeklySales)}/wk", GoldAccent, modifier = Modifier.weight(1f))
                                        StatTile("Customer Rating", String.format(Locale.US, "★ %.2f / 5.0", activeBiz.rating), modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            item {
                                SectionCard(title = "Daily Controls, Branches & Flash Offers", badge = "Live Effect") {
                                    Text("Selling Price: ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} (${(activeBiz.priceMultiplier * 100).roundToInt()}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.priceMultiplier,
                                        onValueChange = { vm.updateBusinessControls(priceMult = it) },
                                        valueRange = 0.60f..1.80f
                                    )

                                    Text("Food / Product Quality: ${(activeBiz.qualityMultiplier * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.qualityMultiplier,
                                        onValueChange = { vm.updateBusinessControls(qualityMult = it) },
                                        valueRange = 0.75f..1.40f
                                    )

                                    Text("Weekly Ads & Promotion: ${BusinessEngine.formatINR(activeBiz.weeklyMarketing)}/wk", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.weeklyMarketing.toFloat(),
                                        onValueChange = { vm.updateBusinessControls(marketing = (it / 500f).roundToLong() * 500L) },
                                        valueRange = 0f..50_000f
                                    )

                                    Text("Customer Udhaar (Credit) Limit: ${activeBiz.udhaarPercent}% of sales", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.udhaarPercent.toFloat(),
                                        onValueChange = { vm.updateBusinessControls(udhaarPct = it.roundToInt()) },
                                        valueRange = 0f..50f
                                    )

                                    val upgradeCost = (activeTpl.setupCost * 0.65 * activeBiz.level).roundToLong()
                                    val branchCost = (activeTpl.setupCost * 0.85 * activeBiz.branches).roundToLong()
                                    val bulkCost = activeTpl.baseUnitCost.toLong() * activeTpl.baseDailyCustomers.toLong() * 14L
                                    val flashCost = max(1_500L, (activeTpl.setupCost * 0.08).roundToLong())

                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.upgradeBusinessCapacity()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Upgrade Shop to Level ${activeBiz.level + 1} (${BusinessEngine.formatINR(upgradeCost)})")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.openNewBranch()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                    ) {
                                        Text("Open Branch #${activeBiz.branches + 1} (${BusinessEngine.formatINR(branchCost)})", fontWeight = FontWeight.ExtraBold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            vm.startFlashSale()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            if (activeBiz.flashSaleDaysRemaining > 0)
                                                "Flash Offer Running (+25% Customers • ${activeBiz.flashSaleDaysRemaining}d left)"
                                            else
                                                "Run 3-Day Flash Offer (${BusinessEngine.formatINR(flashCost)} • +25% Crowd)"
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            vm.buyBulkInventory()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            if (activeBiz.bulkStockDiscountWeeks > 0)
                                                "Bulk Stock Discount Active (${activeBiz.bulkStockDiscountWeeks} wks left)"
                                            else
                                                "Buy Bulk Stock (${BusinessEngine.formatINR(bulkCost)} • 10% Cheaper Materials)"
                                        )
                                    }
                                }
                            }
                        }

                        3 -> {
                            // TAB 4: EXPAND TO NEW CITIES & START NEW BUSINESSES
                            item {
                                val bonusPct = ((BusinessEngine.getCityDemandMultiplier(s) - 1.0) * 100.0).roundToInt()
                                SectionCard(
                                    title = "Expand Into New Business Cities",
                                    badge = "+$bonusPct% Total Demand",
                                    badgeColor = GoldAccent,
                                    subtitle = "Open hubs across Karnataka & India to boost daily customer traffic across all your businesses.",
                                    accentBorder = true
                                ) {
                                    LiveCityNetworkRadar(
                                        hqCityName = s.cityName,
                                        unlockedCityIds = s.unlockedCities
                                    )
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
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("${city.name} (${city.regionTag})", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                                    Text("+${city.demandBonusPct}% Buyers", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                                }
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text(city.specialty, fontSize = 11.5.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                if (isUnlocked) {
                                                    Text("HUB ACTIVE IN ${city.name.uppercase(Locale.US)}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            vm.unlockExpansionCity(city.id)
                                                        },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text("Enter ${city.name} (${BusinessEngine.formatINR(city.unlockCost)})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "warehouse_and_franchise_bundle") {
                                val royToday = BusinessEngine.getFranchiseDailyRoyalty(s)
                                SectionCard(
                                    title = "Regional Warehouses & Franchise Royalties",
                                    badge = "Royalty: +${BusinessEngine.formatINR(royToday)}/d",
                                    badgeColor = GoldAccent,
                                    subtitle = "Unlock godown stock hubs for lower material costs and license franchises for daily royalties.",
                                    accentBorder = true
                                ) {
                                    Text("WAREHOUSE & STOCK BUFFERS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    GameCatalog.warehouseTiers.forEach { wh ->
                                        val isUnlocked = wh.id in s.unlockedWarehouseIds
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isUnlocked) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (isUnlocked) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${wh.name} (${wh.capacityTag})", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                    Text("${wh.description} • Hold: ${BusinessEngine.formatINR(wh.weeklyHoldCost)}/wk", fontSize = 11.sp, color = TextMuted)
                                                }
                                                if (isUnlocked) {
                                                    Text("ACTIVE ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                } else {
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            vm.toggleWarehouseTier(wh.id)
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(BusinessEngine.formatINR(wh.setupCost), fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("FRANCHISE LICENSING DEALS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                    GameCatalog.franchiseDeals.forEach { deal ->
                                        val signed = deal.id in s.activeFranchiseIds
                                        val hasBiz = s.ownedBusinesses.any { it.id == deal.requiredBizId }
                                        val repOk = s.founder.reputation >= deal.minReputation
                                        val okToSign = !signed && hasBiz && repOk
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (signed) GoldAccent.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (signed) BorderGold else BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(deal.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                                    Text("+${BusinessEngine.formatINR(deal.dailyRoyalty)}/d", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                }
                                                Text("${deal.partnerCity} • Fee: +${BusinessEngine.formatINR(deal.upfrontFee)} • Needs ${deal.minReputation} Rep", fontSize = 11.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(5.dp))
                                                Button(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.launchFranchisePartner(deal.id)
                                                    },
                                                    enabled = okToSign,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        when {
                                                            signed -> "Franchise Active (+${BusinessEngine.formatINR(deal.dailyRoyalty)}/day)"
                                                            !hasBiz -> "Own ${BusinessEngine.getTemplate(deal.requiredBizId).name} First"
                                                            !repOk -> "Need ${deal.minReputation} Reputation"
                                                            else -> "Sign Franchise (+${BusinessEngine.formatINR(deal.upfrontFee)} Fee)"
                                                        },
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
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
                                    badge = if (owned != null) "Owned (Lvl ${owned.level} • ${owned.branches} Br)" else BusinessEngine.formatINR(tpl.setupCost),
                                    badgeColor = if (owned != null) EmeraldBright else GoldAccent,
                                    subtitle = tpl.tagline,
                                    accentBorder = owned != null
                                ) {
                                    Text(
                                        "Hours: ${tpl.workingHours}\nAvg Bill: ${BusinessEngine.formatINR(tpl.basePrice.toLong())} • Cost: ${BusinessEngine.formatINR(tpl.baseUnitCost.toLong())} • GST: ${(tpl.gstRate * 100).roundToInt()}%",
                                        fontSize = 11.5.sp,
                                        color = TextMuted
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (owned != null) {
                                        OutlinedButton(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                vm.selectActiveBusiness(tpl.id)
                                                selectedTab = 2
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Open Business Guide & Controls")
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.launchNewBusiness(tpl.id)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Start This Business (${BusinessEngine.formatINR(tpl.setupCost)})")
                                        }
                                    }
                                }
                            }
                        }

                        4 -> {
                            // TAB 5: STAFF & LICENSES
                            item {
                                val staffSum = BusinessEngine.getStaffSummary(s)
                                SectionCard(
                                    title = "Hire Team & Staff",
                                    badge = "${staffSum.count} Staff • ${BusinessEngine.formatINR(staffSum.totalWages)}/wk",
                                    subtitle = if (staffSum.count >= 4) "Formal Payroll Active: 12% Employer EPF/ESIC applies." else "Hire 4+ staff to unlock full team capacity."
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
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${role.title} ($qty hired)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                                    Text("${role.description} Salary: ${BusinessEngine.formatINR(role.weeklyWage)}/wk", fontSize = 11.5.sp, color = TextMuted)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            vm.hireStaff(role.id)
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 10.dp)
                                                    ) {
                                                        Text("+ Hire", fontSize = 12.sp)
                                                    }
                                                    if (qty > 0) {
                                                        OutlinedButton(
                                                            onClick = { vm.releaseStaff(role.id) },
                                                            contentPadding = PaddingValues(horizontal = 10.dp)
                                                        ) {
                                                            Text("-", fontSize = 12.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "staff_welfare_bundle_card") {
                                SectionCard(
                                    title = "Team Welfare & Productivity Perks",
                                    badge = "${s.activeWelfareIds.size} Active",
                                    badgeColor = SkyInfo,
                                    subtitle = "Support your staff with meals, transit, or health cover to boost shop capacity and cut stress."
                                ) {
                                    GameCatalog.staffWelfarePrograms.forEach { wp ->
                                        val isOn = wp.id in s.activeWelfareIds
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isOn) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (isOn) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(wp.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                    Text("${wp.description} (+${wp.capacityGain} cap, -${wp.stressDropWeekly} stress/wk, ${BusinessEngine.formatINR(wp.weeklyCost)}/wk)", fontSize = 11.sp, color = TextMuted)
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        vm.toggleWelfareProgram(wp.id)
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(if (isOn) "Active ✓" else "Enable", fontSize = 11.sp, color = if (isOn) EmeraldBright else GoldAccent)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "govt_grants_card") {
                                val compScore = BusinessEngine.getComplianceScore(s)
                                SectionCard(
                                    title = "Government MSME & Expansion Grants",
                                    badge = "Compliance $compScore%",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Higher license compliance unlocks periodic government subsidies & capital grants.",
                                    accentBorder = true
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
                                            border = BorderStroke(1.dp, if (eligible) EmeraldPrimary.copy(alpha = 0.55f) else BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(gr.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                                    Text("+${BusinessEngine.formatINR(gr.grantAmount)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                }
                                                Text("${gr.bodyTag} • Every ${gr.cooldownDays}d • ${gr.description}", fontSize = 11.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Button(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.claimGovtSchemeGrant(gr.id)
                                                    },
                                                    enabled = eligible,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = when {
                                                            compScore < gr.minComplianceScore -> "Requires ${gr.minComplianceScore}% License Score"
                                                            onCooldown -> "Next Claim in ${gr.cooldownDays - elapsed}d"
                                                            else -> "Claim Grant (+${BusinessEngine.formatINR(gr.grantAmount)})"
                                                        },
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                val compScore = BusinessEngine.getComplianceScore(s)
                                SectionCard(
                                    title = "Government Licenses & Permits",
                                    badge = "License Score $compScore%",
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
                                            border = BorderStroke(1.dp, if (active) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(lic.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                                    Text(lic.description, fontSize = 11.5.sp, color = TextMuted)
                                                }
                                                if (active) {
                                                    Text("APPROVED", color = EmeraldBright, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                                } else {
                                                    Button(onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.obtainLicense(lic.id)
                                                    }) {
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
                            // TAB 6: CIBIL SCORE, BANK LOANS, STOCK MARKET IPO & TREASURY STOCKS
                            item {
                                val weeklyInterest = (s.totalDebt * (s.loanInterestRate / 52.0)).roundToLong()
                                SectionCard(
                                    title = "CIBIL Credit Score & Indian Bank Loans",
                                    badge = "Loan: ${BusinessEngine.formatINR(s.totalDebt)}",
                                    badgeColor = if (s.totalDebt > 0) RedLoss else EmeraldBright,
                                    subtitle = "Higher CIBIL score lowers your yearly bank interest rate and increases credit limits.",
                                    accentBorder = true
                                ) {
                                    LiveCibilGaugeBar(
                                        cibilScore = s.cibilScore,
                                        interestRate = s.loanInterestRate
                                    )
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
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(onClick = { vm.takeLoan(1_000_000L) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Take ₹10 Lakh Growth Loan")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { vm.repayLoan(25_000L) }, modifier = Modifier.weight(1f)) {
                                            Text("Pay ₹25K", fontSize = 12.sp)
                                        }
                                        OutlinedButton(onClick = { vm.repayLoan(100_000L) }, modifier = Modifier.weight(1f)) {
                                            Text("Pay ₹1L", fontSize = 12.sp)
                                        }
                                        OutlinedButton(onClick = { vm.repayLoan(Long.MAX_VALUE) }, modifier = Modifier.weight(1f)) {
                                            Text("Pay Full", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            item(key = "supplier_credit_insurance_card") {
                                val owedTotal = BusinessEngine.getTotalSupplierCreditOwed(s)
                                val monthlyIns = BusinessEngine.getMonthlyInsurancePremium(s)
                                SectionCard(
                                    title = "Supplier Trade Credit & Business Insurance",
                                    badge = "Credit: ${BusinessEngine.formatINR(owedTotal)}",
                                    badgeColor = GoldAccent,
                                    subtitle = "Use wholesaler credit lines with early-pay discounts and protect your shop with insurance.",
                                    accentBorder = true
                                ) {
                                    if (s.activeSupplierCredits.isNotEmpty()) {
                                        s.activeSupplierCredits.forEach { ac ->
                                            val disc = (ac.principalOwed * (ac.earlyDiscountPct / 100.0)).roundToLong()
                                            val netEarlyPay = max(0L, ac.principalOwed - disc)
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp),
                                                shape = RoundedCornerShape(9.dp),
                                                color = BgCardElevated,
                                                border = BorderStroke(1.dp, BorderGold)
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Text("${ac.supplierName} • Due in ${ac.daysRemaining}d", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = GoldChampagne)
                                                    Text("Owed: ${BusinessEngine.formatINR(ac.principalOwed)} • Late Fee: ${ac.latePenaltyPct}%", fontSize = 11.sp, color = TextMuted)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            vm.settleSupplierCreditEarly(ac.id)
                                                        },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text("Pay Early (${BusinessEngine.formatINR(netEarlyPay)} • Save ${BusinessEngine.formatINR(disc)} & +5 CIBIL)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }

                                    GameCatalog.supplierCreditOffers.forEach { off ->
                                        val alreadyTaken = s.activeSupplierCredits.any { it.id == off.id }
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
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(off.supplierName, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                    Text("${off.sectorHint} • ${off.dueInDays}d credit • ${off.discountIfPaidEarlyPct}% early discount", fontSize = 11.sp, color = TextMuted)
                                                }
                                                Button(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.takeSupplierCredit(off.id)
                                                    },
                                                    enabled = !alreadyTaken,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(if (alreadyTaken) "Active" else "+${BusinessEngine.formatINR(off.creditAmount)}", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("INSURANCE POLICIES (${BusinessEngine.formatINR(monthlyIns)} / 30d)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    GameCatalog.insurancePolicies.forEach { pol ->
                                        val isOn = pol.id in s.activeInsuranceIds
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isOn) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (isOn) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(pol.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                    Text("${pol.description} (${BusinessEngine.formatINR(pol.monthlyPremium)}/30d)", fontSize = 11.sp, color = TextMuted)
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        vm.toggleInsurancePolicy(pol.id)
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(if (isOn) "Active ✓" else "Enable", fontSize = 11.sp, color = if (isOn) EmeraldBright else GoldAccent)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "bank_fixed_deposits_card") {
                                val fdTotal = BusinessEngine.getFixedDepositTotalValue(s)
                                SectionCard(
                                    title = "Bank Fixed Deposits (Safe Interest Reserve)",
                                    badge = "FDs: ${BusinessEngine.formatINR(fdTotal)}",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Lock idle bank cash into short-term FDs for guaranteed daily interest until maturity.",
                                    accentBorder = true
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.bookFixedDeposit(25_000L, 14)
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(9.dp)
                                        ) {
                                            Text("₹25K • 14d (7.0%)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.bookFixedDeposit(100_000L, 30)
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(9.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                        ) {
                                            Text("₹1L • 30d (7.75%)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    if (s.fixedDeposits.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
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
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(fd.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                                        Text(
                                                            "Principal: ${BusinessEngine.formatINR(fd.principal)} • Interest Earned: +${BusinessEngine.formatINR(fd.weeklyInterestEarned)} • Matures in ${daysLeft}d",
                                                            fontSize = 11.sp,
                                                            color = EmeraldBright
                                                        )
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            vm.breakFixedDepositEarly(fd.id)
                                                        },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("Break", fontSize = 11.sp, color = GoldAccent)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "equity_partner_rounds_bundle") {
                                val nw = BusinessEngine.getNetWorth(s)
                                SectionCard(
                                    title = "Investor & Equity Partner Rounds",
                                    badge = "${s.completedPartnerRoundIds.size} / ${GameCatalog.equityPartnerRounds.size} Closed",
                                    badgeColor = SkyInfo,
                                    subtitle = "Raise structured partner capital as your net worth scales toward SME & Mainboard IPO.",
                                    accentBorder = true
                                ) {
                                    GameCatalog.equityPartnerRounds.forEach { rd ->
                                        val closed = rd.id in s.completedPartnerRoundIds
                                        val eligible = nw >= rd.minNetWorth
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (closed) GoldAccent.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (closed) BorderGold else BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(rd.investorName, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                                    Text("+${BusinessEngine.formatINR(rd.capitalInjection)}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                                }
                                                Text("${rd.focusTag} • +${rd.cibilBoost} CIBIL • -${rd.stressRelief} Stress • Needs ${BusinessEngine.formatINR(rd.minNetWorth)} NW", fontSize = 11.sp, color = TextMuted)
                                                Spacer(modifier = Modifier.height(5.dp))
                                                Button(
                                                    onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.closeEquityPartnerRound(rd.id)
                                                    },
                                                    enabled = !closed && eligible,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        when {
                                                            closed -> "Round Closed ✓"
                                                            !eligible -> "Needs ${BusinessEngine.formatINR(rd.minNetWorth)} Net Worth"
                                                            else -> "Close Round (+${BusinessEngine.formatINR(rd.capitalInjection)})"
                                                        },
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                val ipo = s.ipoState
                                SectionCard(
                                    title = "Stock Market IPO & Shares",
                                    badge = if (ipo.isListed) ipo.tickerSymbol else "Private Company",
                                    badgeColor = if (ipo.isListed) EmeraldBright else GoldAccent,
                                    subtitle = if (ipo.isListed) "Listed on ${ipo.exchangeTier}" else "Take your company public on NSE/BSE to raise big growth money with zero interest."
                                ) {
                                    if (ipo.isListed) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatTile("Share Price", BusinessEngine.formatPrice(ipo.sharePrice), EmeraldBright, Modifier.weight(1f))
                                            StatTile("Company Value", BusinessEngine.formatINR(BusinessEngine.getMarketCap(s)), GoldAccent, Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatTile("Your Ownership", String.format(Locale.US, "%.1f%%", ipo.promoterOwnershipPct), SkyInfo, Modifier.weight(1f))
                                            StatTile("Total Shares", "${ipo.totalShares / 1000}K", TextPrimary, Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.issueSecondaryShares()
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(9.dp)
                                            ) {
                                                Text("Issue New Shares", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.buyBackShares()
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(9.dp)
                                            ) {
                                                Text("Buy Back (+5% Price)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    } else {
                                        Text(
                                            "• SME Stock Exchange IPO: Needs ₹15.00 Lakh Net Worth & 55% License Score\n• Main NSE/BSE IPO: Needs ₹50.00 Lakh Net Worth & 75% License Score",
                                            fontSize = 11.5.sp,
                                            color = TextMuted
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.launchIpo(isMainboard = false)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(9.dp)
                                        ) {
                                            Text("Launch SME IPO (₹15L+ Net Worth)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                vm.launchIpo(isMainboard = true)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(9.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                        ) {
                                            Text("Launch Main NSE/BSE IPO (₹50L+ Net Worth)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }

                            item {
                                val portVal = BusinessEngine.getTreasuryPortfolioValue(s)
                                SectionCard(
                                    title = "Company Stock Investments",
                                    badge = "Value: ${BusinessEngine.formatINR(portVal)}",
                                    badgeColor = SkyInfo,
                                    subtitle = "Invest extra company cash in top Indian stocks & ETFs for weekly dividends and growth."
                                ) {
                                    GameCatalog.treasuryStocks.forEach { stock ->
                                        val curPrice = BusinessEngine.getStockPrice(s, stock.symbol)
                                        val pctChange = ((curPrice - stock.basePrice) / stock.basePrice) * 100.0
                                        val holding = s.treasuryHoldings.firstOrNull { it.symbol == stock.symbol }
                                        val isUp = pctChange >= 0.0

                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("${stock.symbol} • ${stock.name}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                        Text(
                                                            String.format(
                                                                Locale.US,
                                                                "%s • Price: %s (%s%.1f%%)",
                                                                stock.sector,
                                                                BusinessEngine.formatPrice(curPrice),
                                                                if (isUp) "+" else "",
                                                                pctChange
                                                            ),
                                                            fontSize = 11.5.sp,
                                                            color = if (isUp) EmeraldBright else RedLoss
                                                        )
                                                    }
                                                }
                                                if (holding != null && holding.shares > 0) {
                                                    val curVal = (holding.shares * curPrice).roundToLong()
                                                    Text(
                                                        "Owned: ${holding.shares} shares @ ${BusinessEngine.formatPrice(holding.avgBuyPrice)} • Worth: ${BusinessEngine.formatINR(curVal)}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = GoldChampagne
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            vm.buyTreasuryStock(stock.symbol, 25_000L)
                                                        },
                                                        modifier = Modifier.weight(1f),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("Buy ₹25K", fontSize = 11.5.sp)
                                                    }
                                                    if (holding != null && holding.shares > 0) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                vm.sellTreasuryStock(stock.symbol)
                                                            },
                                                            modifier = Modifier.weight(1f),
                                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                        ) {
                                                            Text("Sell All", fontSize = 11.5.sp, color = GoldAccent)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                SectionCard(title = "Competitors & Company Buyouts", badge = "Rivals", badgeColor = SkyInfo) {
                                    val playerNw = BusinessEngine.getNetWorth(s)
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmeraldPrimary.copy(alpha = 0.14f),
                                        border = BorderStroke(1.5.dp, EmeraldPrimary)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("YOU: ${s.playerName} (${s.companyName})", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                            Text("Net Worth: ${BusinessEngine.formatINR(playerNw)}", fontSize = 12.sp, color = TextPrimary)
                                        }
                                    }

                                    s.rivals.forEachIndexed { idx, r ->
                                        val buyout = (r.netWorth * 1.25).roundToLong()
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = BgCard,
                                            border = BorderStroke(1.dp, BorderSlate)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(r.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                    Text("${r.style} • Value: ${BusinessEngine.formatINR(r.netWorth)}", fontSize = 11.5.sp, color = TextMuted)
                                                }
                                                if (r.acquired) {
                                                    Text("BOUGHT", color = GoldAccent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                                } else {
                                                    OutlinedButton(onClick = {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        vm.acquireRival(idx)
                                                    }) {
                                                        Text("Buy (${BusinessEngine.formatINR(buyout)})", fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        6 -> {
                            // TAB 7: FOUNDER LIFE, MILESTONES & BACKUP
                            item {
                                val f = s.founder
                                SectionCard(
                                    title = "Founder Health, Stress & Personal Assets",
                                    badge = "Age ${f.age}",
                                    accentBorder = true
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            StatTile("Health", "${f.health} / 100", EmeraldBright, Modifier.fillMaxWidth())
                                            Spacer(modifier = Modifier.height(4.dp))
                                            AnimatedMetricBar(progress = f.health / 100f, barColor = EmeraldBright)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            StatTile("Work Stress", "${f.stress} / 100", if (f.stress > 65) RedLoss else GoldAccent, Modifier.fillMaxWidth())
                                            Spacer(modifier = Modifier.height(4.dp))
                                            AnimatedMetricBar(progress = f.stress / 100f, barColor = if (f.stress > 65) RedLoss else GoldAccent)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Reputation", "${f.reputation} / 100", SkyInfo, Modifier.weight(1f))
                                        StatTile("Personal Assets", BusinessEngine.formatINR(f.personalAssetsValue), GoldAccent, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(onClick = { vm.founderAction("rest") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Take Weekend Coastal Break (₹3,000 • -25 Stress)")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(onClick = { vm.founderAction("gold") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Buy Personal Gold / Index Savings (₹25,000)")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(onClick = { vm.founderAction("plot") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Buy Commercial Land in ${s.cityName} (₹5,00,000)")
                                    }
                                    if (f.assetsOwned.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Owned Assets: ${f.assetsOwned.joinToString()}", fontSize = 12.sp, color = TextMuted)
                                    }
                                }
                            }

                            item {
                                val unlockedCount = s.unlockedAchievements.size
                                val totalCount = GameCatalog.achievements.size
                                SectionCard(
                                    title = "Business Milestones & Trophies",
                                    badge = "$unlockedCount / $totalCount Done",
                                    badgeColor = GoldAccent
                                ) {
                                    AnimatedMetricBar(
                                        progress = unlockedCount.toFloat() / totalCount.toFloat(),
                                        barColor = GoldAccent
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    GameCatalog.achievements.forEach { ach ->
                                        val isDone = ach.id in s.unlockedAchievements
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (isDone) GoldAccent.copy(alpha = 0.12f) else BgCard,
                                            border = BorderStroke(1.dp, if (isDone) BorderGold else BorderSlate)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = ach.title,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDone) GoldChampagne else TextPrimary
                                                    )
                                                    Text(ach.subtitle, fontSize = 11.5.sp, color = TextMuted)
                                                }
                                                Text(
                                                    text = if (isDone) "DONE" else "+${BusinessEngine.formatINR(ach.cashReward)}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isDone) EmeraldBright else GoldAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                val context = LocalContext.current
                                var saveCodeInput by remember { mutableStateOf("") }
                                SectionCard(title = "Auto-Save & Backup Code", badge = "Saved") {
                                    Text(
                                        "Your progress saves automatically on your phone and keeps running at 2 real hours = 1 game day.",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = saveCodeInput,
                                        onValueChange = { saveCodeInput = it },
                                        label = { Text("Backup Code") },
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 3
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                val code = vm.exportSaveCode()
                                                saveCodeInput = code
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cb.setPrimaryClip(ClipData.newPlainText("BharatVyaparSave", code))
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Copy Code", fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { vm.importSaveCode(saveCodeInput) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Load Code", fontSize = 12.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { vm.resetToSetup() },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Start Brand New Game", color = RedLoss)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}
