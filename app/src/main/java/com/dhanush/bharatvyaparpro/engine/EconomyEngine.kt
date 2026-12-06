package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.EconomicCyclePhase
import com.dhanush.bharatvyaparpro.model.EconomicShockTemplate
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.MacroEconomyState
import com.dhanush.bharatvyaparpro.model.MarketRegime
import java.util.Locale
import kotlin.math.max
import kotlin.random.Random

object EconomyEngine {

    fun getSectorFuelAndMacroCostMultiplier(bizId: String, macro: MacroEconomyState, hasPriceHedge: Boolean = false): Double {
        val hedgeFactor = if (hasPriceHedge) 0.35 else 1.0
        val fuelExcess = max(0.0, macro.fuelCostIndex - 1.0) * hedgeFactor
        val commodityExcess = max(0.0, macro.commodityPriceIndex - 1.0) * hedgeFactor
        val inflationDrag = max(0.0, (macro.inflationPct - 5.0) * 0.015)
        val importPressure = max(0.0, macro.importExportPriceIndex - 1.0) * 0.45 * hedgeFactor
        val fuelSensitivity = when (bizId) {
            "logistics_tech" -> 1.45
            "ev_manufacturing", "car_manufacturing", "bike_manufacturing", "infra_construction" -> 1.15
            "d2c_commerce", "spice_cloud_kitchen" -> 1.10
            "boutique_hotel", "fitness_gym", "supermarket_mart" -> 0.85
            "solar_energy" -> 0.70
            "cloud_ai_datacenter", "hospital_diagnostics" -> 0.90
            else -> 0.40
        }
        val commoditySensitivity = when (bizId) {
            "ev_manufacturing", "car_manufacturing", "bike_manufacturing", "infra_construction", "building_reconstruction", "gold_jewellery", "electronics_semicon" -> 0.95
            "solar_energy" -> 0.85
            "chai_tiffin_cafe", "spice_cloud_kitchen", "supermarket_mart" -> 0.70
            "d2c_commerce", "pharmacy_store" -> 0.55
            else -> 0.20
        }
        return (1.0 + (fuelExcess * fuelSensitivity) + (commodityExcess * commoditySensitivity) + inflationDrag + importPressure)
            .coerceIn(0.88, 1.46)
    }

    fun getIndustrySpecificMacroDemandFactor(bizId: String, macro: MacroEconomyState): Double {
        val cycleMult = macro.economicCyclePhase.demandMult
        val confFactor = 1.0 + ((macro.consumerConfidence - 70.0) * 0.004)
        val iipFactor = 1.0 + ((macro.industrialProductionPct - 5.0) * 0.012)
        val sectorConfFactor = 1.0 + ((macro.sectorBusinessConfidence - 72.0) * 0.003)
        val exportBoost = if (bizId in listOf("cloud_ai_datacenter", "ev_manufacturing", "agency_growth", "fintech_payments", "it_software_services", "saas_tech_startup", "electronics_semicon", "car_manufacturing", "bike_manufacturing")) {
            macro.exportDemandIndex
        } else 1.0
        val govtFactor = if (bizId in listOf("solar_energy", "ev_manufacturing", "logistics_tech", "cloud_ai_datacenter", "infra_construction", "building_reconstruction", "electronics_semicon")) {
            macro.govtSpendingIndex
        } else 1.0
        val regional = macro.regionalGrowthMultiplier
        val unempDrag = if (macro.unemploymentPct > 8.5) 0.95 else 1.0
        val shockBonus = when (macro.activeShockId) {
            "shk_festival_boom" -> if (bizId in listOf("d2c_commerce", "ev_manufacturing", "fintech_payments", "chai_tiffin_cafe", "spice_cloud_kitchen", "supermarket_mart", "boutique_hotel", "gold_jewellery", "auto_dealership_service", "car_manufacturing", "bike_manufacturing", "cinema_media")) 1.16 else 1.06
            "shk_tech_disruption" -> if (bizId in listOf("cloud_ai_datacenter", "fintech_payments", "agency_growth", "coaching_academy", "it_software_services", "saas_tech_startup", "electronics_semicon")) 1.16 else 0.95
            "shk_govt_infra" -> if (bizId in listOf("solar_energy", "ev_manufacturing", "logistics_tech", "hospital_diagnostics", "infra_construction", "building_reconstruction")) 1.15 else 1.03
            "shk_housing_boom" -> if (bizId in listOf("infra_construction", "building_reconstruction", "gold_jewellery")) 1.16 else 1.04
            "shk_recession" -> if (bizId in listOf("pharmacy_store", "hospital_diagnostics", "supermarket_mart", "chai_tiffin_cafe", "gold_jewellery")) 0.98 else 0.86
            "shk_banking_crisis" -> if (bizId in listOf("wealth_advisory", "fintech_payments", "infra_construction")) 0.88 else 0.94
            else -> 1.0
        }
        return (cycleMult * confFactor * iipFactor * sectorConfFactor * exportBoost * govtFactor * regional * unempDrag * shockBonus)
            .coerceIn(0.70, 1.50)
    }

    fun getMarketRegimeLabel(regime: MarketRegime): String = when (regime) {
        MarketRegime.BULL_RUN -> "BULL RUN (+Momentum)"
        MarketRegime.STEADY_GROWTH -> "STEADY MARKET"
        MarketRegime.CORRECTION -> "CORRECTION (-Dip)"
        MarketRegime.MARKET_CRASH -> "MARKET CRASH (Buy Dip)"
    }

    fun nextEconomicCyclePhase(current: EconomicCyclePhase): EconomicCyclePhase = when (current) {
        EconomicCyclePhase.EXPANSION -> EconomicCyclePhase.PEAK_BOOM
        EconomicCyclePhase.PEAK_BOOM -> EconomicCyclePhase.SLOWDOWN
        EconomicCyclePhase.SLOWDOWN -> EconomicCyclePhase.RECESSION
        EconomicCyclePhase.RECESSION -> EconomicCyclePhase.RECOVERY
        EconomicCyclePhase.RECOVERY -> EconomicCyclePhase.EXPANSION
    }

    fun getStockRegimeAndMacroBias(symbol: String, macro: MacroEconomyState): Double {
        val regimeDrift = when (macro.marketRegime) {
            MarketRegime.BULL_RUN -> 0.0085
            MarketRegime.STEADY_GROWTH -> 0.0018
            MarketRegime.CORRECTION -> -0.0055
            MarketRegime.MARKET_CRASH -> -0.0145
        }
        val cycleBias = macro.economicCyclePhase.gdpShift * 0.0025
        val liquidityPush = (macro.bankingLiquidityIndex - 1.0) * 0.012
        val sectorChain = when (symbol) {
            "HDFCBANK" -> ((macro.rbiRepoRatePct - 6.50) * 0.003) + ((macro.gdpGrowthPct - 6.5) * 0.002) + liquidityPush
            "NTPC" -> ((macro.fuelCostIndex - 1.0) * 0.012) + ((macro.govtSpendingIndex - 1.0) * 0.01)
            "TATASTEEL" -> ((macro.industrialProductionPct - 5.0) * 0.004) - ((macro.fuelCostIndex - 1.0) * 0.008)
            "GOLDETF" -> if (macro.marketRegime == MarketRegime.MARKET_CRASH || macro.inflationPct > 6.2 || macro.currencyVolatilityPct > 3.0) 0.009 else 0.001
            "BEL" -> ((macro.govtSpendingIndex - 1.0) * 0.014) + ((macro.gdpGrowthPct - 6.5) * 0.003)
            else -> ((macro.gdpGrowthPct - 6.5) * 0.0025) - ((macro.rbiRepoRatePct - 6.50) * 0.002) + (liquidityPush * 0.5)
        }
        return regimeDrift + cycleBias + sectorChain
    }

    fun calculateIpoSubscriptionMultiple(state: GameState): Double {
        val regimeMult = when (state.macroEconomy.marketRegime) {
            MarketRegime.BULL_RUN -> 3.6
            MarketRegime.STEADY_GROWTH -> 2.1
            MarketRegime.CORRECTION -> 1.2
            MarketRegime.MARKET_CRASH -> 0.75
        }
        val liquidityFactor = ((state.macroEconomy.bankingLiquidityIndex - 1.0) * 2.0).coerceIn(-0.4, 0.7)
        val repBonus = ((state.founder.reputation - 50) / 100.0).coerceIn(-0.2, 0.9)
        val patentBonus = state.unlockedPatentIds.size * 0.25
        val cibilBonus = if (state.cibilScore >= 780) 0.35 else 0.0
        return (regimeMult + liquidityFactor + repBonus + patentBonus + cibilBonus).coerceIn(0.6, 6.5)
    }

    fun getFdAnnualRate(tenureDays: Int, macro: MacroEconomyState): Double {
        val base = if (tenureDays >= 30) 0.0775 else 0.0700
        val repoPassThrough = (macro.rbiRepoRatePct - 6.50) * 0.006
        return (base + repoPassThrough).coerceIn(0.055, 0.0975)
    }

    fun applyEconomicShock(
        prev: MacroEconomyState,
        shock: EconomicShockTemplate,
        dayNum: Long
    ): MacroEconomyState {
        val newRepo = (prev.rbiRepoRatePct + shock.repoDeltaPct).coerceIn(5.00, 8.75)
        val newInflation = (prev.inflationPct + shock.inflationDeltaPct).coerceIn(2.80, 8.90)
        val newFuel = (prev.fuelCostIndex + shock.fuelDelta).coerceIn(0.84, 1.35)
        val newGdp = (prev.gdpGrowthPct + shock.gdpDeltaPct + prev.economicCyclePhase.gdpShift * 0.2).coerceIn(3.50, 9.60)
        val newUsdInr = (prev.usdInrRate + shock.usdInrDelta).coerceIn(78.5, 95.0)
        val newConf = (prev.consumerConfidence + shock.consumerConfidenceDelta).coerceIn(38.0, 95.0)
        val newComm = (prev.commodityPriceIndex + shock.commodityDelta).coerceIn(0.82, 1.35)
        val newLiq = (prev.bankingLiquidityIndex + shock.bankingLiquidityDelta).coerceIn(0.70, 1.25)
        val newIip = (prev.industrialProductionPct + (shock.gdpDeltaPct * 0.85)).coerceIn(1.5, 11.0)
        val newGovt = if (shock.id == "shk_govt_infra") (prev.govtSpendingIndex + 0.12).coerceIn(0.90, 1.25) else prev.govtSpendingIndex
        val newHousing = if (shock.id == "shk_housing_boom") (prev.housingPriceIndex + 0.10).coerceIn(0.85, 1.45) else (prev.housingPriceIndex + (6.50 - newRepo) * 0.02).coerceIn(0.85, 1.45)
        val newExport = if (shock.id == "shk_export_growth") (prev.exportDemandIndex + 0.12).coerceIn(0.82, 1.35) else (prev.exportDemandIndex + (newUsdInr - 84.5) * 0.008).coerceIn(0.82, 1.35)
        val newEmpGrowth = (prev.employmentGrowthPct + shock.gdpDeltaPct * 0.45).coerceIn(-1.5, 6.5)
        val newSectorConf = (prev.sectorBusinessConfidence + shock.consumerConfidenceDelta * 0.85).coerceIn(40.0, 95.0)
        val newImpExp = (1.0 + ((newUsdInr - 84.5) * 0.012)).coerceIn(0.88, 1.22)
        val newFxVol = (2.0 + kotlin.math.abs(shock.usdInrDelta) * 0.9).coerceIn(1.2, 6.5)
        val newUnemp = (prev.unemploymentPct - (shock.gdpDeltaPct * 0.45)).coerceIn(4.2, 11.5)
        val newRegional = (1.0 + ((newGdp - 6.5) * 0.025)).coerceIn(0.90, 1.16)

        val nextRegime = when {
            shock.id in listOf("shk_recession", "shk_banking_crisis") -> MarketRegime.MARKET_CRASH
            shock.id in listOf("shk_rbi_hike", "shk_oil_crisis", "shk_inflation_surge") -> MarketRegime.CORRECTION
            shock.id in listOf("shk_festival_boom", "shk_export_growth", "shk_govt_infra", "shk_housing_boom") -> MarketRegime.BULL_RUN
            newGdp >= 7.3 && newInflation <= 5.8 -> MarketRegime.BULL_RUN
            else -> MarketRegime.STEADY_GROWTH
        }

        return prev.copy(
            rbiRepoRatePct = newRepo,
            inflationPct = newInflation,
            fuelCostIndex = newFuel,
            gdpGrowthPct = newGdp,
            unemploymentPct = newUnemp,
            usdInrRate = newUsdInr,
            consumerConfidence = newConf,
            industrialProductionPct = newIip,
            govtSpendingIndex = newGovt,
            importExportPriceIndex = newImpExp,
            commodityPriceIndex = newComm,
            regionalGrowthMultiplier = newRegional,
            bankingLiquidityIndex = newLiq,
            currencyVolatilityPct = newFxVol,
            housingPriceIndex = newHousing,
            exportDemandIndex = newExport,
            employmentGrowthPct = newEmpGrowth,
            sectorBusinessConfidence = newSectorConf,
            marketRegime = nextRegime,
            activeShockId = shock.id,
            activeShockTitle = shock.title,
            activeShockDaysRemaining = shock.durationDays,
            lastPolicyDay = dayNum,
            policyNote = "[${shock.tag}] ${shock.title}: ${shock.description}"
        )
    }

    fun stepMonthlyMacroCycle(
        prev: MacroEconomyState,
        dayNum: Long,
        rng: Random = Random.Default
    ): MacroEconomyState {
        // Multi-Year Economic Cycle progression (each phase lasts ~240 to 360 in-game days)
        val remCycleDays = prev.cycleDaysRemaining - 30
        val (nextPhase, nextCycleRem) = if (remCycleDays <= 0) {
            nextEconomicCyclePhase(prev.economicCyclePhase) to (240 + rng.nextInt(120))
        } else {
            prev.economicCyclePhase to remCycleDays
        }
        val cycledPrev = prev.copy(economicCyclePhase = nextPhase, cycleDaysRemaining = nextCycleRem)

        if (GameCatalog.economicShocks.isNotEmpty() && rng.nextDouble() < 0.65) {
            val pool = GameCatalog.economicShocks.filterNot { it.id == prev.activeShockId }.ifEmpty { GameCatalog.economicShocks }
            val shock = pool[rng.nextInt(pool.size)]
            return applyEconomicShock(cycledPrev, shock, dayNum)
        }

        val newFuel = (cycledPrev.fuelCostIndex + rng.nextDouble(-0.04, 0.05)).coerceIn(0.86, 1.26)
        val fuelInflationPush = (newFuel - 1.0) * 1.6
        val newInflation = (cycledPrev.inflationPct + rng.nextDouble(-0.30, 0.30) + (fuelInflationPush * 0.25)).coerceIn(3.10, 8.20)
        val repoDelta = when {
            newInflation >= 6.4 -> 0.25
            newInflation <= 4.3 -> -0.25
            else -> listOf(-0.25, 0.0, 0.0, 0.25)[rng.nextInt(4)]
        }
        val newRepo = (cycledPrev.rbiRepoRatePct + repoDelta).coerceIn(5.00, 8.50)
        val gdpMacroDrag = ((6.50 - newRepo) * 0.18) - max(0.0, newInflation - 6.0) * 0.15 + (nextPhase.gdpShift * 0.30)
        val newGdp = (cycledPrev.gdpGrowthPct + rng.nextDouble(-0.22, 0.28) + gdpMacroDrag).coerceIn(4.20, 9.20)
        val newUnemp = (cycledPrev.unemploymentPct - (newGdp - 6.5) * 0.12 + rng.nextDouble(-0.18, 0.18)).coerceIn(4.50, 10.50)
        val newUsdInr = (cycledPrev.usdInrRate + ((newInflation - 5.0) * 0.22) + rng.nextDouble(-0.55, 0.65)).coerceIn(79.0, 93.0)
        val newConf = (cycledPrev.consumerConfidence + ((newGdp - 6.5) * 2.2) - max(0.0, newInflation - 5.5) * 1.8).coerceIn(42.0, 94.0)
        val newIip = (cycledPrev.industrialProductionPct + rng.nextDouble(-0.4, 0.5) + (newGdp - 6.5) * 0.3).coerceIn(2.0, 10.5)
        val newLiq = (cycledPrev.bankingLiquidityIndex + ((6.50 - newRepo) * 0.04)).coerceIn(0.78, 1.22)
        val newComm = (cycledPrev.commodityPriceIndex + ((newFuel - 1.0) * 0.25) + rng.nextDouble(-0.03, 0.03)).coerceIn(0.85, 1.28)
        val newHousing = (cycledPrev.housingPriceIndex + ((newGdp - 6.0) * 0.012) - ((newRepo - 6.5) * 0.01)).coerceIn(0.85, 1.45)
        val newExport = (cycledPrev.exportDemandIndex + rng.nextDouble(-0.03, 0.04) + (nextPhase.gdpShift * 0.02)).coerceIn(0.82, 1.35)
        val newEmpGrowth = (cycledPrev.employmentGrowthPct + (newGdp - 6.5) * 0.25).coerceIn(-1.0, 6.5)
        val newSectorConf = (cycledPrev.sectorBusinessConfidence + (newGdp - 6.5) * 1.8).coerceIn(45.0, 95.0)

        val nextRegime = when {
            nextPhase == EconomicCyclePhase.RECESSION || newInflation >= 7.0 -> MarketRegime.MARKET_CRASH
            nextPhase == EconomicCyclePhase.PEAK_BOOM || (newGdp >= 7.3 && newInflation <= 5.8) -> MarketRegime.BULL_RUN
            nextPhase == EconomicCyclePhase.SLOWDOWN || newInflation >= 6.2 || newRepo >= 7.25 -> MarketRegime.CORRECTION
            else -> MarketRegime.STEADY_GROWTH
        }

        val summary = "${nextPhase.label} • RBI Repo ${String.format(Locale.US, "%.2f%%", newRepo)} • GDP ${String.format(Locale.US, "%.1f%%", newGdp)} • Confidence ${String.format(Locale.US, "%.0f", newConf)}/100"

        return cycledPrev.copy(
            rbiRepoRatePct = newRepo,
            inflationPct = newInflation,
            fuelCostIndex = newFuel,
            gdpGrowthPct = newGdp,
            unemploymentPct = newUnemp,
            usdInrRate = newUsdInr,
            consumerConfidence = newConf,
            industrialProductionPct = newIip,
            commodityPriceIndex = newComm,
            bankingLiquidityIndex = newLiq,
            housingPriceIndex = newHousing,
            exportDemandIndex = newExport,
            employmentGrowthPct = newEmpGrowth,
            sectorBusinessConfidence = newSectorConf,
            importExportPriceIndex = (1.0 + (newUsdInr - 84.5) * 0.01).coerceIn(0.90, 1.18),
            regionalGrowthMultiplier = (1.0 + (newGdp - 6.5) * 0.025).coerceIn(0.92, 1.14),
            marketRegime = nextRegime,
            activeShockId = "",
            activeShockTitle = "",
            activeShockDaysRemaining = 0,
            lastPolicyDay = dayNum,
            policyNote = summary
        )
    }
}
