package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.roundToLong

object VentureManager {

    fun launchNewBusiness(state: GameState, bizId: String): DomainActionResult {
        if (state.ownedBusinesses.any { it.id == bizId }) {
            return DomainActionResult(state, "You already own this company!", changed = false, recordCashDelta = false)
        }
        val tpl = BusinessEngine.getTemplate(bizId)
        if (state.cash < tpl.setupCost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(tpl.setupCost)} cash to launch ${tpl.name}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - tpl.setupCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "NEW VENTURE",
            "Launched ${tpl.name}", "Initial setup capital & industry infrastructure",
            -tpl.setupCost, nextCash
        )
        val newBiz = OwnedBusiness(
            id = tpl.id,
            udhaarPercent = tpl.defaultUdhaarPct,
            industryOps = IndustryOperationsEngine.ensureDefaults(tpl.id, IndustryOpsState()),
            products = BusinessEngine.defaultProductsForBusiness(tpl.id, 1)
        )
        val initialStock = tpl.baseUnitCost.toLong() * tpl.baseDailyCustomers.toLong() * 2L
        val logs = listOf(LedgerLog(LogType.GOOD, "New Company Launched: ${tpl.name} (${BusinessEngine.formatINR(tpl.setupCost)}).")) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    inventoryValue = state.inventoryValue + initialStock,
                    selectedBizId = tpl.id,
                    ownedBusinesses = state.ownedBusinesses + newBiz,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Launched ${tpl.name}!"
        )
    }

    fun sellBusiness(state: GameState, bizId: String): DomainActionResult {
        if (state.ownedBusinesses.size <= 1) {
            return DomainActionResult(state, "Cannot divest your last remaining operating company!", changed = false, recordCashDelta = false)
        }
        val biz = state.ownedBusinesses.firstOrNull { it.id == bizId }
            ?: return DomainActionResult(state, "Company not found.", changed = false, recordCashDelta = false)
        val tpl = BusinessEngine.getTemplate(biz.id)
        val pnl = biz.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, biz, false)
        val bookValue = (tpl.setupCost * biz.level) + (tpl.setupCost * 0.65 * max(0, biz.branches - 1)).roundToLong()
        val earningsMult = max(0L, pnl.netProfit * 12L)
        val salePrice = max((bookValue * 0.70).roundToLong(), (bookValue * 0.85).roundToLong() + (earningsMult / 3L))
        val nextCash = state.cash + salePrice
        val remaining = state.ownedBusinesses.filterNot { it.id == bizId }
        val nextSelected = if (state.selectedBizId == bizId) remaining.first().id else state.selectedBizId
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "BUSINESS DIVEST",
            "Sold ${tpl.name}", "Divested Lvl ${biz.level} company (${biz.branches} divisions)",
            salePrice, nextCash
        )
        val logs = listOf(LedgerLog(LogType.GOOD, "Company Sold: Divested ${tpl.name} for ${BusinessEngine.formatINR(salePrice)}!")) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    selectedBizId = nextSelected,
                    ownedBusinesses = remaining,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Sold ${tpl.name} for ${BusinessEngine.formatINR(salePrice)}!"
        )
    }

    fun upgradeBusinessCapacity(state: GameState): DomainActionResult {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId }
            ?: return DomainActionResult(state, "No company selected.", changed = false, recordCashDelta = false)
        val tpl = BusinessEngine.getTemplate(biz.id)
        val cost = (tpl.setupCost * 0.65 * biz.level).roundToLong()
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash to upgrade.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "SHOP UPGRADE",
            "Upgraded ${tpl.name} to Level ${biz.level + 1}", "Higher capacity & revenue scale",
            -cost, nextCash
        )
        val updated = state.ownedBusinesses.map { if (it.id == biz.id) it.copy(level = it.level + 1) else it }
        return DomainActionResult(
            BusinessEngine.recalculatePreview(state.copy(cash = nextCash, ownedBusinesses = updated, cashTransactions = txns)),
            "Upgraded to Level ${biz.level + 1}!"
        )
    }

    fun openNewBranch(state: GameState): DomainActionResult {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId }
            ?: return DomainActionResult(state, "No company selected.", changed = false, recordCashDelta = false)
        val tpl = BusinessEngine.getTemplate(biz.id)
        val branchCost = (tpl.setupCost * 0.85 * biz.branches).roundToLong()
        if (state.cash < branchCost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(branchCost)} cash to open Division #${biz.branches + 1}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - branchCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "NEW BRANCH",
            "Opened Division #${biz.branches + 1} (${tpl.name})", "Expanded operating footprint",
            -branchCost, nextCash
        )
        val updated = state.ownedBusinesses.map { b ->
            if (b.id == biz.id) {
                val nextBranches = b.branches + 1
                val ensured = BusinessEngine.ensureProducts(b)
                val scaledProducts = ensured.products.map { p ->
                    val baseMax = max(1, p.maxStock / max(1, b.branches))
                    val newMax = baseMax * nextBranches
                    p.copy(
                        maxStock = newMax,
                        stockUnits = minOf(newMax, p.stockUnits + (baseMax * 3 / 4))
                    )
                }
                ensured.copy(branches = nextBranches, products = scaledProducts)
            } else b
        }
        return DomainActionResult(
            BusinessEngine.recalculatePreview(state.copy(cash = nextCash, ownedBusinesses = updated, cashTransactions = txns)),
            "Division #${biz.branches + 1} opened!"
        )
    }
}
