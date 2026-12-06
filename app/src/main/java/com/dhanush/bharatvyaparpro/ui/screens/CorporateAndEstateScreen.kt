package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.CorporateManager
import com.dhanush.bharatvyaparpro.engine.EconomyEngine
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

fun LazyListScope.corporateAndEstateSection(
    s: GameState,
    subTab: Int,
    vm: GameViewModel
) {
    when (subTab) {
        // SUB-TAB 0: HQ & BOARD
        0 -> {
            if (s.activeLegalCase != null) {
                item(key = "office_legal_case") {
                    val lc = s.activeLegalCase
                    SectionCard(
                        title = "Legal Notice — ${lc.category}",
                        badge = "Claim ${BusinessEngine.formatINR(lc.claimAmount)}",
                        badgeColor = RedLoss,
                        subtitle = lc.title,
                        accentBorder = true
                    ) {
                        Text(lc.description, fontSize = 12.sp, color = TextPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.resolveLegalCase(defendInCourt = true) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Fight in Court (${BusinessEngine.formatINR(lc.defenseCost)})", fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = { vm.resolveLegalCase(defendInCourt = false) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Settle (${BusinessEngine.formatINR((lc.claimAmount * 0.65).toLong())})", fontSize = 11.sp, color = GoldAccent)
                            }
                        }
                    }
                }
            }

            item(key = "office_hq_level") {
                val co = s.corporateOffice
                val nextCost = BusinessEngine.getCorporateOfficeUpgradeCost(co.officeLevel)
                val daysSinceBoard = s.totalDays - co.lastBoardMeetingDay
                val canHoldBoard = co.officeLevel >= 1 && (co.lastBoardMeetingDay == 0L || daysSinceBoard >= 14L)

                SectionCard(
                    title = "Headquarters & Meetings",
                    badge = "Level ${co.officeLevel} / 4",
                    badgeColor = GoldAccent,
                    subtitle = BusinessEngine.getCorporateOfficeTitle(co.officeLevel),
                    accentBorder = true
                ) {
                    if (co.officeLevel < 4) {
                        Button(
                            onClick = { vm.upgradeCorporateOffice() },
                            modifier = Modifier.fillMaxWidth().bouncyPressScale(0.98f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (co.officeLevel == 0) "Build Office (${BusinessEngine.formatINR(nextCost)})"
                                else "Upgrade to Level ${co.officeLevel + 1} (${BusinessEngine.formatINR(nextCost)})",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text("Global Headquarters Maxed ✓", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Repair Shops", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Automatically repairs shops below 80% condition", fontSize = 11.sp, color = TextMuted)
                        }
                        Switch(checked = co.autoRepairShops, onCheckedChange = { vm.toggleCorporateAutoRepair() })
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { vm.holdBoardMeeting() },
                        enabled = canHoldBoard,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            when {
                                co.officeLevel < 1 -> "Build Level 1 Office First"
                                !canHoldBoard -> "Next Meeting in ${14L - daysSinceBoard} day(s)"
                                else -> "Hold Team Review Meeting (+Cash, +5 CIBIL)"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item(key = "office_hq_builder") {
                val co = s.corporateOffice
                SectionCard(
                    title = "Custom HQ Building",
                    badge = co.architectureStyle,
                    badgeColor = SkyInfo,
                    subtitle = "Buy your own HQ land, pick a building style, and add special office floors."
                ) {
                    if (!co.hqLandOwned) {
                        Button(
                            onClick = { vm.buyHqLand() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Buy Prime HQ Land (₹2,50,000)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            "HQ Land Owned ✓ • ${co.assignedFloorDepartments.size} Floor(s) • Facility Lvl ${co.facilityUpgradeLevel}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldBright
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionLabel("Building Style", GoldAccent)
                        GameCatalog.hqArchitectureStyles.forEach { (styleName, cost, note) ->
                            val active = co.architectureStyle == styleName
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(styleName, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    Text(note, fontSize = 10.5.sp, color = TextMuted)
                                }
                                if (active) {
                                    Text("Built ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    OutlinedButton(onClick = { vm.selectHqArchitecture(styleName) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                        Text(BusinessEngine.formatINR(cost), fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Add Office Floors", SkyInfo)
                    GameCatalog.hqFloorDepartments.forEach { (deptName, cost) ->
                        val commissioned = deptName in co.assignedFloorDepartments
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(deptName, fontSize = 12.sp, color = if (commissioned) EmeraldBright else TextPrimary, modifier = Modifier.weight(1f))
                            if (commissioned) {
                                Text("Active ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                            } else {
                                OutlinedButton(onClick = { vm.assignHqFloorDepartment(deptName) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                    Text(BusinessEngine.formatINR(cost), fontSize = 10.5.sp)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "office_board_voting") {
                val daysSinceVote = s.totalDays - s.lastBoardVoteDay
                val canVoteNow = s.corporateOffice.officeLevel >= 1 && (s.lastBoardVoteDay == 0L || daysSinceVote >= 7L)
                val govState = CorporateManager.ensureGovernanceInitialized(s)
                val totalSharesCap = govState.shareholders.sumOf { it.sharesOwned }.coerceAtLeast(1L)

                SectionCard(
                    title = "Owners & Board Votes",
                    badge = if (canVoteNow) "Vote Open" else "Wait ${7L - daysSinceVote}d",
                    badgeColor = if (canVoteNow) EmeraldBright else GoldAccent,
                    subtitle = "See who owns shares and vote on big company decisions."
                ) {
                    SectionLabel("Who Owns Your Company ($totalSharesCap Shares)", GoldAccent)
                    govState.shareholders.forEach { sh ->
                        val pct = (sh.sharesOwned.toDouble() / totalSharesCap.toDouble()) * 100.0
                        LedgerRow(
                            label = "${sh.name} (${sh.boardSeats} seat${if (sh.boardSeats == 1) "" else "s"})",
                            value = String.format(Locale.US, "%.1f%%", pct),
                            valueColor = SkyInfo
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Board Proposals", SkyInfo)
                    GameCatalog.boardProposals.forEach { prop ->
                        val locked = s.corporateOffice.officeLevel < prop.minOfficeLevel
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(prop.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(prop.threshold.label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (prop.threshold.requiredPct >= 75) GoldAccent else SkyInfo)
                                }
                                Text(prop.description, fontSize = 11.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { vm.submitBoardProposal(prop.id) },
                                    enabled = !locked && canVoteNow,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        when {
                                            locked -> "Needs HQ Level ${prop.minOfficeLevel}"
                                            !canVoteNow -> "Next Vote in ${7L - daysSinceVote}d"
                                            else -> "Vote Now (${if (prop.cashDelta >= 0) "+" else ""}${BusinessEngine.formatINR(prop.cashDelta)})"
                                        },
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                    }

                    if (s.boardVoteHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionLabel("Past Votes", GoldAccent)
                        s.boardVoteHistory.take(4).forEach { vr ->
                            LedgerRow(
                                label = "Day ${vr.dayNumber} • ${vr.title}",
                                value = "${if (vr.passed) "PASSED" else "FAILED"} (${vr.votesForPct}%)",
                                valueColor = if (vr.passed) EmeraldBright else RedLoss
                            )
                        }
                    }
                }
            }
        }

        // SUB-TAB 1: LEADERS, AUTO-PILOT & BUDGETS
        1 -> {
            item(key = "office_leaders") {
                val execPayroll = BusinessEngine.getExecutiveWeeklyPayroll(s)
                SectionCard(
                    title = "Top Leaders (C-Suite)",
                    badge = "${s.hiredExecutiveIds.size} / ${GameCatalog.executiveRoles.size} Hired",
                    badgeColor = PurpleRoyal,
                    subtitle = "Weekly Cost: ${BusinessEngine.formatINR(execPayroll)} • Strong leaders grow profits; weak leaders hurt performance.",
                    accentBorder = true
                ) {
                    GameCatalog.executiveRoles.forEach { role ->
                        val hired = role.id in s.hiredExecutiveIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (hired) EmeraldPrimary.copy(alpha = 0.11f) else BgCard,
                            border = BorderStroke(1.dp, if (hired) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(role.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("${BusinessEngine.formatINR(role.weeklySalary)}/wk", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                                }
                                Text(role.benefitBadge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                Text(role.description, fontSize = 11.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(7.dp))
                                if (hired) {
                                    val prof = s.executiveProfiles[role.id] ?: CorporateManager.buildDefaultExecutiveProfile(role.id)
                                    val skillLvl = prof.skillLevel
                                    val trainCost = 15_000L * max(1, skillLvl).toLong()
                                    Text("${prof.name} • ${prof.education} (${prof.experienceYears} yrs)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = GoldChampagne)
                                    Text(
                                        "Skill $skillLvl/10 • Loyalty ${prof.loyaltyScore}% • ${prof.performanceNote}",
                                        fontSize = 10.5.sp,
                                        color = if (skillLvl <= 3 || prof.atRiskOfResigning) RedLoss else SkyInfo
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { vm.trainExecutive(role.id) },
                                            enabled = skillLvl < 10,
                                            modifier = Modifier.weight(1.2f),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(vertical = 4.dp)
                                        ) {
                                            Text(if (skillLvl < 10) "Train (${BusinessEngine.formatINR(trainCost)})" else "Max 10/10 ✓", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { vm.releaseExecutive(role.id) },
                                            modifier = Modifier.weight(0.8f),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(vertical = 4.dp)
                                        ) {
                                            Text("Remove", fontSize = 11.sp, color = RedLoss)
                                        }
                                    }
                                } else {
                                    val candidates = CorporateManager.getCandidatesForRole(role.id)
                                    Text("Pick a Candidate (Needs ${BusinessEngine.formatINR(role.minNetWorth)} Net Worth):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                                    candidates.forEach { cand ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${cand.name} • Skill ${cand.managementAbility}/10", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (cand.managementAbility <= 3) RedLoss else TextPrimary)
                                                Text("${cand.education} • ${cand.traitBadge}", fontSize = 10.sp, color = TextMuted)
                                            }
                                            Button(
                                                onClick = { vm.hireExecutive(role.id, cand.candidateId) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Hire", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "office_autopilot") {
                val del = s.delegationPolicy
                SectionCard(
                    title = "Auto-Pilot Settings",
                    badge = "Automation",
                    badgeColor = EmeraldBright,
                    subtitle = "Let your hired CFO, COO, and CHRO handle routine tasks automatically."
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("CFO: Auto-Collect Pending Bills", fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                        Switch(checked = del.autoCollectReceivables, onCheckedChange = { vm.toggleDelegation("receivables") })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("COO/CHRO: Auto-Fix Complaints", fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                        Switch(checked = del.autoResolveComplaints, onCheckedChange = { vm.toggleDelegation("complaints") })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("CFO: Auto-Pay Supplier Bills", fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                        Switch(checked = del.autoPayWholesalers, onCheckedChange = { vm.toggleDelegation("wholesalers") })
                    }
                }
            }

            item(key = "office_dept_budgets") {
                val db = s.departmentBudgets
                val totalDept = BusinessEngine.getDepartmentWeeklyBudget(s)
                SectionCard(
                    title = "Weekly Department Budgets",
                    badge = "${BusinessEngine.formatINR(totalDept)} / wk",
                    badgeColor = SkyInfo,
                    subtitle = "Spend weekly on R&D (lower costs), Marketing (more buyers), and HR (happier staff)."
                ) {
                    Text("R&D Budget: ${BusinessEngine.formatINR(db.rdBudgetWeekly)} / wk", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(value = db.rdBudgetWeekly.toFloat(), onValueChange = { vm.updateDepartmentBudgets(rd = (it / 5_000f).roundToLong() * 5_000L) }, valueRange = 0f..150_000f)

                    Text("Marketing Budget: ${BusinessEngine.formatINR(db.marketingBudgetWeekly)} / wk", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(value = db.marketingBudgetWeekly.toFloat(), onValueChange = { vm.updateDepartmentBudgets(marketing = (it / 5_000f).roundToLong() * 5_000L) }, valueRange = 0f..150_000f)

                    Text("HR & Culture Budget: ${BusinessEngine.formatINR(db.hrBudgetWeekly)} / wk", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(value = db.hrBudgetWeekly.toFloat(), onValueChange = { vm.updateDepartmentBudgets(hr = (it / 5_000f).roundToLong() * 5_000L) }, valueRange = 0f..100_000f)
                }
            }
        }

        // SUB-TAB 2: COMMERCIAL REAL ESTATE
        2 -> {
            item(key = "office_real_estate") {
                val totalVal = BusinessEngine.getRealEstateTotalValue(s)
                val dailyRent = BusinessEngine.getRealEstateDailyRent(s)
                SectionCard(
                    title = "Commercial Properties",
                    badge = "+${BusinessEngine.formatINR(dailyRent)} / day",
                    badgeColor = EmeraldBright,
                    subtitle = "Total Property Value: ${BusinessEngine.formatINR(totalVal)} • Earn daily rent and lower your own shop rent.",
                    accentBorder = true
                ) {
                    GameCatalog.realEstateCatalog.forEach { prop ->
                        val owned = s.ownedRealEstate.firstOrNull { it.propertyId == prop.id }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (owned != null) GoldAccent.copy(alpha = 0.10f) else BgCard,
                            border = BorderStroke(1.dp, if (owned != null) BorderGold else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(prop.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(prop.dailyRentIncome)}/d", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text("${prop.cityTag} • -${prop.rentDiscountPct}% Own Rent • ${prop.description}", fontSize = 11.sp, color = TextMuted)
                                if (owned != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LedgerRow("Current Value", BusinessEngine.formatINR(owned.currentValue), GoldChampagne, bold = true)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = { vm.sellRealEstate(prop.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(9.dp)
                                    ) {
                                        Text("Sell Property (${BusinessEngine.formatINR(owned.currentValue)})", fontSize = 12.sp, color = GoldAccent)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { vm.buyRealEstate(prop.id) },
                                        modifier = Modifier.fillMaxWidth().bouncyPressScale(0.98f),
                                        shape = RoundedCornerShape(9.dp)
                                    ) {
                                        Text("Buy Property (${BusinessEngine.formatINR(prop.purchaseCost)})", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SUB-TAB 3: INDIAN ECONOMY & RBI
        else -> {
            item(key = "office_economy") {
                val macro = s.macroEconomy
                val effLoanPct = String.format(Locale.US, "%.2f%%", BusinessEngine.getEffectiveLoanRate(s) * 100.0)
                SectionCard(
                    title = "Indian Economy & RBI Rates",
                    badge = "Repo ${String.format(Locale.US, "%.2f%%", macro.rbiRepoRatePct)}",
                    badgeColor = SkyInfo,
                    subtitle = "Updates every 30 days and changes loan rates, fuel bills, and buyer demand.",
                    accentBorder = true
                ) {
                    if (macro.activeShockTitle.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = RedLoss.copy(alpha = 0.13f),
                            border = BorderStroke(1.dp, RedLoss.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Text("LIVE ECONOMIC EVENT: ${macro.activeShockTitle}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RedLoss)
                                val shockTip = GameCatalog.economicShocks.firstOrNull { it.id == macro.activeShockId }?.managementTip ?: ""
                                if (shockTip.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text("What to do: $shockTip", fontSize = 11.5.sp, color = GoldChampagne)
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("RBI Repo Rate", String.format(Locale.US, "%.2f%%", macro.rbiRepoRatePct), GoldAccent, Modifier.weight(1f))
                        StatTile("Your Loan Rate", effLoanPct, EmeraldBright, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Inflation", String.format(Locale.US, "%.1f%%", macro.inflationPct), if (macro.inflationPct > 6.0) RedLoss else EmeraldBright, Modifier.weight(1f))
                        StatTile("India GDP", String.format(Locale.US, "%.1f%%", macro.gdpGrowthPct), EmeraldBright, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Fuel & Power", String.format(Locale.US, "%.0f%%", macro.fuelCostIndex * 100.0), SkyInfo, Modifier.weight(1f))
                        StatTile("USD / INR", String.format(Locale.US, "₹%.2f", macro.usdInrRate), GoldChampagne, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Buyer Mood", "${String.format(Locale.US, "%.0f", macro.consumerConfidence)}/100", if (macro.consumerConfidence >= 65) EmeraldBright else GoldAccent, Modifier.weight(1f))
                        StatTile("Export Demand", String.format(Locale.US, "%.0f%%", macro.exportDemandIndex * 100.0), EmeraldBright, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LedgerRow("Economic Phase", "${macro.economicCyclePhase.label} (${macro.cycleDaysRemaining}d)", SkyInfo)
                    LedgerRow("Stock Market Mood", EconomyEngine.getMarketRegimeLabel(macro.marketRegime), GoldChampagne)
                    LedgerRow("Bank Liquidity", String.format(Locale.US, "%.0f%%", macro.bankingLiquidityIndex * 100.0))
                    LedgerRow("Property Price Index", String.format(Locale.US, "%.0f%%", macro.housingPriceIndex * 100.0))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(macro.policyNote, fontSize = 11.5.sp, color = TextMuted)
                }
            }
        }
    }
}
