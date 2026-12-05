package com.dhanush.bharatvyaparpro.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.LogType
import com.dhanush.bharatvyaparpro.ui.components.LedgerRow
import com.dhanush.bharatvyaparpro.ui.components.SectionCard
import com.dhanush.bharatvyaparpro.ui.components.StatTile
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun MainGameScreen(vm: GameViewModel) {
    val s = vm.state
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "P&L Ledger",
        "Blueprint & Ops",
        "Expand",
        "Staff & Govt",
        "Bank & Rivals",
        "Founder"
    )

    val activeBiz = s.ownedBusinesses.firstOrNull { it.id == s.selectedBizId } ?: s.ownedBusinesses.first()
    val activeTpl = BusinessEngine.getTemplate(activeBiz.id)
    val pnl = activeBiz.lastPnL ?: BusinessEngine.calculateBusinessWeek(s, activeBiz, false)
    val totalAllProfit = s.ownedBusinesses.sumOf { it.lastPnL?.netProfit ?: 0L }

    Scaffold(
        containerColor = BgDark,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgPanel)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.companyName, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        Text(
                            "${s.playerName} • ${s.cityName} • Wk ${s.week}, Yr ${s.year}",
                            fontSize = 11.5.sp,
                            color = TextMuted
                        )
                    }
                    Button(
                        onClick = { vm.advanceWeek() },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Run Next Week →", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "${BusinessEngine.getStageTitle(s)} • Economy: ${BusinessEngine.getEconomy(s).name}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GoldAccent
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(
                        label = "Bank Cash",
                        value = BusinessEngine.formatINR(s.cash),
                        valueColor = if (s.cash >= 0) EmeraldPrimary else RedLoss,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Wk Profit",
                        value = BusinessEngine.formatINR(totalAllProfit),
                        valueColor = if (totalAllProfit >= 0) EmeraldPrimary else RedLoss,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Udhaar",
                        value = BusinessEngine.formatINR(s.udhaarReceivable),
                        valueColor = GoldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Net Worth",
                        value = BusinessEngine.formatINR(BusinessEngine.getNetWorth(s)),
                        valueColor = SkyInfo,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = BgPanel,
                    contentColor = EmeraldPrimary,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    title,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Active Decision Event Card
            s.activeEvent?.let { evt ->
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF231D11)),
                        border = BorderStroke(1.5.dp, GoldAccent)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("BUSINESS DECISION: ${evt.title}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(evt.description, fontSize = 12.5.sp, color = TextPrimary)
                            Spacer(modifier = Modifier.height(10.dp))
                            evt.choices.forEachIndexed { idx, choice ->
                                Button(
                                    onClick = { vm.resolveEvent(idx) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(choice.label, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // TAB 1: DETAILED WEEKLY INCOME & EXPENSE STATEMENT + CASH FLOW BRIDGE
                    item {
                        SectionCard(
                            title = "Weekly Income & Expense Statement (P&L)",
                            badge = "${pnl.weeklyUnits} orders/wk",
                            subtitle = "Complete line-by-line accounting for ${activeTpl.name}"
                        ) {
                            Text("A. REVENUE & SALES BREAKDOWN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                            LedgerRow("Cash & Instant UPI Sales", BusinessEngine.formatINR(pnl.cashUpiSales), EmeraldPrimary)
                            LedgerRow("Credit / B2B Sales (Added to Udhaar)", BusinessEngine.formatINR(pnl.newUdhaarGiven), GoldAccent)
                            LedgerRow("Total Gross Revenue (${pnl.weeklyUnits} × ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())})", BusinessEngine.formatINR(pnl.grossSales), bold = true)

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("B. DIRECT COST OF GOODS SOLD (COGS)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                            LedgerRow("Raw Materials / Stock (${pnl.weeklyUnits} × ${BusinessEngine.formatINR(pnl.unitCost.toLong())})", "-${BusinessEngine.formatINR(pnl.cogs)}")
                            LedgerRow("Spoilage, Wastage & Packaging Loss", "-${BusinessEngine.formatINR(pnl.spoilage)}")
                            LedgerRow(
                                String.format(Locale.US, "Gross Profit (Margin: %.1f%%)", pnl.grossMarginPct),
                                BusinessEngine.formatINR(pnl.grossProfit),
                                EmeraldPrimary,
                                bold = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("C. OPERATING EXPENSES & GST", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SkyInfo)
                            LedgerRow("Staff & Team Salaries", "-${BusinessEngine.formatINR(pnl.allocatedWages)}")
                            LedgerRow("Shop / Factory Rent", "-${BusinessEngine.formatINR(pnl.rent)}")
                            LedgerRow("Commercial Electricity, Gas & Fuel", "-${BusinessEngine.formatINR(pnl.utilities)}")
                            LedgerRow("Local Marketing & Promotions", "-${BusinessEngine.formatINR(pnl.marketing)}")
                            LedgerRow("Maintenance & Repairs", "-${BusinessEngine.formatINR(pnl.maintenance)}")
                            LedgerRow("Bank Loan Interest (Weekly Share)", "-${BusinessEngine.formatINR(pnl.allocatedInterest)}")
                            LedgerRow(
                                "Net GST Outflow (Out ${BusinessEngine.formatINR(pnl.outputGst)} − ITC ${BusinessEngine.formatINR(pnl.inputTaxCredit)})",
                                "-${BusinessEngine.formatINR(pnl.netGstPayable)}"
                            )
                            LedgerRow(
                                "NET WEEKLY BUSINESS PROFIT",
                                BusinessEngine.formatINR(pnl.netProfit),
                                valueColor = if (pnl.netProfit >= 0) EmeraldPrimary else RedLoss,
                                bold = true,
                                highlightBg = true
                            )
                        }
                    }

                    item {
                        val bridge = activeBiz.lastCashBridge
                        SectionCard(
                            title = "Cash Flow Bridge (Profit vs. Actual Bank Cash)",
                            badge = "Cash Reality",
                            badgeColor = SkyInfo,
                            subtitle = "Shows why bank balance differs from accounting profit due to Udhaar credit."
                        ) {
                            if (bridge != null) {
                                LedgerRow("1. Accounting Net Profit", BusinessEngine.formatINR(bridge.netProfit))
                                LedgerRow("2. Less: New Credit (Udhaar) Given", BusinessEngine.formatINR(bridge.lessNewUdhaar), GoldAccent)
                                LedgerRow("3. Plus: Old Udhaar Collected", "+${BusinessEngine.formatINR(bridge.udhaarCollected)}", EmeraldPrimary)
                                LedgerRow(
                                    "NET BANK CASH FROM BUSINESS",
                                    BusinessEngine.formatINR(bridge.netCashImpact),
                                    valueColor = if (bridge.netCashImpact >= 0) EmeraldPrimary else RedLoss,
                                    bold = true,
                                    highlightBg = true
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { vm.collectUdhaarManually() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Follow Up Pending Udhaar (${BusinessEngine.formatINR(s.udhaarReceivable)})")
                            }
                        }
                    }

                    item {
                        SectionCard(title = "Weekly Business Activity Ledger", badge = "${s.logs.size} Entries") {
                            s.logs.take(12).forEach { log ->
                                val color = when (log.type) {
                                    LogType.GOOD -> EmeraldPrimary
                                    LogType.WARN -> GoldAccent
                                    LogType.BAD -> RedLoss
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = BgCard,
                                    border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = log.text,
                                        fontSize = 12.sp,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 2: HOW THIS BUSINESS WORKS BLUEPRINT & DAILY OPERATIONS
                    if (s.ownedBusinesses.size > 1) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(s.ownedBusinesses) { _, biz ->
                                    val t = BusinessEngine.getTemplate(biz.id)
                                    FilterChip(
                                        selected = biz.id == activeBiz.id,
                                        onClick = { vm.selectActiveBusiness(biz.id) },
                                        label = { Text("${t.name} (Lvl ${biz.level})") }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionCard(
                            title = "How This Business Works: ${activeTpl.name}",
                            badge = "Level ${activeBiz.level}",
                            badgeColor = GoldAccent,
                            subtitle = activeTpl.tagline
                        ) {
                            activeTpl.blueprint.forEach { step ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = BgCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(step.stepLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                        Text(step.title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(step.description, fontSize = 12.sp, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionCard(
                            title = "Live Unit Economics & Capacity",
                            badge = "GST ${(activeTpl.gstRate * 100).roundToInt()}%",
                            badgeColor = SkyInfo
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile("Daily Customers", "${pnl.actualDailyCustomers} / ${pnl.maxCapacity} (${pnl.capacityPct}%)", modifier = Modifier.weight(1f))
                                StatTile("Selling Price", "${BusinessEngine.formatINR(pnl.sellingPrice.toLong())}/order", modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile("Unit COGS", "${BusinessEngine.formatINR(pnl.unitCost.toLong())}/order", modifier = Modifier.weight(1f))
                                StatTile(
                                    "Gross Margin",
                                    String.format(Locale.US, "%.1f%%", pnl.grossMarginPct),
                                    EmeraldPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile("Break-Even Sales", "${BusinessEngine.formatINR(pnl.breakEvenWeeklySales)}/wk", GoldAccent, modifier = Modifier.weight(1f))
                                StatTile("Customer Rating", String.format(Locale.US, "★ %.2f / 5.0", activeBiz.rating), modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    item {
                        SectionCard(title = "Daily Management Sliders & Upgrades", badge = "Live Impact") {
                            Text("Selling Price: ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} (${(activeBiz.priceMultiplier * 100).roundToInt()}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = activeBiz.priceMultiplier,
                                onValueChange = { vm.updateBusinessControls(priceMult = it) },
                                valueRange = 0.60f..1.80f
                            )

                            Text("Raw Material & Service Quality: ${(activeBiz.qualityMultiplier * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = activeBiz.qualityMultiplier,
                                onValueChange = { vm.updateBusinessControls(qualityMult = it) },
                                valueRange = 0.75f..1.40f
                            )

                            Text("Weekly Marketing Spend: ${BusinessEngine.formatINR(activeBiz.weeklyMarketing)}/wk", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = activeBiz.weeklyMarketing.toFloat(),
                                onValueChange = { vm.updateBusinessControls(marketing = (it / 500f).roundToLong() * 500L) },
                                valueRange = 0f..50_000f
                            )

                            Text("Customer Credit (Udhaar) Policy: ${activeBiz.udhaarPercent}% of sales", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = activeBiz.udhaarPercent.toFloat(),
                                onValueChange = { vm.updateBusinessControls(udhaarPct = it.roundToInt()) },
                                valueRange = 0f..50f
                            )

                            val upgradeCost = (activeTpl.setupCost * 0.65 * activeBiz.level).roundToLong()
                            val bulkCost = activeTpl.baseUnitCost.toLong() * activeTpl.baseDailyCustomers.toLong() * 14L

                            Button(
                                onClick = { vm.upgradeBusinessCapacity() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Upgrade Capacity to Lvl ${activeBiz.level + 1} (${BusinessEngine.formatINR(upgradeCost)})")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { vm.buyBulkInventory() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (activeBiz.bulkStockDiscountWeeks > 0)
                                        "Bulk COGS Discount Active (${activeBiz.bulkStockDiscountWeeks} wks left)"
                                    else
                                        "Buy Bulk Stock (${BusinessEngine.formatINR(bulkCost)} • Save 10% COGS)"
                                )
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 3: EXPAND INTO NEW VENTURES
                    itemsIndexed(GameCatalog.businesses) { _, tpl ->
                        val owned = s.ownedBusinesses.firstOrNull { it.id == tpl.id }
                        SectionCard(
                            title = tpl.name,
                            badge = if (owned != null) "Owned (Lvl ${owned.level})" else BusinessEngine.formatINR(tpl.setupCost),
                            badgeColor = if (owned != null) EmeraldPrimary else GoldAccent,
                            subtitle = tpl.tagline
                        ) {
                            Text(
                                "Sector: ${tpl.sector} • Ticket: ${BusinessEngine.formatINR(tpl.basePrice.toLong())} • Unit Cost: ${BusinessEngine.formatINR(tpl.baseUnitCost.toLong())} • GST: ${(tpl.gstRate * 100).roundToInt()}%",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (owned != null) {
                                OutlinedButton(
                                    onClick = {
                                        vm.selectActiveBusiness(tpl.id)
                                        selectedTab = 1
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Manage Operations")
                                }
                            } else {
                                Button(
                                    onClick = { vm.launchNewBusiness(tpl.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Launch Venture (${BusinessEngine.formatINR(tpl.setupCost)})")
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // TAB 4: STAFF & LICENSES
                    item {
                        val staffSum = BusinessEngine.getStaffSummary(s)
                        SectionCard(
                            title = "Team & Staff Hiring",
                            badge = "${staffSum.count} Staff • ${BusinessEngine.formatINR(staffSum.totalWages)}/wk"
                        ) {
                            GameCatalog.staffRoles.forEach { role ->
                                val qty = s.staffCounts[role.id] ?: 0
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = BgCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${role.title} ($qty hired)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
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

                    item {
                        SectionCard(
                            title = "Indian Govt Licenses & Compliance",
                            badge = "Compliance ${BusinessEngine.getComplianceScore(s)}%",
                            badgeColor = GoldAccent
                        ) {
                            GameCatalog.licenses.forEach { lic ->
                                val active = s.licenses.contains(lic.id)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = BgCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(lic.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                            Text(lic.description, fontSize = 11.5.sp, color = TextMuted)
                                        }
                                        if (active) {
                                            Text("ACTIVE", color = EmeraldPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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

                4 -> {
                    // TAB 5: BANK LOANS & RIVALS
                    item {
                        val weeklyInterest = (s.totalDebt * (s.loanInterestRate / 52.0)).roundToLong()
                        SectionCard(
                            title = "Indian Bank Loans & Working Capital",
                            badge = "Debt: ${BusinessEngine.formatINR(s.totalDebt)}",
                            badgeColor = RedLoss
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile("Principal Owed", BusinessEngine.formatINR(s.totalDebt), RedLoss, Modifier.weight(1f))
                                StatTile("Weekly Interest", "${BusinessEngine.formatINR(weeklyInterest)}/wk", modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { vm.takeLoan(50_000L) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Take ₹50,000 Mudra Loan")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(onClick = { vm.takeLoan(250_000L) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Take ₹2.50 Lakh MSME Loan")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(onClick = { vm.takeLoan(1_000_000L) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Take ₹10 Lakh Expansion Loan")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { vm.repayLoan(25_000L) }, modifier = Modifier.weight(1f)) {
                                    Text("Repay ₹25K", fontSize = 12.sp)
                                }
                                OutlinedButton(onClick = { vm.repayLoan(100_000L) }, modifier = Modifier.weight(1f)) {
                                    Text("Repay ₹1L", fontSize = 12.sp)
                                }
                                OutlinedButton(onClick = { vm.repayLoan(Long.MAX_VALUE) }, modifier = Modifier.weight(1f)) {
                                    Text("Close All", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    item {
                        SectionCard(title = "Competitors & Market Leaderboard", badge = "M&A Buyouts", badgeColor = SkyInfo) {
                            val playerNw = BusinessEngine.getNetWorth(s)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldPrimary.copy(alpha = 0.12f),
                                border = BorderStroke(1.5.dp, EmeraldPrimary)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("YOU: ${s.playerName} (${s.companyName})", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                                    Text("Net Worth: ${BusinessEngine.formatINR(playerNw)}", fontSize = 12.sp, color = TextPrimary)
                                }
                            }

                            s.rivals.forEachIndexed { idx, r ->
                                val buyout = (r.netWorth * 1.25).roundToLong()
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = BgCard,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(r.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("${r.style} • Worth: ${BusinessEngine.formatINR(r.netWorth)}", fontSize = 11.5.sp, color = TextMuted)
                                        }
                                        if (r.acquired) {
                                            Text("ACQUIRED", color = GoldAccent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        } else {
                                            OutlinedButton(onClick = { vm.acquireRival(idx) }) {
                                                Text("Buy (${BusinessEngine.formatINR(buyout)})", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    // TAB 6: FOUNDER WELLBEING, PERSONAL ASSETS & SAVE BACKUP
                    item {
                        val f = s.founder
                        SectionCard(title = "Founder Health, Stress & Personal Wealth", badge = "Age ${f.age}") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile("Health", "${f.health} / 100", EmeraldPrimary, Modifier.weight(1f))
                                StatTile("Work Stress", "${f.stress} / 100", if (f.stress > 65) RedLoss else GoldAccent, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatTile("Reputation", "${f.reputation} / 100", SkyInfo, Modifier.weight(1f))
                                StatTile("Personal Wealth", BusinessEngine.formatINR(f.personalAssetsValue), GoldAccent, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(onClick = { vm.founderAction("rest") }, modifier = Modifier.fillMaxWidth()) {
                                Text("Weekend Coastal Break (₹3,000 • -25 Stress)")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(onClick = { vm.founderAction("gold") }, modifier = Modifier.fillMaxWidth()) {
                                Text("Invest in Sovereign Gold / Index Fund (₹25,000)")
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(onClick = { vm.founderAction("plot") }, modifier = Modifier.fillMaxWidth()) {
                                Text("Buy Commercial Plot in ${s.cityName} (₹5,00,000)")
                            }
                            if (f.assetsOwned.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Assets: ${f.assetsOwned.joinToString()}", fontSize = 12.sp, color = TextMuted)
                            }
                        }
                    }

                    item {
                        val context = LocalContext.current
                        var saveCodeInput by remember { mutableStateOf("") }
                        SectionCard(title = "Offline Auto-Save & Backup Code", badge = "Auto-Saved") {
                            Text(
                                "Your game automatically saves locally on your phone after every action and preserves data across APK updates.",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = saveCodeInput,
                                onValueChange = { saveCodeInput = it },
                                label = { Text("Save Code Backup") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        val code = vm.exportSaveCode()
                                        saveCodeInput = code
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cb.setPrimaryClip(ClipData.newPlainText("BharatVyaparSave", code))
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Copy Code", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { vm.importSaveCode(saveCodeInput) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Import Code", fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { vm.resetToSetup() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reset & Start Brand New Game", color = RedLoss)
                            }
                        }
                    }
                }
            }
        }
    }
}
