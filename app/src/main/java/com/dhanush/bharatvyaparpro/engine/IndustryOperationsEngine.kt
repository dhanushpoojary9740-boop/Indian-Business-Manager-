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
            "chai_tiffin_cafe" -> IndustryOpsState(utilizationPct = 78, activeContractsOrNodes = 2, defectOrReturnPct = 3.5, scaleMetricValue = 1.2, uptimeOrSlaPct = 96.0)
            "agency_growth" -> IndustryOpsState(utilizationPct = 76, activeContractsOrNodes = 5, defectOrReturnPct = 2.0, scaleMetricValue = 1.4, uptimeOrSlaPct = 96.5)
            "d2c_commerce" -> IndustryOpsState(utilizationPct = 72, activeContractsOrNodes = 2, defectOrReturnPct = 6.5, scaleMetricValue = 2.2, uptimeOrSlaPct = 95.0)
            "spice_cloud_kitchen" -> IndustryOpsState(utilizationPct = 75, activeContractsOrNodes = 3, defectOrReturnPct = 4.2, scaleMetricValue = 1.8, uptimeOrSlaPct = 95.5)
            "wealth_advisory" -> IndustryOpsState(utilizationPct = 80, activeContractsOrNodes = 18, defectOrReturnPct = 0.8, scaleMetricValue = 12.5, uptimeOrSlaPct = 99.1)
            "logistics_tech" -> IndustryOpsState(utilizationPct = 74, activeContractsOrNodes = 14, defectOrReturnPct = 3.4, scaleMetricValue = 4.8, uptimeOrSlaPct = 94.5)
            "coaching_academy" -> IndustryOpsState(utilizationPct = 76, activeContractsOrNodes = 6, defectOrReturnPct = 2.2, scaleMetricValue = 180.0, uptimeOrSlaPct = 97.2)
            "supermarket_mart" -> IndustryOpsState(utilizationPct = 80, activeContractsOrNodes = 4, defectOrReturnPct = 3.0, scaleMetricValue = 1.6, uptimeOrSlaPct = 97.0)
            "pharmacy_store" -> IndustryOpsState(utilizationPct = 82, activeContractsOrNodes = 85, defectOrReturnPct = 1.8, scaleMetricValue = 2.4, uptimeOrSlaPct = 98.5)
            "fintech_payments" -> IndustryOpsState(utilizationPct = 82, activeContractsOrNodes = 120, defectOrReturnPct = 0.45, scaleMetricValue = 38.0, uptimeOrSlaPct = 99.85, reserveOrComplianceBuffer = 25_000L)
            "fitness_gym" -> IndustryOpsState(utilizationPct = 72, activeContractsOrNodes = 190, defectOrReturnPct = 2.5, scaleMetricValue = 2.0, uptimeOrSlaPct = 96.8)
            "solar_energy" -> IndustryOpsState(utilizationPct = 78, activeContractsOrNodes = 6, defectOrReturnPct = 1.8, scaleMetricValue = 14.5, uptimeOrSlaPct = 97.4, reserveOrComplianceBuffer = 40_000L)
            "ev_manufacturing" -> IndustryOpsState(utilizationPct = 70, activeContractsOrNodes = 8, defectOrReturnPct = 4.2, scaleMetricValue = 2.6, uptimeOrSlaPct = 93.8)
            "boutique_hotel" -> IndustryOpsState(utilizationPct = 71, activeContractsOrNodes = 24, defectOrReturnPct = 2.0, scaleMetricValue = 3.8, uptimeOrSlaPct = 97.2)
            "cloud_ai_datacenter" -> IndustryOpsState(utilizationPct = 84, activeContractsOrNodes = 24, defectOrReturnPct = 0.3, scaleMetricValue = 420.0, uptimeOrSlaPct = 99.94)
            "hospital_diagnostics" -> IndustryOpsState(utilizationPct = 79, activeContractsOrNodes = 35, defectOrReturnPct = 0.9, scaleMetricValue = 12.0, uptimeOrSlaPct = 99.2, reserveOrComplianceBuffer = 80_000L)
            "it_software_services" -> IndustryOpsState(utilizationPct = 78, activeContractsOrNodes = 5, defectOrReturnPct = 1.8, scaleMetricValue = 2.5, uptimeOrSlaPct = 97.5)
            "building_reconstruction" -> IndustryOpsState(utilizationPct = 76, activeContractsOrNodes = 4, defectOrReturnPct = 2.5, scaleMetricValue = 3.2, uptimeOrSlaPct = 96.2)
            "saas_tech_startup" -> IndustryOpsState(utilizationPct = 82, activeContractsOrNodes = 85, defectOrReturnPct = 1.2, scaleMetricValue = 18.0, uptimeOrSlaPct = 99.4)
            "auto_dealership_service" -> IndustryOpsState(utilizationPct = 76, activeContractsOrNodes = 10, defectOrReturnPct = 2.2, scaleMetricValue = 4.5, uptimeOrSlaPct = 96.5)
            "gold_jewellery" -> IndustryOpsState(utilizationPct = 78, activeContractsOrNodes = 8, defectOrReturnPct = 0.5, scaleMetricValue = 14.0, uptimeOrSlaPct = 98.8, reserveOrComplianceBuffer = 60_000L)
            "bike_manufacturing" -> IndustryOpsState(utilizationPct = 75, activeContractsOrNodes = 14, defectOrReturnPct = 3.2, scaleMetricValue = 5.5, uptimeOrSlaPct = 95.8)
            "infra_construction" -> IndustryOpsState(utilizationPct = 77, activeContractsOrNodes = 7, defectOrReturnPct = 2.8, scaleMetricValue = 12.0, uptimeOrSlaPct = 96.5, reserveOrComplianceBuffer = 120_000L)
            "cinema_media" -> IndustryOpsState(utilizationPct = 74, activeContractsOrNodes = 8, defectOrReturnPct = 1.5, scaleMetricValue = 6.5, uptimeOrSlaPct = 97.5)
            "electronics_semicon" -> IndustryOpsState(utilizationPct = 80, activeContractsOrNodes = 16, defectOrReturnPct = 2.0, scaleMetricValue = 22.0, uptimeOrSlaPct = 98.2)
            "car_manufacturing" -> IndustryOpsState(utilizationPct = 76, activeContractsOrNodes = 24, defectOrReturnPct = 2.6, scaleMetricValue = 18.0, uptimeOrSlaPct = 96.8)
            else -> IndustryOpsState()
        }
    }

    fun getTelemetryView(biz: OwnedBusiness, state: GameState): IndustryTelemetryView {
        val ops = ensureDefaults(biz.id, biz.industryOps)
        val demandMult = getIndustryDemandMultiplier(biz, state)
        val costMult = getIndustryCostMultiplier(biz, state)
        return when (biz.id) {
            "chai_tiffin_cafe" -> IndustryTelemetryView(
                moduleTitle = "Chai & Darshini Ops — Counters & Freshness",
                metric1Label = "Peak Rush Load",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Serving Counters",
                metric2Value = "${ops.activeContractsOrNodes} Counters",
                metric3Label = "Daily Food Waste",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Service Speed",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Filter Coffee & Dosa Counter",
                primaryActionCost = 12_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Cut Batter & Milk Waste",
                secondaryActionCost = 5_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "agency_growth" -> IndustryTelemetryView(
                moduleTitle = "Digital Agency Ops — Retainers & Team Load",
                metric1Label = "Team Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Monthly Retainers",
                metric2Value = "${ops.activeContractsOrNodes} Clients",
                metric3Label = "Rework Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "On-Time Delivery",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Pitch Annual Retainers",
                primaryActionCost = 8_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Improve Sprint Workflow",
                secondaryActionCost = 4_500L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "d2c_commerce" -> IndustryTelemetryView(
                moduleTitle = "D2C Brand Ops — Shipping & COD Returns",
                metric1Label = "Warehouse Fill",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Dispatch Hubs",
                metric2Value = "${ops.activeContractsOrNodes} Hubs",
                metric3Label = "COD Return (RTO)",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "On-Time Shipping",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Dark-Store Dispatch Hub",
                primaryActionCost = 18_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Cut COD Returns (-1.5%)",
                secondaryActionCost = 8_500L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "spice_cloud_kitchen" -> IndustryTelemetryView(
                moduleTitle = "Cloud Kitchen Ops — Burners & Direct Orders",
                metric1Label = "Kitchen Load",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Virtual Brands",
                metric2Value = "${ops.activeContractsOrNodes} Menus",
                metric3Label = "Spill / Cancel Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "25-Min Prep SLA",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Launch Extra Virtual Menu Brand",
                primaryActionCost = 22_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Upgrade Packaging & Direct QR",
                secondaryActionCost = 9_500L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "wealth_advisory" -> IndustryTelemetryView(
                moduleTitle = "Wealth Desk — Client AUM & Compliance",
                metric1Label = "Client AUM",
                metric1Value = String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue),
                metric2Label = "HNI Families",
                metric2Value = "${ops.activeContractsOrNodes} Families",
                metric3Label = "SEBI Clean Score",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                metric4Label = "Compliance Reserve",
                metric4Value = BusinessEngine.formatINR(ops.reserveOrComplianceBuffer),
                primaryActionLabel = "Onboard HNI Family AUM",
                primaryActionCost = 20_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Upgrade SEBI Risk Audit",
                secondaryActionCost = 10_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "logistics_tech" -> IndustryTelemetryView(
                moduleTitle = "Logistics Ops — Fleet Trucks, Routes & Fuel",
                metric1Label = "Fleet Load",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Trucks",
                metric2Value = "${ops.activeContractsOrNodes} Vehicles",
                metric3Label = "Damage / Delay",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "On-Time Delivery",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Tempo Fleet & Drivers",
                primaryActionCost = 28_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "GPS Fuel & Route Tuning",
                secondaryActionCost = 12_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "coaching_academy" -> IndustryTelemetryView(
                moduleTitle = "Coaching Institute — Batches & Exam Results",
                metric1Label = "Classroom Fill",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Batches",
                metric2Value = "${ops.activeContractsOrNodes} Batches",
                metric3Label = "Student Dropout",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Enrolled Students",
                metric4Value = "${ops.scaleMetricValue.toInt()} Students",
                primaryActionLabel = "Open Smart Classroom & Batch",
                primaryActionCost = 35_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Add Online Mock-Test App",
                secondaryActionCost = 15_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "supermarket_mart" -> IndustryTelemetryView(
                moduleTitle = "Mini-Supermarket — Aisles, Freezers & Delivery",
                metric1Label = "Shelf Turnover",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Billing Counters",
                metric2Value = "${ops.activeContractsOrNodes} Lanes",
                metric3Label = "Expired / Spoiled",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "30-Min Delivery",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Dairy Freezer & Private Label",
                primaryActionCost = 42_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Install Barcode Expiry Alerts",
                secondaryActionCost = 18_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "pharmacy_store" -> IndustryTelemetryView(
                moduleTitle = "Pharmacy Ops — Monthly Refills & Cold Chain",
                metric1Label = "Stock Availability",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Chronic Refill Base",
                metric2Value = "${ops.activeContractsOrNodes} Patients",
                metric3Label = "Expiry Write-Off",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Cold-Chain Safety",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Grow Chronic Refill Subscriptions",
                primaryActionCost = 38_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "FEFO Expiry & Cold-Chain Check",
                secondaryActionCost = 16_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "fintech_payments" -> IndustryTelemetryView(
                moduleTitle = "FinTech Switch — Volume, Fraud & RBI Capital",
                metric1Label = "Daily TPV Scale",
                metric1Value = String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue),
                metric2Label = "Switch Uptime",
                metric2Value = String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct),
                metric3Label = "Fraud Rate",
                metric3Value = String.format(Locale.US, "%.2f%%", ops.defectOrReturnPct),
                metric4Label = "RBI Reserve",
                metric4Value = BusinessEngine.formatINR(ops.reserveOrComplianceBuffer),
                primaryActionLabel = "Add RBI Regulatory Capital",
                primaryActionCost = 55_000L,
                secondaryActionLabel = "Upgrade Anti-Fraud AI",
                secondaryActionCost = 30_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "fitness_gym" -> IndustryTelemetryView(
                moduleTitle = "Fitness Studio — Members, Trainers & Machines",
                metric1Label = "Floor Occupancy",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Members",
                metric2Value = "${ops.activeContractsOrNodes} Members",
                metric3Label = "Monthly Churn",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Equipment Uptime",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Commercial Cardio & Squat Zone",
                primaryActionCost = 95_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Launch Personal Training Program",
                secondaryActionCost = 35_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "solar_energy" -> IndustryTelemetryView(
                moduleTitle = "Solar EPC — Installed MW & Grid Warranties",
                metric1Label = "Installed Capacity",
                metric1Value = String.format(Locale.US, "%.1f MW", ops.scaleMetricValue),
                metric2Label = "Active Solar Sites",
                metric2Value = "${ops.activeContractsOrNodes} Plants",
                metric3Label = "Grid Efficiency",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                metric4Label = "Warranty Reserve",
                metric4Value = BusinessEngine.formatINR(ops.reserveOrComplianceBuffer),
                primaryActionLabel = "Commission New Solar MW",
                primaryActionCost = 85_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Fund O&M Warranty Check",
                secondaryActionCost = 35_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "ev_manufacturing" -> IndustryTelemetryView(
                moduleTitle = "EV Plant — Batteries, Assembly & Dealers",
                metric1Label = "Line Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Dealer Showrooms",
                metric2Value = "${ops.activeContractsOrNodes} Dealers",
                metric3Label = "Battery Defect",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Machinery Tier",
                metric4Value = "Line Lvl ${ops.machineryOrInfraLevel}",
                primaryActionLabel = "Install Robotic Battery Line",
                primaryActionCost = 140_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Expand EV Dealer Network",
                secondaryActionCost = 85_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "boutique_hotel" -> IndustryTelemetryView(
                moduleTitle = "Resort & Hotel Ops — Rooms, Weddings & Reviews",
                metric1Label = "Room Occupancy",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Rooms",
                metric2Value = "${ops.activeContractsOrNodes} Rooms",
                metric3Label = "OTA Cancellation",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Guest Satisfaction",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Sea-View Suite Wing & Pool",
                primaryActionCost = 220_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Upgrade Dining & Direct Booking",
                secondaryActionCost = 90_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "cloud_ai_datacenter" -> IndustryTelemetryView(
                moduleTitle = "AI Data Center — GPU Servers, Power & Uptime",
                metric1Label = "Active GPU Racks",
                metric1Value = "${ops.activeContractsOrNodes} Clusters",
                metric2Label = "Compute Load",
                metric2Value = "${ops.utilizationPct}%",
                metric3Label = "Tier-4 Uptime",
                metric3Value = String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct),
                metric4Label = "AI Compute",
                metric4Value = String.format(Locale.US, "%.0f PF", ops.scaleMetricValue),
                primaryActionLabel = "Deploy Liquid-Cooled GPU Rack",
                primaryActionCost = 280_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Upgrade Cooling & Power PUE",
                secondaryActionCost = 120_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "hospital_diagnostics" -> IndustryTelemetryView(
                moduleTitle = "Hospital Ops — Beds, MRI/CT Labs & NABH Care",
                metric1Label = "Bed Occupancy",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Hospital Beds",
                metric2Value = "${ops.activeContractsOrNodes} Beds",
                metric3Label = "Claim Rejection",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "NABH Clinical Care",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add ICU Beds & 3-Tesla MRI Lab",
                primaryActionCost = 420_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Upgrade Cashless TPA & NABH Desk",
                secondaryActionCost = 160_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "it_software_services" -> IndustryTelemetryView(
                moduleTitle = "IT Company Ops — Billable Engineers & Export Projects",
                metric1Label = "Engineer Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active IT Accounts",
                metric2Value = "${ops.activeContractsOrNodes} Clients",
                metric3Label = "Bug / Rework Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Delivery SLA",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Offshore Dev Pod & AI Tools",
                primaryActionCost = 18_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Automated QA & DevOps Pipeline",
                secondaryActionCost = 8_500L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "building_reconstruction" -> IndustryTelemetryView(
                moduleTitle = "Reconstruction Ops — Sites, Crews & Turnkey Quality",
                metric1Label = "Crew Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Active Sites",
                metric2Value = "${ops.activeContractsOrNodes} Projects",
                metric3Label = "Material Wastage",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "On-Time Handover",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Civil Crew & Modern Tools",
                primaryActionCost = 28_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "3D Interior & Wastage Control",
                secondaryActionCost = 12_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "saas_tech_startup" -> IndustryTelemetryView(
                moduleTitle = "SaaS Tech Ops — Paid Subscribers, Churn & Uptime",
                metric1Label = "Cloud Efficiency",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Paid Org Accounts",
                metric2Value = "${ops.activeContractsOrNodes} Orgs",
                metric3Label = "Monthly Churn",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Cloud Uptime",
                metric4Value = String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Ship AI Feature & Growth Engine",
                primaryActionCost = 45_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Cut Churn & Speed Up Servers",
                secondaryActionCost = 18_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "auto_dealership_service" -> IndustryTelemetryView(
                moduleTitle = "Car & Bike Showroom — Service Bays & Delivery",
                metric1Label = "Workshop Load",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Service Bays",
                metric2Value = "${ops.activeContractsOrNodes} Bays",
                metric3Label = "Repeat Repair Rate",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Same-Day Service",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add Hydraulic Lifts & Used Car Lot",
                primaryActionCost = 85_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "OBD Diagnostics & Express Wash",
                secondaryActionCost = 32_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "gold_jewellery" -> IndustryTelemetryView(
                moduleTitle = "Jewellery Showroom — Bridal Counters & BIS Vault",
                metric1Label = "Showroom Traffic",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Bridal Counters",
                metric2Value = "${ops.activeContractsOrNodes} Desks",
                metric3Label = "Making Loss",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "BIS Purity Trust",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Expand Diamond & Bridal Lounge",
                primaryActionCost = 160_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Laser Karat Meter & Vault Upgrade",
                secondaryActionCost = 55_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "bike_manufacturing" -> IndustryTelemetryView(
                moduleTitle = "Motorcycle Plant — Assembly Lines, Models & Dealers",
                metric1Label = "Plant Load",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Dealer Network",
                metric2Value = "${ops.activeContractsOrNodes} Dealers",
                metric3Label = "Warranty Defect",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Line Quality",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Launch New 350cc Engine Line",
                primaryActionCost = 220_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Robotic Weld QC & Dealer Support",
                secondaryActionCost = 95_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "infra_construction" -> IndustryTelemetryView(
                moduleTitle = "Construction & Infra — Active Towers, Cranes & RERA",
                metric1Label = "Equipment Load",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Mega Sites",
                metric2Value = "${ops.activeContractsOrNodes} Projects",
                metric3Label = "Site Delay / Waste",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "RERA On-Time Score",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Buy Tower Cranes & RMC Batch Plant",
                primaryActionCost = 340_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Precast Tech & Zero-Delay Audit",
                secondaryActionCost = 140_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "cinema_media" -> IndustryTelemetryView(
                moduleTitle = "Multiplex Ops — Screens, Occupancy & Gourmet F&B",
                metric1Label = "Seat Occupancy",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Luxury Screens",
                metric2Value = "${ops.activeContractsOrNodes} Screens",
                metric3Label = "F&B Wastage",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Dolby 4K Rating",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add IMAX / Dolby Recliner Screen",
                primaryActionCost = 380_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "Upgrade Gourmet F&B & Ad Slots",
                secondaryActionCost = 145_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "electronics_semicon" -> IndustryTelemetryView(
                moduleTitle = "Electronics & Semicon — Cleanroom Yield & SMT Lines",
                metric1Label = "Fab Utilization",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "SMT / Chip Lines",
                metric2Value = "${ops.activeContractsOrNodes} Lines",
                metric3Label = "Scrap / Defect",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "Cleanroom Yield",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Add High-Speed SMT & OSAT Line",
                primaryActionCost = 480_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "AI Optical Yield Inspection",
                secondaryActionCost = 190_000L,
                demandMultiplier = demandMult,
                costMultiplier = costMult
            )
            "car_manufacturing" -> IndustryTelemetryView(
                moduleTitle = "Car & SUV Plant — Robotic Assembly, Models & Exports",
                metric1Label = "Factory Load",
                metric1Value = "${ops.utilizationPct}%",
                metric2Label = "Showroom Partners",
                metric2Value = "${ops.activeContractsOrNodes} Dealers",
                metric3Label = "Recall / Defect",
                metric3Value = String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct),
                metric4Label = "NCAP Quality Score",
                metric4Value = String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct),
                primaryActionLabel = "Commission SUV Robotic Paint & Press",
                primaryActionCost = 650_000L * ops.machineryOrInfraLevel,
                secondaryActionLabel = "5-Star Safety & Zero-Defect QC",
                secondaryActionCost = 260_000L,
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
                metric4Label = "Service Score",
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
     * 16 genuinely distinct sector-native weekly economic mechanics grounded in real Indian business models.
     */
    fun computeIndustryWeeklyEconomics(
        biz: OwnedBusiness,
        state: GameState,
        baseWeeklySales: Long
    ): IndustryWeeklyEconomics {
        val ops = ensureDefaults(biz.id, biz.industryOps)
        val staffCount = max(1, BusinessEngine.getStaffSummary(state).count + biz.branches)
        return when (biz.id) {
            "chai_tiffin_cafe" -> {
                val rushAddon = ops.activeContractsOrNodes.toLong() * 1_100L * (ops.utilizationPct / 75.0).roundToLong().coerceAtLeast(1L)
                val wastage = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.50).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = rushAddon,
                    sectorDirectCostAddon = wastage,
                    sectorOpexAddon = 400L,
                    breakdownNote = "Chai Cafe: ${ops.activeContractsOrNodes} counters (${ops.utilizationPct}% rush) • Waste ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)}"
                )
            }
            "agency_growth" -> {
                val billableHours = (staffCount * 32 * (ops.utilizationPct / 100.0)).roundToLong()
                val hourlyBillingRate = 95L + (biz.level * 20L)
                val billableRev = billableHours * hourlyBillingRate
                val retainerRev = ops.activeContractsOrNodes.toLong() * 1_150L * biz.level
                val reworkCost = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.60).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = billableRev + retainerRev,
                    sectorDirectCostAddon = reworkCost,
                    sectorOpexAddon = 0L,
                    breakdownNote = "Agency: $billableHours billable hrs @ ₹$hourlyBillingRate/hr • ${ops.activeContractsOrNodes} retainers"
                )
            }
            "d2c_commerce" -> {
                val rtoRefundLoss = (baseWeeklySales * (ops.defectOrReturnPct / 100.0)).roundToLong()
                val marketplaceAndCac = (baseWeeklySales * 0.045).roundToLong()
                val hubFulfillBoost = ops.activeContractsOrNodes.toLong() * 1_650L
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = hubFulfillBoost,
                    sectorDirectCostAddon = rtoRefundLoss,
                    sectorOpexAddon = marketplaceAndCac,
                    breakdownNote = "D2C Brand: COD RTO ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)} • ${ops.activeContractsOrNodes} dispatch hubs"
                )
            }
            "spice_cloud_kitchen" -> {
                val multiBrandBoost = ops.activeContractsOrNodes.toLong() * 1_850L
                val packagingAndSpill = (baseWeeklySales * (0.04 + ops.defectOrReturnPct / 150.0)).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = multiBrandBoost,
                    sectorDirectCostAddon = packagingAndSpill,
                    sectorOpexAddon = 750L,
                    breakdownNote = "Cloud Kitchen: ${ops.activeContractsOrNodes} virtual menus • Packaging & Prep SLA ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "wealth_advisory" -> {
                val aumInRupees = ops.scaleMetricValue * 10_000_000.0
                val weeklyAumFee = ((aumInRupees * 0.010) / 52.0).roundToLong()
                val complianceCost = max(800L, (weeklyAumFee * 0.07).roundToLong())
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = weeklyAumFee,
                    sectorDirectCostAddon = 0L,
                    sectorOpexAddon = complianceCost,
                    breakdownNote = "Wealth: AUM ${String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue)} @ 100 bps • ${ops.activeContractsOrNodes} HNI families"
                )
            }
            "logistics_tech" -> {
                val fleetRev = (ops.activeContractsOrNodes.toDouble() * 1_350.0 * (ops.utilizationPct / 75.0)).roundToLong().coerceAtLeast(1_350L)
                val fuelBurn = (ops.activeContractsOrNodes.toLong() * 440L * state.macroEconomy.fuelCostIndex).roundToLong()
                val breakdownRepair = (ops.activeContractsOrNodes.toLong() * 180L * (ops.defectOrReturnPct / 3.0)).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = fleetRev,
                    sectorDirectCostAddon = fuelBurn,
                    sectorOpexAddon = breakdownRepair,
                    breakdownNote = "Logistics: ${ops.activeContractsOrNodes} trucks (${ops.utilizationPct}% load) • Fuel ${String.format(Locale.US, "%.0f%%", state.macroEconomy.fuelCostIndex * 100)}"
                )
            }
            "coaching_academy" -> {
                val batchTuitionRev = ops.activeContractsOrNodes.toLong() * 2_400L * biz.level
                val studyMaterialCost = (ops.scaleMetricValue * 14.0).roundToLong()
                val facultyHonorarium = ops.activeContractsOrNodes.toLong() * 650L
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = batchTuitionRev,
                    sectorDirectCostAddon = studyMaterialCost,
                    sectorOpexAddon = facultyHonorarium,
                    breakdownNote = "Coaching: ${ops.activeContractsOrNodes} batches • ${ops.scaleMetricValue.toInt()} enrolled students"
                )
            }
            "supermarket_mart" -> {
                val privateLabelBoost = ops.activeContractsOrNodes.toLong() * 1_900L
                val expiryShrinkage = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.55).roundToLong()
                val freezerPower = 1_100L * ops.machineryOrInfraLevel
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = privateLabelBoost,
                    sectorDirectCostAddon = expiryShrinkage,
                    sectorOpexAddon = freezerPower,
                    breakdownNote = "Supermarket: ${ops.activeContractsOrNodes} lanes • Shrinkage ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)}"
                )
            }
            "pharmacy_store" -> {
                // Chronic-care monthly refill patients generate steady weekly repeat revenue
                val chronicRefillRev = ops.activeContractsOrNodes.toLong() * 165L
                val expiredMedLoss = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.55).roundToLong()
                val coldChainUpkeep = 950L
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = chronicRefillRev,
                    sectorDirectCostAddon = expiredMedLoss,
                    sectorOpexAddon = coldChainUpkeep,
                    breakdownNote = "Pharmacy: ${ops.activeContractsOrNodes} chronic refill patients • Expiry loss ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)}"
                )
            }
            "fintech_payments" -> {
                val weeklyTpvRupees = ops.scaleMetricValue * 10_000_000.0 * 0.35
                val takeRateRev = (weeklyTpvRupees * 0.0014).roundToLong()
                val fraudChargebacks = (takeRateRev * (ops.defectOrReturnPct / 10.0)).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = takeRateRev,
                    sectorDirectCostAddon = fraudChargebacks,
                    sectorOpexAddon = 1_500L,
                    breakdownNote = "FinTech: TPV ${String.format(Locale.US, "₹%.1f Cr", ops.scaleMetricValue)} • Uptime ${String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "fitness_gym" -> {
                val memberDuesAddon = ops.activeContractsOrNodes.toLong() * 95L
                val trainerShare = (memberDuesAddon * 0.25).roundToLong()
                val acAndEquipment = 2_400L * ops.machineryOrInfraLevel
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = memberDuesAddon,
                    sectorDirectCostAddon = trainerShare,
                    sectorOpexAddon = acAndEquipment,
                    breakdownNote = "Fitness Gym: ${ops.activeContractsOrNodes} active members • Churn ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)}"
                )
            }
            "solar_energy" -> {
                val gridPowerRev = (ops.scaleMetricValue * 3_200.0 * (ops.uptimeOrSlaPct / 100.0)).roundToLong()
                val omCost = (ops.scaleMetricValue * 520.0).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = gridPowerRev,
                    sectorDirectCostAddon = 0L,
                    sectorOpexAddon = omCost,
                    breakdownNote = "Solar: ${String.format(Locale.US, "%.1f MW", ops.scaleMetricValue)} Grid PPA • ${ops.activeContractsOrNodes} EPC sites"
                )
            }
            "ev_manufacturing" -> {
                val dealerRev = ops.activeContractsOrNodes.toLong() * 5_800L * ops.machineryOrInfraLevel
                val warrantyClaims = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.55).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = dealerRev,
                    sectorDirectCostAddon = warrantyClaims,
                    sectorOpexAddon = ops.machineryOrInfraLevel * 2_200L,
                    breakdownNote = "EV Plant: Line Lvl ${ops.machineryOrInfraLevel} • ${ops.activeContractsOrNodes} dealers • Defect ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)}"
                )
            }
            "boutique_hotel" -> {
                val banquetEventsRev = (ops.activeContractsOrNodes.toDouble() * 1_650.0 * (ops.utilizationPct / 70.0)).roundToLong()
                val linenAndFoodWaste = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.45).roundToLong()
                val housekeepingUpkeep = ops.activeContractsOrNodes.toLong() * 350L
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = banquetEventsRev,
                    sectorDirectCostAddon = linenAndFoodWaste,
                    sectorOpexAddon = housekeepingUpkeep,
                    breakdownNote = "Boutique Resort: ${ops.activeContractsOrNodes} rooms (${ops.utilizationPct}% occ) • Satisfaction ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "cloud_ai_datacenter" -> {
                val gpuRevLong = (ops.activeContractsOrNodes.toDouble() * 8_800.0 * (ops.utilizationPct / 80.0).coerceIn(0.6, 1.3)).roundToLong()
                val coolingPowerPpa = (ops.activeContractsOrNodes.toLong() * 1_650L * state.macroEconomy.fuelCostIndex).roundToLong()
                val slaOutagePenalty = if (ops.uptimeOrSlaPct < 99.5) (gpuRevLong * 0.08).roundToLong() else 0L
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = gpuRevLong,
                    sectorDirectCostAddon = coolingPowerPpa,
                    sectorOpexAddon = slaOutagePenalty,
                    breakdownNote = "AI Cloud: ${ops.activeContractsOrNodes} GPU racks • ${String.format(Locale.US, "%.0f PF", ops.scaleMetricValue)} • SLA ${String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "hospital_diagnostics" -> {
                val labAndIcuRev = (ops.activeContractsOrNodes.toDouble() * 4_200.0 * (ops.utilizationPct / 75.0)).roundToLong()
                val consumablesAndTpa = (labAndIcuRev * (0.28 + ops.defectOrReturnPct / 100.0)).roundToLong()
                val bioSafetyUpkeep = 12_000L * ops.machineryOrInfraLevel
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = labAndIcuRev,
                    sectorDirectCostAddon = consumablesAndTpa,
                    sectorOpexAddon = bioSafetyUpkeep,
                    breakdownNote = "Hospital: ${ops.activeContractsOrNodes} beds (${ops.utilizationPct}% occ) • 0% GST Healthcare • NABH ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "it_software_services" -> {
                val fxBonus = (state.macroEconomy.usdInrRate / 84.50).coerceIn(0.92, 1.18)
                val offshoreRev = (ops.activeContractsOrNodes.toLong() * 1_200L * biz.level * fxBonus).roundToLong()
                val rework = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.55).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = offshoreRev,
                    sectorDirectCostAddon = rework,
                    sectorOpexAddon = 800L,
                    breakdownNote = "IT Services: ${ops.activeContractsOrNodes} active accounts (${ops.utilizationPct}% util) • FX ${String.format(Locale.US, "₹%.1f", state.macroEconomy.usdInrRate)}"
                )
            }
            "building_reconstruction" -> {
                val projectMilestoneRev = ops.activeContractsOrNodes.toLong() * 2_200L * biz.level
                val siteWaste = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.65).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = projectMilestoneRev,
                    sectorDirectCostAddon = siteWaste,
                    sectorOpexAddon = 1_200L,
                    breakdownNote = "Reconstruction: ${ops.activeContractsOrNodes} renovation sites • Handover SLA ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "saas_tech_startup" -> {
                val mrrAddon = ops.activeContractsOrNodes.toLong() * 140L
                val churnLoss = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.40).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = mrrAddon,
                    sectorDirectCostAddon = churnLoss,
                    sectorOpexAddon = 2_200L,
                    breakdownNote = "SaaS Tech: ${ops.activeContractsOrNodes} paid orgs • Churn ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)} • Uptime ${String.format(Locale.US, "%.2f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "auto_dealership_service" -> {
                val serviceBayRev = ops.activeContractsOrNodes.toLong() * 1_650L * ops.machineryOrInfraLevel
                val warrantyRedo = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.45).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = serviceBayRev,
                    sectorDirectCostAddon = warrantyRedo,
                    sectorOpexAddon = 2_800L,
                    breakdownNote = "Auto Showroom: ${ops.activeContractsOrNodes} service bays (${ops.utilizationPct}% load) • Same-day ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "gold_jewellery" -> {
                val bridalMakingAddon = ops.activeContractsOrNodes.toLong() * 2_800L
                val karigarLoss = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.40).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = bridalMakingAddon,
                    sectorDirectCostAddon = karigarLoss,
                    sectorOpexAddon = 4_500L,
                    breakdownNote = "Jewellery: ${ops.activeContractsOrNodes} bridal desks • 3% Gold GST • BIS Purity ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "bike_manufacturing" -> {
                val dealerDispatchRev = ops.activeContractsOrNodes.toLong() * 4_200L * ops.machineryOrInfraLevel
                val warrantyParts = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.55).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = dealerDispatchRev,
                    sectorDirectCostAddon = warrantyParts,
                    sectorOpexAddon = 6_500L,
                    breakdownNote = "Bikes Plant: ${ops.activeContractsOrNodes} dealers • 18% GST 2.0 (≤350cc) • Defect ${String.format(Locale.US, "%.1f%%", ops.defectOrReturnPct)}"
                )
            }
            "infra_construction" -> {
                val epcMilestoneRev = ops.activeContractsOrNodes.toLong() * 9_500L * ops.machineryOrInfraLevel
                val materialOverrun = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.60).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = epcMilestoneRev,
                    sectorDirectCostAddon = materialOverrun,
                    sectorOpexAddon = 12_000L,
                    breakdownNote = "Infra Construction: ${ops.activeContractsOrNodes} mega sites • RERA On-Time ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "cinema_media" -> {
                val fnbAndAdRev = (ops.activeContractsOrNodes.toDouble() * 11_000.0 * (ops.utilizationPct / 75.0)).roundToLong()
                val fnbWaste = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.40).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = fnbAndAdRev,
                    sectorDirectCostAddon = fnbWaste,
                    sectorOpexAddon = 14_000L,
                    breakdownNote = "Multiplex: ${ops.activeContractsOrNodes} screens (${ops.utilizationPct}% occ) • Gourmet F&B & Screen Ads"
                )
            }
            "electronics_semicon" -> {
                val oemChipRev = ops.activeContractsOrNodes.toLong() * 8_500L * ops.machineryOrInfraLevel
                val waferScrap = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.60).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = oemChipRev,
                    sectorDirectCostAddon = waferScrap,
                    sectorOpexAddon = 18_000L,
                    breakdownNote = "Electronics & Semicon: ${ops.activeContractsOrNodes} SMT/chip lines • Cleanroom Yield ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
                )
            }
            "car_manufacturing" -> {
                val dealerWholesaleRev = ops.activeContractsOrNodes.toLong() * 12_500L * ops.machineryOrInfraLevel
                val recallWarranty = (baseWeeklySales * (ops.defectOrReturnPct / 100.0) * 0.55).roundToLong()
                IndustryWeeklyEconomics(
                    sectorRevenueAddon = dealerWholesaleRev,
                    sectorDirectCostAddon = recallWarranty,
                    sectorOpexAddon = 28_000L,
                    breakdownNote = "Car Plant: ${ops.activeContractsOrNodes} dealer partners • 18% GST 2.0 (<4m) • NCAP Quality ${String.format(Locale.US, "%.1f%%", ops.uptimeOrSlaPct)}"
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
            "pharmacy_store", "hospital_diagnostics" -> 0.06 + (ops.machineryOrInfraLevel * 0.02).coerceAtMost(0.18)
            "fitness_gym" -> (ops.activeContractsOrNodes * 0.0008).coerceAtMost(0.24)
            "coaching_academy" -> (ops.activeContractsOrNodes * 0.016).coerceAtMost(0.24)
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
            "cloud_ai_datacenter", "fitness_gym", "boutique_hotel" -> (state.macroEconomy.fuelCostIndex - 1.0) * 0.22
            "ev_manufacturing", "car_manufacturing", "bike_manufacturing", "infra_construction", "building_reconstruction", "electronics_semicon" -> (state.macroEconomy.commodityPriceIndex - 1.0) * 0.30
            "solar_energy", "chai_tiffin_cafe", "spice_cloud_kitchen" -> (state.macroEconomy.commodityPriceIndex - 1.0) * 0.20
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
        val nextScale = if (biz.id in listOf("wealth_advisory", "fintech_payments", "coaching_academy")) {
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
        val nodeIncrement = when (biz.id) {
            "fintech_payments", "fitness_gym", "saas_tech_startup" -> 25
            "pharmacy_store" -> 18
            "boutique_hotel", "hospital_diagnostics" -> 6
            else -> 2
        }
        val nextOps = if (isPrimary) {
            curOps.copy(
                machineryOrInfraLevel = min(10, curOps.machineryOrInfraLevel + 1),
                activeContractsOrNodes = curOps.activeContractsOrNodes + nodeIncrement,
                utilizationPct = min(96, curOps.utilizationPct + 4),
                scaleMetricValue = curOps.scaleMetricValue * 1.16 + 1.5,
                reserveOrComplianceBuffer = if (biz.id in listOf("fintech_payments", "solar_energy", "hospital_diagnostics")) curOps.reserveOrComplianceBuffer + cost else curOps.reserveOrComplianceBuffer
            )
        } else {
            curOps.copy(
                defectOrReturnPct = max(0.15, curOps.defectOrReturnPct - 1.5),
                uptimeOrSlaPct = min(99.98, curOps.uptimeOrSlaPct + 1.1),
                reserveOrComplianceBuffer = if (biz.id in listOf("wealth_advisory", "solar_energy", "hospital_diagnostics")) curOps.reserveOrComplianceBuffer + (cost / 2L) else curOps.reserveOrComplianceBuffer
            )
        }

        val nextCash = state.cash - cost
        val updatedBiz = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(industryOps = nextOps, rating = (it.rating + 0.05).coerceIn(2.5, 5.0)) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "INDUSTRY OPS",
            "$label (${BusinessEngine.getTemplate(biz.id).name})",
            if (isPrimary) "Expanded sector capacity (Lvl ${nextOps.machineryOrInfraLevel})" else "Improved quality & lowered waste",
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
