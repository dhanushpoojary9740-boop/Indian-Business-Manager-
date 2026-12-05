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
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun MainGameScreen(vm: GameViewModel) {
    val s = vm.state
    val haptics = LocalHapticFeedback.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "P&L Ledger",
        "Blueprint & Ops",
        "Expand",
        "Staff & Govt",
        "Bank, IPO & Market",
        "Founder"
    )

    // Live real-time simulation clock: 2 real-life hours = 1 in-game day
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
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    // Top Row: Company Title + Floating Cash Delta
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
                                text = "${s.playerName} • ${s.cityName} • Wk ${s.week}, Yr ${s.year}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                        FloatingCashDeltaBadge(
                            delta = vm.lastCashDelta,
                            sequence = vm.deltaSequence
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Stage & Economy Pill Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = BusinessEngine.getStageTitle(s),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SkyInfo.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SkyInfo.copy(alpha = 0.38f))
                        ) {
                            Text(
                                text = BusinessEngine.getEconomy(s).name,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SkyInfo,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Live 2h=1d Clock Gauge
                    LiveGameClockBadge(
                        dayNumber = s.totalDays,
                        timeOfDayText = BusinessEngine.formatInGameTimeOfDay(s),
                        countdownText = BusinessEngine.formatRealCountdownToNextDay(s),
                        dayProgress = BusinessEngine.getDayProgressFraction(s),
                        isNight = BusinessEngine.isNightTimeInGame(s),
                        isRunning = s.isLiveClockRunning,
                        onToggleClock = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            vm.toggleLiveClock()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Time-Jump Action Bar: +1 Day | +1 Week (7d) | +1 Month (30d)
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
                                .height(36.dp),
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
                                .height(36.dp),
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
                                .height(36.dp),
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

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4 Animated Financial KPI Tiles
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

                    Spacer(modifier = Modifier.height(6.dp))

                    // Live Dalal Street Stock Ticker Marquee
                    LiveMarketTickerMarquee(
                        ipoState = s.ipoState,
                        treasuryPrices = s.treasuryPrices,
                        onClickTicker = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTab = 4
                        }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Live Cashflow Heartbeat Pulse Graph
                    LiveCashflowPulseGraph(
                        isProfitable = totalAllProfit >= 0L,
                        capacityPct = pnl.capacityPct
                    )

                    Spacer(modifier = Modifier.height(2.dp))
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
                    // Vyapar Ratna Achievement Unlock Banner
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

                    // Weekly / Monthly / Offline Time-Jump Summary Card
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

                    // Active Business Scenario Decision Card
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
                                                    text = "SCENARIO DECISION",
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

                                        Spacer(modifier = Modifier.height(6.dp))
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
                                    }
                                }
                            }
                        }
                    }

                    when (currentTab) {
                        0 -> {
                            // TAB 1: NET WORTH TRAJECTORY + WEEKLY P&L + CASH FLOW BRIDGE
                            item {
                                SectionCard(
                                    title = "Net Worth Growth Trajectory",
                                    badge = "${s.netWorthHistory.size.coerceAtLeast(1)}d History",
                                    badgeColor = EmeraldBright,
                                    subtitle = "Live valuation curve across cash, business assets, treasury stocks & debt."
                                ) {
                                    LivePerformanceChart(history = s.netWorthHistory)
                                }
                            }

                            item {
                                SectionCard(
                                    title = "Weekly Income & Expense Statement (P&L)",
                                    badge = "${pnl.weeklyUnits} orders/wk",
                                    subtitle = "Complete line-by-line accounting for ${activeTpl.name}",
                                    accentBorder = true
                                ) {
                                    Text("A. REVENUE & SALES BREAKDOWN", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Cash & Instant UPI Sales", BusinessEngine.formatINR(pnl.cashUpiSales), EmeraldBright)
                                    LedgerRow("Credit / B2B Sales (Added to Udhaar)", BusinessEngine.formatINR(pnl.newUdhaarGiven), GoldAccent)
                                    LedgerRow("Total Gross Revenue (${pnl.weeklyUnits} × ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())})", BusinessEngine.formatINR(pnl.grossSales), bold = true)

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("B. DIRECT COST OF GOODS SOLD (COGS)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Raw Materials / Stock (${pnl.weeklyUnits} × ${BusinessEngine.formatINR(pnl.unitCost.toLong())})", "-${BusinessEngine.formatINR(pnl.cogs)}")
                                    LedgerRow("Spoilage, Wastage & Packaging Loss", "-${BusinessEngine.formatINR(pnl.spoilage)}")
                                    LedgerRow(
                                        String.format(Locale.US, "Gross Profit (Margin: %.1f%%)", pnl.grossMarginPct),
                                        BusinessEngine.formatINR(pnl.grossProfit),
                                        EmeraldBright,
                                        bold = true
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("C. OPERATING EXPENSES & GST", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
                                    LedgerRow("Staff & Team Salaries", "-${BusinessEngine.formatINR(pnl.allocatedWages)}")
                                    LedgerRow("Shop / Factory Rent", "-${BusinessEngine.formatINR(pnl.rent)}")
                                    LedgerRow("Commercial Electricity, Gas & Fuel", "-${BusinessEngine.formatINR(pnl.utilities)}")
                                    LedgerRow("Local Marketing & Promotions", "-${BusinessEngine.formatINR(pnl.marketing)}")
                                    LedgerRow("Maintenance & Repairs", "-${BusinessEngine.formatINR(pnl.maintenance)}")
                                    LedgerRow("Bank Loan Interest (Weekly Share)", "-${BusinessEngine.formatINR(pnl.allocatedInterest)}")
                                    LedgerRow(
                                        "Net GST Outflow (Out ${BusinessEngine.formatINR(pnl.outputGst)} − ITC ${BusinessEngine.formatINR(pnl.inputTaxCredit)})",
                                        "-${BusinessEngine.formatINR(pnl.netGstPayable)}"
                                    )
                                    LedgerRow(
                                        "NET WEEKLY BUSINESS PROFIT",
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
                                    title = "Cash Flow Bridge (Profit vs. Actual Bank Cash)",
                                    badge = "Cash Reality",
                                    badgeColor = SkyInfo,
                                    subtitle = "Shows why bank balance differs from accounting profit due to Udhaar credit."
                                ) {
                                    if (bridge != null) {
                                        LedgerRow("1. Accounting Net Profit", BusinessEngine.formatINR(bridge.netProfit))
                                        LedgerRow("2. Less: New Credit (Udhaar) Given", BusinessEngine.formatINR(bridge.lessNewUdhaar), GoldAccent)
                                        LedgerRow("3. Plus: Old Udhaar Collected", "+${BusinessEngine.formatINR(bridge.udhaarCollected)}", EmeraldBright)
                                        LedgerRow(
                                            "NET BANK CASH FROM BUSINESS",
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
                                        Text("Follow Up Pending Udhaar (${BusinessEngine.formatINR(s.udhaarReceivable)})")
                                    }
                                }
                            }

                            item {
                                SectionCard(title = "Executive Activity Ledger", badge = "${s.logs.size} Entries") {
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

                        1 -> {
                            // TAB 2: BLUEPRINT, B2B TENDERS & DAILY OPERATIONS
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
                                                label = { Text("${t.name} (Lvl ${biz.level})") }
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                SectionCard(
                                    title = "How This Business Works: ${activeTpl.name}",
                                    badge = "Level ${activeBiz.level}",
                                    badgeColor = GoldAccent,
                                    subtitle = activeTpl.tagline,
                                    accentBorder = true
                                ) {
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
                                }
                            }

                            // B2B Tenders & Supply Contracts Section
                            item {
                                SectionCard(
                                    title = "B2B Tenders & Supply Contracts",
                                    badge = "${s.activeContracts.size} Active",
                                    badgeColor = SkyInfo,
                                    subtitle = "Lock in guaranteed daily payouts + completion bonuses for your ventures."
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
                                                    "Payout: +${BusinessEngine.formatINR(cnt.dailyPayout)}/day • Completion Bonus: +${BusinessEngine.formatINR(cnt.completionBonus)}",
                                                    fontSize = 11.5.sp,
                                                    color = EmeraldBright
                                                )
                                                Text(
                                                    String.format(Locale.US, "Req: ★ %.2f Rating • %d%% Compliance • Deposit: %s", cnt.minRating, cnt.minCompliance, BusinessEngine.formatINR(cnt.upfrontDeposit)),
                                                    fontSize = 11.sp,
                                                    color = TextMuted
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                if (isSigned) {
                                                    Text("CONTRACT RUNNING", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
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
                                                            else "Improve Rating / Compliance to Unlock",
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
                                    title = "Live Unit Economics & Capacity",
                                    badge = "GST ${(activeTpl.gstRate * 100).roundToInt()}%",
                                    badgeColor = SkyInfo
                                ) {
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
                                        StatTile("Unit COGS", "${BusinessEngine.formatINR(pnl.unitCost.toLong())}/order", modifier = Modifier.weight(1f))
                                        StatTile(
                                            "Gross Margin",
                                            String.format(Locale.US, "%.1f%%", pnl.grossMarginPct),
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
                                SectionCard(title = "Daily Management Sliders & Upgrades", badge = "Live Impact") {
                                    Text("Selling Price: ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} (${(activeBiz.priceMultiplier * 100).roundToInt()}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.priceMultiplier,
                                        onValueChange = { vm.updateBusinessControls(priceMult = it) },
                                        valueRange = 0.60f..1.80f
                                    )

                                    Text("Raw Material & Service Quality: ${(activeBiz.qualityMultiplier * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.qualityMultiplier,
                                        onValueChange = { vm.updateBusinessControls(qualityMult = it) },
                                        valueRange = 0.75f..1.40f
                                    )

                                    Text("Weekly Marketing Spend: ${BusinessEngine.formatINR(activeBiz.weeklyMarketing)}/wk", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.weeklyMarketing.toFloat(),
                                        onValueChange = { vm.updateBusinessControls(marketing = (it / 500f).roundToLong() * 500L) },
                                        valueRange = 0f..50_000f
                                    )

                                    Text("Customer Credit (Udhaar) Policy: ${activeBiz.udhaarPercent}% of sales", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Slider(
                                        value = activeBiz.udhaarPercent.toFloat(),
                                        onValueChange = { vm.updateBusinessControls(udhaarPct = it.roundToInt()) },
                                        valueRange = 0f..50f
                                    )

                                    val upgradeCost = (activeTpl.setupCost * 0.65 * activeBiz.level).roundToLong()
                                    val bulkCost = activeTpl.baseUnitCost.toLong() * activeTpl.baseDailyCustomers.toLong() * 14L

                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            vm.upgradeBusinessCapacity()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Upgrade Capacity to Lvl ${activeBiz.level + 1} (${BusinessEngine.formatINR(upgradeCost)})")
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
                                                "Bulk COGS Discount Active (${activeBiz.bulkStockDiscountWeeks} wks left)"
                                            else
                                                "Buy Bulk Stock (${BusinessEngine.formatINR(bulkCost)} • Save 10% COGS)"
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            // TAB 3: EXPAND INTO NEW VENTURES
                            itemsIndexed(GameCatalog.businesses) { _, tpl ->
                                val owned = s.ownedBusinesses.firstOrNull { it.id == tpl.id }
                                SectionCard(
                                    title = tpl.name,
                                    badge = if (owned != null) "Owned (Lvl ${owned.level})" else BusinessEngine.formatINR(tpl.setupCost),
                                    badgeColor = if (owned != null) EmeraldBright else GoldAccent,
                                    subtitle = tpl.tagline,
                                    accentBorder = owned != null
                                ) {
                                    Text(
                                        "Sector: ${tpl.sector} • Ticket: ${BusinessEngine.formatINR(tpl.basePrice.toLong())} • Unit Cost: ${BusinessEngine.formatINR(tpl.baseUnitCost.toLong())} • GST: ${(tpl.gstRate * 100).roundToInt()}%",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (owned != null) {
                                        OutlinedButton(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                vm.selectActiveBusiness(tpl.id)
                                                selectedTab = 1
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Manage Operations")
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
                                            Text("Launch Venture (${BusinessEngine.formatINR(tpl.setupCost)})")
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            // TAB 4: STAFF & LICENSES
                            item {
                                val staffSum = BusinessEngine.getStaffSummary(s)
                                SectionCard(
                                    title = "Team & Staff Hiring",
                                    badge = "${staffSum.count} Staff • ${BusinessEngine.formatINR(staffSum.totalWages)}/wk"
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
                                                    Text("${role.description} Wage: ${BusinessEngine.formatINR(role.weeklyWage)}/wk", fontSize = 11.5.sp, color = TextMuted)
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

                            item {
                                val compScore = BusinessEngine.getComplianceScore(s)
                                SectionCard(
                                    title = "Indian Govt Licenses & Compliance",
                                    badge = "Compliance $compScore%",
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
                                                    Text("ACTIVE", color = EmeraldBright, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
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

                        4 -> {
                            // TAB 5: DALAL STREET IPO, TREASURY STOCKS, BANK LOANS & RIVALS
                            item {
                                val ipo = s.ipoState
                                SectionCard(
                                    title = "Dalal Street IPO & Share Desk",
                                    badge = if (ipo.isListed) ipo.tickerSymbol else "Private Ltd",
                                    badgeColor = if (ipo.isListed) EmeraldBright else GoldAccent,
                                    subtitle = if (ipo.isListed) "Listed on ${ipo.exchangeTier}" else "Ring the opening bell on NSE/BSE to unlock zero-interest public equity capital.",
                                    accentBorder = true
                                ) {
                                    if (ipo.isListed) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatTile("Share Price", BusinessEngine.formatPrice(ipo.sharePrice), EmeraldBright, Modifier.weight(1f))
                                            StatTile("Market Cap", BusinessEngine.formatINR(BusinessEngine.getMarketCap(s)), GoldAccent, Modifier.weight(1f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatTile("Promoter Stake", String.format(Locale.US, "%.1f%%", ipo.promoterOwnershipPct), SkyInfo, Modifier.weight(1f))
                                            StatTile("Issued Shares", "${ipo.totalShares / 1000}K", TextPrimary, Modifier.weight(1f))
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
                                                Text("QIP Share Issue", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    vm.buyBackShares()
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(9.dp)
                                            ) {
                                                Text("Buyback (+5% Px)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    } else {
                                        Text(
                                            "• NSE Emerge SME IPO: Requires ₹15.00 Lakh Net Worth & 55% Compliance\n• NSE/BSE Mainboard IPO: Requires ₹50.00 Lakh Net Worth & 75% Compliance",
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
                                            Text("Launch NSE Emerge SME IPO (₹15L+ NW)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                            Text("Launch NSE/BSE Mainboard IPO (₹50L+ NW)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }

                            item {
                                val portVal = BusinessEngine.getTreasuryPortfolioValue(s)
                                SectionCard(
                                    title = "Corporate Treasury Stock Exchange",
                                    badge = "Portfolio: ${BusinessEngine.formatINR(portVal)}",
                                    badgeColor = SkyInfo,
                                    subtitle = "Park idle corporate cash in Indian blue-chips & ETFs for capital gains + weekly dividends."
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
                                                                "%s • Live: %s (%s%.1f%%)",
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
                                                        "Held: ${holding.shares} sh @ ${BusinessEngine.formatPrice(holding.avgBuyPrice)} • Value: ${BusinessEngine.formatINR(curVal)}",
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
                                val weeklyInterest = (s.totalDebt * (s.loanInterestRate / 52.0)).roundToLong()
                                SectionCard(
                                    title = "Indian Bank Loans & Working Capital",
                                    badge = "Debt: ${BusinessEngine.formatINR(s.totalDebt)}",
                                    badgeColor = RedLoss
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StatTile("Principal Owed", BusinessEngine.formatINR(s.totalDebt), RedLoss, Modifier.weight(1f))
                                        StatTile("Weekly Interest", "${BusinessEngine.formatINR(weeklyInterest)}/wk", modifier = Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(onClick = { vm.takeLoan(50_000L) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Take ₹50,000 Mudra Loan")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(onClick = { vm.takeLoan(250_000L) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Take ₹2.50 Lakh MSME Loan")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(onClick = { vm.takeLoan(1_000_000L) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Take ₹10 Lakh Expansion Loan")
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { vm.repayLoan(25_000L) }, modifier = Modifier.weight(1f)) {
                                            Text("Repay ₹25K", fontSize = 12.sp)
                                        }
                                        OutlinedButton(onClick = { vm.repayLoan(100_000L) }, modifier = Modifier.weight(1f)) {
                                            Text("Repay ₹1L", fontSize = 12.sp)
                                        }
                                        OutlinedButton(onClick = { vm.repayLoan(Long.MAX_VALUE) }, modifier = Modifier.weight(1f)) {
                                            Text("Close All", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            item {
                                SectionCard(title = "Competitors & Market Leaderboard", badge = "M&A Buyouts", badgeColor = SkyInfo) {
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
                                                    Text("${r.style} • Worth: ${BusinessEngine.formatINR(r.netWorth)}", fontSize = 11.5.sp, color = TextMuted)
                                                }
                                                if (r.acquired) {
                                                    Text("ACQUIRED", color = GoldAccent, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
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

                        5 -> {
                            // TAB 6: FOUNDER WELLBEING, ACHIEVEMENTS & SAVE BACKUP
                            item {
                                val f = s.founder
                                SectionCard(
                                    title = "Founder Health, Stress & Personal Wealth",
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
                                        StatTile("Personal Wealth", BusinessEngine.formatINR(f.personalAssetsValue), GoldAccent, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(onClick = { vm.founderAction("rest") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Weekend Coastal Break (₹3,000 • -25 Stress)")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(onClick = { vm.founderAction("gold") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Invest in Sovereign Gold / Index Fund (₹25,000)")
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(onClick = { vm.founderAction("plot") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                                        Text("Buy Commercial Plot in ${s.cityName} (₹5,00,000)")
                                    }
                                    if (f.assetsOwned.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Assets: ${f.assetsOwned.joinToString()}", fontSize = 12.sp, color = TextMuted)
                                    }
                                }
                            }

                            // Vyapar Ratna Milestones & Trophies Showcase
                            item {
                                val unlockedCount = s.unlockedAchievements.size
                                val totalCount = GameCatalog.achievements.size
                                SectionCard(
                                    title = "Vyapar Ratna Milestones & Trophies",
                                    badge = "$unlockedCount / $totalCount Unlocked",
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
                                                    text = if (isDone) "UNLOCKED" else "+${BusinessEngine.formatINR(ach.cashReward)}",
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
                                SectionCard(title = "Offline Auto-Save & Backup Code", badge = "Auto-Saved") {
                                    Text(
                                        "Your game automatically saves locally on your phone and calculates offline progress at 2 real hours = 1 game day.",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = saveCodeInput,
                                        onValueChange = { saveCodeInput = it },
                                        label = { Text("Save Code Backup") },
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
                                            Text("Import Code", fontSize = 12.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { vm.resetToSetup() },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Reset & Start Brand New Game", color = RedLoss)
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
