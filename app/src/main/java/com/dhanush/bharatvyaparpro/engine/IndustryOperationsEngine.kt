package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.IndustryOpsState
import com.dhanush.bharatvyaparpro.model.LedgerLog
import com.dhanush.bharatvyaparpro.model.LogType
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

data class IndustryTelemetryView(
    val moduleTitle: String,
    val metric1Label: String,
    val metric1Value: String,
    val metric2Label: String,
    val metric2Value: String,
    val metric3Label: String,
    val metric3Value: String,
    val metric4Label: String,
    val metric4Value: String,
    val primaryActionLabel: String,
    val primaryActionCost: Long,
    val secondaryActionLabel: String,
    val secondaryActionCost: Long,
    val demandMultiplier: Double,
    val costMultiplier: Double
)


data class IndustryWeeklyEconomics(
    val sectorRevenueAddon: Long,
    val sectorDirectCostAddon: Long,
    val sectorOpexAddon: Long,
    val breakdownNote: String
)

object IndustryOperationsEngine {

    fun ensureDefaults(bizId: String, current: IndustryOpsState): IndustryOpsState {
        if (current.scaleMetricValue > 0.0 && current.utilizationPct in 20..100) return current
        return when (bizId) {
            "agency_growth" -> IndustryOpsState(utilizationPct = 76, activeContractsOrNodes = 5, defectOrReturnPct = 2.0, scaleMetricValue = 1.4, uptimeOrSlaPct = 96.5)
            "d2c_commerce" -> IndustryOpsState(utilizationPct = 72, activeContractsOrNodes = 2, defectOrReturnPct = 6.5, scaleMetricValue = 2.2, uptimeOrSlaPct = 95.0)
            "wealth_advisory" -> IndustryOpsState(utilizationPct = 80, activeContractsOrNodes = 18, defectOrReturnPct = 0.8, scaleMetricValue = 12.5, uptimeOrSlaPct = 99.1)
            "logistics_tech" -> IndustryOpsState(utilizationPct = 74, activeContractsOrNodes = 14, defectOrReturnPct = 3.4, scaleMetricValue = 4.8, uptimeOrSlaPct = 94.5)
            "fintech_payments" -> IndustryOpsState(utilizationPct = 82, activeContractsOrNodes = 120, defectOrReturnPct = 0.45, scaleMetricValue = 38.0, uptimeOrSlaPct = 99.85, reserveOrComplianceBuffer = 25_000L)
            "solar_energy" -> IndustryOpsState(utilizationPct = 78, activeContractsOrNodes = 6, defectOrReturnPct = 1.8, scaleMetricValue = 14.5, uptimeOrSlaPct = 97.4, reserveOrComplianceBuffer = 40_000L)
            "ev_manufacturing" -> IndustryOpsState(utilizationPct = 70, activeContractsOrNodes = 8, defectOrReturnPct = 4.2, scaleMetricValue = 2.6, uptimeOrSlaPct = 93.8)
            "cloud_ai_datacenter" -> IndustryOpsState(utilizationPct = 84, activeContractsOrNodes = 24, defectOrReturnPct = 0.3, scaleMetricValue = 420.0, uptimeOrSlaPct = 99.94)
            else -> IndustryOpsState()
        }
    }

    fun getTelemetryView(biz: OwnedBusiness, state: GameState): IndustryTelemetryView {
        val ops = ensureDefaults(biz.id, biz.industryOps)
        val demandMult = getIndustryDemandMultiplier(biz, state)
        val costMult = getIndustryCostMultiplier(biz, state)
        return when (biz.id) {
            "agency_growth" -> IndustryTelemetryView(
                moduleTitle = "Digital Agency Ops — Retainers & Utilization",
                metric1Label = "Staff Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Retainers",
                metric2Value = "${ops.activeContractsOrNodes} Clients",
                metric3Label = "Scope Rework Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Campaign SLA",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Pitch Annual Retainers",
                primaryActionCost = 6_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Optimize Sprint Workflow",
                secondaryActionCost = 4_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "d2c_commerce" -> IndustryTelemetryView(
                moduleTitle = "E-Commerce Ops — Fulfillment, Shipping & Returns",
                metric1Label = "Warehouse Fill",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Fulfillment Nodes",
                metric2Value = "${ops.activeContractsOrNodes} Hubs",
                metric3Label = "RTO / Return Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "On-Time Shipping",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Expand Dark-Store Node",
                primaryActionCost = 14_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Cut RTO Returns (-1.5%)",
                secondaryActionCost = 7_500L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "wealth_advisory" -> IndustryTelemetryView(
                moduleTitle = "Wealth Advisory — AUM, Portfolios & SEBI Compliance",
                metric1Label = "Advisory AUM",
                metric1Value = String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue),
                metric2Label = "HNI Portfolios",
                metric2Value = "${ops.activeContractsOrNodes} Families",
                metric3Label = "SEBI Compliance",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                metric4Label = "Compliance Buffer",
                metric4Value = BusinessEngine.formatINR(ops.reserveOrComplianceBuffer),
                primaryActionLabel = "Onboard HNI Family AUM",
                primaryActionCost = 18_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "SEBI Risk & Audit Shield",
                secondaryActionCost = 9_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "logistics_tech" -> IndustryTelemetryView(
                moduleTitle = "Logistics Ops — Fleet, Drivers, Routes & Fuel",
                metric1Label = "Fleet Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Fleet Trucks",
                metric2Value = "${ops.activeContractsOrNodes} Vehicles",
                metric3Label = "Damage / Delay",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "On-Time Delivery",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Fleet & Driver Crew",
                primaryActionCost = 22_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "AI Route & Fuel Maintenance",
                secondaryActionCost = 10_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "fintech_payments" -> IndustryTelemetryView(
                moduleTitle = "FinTech Switch — Transactions, Fraud & RBI Capital",
                metric1Label = "Daily TPV Scale",
                metric1Value = String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue),
                metric2Label = "Switch Uptime",
                metric2Value = String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct),
                metric3Label = "Fraud Rate",
                metric3Value = String.format(Locale.US, "%.2f%%", ops.defectOrReturnPct),
                metric4Label = "Regulatory Capital",
                metric4Value = BusinessEngine.formatINR(ops.reserveOrComplianceBuffer),
                primaryActionLabel = "Add Regulatory Capital",
                primaryActionCost = 45_000L,
                secondaryActionLabel = "Upgrade Anti-Fraud AI",
                secondaryActionCost = 28_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "solar_energy" -> IndustryTelemetryView(
                moduleTitle = "Solar EPC — Installations, Grid Warranties & O&M",
                metric1Label = "Installed Capacity",
                metric1Value = String.format(Locale.US, "%.1f MW", ops.scaleMetricValue),
                metric2Label = "Active EPC Sites",
                metric2Value = "${ops.activeContractsOrNodes} Plants",
                metric3Label = "Grid Efficiency",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                metric4Label = "Warranty Reserve",
                metric4Value = BusinessEngine.formatINR(ops.reserveOrComplianceBuffer),
                primaryActionLabel = "Commission New Solar MW",
                primaryActionCost = 75_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Fund Warranty & O&M Check",
                secondaryActionCost = 32_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "ev_manufacturing" -> IndustryTelemetryView(
                moduleTitle = "EV Factory — Batteries, Assembly Lines & Dealerships",
                metric1Label = "Line Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Dealer Showrooms",
                metric2Value = "${ops.activeContractsOrNodes} Dealers",
                metric3Label = "Battery Defect Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Machinery Tier",
                metric4Value = "Line Lvl ${ops.machineryOrInfraLevel}",
                primaryActionLabel = "Install Robotic Battery Line",
                primaryActionCost = 140_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Expand EV Dealership Network",
                secondaryActionCost = 85_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "cloud_ai_datacenter" -> IndustryTelemetryView(
                moduleTitle = "AI Data Center — GPU Servers, Power, Cooling & Uptime",
                metric1Label = "Active GPU Racks",
                metric1Value = "${ops.activeContractsOrNodes} Clusters",
                metric2Label = "Compute Load",
                metric2Value = "${ops.utilizationPct}%",
                metric3Label = "Tier-4 Uptime",
                metric3Value = String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct),
                metric4Label = "AI Inference TFLOPS",
                metric4Value = String.format(Locale.US, "%.0f PF", ops.scaleMetricValue),
                primaryActionLabel = "Deploy Liquid-Cooled GPU Rack",
                primaryActionCost = 280_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Upgrade Cooling & Power PUE",
                secondaryActionCost = 120_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            else -> IndustryTelemetryView(
                moduleTitle = "Operations Telemetry (${biz.id})",
                metric1Label = "Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Units",
                metric2Value = "${ops.activeContractsOrNodes}",
                metric3Label = "Defect Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "SLA Uptime",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Expand Capacity",
                primaryActionCost = 10_000L,
                secondaryActionLabel = "Improve Quality",
                secondaryActionCost = 5_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
        }
    }


    /**
     * Genuinely distinct sector-native weekly economic mechanics for all 8 industries:
     * Each sector computes real industry-specific revenue & cost drivers rather than sharing one formula.
     */
    fun computeIndustryWeeklyEconomics(
        biz: OwnedBusiness,
        state: GameState,
        baseWeeklySales: Long
    ): IndustryWeeklyEconomics {
        val ops = ensureDefaults(biz.id, biz.industryOps)
        val staffCount = max(1, BusinessEngine.getStaffSummary(state).count + biz.branches)
        return when (biz.id) {
            "agency_growth" -> {
                // Billable employee hours * hourly billing rate + recurring retainer contracts - scope rework cost
                val billableHours = (staffCount * 36 * (ops.utilizationPct / 100.0)).roundToLong()
                val hourlyBillingRate = 120L + (biz.level * 25L)
                val billableRev = billableHours * hourlyBillingRate
                val retainerRev = ops.activeContractsOrNodes.toLong() * 1_650L * biz.level
                val reworkCost = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.65).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = billableRev + retainerRev,
                    sectorDirectCostAddon = reworkCost,
                    sectorOpexAddon = 0L,
                    breakdownNote = "Agency: ${billableHours} billable hrs @ ₹${hourlyBillingRate}/hr (${ops.utilizationPct}% util) • ${ops.activeContractsOrNodes} retainers"
                )
            }
            "d2c_commerce" -> {
                // Product returns/refunds (RTO) + marketplace commission & CAC
                val rtoRefundLoss = (baseWeeklySales * (ops.defectOrReturnPct / 100.0)).roundToLong()
                val marketplaceAndCac = (baseWeeklySales * 0.045).roundToLong()
                val hubFulfillBoost = ops.activeContractsOrNodes.toLong() * 1_800L
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = hubFulfillBoost,
                    sectorDirectCostAddon = rtoRefundLoss,
                    sectorOpexAddon = marketplaceAndCac,
                    breakdownNote = "E-Com: RTO Returns ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)} • ${ops.activeContractsOrNodes} fulfillment hubs"
                )
            }
            "wealth_advisory" -> {
                // Assets Under Management (AUM in Cr) * annual advisory fee (110 bps / 52 wks) - SEBI compliance cost
                val aumInRupees = ops.scaleMetricValue * 10_000_000.0
                val weeklyAumFee = ((aumInRupees * 0.011) / 52.0).roundToLong()
                val complianceCost = max(800L, (weeklyAumFee * 0.06).roundToLong())
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = weeklyAumFee,
                    sectorDirectCostAddon = 0L,
                    sectorOpexAddon = complianceCost,
                    breakdownNote = "Wealth: AUM ${String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue)} @ 110 bps • ${ops.activeContractsOrNodes} HNI mandates"
                )
            }
            "logistics_tech" -> {
                // Active truck fleet delivery contracts - diesel fuel consumption & vehicle breakdown repairs
                val fleetRev = (ops.activeContractsOrNodes.toDouble() * 1_450.0 * (ops.utilizationPct / 75.0)).roundToLong().coerceAtLeast(1_450L)
                val fuelBurn = (ops.activeContractsOrNodes.toLong() * 420L * state.macroEconomy.fuelCostIndex).roundToLong()
                val breakdownRepair = (ops.activeContractsOrNodes.toLong() * 180L * (ops.defectOrReturnPct / 3.0)).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = fleetRev,
                    sectorDirectCostAddon = fuelBurn,
                    sectorOpexAddon = breakdownRepair,
                    breakdownNote = "Logistics: ${ops.activeContractsOrNodes} trucks (${ops.utilizationPct}% load) • Fuel ${String.format(Locale.US, "%.0f%%", state.macroEconomy.fuelCostIndex * 100)}"
                )
            }
            "fintech_payments" -> {
                // Weekly Payment Volume (TPV) * net take-rate (14 bps) - fraud chargebacks
                val weeklyTpvRupees = ops.scaleMetricValue * 10_000_000.0 * 0.35
                val takeRateRev = (weeklyTpvRupees * 0.0014).roundToLong()
                val fraudChargebacks = (takeRateRev * (ops.defectOrReturnPct / 10.0)).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = takeRateRev,
                    sectorDirectCostAddon = fraudChargebacks,
                    sectorOpexAddon = 1_500L,
                    breakdownNote = "FinTech: TPV ${String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue)} • Uptime ${String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct)} • Fraud ${String.format(Locale.US, "%.2f%%", ops.defectOrReturnPct)}"
                )
            }
            "solar_energy" -> {
                // Installed MW grid PPA power generation + EPC milestones - O&M maintenance
                val gridPowerRev = (ops.scaleMetricValue * 3_400.0 * (ops.uptimeOrSlaPct / 100.0)).roundToLong()
                val omCost = (ops.scaleMetricValue * 520.0).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = gridPowerRev,
                    sectorDirectCostAddon = 0L,
                    sectorOpexAddon = omCost,
                    breakdownNote = "Solar: ${String.format(Locale.US, "%.1f MW", ops.scaleMetricValue)} Grid PPA • ${ops.activeContractsOrNodes} EPC sites"
                )
            }
            "ev_manufacturing" -> {
                // Robotic factory line output + dealer network - battery procurement & warranty claims
                val dealerRev = ops.activeContractsOrNodes.toLong() * 6_200L * ops.machineryOrInfraLevel
                val warrantyClaims = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.55).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = dealerRev,
                    sectorDirectCostAddon = warrantyClaims,
                    sectorOpexAddon = ops.machineryOrInfraLevel * 2_200L,
                    breakdownNote = "EV Plant: Line Lvl ${ops.machineryOrInfraLevel} • ${ops.activeContractsOrNodes} dealers • Warranty/Defect ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)}"
                )
            }
            "cloud_ai_datacenter" -> {
                // AI Data Center: GPU rack enterprise leases - high-voltage power PPA & cooling PUE - SLA outage rebates
                val gpuClusterRev = ops.activeContractsOrNodes.toLong() * 9_500L * (ops.utilizationPct / 80.0).coerceIn(0.6, 1.3).let { it }
                val gpuRevLong = gpuClusterRev.roundToLong()
                val coolingPowerPpa = (ops.activeContractsOrNodes.toLong() * 1_650L * state.macroEconomy.fuelCostIndex).roundToLong()
                val slaOutagePenalty = if (ops.uptimeOrSlaPct < 99.5) (gpuRevLong * 0.08).roundToLong() else 0L
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = gpuRevLong,
                    sectorDirectCostAddon = coolingPowerPpa,
                    sectorOpexAddon = slaOutagePenalty,
                    breakdownNote = "AI Cloud: ${ops.activeContractsOrNodes} GPU racks • ${String.format(Locale.US, "%.0f PF", ops.scaleMetricValue)} • SLA ${String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct)}"
                )
            }
            else -> IndustryWeeklyEconomics(
                sectorRevenueAddon = 0L,
                sectorDirectCostAddon = 0L,
                sectorOpexAddon = 0L,
                breakdownNote = "Standard Operations (${biz.id})"
            )
        }
    }

    fun getIndustryDemandMultiplier(biz: OwnedBusiness, state: GameState): Double {
        val ops = ensureDefaults(biz.id, biz.industryOps)
        val slaBoost = ((ops.uptimeOrSlaPct - 95.0) * 0.025).coerceIn(-0.15, 0.16)
        val infraBoost = ((ops.machineryOrInfraLevel - 1) * 0.06).coerceAtMost(0.45)
        val defectDrag = (ops.defectOrReturnPct * 0.012).coerceIn(0.0, 0.22)
        val sectorBonus = when (biz.id) {
            "agency_growth" -> (ops.activeContractsOrNodes * 0.018).coerceAtMost(0.25)
            "wealth_advisory" -> (ops.scaleMetricValue * 0.006).coerceAtMost(0.25)
            "ev_manufacturing" -> (ops.activeContractsOrNodes * 0.014).coerceAtMost(0.28)
            "cloud_ai_datacenter" -> if (ops.uptimeOrSlaPct >= 99.9) 0.14 else 0.0
            else -> (ops.activeContractsOrNodes * 0.008).coerceAtMost(0.20)
        }
        val macroIndustryEffect = EconomyEngine.getIndustrySpecificMacroDemandFactor(biz.id, state.macroEconomy)
        return ((1.0 + slaBoost + infraBoost + sectorBonus - defectDrag) * macroIndustryEffect).coerceIn(0.68, 1.85)
    }

    fun getIndustryCostMultiplier(biz: OwnedBusiness, state: GameState): Double {
        val ops = ensureDefaults(biz.id, biz.industryOps)
        val defectWaste = (ops.defectOrReturnPct * 0.015).coerceIn(0.0, 0.20)
        val efficiencyCut = ((ops.machineryOrInfraLevel - 1) * 0.025).coerceAtMost(0.18)
        val coolingOrFuelFactor = when (biz.id) {
            "logistics_tech" -> (state.macroEconomy.fuelCostIndex - 1.0) * 0.35
            "cloud_ai_datacenter" -> (state.macroEconomy.fuelCostIndex - 1.0) * 0.22
            "ev_manufacturing" -> (state.macroEconomy.commodityPriceIndex - 1.0) * 0.30
            "solar_energy" -> (state.macroEconomy.commodityPriceIndex - 1.0) * 0.20
            else -> 0.0
        }
        return (1.0 + defectWaste + coolingOrFuelFactor - efficiencyCut).coerceIn(0.76, 1.45)
    }

    fun stepWeeklyOpsDrift(biz: OwnedBusiness, state: GameState): IndustryOpsState {
        val ops = ensureDefaults(biz.id, biz.industryOps)
        val hasCto = "exec_cto" in state.hiredExecutiveIds
        val hasBranchMgr = "exec_branch_mgr" in state.hiredExecutiveIds
        val defectDrift = if (hasCto || hasBranchMgr) -0.15 else 0.12
        val nextDefect = (ops.defectOrReturnPct + defectDrift).coerceIn(0.15, 14.0)
        val nextUptime = (ops.uptimeOrSlaPct + (if (biz.shopCondition >= 80) 0.08 else -0.25)).coerceIn(86.0, 99.98)
        val nextScale = if (biz.id == "wealth_advisory" || biz.id == "fintech_payments") {
            (ops.scaleMetricValue * 1.012).coerceAtMost(9_999.0)
        } else {
            ops.scaleMetricValue
        }
        return ops.copy(
            defectOrReturnPct = nextDefect,
            uptimeOrSlaPct = nextUptime,
            scaleMetricValue = nextScale
        )
    }

    fun performIndustryAction(state: GameState, isPrimary: Boolean): DomainActionResult {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId }
            ?: return DomainActionResult(state, "No company selected.", changed = false, recordCashDelta = false)
        val view = getTelemetryView(biz, state)
        val cost = if (isPrimary) view.primaryActionCost else view.secondaryActionCost
        val label = if (isPrimary) view.primaryActionLabel else view.secondaryActionLabel

        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash for $label.", changed = false, recordCashDelta = false)
        }

        val curOps = ensureDefaults(biz.id, biz.industryOps)
        val nextOps = if (isPrimary) {
            curOps.copy(
                machineryOrInfraLevel = min(10, curOps.machineryOrInfraLevel + 1),
                activeContractsOrNodes = curOps.activeContractsOrNodes + (if (biz.id == "fintech_payments") 25 else 2),
                utilizationPct = min(96, curOps.utilizationPct + 4),
                scaleMetricValue = curOps.scaleMetricValue * 1.18 + 1.5,
                reserveOrComplianceBuffer = if (biz.id == "fintech_payments" || biz.id == "solar_energy") curOps.reserveOrComplianceBuffer + cost else curOps.reserveOrComplianceBuffer
            )
        } else {
            curOps.copy(
                defectOrReturnPct = max(0.15, curOps.defectOrReturnPct - 1.5),
                uptimeOrSlaPct = min(99.98, curOps.uptimeOrSlaPct + 1.1),
                reserveOrComplianceBuffer = if (biz.id == "wealth_advisory" || biz.id == "solar_energy") curOps.reserveOrComplianceBuffer + (cost / 2L) else curOps.reserveOrComplianceBuffer
            )
        }

        val nextCash = state.cash - cost
        val updatedBiz = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(industryOps = nextOps, rating = (it.rating + 0.05).coerceIn(2.5, 5.0)) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "INDUSTRY OPS",
            "$label (${BusinessEngine.getTemplate(biz.id).name})",
            if (isPrimary) "Expanded sector infra & scale (Lvl ${nextOps.machineryOrInfraLevel})" else "Improved SLA & cut defects/returns",
            -cost, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Sector Ops: Completed '$label' for ${BusinessEngine.getTemplate(biz.id).name} (${BusinessEngine.formatINR(cost)}).")
        ) + state.logs

        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedBusinesses = updatedBiz,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Completed: $label!"
        )
    }
}
