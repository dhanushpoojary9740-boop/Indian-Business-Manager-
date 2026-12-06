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
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

/**
 * Cleanly separated Money sub-screens:
 * sectionMode == 1 -> Bank (Loans, FDs, Supplier Credit, Insurance, Tax & Audits)
 * sectionMode == 2 -> Market (IPO, NSE Stocks, Startups VC, Equity Rounds & Exports)
 * sectionMode == 3 -> Team & You (Staff, Licenses & Grants, Lifestyle, Family Office & Backups)
 */
fun LazyListScope.teamAndBankSection(
    s: GameState,
    sectionMode: Int,
    vm: GameViewModel
) {
    when (sectionMode) {
        // =============================================================
        // MODE 1: BANK (Loans, Fixed Deposits, Credit, Insurance, Audit)
        // =============================================================
        1 -> {
            item(key = "bank_loans") {
                val weeklyInterest = (s.totalDebt * (s.loanInterestRate / 52.0)).roundToLong()
                SectionCard(
                    title = "Credit Score & Bank Loans",
                    badge = "Debt ${BusinessEngine.formatINR(s.totalDebt)}",
                    badgeColor = if (s.totalDebt > 0) RedLoss else EmeraldBright,
                    accentBorder = true
                ) {
                    LiveCibilGaugeBar(cibilScore = s.cibilScore, interestRate = s.loanInterestRate)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Total Loan", BusinessEngine.formatINR(s.totalDebt), RedLoss, Modifier.weight(1f))
                        StatTile("Interest / Wk", BusinessEngine.formatINR(weeklyInterest), TextPrimary, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { vm.takeLoan(50_000L) }, modifier = Modifier.weight(1f).bouncyPressScale(0.97f), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("₹50K Shishu", fontSize = 10.5.sp)
                        }
                        Button(onClick = { vm.takeLoan(300_000L) }, modifier = Modifier.weight(1f).bouncyPressScale(0.97f), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("₹3L Kishore", fontSize = 10.5.sp)
                        }
                        Button(onClick = { vm.takeLoan(1_000_000L) }, modifier = Modifier.weight(1f).bouncyPressScale(0.97f), shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 4.dp)) {
                            Text("₹10L Tarun", fontSize = 10.5.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { vm.repayLoan(25_000L) }, modifier = Modifier.weight(1f)) { Text("Pay ₹25K", fontSize = 11.sp) }
                        OutlinedButton(onClick = { vm.repayLoan(100_000L) }, modifier = Modifier.weight(1f)) { Text("Pay ₹1L", fontSize = 11.sp) }
                        OutlinedButton(onClick = { vm.repayLoan(Long.MAX_VALUE) }, modifier = Modifier.weight(1f)) { Text("Pay All", fontSize = 11.sp) }
                    }
                    if (s.activeLoans.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        SectionLabel("Active Loans (${s.activeLoans.size})", SkyInfo)
                        s.activeLoans.forEach { ln ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = BgCard,
                                border = BorderStroke(1.dp, BorderSlate)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(ln.lenderName, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text(BusinessEngine.formatINR(ln.outstandingPrincipal), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RedLoss)
                                    }
                                    Text(
                                        "Rate ${String.format(Locale.US, "%.2f%%", ln.annualInterestRate * 100.0)} • EMI ${BusinessEngine.formatINR(ln.emiAmount)}/mo • ${ln.remainingInstallments} left",
                                        fontSize = 10.5.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                    val refi = AccountingEngine.getRefinanceQuote(s)
                    if (refi.canRefinance) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { vm.refinanceLoans() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                        ) {
                            Text(
                                "Lower Loan Rate to ${String.format(Locale.US, "%.2f%%", refi.newRate * 100.0)} (Save ~${BusinessEngine.formatINR(refi.annualInterestSavings)}/yr)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item(key = "bank_fds") {
                val fdTotal = BusinessEngine.getFixedDepositTotalValue(s)
                SectionCard(
                    title = "Bank Fixed Deposits",
                    badge = "Saved ${BusinessEngine.formatINR(fdTotal)}",
                    badgeColor = EmeraldBright,
                    subtitle = "Park extra cash in safe bank FDs to earn steady interest."
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.bookFixedDeposit(25_000L, 14) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("₹25K • 14d", fontSize = 11.5.sp)
                        }
                        Button(
                            onClick = { vm.bookFixedDeposit(100_000L, 30) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                        ) {
                            Text("₹1L • 30d", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (s.fixedDeposits.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        s.fixedDeposits.forEach { fd ->
                            val daysLeft = max(0L, fd.maturityDay - s.totalDays)
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = BgCard,
                                border = BorderStroke(1.dp, BorderSlate)
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fd.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        Text("${BusinessEngine.formatINR(fd.principal)} • Ready in ${daysLeft}d", fontSize = 11.sp, color = EmeraldBright)
                                    }
                                    OutlinedButton(onClick = { vm.breakFixedDepositEarly(fd.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                        Text("Withdraw", fontSize = 11.sp, color = GoldAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "bank_credit_insurance") {
                val totalSupCred = BusinessEngine.getTotalSupplierCreditOwed(s)
                val monthlyIns = BusinessEngine.getMonthlyInsurancePremium(s)
                SectionCard(
                    title = "Supplier Credit & Insurance",
                    badge = "Credit ${BusinessEngine.formatINR(totalSupCred)}",
                    badgeColor = GoldAccent,
                    subtitle = "Short-term vendor credit and business insurance (${BusinessEngine.formatINR(monthlyIns)}/30d)."
                ) {
                    if (s.activeSupplierCredits.isNotEmpty()) {
                        SectionLabel("Active Supplier Credit", RedLoss)
                        s.activeSupplierCredits.forEach { sc ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = BgCard,
                                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f))
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sc.supplierName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("Owed ${BusinessEngine.formatINR(sc.principalOwed)} • Due ${sc.daysRemaining}d (${sc.earlyDiscountPct}% early off)", fontSize = 10.5.sp, color = GoldChampagne)
                                    }
                                    Button(onClick = { vm.settleSupplierCreditEarly(sc.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp), shape = RoundedCornerShape(8.dp)) {
                                        Text("Pay Early", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    val supLimit = BusinessEngine.getSupplierCreditLimit(s)
                    val supUtilPct = BusinessEngine.getSupplierCreditUtilizationPct(s)
                    SectionLabel("Get Supplier Credit (Limit ${BusinessEngine.formatINR(supLimit)} • $supUtilPct% Used)", SkyInfo)
                    GameCatalog.supplierCreditOffers.forEach { offer ->
                        val active = s.activeSupplierCredits.any { it.id == offer.id }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${offer.supplierName} (${offer.dueInDays}d)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Early -${offer.discountIfPaidEarlyPct}% • Late +${offer.penaltyLatePct}%", fontSize = 10.5.sp, color = TextMuted)
                                }
                                OutlinedButton(onClick = { vm.takeSupplierCredit(offer.id) }, enabled = !active, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                    Text(if (active) "Active" else "+${BusinessEngine.formatINR(offer.creditAmount)}", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Business Insurance", PurpleRoyal)
                    GameCatalog.insurancePolicies.forEach { pol ->
                        val active = pol.id in s.activeInsuranceIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) PurpleRoyal.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pol.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("${BusinessEngine.formatINR(pol.monthlyPremium)}/30d • Covers up to ${BusinessEngine.formatINR(pol.maxClaimPayout)}", fontSize = 10.5.sp, color = TextMuted)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (active) {
                                        OutlinedButton(onClick = { vm.fileInsuranceClaim(pol.id) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                                            Text("Claim", fontSize = 10.5.sp, color = GoldAccent)
                                        }
                                    }
                                    Switch(checked = active, onCheckedChange = { vm.toggleInsurancePolicy(pol.id) })
                                }
                            }
                        }
                    }
                }
            }

            item(key = "bank_tax_audit") {
                val tt = s.taxTracker
                val daysSinceTax = s.totalDays - tt.lastAdvanceTaxDay
                val canFileTax = tt.lastAdvanceTaxDay == 0L || daysSinceTax >= 14L
                val readiness = BusinessEngine.getAuditReadinessScore(s)
                SectionCard(
                    title = "Advance Tax & Books Audit",
                    badge = "$readiness% Clean",
                    badgeColor = EmeraldBright,
                    subtitle = "Pay advance tax and check your books to boost CIBIL and avoid penalties."
                ) {
                    Button(
                        onClick = { vm.payAdvanceTaxBundle() },
                        enabled = canFileTax,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            if (canFileTax) "Pay Advance Tax (₹15,000 • +6 CIBIL)"
                            else "Available Again in ${14L - daysSinceTax}d",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { vm.runAuditCheck(isDeepCaAudit = false) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                            Text("Quick Check (₹1.5K)", fontSize = 11.5.sp)
                        }
                        Button(
                            onClick = { vm.runAuditCheck(isDeepCaAudit = true) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                        ) {
                            Text("CA Audit (₹4.5K)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // =============================================================
        // MODE 2: MARKET (IPO, Stock Market, Startup VC, Equity Rounds)
        // =============================================================
        2 -> {
            item(key = "market_ipo") {
                val ipo = s.ipoState
                SectionCard(
                    title = "Your Company IPO",
                    badge = if (ipo.isListed) ipo.tickerSymbol else "Private",
                    badgeColor = if (ipo.isListed) EmeraldBright else GoldAccent,
                    subtitle = if (ipo.isListed) "${ipo.exchangeTier} • Publicly traded company" else "Grow your company Net Worth to ₹15 Lakh to go public on NSE/BSE.",
                    accentBorder = true,
                    shimmer = ipo.isListed
                ) {
                    if (ipo.isListed) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatTile("Share Price", BusinessEngine.formatPrice(ipo.sharePrice), EmeraldBright, Modifier.weight(1f))
                            StatTile("Market Value", BusinessEngine.formatINR(BusinessEngine.getMarketCap(s)), GoldAccent, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatTile("Your Stake", String.format(Locale.US, "%.1f%%", ipo.promoterOwnershipPct), SkyInfo, Modifier.weight(1f))
                            StatTile("Big Investors", String.format(Locale.US, "%.1f%%", ipo.institutionalOwnershipPct), PurpleRoyal, Modifier.weight(1f))
                        }
                        if (s.ipoPriceHistory.size >= 2) {
                            Spacer(modifier = Modifier.height(8.dp))
                            InteractiveStockSparkline(prices = s.ipoPriceHistory)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.issueSecondaryShares() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) { Text("Sell New Shares", fontSize = 11.5.sp) }
                            OutlinedButton(onClick = { vm.buyBackShares() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) { Text("Buy Back Shares", fontSize = 11.5.sp) }
                        }
                    } else {
                        Button(onClick = { vm.launchIpo(isMainboard = false) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                            Text("Launch SME IPO (Needs ₹15L Net Worth)", fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { vm.launchIpo(isMainboard = true) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                        ) {
                            Text("Launch Main NSE/BSE IPO (Needs ₹50L Net Worth)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item(key = "market_stocks") {
                val portVal = BusinessEngine.getTreasuryPortfolioValue(s)
                SectionCard(
                    title = "Indian Stock Market (NSE / BSE)",
                    badge = "Value ${BusinessEngine.formatINR(portVal)}",
                    badgeColor = EmeraldBright,
                    subtitle = "Market: ${EconomyEngine.getMarketRegimeLabel(s.macroEconomy.marketRegime)} • Buy quality stocks & earn weekly dividends."
                ) {
                    GameCatalog.treasuryStocks.forEach { stock ->
                        val curPrice = BusinessEngine.getStockPrice(s, stock.symbol)
                        val hist = s.stockPriceHistory[stock.symbol] ?: listOf(stock.basePrice, curPrice)
                        val changePct = ((curPrice - stock.basePrice) / stock.basePrice) * 100.0
                        val holding = s.treasuryHoldings.firstOrNull { it.symbol == stock.symbol }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${stock.symbol} • ${stock.sector}", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        Text(stock.name, fontSize = 11.sp, color = TextMuted)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(BusinessEngine.formatPrice(curPrice), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (changePct >= 0) EmeraldBright else RedLoss)
                                        Text(String.format(Locale.US, "%s%.1f%%", if (changePct >= 0) "+" else "", changePct), fontSize = 10.5.sp, color = if (changePct >= 0) EmeraldBright else RedLoss)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                InteractiveStockSparkline(prices = hist)
                                if (holding != null && holding.shares > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "You own ${holding.shares} shares (${BusinessEngine.formatINR((holding.shares * curPrice).roundToLong())})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SkyInfo
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { vm.buyTreasuryStock(stock.symbol, 25_000L) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                                        Text("Buy ₹25K", fontSize = 11.5.sp)
                                    }
                                    if (holding != null && holding.shares > 0) {
                                        OutlinedButton(onClick = { vm.sellTreasuryStock(stock.symbol) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                                            Text("Sell All", fontSize = 11.5.sp, color = GoldAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "market_vc_startups") {
                val vcVal = AccountingEngine.getVcPortfolioTotalValue(s)
                SectionCard(
                    title = "Invest in Indian Startups",
                    badge = "Value ${BusinessEngine.formatINR(vcVal)}",
                    badgeColor = PurpleRoyal,
                    subtitle = "Back growing startups early and sell your stake later for profit."
                ) {
                    GameCatalog.vcStartupOffers.forEach { stp ->
                        val activeInv = s.vcPortfolio.firstOrNull { it.id == stp.id && it.status == "ACTIVE" }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, if (activeInv != null) PurpleRoyal else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${stp.startupName} (${stp.sector})", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (activeInv != null) {
                                        Text(BusinessEngine.formatINR(activeInv.currentValuation), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                    }
                                }
                                Text(stp.description, fontSize = 11.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (activeInv != null) {
                                    OutlinedButton(onClick = { vm.exitVcStartup(stp.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                                        Text("Sell Stake (${BusinessEngine.formatINR(activeInv.currentValuation)})", fontSize = 11.5.sp, color = GoldAccent)
                                    }
                                } else {
                                    Button(onClick = { vm.investInVcStartup(stp.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                                        Text("Invest (${BusinessEngine.formatINR(stp.ticketSize)})", fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "market_investors_exports") {
                val nw = BusinessEngine.getNetWorth(s)
                SectionCard(
                    title = "Investor Funding & Bulk Export Deals",
                    badge = "${s.completedPartnerRoundIds.size} Rounds • ${s.completedExportOrderIds.size} Exports",
                    badgeColor = GoldAccent
                ) {
                    SectionLabel("Raise Investor Funding", GoldAccent)
                    GameCatalog.equityPartnerRounds.forEach { rd ->
                        val done = rd.id in s.completedPartnerRoundIds
                        val ok = nw >= rd.minNetWorth
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (done) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(rd.investorName, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(rd.capitalInjection)}", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text("${rd.focusTag} • +${rd.cibilBoost} CIBIL", fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                Button(
                                    onClick = { vm.closeEquityPartnerRound(rd.id) },
                                    enabled = !done && ok,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(
                                        when {
                                            done -> "Funding Closed ✓"
                                            !ok -> "Needs ${BusinessEngine.formatINR(rd.minNetWorth)} Net Worth"
                                            else -> "Raise +${BusinessEngine.formatINR(rd.capitalInjection)}"
                                        },
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("One-Time Bulk B2B Orders", SkyInfo)
                    GameCatalog.b2bExportOrders.forEach { ord ->
                        val done = ord.id in s.completedExportOrderIds
                        val ok = nw >= ord.minStageNetWorth
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (done) SkyInfo.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ord.buyerTitle, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(ord.payoutAmount)}", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text("${ord.corridorTag} • ${ord.description}", fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                OutlinedButton(
                                    onClick = { vm.fulfillB2bExportOrder(ord.id) },
                                    enabled = !done && ok,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(
                                        when {
                                            done -> "Order Done ✓"
                                            !ok -> "Needs ${BusinessEngine.formatINR(ord.minStageNetWorth)} Net Worth"
                                            else -> "Complete Order (+${BusinessEngine.formatINR(ord.payoutAmount)})"
                                        },
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // =============================================================
        // MODE 3: TEAM & YOU (Staff, Licenses, Grants, Lifestyle, Backups)
        // =============================================================
        else -> {
            item(key = "team_staff_welfare") {
                val staffSum = BusinessEngine.getStaffSummary(s)
                SectionCard(
                    title = "Staff & Team Perks",
                    badge = "${staffSum.count} Staff • ${BusinessEngine.formatINR(staffSum.totalWages)}/wk",
                    subtitle = "Hire staff to serve more buyers each day and lower your stress.",
                    accentBorder = true
                ) {
                    GameCatalog.staffRoles.forEach { role ->
                        val qty = s.staffCounts[role.id] ?: 0
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${role.title} ($qty)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("${role.description} • ${BusinessEngine.formatINR(role.weeklyWage)}/wk", fontSize = 11.sp, color = TextMuted)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Button(onClick = { vm.hireStaff(role.id) }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                        Text("+ Hire", fontSize = 11.5.sp)
                                    }
                                    if (qty > 0) {
                                        OutlinedButton(onClick = { vm.releaseStaff(role.id) }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                            Text("-", fontSize = 11.5.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Staff Welfare Perks", SkyInfo)
                    GameCatalog.staffWelfarePrograms.forEach { wp ->
                        val active = wp.id in s.activeWelfareIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(wp.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("+${wp.capacityGain} Cap • -${wp.stressDropWeekly} Stress/wk • ${BusinessEngine.formatINR(wp.weeklyCost)}/wk", fontSize = 10.5.sp, color = TextMuted)
                                }
                                Switch(checked = active, onCheckedChange = { vm.toggleWelfareProgram(wp.id) })
                            }
                        }
                    }
                }
            }

            item(key = "team_licenses_grants") {
                val compScore = BusinessEngine.getComplianceScore(s)
                SectionCard(
                    title = "Licenses & Govt Grants",
                    badge = "Score $compScore%",
                    badgeColor = GoldAccent,
                    subtitle = "Get official Indian registrations to unlock GST credits, grants, and IPO."
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedProgressRing(
                            progress = compScore / 100f,
                            centerText = "$compScore%",
                            label = "License Score",
                            ringColor = GoldAccent
                        )
                        AnimatedProgressRing(
                            progress = s.founder.reputation / 100f,
                            centerText = "${s.founder.reputation}",
                            label = "Reputation",
                            ringColor = EmeraldBright
                        )
                        AnimatedProgressRing(
                            progress = s.founder.health / 100f,
                            centerText = "${s.founder.health}",
                            label = "Health",
                            ringColor = SkyInfo
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    GameCatalog.licenses.forEach { lic ->
                        val active = s.licenses.contains(lic.id)
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lic.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    Text(lic.description, fontSize = 11.sp, color = TextMuted)
                                }
                                if (active) {
                                    Text("DONE ✓", color = EmeraldBright, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                } else {
                                    Button(onClick = { vm.obtainLicense(lic.id) }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                        Text(BusinessEngine.formatINR(lic.cost), fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Government Grants", EmeraldBright)
                    GameCatalog.govtSchemeGrants.forEach { gr ->
                        val lastDay = s.claimedGrantDays[gr.id] ?: -999L
                        val daysSince = s.totalDays - lastDay
                        val ready = compScore >= gr.minComplianceScore && daysSince >= gr.cooldownDays
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, if (ready) EmeraldPrimary.copy(alpha = 0.55f) else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(gr.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(gr.grantAmount)}", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text("${gr.bodyTag} • ${gr.description}", fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                Button(
                                    onClick = { vm.claimGovtSchemeGrant(gr.id) },
                                    enabled = ready,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(
                                        when {
                                            compScore < gr.minComplianceScore -> "Needs ${gr.minComplianceScore}% License Score"
                                            daysSince < gr.cooldownDays -> "Ready in ${gr.cooldownDays - daysSince}d"
                                            else -> "Claim Grant (+${BusinessEngine.formatINR(gr.grantAmount)})"
                                        },
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "you_lifestyle_family_office") {
                val f = s.founder
                var heirInput by remember { mutableStateOf(s.succession.heirName.ifBlank { "Aarav ${s.playerName}" }) }
                val foTotal = AccountingEngine.getFamilyOfficeTotalValue(s)
                val succ = s.succession
                val nextTrainFee = 45_000L * (succ.heirTrainingLevel + 1).toLong()

                SectionCard(
                    title = "Founder Life, Luxury & Family Office",
                    badge = "Age ${f.age} • Stress ${f.stress}/100",
                    badgeColor = GoldAccent,
                    subtitle = "Take breaks, buy personal wealth, and prepare your next-generation heir."
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { vm.founderAction("rest") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(9.dp)) {
                            Text("Rest Break\n₹3K (-25 Stress)", fontSize = 10.5.sp)
                        }
                        OutlinedButton(onClick = { vm.founderAction("gold") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(9.dp)) {
                            Text("Buy Gold\n₹25,000", fontSize = 10.5.sp, color = GoldAccent)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Luxury Assets (${s.ownedLuxuryAssetIds.size}/${GameCatalog.luxuryAssets.size})", GoldAccent)
                    GameCatalog.luxuryAssets.forEach { lux ->
                        val owned = lux.id in s.ownedLuxuryAssetIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (owned) GoldAccent.copy(alpha = 0.11f) else BgCard,
                            border = BorderStroke(1.dp, if (owned) BorderGold else BorderSlate)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lux.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("+${lux.reputationGain} Rep • -${lux.stressRelief} Stress", fontSize = 10.5.sp, color = TextMuted)
                                }
                                if (owned) {
                                    Text("OWNED ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(onClick = { vm.buyLuxuryAsset(lux.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                        Text(BusinessEngine.formatINR(lux.cost), fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Family Office Funds (${BusinessEngine.formatINR(foTotal)})", PurpleRoyal)
                    GameCatalog.familyOfficeOfferings.forEach { (fId, label, pair) ->
                        val (amt, _) = pair
                        val owned = s.familyOfficeAssets.firstOrNull { it.id == fId }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    if (owned != null) {
                                        Text(BusinessEngine.formatINR(owned.currentValue), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { vm.investInFamilyOffice(fId) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                                        Text("Invest ${BusinessEngine.formatINR(amt)}", fontSize = 11.sp)
                                    }
                                    if (owned != null) {
                                        OutlinedButton(onClick = { vm.redeemFamilyOfficeAsset(fId) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
                                            Text("Withdraw", fontSize = 11.sp, color = GoldAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Heir & Legacy (Score ${succ.legacyScore}/100)", SkyInfo)
                    if (succ.heirName.isBlank()) {
                        OutlinedTextField(
                            value = heirInput,
                            onValueChange = { heirInput = it },
                            label = { Text("Successor / Heir Name", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    } else {
                        LedgerRow("Successor", succ.heirName, GoldChampagne, bold = true)
                        LedgerRow("Training Level", "Level ${succ.heirTrainingLevel} / 5", EmeraldBright)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { vm.appointOrMentorHeir(heirInput) },
                        enabled = succ.heirTrainingLevel < 5,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp)
                    ) {
                        Text(
                            if (succ.heirTrainingLevel < 5) "Train Heir to Lvl ${succ.heirTrainingLevel + 1} (${BusinessEngine.formatINR(nextTrainFee)})"
                            else "Succession Complete ✓",
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            item(key = "you_save_backups") {
                val context = LocalContext.current
                val slots = vm.saveSlots
                var saveCodeInput by remember { mutableStateOf("") }
                SectionCard(
                    title = "Save Backups & Reset",
                    badge = "${slots.count { it.checksumValid }} Auto-Saves",
                    badgeColor = EmeraldBright,
                    subtitle = "Your game auto-saves into 3 safe backup slots."
                ) {
                    slots.forEach { slot ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, if (slot.checksumValid) EmeraldPrimary.copy(alpha = 0.45f) else RedLoss)
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Backup #${slot.slotIndex + 1} • Day ${slot.dayNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (slot.checksumValid) EmeraldBright else RedLoss)
                                    Text("${slot.companyName} • Net Worth ${BusinessEngine.formatINR(slot.netWorth)}", fontSize = 11.sp, color = TextMuted)
                                }
                                OutlinedButton(onClick = { vm.restoreSaveSlot(slot.slotIndex) }, enabled = slot.checksumValid, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                    Text("Restore", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = saveCodeInput,
                        onValueChange = { saveCodeInput = it },
                        label = { Text("Backup Code (Copy / Paste)") },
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
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(9.dp)
                        ) { Text("Copy Code", fontSize = 12.sp) }
                        OutlinedButton(onClick = { vm.importSaveCode(saveCodeInput) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(9.dp)) {
                            Text("Load Code", fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { vm.resetToSetup() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(9.dp)) {
                        Text("Start Brand New Game", color = RedLoss)
                    }
                }
            }
        }
    }
}
