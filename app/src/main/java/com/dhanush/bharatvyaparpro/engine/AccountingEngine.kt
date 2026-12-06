package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

object AccountingEngine {

    fun calculateBalanceSheet(state: GameState): BalanceSheetSnapshot {
        val fixedNet = BusinessEngine.getFixedAssetsNetValue(state)
        val hubsAndStocks =
            BusinessEngine.getCityAssetValue(state) +
            BusinessEngine.getWorldZoneAssetValue(state) +
            BusinessEngine.getSubsidiaryAssetValue(state) +
            BusinessEngine.getRealEstateTotalValue(state) +
            BusinessEngine.getTreasuryPortfolioValue(state) +
            BusinessEngine.getFixedDepositTotalValue(state) +
            state.founder.personalAssetsValue
        val totalAssets = state.cash + state.udhaarReceivable + state.inventoryValue + fixedNet + hubsAndStocks
        val totalLiabilities = state.totalDebt + state.supplierPayable + BusinessEngine.getTotalSupplierCreditOwed(state)
        val ownerEquity = totalAssets - totalLiabilities

        return BalanceSheetSnapshot(
            bankCash = state.cash,
            customerUdhaar = state.udhaarReceivable,
            inventoryOnHand = state.inventoryValue,
            fixedAssetsNet = fixedNet,
            cityHubsAndStocks = hubsAndStocks,
            totalAssets = totalAssets,
            bankLoans = state.totalDebt,
            supplierPayables = state.supplierPayable,
            totalLiabilities = totalLiabilities,
            ownerNetEquity = ownerEquity
        )
    }

    fun forecastCashFlow(state: GameState): CashFlowForecast {
        val weeklyOpsCash = state.ownedBusinesses.sumOf { biz ->
            val pnl = biz.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, biz, applyVariance = false)
            pnl.netProfit + pnl.equipmentDepreciation
        }
        val dailyOps = (weeklyOpsCash / 7.0).roundToLong()
        val dailyPassive =
            BusinessEngine.getRealEstateDailyRent(state) +
            BusinessEngine.getWorldZoneDailyPayout(state) +
            BusinessEngine.getSubsidiaryDailyIncome(state) +
            BusinessEngine.getFranchiseDailyRoyalty(state) +
            state.activeContracts.sumOf { it.dailyPayout }
        val dailyOverhead =
            ((BusinessEngine.getExecutiveWeeklyPayroll(state) + BusinessEngine.getDepartmentWeeklyBudget(state)) / 7.0).roundToLong() +
            320L
        val dailyNet = dailyOps + dailyPassive - dailyOverhead

        val runway = if (dailyNet >= 0L) {
            999
        } else {
            val burn = max(1L, -dailyNet)
            if (state.cash <= 0L) 0 else min(999, (state.cash / burn).toInt())
        }

        return CashFlowForecast(
            dailyNetCashflow = dailyNet,
            projected30dCash = state.cash + (dailyNet * 30L),
            projected60dCash = state.cash + (dailyNet * 60L),
            projected90dCash = state.cash + (dailyNet * 90L),
            runwayDays = runway
        )
    }

    fun evaluateFinancialRisk(state: GameState): FinancialRiskSnapshot {
        val bs = calculateBalanceSheet(state)
        val equity = bs.ownerNetEquity
        val debtToEquity = if (equity > 0L) bs.totalLiabilities.toDouble() / equity.toDouble() else 9.99

        val currentAssets = max(0L, bs.bankCash) + bs.customerUdhaar + bs.inventoryOnHand
        val currentLiabilities = max(1L, bs.supplierPayables + BusinessEngine.getTotalSupplierCreditOwed(state) + (bs.bankLoans / 12L))
        val currentRatio = currentAssets.toDouble() / currentLiabilities.toDouble()

        val weeklyEbitda = state.ownedBusinesses.sumOf { biz ->
            (biz.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, biz, applyVariance = false)).ebitda
        }
        val weeklyInterest = max(1L, (state.totalDebt * (state.loanInterestRate / 52.0)).roundToLong())
        val interestCoverage = if (state.totalDebt <= 0L) 99.0 else (weeklyEbitda.toDouble() / weeklyInterest.toDouble()).coerceIn(-10.0, 99.0)

        val isInsolvency = equity < 0L || (state.cash < -25_000L && debtToEquity > 2.5)
        val status = when {
            isInsolvency -> "INSOLVENCY RISK"
            state.cash < 10_000L || currentRatio < 1.0 -> "LIQUIDITY TIGHT"
            debtToEquity > 1.5 || interestCoverage < 2.0 -> "HIGH LEVERAGE"
            else -> "FORTRESS HEALTHY"
        }
        val note = when (status) {
            "INSOLVENCY RISK" -> "Urgent: Liabilities outweigh safe liquidity. Cut budgets, collect A/R, or sell non-core assets."
            "LIQUIDITY TIGHT" -> "Short-term cash buffer is thin. Keep at least 15 days of cash runway before expanding."
            "HIGH LEVERAGE" -> "Debt load is elevated. Consider refinancing debt or prepaying principal to boost CIBIL."
            else -> "Strong balance sheet and healthy liquidity coverage for expansion or acquisitions."
        }
        return FinancialRiskSnapshot(
            statusLabel = status,
            debtToEquityRatio = debtToEquity,
            currentRatio = currentRatio,
            interestCoverageRatio = interestCoverage,
            isInsolvencyRisk = isInsolvency,
            advisoryNote = note
        )
    }

    data class RefinanceQuote(
        val canRefinance: Boolean,
        val currentRate: Double,
        val newRate: Double,
        val processingFee: Long,
        val annualInterestSavings: Long
    )

    fun getRefinanceQuote(state: GameState): RefinanceQuote {
        val currentRate = state.loanInterestRate
        val targetRate = BusinessEngine.getEffectiveLoanRate(state)
        val fee = max(1_500L, (state.totalDebt * 0.01).roundToLong())
        val savings = if (state.totalDebt > 0L && currentRate - targetRate >= 0.0025) {
            ((state.totalDebt * (currentRate - targetRate))).roundToLong()
        } else {
            0L
        }
        return RefinanceQuote(
            canRefinance = state.totalDebt > 0L && savings > fee,
            currentRate = currentRate,
            newRate = targetRate,
            processingFee = fee,
            annualInterestSavings = savings
        )
    }
}
