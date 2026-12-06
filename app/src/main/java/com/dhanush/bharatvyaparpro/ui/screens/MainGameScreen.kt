package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
    var bankAccSubTab by remember { mutableIntStateOf(0) }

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
                                text = "${s.playerName} • World #${standing.worldRank} • ${1 + s.unlockedCities.size} Cities • ${s.unlockedWorldZoneIds.size} Global • Wk ${s.week}",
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        OutlinedButton(
                            onClick = { vm.advanceDay() },
                            modifier = Modifier.weight(1f).height(34.dp),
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
                            modifier = Modifier.weight(1.15f).height(34.dp),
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
                            modifier = Modifier.weight(1.2f).height(34.dp),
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        AnimatedStatTile("Bank Cash", s.cash, if (s.cash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                        AnimatedStatTile("Wk Profit", totalAllProfit, if (totalAllProfit >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                        AnimatedStatTile("A/R Due", s.udhaarReceivable, GoldAccent, Modifier.weight(1f))
                        AnimatedStatTile("Net Worth", BusinessEngine.getNetWorth(s), SkyInfo, Modifier.weight(1f))
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = BgPanel,
                    tonalElevation = 6.dp
                ) {
                    val navItems = listOf(
                        Triple("HQ", Icons.Rounded.Dashboard, 0),
                        Triple("Companies", Icons.Rounded.Apartment, 1),
                        Triple("Corp/RE", Icons.Rounded.Business, 2),
                        Triple("World", Icons.Rounded.Public, 3),
                        Triple("Bank/Acc", Icons.Rounded.AccountBalance, 4)
                    )
                    navItems.forEach { (label, icon, idx) ->
                        NavigationBarItem(
                            selected = selectedTab == idx,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTab = idx
                            },
                            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp)) },
                            label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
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
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(animationSpec = tween(260, easing = FastOutSlowInEasing)) { if (forward) it / 8 else -it / 8 } +
                        fadeIn(animationSpec = tween(240))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(180)) { if (forward) -it / 10 else it / 10 } +
                            fadeOut(animationSpec = tween(160)))
                },
                label = "modular_nav_transition",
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
                                        Spacer(modifier = Modifier.height(5.dp))
                                        Text(evt.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(evt.description, fontSize = 12.5.sp, color = GoldChampagne.copy(alpha = 0.90f))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        evt.choices.forEachIndexed { idx, ch ->
                                            Button(
                                                onClick = { vm.resolveEvent(idx) },
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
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
                        0 -> empireHqSection(s, activeBiz, standing, vm) { selectedTab = it }
                        1 -> businessesSection(s, activeBiz, activeTpl, pnl, dayProgress, isNight, seasonNow, econNow, vm)
                        2 -> corporateAndEstateSection(s, vm)
                        3 -> worldEmpireSection(s, vm) { selectedTab = 1 }
                        4 -> {
                            item(key = "bank_acc_subtabs") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = bankAccSubTab == 0,
                                        onClick = { bankAccSubTab = 0 },
                                        label = { Text("Accounting", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = bankAccSubTab == 1,
                                        onClick = { bankAccSubTab = 1 },
                                        label = { Text("Bank & NSE", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = bankAccSubTab == 2,
                                        onClick = { bankAccSubTab = 2 },
                                        label = { Text("Talent & Life", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            when (bankAccSubTab) {
                                0 -> financeSection(s, activeBiz, activeTpl, pnl, vm)
                                1 -> teamAndBankSection(s, vm, showBankingOnly = true, showTalentOnly = false)
                                else -> teamAndBankSection(s, vm, showBankingOnly = false, showTalentOnly = true)
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }

        val celebrationKey = remember(s.latestUnlockedAchievement?.id, vm.deltaSequence) {
            if (s.latestUnlockedAchievement != null || vm.lastCashDelta >= 50_000L) vm.deltaSequence + s.unlockedAchievements.size * 100 else 0
        }
        CelebrationParticleOverlay(triggerKey = celebrationKey)
    }
}
