package com.dhanush.bharatvyaparpro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.IndustryOperationsEngine
import com.dhanush.bharatvyaparpro.engine.SupplyChainEngine
import com.dhanush.bharatvyaparpro.model.BusinessTemplate
import com.dhanush.bharatvyaparpro.model.EconomySeason
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.IndianSeason
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import com.dhanush.bharatvyaparpro.model.WeeklyPnL
import com.dhanush.bharatvyaparpro.ui.components.*
import com.dhanush.bharatvyaparpro.ui.theme.*
import com.dhanush.bharatvyaparpro.viewmodel.GameViewModel
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

fun LazyListScope.businessesSection(
    s: GameState,
    activeBiz: OwnedBusiness,
    activeTpl: BusinessTemplate,
    pnl: WeeklyPnL,
    dayProgress: Float,
    isNight: Boolean,
    seasonNow: IndianSeason,
    econNow: EconomySeason,
    vm: GameViewModel
) {
    val ensuredBiz = BusinessEngine.ensureProducts(activeBiz)

    // 1. Business Picker
    item(key = "biz_picker_card") {
        SectionCard(
            title = "Your Portfolio Companies",
            badge = "${s.ownedBusinesses.size} Owned",
            badgeColor = SkyInfo,
            subtitle = "Select a company to manage its service lines, operational efficiency, pricing, and scaling.",
            accentBorder = true
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(s.ownedBusinesses) { _, bizItem ->
                    val bizTpl = BusinessEngine.getTemplate(bizItem.id)
                    FilterChip(
                        selected = bizItem.id == activeBiz.id,
                        onClick = { vm.selectActiveBusiness(bizItem.id) },
                        label = { Text("${bizTpl.name} (Lvl ${bizItem.level})") }
                    )
                }
            }
        }
    }

    // 2. Live Status & Shop Condition
    item(key = "biz_live_status_card") {
        val isProfitable = pnl.netProfit >= 0L
        val bridge = activeBiz.lastCashBridge
        val totalDemandBonusPct = ((BusinessEngine.getCityDemandMultiplier(s) - 1.0) * 100.0).roundToInt()
        val seasonDemPct = (seasonNow.demandMult * 100.0).roundToInt()
        val dailyGross = (pnl.grossSales / 7.0).roundToLong()
        val dailyNetPat = (pnl.netProfit / 7.0).roundToLong()
        val repairCost = max(1_200L, (activeTpl.setupCost * 0.004 * (100 - ensuredBiz.shopCondition)).roundToLong())

        SectionCard(
            title = "${activeTpl.name} — Live Status",
            badge = if (isProfitable) "Profitable" else "Loss Making",
            badgeColor = if (isProfitable) EmeraldBright else RedLoss,
            subtitle = "${activeTpl.sector} • Level ${activeBiz.level} • ${activeBiz.branches} ${if (activeBiz.branches == 1) "Branch" else "Branches"}",
            accentBorder = true
        ) {
            LiveCitySkylineBanner(
                cityName = s.cityName,
                activeBizName = activeTpl.name,
                branchCount = activeBiz.branches,
                dailyCustomers = pnl.actualDailyCustomers,
                dayProgress = dayProgress,
                isNight = isNight,
                isFlashSaleActive = activeBiz.flashSaleDaysRemaining > 0
            )
            Spacer(modifier = Modifier.height(6.dp))
            LiveCashflowPulseGraph(
                isProfitable = isProfitable,
                capacityPct = pnl.capacityPct
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("Daily Clients", "${pnl.actualDailyCustomers} / day", TextPrimary, Modifier.weight(1f))
                StatTile("Est. Daily Sales", BusinessEngine.formatINR(dailyGross), SkyInfo, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("Est. Daily Profit", BusinessEngine.formatINR(dailyNetPat), if (dailyNetPat >= 0L) EmeraldBright else RedLoss, Modifier.weight(1f))
                StatTile("Weekly Profit", BusinessEngine.formatINR(pnl.netProfit), if (pnl.netProfit >= 0L) EmeraldBright else RedLoss, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Shop Condition Bar & Repair Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Operational Efficiency: ${ensuredBiz.shopCondition}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (ensuredBiz.shopCondition >= 70) EmeraldBright else GoldAccent
                )
                if (ensuredBiz.shopCondition < 98) {
                    TextButton(onClick = { vm.repairBusinessShop() }) {
                        Text("Optimize (${BusinessEngine.formatINR(repairCost)})", fontSize = 11.5.sp, color = GoldAccent)
                    }
                }
            }
            AnimatedMetricBar(
                progress = ensuredBiz.shopCondition / 100f,
                barColor = if (ensuredBiz.shopCondition >= 70) EmeraldBright else GoldAccent
            )

            Spacer(modifier = Modifier.height(10.dp))
            UnitEconomicsBreakdownBar(pnl = pnl)
            Spacer(modifier = Modifier.height(10.dp))

            LedgerRow("Capacity Used", "${pnl.actualDailyCustomers} / ${pnl.maxCapacity} (${pnl.capacityPct}%)", if (pnl.capacityPct >= 85) GoldAccent else EmeraldBright)
            LedgerRow("Customer Rating", String.format(Locale.US, "★ %.2f / 5.00", activeBiz.rating), GoldChampagne)
            LedgerRow("Price vs. Unit Cost", "${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} vs. ${BusinessEngine.formatINR(pnl.unitCost.toLong())} (${String.format(Locale.US, "%.1f%%", pnl.grossMarginPct)} GM)", EmeraldBright)
            LedgerRow("Break-Even Weekly Sales", "${BusinessEngine.formatINR(pnl.breakEvenWeeklySales)} / wk", GoldAccent)
            LedgerRow("Season & Market", "${seasonNow.name.substringBefore(" (")} (${seasonDemPct}% dem) • ${econNow.name}", SkyInfo)
            LedgerRow("City + World Demand Bonus", "+$totalDemandBonusPct% buyers", EmeraldBright)
            LedgerRow("B2B Receivables (A/R)", "${activeBiz.udhaarPercent}% (${BusinessEngine.formatINR(pnl.newUdhaarGiven)}/wk new credit)", GoldAccent)
            if (bridge != null) {
                LedgerRow("Net Cash Impact", BusinessEngine.formatINR(bridge.netCashImpact), if (bridge.netCashImpact >= 0L) EmeraldBright else RedLoss, bold = true)
            }
        }
    }




    // UPDATE v27: Industry-Specific Operational Simulation Module (8 Distinct Business Engines)
    item(key = "biz_industry_ops_module_card") {
        val indView = IndustryOperationsEngine.getTelemetryView(ensuredBiz, s)
        val demPct = ((indView.demandMultiplier - 1.0) * 100.0).roundToInt()
        val costPct = ((indView.costMultiplier - 1.0) * 100.0).roundToInt()
        SectionCard(
            title = indView.moduleTitle,
            badge = "Dem ${if (demPct >= 0) "+" else ""}$demPct% • Cost ${if (costPct >= 0) "+" else ""}$costPct%",
            badgeColor = SkyInfo,
            subtitle = pnl.sectorBreakdownNote.ifBlank { "Dedicated sector simulation engine for ${activeTpl.sector}." },
            accentBorder = true
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(indView.metric1Label, indView.metric1Value, EmeraldBright, Modifier.weight(1f))
                StatTile(indView.metric2Label, indView.metric2Value, GoldAccent, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(indView.metric3Label, indView.metric3Value, SkyInfo, Modifier.weight(1f))
                StatTile(indView.metric4Label, indView.metric4Value, PurpleRoyal, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { vm.performIndustryAction(isPrimary = true) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Text("${indView.primaryActionLabel} (${BusinessEngine.formatINR(indView.primaryActionCost)})", fontSize = 10.5.sp)
                }
                OutlinedButton(
                    onClick = { vm.performIndustryAction(isPrimary = false) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Text("${indView.secondaryActionLabel} (${BusinessEngine.formatINR(indView.secondaryActionCost)})", fontSize = 10.5.sp, color = GoldAccent)
                }
            }
            if (s.ownedBusinesses.size > 1) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { vm.sellBusiness(activeBiz.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Divest / Sell ${activeTpl.name}", fontSize = 11.sp, color = RedLoss)
                }
            }
        }
    }

    // UPDATE v24: Operational Telemetry (Morale, Complaints, Supply Delays)
    item(key = "biz_ops_telemetry_card") {
        val complaintCost = ensuredBiz.openComplaints * 600L
        SectionCard(
            title = "Operational Telemetry & Quality Control",
            badge = if (ensuredBiz.openComplaints > 0) "${ensuredBiz.openComplaints} Open Issues" else "SLA Clean ✓",
            badgeColor = if (ensuredBiz.openComplaints > 0) RedLoss else EmeraldBright,
            subtitle = "Track team morale, vendor SLA delays, and client escalations impacting revenue."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("Team Morale", "${ensuredBiz.employeeMorale} / 100", if (ensuredBiz.employeeMorale >= 70) EmeraldBright else GoldAccent, Modifier.weight(1f))
                StatTile("Open Complaints", "${ensuredBiz.openComplaints}", if (ensuredBiz.openComplaints > 0) RedLoss else EmeraldBright, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("Vendor Delivery", if (ensuredBiz.supplierDelayDays > 0) "Delayed (${ensuredBiz.supplierDelayDays}d)" else "On Time", if (ensuredBiz.supplierDelayDays > 0) RedLoss else EmeraldBright, Modifier.weight(1f))
                StatTile("Regional Opex", "${String.format(Locale.US, "%.0f%%", BusinessEngine.getCityOperatingCostMultiplier(s) * 100.0)}", SkyInfo, Modifier.weight(1f))
            }
            if (ensuredBiz.openComplaints > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { vm.resolveBusinessComplaints() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                ) {
                    Text("Resolve ${ensuredBiz.openComplaints} Complaints (${BusinessEngine.formatINR(complaintCost)} • +5 Loyalty)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }

    // UPDATE 2.1: Supplier Partner & Customer Loyalty
    item(key = "biz_supplier_loyalty_card") {
        val curSup = BusinessEngine.getSupplierPartner(ensuredBiz.selectedSupplierId)
        SectionCard(
            title = "Supplier Partner & Client Loyalty",
            badge = "Loyalty ${ensuredBiz.customerLoyaltyScore}/100",
            badgeColor = if (ensuredBiz.customerLoyaltyScore >= 70) EmeraldBright else GoldAccent,
            subtitle = "Active Supplier: ${curSup.name} (${curSup.reliabilityPct}% reliable). Higher loyalty boosts repeat demand.",
            accentBorder = true
        ) {
            AnimatedMetricBar(
                progress = ensuredBiz.customerLoyaltyScore / 100f,
                barColor = if (ensuredBiz.customerLoyaltyScore >= 70) EmeraldBright else GoldAccent
            )
            Spacer(modifier = Modifier.height(8.dp))
            GameCatalog.supplierPartners.forEach { sup ->
                val isSelected = sup.id == ensuredBiz.selectedSupplierId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = if (isSelected) EmeraldPrimary.copy(alpha = 0.14f) else BgCard,
                    border = BorderStroke(1.dp, if (isSelected) EmeraldBright else BorderSlate)
                ) {
                    Row(
                        modifier = Modifier.padding(9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${sup.name} (${sup.reliabilityPct}%)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(sup.description, fontSize = 11.sp, color = TextMuted)
                        }
                        if (isSelected) {
                            Text("ACTIVE ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            OutlinedButton(
                                onClick = { vm.selectBusinessSupplier(sup.id) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text("Select", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. PHASE 2: Product Menu & Per-Item Inventory Management
    item(key = "biz_products_inventory_card") {
        val stockFulfillmentPct = (BusinessEngine.getProductStockFulfillmentFactor(ensuredBiz) * 100.0).roundToInt()
        SectionCard(
            title = "Service Lines & Capacity Units",
            badge = "$stockFulfillmentPct% In Stock",
            badgeColor = if (stockFulfillmentPct >= 90) EmeraldBright else GoldAccent,
            subtitle = "Each company runs its own high-growth product/service lines. Keep capacity funded to capture 100% of demand.",
            accentBorder = true
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Auto-Replenish Capacity", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Switch(
                    checked = ensuredBiz.autoRestock,
                    onCheckedChange = { vm.toggleAutoRestock() }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            ensuredBiz.products.forEach { prod ->
                val stockRatio = (prod.stockUnits.toFloat() / max(1, prod.maxStock).toFloat()).coerceIn(0f, 1f)
                val missing = max(0, prod.maxStock - prod.stockUnits)
                val restockCost = missing.toLong() * prod.unitCost.toLong()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, if (prod.stockUnits == 0) RedLoss else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(
                                    "Sell: ₹${prod.sellingPrice} • Cost: ₹${prod.unitCost} • Profit/Unit: ₹${prod.sellingPrice - prod.unitCost} (${(prod.demandShare * 100).roundToInt()}% share)",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                            Text(
                                "${prod.stockUnits} / ${prod.maxStock}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (stockRatio >= 0.35f) EmeraldBright else RedLoss
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        AnimatedMetricBar(
                            progress = stockRatio,
                            barColor = if (stockRatio >= 0.35f) EmeraldBright else RedLoss
                        )
                        if (missing > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { vm.restockProduct(prod.skuId) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("Refill +$missing units (${BusinessEngine.formatINR(restockCost)})", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { vm.restockAllProducts() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text("Replenish All Lines to 100%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // 4. Daily Controls & Scaling
    item(key = "biz_controls_card") {
        val upgradeCost = (activeTpl.setupCost * 0.65 * activeBiz.level).roundToLong()
        val branchCost = (activeTpl.setupCost * 0.85 * activeBiz.branches).roundToLong()
        val bulkCost = activeTpl.baseUnitCost.toLong() * activeTpl.baseDailyCustomers.toLong() * 14L
        val flashCost = max(1_500L, (activeTpl.setupCost * 0.08).roundToLong())

        SectionCard(
            title = "Daily Controls & Scaling",
            badge = "Live Effect",
            badgeColor = EmeraldBright,
            subtitle = "Tune price, quality, ads, and Udhaar or expand this business."
        ) {
            Text("Selling Price: ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} (${(activeBiz.priceMultiplier * 100).roundToInt()}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Slider(value = activeBiz.priceMultiplier, onValueChange = { vm.updateBusinessControls(priceMult = it) }, valueRange = 0.60f..1.80f)

            Text("Quality Level: ${(activeBiz.qualityMultiplier * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Slider(value = activeBiz.qualityMultiplier, onValueChange = { vm.updateBusinessControls(qualityMult = it) }, valueRange = 0.75f..1.40f)

            Text("Weekly Marketing: ${BusinessEngine.formatINR(activeBiz.weeklyMarketing)}/wk", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Slider(value = activeBiz.weeklyMarketing.toFloat(), onValueChange = { vm.updateBusinessControls(marketing = (it / 500f).roundToLong() * 500L) }, valueRange = 0f..50_000f)

            Text("B2B Credit Terms (A/R): ${activeBiz.udhaarPercent}%", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Slider(value = activeBiz.udhaarPercent.toFloat(), onValueChange = { vm.updateBusinessControls(udhaarPct = it.roundToInt()) }, valueRange = 0f..50f)

            Button(onClick = { vm.upgradeBusinessCapacity() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                Text("Upgrade to Level ${activeBiz.level + 1} (${BusinessEngine.formatINR(upgradeCost)})")
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { vm.openNewBranch() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
            ) {
                Text("Open Division #${activeBiz.branches + 1} (${BusinessEngine.formatINR(branchCost)})", fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = { vm.startFlashSale() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                Text(
                    if (activeBiz.flashSaleDaysRemaining > 0)
                        "Flash Offer Active (+25% Buyers • ${activeBiz.flashSaleDaysRemaining}d left)"
                    else
                        "Start 3-Day Flash Offer (${BusinessEngine.formatINR(flashCost)} • +25% Buyers)"
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = { vm.buyBulkInventory() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                Text(
                    if (activeBiz.bulkStockDiscountWeeks > 0)
                        "Bulk Stock Active (${activeBiz.bulkStockDiscountWeeks} wks left)"
                    else
                        "Buy Bulk Stock (${BusinessEngine.formatINR(bulkCost)} • 10% Lower Cost)"
                )
            }
        }
    }



    // UPDATE v28: Factories, Manufacturing & Procurement Bidding Contracts
    item(key = "biz_factories_procurement_card") {
        val factoryCostCut = ((1.0 - SupplyChainEngine.getTotalFactoryCostDiscountMultiplier(s, activeBiz.id)) * 100.0).roundToInt()
        val hedged = SupplyChainEngine.hasCommodityPriceHedge(s)
        SectionCard(
            title = "Factories, Supply Chain & Procurement Bidding",
            badge = "${s.ownedFactories.size} Plants • -$factoryCostCut% COGS",
            badgeColor = EmeraldBright,
            subtitle = if (hedged) "Commodity Price Hedge ACTIVE ✓ • Build factories across unlocked Indian states and negotiate bulk supplier bids." else "Build factories across unlocked Indian states and lock in procurement bidding contracts.",
            accentBorder = true
        ) {
            if (s.ownedFactories.isEmpty()) {
                Text("No owned manufacturing or fulfillment plants yet. Build your first plant in Karnataka HQ or any unlocked state!", fontSize = 11.5.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { vm.buildFactoryInState("st_karnataka", activeBiz.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp)
                ) {
                    Text("Construct Karnataka Plant for ${activeTpl.name}", fontSize = 11.5.sp)
                }
            } else {
                s.ownedFactories.forEach { fac ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        shape = RoundedCornerShape(9.dp),
                        color = BgCard,
                        border = BorderStroke(1.dp, PurpleRoyal.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(9.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${fac.name} (Lvl ${fac.level}/5)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                Text("-${fac.unitCostReductionPct}% COGS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                            }
                            Text(
                                "${fac.stateName} • Automation ${fac.automationPct}% • Output ${fac.dailyOutputCapacity}/d • Raw Stock ${fac.rawMaterialUnits}/${fac.maxRawMaterialUnits}",
                                fontSize = 10.5.sp,
                                color = TextMuted
                            )
                            if (fac.level < 5) {
                                Spacer(modifier = Modifier.height(5.dp))
                                OutlinedButton(
                                    onClick = { vm.upgradeFactoryAutomation(fac.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 3.dp)
                                ) {
                                    Text("Upgrade Robotics & Machinery (${BusinessEngine.formatINR(95_000L * fac.level.toLong())})", fontSize = 10.5.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("SUPPLIER PROCUREMENT BIDDING CONTRACTS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            GameCatalog.procurementContracts.forEach { offer ->
                val active = s.activeProcurementContracts.firstOrNull { it.id == offer.id }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = if (active != null) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${offer.contractType}: ${offer.supplierName}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("-${offer.cogsDiscountPct}%", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text(offer.description, fontSize = 10.5.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(5.dp))
                        if (active != null) {
                            Text("CONTRACT ACTIVE (${active.daysRemaining}d left) ✓", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(
                                onClick = { vm.signProcurementContract(offer.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("Award Procurement Bid (${BusinessEngine.formatINR(offer.upfrontCommitment)})", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }


    // UPDATE v29: Corporate Tech Upgrades (Unlocks ach_tech_pioneer & cuts power/spoilage/GST!)
    item(key = "biz_tech_upgrades_card") {
        SectionCard(
            title = "Corporate Tech & Automation Upgrades",
            badge = "${s.unlockedUpgrades.size} / ${GameCatalog.businessUpgrades.size} Active",
            badgeColor = SkyInfo,
            subtitle = "Company-wide upgrades boosting capacity, repeat clients, solar savings, QA, and GST credits.",
            accentBorder = true
        ) {
            GameCatalog.businessUpgrades.forEach { upg ->
                val owned = upg.id in s.unlockedUpgrades
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = if (owned) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, if (owned) EmeraldPrimary.copy(alpha = 0.55f) else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(upg.title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                            Text(upg.benefitBadge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                        }
                        Text(upg.description, fontSize = 10.5.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(5.dp))
                        if (owned) {
                            Text("INSTALLED ACROSS GROUP ✓", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(
                                onClick = { vm.buyBusinessUpgrade(upg.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("Install Upgrade (${BusinessEngine.formatINR(upg.cost)})", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // UPDATE v29: B2B Client Contracts (Unlocks ach_contract_pro & recurring daily revenue!)
    item(key = "biz_b2b_contracts_card") {
        val compScore = BusinessEngine.getComplianceScore(s)
        SectionCard(
            title = "Enterprise B2B Client Contracts",
            badge = "${s.activeContracts.size} Active",
            badgeColor = GoldAccent,
            subtitle = "Sign recurring multi-week B2B retainers with completion bonuses (Compliance: $compScore%).",
            accentBorder = true
        ) {
            if (s.activeContracts.isNotEmpty()) {
                Text("ACTIVE RUNNING CONTRACTS", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                s.activeContracts.forEach { ac ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        shape = RoundedCornerShape(9.dp),
                        color = EmeraldPrimary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(9.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${ac.clientName} — ${ac.title}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text("${ac.daysRemaining}d left", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                            }
                            Text(
                                "+${BusinessEngine.formatINR(ac.dailyPayout)}/day • Completion Bonus +${BusinessEngine.formatINR(ac.completionBonus)}",
                                fontSize = 10.5.sp,
                                color = EmeraldBright
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text("AVAILABLE CONTRACTS FOR YOUR COMPANIES", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            val ownedIds = s.ownedBusinesses.map { it.id }.toSet()
            val sortedContracts = GameCatalog.contracts.sortedByDescending { it.requiredBizId in ownedIds }
            sortedContracts.forEach { cnt ->
                val isRunning = s.activeContracts.any { it.templateId == cnt.id }
                val ownsReq = cnt.requiredBizId in ownedIds
                val reqName = BusinessEngine.getTemplate(cnt.requiredBizId).name
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, if (ownsReq) BorderGold else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${cnt.clientName} (${cnt.durationDays}d)", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${BusinessEngine.formatINR(cnt.dailyPayout)}/d", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text("${cnt.title} • Bonus ${BusinessEngine.formatINR(cnt.completionBonus)} • Deposit ${BusinessEngine.formatINR(cnt.upfrontDeposit)}", fontSize = 10.5.sp, color = TextMuted)
                        Text("Needs: $reqName • ★${cnt.minRating} • ${cnt.minCompliance}% Compliance", fontSize = 10.sp, color = if (ownsReq) SkyInfo else TextMuted)
                        Spacer(modifier = Modifier.height(5.dp))
                        Button(
                            onClick = { vm.signSupplyContract(cnt.id) },
                            enabled = !isRunning && ownsReq,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text(
                                when {
                                    isRunning -> "Contract Active ✓"
                                    !ownsReq -> "Launch $reqName First"
                                    else -> "Sign Contract (Deposit ${BusinessEngine.formatINR(cnt.upfrontDeposit)})"
                                },
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // UPDATE v29: Franchise Partner Licensing & Regional Warehouses
    item(key = "biz_franchise_warehouse_card") {
        val dailyRoyalty = BusinessEngine.getFranchiseDailyRoyalty(s)
        val whDiscountPct = ((1.0 - BusinessEngine.getWarehouseCogsDiscount(s)) * 100.0).roundToInt()
        SectionCard(
            title = "Franchise Licensing & Fulfillment Warehouses",
            badge = "+${BusinessEngine.formatINR(dailyRoyalty)}/d • -$whDiscountPct% COGS",
            badgeColor = EmeraldBright,
            subtitle = "License your brand to partner cities for passive royalties and unlock warehouses to cut direct costs."
        ) {
            Text("FRANCHISE PARTNER DEALS", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            GameCatalog.franchiseDeals.forEach { deal ->
                val active = deal.id in s.activeFranchiseIds
                val ownsReq = s.ownedBusinesses.any { it.id == deal.requiredBizId }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = if (active) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${deal.title} (${deal.partnerCity})", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("+${BusinessEngine.formatINR(deal.dailyRoyalty)}/d", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text("Upfront Fee +${BusinessEngine.formatINR(deal.upfrontFee)} • Min Rep ${deal.minReputation}/100", fontSize = 10.5.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(5.dp))
                        if (active) {
                            Text("FRANCHISE PAYING DAILY ROYALTIES ✓", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(
                                onClick = { vm.launchFranchisePartner(deal.id) },
                                enabled = ownsReq,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text(if (ownsReq) "License Franchise (+${BusinessEngine.formatINR(deal.upfrontFee)})" else "Own ${BusinessEngine.getTemplate(deal.requiredBizId).name} First", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("FULFILLMENT WAREHOUSE TIERS", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            GameCatalog.warehouseTiers.forEach { wh ->
                val unlocked = wh.id in s.unlockedWarehouseIds
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    shape = RoundedCornerShape(9.dp),
                    color = if (unlocked) SkyInfo.copy(alpha = 0.12f) else BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(wh.name, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(wh.capacityTag, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        }
                        Text("${wh.description} (${BusinessEngine.formatINR(wh.weeklyHoldCost)}/wk hold)", fontSize = 10.5.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(5.dp))
                        if (unlocked) {
                            Text("WAREHOUSE ACTIVE ✓", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            OutlinedButton(
                                onClick = { vm.toggleWarehouseTier(wh.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("Commission Warehouse (${BusinessEngine.formatINR(wh.setupCost)})", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // UPDATE v26: R&D Lab & Proprietary Patents (Competitive Moat)
    item(key = "biz_rd_patents_card") {
        val moatScore = BusinessEngine.getPatentMoatScore(s)
        SectionCard(
            title = "R&D Lab & Proprietary Patents",
            badge = "${s.unlockedPatentIds.size} / ${GameCatalog.patentCatalog.size} • Moat $moatScore",
            badgeColor = PurpleRoyal,
            subtitle = "Research proprietary IP to cut unit costs permanently, boost demand, slow rivals, and grow Balance Sheet intangibles.",
            accentBorder = true
        ) {
            GameCatalog.patentCatalog.forEach { pat ->
                val owned = pat.id in s.unlockedPatentIds
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = if (owned) PurpleRoyal.copy(alpha = 0.14f) else BgCard,
                    border = BorderStroke(1.dp, if (owned) PurpleRoyal.copy(alpha = 0.65f) else BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(pat.name, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary, modifier = Modifier.weight(1f))
                            Text(pat.sectorTag, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurpleRoyal)
                        }
                        Text(
                            "-${pat.costReductionPct}% Unit Cost • +${pat.demandBoostPct}% Demand • IP Value ${BusinessEngine.formatINR(pat.assetValuation)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldBright
                        )
                        Text(pat.description, fontSize = 11.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (owned) {
                            Text("PATENT GRANTED & ACTIVE ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                        } else {
                            Button(
                                onClick = { vm.researchPatent(pat.id) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Fund R&D Patent (${BusinessEngine.formatINR(pat.researchCost)})", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // 5. Complete Dossier
    item(key = "biz_complete_guide_card") {
        SectionCard(
            title = "Executive Dossier & Operating Model",
            badge = "Full Guide",
            badgeColor = SkyInfo,
            subtitle = "Working hours, inputs, permits, daily steps, and tips for ${activeTpl.name}."
        ) {
            Text("OVERVIEW", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            Text(activeTpl.tagline, fontSize = 12.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))

            Text("WORKING HOURS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
            Text(activeTpl.workingHours, fontSize = 12.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(8.dp))

            Text("KEY RAW MATERIALS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = SkyInfo)
            Text(activeTpl.keyRawMaterials, fontSize = 11.5.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))

            Text("REQUIRED PERMITS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = GoldChampagne)
            Text(activeTpl.requiredPermitsNote, fontSize = 11.5.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(10.dp))

            activeTpl.blueprint.forEach { step ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = BgCard,
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(step.stepLabel, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = GoldAccent)
                        Text(step.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(step.description, fontSize = 11.5.sp, color = TextMuted)
                    }
                }
            }
        }
    }
}
