package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

object SupplyChainEngine {

    fun getFactoriesBookValue(state: GameState): Long =
        state.ownedFactories.sumOf { it.assetBookValue }

    fun getTotalFactoryCostDiscountMultiplier(state: GameState, bizId: String): Double {
        val factoryPct = state.ownedFactories.filter { it.linkedBizId == bizId || it.level >= 2 }
            .sumOf { it.unitCostReductionPct }
            .coerceAtMost(20)
        val procPct = state.activeProcurementContracts.sumOf { it.cogsDiscountPct }.coerceAtMost(18)
        return (1.0 - ((factoryPct + procPct) / 100.0)).coerceIn(0.68, 1.0)
    }

    fun hasCommodityPriceHedge(state: GameState): Boolean =
        state.activeProcurementContracts.any { it.priceHedgeProtection }

    fun getFactoryCapacityBonus(state: GameState, bizId: String): Int =
        state.ownedFactories.filter { it.linkedBizId == bizId }.sumOf { it.dailyOutputCapacity / 6 }

    fun getStateDemandBonusMultiplier(state: GameState): Double {
        val pct = state.unlockedStateIds.sumOf { sId ->
            GameCatalog.indianStates.firstOrNull { it.id == sId }?.regionalDemandBonusPct ?: 0
        }
        return 1.0 + (pct / 100.0)
    }

    fun getStateAssetValue(state: GameState): Long =
        state.unlockedStateIds.sumOf { sId ->
            GameCatalog.indianStates.firstOrNull { it.id == sId }?.entryCost ?: 0L
        }

    fun getStateOperatingCostMultiplier(state: GameState): Double {
        if (state.unlockedStateIds.isEmpty()) return 1.0
        val avgPct = state.unlockedStateIds.mapNotNull { sId ->
            GameCatalog.indianStates.firstOrNull { it.id == sId }?.regionalOpexPct
        }.average()
        if (avgPct.isNaN()) return 1.0
        return 1.0 + (avgPct / 100.0)
    }

    fun unlockIndianState(state: GameState, stateId: String): DomainActionResult {
        if (stateId in state.unlockedStateIds) {
            return DomainActionResult(state, "Your conglomerate already operates in this Indian state!", changed = false, recordCashDelta = false)
        }
        val region = GameCatalog.indianStates.firstOrNull { it.id == stateId }
            ?: return DomainActionResult(state, "State region not found.", changed = false, recordCashDelta = false)
        if (state.cash < region.entryCost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(region.entryCost)} cash to enter ${region.stateName}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - region.entryCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "STATE EXPANSION",
            "Expanded into ${region.stateName} (${region.capitalHub})",
            "+${region.regionalDemandBonusPct}% regional demand • Workforce ${region.workforceScore}/100",
            -region.entryCost, nextCash
        )
        val news = listOf(
            BusinessNewsItem(state.totalDays, "INDIA MAP", "${state.companyName} establishes regional presence in ${region.stateName} (${region.capitalHub})!")
        ) + state.newsFeed
        val logs = listOf(
            LedgerLog(LogType.GOOD, "India Expansion: Entered ${region.stateName} (+${region.regionalDemandBonusPct}% demand, ${region.specialtySector})!")
        ) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    unlockedStateIds = state.unlockedStateIds + stateId,
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 5)),
                    newsFeed = news.take(12),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Expanded into ${region.stateName}!"
        )
    }

    fun buildFactoryInState(state: GameState, stateId: String, bizId: String = state.selectedBizId): DomainActionResult {
        if (stateId !in state.unlockedStateIds) {
            return DomainActionResult(state, "Expand into this state on the India Map before constructing a factory there!", changed = false, recordCashDelta = false)
        }
        val region = GameCatalog.indianStates.firstOrNull { it.id == stateId }
            ?: return DomainActionResult(state, "State not found.", changed = false, recordCashDelta = false)
        val tpl = BusinessEngine.getTemplate(bizId)
        val existingCount = state.ownedFactories.count { it.stateId == stateId }
        val cost = max(120_000L, (tpl.setupCost * 0.90).roundToLong().coerceAtMost(900_000L) + (existingCount * 85_000L))
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash to construct a facility in ${region.stateName}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val factory = OwnedFactory(
            id = "fac_${stateId}_${state.ownedFactories.size + 1}",
            name = "${region.stateName} Plant & Fulfillment Hub #${existingCount + 1}",
            stateId = stateId,
            stateName = region.stateName,
            linkedBizId = bizId,
            level = 1,
            automationPct = 40,
            dailyOutputCapacity = 140,
            rawMaterialUnits = 450,
            maxRawMaterialUnits = 650,
            unitCostReductionPct = 6,
            assetBookValue = cost
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FACTORY CAPEX",
            "Built ${factory.name}", "Linked to ${tpl.name} • -6% unit cost & +23 daily capacity",
            -cost, nextCash
        )
        val news = listOf(
            BusinessNewsItem(state.totalDays, "MANUFACTURING", "${state.companyName} commissions ${factory.name} in ${region.stateName}!")
        ) + state.newsFeed
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Factory Built: ${factory.name} (${BusinessEngine.formatINR(cost)}) — cuts unit cost by 6% and expands supply capacity!")
        ) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedFactories = state.ownedFactories + factory,
                    newsFeed = news.take(12),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Constructed ${factory.name}!"
        )
    }

    fun upgradeFactoryAutomation(state: GameState, factoryId: String): DomainActionResult {
        val fac = state.ownedFactories.firstOrNull { it.id == factoryId }
            ?: return DomainActionResult(state, "Factory not found.", changed = false, recordCashDelta = false)
        if (fac.level >= 5) {
            return DomainActionResult(state, "${fac.name} is already at Industry 4.0 Max Level 5!", changed = false, recordCashDelta = false)
        }
        val cost = 95_000L * fac.level.toLong()
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash to upgrade robotics & machinery.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val upgraded = fac.copy(
            level = fac.level + 1,
            automationPct = min(98, fac.automationPct + 14),
            dailyOutputCapacity = fac.dailyOutputCapacity + 70,
            maxRawMaterialUnits = fac.maxRawMaterialUnits + 250,
            rawMaterialUnits = fac.maxRawMaterialUnits + 250,
            unitCostReductionPct = min(16, fac.unitCostReductionPct + 2),
            assetBookValue = fac.assetBookValue + cost
        )
        val updatedList = state.ownedFactories.map { if (it.id == factoryId) upgraded else it }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FACTORY CAPEX",
            "Upgraded ${fac.name} to Lvl ${upgraded.level}",
            "Automation ${upgraded.automationPct}% • -${upgraded.unitCostReductionPct}% unit cost",
            -cost, nextCash
        )
        return DomainActionResult(
            BusinessEngine.recalculatePreview(state.copy(cash = nextCash, ownedFactories = updatedList, cashTransactions = txns)),
            "Upgraded ${fac.name} to Level ${upgraded.level}!"
        )
    }

    fun signProcurementContract(state: GameState, offerId: String): DomainActionResult {
        val offer = GameCatalog.procurementContracts.firstOrNull { it.id == offerId }
            ?: return DomainActionResult(state, "Procurement bid not found.", changed = false, recordCashDelta = false)
        if (state.activeProcurementContracts.any { it.id == offerId }) {
            return DomainActionResult(state, "This procurement contract is already active!", changed = false, recordCashDelta = false)
        }
        if (state.cash < offer.upfrontCommitment) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(offer.upfrontCommitment)} upfront procurement commitment.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - offer.upfrontCommitment
        val active = ActiveProcurementContract(
            id = offer.id,
            supplierName = offer.supplierName,
            materialType = offer.materialType,
            contractType = offer.contractType,
            daysRemaining = offer.durationDays,
            totalDays = offer.durationDays,
            cogsDiscountPct = offer.cogsDiscountPct,
            priceHedgeProtection = offer.priceHedgeProtection
        )
        val toppedFactories = state.ownedFactories.map { f ->
            f.copy(rawMaterialUnits = min(f.maxRawMaterialUnits, f.rawMaterialUnits + offer.rawMaterialBonusUnits))
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "PROCUREMENT",
            "Signed ${offer.contractType}: ${offer.supplierName}",
            "-${offer.cogsDiscountPct}% COGS for ${offer.durationDays}d${if (offer.priceHedgeProtection) " • Commodity Hedge Active" else ""}",
            -offer.upfrontCommitment, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Procurement Contract Signed: ${offer.supplierName} (-${offer.cogsDiscountPct}% direct unit cost for ${offer.durationDays}d)!")
        ) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedFactories = toppedFactories,
                    activeProcurementContracts = state.activeProcurementContracts + active,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Procurement locked (-${offer.cogsDiscountPct}% COGS)!"
        )
    }
}
