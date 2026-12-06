package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

object AccountingEngine {

    fun getPatentsIntangibleValue(state: GameState): Long {
        return state.unlockedPatentIds.sumOf { pId ->
            GameCatalog.patentCatalog.firstOrNull { it.id == pId }?.assetValuation ?: 0L
        }
    }

    fun getFamilyOfficeTotalValue(state: GameState): Long {
        return state.familyOfficeAssets.sumOf { it.currentValue }
    }

    fun calculateBalanceSheet(state: GameState): BalanceSheetSnapshot {
        // Current Assets
        val fds = BusinessEngine.getFixedDepositTotalValue(state)
        val stocks = BusinessEngine.getTreasuryPortfolioValue(state)
        val currentAssets = state.cash + state.udhaarReceivable + state.inventoryValue + fds + stocks

        // Non-Current Assets
        val fixedNet = BusinessEngine.getFixedAssetsNetValue(state)
        val realEstate = BusinessEngine.getRealEstateTotalValue(state)
        val subsAndHubs = BusinessEngine.getCityAssetValue(state) +
            BusinessEngine.getWorldZoneAssetValue(state) +
            BusinessEngine.getSubsidiaryAssetValue(state)
        val intangibles = getPatentsIntangibleValue(state)
        val familyAndPersonal = state.founder.personalAssetsValue + getFamilyOfficeTotalValue(state)
        val nonCurrentAssets = fixedNet + realEstate + subsAndHubs + intangibles + familyAndPersonal

        val legacyCombined = subsAndHubs + realEstate + stocks + fds + intangibles + familyAndPersonal
        val totalAssets = currentAssets + nonCurrentAssets

        // Current vs Long-Term Liabilities
        val supCreditOwed = BusinessEngine.getTotalSupplierCreditOwed(state)
        val shortTermDebtPortion = (state.totalDebt * 0.15).roundToLong()
        val currentLiabilities = state.supplierPayable + supCreditOwed + shortTermDebtPortion
        val longTermLiabilities = max(0L, state.totalDebt - shortTermDebtPortion)
        val totalLiabilities = state.totalDebt + state.supplierPayable + supCreditOwed
        val ownerEquity = totalAssets - totalLiabilities

        return BalanceSheetSnapshot(
            bankCash = state.cash,
            customerUdhaar = state.udhaarReceivable,
            inventoryOnHand = state.inventoryValue,
            fixedDepositsValue = fds,
            shortTermInvestments = stocks,
            currentAssetsTotal = currentAssets,
            fixedAssetsNet = fixedNet,
            realEstateValue = realEstate,
            subsidiariesAndHubsValue = subsAndHubs,
            intangiblePatentsValue = intangibles,
            familyOfficeAndPersonalValue = familyAndPersonal,
            nonCurrentAssetsTotal = nonCurrentAssets,
            cityHubsAndStocks = legacyCombined,
            totalAssets = totalAssets,
            bankLoans = state.totalDebt,
            supplierPayables = state.supplierPayable,
            supplierCreditLinesOwed = supCreditOwed,
            currentLiabilitiesTotal = currentLiabilities,
            longTermLiabilitiesTotal = longTermLiabilities,
            totalLiabilities = totalLiabilities,
            ownerNetEquity = ownerEquity
        )
    }

    /**
     * Period-by-period 90-day forward cash flow projection:
     * Steps day 1..90 accounting for:
     * - Future Indian seasonal demand/cost transitions
     * - Active B2B contract expirations & completion bonuses
     * - Maturing Bank Fixed Deposits
     * - Due Supplier Credit lines
     * - Monthly Insurance premiums
     * - Recurring executive payroll, department budgets, real estate rent, global hubs & living draw
     */
    fun forecastCashFlow(state: GameState): CashFlowForecast {
        val baseSeason = BusinessEngine.getCurrentSeason(state)
        val baseWeeklyOpsCash = state.ownedBusinesses.sumOf { biz ->
            val pnl = biz.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, biz, applyVariance = false)
            pnl.netProfit + pnl.equipmentDepreciation
        }
        val baseDailyOps = baseWeeklyOpsCash / 7.0

        val fxMult = (state.macroEconomy.usdInrRate / 84.50).coerceIn(0.90, 1.15)
        val dailyPassiveRecurring =
            BusinessEngine.getRealEstateDailyRent(state) +
            BusinessEngine.getWorldZoneDailyPayout(state) +
            (BusinessEngine.getSubsidiaryDailyIncome(state) * fxMult).roundToLong() +
            BusinessEngine.getFranchiseDailyRoyalty(state)

        val dailyFixedOverhead =
            ((BusinessEngine.getExecutiveWeeklyPayroll(state) + BusinessEngine.getDepartmentWeeklyBudget(state)) / 7.0).roundToLong() +
            320L + ((state.founder.personalAssetsValue * 0.002) / 7.0).roundToLong()

        val monthlyInsurance = BusinessEngine.getMonthlyInsurancePremium(state)

        var simCash = state.cash
        var cash30 = state.cash
        var cash60 = state.cash
        var cash90 = state.cash
        var firstNegativeDay: Int? = if (state.cash <= 0L) 0 else null

        for (offset in 1..90) {
            val futureDay = state.totalDays + offset.toLong()
            val futureSeason = BusinessEngine.getCurrentSeason(state.copy(totalDays = futureDay))
            val seasonScale = (futureSeason.demandMult / max(0.5, baseSeason.demandMult)) *
                (baseSeason.costMult / max(0.5, futureSeason.costMult))
            val opsToday = (baseDailyOps * seasonScale).roundToLong()

            // Expiring contracts & completion bonuses
            var contractToday = 0L
            for (cnt in state.activeContracts) {
                if (offset <= cnt.daysRemaining) {
                    contractToday += cnt.dailyPayout
                    if (offset == cnt.daysRemaining) {
                        contractToday += cnt.completionBonus
                    }
                }
            }

            // Maturing FDs
            var fdMaturityToday = 0L
            for (fd in state.fixedDeposits) {
                if (futureDay == fd.maturityDay) {
                    val remainingDays = max(0L, fd.maturityDay - state.totalDays)
                    val extraInterest = ((fd.principal * fd.annualRate * remainingDays) / 365.0).roundToLong()
                    fdMaturityToday += fd.principal + fd.weeklyInterestEarned + extraInterest
                }
            }

            // Due supplier credits
            var supCreditDueToday = 0L
            for (sc in state.activeSupplierCredits) {
                if (offset == sc.daysRemaining) {
                    supCreditDueToday += sc.principalOwed
                }
            }

            // Monthly insurance premium
            val insuranceToday = if (futureDay % 30L == 0L) monthlyInsurance else 0L

            val netToday = opsToday + dailyPassiveRecurring + contractToday + fdMaturityToday -
                dailyFixedOverhead - supCreditDueToday - insuranceToday

            simCash += netToday
            if (firstNegativeDay == null && simCash <= 0L) {
                firstNegativeDay = offset
            }
            if (offset == 30) cash30 = simCash
            if (offset == 60) cash60 = simCash
            if (offset == 90) cash90 = simCash
        }

        val avgDaily30 = ((cash30 - state.cash) / 30.0).roundToLong()
        val runway = firstNegativeDay ?: 999

        return CashFlowForecast(
            dailyNetCashflow = avgDaily30,
            projected30dCash = cash30,
            projected60dCash = cash60,
            projected90dCash = cash90,
            runwayDays = runway
        )
    }

    fun evaluateFinancialRisk(state: GameState): FinancialRiskSnapshot {
        val bs = calculateBalanceSheet(state)
        val equity = bs.ownerNetEquity
        val zeroDebt = state.totalDebt <= 0L && bs.totalLiabilities <= 0L

        val debtToEquity = when {
            bs.totalLiabilities <= 0L -> 0.0
            equity > 0L -> bs.totalLiabilities.toDouble() / equity.toDouble()
            else -> 9.99
        }

        val currentLiabilities = max(1L, bs.currentLiabilitiesTotal)
        val currentRatio = if (bs.currentLiabilitiesTotal <= 0L) {
            9.99
        } else {
            (max(0L, bs.currentAssetsTotal).toDouble() / currentLiabilities.toDouble()).coerceIn(0.0, 9.99)
        }

        val weeklyEbitda = state.ownedBusinesses.sumOf { biz ->
            (biz.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, biz, applyVariance = false)).ebitda
        }
        val hasNegEbitda = weeklyEbitda < 0L
        val weeklyInterest = (state.totalDebt * (state.loanInterestRate / 52.0)).roundToLong()
        val interestCoverage = when {
            state.totalDebt <= 0L || weeklyInterest <= 0L -> if (hasNegEbitda) -1.0 else 99.9
            else -> (weeklyEbitda.toDouble() / weeklyInterest.toDouble()).coerceIn(-10.0, 99.9)
        }

        val isInsolvency = equity < 0L || (state.cash < -25_000L && debtToEquity > 2.5)
        val status = when {
            isInsolvency -> "INSOLVENCY RISK"
            hasNegEbitda -> "OPERATING LOSS"
            state.cash < 10_000L || currentRatio < 1.0 -> "LIQUIDITY TIGHT"
            debtToEquity > 1.5 || (!zeroDebt && interestCoverage < 2.0) -> "HIGH LEVERAGE"
            else -> "FORTRESS HEALTHY"
        }
        val note = when (status) {
            "INSOLVENCY RISK" -> "Urgent: Liabilities outweigh safe liquidity. Cut budgets, collect A/R, or sell non-core assets."
            "OPERATING LOSS" -> "Negative EBITDA detected. Raise pricing, research cost-cutting patents, or trim fixed budgets."
            "LIQUIDITY TIGHT" -> "Short-term liquidity is tight. Keep 15+ days of cash runway before expanding."
            "HIGH LEVERAGE" -> "Corporate leverage is elevated. Refinance debt or prepay principal to protect CIBIL."
            else -> "Strong balance sheet and fortress liquidity ready for M&A, R&D patents, or global expansion."
        }
        return FinancialRiskSnapshot(
            statusLabel = status,
            debtToEquityRatio = debtToEquity,
            currentRatio = currentRatio,
            interestCoverageRatio = interestCoverage,
            hasZeroDebt = state.totalDebt <= 0L,
            hasNegativeEbitda = hasNegEbitda,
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
