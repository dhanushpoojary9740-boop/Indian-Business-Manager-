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
import com.dhanush.bharatvyaparpro.engine.EconomyEngine
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.ui.components.LedgerRow
import com.dhanush.bharatvyaparpro.ui.components.SectionCard
import com.dhanush.bharatvyaparpro.ui.components.StatTile
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale
import kotlin.math.roundToLong

fun LazyListScope.corporateAndEstateSection(
    s: GameState,
    vm: GameViewModel
) {
    // 1. PHASE 4: Indian Macro Economy & RBI Policy Dashboard
    item(key = "macro_rbi_card") {
        val macro = s.macroEconomy
        val effLoanPct = String.format(Locale.US, "%.2f%%", BusinessEngine.getEffectiveLoanRate(s) * 100.0)
        SectionCard(
            title = "Indian Economy & RBI Policy",
            badge = "Repo ${String.format(Locale.US, "%.2f%%", macro.rbiRepoRatePct)}",
            badgeColor = SkyInfo,
            subtitle = "RBI repo rate, inflation, and fuel costs update every 30 days and affect loans & shop bills.",
            accentBorder = true
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("RBI Repo Rate", String.format(Locale.US, "%.2f%%", macro.rbiRepoRatePct), GoldAccent, Modifier.weight(1f))
                StatTile("Inflation", String.format(Locale.US, "%.1f%%", macro.inflationPct), if (macro.inflationPct > 6.0) RedLoss else EmeraldBright, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("Fuel & Power Index", String.format(Locale.US, "%.0f%%", macro.fuelCostIndex * 100.0), SkyInfo, Modifier.weight(1f))
                StatTile("Your Loan Rate", effLoanPct, EmeraldBright, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("India GDP Growth", String.format(Locale.US, "%.1f%%", macro.gdpGrowthPct), EmeraldBright, Modifier.weight(1f))
                StatTile("USD / INR", String.format(Locale.US, "₹%.2f", macro.usdInrRate), GoldChampagne, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Market Regime: ${EconomyEngine.getMarketRegimeLabel(macro.marketRegime)}", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            Text(macro.policyNote, fontSize = 11.5.sp, color = GoldChampagne)
        }
    }

    // 2. PHASE 3: Corporate Office, Board Meetings & Auto-Repair
    item(key = "corp_office_card") {
        val co = s.corporateOffice
        val nextCost = BusinessEngine.getCorporateOfficeUpgradeCost(co.officeLevel)
        val daysSinceBoard = s.totalDays - co.lastBoardMeetingDay
        val canHoldBoard = co.officeLevel >= 1 && (co.lastBoardMeetingDay == 0L || daysSinceBoard >= 14L)

        SectionCard(
            title = "Corporate Office & Boardroom",
            badge = "Level ${co.officeLevel} / 4",
            badgeColor = GoldAccent,
            subtitle = BusinessEngine.getCorporateOfficeTitle(co.officeLevel),
            accentBorder = true
        ) {
            if (co.officeLevel < 4) {
                Button(
                    onClick = { vm.upgradeCorporateOffice() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Text(
                        if (co.officeLevel == 0) "Build Corporate Office (${BusinessEngine.formatINR(nextCost)})"
                        else "Upgrade to Level ${co.officeLevel + 1} (${BusinessEngine.formatINR(nextCost)})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text("GLOBAL EMPIRE HQ MAXED ✓", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Auto-Repair Shops Below 80%", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Switch(
                    checked = co.autoRepairShops,
                    onCheckedChange = { vm.toggleCorporateAutoRepair() }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { vm.holdBoardMeeting() },
                enabled = canHoldBoard,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    when {
                        co.officeLevel < 1 -> "Build Corporate Office to Hold Board Meetings"
                        !canHoldBoard -> "Next Board Meeting in ${14L - daysSinceBoard}d"
                        else -> "Hold Board Meeting (+Efficiency Cash, +5 CIBIL)"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }


    // UPDATE v26: Board of Directors Shareholder Voting
    item(key = "corp_board_voting_card") {
        val daysSinceVote = s.totalDays - s.lastBoardVoteDay
        val canVoteNow = s.corporateOffice.officeLevel >= 1 && (s.lastBoardVoteDay == 0L || daysSinceVote >= 7L)
        SectionCard(
            title = "Board of Directors — Shareholder Voting",
            badge = if (canVoteNow) "Vote Open" else "Cooldown ${7L - daysSinceVote}d",
            badgeColor = if (canVoteNow) EmeraldBright else GoldAccent,
            subtitle = "Submit strategic resolutions. Votes are weighted across your Promoter stake (${String.format(Locale.US, "%.0f%%", s.ipoState.promoterOwnershipPct)}), C-Suite loyalty, and Institutional alignment.",
            accentBorder = true
        ) {
            GameCatalog.boardProposals.forEach { prop ->
                val locked = s.corporateOffice.officeLevel < prop.minOfficeLevel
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
                            Text(prop.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(prop.category, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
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
                                    locked -> "Requires Corporate HQ Level ${prop.minOfficeLevel}"
                                    !canVoteNow -> "Board Meets Again in ${7L - daysSinceVote}d"
                                    else -> "Call Board Vote (${if (prop.cashDelta >= 0) "+" else ""}${BusinessEngine.formatINR(prop.cashDelta)})"
                                },
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }
            if (s.boardVoteHistory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("RECENT BOARD RESOLUTIONS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                s.boardVoteHistory.take(4).forEach { vr ->
                    LedgerRow(
                        label = "Day ${vr.dayNumber} • ${vr.title}",
                        value = if (vr.passed) "PASSED (${vr.votesForPct}%)" else "REJECTED (${vr.votesForPct}%)",
                        valueColor = if (vr.passed) EmeraldBright else RedLoss
                    )
                }
            }
        }
    }

    // 3. PHASE 3: C-Suite Executives (COO, CFO, Regional Director, Group CEO)
    item(key = "corp_executives_card") {
        val execPayroll = BusinessEngine.getExecutiveWeeklyPayroll(s)
        SectionCard(
            title = "C-Suite Executive Leadership",
            badge = "${s.hiredExecutiveIds.size} / ${GameCatalog.executiveRoles.size} Hired",
            badgeColor = PurpleRoyal,
            subtitle = "Payroll: ${BusinessEngine.formatINR(execPayroll)}/wk • Hire top executives to automate and scale your empire."
        ) {
            GameCatalog.executiveRoles.forEach { role ->
                val hired = role.id in s.hiredExecutiveIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (hired) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, if (hired) EmeraldPrimary.copy(alpha = 0.5f) else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(role.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${BusinessEngine.formatINR(role.weeklySalary)}/wk", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        }
                        Text(role.benefitBadge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                        Text(role.description, fontSize = 11.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (hired) {
                            val prof = s.executiveProfiles[role.id]
                            val skillLvl = prof?.skillLevel ?: 3
                            val loyalty = prof?.loyaltyScore ?: 80
                            val wks = prof?.weeksServed ?: 0
                            val trainCost = 15_000L * skillLvl.toLong()
                            Text(
                                "Skill Lvl $skillLvl/10 • Loyalty $loyalty% • Tenure ${wks}w",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SkyInfo
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.trainExecutive(role.id) },
                                    enabled = skillLvl < 10,
                                    modifier = Modifier.weight(1.2f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(if (skillLvl < 10) "Train/Bonus (${BusinessEngine.formatINR(trainCost)})" else "Max Skill ✓", fontSize = 10.5.sp)
                                }
                                OutlinedButton(
                                    onClick = { vm.releaseExecutive(role.id) },
                                    modifier = Modifier.weight(0.8f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text("Release", fontSize = 10.5.sp, color = RedLoss)
                                }
                            }
                        } else {
                            Button(
                                onClick = { vm.hireExecutive(role.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Hire (Needs ${BusinessEngine.formatINR(role.minNetWorth)} Net Worth)", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }



    // UPDATE v24: C-Suite Delegation & Automation Policy
    item(key = "corp_delegation_card") {
        val del = s.delegationPolicy
        SectionCard(
            title = "Executive Delegation Controls",
            badge = "Automation",
            badgeColor = EmeraldBright,
            subtitle = "Delegate recurring operations to your hired CFO, COO, and CHRO."
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("CFO: Auto-Collect B2B Receivables (A/R)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Switch(checked = del.autoCollectReceivables, onCheckedChange = { vm.toggleDelegation("receivables") })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("COO/CHRO: Auto-Resolve Client Complaints", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Switch(checked = del.autoResolveComplaints, onCheckedChange = { vm.toggleDelegation("complaints") })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("CFO: Auto-Settle Vendor Payables", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Switch(checked = del.autoPayWholesalers, onCheckedChange = { vm.toggleDelegation("wholesalers") })
            }
        }
    }

    // UPDATE 2.2: Corporate Department Budgets (R&D, Marketing, HR)
    item(key = "corp_dept_budgets_card") {
        val db = s.departmentBudgets
        val totalDept = BusinessEngine.getDepartmentWeeklyBudget(s)
        SectionCard(
            title = "Corporate Department Budgets",
            badge = "${BusinessEngine.formatINR(totalDept)}/wk",
            badgeColor = SkyInfo,
            subtitle = "Invest in R&D (lower direct costs), Marketing (global demand), and HR (lower founder stress)."
        ) {
            Text("R&D & Innovation Budget: ${BusinessEngine.formatINR(db.rdBudgetWeekly)}/wk", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            Slider(
                value = db.rdBudgetWeekly.toFloat(),
                onValueChange = { vm.updateDepartmentBudgets(rd = (it / 5_000f).roundToLong() * 5_000L) },
                valueRange = 0f..150_000f
            )
            Text("Global Marketing Budget: ${BusinessEngine.formatINR(db.marketingBudgetWeekly)}/wk", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            Slider(
                value = db.marketingBudgetWeekly.toFloat(),
                onValueChange = { vm.updateDepartmentBudgets(marketing = (it / 5_000f).roundToLong() * 5_000L) },
                valueRange = 0f..150_000f
            )
            Text("HR & Culture Budget: ${BusinessEngine.formatINR(db.hrBudgetWeekly)}/wk", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            Slider(
                value = db.hrBudgetWeekly.toFloat(),
                onValueChange = { vm.updateDepartmentBudgets(hr = (it / 5_000f).roundToLong() * 5_000L) },
                valueRange = 0f..100_000f
            )
        }
    }

    // 4. PHASE 4: Commercial Real Estate & Rental Income
    item(key = "corp_real_estate_card") {
        val totalVal = BusinessEngine.getRealEstateTotalValue(s)
        val dailyRent = BusinessEngine.getRealEstateDailyRent(s)
        SectionCard(
            title = "Commercial Real Estate & Rental Empire",
            badge = "+${BusinessEngine.formatINR(dailyRent)}/d Rent",
            badgeColor = EmeraldBright,
            subtitle = "Portfolio Value: ${BusinessEngine.formatINR(totalVal)} • Properties appreciate weekly, pay daily rent, and cut your shop rent.",
            accentBorder = true
        ) {
            GameCatalog.realEstateCatalog.forEach { prop ->
                val owned = s.ownedRealEstate.firstOrNull { it.propertyId == prop.id }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (owned != null) GoldAccent.copy(alpha = 0.10f) else BgCard,
                    border = BorderStroke(1.dp, if (owned != null) BorderGold else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(prop.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${BusinessEngine.formatINR(prop.dailyRentIncome)}/d", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text("${prop.cityTag} • -${prop.rentDiscountPct}% Shop Rent • ${prop.description}", fontSize = 11.sp, color = TextMuted)
                        if (owned != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            LedgerRow("Current Market Value", BusinessEngine.formatINR(owned.currentValue), GoldChampagne, bold = true)
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { vm.sellRealEstate(prop.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Sell Property (${BusinessEngine.formatINR(owned.currentValue)})", fontSize = 11.5.sp, color = GoldAccent)
                            }
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { vm.buyRealEstate(prop.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Buy Property (${BusinessEngine.formatINR(prop.purchaseCost)})", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
