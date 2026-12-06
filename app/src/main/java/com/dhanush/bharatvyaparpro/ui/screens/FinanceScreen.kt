package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.engine.AccountingEngine
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.ObligationScheduler
import com.dhanush.bharatvyaparpro.model.BusinessTemplate
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.ObligationDirection
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import com.dhanush.bharatvyaparpro.model.ReportPeriod
import com.dhanush.bharatvyaparpro.model.WeeklyPnL
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale

fun LazyListScope.financeSection(
    s: GameState,
    activeBiz: OwnedBusiness,
    activeTpl: BusinessTemplate,
    pnl: WeeklyPnL,
    vm: GameViewModel
) {
    // 1. Profit & Loss + GST Ledger (Simple English)
    item(key = "fin_pnl_simple") {
        SectionCard(
            title = "Profit & Loss (${activeTpl.name})",
            badge = "${pnl.weeklyUnits} orders/wk",
            subtitle = "Simple weekly breakdown of sales, costs, taxes, and profit.",
            accentBorder = true
        ) {
            SectionLabel("Money Coming In (Before GST)", SkyInfo)
            LedgerRow("Cash & UPI Sales", BusinessEngine.formatINR(pnl.cashUpiSales), EmeraldBright)
            LedgerRow("Credit Sales (Udhaar)", BusinessEngine.formatINR(pnl.newUdhaarGiven), GoldAccent)
            LedgerRow("Total Weekly Sales", BusinessEngine.formatINR(pnl.grossSales), bold = true)

            Spacer(modifier = Modifier.height(6.dp))
            SectionLabel("Direct Material Costs", SkyInfo)
            LedgerRow("Materials & Direct Cost", "-${BusinessEngine.formatINR(pnl.cogs)}")
            if (pnl.spoilage > 0L) {
                LedgerRow("Waste & Spoilage", "-${BusinessEngine.formatINR(pnl.spoilage)}")
            }
            LedgerRow(String.format(Locale.US, "Gross Profit (%.1f%%)", pnl.grossMarginPct), BusinessEngine.formatINR(pnl.grossProfit), EmeraldBright, bold = true)

            Spacer(modifier = Modifier.height(6.dp))
            SectionLabel("Shop & Staff Expenses", SkyInfo)
            LedgerRow("Staff Wages", "-${BusinessEngine.formatINR(pnl.allocatedWages)}")
            if (pnl.staffPfEsic > 0L) LedgerRow("PF & ESIC", "-${BusinessEngine.formatINR(pnl.staffPfEsic)}")
            LedgerRow("Rent", "-${BusinessEngine.formatINR(pnl.rent)}")
            LedgerRow("Power & Utilities", "-${BusinessEngine.formatINR(pnl.utilities)}")
            LedgerRow("Marketing & Ads", "-${BusinessEngine.formatINR(pnl.marketing)}")
            LedgerRow("Upkeep & Fees", "-${BusinessEngine.formatINR(pnl.maintenance + pnl.platformAndPosFees)}")
            LedgerRow("Operating Profit (EBITDA)", BusinessEngine.formatINR(pnl.ebitda), SkyInfo, bold = true)

            Spacer(modifier = Modifier.height(6.dp))
            SectionLabel("Interest & Taxes", SkyInfo)
            LedgerRow("Equipment Wear (Non-Cash)", "-${BusinessEngine.formatINR(pnl.equipmentDepreciation)}")
            LedgerRow("Loan Interest", "-${BusinessEngine.formatINR(pnl.allocatedInterest)}", RedLoss)
            LedgerRow("Income Tax", "-${BusinessEngine.formatINR(pnl.incomeTaxProvision)}")
            LedgerRow(
                String.format(Locale.US, "NET PROFIT (₹%.1f / order)", pnl.netProfitPerOrder),
                BusinessEngine.formatINR(pnl.netProfit),
                valueColor = if (pnl.netProfit >= 0) EmeraldBright else RedLoss,
                bold = true,
                highlightBg = true
            )

            Spacer(modifier = Modifier.height(8.dp))
            SectionLabel("GST Tax Ledger (Paid on Day 20)", PurpleRoyal)
            LedgerRow("GST Collected − Input Credit", "${BusinessEngine.formatINR(pnl.outputGst)} − ${BusinessEngine.formatINR(pnl.inputTaxCredit)}", TextMuted)
            LedgerRow("Pending GST to Pay", BusinessEngine.formatINR(s.gstLiabilityPayable), if (s.gstLiabilityPayable > 0L) RedLoss else EmeraldBright, bold = true)
            if (s.gstLiabilityPayable > 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(onClick = { vm.remitGstLiabilityManually() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(9.dp)) {
                    Text("Pay Pending GST Now (${BusinessEngine.formatINR(s.gstLiabilityPayable)} • +3 CIBIL)", fontSize = 11.5.sp)
                }
            }
        }
    }

    // 2. Balance Sheet (What You Own vs. What You Owe)
    item(key = "fin_balance_sheet") {
        val bs = BusinessEngine.calculateBalanceSheet(s)
        val (bLoan, wPay, supCred) = BusinessEngine.getLiabilitiesBreakdown(s)
        SectionCard(
            title = "Balance Sheet (Own vs. Owe)",
            badge = "Net Worth ${BusinessEngine.formatINR(bs.ownerNetEquity)}",
            badgeColor = if (bs.ownerNetEquity >= 0) EmeraldBright else RedLoss,
            subtitle = "Company Net Worth = What your business owns minus what it owes."
        ) {
            SectionLabel("What Your Business Owns", EmeraldBright)
            LedgerRow("Bank Cash", BusinessEngine.formatINR(bs.bankCash), if (bs.bankCash >= 0) EmeraldBright else RedLoss)
            LedgerRow("Pending Customer Bills (Udhaar)", BusinessEngine.formatINR(bs.customerUdhaar), GoldAccent)
            LedgerRow("Stock & Inventory", BusinessEngine.formatINR(bs.inventoryOnHand))
            LedgerRow("Fixed Deposits & Stocks", BusinessEngine.formatINR(bs.fixedDepositsValue + bs.shortTermInvestments), SkyInfo)
            LedgerRow("Companies, Plants & HQ", BusinessEngine.formatINR(bs.fixedAssetsNet + bs.factoriesAndSupplyValue + bs.corporateHqValue + bs.acquiredRivalsValue))
            LedgerRow("Properties, Hubs, Patents & VC", BusinessEngine.formatINR(bs.realEstateValue + bs.subsidiariesAndHubsValue + bs.intangiblePatentsValue + bs.vcPortfolioValue))
            LedgerRow("Total Business Assets", BusinessEngine.formatINR(bs.totalAssets), SkyInfo, bold = true)

            Spacer(modifier = Modifier.height(6.dp))
            SectionLabel("What Your Business Owes", RedLoss)
            LedgerRow("Bank Loans", "-${BusinessEngine.formatINR(bLoan)}", RedLoss)
            LedgerRow("Supplier Bills & Credit", "-${BusinessEngine.formatINR(wPay + supCred)}", GoldAccent)
            if (wPay > 0L) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(onClick = { vm.settleSupplierPayables() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                    Text("Pay Supplier Bills Early (${BusinessEngine.formatINR(wPay)} • +4 CIBIL)", fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            LedgerRow("Pending GST Tax", "-${BusinessEngine.formatINR(bs.gstLiabilityPayable)}", PurpleRoyal)
            LedgerRow("Total Business Debt", "-${BusinessEngine.formatINR(bs.totalLiabilities)}", RedLoss, bold = true)
            LedgerRow(
                "COMPANY NET WORTH",
                BusinessEngine.formatINR(bs.ownerNetEquity),
                if (bs.ownerNetEquity >= 0) EmeraldBright else RedLoss,
                bold = true,
                highlightBg = true
            )

            Spacer(modifier = Modifier.height(8.dp))
            SectionLabel("Business vs. Personal Wealth", PurpleRoyal)
            LedgerRow("Company Equity (Used for IPO)", BusinessEngine.formatINR(bs.ownerNetEquity), EmeraldBright)
            LedgerRow("Your Personal Assets", BusinessEngine.formatINR(bs.founderPersonalNetWorth), GoldChampagne)
            LedgerRow("Family Office Funds", BusinessEngine.formatINR(bs.familyOfficeNetWorth), SkyInfo)
            LedgerRow("Combined Total Wealth", BusinessEngine.formatINR(bs.consolidatedGroupNetWorth), GoldAccent, bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = { vm.collectUdhaarManually() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                Text("Collect Pending Customer Bills (${BusinessEngine.formatINR(s.udhaarReceivable)})", fontSize = 12.sp)
            }
        }
    }

    // 3. 30 / 60 / 90-Day Cash Forecast & Upcoming Bills
    item(key = "fin_forecast_and_bills") {
        val fc = AccountingEngine.forecastCashFlow(s)
        val risk = AccountingEngine.evaluateFinancialRisk(s)
        val upcoming = remember(s.totalDays, s.totalDebt, s.gstLiabilityPayable, s.plannedCapexReserve, s.activeContracts.size, s.fixedDeposits.size) {
            ObligationScheduler.buildUpcomingObligations(s, 30)
        }
        SectionCard(
            title = "Cash Forecast & Upcoming Bills",
            badge = risk.statusLabel,
            badgeColor = if (risk.isInsolvencyRisk || risk.hasNegativeEbitda) RedLoss else EmeraldBright,
            subtitle = "Estimated bank balance over the next 30, 60, and 90 days."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                StatTile("+30 Days", BusinessEngine.formatINR(fc.projected30dCash), if (fc.projected30dCash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                StatTile("+60 Days", BusinessEngine.formatINR(fc.projected60dCash), if (fc.projected60dCash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                StatTile("+90 Days", BusinessEngine.formatINR(fc.projected90dCash), if (fc.projected90dCash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            LedgerRow("Cash Runway", if (fc.runwayDays >= 999) "Safe (Cash Positive)" else "${fc.runwayDays} Days", if (fc.runwayDays < 30) RedLoss else EmeraldBright)
            LedgerRow("Debt vs. Net Worth", String.format(Locale.US, "%.2fx", risk.debtToEquityRatio))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                OutlinedButton(onClick = { vm.updatePlannedCapex(0L) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 2.dp)) { Text("CapEx ₹0", fontSize = 10.5.sp) }
                OutlinedButton(onClick = { vm.updatePlannedCapex(90_000L) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 2.dp)) { Text("CapEx ₹90K", fontSize = 10.5.sp) }
                OutlinedButton(onClick = { vm.updatePlannedCapex(300_000L) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 2.dp)) { Text("CapEx ₹3L", fontSize = 10.5.sp) }
            }
            if (upcoming.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                SectionLabel("Next 30 Days Scheduled Payments", GoldAccent)
                upcoming.take(6).forEach { ob ->
                    val isIn = ob.direction == ObligationDirection.INFLOW
                    LedgerRow(
                        label = "Day ${ob.dueDay} • ${ob.title}",
                        value = "${if (isIn) "+" else "-"}${BusinessEngine.formatINR(ob.amount)}",
                        valueColor = if (isIn) EmeraldBright else RedLoss
                    )
                }
            }
        }
    }

    // 4. Period Summary (Weekly / Monthly / Quarterly / Yearly)
    item(key = "fin_period_summary") {
        var selectedPeriod by remember { mutableStateOf(ReportPeriod.MONTHLY) }
        val periodRep = remember(s.totalDays, s.cash, s.monthlySummaries.size, selectedPeriod) {
            AccountingEngine.buildComparativePeriodReport(s, selectedPeriod)
        }
        val cfs = remember(s.totalDays, s.cash, s.cashTransactions.size, selectedPeriod) {
            AccountingEngine.buildCashFlowStatement(s, selectedPeriod)
        }
        SectionCard(
            title = "Period Summary & Cash Flow",
            badge = periodRep.label,
            badgeColor = SkyInfo
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                ReportPeriod.entries.forEach { rp ->
                    FilterChip(
                        selected = selectedPeriod == rp,
                        onClick = { selectedPeriod = rp },
                        label = { Text(rp.name.take(3), fontSize = 10.5.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LedgerRow("Sales", BusinessEngine.formatINR(periodRep.revenue), bold = true)
            LedgerRow("Net Profit", BusinessEngine.formatINR(periodRep.netProfit), if (periodRep.netProfit >= 0) EmeraldBright else RedLoss, bold = true)
            LedgerRow("Operating Cash Flow", "${if (cfs.operatingCashFlow >= 0) "+" else ""}${BusinessEngine.formatINR(cfs.operatingCashFlow)}", if (cfs.operatingCashFlow >= 0) EmeraldBright else RedLoss)
            LedgerRow("Investing Cash Flow", "${if (cfs.investingCashFlow >= 0) "+" else ""}${BusinessEngine.formatINR(cfs.investingCashFlow)}", SkyInfo)
            LedgerRow("Loans & Equity Cash Flow", "${if (cfs.financingCashFlow >= 0) "+" else ""}${BusinessEngine.formatINR(cfs.financingCashFlow)}", GoldAccent)
        }
    }

    // 5. Searchable Cash Book
    item(key = "fin_cash_book") {
        var filterMode by remember { mutableIntStateOf(0) }
        var searchQuery by remember { mutableStateOf("") }
        val baseList = when (filterMode) {
            1 -> s.cashTransactions.filter { it.isInflow }
            2 -> s.cashTransactions.filter { !it.isInflow }
            else -> s.cashTransactions
        }
        val filteredTxns = if (searchQuery.isBlank()) baseList else baseList.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.detail.contains(searchQuery, ignoreCase = true)
        }
        SectionCard(
            title = "Cash Book (Every Transaction)",
            badge = "${filteredTxns.size} Entries",
            badgeColor = SkyInfo,
            subtitle = "Every rupee coming in (+) or going out (−) of your bank."
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search sales, loan, tax, stock...", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = filterMode == 0, onClick = { filterMode = 0 }, label = { Text("All", fontSize = 11.sp) })
                FilterChip(selected = filterMode == 1, onClick = { filterMode = 1 }, label = { Text("Money In (+)", fontSize = 11.sp) })
                FilterChip(selected = filterMode == 2, onClick = { filterMode = 2 }, label = { Text("Money Out (−)", fontSize = 11.sp) })
            }
            Spacer(modifier = Modifier.height(8.dp))
            filteredTxns.take(25).forEach { txn ->
                val amtColor = if (txn.isInflow) EmeraldBright else RedLoss
                val signPrefix = if (txn.isInflow) "+" else ""
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Day ${txn.dayNumber} • ${txn.category}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                            Text(txn.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(txn.detail, fontSize = 11.sp, color = TextMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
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
