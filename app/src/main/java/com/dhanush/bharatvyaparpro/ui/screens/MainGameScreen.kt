package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun MainGameScreen(vm: GameViewModel) {
    val s = vm.state
    val haptics = LocalHapticFeedback.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var homeSubTab by remember { mutableIntStateOf(0) }
    var bizSubTab by remember { mutableIntStateOf(0) }
    var officeSubTab by remember { mutableIntStateOf(0) }
    var expandSubTab by remember { mutableIntStateOf(0) }
    var moneySubTab by remember { mutableIntStateOf(0) }

    fun navigateTo(tab: Int, subTab: Int = 0) {
        selectedTab = tab
        when (tab) {
            0 -> homeSubTab = subTab
            1 -> bizSubTab = subTab
            2 -> officeSubTab = subTab
            3 -> expandSubTab = subTab
            4 -> moneySubTab = subTab
        }
    }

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

    val currentSubTabs = when (selectedTab) {
        0 -> listOf("Overview", "Companies", "Charts & News")
        1 -> listOf("Status", "Prices & Stock", "Upgrades", "Deals & Guide")
        2 -> listOf("HQ & Board", "Leaders", "Property", "Economy")
        3 -> listOf("India", "Global", "Rivals", "New Business")
        else -> listOf("Reports", "Bank", "Market", "Team & You")
    }
    val currentSubTabIndex = when (selectedTab) {
        0 -> homeSubTab
        1 -> bizSubTab
        2 -> officeSubTab
        3 -> expandSubTab
        else -> moneySubTab
    }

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
                    // Row 1: Company Name + Slim Live Clock Pill + Floating Cash Delta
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
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "World #${standing.worldRank} • Day ${s.totalDays} (Wk ${s.week}) • ${BusinessEngine.formatInGameTimeOfDay(s)}",
                                fontSize = 11.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        FloatingCashDeltaBadge(
                            delta = vm.lastCashDelta,
                            sequence = vm.deltaSequence
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Slim Live Clock Pill (tap to pause/resume)
                        Surface(
                            modifier = Modifier
                                .bouncyPressScale(0.95f)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    vm.toggleLiveClock()
                                },
                            shape = RoundedCornerShape(50),
                            color = if (s.isLiveClockRunning) EmeraldPrimary.copy(alpha = 0.14f) else GoldAccent.copy(alpha = 0.14f),
                            border = BorderStroke(
                                1.dp,
                                if (s.isLiveClockRunning) EmeraldPrimary.copy(alpha = 0.45f) else GoldAccent.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LiveStatusDot(
                                    color = if (s.isLiveClockRunning) EmeraldBright else GoldAccent,
                                    sizeDp = 5.dp
                                )
                                Text(
                                    text = if (s.isLiveClockRunning) BusinessEngine.formatRealCountdownToNextDay(s) else "Paused",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (s.isLiveClockRunning) EmeraldBright else GoldAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    // Row 2: 4 Live 90FPS Animated Stat Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LiveAnimatedStatCard("Bank Cash", s.cash, if (s.cash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                        LiveAnimatedStatCard("Profit/Wk", totalAllProfit, if (totalAllProfit >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                        LiveAnimatedStatCard("Due In", s.udhaarReceivable, GoldAccent, Modifier.weight(1f))
                        LiveAnimatedStatCard("Net Worth", BusinessEngine.getNetWorth(s), SkyInfo, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    // Row 3: Slim Time Skip Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        OutlinedButton(
                            onClick = { vm.advanceDay() },
                            modifier = Modifier.weight(1f).height(33.dp).bouncyPressScale(0.97f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextPrimary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("+1 Day", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        Button(
                            onClick = { vm.advanceWeek() },
                            modifier = Modifier.weight(1.1f).height(33.dp).bouncyPressScale(0.97f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = BgDark),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+1 Week", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = { vm.advanceMonth() },
                            modifier = Modifier.weight(1.15f).height(33.dp).bouncyPressScale(0.97f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("+1 Month", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = BgPanel,
                    tonalElevation = 8.dp
                ) {
                    val navItems = listOf(
                        Triple("Home", Icons.Rounded.Home, 0),
                        Triple("Business", Icons.Rounded.Storefront, 1),
                        Triple("Office", Icons.Rounded.Business, 2),
                        Triple("Expand", Icons.Rounded.Public, 3),
                        Triple("Money", Icons.Rounded.AccountBalanceWallet, 4)
                    )
                    navItems.forEach { (label, icon, idx) ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTab = idx
                            },
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(21.dp)) },
                            label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldBright,
                                selectedTextColor = EmeraldBright,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = EmeraldPrimary.copy(alpha = 0.16f)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Focused Sub-Tab Bar for the current section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    PremiumSubTabBar(
                        tabs = currentSubTabs,
                        selectedIndex = currentSubTabIndex,
                        onSelect = { idx ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            when (selectedTab) {
                                0 -> homeSubTab = idx
                                1 -> bizSubTab = idx
                                2 -> officeSubTab = idx
                                3 -> expandSubTab = idx
                                else -> moneySubTab = idx
                            }
                        }
                    )
                }

                AnimatedContent(
                    targetState = selectedTab * 10 + currentSubTabIndex,
                    transitionSpec = {
                        val forward = targetState > initialState
                        (slideInHorizontally(animationSpec = tween(240, easing = FastOutSlowInEasing)) { if (forward) it / 9 else -it / 9 } +
                            fadeIn(animationSpec = tween(220))) togetherWith
                            (slideOutHorizontally(animationSpec = tween(160)) { if (forward) -it / 12 else it / 12 } +
                                fadeOut(animationSpec = tween(140)))
                    },
                    label = "clean_tab_transition",
                    modifier = Modifier.fillMaxSize()
                ) { routeKey ->
                    val tabIdx = routeKey / 10
                    val subIdx = routeKey % 10

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Important live popups always stay visible at top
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
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF211A0E)),
                                        border = BorderStroke(1.5.dp, GoldAccent)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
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
                                                    Text(evt.category, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GoldChampagne, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(evt.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(evt.description, fontSize = 12.5.sp, color = GoldChampagne.copy(alpha = 0.90f), lineHeight = 17.sp)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            evt.choices.forEachIndexed { idx, ch ->
                                                Button(
                                                    onClick = { vm.resolveEvent(idx) },
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).bouncyPressScale(0.98f),
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = if (idx == 0) {
                                                        ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                                                    } else {
                                                        ButtonDefaults.buttonColors(containerColor = BgCardElevated, contentColor = TextPrimary)
                                                    }
                                                ) {
                                                    Text(ch.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            OutlinedButton(
                                                onClick = { vm.consultAdvisorForNewScenario() },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp)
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

                        when (tabIdx) {
                            0 -> empireHqSection(s, activeBiz, standing, subIdx, vm) { destTab, destSub ->
                                navigateTo(destTab, destSub)
                            }
                            1 -> businessesSection(s, activeBiz, activeTpl, pnl, dayProgress, isNight, seasonNow, econNow, subIdx, vm)
                            2 -> corporateAndEstateSection(s, subIdx, vm)
                            3 -> worldEmpireSection(s, subIdx, vm) { navigateTo(1, 0) }
                            4 -> when (subIdx) {
                                0 -> financeSection(s, activeBiz, activeTpl, pnl, vm)
                                1 -> teamAndBankSection(s, sectionMode = 1, vm = vm)
                                2 -> teamAndBankSection(s, sectionMode = 2, vm = vm)
                                else -> teamAndBankSection(s, sectionMode = 3, vm = vm)
                            }
                        }
                    }
                }
            }
        }

        val celebrationKey = remember(s.latestUnlockedAchievement?.id, vm.deltaSequence) {
            if (s.latestUnlockedAchievement != null || vm.lastCashDelta >= 50_000L) vm.deltaSequence + s.unlockedAchievements.size * 100 else 0
        }
        CelebrationParticleOverlay(triggerKey = celebrationKey)
    }
}
