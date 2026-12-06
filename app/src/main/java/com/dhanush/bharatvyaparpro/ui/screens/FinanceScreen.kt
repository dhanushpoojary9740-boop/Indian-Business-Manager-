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
import com.dhanush.bharatvyaparpro.model.BusinessTemplate
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import com.dhanush.bharatvyaparpro.model.WeeklyPnL
import com.dhanush.bharatvyaparpro.ui.components.LedgerRow
import com.dhanush.bharatvyaparpro.ui.components.SectionCard
import com.dhanush.bharatvyaparpro.ui.components.StatTile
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

    // UPDATE v24: 30 / 60 / 90-Day Cash Flow Forecasting & Financial Risk
    item(key = "acc_forecast_risk_card") {
        val fc = AccountingEngine.forecastCashFlow(s)
        val risk = AccountingEngine.evaluateFinancialRisk(s)
        val riskCol = when (risk.statusLabel) {
            "INSOLVENCY RISK" -> RedLoss
            "LIQUIDITY TIGHT", "HIGH LEVERAGE" -> GoldAccent
            else -> EmeraldBright
        }
        SectionCard(
            title = "30 / 60 / 90-Day Cash Flow Forecast & Risk",
            badge = risk.statusLabel,
            badgeColor = riskCol,
            subtitle = "Forward liquidity projections and balance-sheet solvency ratios.",
            accentBorder = true
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                StatTile("+30 Days Cash", BusinessEngine.formatINR(fc.projected30dCash), if (fc.projected30dCash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                StatTile("+60 Days Cash", BusinessEngine.formatINR(fc.projected60dCash), if (fc.projected60dCash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
                StatTile("+90 Days Cash", BusinessEngine.formatINR(fc.projected90dCash), if (fc.projected90dCash >= 0) EmeraldBright else RedLoss, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            LedgerRow("Projected Daily Net Cashflow", "${if (fc.dailyNetCashflow >= 0) "+" else ""}${BusinessEngine.formatINR(fc.dailyNetCashflow)}/day", if (fc.dailyNetCashflow >= 0) EmeraldBright else RedLoss)
            LedgerRow("Debt-to-Equity Ratio", String.format(Locale.US, "%.2fx", risk.debtToEquityRatio), if (risk.debtToEquityRatio > 1.5) GoldAccent else EmeraldBright)
            LedgerRow("Current Liquidity Ratio", String.format(Locale.US, "%.2fx", risk.currentRatio), if (risk.currentRatio < 1.0) RedLoss else EmeraldBright)
            val icrText = when {
                risk.hasZeroDebt && !risk.hasNegativeEbitda -> "Debt-Free (∞)"
                risk.hasNegativeEbitda -> "Negative EBITDA"
                else -> String.format(Locale.US, "%.1fx", risk.interestCoverageRatio)
            }
            LedgerRow("Interest Coverage Ratio", icrText, if (risk.hasNegativeEbitda) RedLoss else SkyInfo)
            LedgerRow("Projected Runway", if (fc.runwayDays >= 999) "Cash-Positive (999+ d)" else "${fc.runwayDays} Days", if (fc.runwayDays < 30) RedLoss else EmeraldBright)
            Spacer(modifier = Modifier.height(4.dp))
            Text(risk.advisoryNote, fontSize = 11.5.sp, color = GoldChampagne)
        }
    }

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
            Text("CURRENT ASSETS (LIQUID)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
            LedgerRow("Bank Cash", BusinessEngine.formatINR(bs.bankCash), if (bs.bankCash >= 0) EmeraldBright else RedLoss)
            LedgerRow("B2B Receivables (A/R)", BusinessEngine.formatINR(bs.customerUdhaar), GoldAccent)
            LedgerRow("Inventory & Stock", BusinessEngine.formatINR(bs.inventoryOnHand))
            LedgerRow("Bank Fixed Deposits", BusinessEngine.formatINR(bs.fixedDepositsValue), EmeraldBright)
            LedgerRow("NSE / BSE Short-Term Stocks", BusinessEngine.formatINR(bs.shortTermInvestments), SkyInfo)
            LedgerRow("Total Current Assets", BusinessEngine.formatINR(bs.currentAssetsTotal), EmeraldBright, bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            Text("NON-CURRENT ASSETS (LONG-TERM)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            LedgerRow("Operating Companies & Equipment (Net)", BusinessEngine.formatINR(bs.fixedAssetsNet))
            LedgerRow("Commercial Real Estate", BusinessEngine.formatINR(bs.realEstateValue), GoldChampagne)
            LedgerRow("City Hubs & Global Subsidiaries", BusinessEngine.formatINR(bs.subsidiariesAndHubsValue))
            LedgerRow("Intangible R&D Patents & IP", BusinessEngine.formatINR(bs.intangiblePatentsValue), PurpleRoyal)
            LedgerRow("Family Office & Personal Wealth", BusinessEngine.formatINR(bs.familyOfficeAndPersonalValue), GoldAccent)
            LedgerRow("Total Non-Current Assets", BusinessEngine.formatINR(bs.nonCurrentAssetsTotal), SkyInfo, bold = true)
            LedgerRow("TOTAL ASSETS", BusinessEngine.formatINR(bs.totalAssets), SkyInfo, bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            Text("CURRENT & LONG-TERM LIABILITIES", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RedLoss)
            LedgerRow("Vendor Payables (Current)", "-${BusinessEngine.formatINR(wPay)}", GoldAccent)
            LedgerRow("Supplier Credit Lines (Current)", "-${BusinessEngine.formatINR(supCred)}", GoldAccent)
            LedgerRow("Bank Debt (Current + Long-Term)", "-${BusinessEngine.formatINR(bLoan)}", RedLoss)
            LedgerRow("Current / Long-Term Split", "${BusinessEngine.formatINR(bs.currentLiabilitiesTotal)} / ${BusinessEngine.formatINR(bs.longTermLiabilitiesTotal)}", TextMuted)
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


    // UPDATE 2.0: Monthly Financial History
    if (s.monthlySummaries.isNotEmpty()) {
        item(key = "acc_monthly_history_card") {
            SectionCard(
                title = "Monthly Financial History",
                badge = "${s.monthlySummaries.size} Month(s)",
                badgeColor = GoldAccent,
                subtitle = "Retained 30-day closing statements for long-term performance tracking."
            ) {
                s.monthlySummaries.take(6).forEach { ms ->
                    LedgerRow(
                        label = "Month ${ms.monthNumber} • Cash ${BusinessEngine.formatINR(ms.endingCash)}",
                        value = "NW ${BusinessEngine.formatINR(ms.endingNetWorth)}",
                        valueColor = if (ms.netProfit >= 0L) EmeraldBright else RedLoss
                    )
                }
            }
        }
    }


    if (s.annualSummaries.isNotEmpty()) {
        item(key = "acc_annual_history_card") {
            SectionCard(
                title = "Annual Financial Statements",
                badge = "${s.annualSummaries.size} Year(s)",
                badgeColor = SkyInfo
            ) {
                s.annualSummaries.take(5).forEach { ans ->
                    LedgerRow(
                        label = "Year ${ans.yearNumber} • Rev ${BusinessEngine.formatINR(ans.revenue)}",
                        value = "PAT ${BusinessEngine.formatINR(ans.netProfit)}",
                        valueColor = if (ans.netProfit >= 0L) EmeraldBright else RedLoss
                    )
                }
            }
        }
    }

    item(key = "acc_txn_book_card") {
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
            title = "Cash Transaction Book",
            badge = "${filteredTxns.size} Entries",
            badgeColor = SkyInfo,
            subtitle = "Search and audit every inflow (+₹) and outflow (-₹) recorded by day."
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search transactions, GST, payroll...", fontSize = 11.5.sp) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(6.dp))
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
