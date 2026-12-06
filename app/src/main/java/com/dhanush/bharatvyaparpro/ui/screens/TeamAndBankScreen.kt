package com.dhanush.bharatvyaparpro.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.AccountingEngine
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.EconomyEngine
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import kotlin.math.max
import java.util.Locale
import kotlin.math.roundToLong

fun LazyListScope.teamAndBankSection(
    s: GameState,
    vm: GameViewModel,
    showBankingOnly: Boolean = false,
    showTalentOnly: Boolean = false
) {
    if (!showBankingOnly) {
    item(key = "team_staff_card") {
        val staffSum = BusinessEngine.getStaffSummary(s)
        SectionCard(
            title = "Corporate Talent & Teams",
            badge = "${staffSum.count} Staff • ${BusinessEngine.formatINR(staffSum.totalWages)}/wk",
            subtitle = "Build your corporate team to scale capacity, accelerate B2B sales, and reduce executive stress.",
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

    item(key = "team_licenses_card") {
        val compScore = BusinessEngine.getComplianceScore(s)
        SectionCard(
            title = "Corporate Registrations & Governance",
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
    if (!showTalentOnly) {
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
            val refi = AccountingEngine.getRefinanceQuote(s)
            if (refi.canRefinance) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { vm.refinanceLoans() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                ) {
                    Text(
                        "Refinance Debt to ${String.format(Locale.US, "%.2f%%", refi.newRate * 100.0)} (Save ~${BusinessEngine.formatINR(refi.annualInterestSavings)}/yr)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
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
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("Promoter Stake", String.format(Locale.US, "%.1f%%", ipo.promoterOwnershipPct), SkyInfo, Modifier.weight(1f))
                    StatTile("Institutions", String.format(Locale.US, "%.1f%% (%.1fx IPO)", ipo.institutionalOwnershipPct, ipo.ipoSubscriptionMultiple), PurpleRoyal, Modifier.weight(1f))
                }
                if (s.ipoPriceHistory.size >= 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    InteractiveStockSparkline(prices = s.ipoPriceHistory)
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



    // UPDATE v27: Venture Capital — Invest in High-Growth Indian Startups
    item(key = "bank_vc_startups_card") {
        val vcVal = AccountingEngine.getVcPortfolioTotalValue(s)
        SectionCard(
            title = "Venture Capital — Indian Startup Desk",
            badge = "VC Value ${BusinessEngine.formatINR(vcVal)}",
            badgeColor = PurpleRoyal,
            subtitle = "Back promising Indian startups for asymmetric equity growth; valuations evolve weekly with market regimes.",
            accentBorder = true
        ) {
            GameCatalog.vcStartupOffers.forEach { stp ->
                val activeInv = s.vcPortfolio.firstOrNull { it.id == stp.id && it.status == "ACTIVE" }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, if (activeInv != null) PurpleRoyal else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${stp.startupName} (${stp.sector})", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (activeInv != null) {
                                Text(BusinessEngine.formatINR(activeInv.currentValuation), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                            }
                        }
                        Text(stp.description, fontSize = 10.5.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(5.dp))
                        if (activeInv != null) {
                            OutlinedButton(
                                onClick = { vm.exitVcStartup(stp.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Exit Stake (${BusinessEngine.formatINR(activeInv.currentValuation)})", fontSize = 11.sp, color = GoldAccent)
                            }
                        } else {
                            Button(
                                onClick = { vm.investInVcStartup(stp.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Invest Seed Ticket (${BusinessEngine.formatINR(stp.ticketSize)})", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // PHASE 5: Interactive NSE / BSE Stock Market & Treasury Trading
    item(key = "bank_nse_trading_card") {
        val portVal = BusinessEngine.getTreasuryPortfolioValue(s)
        SectionCard(
            title = "NSE / BSE Stock Market & Treasury",
            badge = "Portfolio: ${BusinessEngine.formatINR(portVal)}",
            badgeColor = EmeraldBright,
            subtitle = "Market Regime: ${EconomyEngine.getMarketRegimeLabel(s.macroEconomy.marketRegime)} • Live charts & dividends.",
            accentBorder = true
        ) {
            GameCatalog.treasuryStocks.forEach { stock ->
                val curPrice = BusinessEngine.getStockPrice(s, stock.symbol)
                val hist = s.stockPriceHistory[stock.symbol] ?: listOf(stock.basePrice, curPrice)
                val changePct = ((curPrice - stock.basePrice) / stock.basePrice) * 100.0
                val holding = s.treasuryHoldings.firstOrNull { it.symbol == stock.symbol }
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${stock.symbol} • ${stock.sector}", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                Text(stock.name, fontSize = 11.sp, color = TextMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(BusinessEngine.formatPrice(curPrice), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (changePct >= 0) EmeraldBright else RedLoss)
                                Text(
                                    String.format(Locale.US, "%s%.1f%%", if (changePct >= 0) "+" else "", changePct),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (changePct >= 0) EmeraldBright else RedLoss
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        InteractiveStockSparkline(prices = hist)
                        if (holding != null && holding.shares > 0) {
                            val holdVal = (holding.shares * curPrice).roundToLong()
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Owned: ${holding.shares} shares • Value: ${BusinessEngine.formatINR(holdVal)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SkyInfo
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.buyTreasuryStock(stock.symbol, 25_000L) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("Buy ₹25K", fontSize = 11.5.sp)
                            }
                            if (holding != null && holding.shares > 0) {
                                OutlinedButton(
                                    onClick = { vm.sellTreasuryStock(stock.symbol) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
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

    }

    // UPDATE v24: Founder Lifestyle & Personal Wealth
    if (!showBankingOnly) {
    item(key = "founder_luxury_lifestyle_card") {
        SectionCard(
            title = "Founder Lifestyle & Personal Wealth",
            badge = "${s.ownedLuxuryAssetIds.size} / ${GameCatalog.luxuryAssets.size} Owned",
            badgeColor = GoldAccent,
            subtitle = "Acquire luxury homes, vehicles, yachts, and jets to grow personal wealth and public prestige."
        ) {
            GameCatalog.luxuryAssets.forEach { lux ->
                val owned = lux.id in s.ownedLuxuryAssetIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (owned) GoldAccent.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, if (owned) BorderGold else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(lux.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(lux.category, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        }
                        Text("${lux.description} (+${lux.reputationGain} Rep, -${lux.stressRelief} Stress)", fontSize = 11.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (owned) {
                            Text("OWNED IN PERSONAL PORTFOLIO ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(
                                onClick = { vm.buyLuxuryAsset(lux.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Acquire (${BusinessEngine.formatINR(lux.cost)})", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
    }


    // UPDATE v26: Family Office & Succession Legacy
    if (!showBankingOnly) {
    item(key = "founder_family_office_succession_card") {
        var heirInput by remember { mutableStateOf(s.succession.heirName.ifBlank { "Aarav ${s.playerName}" }) }
        val foTotal = AccountingEngine.getFamilyOfficeTotalValue(s)
        val succ = s.succession
        val nextTrainFee = 45_000L * (succ.heirTrainingLevel + 1).toLong()
        SectionCard(
            title = "Family Office & Succession Planning",
            badge = "Legacy ${succ.legacyScore}/100",
            badgeColor = PurpleRoyal,
            subtitle = "Family Office Value: ${BusinessEngine.formatINR(foTotal)} • Build generational wealth and train your successor.",
            accentBorder = true
        ) {
            Text("FAMILY OFFICE FUNDS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            Spacer(modifier = Modifier.height(4.dp))
            GameCatalog.familyOfficeOfferings.forEach { (fId, label, pair) ->
                val (amt, _) = pair
                val owned = s.familyOfficeAssets.firstOrNull { it.id == fId }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (owned != null) {
                                Text(BusinessEngine.formatINR(owned.currentValue), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.investInFamilyOffice(fId) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("Invest ${BusinessEngine.formatINR(amt)}", fontSize = 11.sp)
                            }
                            if (owned != null) {
                                OutlinedButton(
                                    onClick = { vm.redeemFamilyOfficeAsset(fId) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text("Redeem", fontSize = 11.sp, color = GoldAccent)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("SUCCESSION & FAMILY TRUST", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            Spacer(modifier = Modifier.height(4.dp))
            if (succ.heirName.isBlank()) {
                OutlinedTextField(
                    value = heirInput,
                    onValueChange = { heirInput = it },
                    label = { Text("Designate Heir / Successor Name", fontSize = 11.5.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            } else {
                LedgerRow("Designated Heir", succ.heirName, GoldChampagne, bold = true)
                LedgerRow("Heir Readiness Level", "Level ${succ.heirTrainingLevel} / 5", EmeraldBright)
                LedgerRow("Family Trust Status", if (succ.familyTrustEstablished) "Active & Protected ✓" else "Unlocks at Level 3", SkyInfo)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { vm.appointOrMentorHeir(heirInput) },
                enabled = succ.heirTrainingLevel < 5,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    if (succ.heirTrainingLevel < 5)
                        "Mentor Successor to Lvl ${succ.heirTrainingLevel + 1} (${BusinessEngine.formatINR(nextTrainFee)})"
                    else
                        "Succession Plan Complete ✓",
                    fontSize = 11.5.sp
                )
            }
        }
    }
    }

    // UPDATE v25: Hardened 3-Slot Checksum Save Recovery Center
    if (!showBankingOnly) {
    item(key = "save_recovery_slots_card") {
        val slots = vm.saveSlots
        SectionCard(
            title = "Hardened Save Recovery (3-Slot CRC32)",
            badge = "${slots.count { it.checksumValid }} Verified",
            badgeColor = EmeraldBright,
            subtitle = "Every auto-save rotates across 3 CRC32-verified slots to prevent corruption."
        ) {
            if (slots.isEmpty()) {
                Text("No rotating save slots recorded yet.", fontSize = 11.5.sp, color = TextMuted)
            } else {
                slots.forEach { slot ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        shape = RoundedCornerShape(9.dp),
                        color = BgCard,
                        border = BorderStroke(1.dp, if (slot.checksumValid) EmeraldPrimary.copy(alpha = 0.45f) else RedLoss)
                    ) {
                        Row(
                            modifier = Modifier.padding(9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Slot #${slot.slotIndex + 1} • ${if (slot.checksumValid) "VERIFIED ✓" else "CORRUPT"}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (slot.checksumValid) EmeraldBright else RedLoss
                                )
                                Text(
                                    "Day ${slot.dayNumber} • ${slot.companyName} • NW ${BusinessEngine.formatINR(slot.netWorth)}",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                            OutlinedButton(
                                onClick = { vm.restoreSaveSlot(slot.slotIndex) },
                                enabled = slot.checksumValid,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text("Restore", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (!showBankingOnly) {
    item(key = "bank_founder_backup_card") {
        val context = LocalContext.current
        val f = s.founder
        var saveCodeInput by remember { mutableStateOf("") }
        SectionCard(
            title = "Founder Health & Save Backup (v${s.saveVersion})",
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
