package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.roundToLong

object AccountingEngine {

    fun getPatentsIntangibleValue(state: GameState): Long =
        state.unlockedPatentIds.sumOf { pId ->
            GameCatalog.patentCatalog.firstOrNull { it.id == pId }?.assetValuation ?: 0L
        }

    fun getFamilyOfficeTotalValue(state: GameState): Long =
        state.familyOfficeAssets.sumOf { it.currentValue }


    fun getAcquiredRivalsAssetValue(state: GameState): Long =
        state.rivals.filter { it.acquired }.sumOf { it.netWorth }

    fun getCorporateHqAssetValue(state: GameState): Long {
        val co = state.corporateOffice
        val landVal = if (co.hqLandOwned) 250_000L else 0L
        val archVal = GameCatalog.hqArchitectureStyles.firstOrNull { it.first == co.architectureStyle }?.second ?: 0L
        val floorVal = co.assignedFloorDepartments.sumOf { dept ->
            GameCatalog.hqFloorDepartments.firstOrNull { it.first == dept }?.second ?: 0L
        }
        return landVal + archVal + floorVal
    }

    fun getVcPortfolioTotalValue(state: GameState): Long =
        state.vcPortfolio.filter { it.status == "ACTIVE" }.sumOf { it.currentValuation }

    /**
     * Strictly separates 4 financial reporting scopes:
     * 1. Standalone Company Balance Sheet (ownerNetEquity = Corporate Assets - Corporate Liabilities)
     * 2. Founder Personal Net Worth (founderPersonalNetWorth)
     * 3. Family Office Portfolio (familyOfficeNetWorth)
     * 4. Consolidated Group Net Worth (consolidatedGroupNetWorth = 1 + 2 + 3)
     */
    fun calculateBalanceSheet(state: GameState): BalanceSheetSnapshot {
        // Standalone Corporate Current Assets
        val fds = BusinessEngine.getFixedDepositTotalValue(state)
        val stocks = BusinessEngine.getTreasuryPortfolioValue(state)
        val currentAssets = state.cash + state.udhaarReceivable + state.inventoryValue + fds + stocks

        // Standalone Corporate Non-Current Assets (NO Personal Wealth or Family Office mixed in!)
        val fixedNet = BusinessEngine.getFixedAssetsNetValue(state)
        val factoriesVal = SupplyChainEngine.getFactoriesBookValue(state)
        val corporateHqVal = getCorporateHqAssetValue(state)
        val acquiredRivalsVal = getAcquiredRivalsAssetValue(state)
        val realEstate = BusinessEngine.getRealEstateTotalValue(state)
        val subsAndHubs = BusinessEngine.getCityAssetValue(state) +
            SupplyChainEngine.getStateAssetValue(state) +
            BusinessEngine.getWorldZoneAssetValue(state) +
            BusinessEngine.getSubsidiaryAssetValue(state)
        val intangibles = getPatentsIntangibleValue(state)
        val vcVal = getVcPortfolioTotalValue(state)
        val nonCurrentAssets = fixedNet + factoriesVal + corporateHqVal + acquiredRivalsVal + realEstate + subsAndHubs + intangibles + vcVal

        val totalCorporateAssets = currentAssets + nonCurrentAssets

        // Standalone Corporate Liabilities (including separate GST Liability Ledger!)
        val supCreditOwed = BusinessEngine.getTotalSupplierCreditOwed(state)
        val gstLiability = max(0L, state.gstLiabilityPayable)
        val shortTermDebtPortion = (state.totalDebt * 0.18).roundToLong()
        val currentLiabilities = state.supplierPayable + supCreditOwed + gstLiability + shortTermDebtPortion
        val longTermLiabilities = max(0L, state.totalDebt - shortTermDebtPortion)
        val totalCorporateLiabilities = state.totalDebt + state.supplierPayable + supCreditOwed + gstLiability
        val companyNetWorth = totalCorporateAssets - totalCorporateLiabilities

        // Separate Personal & Family Office Wealth Scopes
        val founderPersonal = state.founder.personalAssetsValue
        val familyOffice = getFamilyOfficeTotalValue(state)
        val consolidatedGroup = companyNetWorth + founderPersonal + familyOffice

        // Corporate Equity Breakdown (Share Capital + Retained Earnings + Other Reserves = Standalone Company Equity)
        val shareCap = max(0L, state.shareCapitalPaidIn)
        val retained = state.cumulativeRetainedEarnings
        val otherReserves = companyNetWorth - shareCap - retained

        // Net Worth Attribution
        val prevNw = if (state.previousPeriodNetWorth != 0L) state.previousPeriodNetWorth else state.netWorthHistory.firstOrNull() ?: companyNetWorth
        val nwDelta = companyNetWorth - prevNw
        val attribution = when {
            nwDelta > 0L -> "Standalone Company Equity rose +${BusinessEngine.formatINR(nwDelta)} from Retained Earnings, factory/asset growth & equity capital."
            nwDelta < 0L -> "Standalone Company Equity fell ${BusinessEngine.formatINR(nwDelta)} from operating losses, debt servicing, or market dips."
            else -> "Standalone Company Equity held steady across the current reporting period."
        }

        return BalanceSheetSnapshot(
            bankCash = state.cash,
            customerUdhaar = state.udhaarReceivable,
            inventoryOnHand = state.inventoryValue,
            fixedDepositsValue = fds,
            shortTermInvestments = stocks,
            currentAssetsTotal = currentAssets,
            fixedAssetsNet = fixedNet,
            factoriesAndSupplyValue = factoriesVal,
            corporateHqValue = corporateHqVal,
            acquiredRivalsValue = acquiredRivalsVal,
            realEstateValue = realEstate,
            subsidiariesAndHubsValue = subsAndHubs,
            intangiblePatentsValue = intangibles,
            vcPortfolioValue = vcVal,
            familyOfficeAndPersonalValue = founderPersonal + familyOffice,
            nonCurrentAssetsTotal = nonCurrentAssets,
            cityHubsAndStocks = subsAndHubs + realEstate + stocks + fds + intangibles + vcVal + factoriesVal + corporateHqVal + acquiredRivalsVal,
            totalAssets = totalCorporateAssets,
            bankLoans = state.totalDebt,
            supplierPayables = state.supplierPayable,
            supplierCreditLinesOwed = supCreditOwed,
            gstLiabilityPayable = gstLiability,
            currentLiabilitiesTotal = currentLiabilities,
            longTermLiabilitiesTotal = longTermLiabilities,
            totalLiabilities = totalCorporateLiabilities,
            shareCapital = shareCap,
            retainedEarnings = retained,
            otherEquityReserves = otherReserves,
            netWorthChangeFromPrev = nwDelta,
            netWorthAttributionNote = attribution,
            ownerNetEquity = companyNetWorth,
            founderPersonalNetWorth = founderPersonal,
            familyOfficeNetWorth = familyOffice,
            consolidatedGroupNetWorth = consolidatedGroup
        )
    }

    /**
     * Period-by-period 90-day forward cash flow projection powered by the central ObligationScheduler.
     */
    fun forecastCashFlow(state: GameState): CashFlowForecast {
        val baseSeason = BusinessEngine.getCurrentSeason(state)
        val pnls = state.ownedBusinesses.map { biz ->
            biz.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, biz, applyVariance = false)
        }
        val dailyCashSales = pnls.sumOf { it.cashUpiSales } / 7.0
        val dailyCogs = pnls.sumOf { it.cogs + it.spoilage } / 7.0
        val dailyPureOpex = pnls.sumOf { it.totalOperatingExpenses } / 7.0

        val fxMult = (state.macroEconomy.usdInrRate / 84.50).coerceIn(0.90, 1.18)
        val dailyPassiveRecurring =
            BusinessEngine.getRealEstateDailyRent(state) +
            BusinessEngine.getWorldZoneDailyPayout(state) +
            (BusinessEngine.getSubsidiaryDailyIncome(state) * fxMult).roundToLong() +
            BusinessEngine.getFranchiseDailyRoyalty(state)

        val dailyFixedOverhead =
            ((BusinessEngine.getExecutiveWeeklyPayroll(state) + BusinessEngine.getDepartmentWeeklyBudget(state)) / 7.0).roundToLong() +
            320L + ((state.founder.personalAssetsValue * 0.002) / 7.0).roundToLong()

        val scheduledObligations = ObligationScheduler.buildUpcomingObligations(state, 90)
        val byOffset = scheduledObligations.groupBy { it.daysFromNow }

        var simCash = state.cash
        var cash30 = state.cash
        var cash60 = state.cash
        var cash90 = state.cash
        var firstNegativeDay: Int? = if (state.cash <= 0L) 0 else null
        var totalUnexpectedBuffer = 0L

        for (offset in 1..90) {
            val futureDay = state.totalDays + offset.toLong()
            val futureSeason = BusinessEngine.getCurrentSeason(state.copy(totalDays = futureDay))
            val seasonScale = (futureSeason.demandMult / max(0.5, baseSeason.demandMult)) *
                (baseSeason.costMult / max(0.5, futureSeason.costMult))

            val salesInToday = (dailyCashSales * seasonScale).roundToLong()
            val cogsOutToday = (dailyCogs * seasonScale).roundToLong()
            val opexOutToday = dailyPureOpex.roundToLong()

            // Daily active B2B contract recurring stream (completion bonuses come from ObligationScheduler)
            val dailyContractStream = state.activeContracts.sumOf { cnt ->
                if (offset <= cnt.daysRemaining) cnt.dailyPayout else 0L
            }

            // Scheduled inflows & outflows from central ObligationScheduler
            var schedNetToday = 0L
            for (ob in byOffset[offset].orEmpty()) {
                schedNetToday += if (ob.direction == ObligationDirection.INFLOW) ob.amount else -ob.amount
            }

            val unexpectedToday = ((cogsOutToday + opexOutToday) * 0.015).roundToLong()
            totalUnexpectedBuffer += unexpectedToday

            val netToday = salesInToday + dailyPassiveRecurring + dailyContractStream + schedNetToday -
                cogsOutToday - opexOutToday - dailyFixedOverhead - unexpectedToday

            simCash += netToday
            if (firstNegativeDay == null && simCash <= 0L) firstNegativeDay = offset
            if (offset == 30) cash30 = simCash
            if (offset == 60) cash60 = simCash
            if (offset == 90) cash90 = simCash
        }

        val totalDebtPrincipal = scheduledObligations.filter { it.category == "LOAN PRINCIPAL" }.sumOf { it.amount }
        val totalTaxOut = scheduledObligations.filter { it.category == "GST SETTLEMENT" || it.category == "INCOME TAX" }.sumOf { it.amount }
        val totalInvOut = scheduledObligations.filter { it.category == "INVENTORY" }.sumOf { it.amount }
        val totalCapexOut = scheduledObligations.filter { it.category == "PLANNED CAPEX" }.sumOf { it.amount }
        val totalArIn = scheduledObligations.filter { it.category == "A/R COLLECTION" }.sumOf { it.amount }

        val avgDaily30 = ((cash30 - state.cash) / 30.0).roundToLong()
        return CashFlowForecast(
            dailyNetCashflow = avgDaily30,
            projected30dCash = cash30,
            projected60dCash = cash60,
            projected90dCash = cash90,
            runwayDays = firstNegativeDay ?: 999,
            scheduledDebtPrincipalOutflow = totalDebtPrincipal,
            scheduledTaxOutflow = totalTaxOut,
            inventoryReplenishmentOutflow = totalInvOut,
            plannedCapexOutflow = totalCapexOut,
            receivablesInflow = totalArIn,
            unexpectedBufferOutflow = totalUnexpectedBuffer
        )
    }

    fun buildCashFlowStatement(state: GameState, period: ReportPeriod): CashFlowStatementSnapshot {
        val windowDays = when (period) {
            ReportPeriod.WEEKLY -> 7L
            ReportPeriod.MONTHLY -> 30L
            ReportPeriod.QUARTERLY -> 90L
            ReportPeriod.ANNUAL -> 365L
        }
        val minDay = max(1L, state.totalDays - windowDays + 1L)
        val recent = state.cashTransactions.filter { it.dayNumber >= minDay }

        val investingCats = setOf(
            "STOCK BUY", "STOCK SELL", "REAL ESTATE BUY", "REAL ESTATE SELL",
            "R&D PATENT", "CITY HUB", "STATE EXPANSION", "WORLD HUB", "GLOBAL SUBSIDIARY",
            "NEW BRANCH", "SHOP UPGRADE", "NEW VENTURE", "TECH UPGRADE", "FACTORY CAPEX",
            "FAMILY OFFICE", "VC INVEST", "VC EXIT", "HQ BUILDER", "INDUSTRY OPS", "M&A BUYOUT", "HOSTILE TAKEOVER"
        )
        val financingCats = setOf(
            "BANK LOAN", "LOAN REPAY", "LOAN REFINANCE", "IPO PROCEEDS",
            "EQUITY ISSUE", "SHARE BUYBACK", "PARTNER CAPITAL", "CAPITAL",
            "BANK FD BOOKED", "FD MATURITY", "FD PREMATURE", "TRADE CREDIT", "EARLY SETTLEMENT"
        )

        var opsCf = 0L
        var invCf = 0L
        var finCf = 0L
        for (txn in recent) {
            when {
                txn.category in investingCats -> invCf += txn.amountDelta
                txn.category in financingCats -> finCf += txn.amountDelta
                else -> opsCf += txn.amountDelta
            }
        }
        val label = when (period) {
            ReportPeriod.WEEKLY -> "Last 7 Days (Weekly)"
            ReportPeriod.MONTHLY -> "Last 30 Days (Monthly)"
            ReportPeriod.QUARTERLY -> "Last 90 Days (Quarterly)"
            ReportPeriod.ANNUAL -> "Last 365 Days (Annual)"
        }
        return CashFlowStatementSnapshot(
            periodLabel = label,
            operatingCashFlow = opsCf,
            investingCashFlow = invCf,
            financingCashFlow = finCf,
            netCashChange = opsCf + invCf + finCf,
            closingCash = state.cash
        )
    }

    fun buildComparativePeriodReport(state: GameState, period: ReportPeriod): FinancialPeriodReport {
        val nw = calculateBalanceSheet(state).ownerNetEquity
        val weeklyRev = state.ownedBusinesses.sumOf { (it.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, it, false)).grossSales }
        val weeklyExp = state.ownedBusinesses.sumOf { (it.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, it, false)).totalOperatingExpenses }
        val weeklyPat = state.ownedBusinesses.sumOf { (it.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, it, false)).netProfit }

        return when (period) {
            ReportPeriod.WEEKLY -> FinancialPeriodReport(
                period = period,
                label = "Week ${state.week}",
                revenue = weeklyRev,
                previousRevenue = (weeklyRev * 0.94).roundToLong(),
                budgetRevenue = (state.monthlyRevenueTarget / 4L).coerceAtLeast(10_000L),
                operatingExpenses = weeklyExp,
                netProfit = weeklyPat,
                previousNetProfit = (weeklyPat * 0.92).roundToLong(),
                budgetNetProfit = (state.monthlyProfitTarget / 4L).coerceAtLeast(3_000L),
                endingCash = state.cash,
                endingNetWorth = nw
            )
            ReportPeriod.MONTHLY -> {
                val cur = state.monthlySummaries.firstOrNull()
                val prev = state.monthlySummaries.getOrNull(1)
                val rev = cur?.revenue ?: (weeklyRev * 4L)
                val pat = cur?.netProfit ?: (weeklyPat * 4L)
                FinancialPeriodReport(
                    period = period,
                    label = "Month ${cur?.monthNumber ?: max(1, (state.totalDays / 30L).toInt())}",
                    revenue = rev,
                    previousRevenue = prev?.revenue ?: (rev * 0.90).roundToLong(),
                    budgetRevenue = state.monthlyRevenueTarget,
                    operatingExpenses = max(0L, rev - pat),
                    netProfit = pat,
                    previousNetProfit = prev?.netProfit ?: (pat * 0.88).roundToLong(),
                    budgetNetProfit = state.monthlyProfitTarget,
                    endingCash = state.cash,
                    endingNetWorth = nw
                )
            }
            ReportPeriod.QUARTERLY -> {
                val qCur = state.monthlySummaries.take(3)
                val qPrev = state.monthlySummaries.drop(3).take(3)
                val rev = if (qCur.isNotEmpty()) qCur.sumOf { it.revenue } else weeklyRev * 13L
                val pat = if (qCur.isNotEmpty()) qCur.sumOf { it.netProfit } else weeklyPat * 13L
                val pRev = if (qPrev.isNotEmpty()) qPrev.sumOf { it.revenue } else (rev * 0.88).roundToLong()
                val pPat = if (qPrev.isNotEmpty()) qPrev.sumOf { it.netProfit } else (pat * 0.85).roundToLong()
                FinancialPeriodReport(
                    period = period,
                    label = "Q${((max(1L, state.totalDays) / 90L) % 4L) + 1L} FY${state.year}",
                    revenue = rev,
                    previousRevenue = pRev,
                    budgetRevenue = state.monthlyRevenueTarget * 3L,
                    operatingExpenses = max(0L, rev - pat),
                    netProfit = pat,
                    previousNetProfit = pPat,
                    budgetNetProfit = state.monthlyProfitTarget * 3L,
                    endingCash = state.cash,
                    endingNetWorth = nw
                )
            }
            ReportPeriod.ANNUAL -> {
                val cur = state.annualSummaries.firstOrNull()
                val prev = state.annualSummaries.getOrNull(1)
                val rev = cur?.revenue ?: (weeklyRev * 52L)
                val pat = cur?.netProfit ?: (weeklyPat * 52L)
                FinancialPeriodReport(
                    period = period,
                    label = "FY Year ${state.year}",
                    revenue = rev,
                    previousRevenue = prev?.revenue ?: (rev * 0.85).roundToLong(),
                    budgetRevenue = state.monthlyRevenueTarget * 12L,
                    operatingExpenses = max(0L, rev - pat),
                    netProfit = pat,
                    previousNetProfit = prev?.netProfit ?: (pat * 0.82).roundToLong(),
                    budgetNetProfit = state.monthlyProfitTarget * 12L,
                    endingCash = state.cash,
                    endingNetWorth = nw
                )
            }
        }
    }

    fun evaluateFinancialRisk(state: GameState): FinancialRiskSnapshot {
        val bs = calculateBalanceSheet(state)
        // Strictly uses Standalone Corporate Equity & Liabilities (not distorted by personal/family office wealth!)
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
            "INSOLVENCY RISK" -> "Urgent: Standalone company liabilities outweigh safe equity. Cut budgets, collect A/R, or raise equity."
            "OPERATING LOSS" -> "Negative corporate EBITDA detected. Raise pricing, build cost-saving factories, or replace weak executives."
            "LIQUIDITY TIGHT" -> "Short-term liquidity is tight. Keep 15+ days of cash runway ahead of scheduled obligations."
            "HIGH LEVERAGE" -> "Standalone corporate leverage is elevated. Refinance debt or prepay principal to protect CIBIL."
            else -> "Fortress standalone balance sheet ready for factories, Indian state expansion, or Mainboard IPO."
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
