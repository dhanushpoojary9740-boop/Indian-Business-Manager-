package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.roundToLong

object TreasuryManager {

    fun launchTradeContract(state: GameState, offerId: String): DomainActionResult {
        val offer = GameCatalog.tradeContractOffers.firstOrNull { it.id == offerId }
            ?: return DomainActionResult(state, "Trade contract not found.", changed = false, recordCashDelta = false)
        if (state.activeTradeContracts.any { it.id == offerId }) {
            return DomainActionResult(state, "This international shipment is already in transit!", changed = false, recordCashDelta = false)
        }
        val customs = (offer.capitalRequired * (offer.customsDutyPct / 100.0)).roundToLong()
        val totalOutlay = offer.capitalRequired + customs
        if (state.cash < totalOutlay) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(totalOutlay)} (incl. customs duty) to launch trade shipment.", changed = false, recordCashDelta = false)
        }
        val fxShift = (state.macroEconomy.usdInrRate - 84.50) / 84.50
        val effectiveReturn = (offer.baseReturnPct / 100.0) + (fxShift * offer.fxSensitivity)
        val expectedPayout = (offer.capitalRequired * (1.0 + effectiveReturn.coerceIn(0.02, 0.45))).roundToLong()
        val nextCash = state.cash - totalOutlay
        val active = TradeContractActive(
            id = offer.id,
            direction = offer.direction,
            partnerCountry = offer.partnerCountry,
            commodityLabel = offer.commodityLabel,
            capitalCommitted = offer.capitalRequired,
            customsDutyPaid = customs,
            daysRemaining = offer.durationDays,
            totalDays = offer.durationDays,
            expectedPayout = expectedPayout,
            fxSensitivity = offer.fxSensitivity
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "INTL TRADE",
            "${offer.direction}: ${offer.commodityLabel}",
            "${offer.partnerCountry} • Duty ${BusinessEngine.formatINR(customs)} • Est. payout ${BusinessEngine.formatINR(expectedPayout)} in ${offer.durationDays}d",
            -totalOutlay, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "International Trade [${offer.direction}]: Dispatched ${offer.commodityLabel} (${offer.partnerCountry}), maturing in ${offer.durationDays}d.")
        ) + state.logs
        return DomainActionResult(
            state.copy(
                cash = nextCash,
                activeTradeContracts = state.activeTradeContracts + active,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            "${offer.direction} shipment dispatched (${offer.durationDays}d)!"
        )
    }

    fun investInVcStartup(state: GameState, startupId: String): DomainActionResult {
        val offer = GameCatalog.vcStartupOffers.firstOrNull { it.id == startupId }
            ?: return DomainActionResult(state, "Startup not found.", changed = false, recordCashDelta = false)
        if (state.vcPortfolio.any { it.id == startupId && it.status == "ACTIVE" }) {
            return DomainActionResult(state, "You already hold a VC equity stake in ${offer.startupName}!", changed = false, recordCashDelta = false)
        }
        if (state.cash < offer.ticketSize) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(offer.ticketSize)} cash to lead seed round in ${offer.startupName}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - offer.ticketSize
        val inv = VentureInvestment(
            id = offer.id,
            startupName = offer.startupName,
            sector = offer.sector,
            investedAmount = offer.ticketSize,
            currentValuation = offer.ticketSize,
            daysHeld = 0,
            status = "ACTIVE"
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "VC INVEST",
            "VC Seed Round: ${offer.startupName}", "${offer.sector} equity stake",
            -offer.ticketSize, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Venture Capital: Invested ${BusinessEngine.formatINR(offer.ticketSize)} into ${offer.startupName} (${offer.sector}).")
        ) + state.logs
        return DomainActionResult(
            state.copy(
                cash = nextCash,
                vcPortfolio = state.vcPortfolio.filterNot { it.id == startupId } + inv,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            "Backed ${offer.startupName}!"
        )
    }

    fun exitVcStartup(state: GameState, startupId: String): DomainActionResult {
        val inv = state.vcPortfolio.firstOrNull { it.id == startupId && it.status == "ACTIVE" }
            ?: return DomainActionResult(state, "Active VC stake not found.", changed = false, recordCashDelta = false)
        val nextCash = state.cash + inv.currentValuation
        val gain = inv.currentValuation - inv.investedAmount
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "VC EXIT",
            "VC Exit: ${inv.startupName}", "Realized ${if (gain >= 0) "+" else ""}${BusinessEngine.formatINR(gain)} net gain",
            inv.currentValuation, nextCash
        )
        return DomainActionResult(
            state.copy(
                cash = nextCash,
                vcPortfolio = state.vcPortfolio.filterNot { it.id == startupId },
                cashTransactions = txns,
                logs = (listOf(LedgerLog(LogType.GOOD, "VC Exit: Sold ${inv.startupName} stake for ${BusinessEngine.formatINR(inv.currentValuation)}!")) + state.logs).take(55)
            ),
            "Exited ${inv.startupName} for ${BusinessEngine.formatINR(inv.currentValuation)}!"
        )
    }

    fun bidGovtTender(state: GameState, tenderId: String): DomainActionResult {
        if (tenderId in state.completedTenderIds) {
            return DomainActionResult(state, "Already won and executed this Government Tender!", changed = false, recordCashDelta = false)
        }
        val ten = GameCatalog.govtTenders.firstOrNull { it.id == tenderId }
            ?: return DomainActionResult(state, "Tender not found.", changed = false, recordCashDelta = false)
        val comp = BusinessEngine.getComplianceScore(state)
        if (comp < ten.minComplianceScore) {
            return DomainActionResult(state, "Requires ${ten.minComplianceScore}% Governance Compliance to qualify.", changed = false, recordCashDelta = false)
        }
        if (BusinessEngine.getNetWorth(state) < ten.minNetWorth) {
            return DomainActionResult(state, "Requires ${BusinessEngine.formatINR(ten.minNetWorth)} Net Worth to bid.", changed = false, recordCashDelta = false)
        }
        if (state.cash < ten.bidBondCost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(ten.bidBondCost)} bid bond cash.", changed = false, recordCashDelta = false)
        }
        val netGain = ten.contractPayout - ten.bidBondCost
        val nextCash = state.cash + netGain
        val nextCibil = (state.cibilScore + ten.cibilGain).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "GOVT TENDER",
            "Won Tender: ${ten.title}", "${ten.ministry} • Net +${BusinessEngine.formatINR(netGain)}",
            netGain, nextCash
        )
        val news = listOf(
            BusinessNewsItem(state.totalDays, "GOVT TENDER", "${state.companyName} wins ${ten.ministry} contract: ${ten.title}!")
        ) + state.newsFeed
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    cibilScore = nextCibil,
                    completedTenderIds = state.completedTenderIds + tenderId,
                    founder = state.founder.copy(reputation = kotlin.math.min(100, state.founder.reputation + ten.repGain)),
                    newsFeed = news.take(12),
                    cashTransactions = txns,
                    logs = (listOf(LedgerLog(LogType.GOOD, "Government Tender Won: ${ten.title} (+${BusinessEngine.formatINR(netGain)} net, +${ten.cibilGain} CIBIL)!")) + state.logs).take(55)
                )
            ),
            "Won Govt Tender (+${BusinessEngine.formatINR(netGain)})!"
        )
    }

    fun updatePlannedCapex(state: GameState, capexReserve: Long): DomainActionResult {
        val clean = max(0L, capexReserve)
        return DomainActionResult(
            state.copy(plannedCapexReserve = clean),
            "Updated 90-day planned CapEx budget to ${BusinessEngine.formatINR(clean)}.",
            changed = true,
            recordCashDelta = false
        )
    }
}
