package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

data class DomainActionResult(
    val nextState: GameState,
    val message: String,
    val changed: Boolean = true,
    val recordCashDelta: Boolean = true
)

object OperationsManager {

    fun researchPatent(state: GameState, patentId: String): DomainActionResult {
        if (patentId in state.unlockedPatentIds) {
            return DomainActionResult(state, "Patent IP already owned!", changed = false, recordCashDelta = false)
        }
        val pat = GameCatalog.patentCatalog.firstOrNull { it.id == patentId }
            ?: return DomainActionResult(state, "Patent not found.", changed = false, recordCashDelta = false)
        if (state.cash < pat.researchCost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(pat.researchCost)} cash to fund R&D for ${pat.name}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - pat.researchCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "R&D PATENT",
            "Patented: ${pat.name}", "-${pat.costReductionPct}% cost • +${pat.demandBoostPct}% demand • Moat +${pat.moatStrength}",
            -pat.researchCost, nextCash
        )
        val news = listOf(
            BusinessNewsItem(state.totalDays, "R&D IP", "${state.companyName} secures proprietary patent: ${pat.name}!")
        ) + state.newsFeed
        val logs = listOf(
            LedgerLog(LogType.GOOD, "R&D Patent Granted: ${pat.name} (-${pat.costReductionPct}% unit cost, +${pat.demandBoostPct}% demand, Intangible Value +${BusinessEngine.formatINR(pat.assetValuation)})!")
        ) + state.logs
        val updated = BusinessEngine.recalculatePreview(
            state.copy(
                cash = nextCash,
                unlockedPatentIds = state.unlockedPatentIds + patentId,
                founder = state.founder.copy(reputation = min(100, state.founder.reputation + 6)),
                newsFeed = news.take(12),
                cashTransactions = txns,
                logs = logs.take(55)
            )
        )
        return DomainActionResult(updated, "Patent Secured: ${pat.name}!")
    }

    fun resolveComplaints(state: GameState): DomainActionResult {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId }
            ?: return DomainActionResult(state, "No active company selected.", changed = false, recordCashDelta = false)
        if (biz.openComplaints <= 0) {
            return DomainActionResult(state, "No open client complaints right now!", changed = false, recordCashDelta = false)
        }
        val fee = biz.openComplaints * 600L
        if (state.cash < fee) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(fee)} cash to issue goodwill credits.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - fee
        val updatedBiz = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(
                openComplaints = 0,
                rating = (it.rating + 0.12).coerceIn(2.50, 5.00),
                customerLoyaltyScore = min(100, it.customerLoyaltyScore + 5)
            ) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "CLIENT SUPPORT",
            "Resolved ${biz.openComplaints} Client Complaints", "Issued goodwill credits (+0.12★ & +5 Loyalty)",
            -fee, nextCash
        )
        val updated = BusinessEngine.recalculatePreview(
            state.copy(cash = nextCash, ownedBusinesses = updatedBiz, cashTransactions = txns)
        )
        return DomainActionResult(updated, "All client complaints resolved (+5 Loyalty)!")
    }

    fun selectSupplier(state: GameState, supplierId: String): DomainActionResult {
        val sup = BusinessEngine.getSupplierPartner(supplierId)
        val updated = state.ownedBusinesses.map { biz ->
            if (biz.id == state.selectedBizId) biz.copy(selectedSupplierId = sup.id) else biz
        }
        return DomainActionResult(
            BusinessEngine.recalculatePreview(state.copy(ownedBusinesses = updated)),
            "Supplier switched to ${sup.name}!",
            changed = true,
            recordCashDelta = false
        )
    }

    fun restockProduct(state: GameState, skuId: String): DomainActionResult {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId }
            ?: return DomainActionResult(state, "No company selected.", changed = false, recordCashDelta = false)
        val ensured = BusinessEngine.ensureProducts(biz)
        val prod = ensured.products.firstOrNull { it.skuId == skuId }
            ?: return DomainActionResult(state, "Service line not found.", changed = false, recordCashDelta = false)
        val missing = max(0, prod.maxStock - prod.stockUnits)
        if (missing <= 0) {
            return DomainActionResult(state, "${prod.name} is already at 100% capacity!", changed = false, recordCashDelta = false)
        }
        val cost = missing.toLong() * prod.unitCost.toLong()
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash to refill ${prod.name}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val updatedProds = ensured.products.map {
            if (it.skuId == skuId) it.copy(stockUnits = it.maxStock) else it
        }
        val updatedBiz = state.ownedBusinesses.map {
            if (it.id == biz.id) ensured.copy(products = updatedProds) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "PRODUCT RESTOCK",
            "Refilled ${prod.name} (+$missing units)", "Restored capacity to ${prod.maxStock} units",
            -cost, nextCash
        )
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    inventoryValue = state.inventoryValue + cost,
                    ownedBusinesses = updatedBiz,
                    cashTransactions = txns
                )
            ),
            "Refilled ${prod.name} (+$missing units)!"
        )
    }
}
