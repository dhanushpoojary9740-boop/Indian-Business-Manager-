package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.MacroEconomyState
import com.dhanush.bharatvyaparpro.model.MarketRegime
import java.util.Locale
import kotlin.math.max
import kotlin.random.Random

object EconomyEngine {

    /**
     * Interconnected macro chain reaction:
     * 1. Fuel shock cascades into logistics, D2C, EV & manufacturing direct costs.
     * 2. High inflation + repo rate hikes tighten consumer demand and push market regimes.
     * 3. Sector-specific stock biases react to fuel, RBI repo rates, and GDP growth.
     */
    fun getSectorFuelAndMacroCostMultiplier(bizId: String, macro: MacroEconomyState): Double {
        val fuelExcess = max(0.0, macro.fuelCostIndex - 1.0)
        val inflationDrag = max(0.0, (macro.inflationPct - 5.0) * 0.015)
        val fuelSensitivity = when (bizId) {
            "logistics_tech" -> 1.45
            "ev_manufacturing" -> 1.15
            "d2c_commerce" -> 1.10
            "solar_energy" -> 0.70
            "cloud_ai_datacenter" -> 0.90
            else -> 0.40
        }
        return (1.0 + (fuelExcess * fuelSensitivity) + inflationDrag).coerceIn(0.90, 1.38)
    }

    fun getMarketRegimeLabel(regime: MarketRegime): String = when (regime) {
        MarketRegime.BULL_RUN -> "BULL RUN (+Momentum)"
        MarketRegime.STEADY_GROWTH -> "STEADY MARKET"
        MarketRegime.CORRECTION -> "CORRECTION (-Dip)"
        MarketRegime.MARKET_CRASH -> "MARKET CRASH (Buy Dip)"
    }

    fun getStockRegimeAndMacroBias(symbol: String, macro: MacroEconomyState): Double {
        val regimeDrift = when (macro.marketRegime) {
            MarketRegime.BULL_RUN -> 0.0085
            MarketRegime.STEADY_GROWTH -> 0.0018
            MarketRegime.CORRECTION -> -0.0055
            MarketRegime.MARKET_CRASH -> -0.0145
        }
        val sectorChain = when (symbol) {
            "HDFCBANK" -> ((macro.rbiRepoRatePct - 6.50) * 0.003) + ((macro.gdpGrowthPct - 6.5) * 0.002)
            "NTPC" -> ((macro.fuelCostIndex - 1.0) * 0.012)
            "TATASTEEL" -> ((macro.gdpGrowthPct - 6.5) * 0.004) - ((macro.fuelCostIndex - 1.0) * 0.008)
            "GOLDETF" -> if (macro.marketRegime == MarketRegime.MARKET_CRASH || macro.inflationPct > 6.2) 0.009 else 0.001
            "BEL" -> ((macro.gdpGrowthPct - 6.5) * 0.003)
            else -> ((macro.gdpGrowthPct - 6.5) * 0.0025) - ((macro.rbiRepoRatePct - 6.50) * 0.002)
        }
        return regimeDrift + sectorChain
    }

    fun calculateIpoSubscriptionMultiple(state: GameState): Double {
        val regimeMult = when (state.macroEconomy.marketRegime) {
            MarketRegime.BULL_RUN -> 3.6
            MarketRegime.STEADY_GROWTH -> 2.1
            MarketRegime.CORRECTION -> 1.2
            MarketRegime.MARKET_CRASH -> 0.75
        }
        val repBonus = ((state.founder.reputation - 50) / 100.0).coerceIn(-0.2, 0.9)
        val patentBonus = state.unlockedPatentIds.size * 0.25
        val cibilBonus = if (state.cibilScore >= 780) 0.35 else 0.0
        return (regimeMult + repBonus + patentBonus + cibilBonus).coerceIn(0.6, 6.5)
    }

    fun getFdAnnualRate(tenureDays: Int, macro: MacroEconomyState): Double {
        val base = if (tenureDays >= 30) 0.0775 else 0.0700
        val repoPassThrough = (macro.rbiRepoRatePct - 6.50) * 0.006
        return (base + repoPassThrough).coerceIn(0.055, 0.0975)
    }

    fun stepMonthlyMacroCycle(
        prev: MacroEconomyState,
        dayNum: Long,
        rng: Random = Random.Default
    ): MacroEconomyState {
        // Interconnected chain: Fuel shift -> Inflation -> RBI Repo response -> GDP & Market Regime
        val newFuel = (prev.fuelCostIndex + rng.nextDouble(-0.05, 0.06)).coerceIn(0.86, 1.26)
        val fuelInflationPush = (newFuel - 1.0) * 1.8
        val newInflation = (prev.inflationPct + rng.nextDouble(-0.35, 0.35) + (fuelInflationPush * 0.25)).coerceIn(3.10, 8.20)

        // RBI reacts realistically to inflation
        val repoDelta = when {
            newInflation >= 6.4 -> 0.25
            newInflation <= 4.3 -> -0.25
            else -> listOf(-0.25, 0.0, 0.0, 0.25).random(rng)
        }
        val newRepo = (prev.rbiRepoRatePct + repoDelta).coerceIn(5.00, 8.50)

        // High repo + high inflation cools GDP slightly; rate cuts lift GDP
        val gdpMacroDrag = ((6.50 - newRepo) * 0.18) - max(0.0, newInflation - 6.0) * 0.15
        val newGdp = (prev.gdpGrowthPct + rng.nextDouble(-0.25, 0.30) + gdpMacroDrag).coerceIn(4.20, 9.20)
        val newUnemp = (prev.unemploymentPct - (newGdp - 6.5) * 0.12 + rng.nextDouble(-0.20, 0.20)).coerceIn(4.50, 10.50)
        val newUsdInr = (prev.usdInrRate + ((newInflation - 5.0) * 0.25) + rng.nextDouble(-0.65, 0.75)).coerceIn(79.0, 93.0)

        val nextRegime = when {
            newGdp >= 7.3 && newInflation <= 5.8 -> MarketRegime.BULL_RUN
            newInflation >= 7.0 || (newRepo >= 7.75 && newFuel >= 1.15) -> MarketRegime.MARKET_CRASH
            newInflation >= 6.2 || newRepo >= 7.25 -> MarketRegime.CORRECTION
            else -> MarketRegime.STEADY_GROWTH
        }

        val chainSummary = when {
            newFuel >= 1.12 -> "Fuel spike (${String.format(Locale.US, "%.0f%%", newFuel * 100)}) pushed inflation to ${String.format(Locale.US, "%.1f%%", newInflation)}; RBI at ${String.format(Locale.US, "%.2f%%", newRepo)}."
            repoDelta > 0.0 -> "RBI hiked Repo to ${String.format(Locale.US, "%.2f%%", newRepo)} to curb ${String.format(Locale.US, "%.1f%%", newInflation)} inflation (${getMarketRegimeLabel(nextRegime)})."
            repoDelta < 0.0 -> "RBI cut Repo to ${String.format(Locale.US, "%.2f%%", newRepo)} boosting GDP (${String.format(Locale.US, "%.1f%%", newGdp)}) & markets."
            else -> "RBI held Repo at ${String.format(Locale.US, "%.2f%%", newRepo)} • GDP ${String.format(Locale.US, "%.1f%%", newGdp)} • ${getMarketRegimeLabel(nextRegime)}."
        }

        return MacroEconomyState(
            rbiRepoRatePct = newRepo,
            inflationPct = newInflation,
            fuelCostIndex = newFuel,
            gdpGrowthPct = newGdp,
            unemploymentPct = newUnemp,
            usdInrRate = newUsdInr,
            marketRegime = nextRegime,
            lastPolicyDay = dayNum,
            policyNote = chainSummary
        )
    }
}
