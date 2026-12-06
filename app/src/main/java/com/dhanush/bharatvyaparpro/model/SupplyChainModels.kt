package com.dhanush.bharatvyaparpro.model

import kotlinx.serialization.Serializable

@Serializable
enum class EconomicCyclePhase(val label: String, val gdpShift: Double, val demandMult: Double) {
    EXPANSION("Multi-Year Expansion", 0.55, 1.06),
    PEAK_BOOM("Peak Economic Boom", 0.90, 1.13),
    SLOWDOWN("Cyclical Slowdown", -0.45, 0.95),
    RECESSION("Macro Recession", -1.10, 0.87),
    RECOVERY("Post-Slump Recovery", 0.35, 1.03)
}

@Serializable
enum class ObligationDirection { INFLOW, OUTFLOW }

@Serializable
data class ScheduledObligation(
    val id: String,
    val dueDay: Long,
    val daysFromNow: Int,
    val category: String,
    val title: String,
    val amount: Long,
    val direction: ObligationDirection
)

@Serializable
data class OwnedFactory(
    val id: String,
    val name: String,
    val stateId: String,
    val stateName: String,
    val linkedBizId: String,
    val level: Int = 1,
    val automationPct: Int = 35,
    val dailyOutputCapacity: Int = 120,
    val rawMaterialUnits: Int = 400,
    val maxRawMaterialUnits: Int = 600,
    val unitCostReductionPct: Int = 6,
    val assetBookValue: Long = 180_000L
)

@Serializable
data class ProcurementContractOffer(
    val id: String,
    val supplierName: String,
    val materialType: String,
    val contractType: String,
    val durationDays: Int,
    val upfrontCommitment: Long,
    val cogsDiscountPct: Int,
    val rawMaterialBonusUnits: Int,
    val priceHedgeProtection: Boolean,
    val description: String
)

@Serializable
data class ActiveProcurementContract(
    val id: String,
    val supplierName: String,
    val materialType: String,
    val contractType: String,
    val daysRemaining: Int,
    val totalDays: Int,
    val cogsDiscountPct: Int,
    val priceHedgeProtection: Boolean
)

@Serializable
data class IndianStateRegion(
    val id: String,
    val stateName: String,
    val capitalHub: String,
    val zoneLabel: String,
    val entryCost: Long,
    val regionalDemandBonusPct: Int,
    val regionalOpexPct: Int,
    val workforceScore: Int,
    val competitorIntensity: String,
    val specialtySector: String,
    val mapX: Float,
    val mapY: Float
)
