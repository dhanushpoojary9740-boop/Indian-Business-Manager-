package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

object FinanceManager {

    fun launchIpo(state: GameState, isMainboard: Boolean): DomainActionResult {
        if (state.ipoState.isListed) {
            return DomainActionResult(state, "Your conglomerate is already listed on the stock exchange!", changed = false, recordCashDelta = false)
        }
        val netWorth = BusinessEngine.getNetWorth(state)
        val minRequiredNw = if (isMainboard) 5_000_000L else 1_500_000L
        val tierName = if (isMainboard) "NSE / BSE Mainboard" else "NSE Emerge SME"
        if (netWorth < minRequiredNw) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(minRequiredNw)} Net Worth for $tierName IPO!", changed = false, recordCashDelta = false)
        }
        val compliance = BusinessEngine.getComplianceScore(state)
        val minComp = if (isMainboard) 75 else 55
        if (compliance < minComp) {
            return DomainActionResult(state, "Need at least $minComp% Governance Compliance for IPO!", changed = false, recordCashDelta = false)
        }

        val subscriptionMult = EconomyEngine.calculateIpoSubscriptionMultiple(state)
        val demandPop = (0.85 + (subscriptionMult * 0.12)).coerceIn(0.85, 1.55)
        val baseSharePrice = max(85.0, (netWorth / 100_000.0) * (if (isMainboard) 1.35 else 1.20) * demandPop)
        val newSharesIssued = 25_000L
        val ipoProceeds = (newSharesIssued * baseSharePrice * 0.96).roundToLong()
        val ticker = BusinessEngine.generateTickerSymbol(state.companyName)
        val instPct = (10.0 + (subscriptionMult * 2.5)).coerceIn(8.0, 20.0)
        val nextCash = state.cash + ipoProceeds

        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "IPO PROCEEDS",
            "IPO Listing: $ticker (${String.format(Locale.US, "%.1fx", subscriptionMult)} Subscribed)",
            "$tierName • Institutional stake ${String.format(Locale.US, "%.1f%%", instPct)}",
            ipoProceeds, nextCash
        )
        val nextIpo = IpoState(
            isListed = true,
            exchangeTier = tierName,
            tickerSymbol = ticker,
            sharePrice = baseSharePrice,
            previousSharePrice = baseSharePrice,
            totalShares = 125_000L,
            promoterOwnershipPct = 80.0,
            institutionalOwnershipPct = instPct,
            ipoSubscriptionMultiple = subscriptionMult
        )
        val nextCibil = (state.cibilScore + 25).coerceIn(300, 900)
        val news = listOf(
            BusinessNewsItem(
                state.totalDays,
                "DALAL STREET",
                "${state.companyName} ($ticker) lists on $tierName at ${String.format(Locale.US, "%.1fx", subscriptionMult)} subscription!"
            )
        ) + state.newsFeed
        val logs = listOf(
            LedgerLog(
                LogType.GOOD,
                "IPO LISTED! $ticker (${String.format(Locale.US, "%.1fx", subscriptionMult)} subscribed) joined $tierName @ ${BusinessEngine.formatPrice(baseSharePrice)} — Raised +${BusinessEngine.formatINR(ipoProceeds)}!"
            )
        ) + state.logs

        val updated = state.copy(
            cash = nextCash,
            shareCapitalPaidIn = state.shareCapitalPaidIn + ipoProceeds,
            ipoState = nextIpo,
            ipoPriceHistory = listOf(baseSharePrice, baseSharePrice),
            cibilScore = nextCibil,
            loanInterestRate = if (state.totalDebt == 0L) BusinessEngine.getEffectiveLoanRate(state.copy(cibilScore = nextCibil)) else state.loanInterestRate,
            founder = state.founder.copy(reputation = min(100, state.founder.reputation + 15)),
            newsFeed = news.take(12),
            cashTransactions = txns,
            logs = logs.take(55)
        )
        val withCapTable = CorporateManager.applyIpoToCapTable(updated, newSharesIssued, instPct)
        return DomainActionResult(withCapTable, "IPO Listed ($ticker • ${String.format(Locale.US, "%.1fx", subscriptionMult)} subscribed)!")
    }

    fun investInFamilyOffice(state: GameState, fundId: String): DomainActionResult {
        val offering = GameCatalog.familyOfficeOfferings.firstOrNull { it.first == fundId }
            ?: return DomainActionResult(state, "Family Office fund not found.", changed = false, recordCashDelta = false)
        val (_, label, pair) = offering
        val (amount, dailyYield) = pair
        if (state.cash < amount) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(amount)} cash to allocate to $label.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - amount
        val existing = state.familyOfficeAssets.firstOrNull { it.id == fundId }
        val updatedAssets = if (existing == null) {
            state.familyOfficeAssets + FamilyOfficeAsset(
                id = fundId,
                name = label,
                riskTag = if (dailyYield >= 0.0004) "GROWTH" else "CORE",
                principalInvested = amount,
                currentValue = amount,
                dailyYieldRate = dailyYield
            )
        } else {
            state.familyOfficeAssets.map {
                if (it.id == fundId) it.copy(
                    principalInvested = it.principalInvested + amount,
                    currentValue = it.currentValue + amount
                ) else it
            }
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FAMILY OFFICE",
            "Allocated to $label", "Long-term compounding founder legacy vehicle",
            -amount, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Family Office: Invested ${BusinessEngine.formatINR(amount)} into $label.")
        ) + state.logs
        return DomainActionResult(
            state.copy(
                cash = nextCash,
                familyOfficeAssets = updatedAssets,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            "Allocated ${BusinessEngine.formatINR(amount)} to Family Office!"
        )
    }

    fun redeemFamilyOfficeAsset(state: GameState, fundId: String): DomainActionResult {
        val asset = state.familyOfficeAssets.firstOrNull { it.id == fundId }
            ?: return DomainActionResult(state, "Asset not found.", changed = false, recordCashDelta = false)
        val nextCash = state.cash + asset.currentValue
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FAMILY OFFICE",
            "Redeemed ${asset.name}", "Transferred legacy portfolio value back to bank",
            asset.currentValue, nextCash
        )
        return DomainActionResult(
            state.copy(
                cash = nextCash,
                familyOfficeAssets = state.familyOfficeAssets.filterNot { it.id == fundId },
                cashTransactions = txns
            ),
            "Redeemed ${BusinessEngine.formatINR(asset.currentValue)}!"
        )
    }

    fun refinanceLoans(state: GameState): DomainActionResult {
        val quote = AccountingEngine.getRefinanceQuote(state)
        if (!quote.canRefinance) {
            return DomainActionResult(state, "Your loan rate is already optimal or no active debt.", changed = false, recordCashDelta = false)
        }
        if (state.cash < quote.processingFee) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(quote.processingFee)} processing fee to refinance.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - quote.processingFee
        val newRatePct = String.format(Locale.US, "%.2f%%", quote.newRate * 100.0)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "LOAN REFINANCE",
            "Refinanced Debt to $newRatePct", "Est. annual savings ${BusinessEngine.formatINR(quote.annualInterestSavings)}",
            -quote.processingFee, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Debt Refinanced to $newRatePct p.a. (saving ~${BusinessEngine.formatINR(quote.annualInterestSavings)}/yr)!")
        ) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    loanInterestRate = quote.newRate,
                    activeLoans = state.activeLoans.map { ln ->
                        if (ln.status == "ACTIVE") {
                            val newEmi = max(1_000L, ((ln.outstandingPrincipal / max(1, ln.remainingInstallments).toDouble()) + (ln.outstandingPrincipal * quote.newRate / 12.0)).roundToLong())
                            ln.copy(annualInterestRate = quote.newRate, emiAmount = newEmi)
                        } else ln
                    },
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Refinanced corporate debt to $newRatePct!"
        )
    }

    fun remitGstLiabilityManually(state: GameState): DomainActionResult {
        val owed = state.gstLiabilityPayable
        if (owed <= 0L) {
            return DomainActionResult(state, "No accrued GST liability due right now!", changed = false, recordCashDelta = false)
        }
        val pay = min(owed, max(0L, state.cash))
        if (pay <= 0L) {
            return DomainActionResult(state, "Insufficient cash to remit GST liability.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - pay
        val nextCibil = (state.cibilScore + 3).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "GST REMITTANCE",
            "GSTR-3B Liability Settled", "Cleared accrued GST tax liability ledger (+3 CIBIL)",
            -pay, nextCash
        )
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    gstLiabilityPayable = max(0L, owed - pay),
                    cibilScore = nextCibil,
                    cashTransactions = txns,
                    logs = (listOf(LedgerLog(LogType.GOOD, "GST Portal Remittance: Settled ${BusinessEngine.formatINR(pay)} GST liability (+3 CIBIL).")) + state.logs).take(55)
                )
            ),
            "Remitted ${BusinessEngine.formatINR(pay)} GST Liability!"
        )
    }

    fun closeEquityPartnerRound(state: GameState, roundId: String): DomainActionResult {
        val rd = GameCatalog.equityPartnerRounds.firstOrNull { it.id == roundId }
            ?: return DomainActionResult(state, "Investor round not found.", changed = false, recordCashDelta = false)
        if (roundId in state.completedPartnerRoundIds) {
            return DomainActionResult(state, "You already closed ${rd.investorName}.", changed = false, recordCashDelta = false)
        }
        val nw = BusinessEngine.getNetWorth(state)
        if (nw < rd.minNetWorth) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(rd.minNetWorth)} Net Worth for ${rd.investorName}.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash + rd.capitalInjection
        val nextCibil = (state.cibilScore + rd.cibilBoost).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "PARTNER CAPITAL",
            "Equity Round: ${rd.investorName}", "${rd.focusTag} • Paid-in Capital +${BusinessEngine.formatINR(rd.capitalInjection)} • +${rd.cibilBoost} CIBIL",
            rd.capitalInjection, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Partner Capital Raised: +${BusinessEngine.formatINR(rd.capitalInjection)} from ${rd.investorName} (added to Share Capital & Cap Table, +${rd.cibilBoost} CIBIL).")
        ) + state.logs
        val baseUpdated = state.copy(
            cash = nextCash,
            shareCapitalPaidIn = state.shareCapitalPaidIn + rd.capitalInjection,
            cibilScore = nextCibil,
            loanInterestRate = if (state.totalDebt == 0L) BusinessEngine.getEffectiveLoanRate(state.copy(cibilScore = nextCibil)) else state.loanInterestRate,
            founder = state.founder.copy(
                stress = max(0, state.founder.stress - rd.stressRelief),
                reputation = min(100, state.founder.reputation + 4)
            ),
            completedPartnerRoundIds = state.completedPartnerRoundIds + roundId,
            cashTransactions = txns,
            logs = logs.take(55)
        )
        val withCap = CorporateManager.applyPartnerRoundToCapTable(baseUpdated, rd)
        return DomainActionResult(
            BusinessEngine.recalculatePreview(withCap),
            "Raised +${BusinessEngine.formatINR(rd.capitalInjection)} from ${rd.investorName}!"
        )
    }

    fun originateLoan(state: GameState, amount: Long, lenderName: String = "HDFC Corporate Term Loan", tenureMonths: Int = 12): DomainActionResult {
        val maxLimit = max(50_000L, (BusinessEngine.getNetWorth(state) * 1.4).roundToLong())
        if (state.totalDebt + amount > maxLimit) {
            return DomainActionResult(state, "Bank loan limit is ${BusinessEngine.formatINR(maxLimit)} based on your Net Worth.", changed = false, recordCashDelta = false)
        }
        val newLoanRate = BusinessEngine.getEffectiveLoanRate(state)
        val blendedRate = if (state.totalDebt > 0L) {
            ((state.totalDebt * state.loanInterestRate) + (amount * newLoanRate)) / (state.totalDebt + amount).toDouble()
        } else {
            newLoanRate
        }
        val emi = max(1_000L, ((amount / tenureMonths.toDouble()) + (amount * newLoanRate / 12.0)).roundToLong())
        val loan = LoanRecord(
            id = "loan_${state.totalDays}_${state.activeLoans.size + 1}",
            lenderName = lenderName,
            originalPrincipal = amount,
            outstandingPrincipal = amount,
            annualInterestRate = newLoanRate,
            emiAmount = emi,
            startDay = state.totalDays,
            maturityDay = state.totalDays + (tenureMonths * 30L),
            remainingInstallments = tenureMonths,
            collateralNote = if (amount >= 250_000L) "Corporate Assets & Receivables Charge" else "Unsecured MSME Mudra Line",
            status = "ACTIVE"
        )
        val ratePctText = String.format(Locale.US, "%.2f%%", newLoanRate * 100.0)
        val nextCibil = (state.cibilScore - 4).coerceIn(300, 900)
        val nextCash = state.cash + amount
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "BANK LOAN",
            "Disbursed $lenderName (${BusinessEngine.formatINR(amount)})",
            "Rate $ratePctText p.a. • EMI ${BusinessEngine.formatINR(emi)}/mo (${tenureMonths}m)",
            amount, nextCash
        )
        val logs = listOf(LedgerLog(LogType.WARN, "Took $lenderName of ${BusinessEngine.formatINR(amount)} @ $ratePctText (EMI ${BusinessEngine.formatINR(emi)}/mo).")) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    totalDebt = state.totalDebt + amount,
                    activeLoans = state.activeLoans + loan,
                    cibilScore = nextCibil,
                    loanInterestRate = blendedRate,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Disbursed ${BusinessEngine.formatINR(amount)} @ $ratePctText!"
        )
    }

    fun repayLoans(state: GameState, amount: Long): DomainActionResult {
        val pay = minOf(amount, state.totalDebt, max(0L, state.cash))
        if (pay <= 0L) {
            return DomainActionResult(state, "Not enough cash or no active loan.", changed = false, recordCashDelta = false)
        }
        var remToApply = pay
        val updatedLoans = state.activeLoans.mapNotNull { ln ->
            if (remToApply <= 0L || ln.status != "ACTIVE") {
                ln
            } else {
                val applied = min(ln.outstandingPrincipal, remToApply)
                remToApply -= applied
                val left = ln.outstandingPrincipal - applied
                if (left <= 0L) null else ln.copy(outstandingPrincipal = left)
            }
        }
        val remaining = max(0L, state.totalDebt - pay)
        val cibilBoost = if (remaining == 0L) 16 else 7
        val nextCibil = (state.cibilScore + cibilBoost).coerceIn(300, 900)
        val nextCash = state.cash - pay
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "LOAN REPAY",
            "Repaid Bank Loan Principal", "+$cibilBoost CIBIL credit score boost",
            -pay, nextCash
        )
        val logs = listOf(LedgerLog(LogType.GOOD, "Repaid ${BusinessEngine.formatINR(pay)} of bank loan (+$cibilBoost CIBIL score).")) + state.logs
        val nextRate = if (remaining == 0L) BusinessEngine.getEffectiveLoanRate(state.copy(cibilScore = nextCibil)) else state.loanInterestRate
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    totalDebt = remaining,
                    activeLoans = updatedLoans,
                    cibilScore = nextCibil,
                    loanInterestRate = nextRate,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Repaid ${BusinessEngine.formatINR(pay)} (+$cibilBoost CIBIL)!"
        )
    }

    fun fileInsuranceClaim(state: GameState, policyId: String, incidentTitle: String, lossAmount: Long): DomainActionResult {
        if (policyId !in state.activeInsuranceIds) {
            return DomainActionResult(state, "Activate this insurance policy before filing a claim.", changed = false, recordCashDelta = false)
        }
        val policy = GameCatalog.insurancePolicies.firstOrNull { it.id == policyId }
            ?: return DomainActionResult(state, "Policy not found.", changed = false, recordCashDelta = false)
        val recentSame = state.insuranceClaims.firstOrNull { it.policyId == policyId && (state.totalDays - it.dayFiled) < 14L }
        if (recentSame != null) {
            return DomainActionResult(state, "Policy claim cooldown active (${14L - (state.totalDays - recentSame.dayFiled)}d remaining).", changed = false, recordCashDelta = false)
        }
        val deductible = max(2_500L, (policy.maxClaimPayout * 0.10).roundToLong())
        val coveredLoss = min(lossAmount, policy.maxClaimPayout)
        val approvedPayout = max(0L, coveredLoss - deductible)
        if (approvedPayout <= 0L) {
            return DomainActionResult(state, "Loss (${BusinessEngine.formatINR(lossAmount)}) is below policy deductible (${BusinessEngine.formatINR(deductible)}).", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash + approvedPayout
        val claim = InsuranceClaimRecord(
            id = "clm_${state.totalDays}_${state.insuranceClaims.size + 1}",
            policyId = policyId,
            policyName = policy.name,
            dayFiled = state.totalDays,
            incidentTitle = incidentTitle,
            lossAmount = lossAmount,
            deductible = deductible,
            approvedPayout = approvedPayout,
            status = "SETTLED"
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "INSURANCE CLAIM",
            "Claim Settled: ${policy.name}",
            "$incidentTitle • Deductible ${BusinessEngine.formatINR(deductible)} • Net Payout +${BusinessEngine.formatINR(approvedPayout)}",
            approvedPayout, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Insurance Claim Settled (${policy.name}): +${BusinessEngine.formatINR(approvedPayout)} credited after ${BusinessEngine.formatINR(deductible)} deductible.")
        ) + state.logs
        return DomainActionResult(
            state.copy(
                cash = nextCash,
                insuranceClaims = (listOf(claim) + state.insuranceClaims).take(25),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            "Insurance Claim Settled: +${BusinessEngine.formatINR(approvedPayout)}!"
        )
    }

    fun toggleInsurancePolicy(state: GameState, policyId: String): DomainActionResult {
        val policy = GameCatalog.insurancePolicies.firstOrNull { it.id == policyId }
            ?: return DomainActionResult(state, "Policy not found.", changed = false, recordCashDelta = false)
        val isActive = policyId in state.activeInsuranceIds
        if (isActive) {
            val logs = listOf(LedgerLog(LogType.GOOD, "Cancelled ${policy.name}.")) + state.logs
            return DomainActionResult(
                BusinessEngine.recalculatePreview(
                    state.copy(
                        activeInsuranceIds = state.activeInsuranceIds - policyId,
                        logs = logs.take(55)
                    )
                ),
                "Policy cancelled",
                changed = true,
                recordCashDelta = false
            )
        }
        val premium = policy.monthlyPremium
        if (state.cash < premium) {
            return DomainActionResult(
                state,
                "Need ${BusinessEngine.formatINR(premium)} cash to pay initial monthly premium for ${policy.name}.",
                changed = false,
                recordCashDelta = false
            )
        }
        val nextCash = state.cash - premium
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "INSURANCE",
            "Activated ${policy.name}",
            "Initial 30-day policy premium (${policy.coverageTag})",
            -premium, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Activated ${policy.name} (paid initial ${BusinessEngine.formatINR(premium)} premium).")
        ) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    activeInsuranceIds = state.activeInsuranceIds + policyId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Policy active (-${BusinessEngine.formatINR(premium)} premium)!",
            changed = true,
            recordCashDelta = true
        )
    }
}
