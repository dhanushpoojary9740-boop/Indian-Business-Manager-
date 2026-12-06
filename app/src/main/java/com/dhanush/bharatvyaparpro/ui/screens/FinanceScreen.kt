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
import com.dhanush.bharatvyaparpro.model.ObligationDirection
import com.dhanush.bharatvyaparpro.model.BusinessTemplate
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import com.dhanush.bharatvyaparpro.model.ReportPeriod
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


    // UPDATE v27: Formal Financial Reports (Weekly / Monthly / Quarterly / Annual + Cash Flow Statement)
    item(key = "acc_formal_reports_card") {
        var selectedPeriod by remember { mutableStateOf(ReportPeriod.MONTHLY) }
        val periodRep = remember(s.totalDays, s.cash, s.monthlySummaries.size, selectedPeriod) {
            AccountingEngine.buildComparativePeriodReport(s, selectedPeriod)
        }
        val cfs = remember(s.totalDays, s.cash, s.cashTransactions.size, selectedPeriod) {
            AccountingEngine.buildCashFlowStatement(s, selectedPeriod)
        }
        val revVsPrev = periodRep.revenue - periodRep.previousRevenue
        val patVsBudget = periodRep.netProfit - periodRep.budgetNetProfit

        SectionCard(
            title = "Corporate Financial Reports & Cash Flow Statement",
            badge = periodRep.label,
            badgeColor = SkyInfo,
            subtitle = "Switch between Weekly, Monthly, Quarterly, and Annual statements with prior-period & budget targets.",
            accentBorder = true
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
            Text("PERIOD COMPARISON (ACTUAL VS. PRIOR & BUDGET)", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            LedgerRow("Period Revenue", BusinessEngine.formatINR(periodRep.revenue), TextPrimary, bold = true)
            LedgerRow("vs. Previous Period", "${if (revVsPrev >= 0) "+" else ""}${BusinessEngine.formatINR(revVsPrev)}", if (revVsPrev >= 0) EmeraldBright else RedLoss)
            LedgerRow("vs. Revenue Target", "${BusinessEngine.formatINR(periodRep.revenue)} / ${BusinessEngine.formatINR(periodRep.budgetRevenue)}", SkyInfo)
            LedgerRow("Period Net Profit (PAT)", BusinessEngine.formatINR(periodRep.netProfit), if (periodRep.netProfit >= 0) EmeraldBright else RedLoss, bold = true)
            LedgerRow("vs. Profit Budget", "${if (patVsBudget >= 0) "+" else ""}${BusinessEngine.formatINR(patVsBudget)}", if (patVsBudget >= 0) EmeraldBright else RedLoss)

            Spacer(modifier = Modifier.height(8.dp))
            Text("CASH FLOW STATEMENT (${cfs.periodLabel.uppercase(Locale.US)})", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
            LedgerRow("Operating Cash Flow (CFO)", "${if (cfs.operatingCashFlow >= 0) "+" else ""}${BusinessEngine.formatINR(cfs.operatingCashFlow)}", if (cfs.operatingCashFlow >= 0) EmeraldBright else RedLoss)
            LedgerRow("Investing Cash Flow (CFI)", "${if (cfs.investingCashFlow >= 0) "+" else ""}${BusinessEngine.formatINR(cfs.investingCashFlow)}", SkyInfo)
            LedgerRow("Financing Cash Flow (CFF)", "${if (cfs.financingCashFlow >= 0) "+" else ""}${BusinessEngine.formatINR(cfs.financingCashFlow)}", GoldAccent)
            LedgerRow("Net Cash Flow Change", "${if (cfs.netCashChange >= 0) "+" else ""}${BusinessEngine.formatINR(cfs.netCashChange)}", if (cfs.netCashChange >= 0) EmeraldBright else RedLoss, bold = true, highlightBg = true)
        }
    }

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
            LedgerRow("90d A/R Collections Inflow", "+${BusinessEngine.formatINR(fc.receivablesInflow)}", EmeraldBright)
            LedgerRow("90d Scheduled Debt Principal EMI", "-${BusinessEngine.formatINR(fc.scheduledDebtPrincipalOutflow)}", RedLoss)
            LedgerRow("90d Scheduled GST & Income Tax", "-${BusinessEngine.formatINR(fc.scheduledTaxOutflow)}", GoldAccent)
            LedgerRow("90d Inventory & Planned CapEx", "-${BusinessEngine.formatINR(fc.inventoryReplenishmentOutflow + fc.plannedCapexOutflow)}", TextMuted)
            LedgerRow("90d Conservative Risk Buffer", "-${BusinessEngine.formatINR(fc.unexpectedBufferOutflow)}", TextMuted)
            Spacer(modifier = Modifier.height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { vm.updatePlannedCapex(0L) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 2.dp)) {
                    Text("CapEx ₹0", fontSize = 10.5.sp)
                }
                OutlinedButton(onClick = { vm.updatePlannedCapex(90_000L) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 2.dp)) {
                    Text("CapEx ₹90K", fontSize = 10.5.sp)
                }
                OutlinedButton(onClick = { vm.updatePlannedCapex(300_000L) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 2.dp)) {
                    Text("CapEx ₹3L", fontSize = 10.5.sp)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(risk.advisoryNote, fontSize = 11.5.sp, color = GoldChampagne)
        }
    }


    // UPDATE v28: Central ObligationScheduler — Upcoming 30-Day Cash Calendar
    item(key = "acc_obligation_calendar_card") {
        val upcoming = remember(s.totalDays, s.totalDebt, s.gstLiabilityPayable, s.plannedCapexReserve, s.activeContracts.size, s.fixedDeposits.size) {
            ObligationScheduler.buildUpcomingObligations(s, 30)
        }
        SectionCard(
            title = "Scheduled Cash Obligations Calendar (Next 30d)",
            badge = "${upcoming.size} Scheduled",
            badgeColor = GoldAccent,
            subtitle = "Unified schedule powering the 90-day forecast: EMI principal, GST Day-20, Income Tax Day-30, A/R & CapEx."
        ) {
            if (upcoming.isEmpty()) {
                Text("No scheduled outflows or inflows in the next 30 days.", fontSize = 11.5.sp, color = TextMuted)
            } else {
                upcoming.take(8).forEach { ob ->
                    val isIn = ob.direction == ObligationDirection.INFLOW
                    LedgerRow(
                        label = "Day ${ob.dueDay} (+${ob.daysFromNow}d) • ${ob.title}",
                        value = "${if (isIn) "+" else "-"}${BusinessEngine.formatINR(ob.amount)}",
                        valueColor = if (isIn) EmeraldBright else RedLoss
                    )
                }
            }
        }
    }

    item(key = "acc_pnl_card") {
        SectionCard(
            title = "Professional Profit & Loss Statement (Excl. GST)",
            badge = "${pnl.weeklyUnits} orders/wk",
            subtitle = pnl.sectorBreakdownNote.ifBlank { "IndAS/GAAP structure for ${activeTpl.name}: GST tracked separately as a tax liability." },
            accentBorder = true
        ) {
            Text("1. OPERATING REVENUE (EXCLUDING GST)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            LedgerRow("Cash & UPI Revenue", BusinessEngine.formatINR(pnl.cashUpiSales), EmeraldBright)
            LedgerRow("B2B Credit Revenue (A/R)", BusinessEngine.formatINR(pnl.newUdhaarGiven), GoldAccent)
            LedgerRow("Total Revenue (Excl. GST)", BusinessEngine.formatINR(pnl.grossSales), bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            Text("2. DIRECT EXPENSES (COGS)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            LedgerRow("Direct Materials & Sector COGS", "-${BusinessEngine.formatINR(pnl.cogs)}")
            LedgerRow("Spoilage & Shrinkage", "-${BusinessEngine.formatINR(pnl.spoilage)}")
            LedgerRow(String.format(Locale.US, "Gross Profit (%.1f%%)", pnl.grossMarginPct), BusinessEngine.formatINR(pnl.grossProfit), EmeraldBright, bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            Text("3. OPERATING EXPENSES (EXCL. GST, INTEREST & TAX)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            LedgerRow("Payroll & Wages", "-${BusinessEngine.formatINR(pnl.allocatedWages)}")
            if (pnl.staffPfEsic > 0L) {
                LedgerRow("Staff EPF & ESIC", "-${BusinessEngine.formatINR(pnl.staffPfEsic)}")
            }
            LedgerRow("Rent & Facilities", "-${BusinessEngine.formatINR(pnl.rent)}")
            LedgerRow("Power, Fuel & Utilities", "-${BusinessEngine.formatINR(pnl.utilities)}")
            LedgerRow("Marketing & Acquisition", "-${BusinessEngine.formatINR(pnl.marketing)}")
            LedgerRow("Maintenance & Sector Opex", "-${BusinessEngine.formatINR(pnl.maintenance)}")
            LedgerRow("Payment Gateway & POS Fees", "-${BusinessEngine.formatINR(pnl.platformAndPosFees)}")
            LedgerRow("Total Operating Expenses", "-${BusinessEngine.formatINR(pnl.totalOperatingExpenses)}", bold = true)
            LedgerRow("EBITDA (Operating Cash Profit)", BusinessEngine.formatINR(pnl.ebitda), SkyInfo, bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            Text("4. DEPRECIATION, EBIT, INTEREST & INCOME TAX", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            LedgerRow("Depreciation (Non-Cash)", "-${BusinessEngine.formatINR(pnl.equipmentDepreciation)}")
            LedgerRow("EBIT (Operating Profit)", BusinessEngine.formatINR(pnl.ebit), SkyInfo, bold = true)
            LedgerRow("Interest Expense (Financing)", "-${BusinessEngine.formatINR(pnl.allocatedInterest)}", RedLoss)
            LedgerRow("Profit Before Tax (PBT)", BusinessEngine.formatINR(pnl.profitBeforeTax), bold = true)
            LedgerRow("Income Tax Provision", "-${BusinessEngine.formatINR(pnl.incomeTaxProvision)}")
            LedgerRow(
                String.format(Locale.US, "NET PROFIT (PAT • ₹%.1f/order)", pnl.netProfitPerOrder),
                BusinessEngine.formatINR(pnl.netProfit),
                valueColor = if (pnl.netProfit >= 0) EmeraldBright else RedLoss,
                bold = true,
                highlightBg = true
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text("5. SEPARATE GST LIABILITY LEDGER (NOT IN EBITDA)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = PurpleRoyal)
            LedgerRow("Output GST Collected (Weekly)", BusinessEngine.formatINR(pnl.outputGst), TextMuted)
            LedgerRow("Less: Input Tax Credit (ITC)", "-${BusinessEngine.formatINR(pnl.inputTaxCredit)}", EmeraldBright)
            LedgerRow("Net Weekly GST Accrual", BusinessEngine.formatINR(pnl.netGstPayable), GoldAccent)
            LedgerRow("Accrued GST Liability Due (Day 20)", BusinessEngine.formatINR(s.gstLiabilityPayable), if (s.gstLiabilityPayable > 0L) RedLoss else EmeraldBright, bold = true)
            if (s.gstLiabilityPayable > 0L) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(onClick = { vm.remitGstLiabilityManually() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(9.dp)) {
                    Text("Remit Accrued GST Liability Now (${BusinessEngine.formatINR(s.gstLiabilityPayable)} • +3 CIBIL)", fontSize = 11.sp)
                }
            }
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
            LedgerRow("Factories & Supply Chain Plants", BusinessEngine.formatINR(bs.factoriesAndSupplyValue), PurpleRoyal)
            if (bs.corporateHqValue > 0L) {
                LedgerRow("Corporate HQ Land, Tower & Floors", BusinessEngine.formatINR(bs.corporateHqValue), GoldAccent)
            }
            if (bs.acquiredRivalsValue > 0L) {
                LedgerRow("Acquired Rival Companies (M&A)", BusinessEngine.formatINR(bs.acquiredRivalsValue), EmeraldBright)
            }
            LedgerRow("Commercial Real Estate", BusinessEngine.formatINR(bs.realEstateValue), GoldChampagne)
            LedgerRow("India States, City & Global Hubs", BusinessEngine.formatINR(bs.subsidiariesAndHubsValue))
            LedgerRow("Intangible R&D Patents & IP", BusinessEngine.formatINR(bs.intangiblePatentsValue), PurpleRoyal)
            LedgerRow("Venture Capital Startup Stakes", BusinessEngine.formatINR(bs.vcPortfolioValue), EmeraldBright)
            LedgerRow("Total Standalone Non-Current Assets", BusinessEngine.formatINR(bs.nonCurrentAssetsTotal), SkyInfo, bold = true)
            LedgerRow("TOTAL STANDALONE COMPANY ASSETS", BusinessEngine.formatINR(bs.totalAssets), SkyInfo, bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            Text("CURRENT & LONG-TERM LIABILITIES", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RedLoss)
            LedgerRow("Vendor Payables (Current)", "-${BusinessEngine.formatINR(wPay)}", GoldAccent)
            if (wPay > 0L) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { vm.settleSupplierPayables() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 3.dp)
                ) {
                    Text("Settle Vendor Payables Early (${BusinessEngine.formatINR(wPay)} • +4 CIBIL)", fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            LedgerRow("Supplier Credit Lines (Current)", "-${BusinessEngine.formatINR(supCred)}", GoldAccent)
            LedgerRow("Accrued GST Tax Liability (Current)", "-${BusinessEngine.formatINR(bs.gstLiabilityPayable)}", PurpleRoyal)
            LedgerRow("Bank Debt (Current + Long-Term)", "-${BusinessEngine.formatINR(bLoan)}", RedLoss)
            LedgerRow("Current / Long-Term Split", "${BusinessEngine.formatINR(bs.currentLiabilitiesTotal)} / ${BusinessEngine.formatINR(bs.longTermLiabilitiesTotal)}", TextMuted)
            LedgerRow("TOTAL LIABILITIES", "-${BusinessEngine.formatINR(bs.totalLiabilities)}", bold = true)
            Spacer(modifier = Modifier.height(8.dp))
            Text("SHAREHOLDERS' EQUITY BREAKDOWN", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            LedgerRow("Share Capital (Paid-In / IPO)", BusinessEngine.formatINR(bs.shareCapital), SkyInfo)
            LedgerRow("Retained Earnings (Cumulative PAT)", BusinessEngine.formatINR(bs.retainedEarnings), if (bs.retainedEarnings >= 0) EmeraldBright else RedLoss)
            LedgerRow("Other Equity & Revaluation Reserves", BusinessEngine.formatINR(bs.otherEquityReserves), GoldChampagne)
            LedgerRow(
                "OWNER NET WORTH",
                BusinessEngine.formatINR(bs.ownerNetEquity),
                valueColor = if (bs.ownerNetEquity >= 0) EmeraldBright else RedLoss,
                bold = true,
                highlightBg = true
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(bs.netWorthAttributionNote, fontSize = 11.sp, color = TextMuted)

            Spacer(modifier = Modifier.height(10.dp))
            Text("4-SCOPE GROUP WEALTH SEPARATION", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = PurpleRoyal)
            LedgerRow("1. Standalone Company Net Worth (IPO Base)", BusinessEngine.formatINR(bs.ownerNetEquity), EmeraldBright, bold = true)
            LedgerRow("2. Founder Personal Net Worth", BusinessEngine.formatINR(bs.founderPersonalNetWorth), GoldChampagne)
            LedgerRow("3. Family Office Portfolio", BusinessEngine.formatINR(bs.familyOfficeNetWorth), SkyInfo)
            LedgerRow("4. Consolidated Group Net Worth", BusinessEngine.formatINR(bs.consolidatedGroupNetWorth), GoldAccent, bold = true, highlightBg = true)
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
