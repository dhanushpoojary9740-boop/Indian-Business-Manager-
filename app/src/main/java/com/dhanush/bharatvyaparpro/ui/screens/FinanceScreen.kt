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
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.BusinessTemplate
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import com.dhanush.bharatvyaparpro.model.WeeklyPnL
import com.dhanush.bharatvyaparpro.ui.components.LedgerRow
import com.dhanush.bharatvyaparpro.ui.components.SectionCard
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
            Text("ASSETS (WHAT YOU OWN)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
            LedgerRow("Bank Cash", BusinessEngine.formatINR(bs.bankCash), if (bs.bankCash >= 0) EmeraldBright else RedLoss)
            LedgerRow("Customer Udhaar", BusinessEngine.formatINR(bs.customerUdhaar), GoldAccent)
            LedgerRow("Stock Inventory", BusinessEngine.formatINR(bs.inventoryOnHand))
            LedgerRow("Shop & Equipment (Net)", BusinessEngine.formatINR(bs.fixedAssetsNet))
            LedgerRow("City, World Hubs, Stocks & Personal Assets", BusinessEngine.formatINR(bs.cityHubsAndStocks))
            LedgerRow("TOTAL ASSETS", BusinessEngine.formatINR(bs.totalAssets), SkyInfo, bold = true)

            Spacer(modifier = Modifier.height(8.dp))
            Text("LIABILITIES (WHAT YOU OWE)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RedLoss)
            LedgerRow("Bank Loans", "-${BusinessEngine.formatINR(bLoan)}", RedLoss)
            LedgerRow("Unpaid Wholesaler Bills", "-${BusinessEngine.formatINR(wPay)}", GoldAccent)
            LedgerRow("Supplier Credit Lines Owed", "-${BusinessEngine.formatINR(supCred)}", GoldAccent)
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

    item(key = "acc_txn_book_card") {
        var filterMode by remember { mutableIntStateOf(0) }
        val filteredTxns = when (filterMode) {
            1 -> s.cashTransactions.filter { it.isInflow }
            2 -> s.cashTransactions.filter { !it.isInflow }
            else -> s.cashTransactions
        }
        SectionCard(
            title = "Cash Transaction Book",
            badge = "${filteredTxns.size} Entries",
            badgeColor = SkyInfo,
            subtitle = "Every money inflow (+₹) and outflow (-₹) recorded by day."
        ) {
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
