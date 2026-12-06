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
    subTab: Int,
    vm: GameViewModel
) {
    val ensuredBiz = BusinessEngine.ensureProducts(activeBiz)

    // Compact Business Switcher when you own more than 1 company
    if (s.ownedBusinesses.size > 1) {
        item(key = "biz_switcher_strip") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(s.ownedBusinesses) { _, bizItem ->
                    val bizTpl = BusinessEngine.getTemplate(bizItem.id)
                    FilterChip(
                        selected = bizItem.id == activeBiz.id,
                        onClick = { vm.selectActiveBusiness(bizItem.id) },
                        label = { Text("${bizTpl.name} (Lvl ${bizItem.level})", fontSize = 11.5.sp) }
                    )
                }
            }
        }
    }

    when (subTab) {
        // SUB-TAB 0: LIVE STATUS & INDUSTRY OPS
        0 -> {
            item(key = "biz_live_status") {
                val isProfitable = pnl.netProfit >= 0L
                val dailyGross = (pnl.grossSales / 7.0).roundToLong()
                val dailyNetPat = (pnl.netProfit / 7.0).roundToLong()
                val repairCost = max(1_200L, (activeTpl.setupCost * 0.004 * (100 - ensuredBiz.shopCondition)).roundToLong())
                val totalDemandBonusPct = ((BusinessEngine.getCityDemandMultiplier(s) - 1.0) * 100.0).roundToInt()

                SectionCard(
                    title = activeTpl.name,
                    badge = if (isProfitable) "Profitable" else "Making Loss",
                    badgeColor = if (isProfitable) EmeraldBright else RedLoss,
                    subtitle = "${activeTpl.sector} • Level ${activeBiz.level} • ${activeBiz.branches} Branch(es)",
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
                    LiveCashflowPulseGraph(isProfitable = isProfitable, capacityPct = pnl.capacityPct)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Buyers / Day", "${pnl.actualDailyCustomers} / ${pnl.maxCapacity}", TextPrimary, Modifier.weight(1f))
                        LiveAnimatedStatCard("Daily Sales", dailyGross, SkyInfo, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiveAnimatedStatCard("Daily Profit", dailyNetPat, if (dailyNetPat >= 0L) EmeraldBright else RedLoss, Modifier.weight(1f))
                        LiveAnimatedStatCard("Weekly Profit", pnl.netProfit, if (pnl.netProfit >= 0L) EmeraldBright else RedLoss, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Shop Condition: ${ensuredBiz.shopCondition}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (ensuredBiz.shopCondition >= 70) EmeraldBright else GoldAccent
                        )
                        if (ensuredBiz.shopCondition < 98) {
                            TextButton(onClick = { vm.repairBusinessShop() }) {
                                Text("Repair (${BusinessEngine.formatINR(repairCost)})", fontSize = 11.5.sp, color = GoldAccent)
                            }
                        }
                    }
                    AnimatedMetricBar(
                        progress = ensuredBiz.shopCondition / 100f,
                        barColor = if (ensuredBiz.shopCondition >= 70) EmeraldBright else GoldAccent
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    UnitEconomicsBreakdownBar(pnl = pnl)
                    Spacer(modifier = Modifier.height(10.dp))

                    LedgerRow("Customer Rating", String.format(Locale.US, "★ %.2f / 5.00", activeBiz.rating), GoldChampagne)
                    LedgerRow("Price vs. Cost", "${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} vs. ${BusinessEngine.formatINR(pnl.unitCost.toLong())} (${String.format(Locale.US, "%.0f%%", pnl.grossMarginPct)} margin)", EmeraldBright)
                    LedgerRow("Season & Market", "${seasonNow.name.substringBefore(" (")} • ${econNow.name}", SkyInfo)
                    LedgerRow("City & Global Bonus", "+$totalDemandBonusPct% extra buyers", EmeraldBright)
                    LedgerRow("Break-Even Sales", "${BusinessEngine.formatINR(pnl.breakEvenWeeklySales)} / wk", GoldAccent)
                }
            }

            item(key = "biz_sector_ops") {
                val indView = IndustryOperationsEngine.getTelemetryView(ensuredBiz, s)
                val demPct = ((indView.demandMultiplier - 1.0) * 100.0).roundToInt()
                val costPct = ((indView.costMultiplier - 1.0) * 100.0).roundToInt()
                SectionCard(
                    title = indView.moduleTitle,
                    badge = "Dem ${if (demPct >= 0) "+" else ""}$demPct% • Cost ${if (costPct >= 0) "+" else ""}$costPct%",
                    badgeColor = SkyInfo,
                    subtitle = pnl.sectorBreakdownNote.ifBlank { "Special controls for your ${activeTpl.sector} business." }
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(indView.metric1Label, indView.metric1Value, EmeraldBright, Modifier.weight(1f))
                        StatTile(indView.metric2Label, indView.metric2Value, GoldAccent, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(indView.metric3Label, indView.metric3Value, SkyInfo, Modifier.weight(1f))
                        StatTile(indView.metric4Label, indView.metric4Value, PurpleRoyal, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { vm.performIndustryAction(isPrimary = true) },
                            modifier = Modifier.weight(1f).bouncyPressScale(0.97f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Text("${indView.primaryActionLabel}\n${BusinessEngine.formatINR(indView.primaryActionCost)}", fontSize = 10.5.sp)
                        }
                        OutlinedButton(
                            onClick = { vm.performIndustryAction(isPrimary = false) },
                            modifier = Modifier.weight(1f).bouncyPressScale(0.97f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Text("${indView.secondaryActionLabel}\n${BusinessEngine.formatINR(indView.secondaryActionCost)}", fontSize = 10.5.sp, color = GoldAccent)
                        }
                    }
                    if (s.ownedBusinesses.size > 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { vm.sellBusiness(activeBiz.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Sell ${activeTpl.name}", fontSize = 11.5.sp, color = RedLoss)
                        }
                    }
                }
            }

            item(key = "biz_mood_complaints") {
                val complaintCost = ensuredBiz.openComplaints * 600L
                SectionCard(
                    title = "Team Mood & Complaints",
                    badge = if (ensuredBiz.openComplaints > 0) "${ensuredBiz.openComplaints} Open" else "All Good ✓",
                    badgeColor = if (ensuredBiz.openComplaints > 0) RedLoss else EmeraldBright,
                    subtitle = "Happy staff and fast support keep buyers coming back."
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Team Mood", "${ensuredBiz.employeeMorale} / 100", if (ensuredBiz.employeeMorale >= 70) EmeraldBright else GoldAccent, Modifier.weight(1f))
                        StatTile("Complaints", "${ensuredBiz.openComplaints}", if (ensuredBiz.openComplaints > 0) RedLoss else EmeraldBright, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("Supplier Delivery", if (ensuredBiz.supplierDelayDays > 0) "Late (${ensuredBiz.supplierDelayDays}d)" else "On Time", if (ensuredBiz.supplierDelayDays > 0) RedLoss else EmeraldBright, Modifier.weight(1f))
                        StatTile("Customer Loyalty", "${ensuredBiz.customerLoyaltyScore} / 100", SkyInfo, Modifier.weight(1f))
                    }
                    if (ensuredBiz.openComplaints > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { vm.resolveBusinessComplaints() },
                            modifier = Modifier.fillMaxWidth().bouncyPressScale(0.98f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                        ) {
                            Text("Fix ${ensuredBiz.openComplaints} Complaints (${BusinessEngine.formatINR(complaintCost)})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // SUB-TAB 1: PRICES, SCALING & STOCK
        1 -> {
            item(key = "biz_price_controls") {
                val upgradeCost = (activeTpl.setupCost * 0.65 * activeBiz.level).roundToLong()
                val branchCost = (activeTpl.setupCost * 0.85 * activeBiz.branches).roundToLong()
                val bulkCost = activeTpl.baseUnitCost.toLong() * activeTpl.baseDailyCustomers.toLong() * 14L
                val flashCost = max(1_500L, (activeTpl.setupCost * 0.08).roundToLong())

                SectionCard(
                    title = "Pricing, Ads & Growth",
                    badge = "Live Changes",
                    badgeColor = EmeraldBright,
                    subtitle = "Adjust how you price, promote, and scale ${activeTpl.name}."
                ) {
                    Text("Selling Price: ${BusinessEngine.formatINR(pnl.sellingPrice.toLong())} (${(activeBiz.priceMultiplier * 100).roundToInt()}%)", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(value = activeBiz.priceMultiplier, onValueChange = { vm.updateBusinessControls(priceMult = it) }, valueRange = 0.60f..1.80f)

                    Text("Product Quality: ${(activeBiz.qualityMultiplier * 100).roundToInt()}%", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(value = activeBiz.qualityMultiplier, onValueChange = { vm.updateBusinessControls(qualityMult = it) }, valueRange = 0.75f..1.40f)

                    Text("Weekly Ads Spend: ${BusinessEngine.formatINR(activeBiz.weeklyMarketing)} / wk", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(value = activeBiz.weeklyMarketing.toFloat(), onValueChange = { vm.updateBusinessControls(marketing = (it / 500f).roundToLong() * 500L) }, valueRange = 0f..50_000f)

                    Text("Credit Allowed (Udhaar): ${activeBiz.udhaarPercent}% of sales", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Slider(value = activeBiz.udhaarPercent.toFloat(), onValueChange = { vm.updateBusinessControls(udhaarPct = it.roundToInt()) }, valueRange = 0f..50f)

                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { vm.upgradeBusinessCapacity() },
                        modifier = Modifier.fillMaxWidth().bouncyPressScale(0.98f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Upgrade to Level ${activeBiz.level + 1} (${BusinessEngine.formatINR(upgradeCost)})")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { vm.openNewBranch() },
                        modifier = Modifier.fillMaxWidth().bouncyPressScale(0.98f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = BgDark)
                    ) {
                        Text("Open Branch #${activeBiz.branches + 1} (${BusinessEngine.formatINR(branchCost)})", fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { vm.startFlashSale() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (activeBiz.flashSaleDaysRemaining > 0) "Flash (${activeBiz.flashSaleDaysRemaining}d)"
                                else "Flash Sale (${BusinessEngine.formatINR(flashCost)})",
                                fontSize = 11.sp
                            )
                        }
                        OutlinedButton(
                            onClick = { vm.buyBulkInventory() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (activeBiz.bulkStockDiscountWeeks > 0) "Bulk (${activeBiz.bulkStockDiscountWeeks}w)"
                                else "Bulk -10% (${BusinessEngine.formatINR(bulkCost)})",
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            item(key = "biz_products_stock") {
                val stockFulfillmentPct = (BusinessEngine.getProductStockFulfillmentFactor(ensuredBiz) * 100.0).roundToInt()
                SectionCard(
                    title = "Products & Stock",
                    badge = "$stockFulfillmentPct% Ready",
                    badgeColor = if (stockFulfillmentPct >= 90) EmeraldBright else GoldAccent,
                    subtitle = "Keep products stocked so you never miss customer sales."
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Refill Stock", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Uses daily material budget — no extra charge", fontSize = 11.sp, color = TextMuted)
                        }
                        Switch(checked = ensuredBiz.autoRestock, onCheckedChange = { vm.toggleAutoRestock() })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ensuredBiz.products.forEach { prod ->
                        val stockRatio = (prod.stockUnits.toFloat() / max(1, prod.maxStock).toFloat()).coerceIn(0f, 1f)
                        val missing = max(0, prod.maxStock - prod.stockUnits)
                        val restockCost = missing.toLong() * prod.unitCost.toLong()
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, if (prod.stockUnits == 0) RedLoss else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(11.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(
                                            "Sell ₹${prod.sellingPrice} • Cost ₹${prod.unitCost} • Profit ₹${prod.sellingPrice - prod.unitCost}/unit",
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }
                                    Text(
                                        "${prod.stockUnits}/${prod.maxStock}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (stockRatio >= 0.35f) EmeraldBright else RedLoss
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                AnimatedMetricBar(progress = stockRatio, barColor = if (stockRatio >= 0.35f) EmeraldBright else RedLoss)
                                if (missing > 0) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = { vm.restockProduct(prod.skuId) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text("Refill +$missing units (${BusinessEngine.formatINR(restockCost)})", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { vm.restockAllProducts() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Refill All Products to 100%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // SUB-TAB 2: SUPPLIERS, FACTORIES, UPGRADES & PATENTS
        2 -> {
            item(key = "biz_suppliers") {
                val curSup = BusinessEngine.getSupplierPartner(ensuredBiz.selectedSupplierId)
                SectionCard(
                    title = "Supplier Choice",
                    badge = "${curSup.reliabilityPct}% On-Time",
                    badgeColor = EmeraldBright,
                    subtitle = "Pick a cheaper local supplier or a reliable premium partner."
                ) {
                    GameCatalog.supplierPartners.forEach { sup ->
                        val isSelected = sup.id == ensuredBiz.selectedSupplierId
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) EmeraldPrimary.copy(alpha = 0.13f) else BgCard,
                            border = BorderStroke(1.dp, if (isSelected) EmeraldBright else BorderSlate)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${sup.name} (${sup.reliabilityPct}%)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    Text(sup.description, fontSize = 11.sp, color = TextMuted)
                                }
                                if (isSelected) {
                                    Text("ACTIVE ✓", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                } else {
                                    OutlinedButton(onClick = { vm.selectBusinessSupplier(sup.id) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                                        Text("Choose", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "biz_factories_supply") {
                val factoryCostCut = ((1.0 - SupplyChainEngine.getTotalFactoryCostDiscountMultiplier(s, activeBiz.id)) * 100.0).roundToInt()
                SectionCard(
                    title = "Factories & Bulk Supply Bids",
                    badge = "${s.ownedFactories.size} Plants • -$factoryCostCut% Cost",
                    badgeColor = EmeraldBright,
                    subtitle = "Build factories and sign bulk supply contracts to cut material costs."
                ) {
                    if (s.ownedFactories.isEmpty()) {
                        Button(
                            onClick = { vm.buildFactoryInState("st_karnataka", activeBiz.id) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Build First Factory in Karnataka", fontSize = 12.sp)
                        }
                    } else {
                        s.ownedFactories.forEach { fac ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = BgCard,
                                border = BorderStroke(1.dp, PurpleRoyal.copy(alpha = 0.50f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${fac.name} (Lvl ${fac.level}/5)", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text("-${fac.unitCostReductionPct}% Cost", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                    }
                                    Text("${fac.stateName} • Automation ${fac.automationPct}% • Raw Stock ${fac.rawMaterialUnits}/${fac.maxRawMaterialUnits}", fontSize = 10.5.sp, color = TextMuted)
                                    if (fac.level < 5) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedButton(
                                            onClick = { vm.upgradeFactoryAutomation(fac.id) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(vertical = 4.dp)
                                        ) {
                                            Text("Upgrade Machines (${BusinessEngine.formatINR(95_000L * fac.level.toLong())})", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Bulk Supplier Contracts", GoldAccent)
                    GameCatalog.procurementContracts.forEach { offer ->
                        val active = s.activeProcurementContracts.firstOrNull { it.id == offer.id }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active != null) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(offer.supplierName, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("-${offer.cogsDiscountPct}%", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text(offer.description, fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (active != null) {
                                    Text("Active (${active.daysRemaining} days left) ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(
                                        onClick = { vm.signProcurementContract(offer.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text("Sign Contract (${BusinessEngine.formatINR(offer.upfrontCommitment)})", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "biz_tech_warehouses") {
                SectionCard(
                    title = "Tech Upgrades & Warehouses",
                    badge = "${s.unlockedUpgrades.size}/${GameCatalog.businessUpgrades.size} Tech",
                    badgeColor = SkyInfo,
                    subtitle = "One-time upgrades that help every business you own."
                ) {
                    GameCatalog.businessUpgrades.forEach { upg ->
                        val owned = upg.id in s.unlockedUpgrades
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (owned) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, if (owned) EmeraldPrimary.copy(alpha = 0.45f) else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(upg.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(upg.benefitBadge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                }
                                Text(upg.description, fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                if (owned) {
                                    Text("Installed ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(
                                        onClick = { vm.buyBusinessUpgrade(upg.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text("Install (${BusinessEngine.formatINR(upg.cost)})", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SectionLabel("Storage Warehouses", SkyInfo)
                    GameCatalog.warehouseTiers.forEach { wh ->
                        val unlocked = wh.id in s.unlockedWarehouseIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (unlocked) SkyInfo.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(wh.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(wh.capacityTag, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                }
                                Text("${wh.description} (${BusinessEngine.formatINR(wh.weeklyHoldCost)}/wk)", fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                if (unlocked) {
                                    Text("Active ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    OutlinedButton(
                                        onClick = { vm.toggleWarehouseTier(wh.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text("Buy Warehouse (${BusinessEngine.formatINR(wh.setupCost)})", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "biz_patents") {
                val moatScore = BusinessEngine.getPatentMoatScore(s)
                SectionCard(
                    title = "Research & Patents",
                    badge = "${s.unlockedPatentIds.size}/${GameCatalog.patentCatalog.size} • Moat $moatScore",
                    badgeColor = PurpleRoyal,
                    subtitle = "Create patented tech to lower costs forever and boost company value."
                ) {
                    GameCatalog.patentCatalog.forEach { pat ->
                        val owned = pat.id in s.unlockedPatentIds
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (owned) PurpleRoyal.copy(alpha = 0.13f) else BgCard,
                            border = BorderStroke(1.dp, if (owned) PurpleRoyal.copy(alpha = 0.55f) else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pat.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(pat.sectorTag, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurpleRoyal)
                                }
                                Text("-${pat.costReductionPct}% Cost • +${pat.demandBoostPct}% Buyers • Value ${BusinessEngine.formatINR(pat.assetValuation)}", fontSize = 11.sp, color = EmeraldBright)
                                Text(pat.description, fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(6.dp))
                                if (owned) {
                                    Text("Patent Owned ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(
                                        onClick = { vm.researchPatent(pat.id) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Research Patent (${BusinessEngine.formatINR(pat.researchCost)})", fontSize = 11.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SUB-TAB 3: CLIENT DEALS, FRANCHISES & SIMPLE GUIDE
        else -> {
            item(key = "biz_client_contracts") {
                val compScore = BusinessEngine.getComplianceScore(s)
                SectionCard(
                    title = "Client Contracts",
                    badge = "${s.activeContracts.size} Running",
                    badgeColor = GoldAccent,
                    subtitle = "Sign steady daily-income contracts with big clients (Your License Score: $compScore%)."
                ) {
                    if (s.activeContracts.isNotEmpty()) {
                        SectionLabel("Running Now", EmeraldBright)
                        s.activeContracts.forEach { ac ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldPrimary.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${ac.clientName} — ${ac.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Text("${ac.daysRemaining}d left", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                    }
                                    Text("+${BusinessEngine.formatINR(ac.dailyPayout)}/day • Bonus +${BusinessEngine.formatINR(ac.completionBonus)}", fontSize = 11.sp, color = EmeraldBright)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    SectionLabel("Available Contracts", SkyInfo)
                    val ownedIds = s.ownedBusinesses.map { it.id }.toSet()
                    GameCatalog.contracts.sortedByDescending { it.requiredBizId in ownedIds }.forEach { cnt ->
                        val isRunning = s.activeContracts.any { it.templateId == cnt.id }
                        val ownsReq = cnt.requiredBizId in ownedIds
                        val reqName = BusinessEngine.getTemplate(cnt.requiredBizId).name
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, if (ownsReq) BorderGold else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${cnt.clientName} (${cnt.durationDays}d)", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(cnt.dailyPayout)}/d", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text("${cnt.title} • Bonus ${BusinessEngine.formatINR(cnt.completionBonus)}", fontSize = 10.5.sp, color = TextMuted)
                                Text("Needs: $reqName • ★${cnt.minRating} • ${cnt.minCompliance}% License Score", fontSize = 10.sp, color = if (ownsReq) SkyInfo else TextMuted)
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
                                            isRunning -> "Active ✓"
                                            !ownsReq -> "Start $reqName First"
                                            else -> "Sign Deal (Deposit ${BusinessEngine.formatINR(cnt.upfrontDeposit)})"
                                        },
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "biz_franchises") {
                val dailyRoyalty = BusinessEngine.getFranchiseDailyRoyalty(s)
                SectionCard(
                    title = "Franchise Partners",
                    badge = "+${BusinessEngine.formatINR(dailyRoyalty)}/day",
                    badgeColor = EmeraldBright,
                    subtitle = "Let partners use your brand in other cities and earn daily royalties."
                ) {
                    GameCatalog.franchiseDeals.forEach { deal ->
                        val active = deal.id in s.activeFranchiseIds
                        val ownsReq = s.ownedBusinesses.any { it.id == deal.requiredBizId }
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) EmeraldPrimary.copy(alpha = 0.12f) else BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${deal.title} (${deal.partnerCity})", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("+${BusinessEngine.formatINR(deal.dailyRoyalty)}/d", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldBright)
                                }
                                Text("Joining Fee +${BusinessEngine.formatINR(deal.upfrontFee)} • Min Reputation ${deal.minReputation}/100", fontSize = 10.5.sp, color = TextMuted)
                                Spacer(modifier = Modifier.height(5.dp))
                                if (active) {
                                    Text("Paying Daily Royalties ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldBright)
                                } else {
                                    Button(
                                        onClick = { vm.launchFranchisePartner(deal.id) },
                                        enabled = ownsReq,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        Text(
                                            if (ownsReq) "Approve Franchise (+${BusinessEngine.formatINR(deal.upfrontFee)})"
                                            else "Own ${BusinessEngine.getTemplate(deal.requiredBizId).name} First",
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "biz_simple_guide") {
                SectionCard(
                    title = "How ${activeTpl.name} Works",
                    badge = "Guide",
                    badgeColor = SkyInfo
                ) {
                    Text(activeTpl.tagline, fontSize = 12.5.sp, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    LedgerRow("Working Hours", activeTpl.workingHours)
                    LedgerRow("Key Materials", activeTpl.keyRawMaterials)
                    LedgerRow("Permits Needed", activeTpl.requiredPermitsNote, GoldChampagne)
                    Spacer(modifier = Modifier.height(8.dp))
                    activeTpl.blueprint.forEach { step ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = BgCard,
                            border = BorderStroke(1.dp, BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${step.stepLabel} • ${step.title}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                Text(step.description, fontSize = 11.5.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
