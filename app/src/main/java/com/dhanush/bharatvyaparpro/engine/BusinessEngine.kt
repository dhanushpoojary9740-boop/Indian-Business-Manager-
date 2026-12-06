package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sqrt
import kotlin.random.Random

object BusinessEngine {

    // 2 hours in real life = 7,200,000 ms = 1 full day in-game
    const val REAL_MILLIS_PER_GAME_DAY = 7_200_000L

    private val indianLocale = Locale("en", "IN")

    fun formatINR(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        val absVal = abs(amount)
        if (absVal >= 10_000_000L) {
            val cr = absVal.toDouble() / 10_000_000.0
            return String.format(Locale.US, "%s₹%.2f Cr", sign, cr)
        }
        val formatted = NumberFormat.getNumberInstance(indianLocale).format(absVal)
        return "$sign₹$formatted"
    }

    fun formatPrice(price: Double): String {
        return String.format(Locale.US, "₹%.2f", price)
    }

    fun recordCashTxn(
        list: List<CashTransactionEntry>,
        dayNumber: Long,
        category: String,
        title: String,
        detail: String,
        amountDelta: Long,
        balanceAfter: Long
    ): List<CashTransactionEntry> {
        if (amountDelta == 0L) return list
        val entry = CashTransactionEntry(
            id = "${dayNumber}_${list.size}_${abs(title.hashCode())}",
            dayNumber = dayNumber,
            category = category,
            title = title,
            detail = detail,
            amountDelta = amountDelta,
            balanceAfter = balanceAfter,
            isInflow = amountDelta > 0L
        )
        return (listOf(entry) + list).take(120)
    }

    fun getCashRunwayDays(state: GameState): Int {
        val dailyBurn = max(
            1L,
            state.ownedBusinesses.sumOf { biz ->
                val pnl = biz.lastPnL ?: calculateBusinessWeek(state, biz, applyVariance = false)
                (((pnl.cogs + pnl.spoilage + pnl.totalOperatingExpenses + pnl.allocatedInterest + pnl.incomeTaxProvision) - pnl.cashUpiSales).coerceAtLeast(0L) / 7.0).roundToLong()
            } + 320L
        )
        return if (state.cash <= 0L) 0 else min(999, (state.cash / dailyBurn).toInt())
    }

    fun getWorkingCapitalHealthScore(state: GameState): Int {
        val netWorth = max(1L, getNetWorth(state))
        val cashRatio = (state.cash.coerceAtLeast(0L).toDouble() / (netWorth * 0.35)) * 45.0
        val debtRatio = (1.0 - (state.totalDebt.toDouble() / (netWorth * 1.2)).coerceIn(0.0, 1.0)) * 30.0
        val cibilPart = ((state.cibilScore - 300).coerceIn(0, 600).toDouble() / 600.0) * 25.0
        return (cashRatio + debtRatio + cibilPart).roundToInt().coerceIn(0, 100)
    }

    fun getDayProgressFraction(state: GameState): Float {
        return (state.dayProgressMillis.toDouble() / REAL_MILLIS_PER_GAME_DAY.toDouble())
            .toFloat()
            .coerceIn(0f, 1f)
    }

    fun formatInGameTimeOfDay(state: GameState): String {
        val frac = getDayProgressFraction(state).toDouble()
        val totalMinutes = ((6.0 * 60.0) + (frac * 24.0 * 60.0)).toInt() % (24 * 60)
        val hour24 = totalMinutes / 60
        val minute = totalMinutes % 60
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, amPm)
    }

    fun formatRealCountdownToNextDay(state: GameState): String {
        val remMs = max(0L, REAL_MILLIS_PER_GAME_DAY - state.dayProgressMillis)
        val totalSecs = remMs / 1000L
        val hrs = totalSecs / 3600L
        val mins = (totalSecs % 3600L) / 60L
        val secs = totalSecs % 60L
        return if (hrs > 0) {
            String.format(Locale.US, "%dh %02dm", hrs, mins)
        } else {
            String.format(Locale.US, "%02dm %02ds", mins, secs)
        }
    }

    fun isNightTimeInGame(state: GameState): Boolean {
        return getDayProgressFraction(state) >= 0.52f
    }

    fun getTemplate(bizId: String): BusinessTemplate =
        GameCatalog.businesses.firstOrNull { it.id == bizId } ?: GameCatalog.businesses.first()

    fun getEconomy(state: GameState): EconomySeason =
        GameCatalog.economies[state.economyIndex % GameCatalog.economies.size]

    fun getInterestRateForCibil(cibil: Int): Double {
        return when {
            cibil >= 820 -> 0.0875
            cibil >= 760 -> 0.0975
            cibil >= 700 -> 0.1100
            cibil >= 640 -> 0.1325
            else -> 0.1575
        }
    }

    fun getCibilTierLabel(cibil: Int): String {
        return when {
            cibil >= 800 -> "Prime Elite ($cibil)"
            cibil >= 740 -> "Strong ($cibil)"
            cibil >= 680 -> "Good ($cibil)"
            cibil >= 620 -> "Average ($cibil)"
            else -> "High Risk ($cibil)"
        }
    }

    fun getStockPrice(state: GameState, symbol: String): Double {
        return state.treasuryPrices[symbol]
            ?: GameCatalog.treasuryStocks.firstOrNull { it.symbol == symbol }?.basePrice
            ?: 100.0
    }

    fun getTreasuryPortfolioValue(state: GameState): Long {
        return state.treasuryHoldings.sumOf { holding ->
            (holding.shares * getStockPrice(state, holding.symbol)).roundToLong()
        }
    }

    fun getCityDemandMultiplier(state: GameState): Double {
        var bonusPct = 0
        for (cityId in state.unlockedCities) {
            val city = GameCatalog.expansionCities.firstOrNull { it.id == cityId }
            if (city != null) bonusPct += city.demandBonusPct
        }
        val statePct = ((SupplyChainEngine.getStateDemandBonusMultiplier(state) - 1.0) * 100.0).roundToInt()
        return 1.0 + ((bonusPct + statePct + getWorldZoneDemandBonusPct(state)) / 100.0)
    }

    fun getCityAssetValue(state: GameState): Long {
        return state.unlockedCities.sumOf { cityId ->
            val city = GameCatalog.expansionCities.firstOrNull { it.id == cityId }
            (city?.unlockCost ?: 0L)
        }
    }

    fun getFixedAssetsNetValue(state: GameState): Long {
        return state.ownedBusinesses.sumOf { biz ->
            val tpl = getTemplate(biz.id)
            val gross = (tpl.setupCost * biz.level) + (tpl.setupCost * 0.75 * max(0, biz.branches - 1)).roundToLong()
            max((gross * 0.45).roundToLong(), gross - biz.accumulatedDepreciation)
        }
    }


    fun getLiabilitiesBreakdown(state: GameState): Triple<Long, Long, Long> {
        val bankDebt = state.totalDebt
        val wholesalePayable = state.supplierPayable
        val supplierCreditOwed = getTotalSupplierCreditOwed(state)
        return Triple(bankDebt, wholesalePayable, supplierCreditOwed)
    }

    fun calculateBalanceSheet(state: GameState): BalanceSheetSnapshot =
        AccountingEngine.calculateBalanceSheet(state)

    fun getNetWorth(state: GameState): Long {
        return calculateBalanceSheet(state).ownerNetEquity
    }

    fun getMarketCap(state: GameState): Long {
        val ipo = state.ipoState
        if (!ipo.isListed) return getNetWorth(state)
        return (ipo.sharePrice * ipo.totalShares.toDouble()).roundToLong()
    }

    fun generateTickerSymbol(companyName: String): String {
        val cleaned = companyName.uppercase(Locale.US).replace(Regex("[^A-Z]"), "")
        val prefix = cleaned.take(6).ifEmpty { "BHARAT" }
        return "$prefix.NS"
    }

    fun getStageTitle(state: GameState): String {
        val nw = getNetWorth(state)
        var title = GameCatalog.stages.first().second
        for ((minNw, stTitle) in GameCatalog.stages) {
            if (nw >= minNw) title = stTitle
        }
        return title
    }

    fun getStageScaleMultiplier(state: GameState): Long {
        val nw = getNetWorth(state)
        return when {
            nw >= 50_000_000L -> 15L
            nw >= 10_000_000L -> 8L
            nw >= 1_500_000L -> 4L
            nw >= 200_000L -> 2L
            else -> 1L
        }
    }

    data class StaffSummary(
        val count: Int,
        val totalWages: Long,
        val totalCapacity: Int,
        val stressRelief: Int,
        val demandBoost: Double,
        val gstEfficiency: Double
    )

    fun getStaffSummary(state: GameState): StaffSummary {
        var count = 0
        var wages = 0L
        var cap = 0
        var relief = 0
        for (role in GameCatalog.staffRoles) {
            val qty = state.staffCounts[role.id] ?: 0
            count += qty
            wages += qty * role.weeklyWage
            cap += qty * role.capacityBonus
            relief += qty * role.stressReduction
        }
        val salesCount = state.staffCounts["sales_exec"] ?: 0
        val accCount = state.staffCounts["accountant"] ?: 0
        val hasAiAutopilot = "upg_ai_autopilot" in state.unlockedUpgrades
        return StaffSummary(
            count = count,
            totalWages = wages,
            totalCapacity = cap,
            stressRelief = relief + (if (hasAiAutopilot) 12 else 0),
            demandBoost = salesCount * 0.12,
            gstEfficiency = (if (accCount > 0) 0.15 else 0.0) + (if (hasAiAutopilot) 0.15 else 0.0)
        )
    }


    fun getAuditRiskScore(state: GameState): Int {
        val comp = getComplianceScore(state)
        val hasAcc = (state.staffCounts["accountant"] ?: 0) > 0
        val hasAutopilot = "upg_ai_autopilot" in state.unlockedUpgrades
        val udhaarLoad = if (state.cash > 0L) (state.udhaarReceivable.toDouble() / state.cash.toDouble()) else 2.0
        var risk = 65 - (comp / 2)
        if (hasAcc) risk -= 14
        if (hasAutopilot) risk -= 10
        if (udhaarLoad > 1.2) risk += 12
        if (state.totalDebt > getNetWorth(state)) risk += 10
        return risk.coerceIn(5, 95)
    }

    fun getAuditReadinessScore(state: GameState): Int {
        return (100 - getAuditRiskScore(state)).coerceIn(5, 95)
    }


    fun getCurrentSeason(state: GameState): IndianSeason {
        val dayInYear = (((state.totalDays - 1L) % 365L) + 1L).toInt()
        return when {
            dayInYear <= 120 -> GameCatalog.indianSeasons[0]
            dayInYear <= 215 -> GameCatalog.indianSeasons[1]
            dayInYear <= 275 -> GameCatalog.indianSeasons[2]
            else -> GameCatalog.indianSeasons[3]
        }
    }






    fun migrateSave(raw: GameState): GameState =
        SaveMigrationEngine.migrateToLatest(raw)

    fun getCityOperatingCostMultiplier(state: GameState): Double {
        if (state.unlockedCities.isEmpty()) return 1.0
        val avgOverhead = state.unlockedCities.mapNotNull { cId ->
            GameCatalog.expansionCities.firstOrNull { it.id == cId }?.costOverheadPct
        }.average()
        if (avgOverhead.isNaN()) return 1.0
        return 1.0 + (avgOverhead / 100.0)
    }

    fun getExecutiveSkillBonusMultiplier(state: GameState, roleId: String): Double {
        if (roleId !in state.hiredExecutiveIds) return 0.0
        val prof = state.executiveProfiles[roleId]
        val skill = prof?.skillLevel ?: 3
        val loyaltyFactor = ((prof?.loyaltyScore ?: 75) / 100.0).coerceIn(0.6, 1.1)
        return (1.0 + (skill - 3) * 0.08) * loyaltyFactor
    }

    fun getSupplierPartner(supplierId: String): SupplierPartner {
        return GameCatalog.supplierPartners.firstOrNull { it.id == supplierId }
            ?: GameCatalog.supplierPartners[1]
    }

    fun getDepartmentWeeklyBudget(state: GameState): Long {
        val d = state.departmentBudgets
        return d.rdBudgetWeekly + d.marketingBudgetWeekly + d.hrBudgetWeekly
    }

    fun getRivalMarketSharePct(state: GameState, rival: RivalCompany): Double {
        if (rival.acquired) return 0.0
        val playerNw = getNetWorth(state).coerceAtLeast(100_000L)
        val totalRivalNw = state.rivals.filterNot { it.acquired }.sumOf { it.netWorth }.coerceAtLeast(1L)
        val totalMarket = (playerNw + totalRivalNw).toDouble()
        return ((rival.netWorth.toDouble() / totalMarket) * 100.0).coerceIn(0.5, 85.0)
    }


    fun getPatentCostReductionMultiplier(state: GameState): Double {
        val totalPct = state.unlockedPatentIds.sumOf { pId ->
            GameCatalog.patentCatalog.firstOrNull { it.id == pId }?.costReductionPct ?: 0
        }.coerceAtMost(28)
        return 1.0 - (totalPct / 100.0)
    }

    fun getPatentDemandMultiplier(state: GameState): Double {
        val totalPct = state.unlockedPatentIds.sumOf { pId ->
            GameCatalog.patentCatalog.firstOrNull { it.id == pId }?.demandBoostPct ?: 0
        }.coerceAtMost(45)
        return 1.0 + (totalPct / 100.0)
    }

    fun getPatentMoatScore(state: GameState): Int {
        return state.unlockedPatentIds.sumOf { pId ->
            GameCatalog.patentCatalog.firstOrNull { it.id == pId }?.moatStrength ?: 0
        }
    }

    fun getSubsidiaryDailyIncome(state: GameState): Long {
        return state.ownedSubsidiaryIds.sumOf { sId ->
            GameCatalog.globalSubsidiaries.firstOrNull { it.id == sId }?.dailyIncome ?: 0L
        }
    }

    fun getSubsidiaryAssetValue(state: GameState): Long {
        return state.ownedSubsidiaryIds.sumOf { sId ->
            GameCatalog.globalSubsidiaries.firstOrNull { it.id == sId }?.setupCost ?: 0L
        }
    }

    fun getSubsidiaryWorldScoreBonus(state: GameState): Int {
        return state.ownedSubsidiaryIds.sumOf { sId ->
            GameCatalog.globalSubsidiaries.firstOrNull { it.id == sId }?.worldScoreBonus ?: 0
        }
    }

    fun getRivalWarCost(rival: RivalCompany): Long {
        return (rival.netWorth * 0.06).roundToLong().coerceIn(25_000L, 1_500_000L)
    }

    fun getWorldZoneDemandBonusPct(state: GameState): Int {
        return state.unlockedWorldZoneIds.sumOf { zId ->
            GameCatalog.worldZones.firstOrNull { it.id == zId }?.demandBonusPct ?: 0
        }
    }

    fun getWorldZoneDailyPayout(state: GameState): Long {
        return state.unlockedWorldZoneIds.sumOf { zId ->
            GameCatalog.worldZones.firstOrNull { it.id == zId }?.dailyGlobalPayout ?: 0L
        }
    }

    fun getWorldZoneAssetValue(state: GameState): Long {
        return state.unlockedWorldZoneIds.sumOf { zId ->
            GameCatalog.worldZones.firstOrNull { it.id == zId }?.unlockCost ?: 0L
        }
    }

    data class WorldEmpireStanding(
        val worldRank: Int,
        val rankTitle: String,
        val globalSharePct: Double,
        val progressToWorldNo1: Float,
        val nextMilestoneText: String,
        val isWorldNo1: Boolean
    )

    fun getWorldEmpireStanding(state: GameState): WorldEmpireStanding {
        val nw = getNetWorth(state).coerceAtLeast(0L)
        val zones = state.unlockedWorldZoneIds.size
        val scorePoints = (nw / 2_000_000L) + (zones * 18L) + (state.unlockedCities.size * 4L) + getSubsidiaryWorldScoreBonus(state).toLong()
        val rank = max(1, (100L - scorePoints).toInt())
        val isNo1 = rank == 1 && nw >= 25_000_000L && zones >= 2
        val effectiveRank = if (isNo1) 1 else max(2, rank)
        val sharePct = ((nw.toDouble() / 100_000_000.0) * 100.0).coerceIn(0.01, 48.5)
        val progress = ((nw.toFloat() / 60_000_000f) * 0.65f + (zones.toFloat() / 4f) * 0.35f).coerceIn(0.02f, 1f)
        val rTitle = when {
            isNo1 -> "World No. 1 Business Mogul"
            effectiveRank <= 5 -> "Top 5 Global Tycoon"
            effectiveRank <= 20 -> "Global Empire Leader"
            effectiveRank <= 50 -> "International Challenger"
            else -> "Rising Local Entrepreneur"
        }
        val nextTip = when {
            isNo1 -> "You are ranked #1 in the world! Keep expanding hubs and protecting cash flow."
            nw < 25_000_000L -> "Grow Net Worth to ₹2.50 Cr+ and unlock Global Hubs to climb into World #1."
            zones < 2 -> "Unlock at least 2 Global Trade Hubs in the World Empire tab to reach World #1."
            else -> "One final push in Net Worth & Global Hubs will crown you World No. 1!"
        }
        return WorldEmpireStanding(
            worldRank = if (isNo1) 1 else effectiveRank,
            rankTitle = rTitle,
            globalSharePct = sharePct,
            progressToWorldNo1 = if (isNo1) 1f else progress,
            nextMilestoneText = nextTip,
            isWorldNo1 = isNo1
        )
    }


    fun getExecutiveWeeklyPayroll(state: GameState): Long {
        return state.hiredExecutiveIds.sumOf { id ->
            GameCatalog.executiveRoles.firstOrNull { it.id == id }?.weeklySalary ?: 0L
        }
    }

    fun getRealEstateTotalValue(state: GameState): Long {
        return state.ownedRealEstate.sumOf { it.currentValue }
    }

    fun getRealEstateDailyRent(state: GameState): Long {
        return state.ownedRealEstate.sumOf { it.dailyRentIncome }
    }

    fun getRealEstateRentDiscountMultiplier(state: GameState): Double {
        val totalPct = state.ownedRealEstate.sumOf { owned ->
            GameCatalog.realEstateCatalog.firstOrNull { it.id == owned.propertyId }?.rentDiscountPct ?: 0
        }.coerceAtMost(45)
        return 1.0 - (totalPct / 100.0)
    }

    fun getEffectiveLoanRate(state: GameState): Double {
        val baseCibilRate = getInterestRateForCibil(state.cibilScore)
        val repoShift = (state.macroEconomy.rbiRepoRatePct - 6.50) / 100.0
        val cfoDiscount = if ("exec_cfo" in state.hiredExecutiveIds) 0.0125 else 0.0
        return (baseCibilRate + repoShift - cfoDiscount).coerceIn(0.065, 0.195)
    }

    fun getCorporateOfficeUpgradeCost(currentLevel: Int): Long {
        return when (currentLevel) {
            0 -> 150_000L
            1 -> 600_000L
            2 -> 2_500_000L
            else -> 8_000_000L
        }
    }

    fun getCorporateOfficeTitle(level: Int): String {
        return when (level) {
            0 -> "No Corporate HQ (Shop Desk)"
            1 -> "Level 1: Town Corporate Office"
            2 -> "Level 2: Regional Glass HQ"
            3 -> "Level 3: National Corporate Tower"
            else -> "Level 4: Global Empire Headquarters"
        }
    }

    fun getFranchiseDailyRoyalty(state: GameState): Long {
        return state.activeFranchiseIds.sumOf { fId ->
            GameCatalog.franchiseDeals.firstOrNull { it.id == fId }?.dailyRoyalty ?: 0L
        }
    }

    fun getWarehouseCogsDiscount(state: GameState): Double {
        val pct = state.unlockedWarehouseIds.sumOf { wId ->
            GameCatalog.warehouseTiers.firstOrNull { it.id == wId }?.cogsDiscountPct ?: 0
        }.coerceAtMost(15)
        return 1.0 - (pct / 100.0)
    }

    fun getWarehouseWeeklyHoldCost(state: GameState): Long {
        return state.unlockedWarehouseIds.sumOf { wId ->
            GameCatalog.warehouseTiers.firstOrNull { it.id == wId }?.weeklyHoldCost ?: 0L
        }
    }

    fun getWelfareCapacityBonus(state: GameState): Int {
        return state.activeWelfareIds.sumOf { wId ->
            GameCatalog.staffWelfarePrograms.firstOrNull { it.id == wId }?.capacityGain ?: 0
        }
    }

    fun getWelfareStressDrop(state: GameState): Int {
        return state.activeWelfareIds.sumOf { wId ->
            GameCatalog.staffWelfarePrograms.firstOrNull { it.id == wId }?.stressDropWeekly ?: 0
        }
    }

    fun getMonthlyInsurancePremium(state: GameState): Long {
        return state.activeInsuranceIds.sumOf { id ->
            GameCatalog.insurancePolicies.firstOrNull { it.id == id }?.monthlyPremium ?: 0L
        }
    }


    fun getSupplierCreditLimit(state: GameState): Long {
        val nw = getNetWorth(state).coerceAtLeast(50_000L)
        val cibilMult = if (state.cibilScore >= 760) 0.45 else 0.30
        return max(60_000L, (nw * cibilMult).roundToLong())
    }

    fun getSupplierCreditUtilizationPct(state: GameState): Int {
        val limit = getSupplierCreditLimit(state).coerceAtLeast(1L)
        return ((getTotalSupplierCreditOwed(state).toDouble() / limit.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
    }

    fun getTotalSupplierCreditOwed(state: GameState): Long {
        return state.activeSupplierCredits.sumOf { it.principalOwed }
    }

    fun getFixedDepositTotalValue(state: GameState): Long {
        return state.fixedDeposits.sumOf { it.principal }
    }


    data class VentureHealthSummary(
        val biz: OwnedBusiness,
        val template: BusinessTemplate,
        val pnl: WeeklyPnL,
        val healthScore: Int,
        val statusLabel: String,
        val mainTip: String
    )

    fun getPortfolioHealthSummaries(state: GameState): List<VentureHealthSummary> {
        return state.ownedBusinesses.map { b ->
            val tpl = getTemplate(b.id)
            val p = b.lastPnL ?: calculateBusinessWeek(state, b, applyVariance = false)
            val marginScore = ((p.grossMarginPct / 45.0) * 35.0).coerceIn(0.0, 35.0)
            val profitScore = if (p.netProfit >= 0L) 35.0 else 8.0
            val ratingScore = ((b.rating / 5.0) * 15.0).coerceIn(0.0, 15.0)
            val capScore = (15.0 - (if (p.capacityPct > 95) 8.0 else 0.0)).coerceIn(0.0, 15.0)
            val hScore = (marginScore + profitScore + ratingScore + capScore).roundToInt().coerceIn(5, 100)
            val status = when {
                p.netProfit < 0L -> "Making Loss"
                p.capacityPct >= 85 -> "High Rush"
                hScore >= 75 -> "Strong"
                else -> "Steady"
            }
            val tip = when {
                p.netProfit < 0L -> "Check selling price, cut extra Udhaar %, or trim high weekly costs."
                p.capacityPct >= 85 -> "Add a branch, upgrade level, or hire staff to serve more buyers."
                b.udhaarPercent >= 25 -> "Lower Udhaar % so more cash comes straight into your bank."
                else -> "Keep quality steady and watch seasonal demand changes."
            }
            VentureHealthSummary(b, tpl, p, hScore, status, tip)
        }
    }

    fun getAdvisorRecommendation(state: GameState): AdvisorRecommendation {
        val season = getCurrentSeason(state)
        val runway = getCashRunwayDays(state)
        val staffSum = getStaffSummary(state)
        val netWorth = getNetWorth(state)
        val compliance = getComplianceScore(state)

        return when {
            state.cash < 12_000L -> AdvisorRecommendation(
                priorityBadge = "URGENT CASH",
                headline = "Protect Bank Cash & Avoid Overdrafts",
                reason = "Bank cash is ${formatINR(state.cash)} (${runway}d runway). Overdrafts cost 2.5% + ₹400 and cut CIBIL by 10 points.",
                actionHint = "Advance +1 Day on cash-positive sales, collect Udhaar, or take a small Mudra loan only for high-margin stock."
            )
            state.udhaarReceivable > max(20_000L, (state.cash * 0.85).roundToLong()) -> AdvisorRecommendation(
                priorityBadge = "CREDIT CONTROL",
                headline = "Recover Stuck Customer Udhaar Into Bank",
                reason = "${formatINR(state.udhaarReceivable)} is locked in customer Khata, reducing liquid cash during ${season.name}.",
                actionHint = "Tap 'Collect Pending Udhaar' or lower Udhaar % in Ops controls so cash stays liquid."
            )
            season.id == "festive_autumn" && state.ownedBusinesses.any { (it.lastPnL?.capacityPct ?: 0) >= 80 } -> AdvisorRecommendation(
                priorityBadge = "SEASONAL PEAK",
                headline = "Capture Festive Demand Rush With Extra Capacity",
                reason = "${season.name} boosts buyer demand (${(season.demandMult * 100).roundToInt()}%), and your shop is running near full capacity.",
                actionHint = "Hire a Helper/Operator or run a 3-Day Flash Offer in Ops to serve extra festive buyers."
            )
            season.id == "monsoon_kharif" && "upg_cold_chain" !in state.unlockedUpgrades -> AdvisorRecommendation(
                priorityBadge = "MONSOON SHIELD",
                headline = "Cut Monsoon Spoilage & Rain Slowdown",
                reason = "${season.name} has heavy rain and higher spoilage risk (${season.weatherTag}).",
                actionHint = "Install Smart Storage & Cold-Chain or keep bulk/perishable stock tight during heavy rain."
            )
            staffSum.count == 0 && state.totalDays >= 5L -> AdvisorRecommendation(
                priorityBadge = "TEAM & SCALE",
                headline = "Hire Your First Team Member to Cut Stress",
                reason = "Running solo limits daily capacity and adds weekly founder workload.",
                actionHint = "Hire a Shop/Kitchen Helper or Accountant in Staff & Licenses tab."
            )
            compliance < 55 && netWorth >= 250_000L -> AdvisorRecommendation(
                priorityBadge = "COMPLIANCE",
                headline = "Upgrade Licenses for GST Credit & IPO Eligibility",
                reason = "License score is $compliance%. Regular GSTIN unlocks Input Tax Credit and prepares for SME IPO (55%+).",
                actionHint = "Approve Shop Act, FSSAI, or GSTIN in Staff & Licenses tab."
            )
            netWorth >= 1_500_000L && !state.ipoState.isListed -> AdvisorRecommendation(
                priorityBadge = "IPO READY",
                headline = "Your Net Worth Crossed ₹15 Lakh — Consider SME IPO",
                reason = "Your company equity is ${formatINR(netWorth)}. Listing an IPO raises interest-free expansion capital.",
                actionHint = "Open Bank, CIBIL & IPO tab to launch NSE Emerge SME IPO."
            )
            else -> AdvisorRecommendation(
                priorityBadge = "SEASONAL EDGE",
                headline = season.businessTip,
                reason = "Current season: ${season.name} (${season.monthsLabel}) • Market: ${getEconomy(state).name}.",
                actionHint = "Park surplus idle cash in a 14-day Bank FD or stock ETFs while keeping 10+ days cash runway."
            )
        }
    }

    fun getComplianceScore(state: GameState): Int {
        var score = 25
        for (licId in state.licenses) {
            val lic = GameCatalog.licenses.firstOrNull { it.id == licId }
            if (lic != null) score += lic.trustBonus
        }
        return min(100, score)
    }

    data class GoalStatus(
        val goal: BusinessGoalStep,
        val progress: Float,
        val progressLabel: String,
        val isReadyToClaim: Boolean
    )

    fun getCurrentBusinessGoal(state: GameState): GoalStatus? {
        val nextGoal = GameCatalog.businessGoals.firstOrNull { it.id !in state.completedGoalIds } ?: return null
        val netWorth = getNetWorth(state)
        val staffCount = getStaffSummary(state).count
        val hasUpgradedOrBranched = state.ownedBusinesses.any { it.level > 1 || it.branches > 1 }
        val hasTech = state.unlockedUpgrades.isNotEmpty()
        val hasContract = state.activeContracts.isNotEmpty() || state.logs.any { it.text.contains("Contract Completed") }
        val hasNewCity = state.unlockedCities.isNotEmpty()

        return when (nextGoal.id) {
            "goal_cash_25k" -> {
                val p = (state.cash.coerceAtLeast(0L).toFloat() / 25_000f).coerceIn(0f, 1f)
                GoalStatus(nextGoal, p, "${formatINR(state.cash)} / ₹25,000", state.cash >= 25_000L)
            }
            "goal_hire_1" -> {
                val p = if (staffCount >= 1) 1f else 0f
                GoalStatus(nextGoal, p, "$staffCount / 1 Staff Hired", staffCount >= 1)
            }
            "goal_upgrade_1" -> {
                val p = if (hasUpgradedOrBranched) 1f else 0.25f
                GoalStatus(nextGoal, p, if (hasUpgradedOrBranched) "Done!" else "Lvl 1 (1 Branch)", hasUpgradedOrBranched)
            }
            "goal_tech_1" -> {
                val p = if (hasTech) 1f else 0f
                GoalStatus(nextGoal, p, "${state.unlockedUpgrades.size} / 1 Tech Upgrade", hasTech)
            }
            "goal_contract_1" -> {
                val p = if (hasContract) 1f else 0f
                GoalStatus(nextGoal, p, if (hasContract) "Contract Active!" else "0 / 1 Contracts", hasContract)
            }
            "goal_city_1" -> {
                val p = if (hasNewCity) 1f else 0f
                GoalStatus(nextGoal, p, "${state.unlockedCities.size} / 1 New City", hasNewCity)
            }
            "goal_nw_15l" -> {
                val p = (netWorth.coerceAtLeast(0L).toFloat() / 1_500_000f).coerceIn(0f, 1f)
                GoalStatus(nextGoal, p, "${formatINR(netWorth)} / ₹15,00,000", netWorth >= 1_500_000L)
            }
            else -> GoalStatus(nextGoal, 0f, "In Progress", false)
        }
    }

    fun detectActiveSituations(state: GameState): Set<String> {
        val tags = mutableSetOf<String>()
        if (state.cash < 15_000L) tags.add("LOW_CASH")
        if (state.cash >= 250_000L) tags.add("HIGH_CASH_SURPLUS")
        if (state.profitStreakDays >= 7) tags.add("PROFIT_STREAK")
        if (state.udhaarReceivable > 15_000L) tags.add("HIGH_UDHAAR")
        if (state.ownedBusinesses.any { (it.lastPnL?.capacityPct ?: 0) >= 85 }) tags.add("OVER_CAPACITY")
        if (state.ownedBusinesses.any { it.rating < 3.95 }) tags.add("LOW_RATING")
        if (state.founder.stress >= 58) tags.add("HIGH_STRESS")
        if (state.totalDebt >= 75_000L) tags.add("HIGH_DEBT")
        if (state.cibilScore >= 780) tags.add("HIGH_CIBIL")
        if (getStaffSummary(state).count == 0 && state.totalDays >= 4L) tags.add("NO_STAFF")
        if (state.ownedBusinesses.any { it.branches >= 2 }) tags.add("MULTI_BRANCH")
        if (state.unlockedCities.isNotEmpty()) tags.add("MULTI_CITY")
        if (state.unlockedUpgrades.isEmpty() && state.totalDays >= 5L) tags.add("NO_UPGRADES")
        if (state.ipoState.isListed) tags.add("IPO_LISTED")
        if (getCashRunwayDays(state) < 7 && state.totalDays >= 3L) tags.add("LOW_STOCK_RUNWAY")
        if (state.ownedBusinesses.any {
                val p = it.lastPnL
                p != null && p.grossSales > 0L && (p.netProfit.toDouble() / p.grossSales.toDouble()) < 0.08
            }) tags.add("STRESSED_MARGINS")

        val econName = getEconomy(state).name
        if (econName.contains("Festive")) tags.add("FESTIVE_BOOM")
        if (econName.contains("Monsoon")) tags.add("MONSOON")
        if (econName.contains("Inflation")) tags.add("INFLATION")
        return tags
    }

    fun adaptScenarioToState(raw: BusinessEvent, state: GameState): BusinessEvent {
        val activeBiz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: state.ownedBusinesses.firstOrNull()
        val bizName = if (activeBiz != null) getTemplate(activeBiz.id).name else "Your Business"
        val city = state.cityName
        val company = state.companyName
        val topCity = state.unlockedCities.lastOrNull()?.let { cId ->
            GameCatalog.expansionCities.firstOrNull { it.id == cId }?.name
        } ?: "Udupi & Manipal"
        val cityCount = (1 + state.unlockedCities.size).toString()
        val scale = if (raw.scalableMoney) getStageScaleMultiplier(state) else 1L

        fun fillTokens(text: String): String {
            return text
                .replace("{CITY}", city)
                .replace("{COMPANY}", company)
                .replace("{BIZ}", bizName)
                .replace("{TOP_CITY}", topCity)
                .replace("{CITY_COUNT}", cityCount)
                .replace("{CIBIL_SCORE}", state.cibilScore.toString())
        }

        val adaptedChoices = raw.choices.map { ch ->
            val scaledCash = ch.cashDelta * scale
            val scaledProfit = ch.profitBoost * scale
            val scaledUdhaar = ch.udhaarDelta * scale
            val netMoney = scaledCash + scaledProfit

            val updatedLabel = if (scale > 1L && (scaledCash != 0L || scaledProfit != 0L)) {
                val baseTitle = ch.label.substringBefore("(").trim()
                val effectText = when {
                    scaledCash < 0L && scaledProfit > 0L -> "Spend ${formatINR(abs(scaledCash))} → +${formatINR(scaledProfit)}"
                    netMoney > 0L -> "+${formatINR(netMoney)}"
                    netMoney < 0L -> formatINR(netMoney)
                    else -> ""
                }
                if (effectText.isNotEmpty()) "$baseTitle ($effectText)" else fillTokens(ch.label)
            } else {
                fillTokens(ch.label)
            }

            ch.copy(
                label = updatedLabel,
                cashDelta = scaledCash,
                profitBoost = scaledProfit,
                udhaarDelta = scaledUdhaar,
                logText = fillTokens(ch.logText)
            )
        }

        return raw.copy(
            title = fillTokens(raw.title),
            description = fillTokens(raw.description),
            choices = adaptedChoices
        )
    }

    fun ensureDefaultTreasuryPrices(state: GameState): Map<String, Double> {
        if (state.treasuryPrices.isNotEmpty()) return state.treasuryPrices
        return GameCatalog.treasuryStocks.associate { it.symbol to it.basePrice }
    }


    fun defaultProductsForBusiness(bizId: String, branchCount: Int = 1): List<OwnedProductState> {
        val skus = GameCatalog.businessProductSkus[bizId] ?: return emptyList()
        val mult = max(1, branchCount)
        return skus.map { sku ->
            val maxS = sku.maxStock * mult
            OwnedProductState(
                skuId = sku.id,
                name = sku.name,
                stockUnits = (maxS * 0.75).roundToInt(),
                maxStock = maxS,
                sellingPrice = sku.basePrice,
                unitCost = sku.baseCost,
                demandShare = sku.demandShare
            )
        }
    }

    fun ensureProducts(biz: OwnedBusiness): OwnedBusiness {
        if (biz.products.isNotEmpty()) return biz
        return biz.copy(products = defaultProductsForBusiness(biz.id, biz.branches))
    }

    fun getProductStockFulfillmentFactor(biz: OwnedBusiness): Double {
        if (biz.products.isEmpty()) return 1.0
        var availableShare = 0.0
        for (p in biz.products) {
            if (p.stockUnits > 0) availableShare += p.demandShare
        }
        return availableShare.coerceIn(0.20, 1.0)
    }

    fun getShopConditionFactor(biz: OwnedBusiness): Double {
        return when {
            biz.shopCondition >= 80 -> 1.0
            biz.shopCondition >= 60 -> 0.94
            biz.shopCondition >= 40 -> 0.85
            else -> 0.72
        }
    }

    fun createNewGame(
        playerName: String,
        cityName: String,
        companyName: String,
        startCash: Long,
        startDebt: Long,
        starterBizId: String
    ): GameState {
        val cleanPlayer = playerName.trim().ifEmpty { "Dhanush" }
        val cleanCity = cityName.trim().ifEmpty { "Brahmavara, Karnataka" }
        val cleanCompany = companyName.trim().ifEmpty { "Coastal Bharat Enterprises" }
        val starter = getTemplate(starterBizId)
        val remainingCash = max(2_000L, startCash - starter.setupCost)
        val now = System.currentTimeMillis()
        val initialPrices = GameCatalog.treasuryStocks.associate { it.symbol to it.basePrice }
        val initialInventory = starter.baseUnitCost.toLong() * starter.baseDailyCustomers.toLong() * 3L

        val initialBiz = OwnedBusiness(
            id = starter.id,
            level = 1,
            branches = 1,
            priceMultiplier = 1.0f,
            qualityMultiplier = 1.0f,
            weeklyMarketing = 500L,
            udhaarPercent = starter.defaultUdhaarPct,
            rating = 4.10,
            shopCondition = 100,
            autoRestock = true,
            industryOps = IndustryOperationsEngine.ensureDefaults(starter.id, IndustryOpsState()),
            products = defaultProductsForBusiness(starter.id, 1)
        )

        val initTxns = recordCashTxn(
            list = emptyList(),
            dayNumber = 1L,
            category = "CAPITAL",
            title = "Initial Setup (${starter.name})",
            detail = "Started ${starter.name} in $cleanCity from ${formatINR(startCash)} seed cash",
            amountDelta = -starter.setupCost,
            balanceAfter = remainingCash
        )

        val starterRate = getInterestRateForCibil(725)
        val initialLoans = if (startDebt > 0L) {
            val emi = max(1_000L, ((startDebt / 12.0) + (startDebt * starterRate / 12.0)).roundToLong())
            listOf(
                LoanRecord(
                    id = "loan_starter_1",
                    lenderName = "SBI MSME Starter Loan",
                    originalPrincipal = startDebt,
                    outstandingPrincipal = startDebt,
                    annualInterestRate = starterRate,
                    emiAmount = emi,
                    startDay = 1L,
                    maturityDay = 361L,
                    remainingInstallments = 12,
                    collateralNote = "Initial Startup Credit Facility",
                    status = "ACTIVE"
                )
            )
        } else {
            emptyList()
        }

        val baseState = GameState(
            playerName = cleanPlayer,
            cityName = cleanCity,
            companyName = cleanCompany,
            totalDays = 1L,
            dayProgressMillis = 0L,
            lastTickEpochMillis = now,
            isLiveClockRunning = true,
            week = 1,
            year = 1,
            cash = remainingCash,
            udhaarReceivable = 0L,
            supplierPayable = 0L,
            inventoryValue = initialInventory,
            cibilScore = 725,
            totalDebt = startDebt,
            activeLoans = initialLoans,
            loanInterestRate = starterRate,
            selectedBizId = starter.id,
            shareCapitalPaidIn = max(0L, startCash - startDebt),
            previousPeriodNetWorth = max(0L, startCash - startDebt),
            newsFeed = listOf(BusinessNewsItem(1L, "LAUNCH", "$cleanPlayer launches $cleanCompany in $cleanCity with ${starter.name}!")),
            ownedBusinesses = listOf(initialBiz),
            rivals = GameCatalog.initialRivals,
            treasuryPrices = initialPrices,
            ipoState = IpoState(tickerSymbol = generateTickerSymbol(cleanCompany)),
            cashTransactions = initTxns,
            logs = listOf(
                LedgerLog(
                    LogType.GOOD,
                    "Day 1: $cleanPlayer started ${starter.name} in $cleanCity (${formatINR(starter.setupCost)} setup). Live clock running (2h real = 1 game day)."
                )
            )
        )
        val governed = CorporateManager.ensureGovernanceInitialized(baseState)
        val recalculated = recalculatePreview(governed)
        val startNw = getNetWorth(recalculated)
        return recalculated.copy(netWorthHistory = listOf(startNw))
    }

    fun calculateBusinessWeek(
        state: GameState,
        biz: OwnedBusiness,
        applyVariance: Boolean
    ): WeeklyPnL {
        val tpl = getTemplate(biz.id)
        val econ = getEconomy(state)
        val season = getCurrentSeason(state)
        val staff = getStaffSummary(state)
        val bizCount = max(1, state.ownedBusinesses.size)
        val branchFactor = 1.0 + (biz.branches - 1) * 0.85
        val cityDemandMult = getCityDemandMultiplier(state)

        val hasPos = "upg_pos_billing" in state.unlockedUpgrades
        val hasWhatsappCrm = "upg_whatsapp_crm" in state.unlockedUpgrades
        val hasSolar = "upg_solar_grid" in state.unlockedUpgrades
        val hasColdChain = "upg_cold_chain" in state.unlockedUpgrades

        val sellingPrice = max(1, (tpl.basePrice * biz.priceMultiplier).roundToInt())
        val supplier = getSupplierPartner(biz.selectedSupplierId)
        val ctoCostMult = if ("exec_cto" in state.hiredExecutiveIds) (1.0 - (0.08 * getExecutiveSkillBonusMultiplier(state, "exec_cto"))).coerceIn(0.82, 0.95) else 1.0
        val rdCostMult = (1.0 - min(0.12, state.departmentBudgets.rdBudgetWeekly / 250_000.0))
        val bulkDiscount = (if (biz.bulkStockDiscountWeeks > 0) 0.90 else 1.0) * getWarehouseCogsDiscount(state)
        val hasPriceHedge = SupplyChainEngine.hasCommodityPriceHedge(state)
        val sectorMacroMult = EconomyEngine.getSectorFuelAndMacroCostMultiplier(biz.id, state.macroEconomy, hasPriceHedge)
        val patentCostMult = getPatentCostReductionMultiplier(state)
        val indCostMult = IndustryOperationsEngine.getIndustryCostMultiplier(biz, state)
        val factorySupplyDiscount = SupplyChainEngine.getTotalFactoryCostDiscountMultiplier(state, biz.id)
        val unitCost = max(1, (tpl.baseUnitCost * biz.qualityMultiplier * econ.costMult * season.costMult * bulkDiscount * supplier.costMultiplier * ctoCostMult * rdCostMult * sectorMacroMult * patentCostMult * indCostMult * factorySupplyDiscount).roundToInt())

        val priceFactor = (1.0 / biz.priceMultiplier.toDouble()).pow(1.35)
        val qualityFactor = 0.75 + (biz.qualityMultiplier * 0.28)
        val marketingFactor = 1.0 + min(0.45, sqrt(biz.weeklyMarketing / 2500.0) * 0.12)
        val udhaarFactor = 1.0 + (biz.udhaarPercent / 100.0) * 0.25
        val complaintPenalty = (1.0 - (biz.openComplaints * 0.035)).coerceIn(0.65, 1.0)
        val delayPenalty = if (biz.supplierDelayDays > 0) 0.86 else 1.0
        val moraleFactor = 0.85 + (biz.employeeMorale.coerceIn(20, 100) / 100.0) * 0.25
        val ratingFactor = (0.80 + (biz.rating / 5.0) * 0.30) * getShopConditionFactor(biz) * getProductStockFulfillmentFactor(biz) * complaintPenalty * delayPenalty * moraleFactor
        val flashSaleBoost = if (biz.flashSaleDaysRemaining > 0) 1.25 else 1.0
        val cmoBoost = if ("exec_cmo" in state.hiredExecutiveIds) 1.15 else 1.0
        val deptMktBoost = 1.0 + min(0.25, state.departmentBudgets.marketingBudgetWeekly / 200_000.0)
        val gdpBoost = (1.0 + ((state.macroEconomy.gdpGrowthPct - 6.5) * 0.025)).coerceIn(0.88, 1.18)
        val loyaltyBoost = 0.88 + (biz.customerLoyaltyScore.coerceIn(10, 100) / 100.0) * 0.24
        val patentDemBoost = getPatentDemandMultiplier(state)
        val indDemMult = IndustryOperationsEngine.getIndustryDemandMultiplier(biz, state)
        val execPerfMult = CorporateManager.getExecutiveGroupPerformanceMultiplier(state)
        val crmBoost = (if (hasWhatsappCrm) 1.14 else 1.0) * (if ("exec_regional" in state.hiredExecutiveIds) 1.18 else 1.0) * (if ("exec_ceo" in state.hiredExecutiveIds) 1.15 else 1.0) * cmoBoost * deptMktBoost * gdpBoost * loyaltyBoost * patentDemBoost * indDemMult * execPerfMult
        val variance = if (applyVariance) Random.nextDouble(0.93, 1.08) else 1.0

        val rawDailyDemand = tpl.baseDailyCustomers *
            branchFactor *
            cityDemandMult *
            (1.0 + (biz.level - 1) * 0.35) *
            priceFactor *
            qualityFactor *
            marketingFactor *
            udhaarFactor *
            ratingFactor *
            econ.demandMult *
            season.demandMult *
            (1.0 + staff.demandBoost) *
            flashSaleBoost *
            crmBoost *
            variance

        val posCapMult = (if (hasPos) 1.12 else 1.0) * (if ("exec_coo" in state.hiredExecutiveIds) 1.25 else 1.0)
        val factoryCapBonus = SupplyChainEngine.getFactoryCapacityBonus(state, biz.id)
        val maxCap = (tpl.maxDailyCapacity * branchFactor * posCapMult * (1.0 + (biz.level - 1) * 0.45)).roundToInt() +
            ((staff.totalCapacity + getWelfareCapacityBonus(state)) / bizCount) + factoryCapBonus

        val actualDaily = max(4, min(maxCap, rawDailyDemand.roundToInt()))
        val weeklyUnits = actualDaily * 7

        // Revenue excluding GST + genuinely distinct sector-native economics
        val baseWeeklySales = weeklyUnits.toLong() * sellingPrice.toLong()
        val sectorEcon = IndustryOperationsEngine.computeIndustryWeeklyEconomics(biz, state, baseWeeklySales)
        val grossSales = max(1L, baseWeeklySales + sectorEcon.sectorRevenueAddon)
        val newUdhaarGiven = (grossSales * (biz.udhaarPercent / 100.0)).roundToLong()
        val cashUpiSales = grossSales - newUdhaarGiven

        // Direct Expenses (COGS + Spoilage + Sector Direct Costs)
        val cogs = (weeklyUnits.toLong() * unitCost.toLong()) + sectorEcon.sectorDirectCostAddon
        val spoilageMult = (if (biz.qualityMultiplier > 1.15f) 1.15 else 1.0) * (if (hasColdChain) 0.55 else 1.0)
        val spoilage = (cogs * tpl.spoilageRate * spoilageMult).roundToLong()
        val grossProfit = grossSales - cogs - spoilage
        val grossMarginPct = if (grossSales > 0L) (grossProfit.toDouble() / grossSales.toDouble()) * 100.0 else 0.0

        // Operating Expenses ONLY (strictly EXCLUDES COGS, GST, Interest, Depreciation & Income Tax!)
        val cityCostMult = getCityOperatingCostMultiplier(state) * (SupplyChainEngine.getStateOperatingCostMultiplier(state) * 0.5 + 0.5)
        val rent = (tpl.weeklyRent * (1.0 + (biz.level - 1) * 0.25 + (biz.branches - 1) * 0.70) * getRealEstateRentDiscountMultiplier(state) * cityCostMult).roundToLong()
        val utilLoad = 0.70 + 0.30 * (actualDaily.toDouble() / max(1, maxCap).toDouble())
        val solarMult = if (hasSolar) 0.75 else 1.0
        val utilities = (tpl.weeklyUtilities * branchFactor * utilLoad * econ.costMult * season.costMult * solarMult * state.macroEconomy.fuelCostIndex).roundToLong()
        val maintenance = (tpl.weeklyMaintenance * (1.0 + (biz.level - 1) * 0.20 + (biz.branches - 1) * 0.60)).roundToLong() + (getWarehouseWeeklyHoldCost(state) / bizCount) + sectorEcon.sectorOpexAddon
        val marketing = biz.weeklyMarketing
        val allocatedWages = staff.totalWages / bizCount
        val staffPfEsic = if (staff.count >= 4) (allocatedWages * 0.12).roundToLong() else 0L
        val platformAndPosFees = (cashUpiSales * tpl.platformFeeRate).roundToLong()

        val pureOperatingExpenses = allocatedWages + staffPfEsic + rent + utilities + marketing + maintenance + platformAndPosFees
        val ebitda = grossProfit - pureOperatingExpenses

        // Non-cash Depreciation -> EBIT (Operating Profit)
        val grossAssetBase = (tpl.setupCost * biz.level) + (tpl.setupCost * 0.75 * max(0, biz.branches - 1)).roundToLong()
        val equipmentDepreciation = (grossAssetBase * tpl.equipmentDepreciationRate).roundToLong()
        val ebit = ebitda - equipmentDepreciation

        // Financing Cost (Interest) -> Profit Before Tax (PBT)
        val appliedLoanRate = if (state.totalDebt > 0L && state.loanInterestRate > 0.0) {
            state.loanInterestRate
        } else {
            getEffectiveLoanRate(state)
        }
        val allocatedInterest = ((state.totalDebt * (appliedLoanRate / 52.0)) / bizCount).roundToLong()
        val profitBeforeTax = ebit - allocatedInterest

        // Income Tax Provision -> Net Profit (PAT)
        val incomeTaxRate = when {
            profitBeforeTax <= 5_000L -> 0.0
            state.ipoState.isListed || getNetWorth(state) >= 1_500_000L -> 0.2517
            else -> 0.12
        }
        val incomeTaxProvision = if (profitBeforeTax > 5_000L) {
            (profitBeforeTax * incomeTaxRate).roundToLong()
        } else {
            0L
        }
        val netProfitAfterTax = profitBeforeTax - incomeTaxProvision

        // Separate GST Liability Ledger (pass-through tax liability, NOT deducted from EBITDA!)
        val outputGst = (grossSales * tpl.gstRate).roundToLong()
        val hasGstReg = state.licenses.contains("gst_reg")
        val rawItc = if (hasGstReg) ((cogs + utilities + maintenance) * tpl.gstRate * 0.85).roundToLong() else 0L
        val cfoItcExtra = if ("exec_cfo" in state.hiredExecutiveIds) 0.15 else 0.0
        val itcBonus = (rawItc * (staff.gstEfficiency + cfoItcExtra)).roundToLong()
        val totalItc = rawItc + itcBonus
        val netGstPayable = max(0L, outputGst - totalItc)

        val netProfitPerOrder = if (weeklyUnits > 0) netProfitAfterTax.toDouble() / weeklyUnits.toDouble() else 0.0

        val fixedCosts = pureOperatingExpenses + allocatedInterest + equipmentDepreciation
        val contribRatio = if (sellingPrice > 0) max(0.10, (sellingPrice - unitCost).toDouble() / sellingPrice.toDouble()) else 0.30
        val breakEvenSales = (fixedCosts / contribRatio).roundToLong()

        return WeeklyPnL(
            businessId = biz.id,
            businessName = tpl.name,
            sellingPrice = sellingPrice,
            unitCost = unitCost,
            actualDailyCustomers = actualDaily,
            maxCapacity = maxCap,
            capacityPct = min(100, ((actualDaily.toDouble() / max(1, maxCap)) * 100.0).roundToInt()),
            weeklyUnits = weeklyUnits,
            grossSales = grossSales,
            cashUpiSales = cashUpiSales,
            newUdhaarGiven = newUdhaarGiven,
            cogs = cogs,
            spoilage = spoilage,
            grossProfit = grossProfit,
            grossMarginPct = grossMarginPct,
            allocatedWages = allocatedWages,
            staffPfEsic = staffPfEsic,
            rent = rent,
            utilities = utilities,
            marketing = marketing,
            maintenance = maintenance,
            platformAndPosFees = platformAndPosFees,
            allocatedInterest = allocatedInterest,
            outputGst = outputGst,
            inputTaxCredit = totalItc,
            netGstPayable = netGstPayable,
            ebitda = ebitda,
            equipmentDepreciation = equipmentDepreciation,
            ebit = ebit,
            sectorBreakdownNote = sectorEcon.breakdownNote,
            profitBeforeTax = profitBeforeTax,
            incomeTaxProvision = incomeTaxProvision,
            totalOperatingExpenses = pureOperatingExpenses,
            netProfit = netProfitAfterTax,
            netProfitPerOrder = netProfitPerOrder,
            breakEvenWeeklySales = breakEvenSales
        )
    }

    fun recalculatePreview(state: GameState): GameState {
        val updated = state.ownedBusinesses.map { rawBiz ->
            val biz = ensureProducts(rawBiz)
            val pnl = calculateBusinessWeek(state, biz, applyVariance = false)
            val bridge = CashFlowBridge(
                netProfit = pnl.netProfit,
                addBackDepreciation = pnl.equipmentDepreciation,
                lessNewUdhaar = -pnl.newUdhaarGiven,
                udhaarCollected = 0L,
                netCashImpact = pnl.netProfit + pnl.equipmentDepreciation - pnl.newUdhaarGiven
            )
            biz.copy(lastPnL = pnl, lastCashBridge = bridge)
        }
        val ensuredPrices = ensureDefaultTreasuryPrices(state)
        val ensuredIpo = if (state.ipoState.tickerSymbol.isBlank()) {
            state.ipoState.copy(tickerSymbol = generateTickerSymbol(state.companyName))
        } else {
            state.ipoState
        }
        val preservedLoanRate = if (state.totalDebt > 0L && state.loanInterestRate > 0.0) {
            state.loanInterestRate
        } else {
            getEffectiveLoanRate(state)
        }
        return state.copy(
            ownedBusinesses = updated,
            treasuryPrices = ensuredPrices,
            ipoState = ensuredIpo,
            loanInterestRate = preservedLoanRate
        )
    }

    fun evaluateAchievements(state: GameState): GameState {
        val unlocked = state.unlockedAchievements.toMutableSet()
        var newlyUnlocked: VyaparAchievement? = state.latestUnlockedAchievement
        var bonusCash = 0L
        var bonusRep = 0
        val logs = state.logs.toMutableList()
        var txns = state.cashTransactions
        var runningCash = state.cash
        val netWorth = getNetWorth(state)
        val totalBranches = state.ownedBusinesses.sumOf { it.branches }

        for (ach in GameCatalog.achievements) {
            if (ach.id in unlocked) continue
            val met = when (ach.id) {
                "ach_first_lakh" -> state.cash >= 100_000L
                "ach_contract_pro" -> state.activeContracts.isNotEmpty() || state.logs.any { it.text.contains("Contract Completed") }
                "ach_multi_venture" -> state.ownedBusinesses.size >= 2
                "ach_branch_network" -> totalBranches >= 3
                "ach_city_network" -> state.unlockedCities.isNotEmpty()
                "ach_tech_pioneer" -> state.unlockedUpgrades.size >= 3
                "ach_cibil_elite" -> state.cibilScore >= 800
                "ach_govt_compliant" -> state.licenses.size >= GameCatalog.licenses.size
                "ach_district_owner" -> netWorth >= 1_500_000L
                "ach_rival_buyout" -> state.rivals.any { it.acquired }
                "ach_dalal_ipo" -> state.ipoState.isListed
                "ach_ipo_tycoon" -> netWorth >= 50_000_000L
                else -> false
            }
            if (met) {
                unlocked.add(ach.id)
                newlyUnlocked = ach
                bonusCash += ach.cashReward
                bonusRep += ach.reputationReward
                runningCash += ach.cashReward
                txns = recordCashTxn(
                    list = txns,
                    dayNumber = state.totalDays,
                    category = "MILESTONE GRANT",
                    title = "Milestone Reward: ${ach.title}",
                    detail = ach.subtitle,
                    amountDelta = ach.cashReward,
                    balanceAfter = runningCash
                )
                logs.add(
                    0,
                    LedgerLog(
                        LogType.GOOD,
                        "Milestone Unlocked: '${ach.title}' (+${formatINR(ach.cashReward)} bonus, +${ach.reputationReward} Reputation)!"
                    )
                )
            }
        }

        if (bonusCash == 0L && bonusRep == 0) return state

        return state.copy(
            cash = runningCash,
            founder = state.founder.copy(reputation = min(100, state.founder.reputation + bonusRep)),
            unlockedAchievements = unlocked.toList(),
            latestUnlockedAchievement = newlyUnlocked,
            cashTransactions = txns,
            logs = logs.take(55)
        )
    }

    fun syncRealTime(state: GameState, nowMillis: Long, isResume: Boolean): GameState {
        val prevEpoch = if (state.lastTickEpochMillis <= 0L) nowMillis else state.lastTickEpochMillis
        val elapsedRealMs = max(0L, nowMillis - prevEpoch)

        if (!state.isLiveClockRunning) {
            return state.copy(lastTickEpochMillis = nowMillis)
        }

        val combinedProgress = state.dayProgressMillis + elapsedRealMs
        val rawCompletedDays = (combinedProgress / REAL_MILLIS_PER_GAME_DAY).toInt()
        val leftoverProgress = combinedProgress % REAL_MILLIS_PER_GAME_DAY

        if (rawCompletedDays <= 0) {
            return state.copy(
                dayProgressMillis = leftoverProgress,
                lastTickEpochMillis = nowMillis
            )
        }

        val daysToSimulate = min(60, rawCompletedDays)
        val reportTitle = if (isResume) {
            val realHours = elapsedRealMs / 3_600_000L
            val realMins = (elapsedRealMs % 3_600_000L) / 60_000L
            "Offline Summary (${realHours}h ${realMins}m away)"
        } else {
            null
        }

        val simulated = advanceDays(
            state = state.copy(dayProgressMillis = leftoverProgress, lastTickEpochMillis = prevEpoch),
            days = daysToSimulate,
            reportTitle = reportTitle
        )
        val actualSimulatedDays = max(0L, simulated.totalDays - state.totalDays)
        val unsimulatedDays = max(0L, rawCompletedDays.toLong() - actualSimulatedDays)
        val effectiveEpoch = if (unsimulatedDays > 0L) {
            prevEpoch + (actualSimulatedDays * REAL_MILLIS_PER_GAME_DAY)
        } else {
            nowMillis
        }
        return simulated.copy(
            dayProgressMillis = leftoverProgress,
            lastTickEpochMillis = effectiveEpoch
        )
    }

    fun advanceDays(
        state: GameState,
        days: Int,
        reportTitle: String? = null
    ): GameState {
        val safeDays = max(1, days)
        var working = state
        var batchRevenue = 0L
        var batchNetProfit = 0L
        var batchUdhaarCollected = 0L
        val startingCash = state.cash
        val newLogs = state.logs.toMutableList()
        var txns = state.cashTransactions
        var triggeredEvent = working.activeEvent
        var triggeredSituationLabel = working.activeEventSituationLabel
        val recentTitles = working.recentEventTitles.toMutableList()
        val nwHist = working.netWorthHistory.toMutableList()
        val profitHist = working.dailyProfitHistory.toMutableList()
        var streakDays = working.profitStreakDays
        var supplierLateCibilPenalty = 0
        var lastEventDayTracker = working.lastEventDay
        var daysActuallySimulated = 0

        for (step in 1..safeDays) {
            daysActuallySimulated = step
            val dayNum = working.totalDays + 1L
            supplierLateCibilPenalty = 0
            val econ = getEconomy(working)
            val hasAccountant = (working.staffCounts["accountant"] ?: 0) > 0
            val dailyCollectionRate = if (hasAccountant) 0.22 else 0.15
            val dailyBadDebt = (working.udhaarReceivable * econ.creditRisk * 0.04).roundToLong()
            val collectedToday = ((working.udhaarReceivable - dailyBadDebt) * dailyCollectionRate).roundToLong()
            var nextUdhaar = max(0L, working.udhaarReceivable - collectedToday - dailyBadDebt)

            var dayRevenue = 0L
            var dayProfit = 0L
            var dayNewUdhaar = 0L
            var totalWeeklyCogs = 0L
            var totalDailyVendorCredit = 0L
            var totalDailyGstAccrued = 0L
            var curCash = working.cash

            val isWeekBoundary = (dayNum % 7L == 0L)

            val updatedBusinesses = working.ownedBusinesses.mapIndexed { idx, biz ->
                val tpl = getTemplate(biz.id)
                val weeklyPnl = calculateBusinessWeek(working, biz, applyVariance = true)
                val dailySales = (weeklyPnl.grossSales / 7.0).roundToLong()
                val dailyCashSales = (weeklyPnl.cashUpiSales / 7.0).roundToLong()
                // v31 Fix: Split daily COGS cleanly into 82% immediate cash + 18% vendor credit (total = 100%, never 118%!)
                val dailyTotalCogs = ((weeklyPnl.cogs + weeklyPnl.spoilage) / 7.0).roundToLong()
                val dailyVendorCreditShare = (dailyTotalCogs * 0.18).roundToLong()
                val dailyCogsCash = max(0L, dailyTotalCogs - dailyVendorCreditShare)
                val dailyOpexCash = ((weeklyPnl.totalOperatingExpenses + weeklyPnl.incomeTaxProvision) / 7.0).roundToLong()
                val dailyNetGstAccrued = (weeklyPnl.netGstPayable / 7.0).roundToLong()
                val dailyInterestCash = (weeklyPnl.allocatedInterest / 7.0).roundToLong()
                val dailyProfit = (weeklyPnl.netProfit / 7.0).roundToLong()
                val dailyDep = (weeklyPnl.equipmentDepreciation / 7.0).roundToLong()
                val dailyNewCredit = (weeklyPnl.newUdhaarGiven / 7.0).roundToLong()

                val ratingShift = ((biz.qualityMultiplier - 1.0f) * 0.035) -
                    (if (weeklyPnl.capacityPct > 95) 0.008 else 0.0) + 0.002
                val nextRating = (biz.rating + ratingShift).coerceIn(2.50, 5.00)
                val nextBulkWeeks = if (isWeekBoundary) max(0, biz.bulkStockDiscountWeeks - 1) else biz.bulkStockDiscountWeeks
                val nextFlashDays = max(0, biz.flashSaleDaysRemaining - 1)

                // Exact daily cash accounting
                val ensuredBiz = ensureProducts(biz)
                curCash += dailyCashSales
                curCash -= dailyCogsCash
                curCash -= dailyOpexCash
                curCash -= dailyInterestCash
                if (idx == 0 && collectedToday > 0L) {
                    curCash += collectedToday
                }

                // v31 Fix: Consume product inventory & auto-replenish via daily COGS already paid above (no silent double-charge!)
                val updatedProducts = ensuredBiz.products.map { prod ->
                    val soldQty = max(1, (weeklyPnl.actualDailyCustomers * prod.demandShare).roundToInt())
                    val afterSale = max(0, prod.stockUnits - soldQty)
                    if (ensuredBiz.autoRestock && afterSale < (prod.maxStock * 0.40).roundToInt()) {
                        prod.copy(stockUnits = prod.maxStock)
                    } else {
                        prod.copy(stockUnits = afterSale)
                    }
                }

                val wearDrop = if ("exec_coo" in working.hiredExecutiveIds) 1 else (if (weeklyPnl.capacityPct >= 85) 3 else 1)
                var nextCondition = if (isWeekBoundary) {
                    max(25, ensuredBiz.shopCondition - wearDrop)
                } else {
                    ensuredBiz.shopCondition
                }
                if (working.corporateOffice.autoRepairShops && nextCondition < 80) {
                    val autoRepairFee = max(1_200L, (tpl.setupCost * 0.004 * (100 - nextCondition)).roundToLong())
                    if (curCash >= autoRepairFee) {
                        curCash -= autoRepairFee
                        nextCondition = 100
                        txns = recordCashTxn(
                            txns, dayNum, "AUTO REPAIR",
                            "Auto-Refreshed ${tpl.name} to 100%",
                            "Corporate HQ preventive maintenance",
                            -autoRepairFee, curCash
                        )
                    }
                }

                if (safeDays == 1 || step == safeDays || isWeekBoundary) {
                    if (dailyCashSales > 0L) {
                        txns = recordCashTxn(
                            txns, dayNum, "SALES INFLOW",
                            "${tpl.name} Cash & UPI Sales",
                            "${weeklyPnl.actualDailyCustomers} buyers × ${formatPrice(weeklyPnl.sellingPrice.toDouble())} (after ${biz.udhaarPercent}% Udhaar)",
                            dailyCashSales, curCash
                        )
                    }
                    if (dailyCogsCash > 0L) {
                        txns = recordCashTxn(
                            txns, dayNum, "STOCK / COGS",
                            "${tpl.name} Raw Materials & Stock",
                            "Daily cash COGS (82% cash, 18% vendor credit) @ ${formatPrice(weeklyPnl.unitCost.toDouble())}/unit (${econ.name})",
                            -dailyCogsCash, curCash
                        )
                    }
                    if (dailyOpexCash > 0L) {
                        txns = recordCashTxn(
                            txns, dayNum, "SHOP OPEX & TAX",
                            "${tpl.name} Rent, Staff, Power & Income Tax",
                            "Daily wages, rent, utilities, marketing, POS fees & income tax share",
                            -dailyOpexCash, curCash
                        )
                    }
                    if (dailyInterestCash > 0L) {
                        txns = recordCashTxn(
                            txns, dayNum, "LOAN INTEREST",
                            "${tpl.name} Daily Debt Interest",
                            "Allocated interest @ ${String.format(Locale.US, "%.2f%%", working.loanInterestRate * 100.0)} p.a.",
                            -dailyInterestCash, curCash
                        )
                    }
                    if (idx == 0 && collectedToday > 0L) {
                        txns = recordCashTxn(
                            txns, dayNum, "UDHAAR COLLECTED",
                            "Customer Khata / Udhaar Recovery",
                            "Collected ${if (hasAccountant) "22%" else "15%"} of pending Udhaar into bank",
                            collectedToday, curCash
                        )
                    }
                }

                dayRevenue += dailySales
                dayProfit += dailyProfit
                dayNewUdhaar += dailyNewCredit
                totalWeeklyCogs += (weeklyPnl.cogs + weeklyPnl.spoilage)
                totalDailyVendorCredit += dailyVendorCreditShare
                totalDailyGstAccrued += dailyNetGstAccrued

                val supInfo = getSupplierPartner(ensuredBiz.selectedSupplierId)
                var nextComplaints = ensuredBiz.openComplaints
                var nextDelay = max(0, ensuredBiz.supplierDelayDays - 1)
                if (isWeekBoundary) {
                    if (supInfo.reliabilityPct < 90 && Random.nextDouble() < 0.35) {
                        nextDelay = 2
                        nextComplaints = min(10, nextComplaints + 2)
                    } else if (supInfo.reliabilityPct < 98 && Random.nextDouble() < 0.18) {
                        nextComplaints = min(10, nextComplaints + 1)
                    }
                    if ("exec_cto" in working.hiredExecutiveIds && nextComplaints > 0) {
                        nextComplaints = max(0, nextComplaints - 1)
                    }
                }
                // Delegation: Auto-resolve client complaints if COO or CHRO hired
                if (working.delegationPolicy.autoResolveComplaints &&
                    ("exec_coo" in working.hiredExecutiveIds || "exec_hr" in working.hiredExecutiveIds) &&
                    nextComplaints > 0
                ) {
                    val resolveFee = nextComplaints * 450L
                    if (curCash >= resolveFee) {
                        val resolvedCount = nextComplaints
                        curCash -= resolveFee
                        nextComplaints = 0
                        txns = recordCashTxn(
                            txns, dayNum, "AUTO SUPPORT",
                            "Auto-Resolved $resolvedCount Complaint(s) (${tpl.name})",
                            "Delegated executive client goodwill credit",
                            -resolveFee, curCash
                        )
                    }
                }
                val moraleDelta = if (isWeekBoundary) {
                    (if ("exec_hr" in working.hiredExecutiveIds) 4 else 0) +
                        (if (working.departmentBudgets.hrBudgetWeekly >= 15_000L) 3 else 0) -
                        (if (weeklyPnl.capacityPct >= 92) 3 else 0)
                } else 0
                val nextMorale = (ensuredBiz.employeeMorale + moraleDelta).coerceIn(25, 100)

                ensuredBiz.copy(
                    rating = nextRating,
                    bulkStockDiscountWeeks = nextBulkWeeks,
                    flashSaleDaysRemaining = nextFlashDays,
                    shopCondition = nextCondition,
                    customerLoyaltyScore = if (isWeekBoundary) (ensuredBiz.customerLoyaltyScore + (if (supInfo.reliabilityPct >= 98) 2 else if (supInfo.reliabilityPct < 85) -2 else 0) + (if ("exec_cmo" in working.hiredExecutiveIds) 2 else 0) - (if (nextComplaints >= 3) 2 else 0)).coerceIn(10, 100) else ensuredBiz.customerLoyaltyScore,
                    industryOps = if (isWeekBoundary) IndustryOperationsEngine.stepWeeklyOpsDrift(ensuredBiz, working) else IndustryOperationsEngine.ensureDefaults(ensuredBiz.id, ensuredBiz.industryOps),
                    openComplaints = nextComplaints,
                    employeeMorale = nextMorale,
                    supplierDelayDays = nextDelay,
                    products = updatedProducts,
                    accumulatedDepreciation = biz.accumulatedDepreciation + dailyDep,
                    lastPnL = weeklyPnl,
                    lastCashBridge = CashFlowBridge(
                        netProfit = weeklyPnl.netProfit,
                        addBackDepreciation = weeklyPnl.equipmentDepreciation,
                        lessNewUdhaar = -weeklyPnl.newUdhaarGiven,
                        udhaarCollected = if (idx == 0) collectedToday * 7L else 0L,
                        netCashImpact = weeklyPnl.netProfit + weeklyPnl.equipmentDepreciation - weeklyPnl.newUdhaarGiven + (if (idx == 0) collectedToday * 7L else 0L)
                    )
                )
            }

            // Working Capital Cycle: Live Inventory Value (preserving bulk stock buffer) & 7-Day Supplier Payable
            val bulkStockBuffer = updatedBusinesses.sumOf { b ->
                if (b.bulkStockDiscountWeeks > 0) {
                    val t = getTemplate(b.id)
                    t.baseUnitCost.toLong() * t.baseDailyCustomers.toLong() * (b.bulkStockDiscountWeeks * 4L)
                } else 0L
            }
            val targetInventory = max(1_500L, (totalWeeklyCogs * 0.45).roundToLong() + bulkStockBuffer)
            val nextInventory = ((working.inventoryValue * 0.85) + (targetInventory * 0.15)).roundToLong()
            val dailyWholesaleCredit = totalDailyVendorCredit
            val supplierPaidToday = (working.supplierPayable * 0.25).roundToLong()
            var nextSupplierPayable = max(0L, working.supplierPayable + dailyWholesaleCredit - supplierPaidToday)
            if (supplierPaidToday > 0L) {
                curCash -= supplierPaidToday
                if (safeDays == 1 || step == safeDays) {
                    txns = recordCashTxn(
                        txns, dayNum, "WHOLESALER BILL",
                        "Paid Supplier Credit Payable",
                        "Settled 25% of pending wholesale credit balance",
                        -supplierPaidToday, curCash
                    )
                }
            }

            // Update 2.4: CFO Delegation Automation
            if (isWeekBoundary && "exec_cfo" in working.hiredExecutiveIds) {
                if (working.delegationPolicy.autoCollectReceivables && nextUdhaar > 5_000L) {
                    val autoRec = (nextUdhaar * 0.30).roundToLong()
                    nextUdhaar -= autoRec
                    curCash += autoRec
                    txns = recordCashTxn(txns, dayNum, "CFO AUTO-A/R", "CFO Collected B2B Receivables", "Delegated automated receivables recovery", autoRec, curCash)
                }
                if (working.delegationPolicy.autoPayWholesalers && nextSupplierPayable > 0L && curCash > nextSupplierPayable + 20_000L) {
                    val autoPay = nextSupplierPayable
                    curCash -= autoPay
                    nextSupplierPayable = 0L
                    txns = recordCashTxn(txns, dayNum, "CFO AUTO-PAY", "CFO Settled Vendor Payables", "Delegated early vendor payment", -autoPay, curCash)
                }
            }

            // Active Supply Contracts
            var contractDailyIncome = 0L
            var contractBonusIncome = 0L
            var contractRepGain = 0
            val remainingContracts = mutableListOf<ActiveContract>()
            for (cnt in working.activeContracts) {
                contractDailyIncome += cnt.dailyPayout
                curCash += cnt.dailyPayout
                if (safeDays == 1 || step == safeDays) {
                    txns = recordCashTxn(
                        txns, dayNum, "B2B CONTRACT",
                        "Contract Payout: ${cnt.clientName}",
                        "${cnt.title} (${max(0, cnt.daysRemaining - 1)} days remaining)",
                        cnt.dailyPayout, curCash
                    )
                }
                val nextDaysRem = cnt.daysRemaining - 1
                if (nextDaysRem <= 0) {
                    contractBonusIncome += cnt.completionBonus
                    contractRepGain += cnt.reputationReward
                    curCash += cnt.completionBonus
                    txns = recordCashTxn(
                        txns, dayNum, "CONTRACT BONUS",
                        "Completed: ${cnt.clientName}",
                        "On-time completion bonus +${cnt.reputationReward} Reputation",
                        cnt.completionBonus, curCash
                    )
                    newLogs.add(
                        0,
                        LedgerLog(
                            LogType.GOOD,
                            "Contract Completed: '${cnt.title}' for ${cnt.clientName}! Bonus +${formatINR(cnt.completionBonus)}."
                        )
                    )
                } else {
                    remainingContracts.add(cnt.copy(daysRemaining = nextDaysRem))
                }
            }
            dayRevenue += contractDailyIncome
            dayProfit += contractDailyIncome + contractBonusIncome

            // Treasury Stock Prices, History & Weekly Dividends
            val currentPrices = ensureDefaultTreasuryPrices(working).toMutableMap()
            val nextStockHist = working.stockPriceHistory.toMutableMap()
            val econBias = (econ.demandMult - 1.0) * 0.015
            for (stock in GameCatalog.treasuryStocks) {
                val oldP = currentPrices[stock.symbol] ?: stock.basePrice
                val macroSectorBias = EconomyEngine.getStockRegimeAndMacroBias(stock.symbol, working.macroEconomy)
                val deltaPct = econBias + macroSectorBias + Random.nextDouble(-stock.volatility, stock.volatility * 1.12)
                val newP = max(10.0, oldP * (1.0 + deltaPct))
                currentPrices[stock.symbol] = newP
                val prevList = nextStockHist[stock.symbol] ?: listOf(oldP)
                nextStockHist[stock.symbol] = (prevList + newP).takeLast(14)
            }

            var treasuryDividend = 0L
            if (isWeekBoundary && working.treasuryHoldings.isNotEmpty()) {
                for (h in working.treasuryHoldings) {
                    val tpl = GameCatalog.treasuryStocks.firstOrNull { it.symbol == h.symbol }
                    val price = currentPrices[h.symbol] ?: 0.0
                    if (tpl != null) {
                        treasuryDividend += (h.shares * price * tpl.weeklyDividendYield).roundToLong()
                    }
                }
                if (treasuryDividend > 0L) {
                    curCash += treasuryDividend
                    dayProfit += treasuryDividend
                    txns = recordCashTxn(
                        txns, dayNum, "STOCK DIVIDEND",
                        "Weekly Treasury Dividend Payout",
                        "Dividend earned across ${working.treasuryHoldings.size} stock position(s)",
                        treasuryDividend, curCash
                    )
                    newLogs.add(0, LedgerLog(LogType.GOOD, "Stock Dividend Received: +${formatINR(treasuryDividend)} added to bank cash."))
                }
            }



            // Supplier Credit Lines (Early Discount vs. Late Penalty)
            var supEarlyOrLateDelta = 0L
            val nextSupplierCredits = mutableListOf<ActiveSupplierCredit>()
            for (sc in working.activeSupplierCredits) {
                val rem = sc.daysRemaining - 1
                if (rem <= 0) {
                    val penalty = (sc.principalOwed * (sc.latePenaltyPct / 100.0)).roundToLong()
                    val totalDue = sc.principalOwed + penalty
                    curCash -= totalDue
                    supEarlyOrLateDelta -= penalty
                    supplierLateCibilPenalty += 5
                    txns = recordCashTxn(
                        txns, dayNum, "SUPPLIER DUE",
                        "Settled Credit: ${sc.supplierName}",
                        "Paid ${formatINR(sc.principalOwed)} + ${sc.latePenaltyPct}% late fee (${formatINR(penalty)})",
                        -totalDue, curCash
                    )
                    newLogs.add(
                        0,
                        LedgerLog(
                            LogType.BAD,
                            "Supplier Credit Due: Paid ${formatINR(totalDue)} to ${sc.supplierName} (incl. ${formatINR(penalty)} late fee, -5 CIBIL)."
                        )
                    )
                } else {
                    nextSupplierCredits.add(sc.copy(daysRemaining = rem))
                }
            }

            // Monthly Business Insurance Premiums (every 30 days)
            if (dayNum % 30L == 0L && working.activeInsuranceIds.isNotEmpty()) {
                val insCost = getMonthlyInsurancePremium(working)
                if (insCost > 0L) {
                    curCash -= insCost
                    txns = recordCashTxn(
                        txns, dayNum, "INSURANCE",
                        "Monthly Business Insurance Premium",
                        "Active policies: ${working.activeInsuranceIds.size}",
                        -insCost, curCash
                    )
                }
            }




            // Phase 3: Executive Salaries (daily share)
            val dailyExecSalary = (getExecutiveWeeklyPayroll(working) / 7.0).roundToLong()
            if (dailyExecSalary > 0L) {
                curCash -= dailyExecSalary
                dayProfit -= dailyExecSalary
                if (safeDays == 1 || step == safeDays || isWeekBoundary) {
                    txns = recordCashTxn(
                        txns, dayNum, "EXEC PAYROLL",
                        "C-Suite Executive Salaries",
                        "${working.hiredExecutiveIds.size} executive(s) running corporate operations",
                        -dailyExecSalary, curCash
                    )
                }
            }


            // Update 2.2: Department Budgets (R&D, Marketing, HR)
            val dailyDeptBudget = (getDepartmentWeeklyBudget(working) / 7.0).roundToLong()
            if (dailyDeptBudget > 0L) {
                curCash -= dailyDeptBudget
                dayProfit -= dailyDeptBudget
                if (safeDays == 1 || step == safeDays || isWeekBoundary) {
                    txns = recordCashTxn(
                        txns, dayNum, "DEPT BUDGETS",
                        "R&D, Marketing & HR Budgets",
                        "Weekly corporate department allocation",
                        -dailyDeptBudget, curCash
                    )
                }
            }

            // Phase 4: Commercial Real Estate Daily Rent & Weekly Appreciation
            val dailyRealEstateRent = getRealEstateDailyRent(working)
            if (dailyRealEstateRent > 0L) {
                curCash += dailyRealEstateRent
                dayRevenue += dailyRealEstateRent
                dayProfit += dailyRealEstateRent
                if (safeDays == 1 || step == safeDays || isWeekBoundary) {
                    txns = recordCashTxn(
                        txns, dayNum, "RENTAL INCOME",
                        "Commercial Real Estate Rent",
                        "Daily rent across ${working.ownedRealEstate.size} owned property(ies)",
                        dailyRealEstateRent, curCash
                    )
                }
            }
            val updatedRealEstate = if (isWeekBoundary && working.ownedRealEstate.isNotEmpty()) {
                working.ownedRealEstate.map { prop ->
                    val tplProp = GameCatalog.realEstateCatalog.firstOrNull { it.id == prop.propertyId }
                    val appRate = tplProp?.weeklyAppreciationPct ?: 0.0025
                    prop.copy(currentValue = (prop.currentValue * (1.0 + appRate)).roundToLong())
                }
            } else {
                working.ownedRealEstate
            }

            // Interconnected Macro Chain-Reaction Policy Cycle (every 30 days)
            var nextMacro = working.macroEconomy
            if (dayNum % 30L == 0L) {
                nextMacro = EconomyEngine.stepMonthlyMacroCycle(nextMacro, dayNum)
                newLogs.add(0, LedgerLog(LogType.WARN, "Macro Chain [Day $dayNum]: ${nextMacro.policyNote}"))
            }

            // Family Office daily compounding
            val updatedFamilyOffice = if (working.familyOfficeAssets.isNotEmpty()) {
                val regimeYieldMult = when (nextMacro.marketRegime) {
                    MarketRegime.BULL_RUN -> 1.45
                    MarketRegime.STEADY_GROWTH -> 1.0
                    MarketRegime.CORRECTION -> 0.55
                    MarketRegime.MARKET_CRASH -> 0.10
                }
                working.familyOfficeAssets.map { fo ->
                    val gain = (fo.currentValue * fo.dailyYieldRate * regimeYieldMult).roundToLong()
                    fo.copy(currentValue = max(1_000L, fo.currentValue + gain))
                }
            } else {
                working.familyOfficeAssets
            }


            // Phase 5: Global Subsidiaries Daily Payout
            val fxMult = (working.macroEconomy.usdInrRate / 84.50).coerceIn(0.90, 1.15)
            val subIncomeToday = (getSubsidiaryDailyIncome(working) * fxMult).roundToLong()
            if (subIncomeToday > 0L) {
                curCash += subIncomeToday
                dayRevenue += subIncomeToday
                dayProfit += subIncomeToday
                if (safeDays == 1 || step == safeDays || isWeekBoundary) {
                    txns = recordCashTxn(
                        txns, dayNum, "SUBSIDIARY INCOME",
                        "Global Subsidiary Profits",
                        "Daily profit across ${working.ownedSubsidiaryIds.size} international subsidiary(ies)",
                        subIncomeToday, curCash
                    )
                }
            }

            // Global Empire Hubs Daily Payout
            val worldZoneToday = getWorldZoneDailyPayout(working)
            if (worldZoneToday > 0L) {
                curCash += worldZoneToday
                dayRevenue += worldZoneToday
                dayProfit += worldZoneToday
                if (safeDays == 1 || step == safeDays) {
                    txns = recordCashTxn(
                        txns, dayNum, "GLOBAL EMPIRE",
                        "International Hub Income",
                        "Daily revenue across ${working.unlockedWorldZoneIds.size} world hub(s)",
                        worldZoneToday, curCash
                    )
                }
            }

            // Franchise Partner Daily Royalties
            val franchiseRoyaltyToday = getFranchiseDailyRoyalty(working)
            if (franchiseRoyaltyToday > 0L) {
                curCash += franchiseRoyaltyToday
                dayRevenue += franchiseRoyaltyToday
                dayProfit += franchiseRoyaltyToday
                if (safeDays == 1 || step == safeDays) {
                    txns = recordCashTxn(
                        txns, dayNum, "FRANCHISE ROYALTY",
                        "Franchise Royalty Income",
                        "Daily royalty across ${working.activeFranchiseIds.size} partner outlet(s)",
                        franchiseRoyaltyToday, curCash
                    )
                }
            }

            // Bank Fixed Deposits (FDs) Daily Accrual & Maturity Payout
            var fdMaturedCash = 0L
            val activeFds = mutableListOf<FixedDepositAccount>()
            for (fd in working.fixedDeposits) {
                val dailyFdInterest = ((fd.principal * fd.annualRate) / 365.0).roundToLong()
                val updatedFd = fd.copy(weeklyInterestEarned = fd.weeklyInterestEarned + dailyFdInterest)
                if (dayNum >= fd.maturityDay) {
                    val payout = fd.principal + updatedFd.weeklyInterestEarned
                    fdMaturedCash += payout
                    txns = recordCashTxn(
                        txns, dayNum, "FD MATURITY",
                        "Matured: ${fd.label}",
                        "Principal ${formatINR(fd.principal)} + Interest ${formatINR(updatedFd.weeklyInterestEarned)}",
                        payout, curCash + fdMaturedCash
                    )
                    newLogs.add(
                        0,
                        LedgerLog(
                            LogType.GOOD,
                            "Bank FD Matured: '${fd.label}' credited +${formatINR(payout)} (incl. ${formatINR(updatedFd.weeklyInterestEarned)} interest)!"
                        )
                    )
                } else {
                    activeFds.add(updatedFd)
                }
            }
            if (fdMaturedCash > 0L) {
                curCash += fdMaturedCash
                dayProfit += fdMaturedCash - working.fixedDeposits.filter { dayNum >= it.maturityDay }.sumOf { it.principal }
            }

            // International Trade Contract Daily Countdown & FX-Adjusted Settlement
            val remainingTrades = mutableListOf<TradeContractActive>()
            for (tc in working.activeTradeContracts) {
                val rem = tc.daysRemaining - 1
                if (rem <= 0) {
                    val fxShift = (nextMacro.usdInrRate - 84.50) / 84.50
                    val settled = max(1_000L, (tc.expectedPayout * (1.0 + fxShift * tc.fxSensitivity * 0.5)).roundToLong())
                    curCash += settled
                    dayRevenue += settled
                    dayProfit += (settled - tc.capitalCommitted)
                    txns = recordCashTxn(
                        txns, dayNum, "INTL TRADE",
                        "Settled ${tc.direction}: ${tc.commodityLabel}",
                        "${tc.partnerCountry} • FX ₹${String.format(Locale.US, "%.2f", nextMacro.usdInrRate)}",
                        settled, curCash
                    )
                    newLogs.add(0, LedgerLog(LogType.GOOD, "International Trade Settled: ${tc.commodityLabel} credited +${formatINR(settled)}!"))
                } else {
                    remainingTrades.add(tc.copy(daysRemaining = rem))
                }
            }

            // Venture Capital Portfolio Weekly Valuation Evolution
            val nextVcPortfolio = if (isWeekBoundary && working.vcPortfolio.isNotEmpty()) {
                val regimeMult = when (nextMacro.marketRegime) {
                    MarketRegime.BULL_RUN -> 1.045
                    MarketRegime.STEADY_GROWTH -> 1.018
                    MarketRegime.CORRECTION -> 0.985
                    MarketRegime.MARKET_CRASH -> 0.945
                }
                working.vcPortfolio.map { vc ->
                    if (vc.status != "ACTIVE") vc else {
                        val offer = GameCatalog.vcStartupOffers.firstOrNull { it.id == vc.id }
                        val drift = (offer?.growthPotentialPct ?: 0.015) + Random.nextDouble(-0.025, 0.045)
                        val newVal = max((vc.investedAmount * 0.20).roundToLong(), (vc.currentValuation * regimeMult * (1.0 + drift)).roundToLong())
                        vc.copy(currentValuation = newVal, daysHeld = vc.daysHeld + 7)
                    }
                }
            } else {
                working.vcPortfolio
            }

            // Scheduled Monthly Bank-Loan Principal EMI Amortization (syncs individual LoanRecords)
            var nextDebtBalance = working.totalDebt
            var nextActiveLoans = working.activeLoans
            if (dayNum % 30L == 0L && nextDebtBalance > 0L) {
                val scheduledPrincipal = max(1_000L, (nextDebtBalance * 0.025).roundToLong()).coerceAtMost(nextDebtBalance)
                if (curCash >= scheduledPrincipal) {
                    curCash -= scheduledPrincipal
                    nextDebtBalance -= scheduledPrincipal
                    var remPrin = scheduledPrincipal
                    nextActiveLoans = working.activeLoans.mapNotNull { ln ->
                        if (remPrin <= 0L) ln else {
                            val cut = min(ln.outstandingPrincipal, remPrin)
                            remPrin -= cut
                            val left = ln.outstandingPrincipal - cut
                            val nextInst = max(0, ln.remainingInstallments - 1)
                            if (left <= 0L) null else ln.copy(outstandingPrincipal = left, remainingInstallments = nextInst)
                        }
                    }
                    txns = recordCashTxn(
                        txns, dayNum, "LOAN REPAY",
                        "Scheduled Monthly EMI Principal",
                        "Auto-amortized bank loan principal across ${max(1, nextActiveLoans.size)} active facility(ies)",
                        -scheduledPrincipal, curCash
                    )
                }
            }

            // Periodic Legal / SEBI Compliance Probe (when compliance < 65% or listed)
            var nextLegalCase = working.activeLegalCase
            if (nextLegalCase == null && dayNum >= 18L && dayNum % 28L == 0L && Random.nextDouble() < 0.25) {
                val compNow = getComplianceScore(working)
                if (compNow < 70 || working.ipoState.isListed) {
                    val scale = getStageScaleMultiplier(working)
                    nextLegalCase = if (working.ipoState.isListed) {
                        LegalCaseState(
                            id = "leg_sebi_$dayNum",
                            title = "SEBI Trading & Disclosure Audit Notice",
                            category = "SEBI PROBE",
                            claimAmount = 45_000L * scale,
                            defenseCost = 14_000L * scale,
                            description = "SEBI requested a trading disclosure review on unusual share volatility. Retain counsel or settle."
                        )
                    } else {
                        LegalCaseState(
                            id = "leg_vendor_$dayNum",
                            title = "Commercial Vendor Contract Dispute",
                            category = "LEGAL CLAIM",
                            claimAmount = 22_000L * scale,
                            defenseCost = 6_500L * scale,
                            description = "A former contractor filed a billing dispute. Defend with Corporate Legal or settle quickly."
                        )
                    }
                    newLogs.add(0, LedgerLog(LogType.WARN, "Legal Notice: ${nextLegalCase.title} — resolve in Corp/RE tab."))
                }
            }

            // Separate GST Liability Ledger: accrue daily net GST & settle on Day 20 of each 30-day cycle
            var nextGstLiability = working.gstLiabilityPayable + totalDailyGstAccrued
            if (dayNum % 30L == 20L && nextGstLiability > 0L) {
                val remit = nextGstLiability
                curCash -= remit
                nextGstLiability = 0L
                txns = recordCashTxn(
                    txns, dayNum, "GST REMITTANCE",
                    "Monthly GSTR-3B Tax Remittance",
                    "Settled net Output GST minus Input Tax Credit (ITC)",
                    -remit, curCash
                )
                newLogs.add(0, LedgerLog(LogType.WARN, "GSTR-3B Filed [Day $dayNum]: Remitted ${formatINR(remit)} net GST liability."))
            }

            // Procurement Contract daily countdown & Factory raw-material consumption
            val nextProcContracts = working.activeProcurementContracts.mapNotNull { pc ->
                val rem = pc.daysRemaining - 1
                if (rem <= 0) {
                    newLogs.add(0, LedgerLog(LogType.WARN, "Procurement Contract Expired: ${pc.supplierName} (${pc.contractType})."))
                    null
                } else pc.copy(daysRemaining = rem)
            }
            val nextFactories = working.ownedFactories.map { fac ->
                val consumed = max(5, fac.dailyOutputCapacity / 10)
                val remMat = max(0, fac.rawMaterialUnits - consumed)
                if (remMat < fac.maxRawMaterialUnits / 4 && curCash >= 4_500L) {
                    curCash -= 4_500L
                    txns = recordCashTxn(
                        txns, dayNum, "FACTORY RESTOCK",
                        "Raw Materials: ${fac.name}",
                        "Replenished factory stock to ${fac.maxRawMaterialUnits} units",
                        -4_500L, curCash
                    )
                    fac.copy(rawMaterialUnits = fac.maxRawMaterialUnits)
                } else fac.copy(rawMaterialUnits = remMat)
            }

            // Founder Personal Living Expense
            val dailyLivingCost = 320L + ((working.founder.personalAssetsValue * 0.002) / 7.0).roundToLong()
            curCash -= dailyLivingCost
            if (safeDays == 1 || step == safeDays) {
                txns = recordCashTxn(
                    txns, dayNum, "FOUNDER LIVING",
                    "Personal Living & Household Draw",
                    "Daily founder draw (includes 0.2%/yr asset upkeep)",
                    -dailyLivingCost, curCash
                )
            }

            var nextCash = curCash
            nextUdhaar += dayNewUdhaar
            streakDays = if (dayProfit > 0L) streakDays + 1 else 0

            // Weekly CIBIL Score & Overdraft Update
            var nextCibil = (working.cibilScore - supplierLateCibilPenalty).coerceIn(300, 900)
            if (nextCash < 0L && isWeekBoundary) {
                val overdraftFee = (abs(nextCash) * 0.025).roundToLong() + 400L
                nextCash -= overdraftFee
                nextCibil = (nextCibil - 10).coerceIn(300, 900)
                txns = recordCashTxn(
                    txns, dayNum, "BANK PENALTY",
                    "Negative Cash Overdraft Fee",
                    "2.5% overdraft charge + ₹400 fee (-10 CIBIL score)",
                    -overdraftFee, nextCash
                )
                newLogs.add(0, LedgerLog(LogType.BAD, "Overdraft Alert: Bank charged ${formatINR(overdraftFee)} fee (-10 CIBIL score)."))
            } else if (isWeekBoundary && nextCash > 0L) {
                val cibilGain = if (working.totalDebt > 0L) 3 else 1
                nextCibil = (nextCibil + cibilGain).coerceIn(300, 900)
            }
            val nextLoanRate = if (working.totalDebt == 0L) getEffectiveLoanRate(working.copy(cibilScore = nextCibil, macroEconomy = nextMacro)) else working.loanInterestRate

            val staff = getStaffSummary(working)
            val nextTotalDays = dayNum
            val nextWeek = ((nextTotalDays - 1L) / 7L).toInt() + 1
            val nextYear = ((nextTotalDays - 1L) / 365L).toInt() + 1
            val yearRolled = nextYear > working.year

            val nextStress = if (isWeekBoundary) {
                val ceoStressCut = (if ("exec_ceo" in working.hiredExecutiveIds) 12 else 0) + (if ("exec_hr" in working.hiredExecutiveIds) 8 else 0) + (working.departmentBudgets.hrBudgetWeekly / 15_000L).toInt().coerceAtMost(8)
                val netStressGain = max(-14, (working.ownedBusinesses.size * 4) - (staff.stressRelief / 3) - getWelfareStressDrop(working) - ceoStressCut)
                (working.founder.stress + netStressGain).coerceIn(0, 100)
            } else {
                working.founder.stress
            }
            val nextHealth = if (isWeekBoundary && nextStress > 75) {
                max(30, working.founder.health - 2)
            } else {
                working.founder.health
            }
            val nextAge = if (yearRolled) working.founder.age + 1 else working.founder.age
            val nextRep = min(100, working.founder.reputation + contractRepGain)

            var nextEconIdx = working.economyIndex
            if (nextTotalDays % 42L == 0L) {
                nextEconIdx = (nextEconIdx + 1) % GameCatalog.economies.size
                val newEcon = GameCatalog.economies[nextEconIdx]
                newLogs.add(0, LedgerLog(LogType.WARN, "Market Change: Entered '${newEcon.name}' — ${newEcon.description}"))
            }

            var nextWarIdx = working.activeRivalWarIndex
            var nextWarDays = working.rivalWarDaysRemaining
            var rivalWeakenedIdx: Int? = null
            if (nextWarIdx != null) {
                nextWarDays = max(0, nextWarDays - 1)
                if (nextWarDays <= 0) {
                    rivalWeakenedIdx = nextWarIdx
                    nextWarIdx = null
                }
            }

            val updatedRivals = working.rivals.mapIndexed { idx, r ->
                if (r.acquired) {
                    r
                } else if (rivalWeakenedIdx == idx) {
                    val weakenedNw = max(100_000L, (r.netWorth * 0.85).roundToLong())
                    newLogs.add(0, LedgerLog(LogType.GOOD, "Price War Won! ${r.name} lost 15% market value — now cheaper to acquire!"))
                    r.copy(netWorth = weakenedNw)
                } else if (isWeekBoundary) {
                    val moatDrag = min(0.015, getPatentMoatScore(working) * 0.0002)
                    val effectiveGrowth = if (nextWarIdx == idx) 0.99 else max(1.005, r.growthRate - moatDrag)
                    r.copy(netWorth = max(100_000L, (r.netWorth * effectiveGrowth).roundToLong()))
                } else {
                    r
                }
            }

            val nextIpo = if (working.ipoState.isListed) {
                val avgRating = updatedBusinesses.map { it.rating }.average()
                val profitMomentum = if (dayProfit > 0) 0.004 else -0.005
                val regimeBias = EconomyEngine.getStockRegimeAndMacroBias("NIFTYBEES", nextMacro)
                val marketSwing = Random.nextDouble(-0.018, 0.024) + econBias + regimeBias + profitMomentum + ((avgRating - 4.0) * 0.003)
                val updatedShare = max(12.0, working.ipoState.sharePrice * (1.0 + marketSwing))
                working.ipoState.copy(
                    previousSharePrice = working.ipoState.sharePrice,
                    sharePrice = updatedShare
                )
            } else {
                working.ipoState
            }
            val nextIpoHist = if (nextIpo.isListed) {
                (working.ipoPriceHistory + nextIpo.sharePrice).takeLast(14)
            } else {
                working.ipoPriceHistory
            }

            // Phase 1 Fix: Dynamic Scenario Trigger with 4-day cooldown
            if (triggeredEvent == null && (dayNum - lastEventDayTracker) >= 4L && Random.nextDouble() < 0.22) {
                lastEventDayTracker = dayNum
                val situations = detectActiveSituations(
                    working.copy(
                        cash = nextCash,
                        udhaarReceivable = nextUdhaar,
                        inventoryValue = nextInventory,
                        cibilScore = nextCibil,
                        profitStreakDays = streakDays
                    )
                )
                val (rawPicked, sitLabel) = GameCatalog.pickContextualEvent(
                    ownedBizIds = working.ownedBusinesses.map { it.id },
                    netWorth = getNetWorth(working.copy(cash = nextCash, udhaarReceivable = nextUdhaar, inventoryValue = nextInventory)),
                    activeSituations = situations,
                    recentTitles = recentTitles
                )
                val adapted = adaptScenarioToState(rawPicked, working.copy(cash = nextCash, cibilScore = nextCibil))
                triggeredEvent = adapted
                triggeredSituationLabel = sitLabel
                recentTitles.add(0, rawPicked.title)
                if (recentTitles.size > 16) {
                    recentTitles.removeAt(recentTitles.lastIndex)
                }
            }

            batchRevenue += dayRevenue
            batchNetProfit += dayProfit
            batchUdhaarCollected += collectedToday

            if (safeDays == 1 || isWeekBoundary || step == safeDays) {
                val logType = if (dayProfit >= 0L) LogType.GOOD else LogType.BAD
                val label = if (safeDays == 1) {
                    "Day $nextTotalDays: PAT ${formatINR(dayProfit)} | Udhaar +${formatINR(collectedToday)} | Cash: ${formatINR(nextCash)}"
                } else {
                    "Day $nextTotalDays (Wk $nextWeek): Total Profit ${formatINR(batchNetProfit)} | Bank Cash: ${formatINR(nextCash)}"
                }
                newLogs.add(0, LedgerLog(logType, label))
            }

            var nextMonthRevAcc = working.currentMonthRevenueAcc + dayRevenue
            var nextMonthProfAcc = working.currentMonthProfitAcc + dayProfit
            val nextMonthlySummaries = if (dayNum % 30L == 0L) {
                val mNum = (dayNum / 30L).toInt()
                val snapNw = getNetWorth(working.copy(cash = nextCash, udhaarReceivable = nextUdhaar, inventoryValue = nextInventory, ownedRealEstate = updatedRealEstate))
                val topSector = updatedBusinesses.maxByOrNull { it.lastPnL?.grossSales ?: 0L }?.let { getTemplate(it.id).sector } ?: ""
                val entry = MonthlyFinancialSummary(
                    monthNumber = mNum,
                    revenue = nextMonthRevAcc,
                    netProfit = nextMonthProfAcc,
                    endingCash = nextCash,
                    endingNetWorth = snapNw,
                    operatingExpenses = max(0L, nextMonthRevAcc - nextMonthProfAcc),
                    budgetRevenue = working.monthlyRevenueTarget,
                    budgetProfit = working.monthlyProfitTarget,
                    topSectorName = topSector
                )
                nextMonthRevAcc = 0L
                nextMonthProfAcc = 0L
                (listOf(entry) + working.monthlySummaries).take(120)
            } else {
                working.monthlySummaries
            }

            var nextHiredExecIds = working.hiredExecutiveIds
            val nextExecProfiles = if (isWeekBoundary && working.hiredExecutiveIds.isNotEmpty()) {
                val map = working.executiveProfiles.toMutableMap()
                val resigned = mutableListOf<String>()
                for (eId in working.hiredExecutiveIds) {
                    val prev = map[eId] ?: CorporateManager.buildDefaultExecutiveProfile(eId)
                    val loyaltyShift = when {
                        nextCash < 0L -> -6
                        dayProfit < 0L -> -2
                        else -> 1
                    }
                    val newLoyalty = (prev.loyaltyScore + loyaltyShift).coerceIn(10, 100)
                    val newSkill = if ((prev.weeksServed + 1) % 8 == 0) min(10, prev.skillLevel + 1) else prev.skillLevel
                    if (newLoyalty <= 22) {
                        resigned.add(eId)
                        newLogs.add(0, LedgerLog(LogType.BAD, "Executive Resigned: ${prev.name} left ${working.companyName} due to low loyalty ($newLoyalty%)!"))
                    } else {
                        map[eId] = prev.copy(
                            weeksServed = prev.weeksServed + 1,
                            skillLevel = newSkill,
                            loyaltyScore = newLoyalty,
                            performanceNote = CorporateManager.performanceSummaryForAbility(newSkill),
                            atRiskOfResigning = newLoyalty < 40
                        )
                    }
                }
                for (rId in resigned) {
                    nextHiredExecIds = nextHiredExecIds - rId
                    map.remove(rId)
                }
                map
            } else {
                working.executiveProfiles
            }

            val nextNews = if (dayNum % 30L == 0L) {
                val headline = "RBI sets Repo ${String.format(Locale.US, "%.2f%%", nextMacro.rbiRepoRatePct)} • India GDP ${String.format(Locale.US, "%.1f%%", nextMacro.gdpGrowthPct)} • USD/INR ₹${String.format(Locale.US, "%.2f", nextMacro.usdInrRate)}"
                (listOf(BusinessNewsItem(dayNum, "MACRO DESK", headline)) + working.newsFeed).take(12)
            } else if (dayNum % 14L == 0L) {
                val headline = "${working.companyName} posts ${formatINR(dayProfit)} daily PAT across ${working.ownedBusinesses.size} company(ies)."
                (listOf(BusinessNewsItem(dayNum, "CORPORATE", headline)) + working.newsFeed).take(12)
            } else {
                working.newsFeed
            }

            val nextAnnualSummaries = if (yearRolled) {
                val yrNw = getNetWorth(working.copy(cash = nextCash, udhaarReceivable = nextUdhaar, inventoryValue = nextInventory, ownedRealEstate = updatedRealEstate))
                val last12 = nextMonthlySummaries.take(12)
                val yrRev = if (last12.isNotEmpty()) last12.sumOf { it.revenue } else dayRevenue * 365L
                val yrPat = if (last12.isNotEmpty()) last12.sumOf { it.netProfit } else dayProfit * 365L
                (listOf(AnnualFinancialSummary(working.year, yrRev, yrPat, yrNw)) + working.annualSummaries).take(10)
            } else {
                working.annualSummaries
            }

            working = working.copy(
                totalDays = nextTotalDays,
                week = nextWeek,
                year = nextYear,
                cash = nextCash,
                udhaarReceivable = nextUdhaar,
                supplierPayable = nextSupplierPayable,
                inventoryValue = nextInventory,
                cibilScore = nextCibil,
                loanInterestRate = nextLoanRate,
                economyIndex = nextEconIdx,
                ownedBusinesses = updatedBusinesses,
                rivals = updatedRivals,
                activeContracts = remainingContracts,
                fixedDeposits = activeFds,
                ownedRealEstate = updatedRealEstate,
                totalDebt = nextDebtBalance,
                activeLoans = nextActiveLoans,
                cumulativeRetainedEarnings = working.cumulativeRetainedEarnings + dayProfit,
                previousPeriodNetWorth = if (dayNum % 30L == 0L) getNetWorth(working) else working.previousPeriodNetWorth,
                hiredExecutiveIds = nextHiredExecIds,
                activeTradeContracts = remainingTrades,
                vcPortfolio = nextVcPortfolio,
                gstLiabilityPayable = nextGstLiability,
                ownedFactories = nextFactories,
                activeProcurementContracts = nextProcContracts,
                activeLegalCase = nextLegalCase,
                macroEconomy = nextMacro,
                familyOfficeAssets = updatedFamilyOffice,
                currentMonthRevenueAcc = nextMonthRevAcc,
                currentMonthProfitAcc = nextMonthProfAcc,
                monthlySummaries = nextMonthlySummaries,
                annualSummaries = nextAnnualSummaries,
                executiveProfiles = nextExecProfiles,
                newsFeed = nextNews,
                activeSupplierCredits = nextSupplierCredits,
                ipoState = nextIpo,
                treasuryPrices = currentPrices,
                stockPriceHistory = nextStockHist,
                ipoPriceHistory = nextIpoHist,
                activeRivalWarIndex = nextWarIdx,
                rivalWarDaysRemaining = nextWarDays,
                profitStreakDays = streakDays,
                cashTransactions = txns,
                founder = working.founder.copy(
                    age = nextAge,
                    health = nextHealth,
                    stress = nextStress,
                    reputation = nextRep
                ),
                activeEvent = triggeredEvent,
                activeEventSituationLabel = triggeredSituationLabel,
                lastEventDay = lastEventDayTracker,
                recentEventTitles = recentTitles,
                logs = newLogs.take(55)
            )

            nwHist.add(getNetWorth(working))
            profitHist.add(dayProfit)
            if (nwHist.size > 30) nwHist.removeAt(0)
            if (profitHist.size > 30) profitHist.removeAt(0)

            // Phase 1 Fix: Pause time-skip immediately when a decision event triggers
            if (triggeredEvent != null && safeDays > 1) {
                break
            }
        }

        val totalCashDelta = working.cash - startingCash
        val report = if (reportTitle != null) {
            val note = buildString {
                append("Ran $daysActuallySimulated business day(s) across ${working.ownedBusinesses.size} venture(s). ")
                if (triggeredEvent != null) {
                    append("New Decision Needed: '${triggeredEvent.title}' is waiting for your choice!")
                } else {
                    append("All daily sales, GST, Income Tax, salaries, and Udhaar collections are updated.")
                }
            }
            TimeJumpReport(
                title = reportTitle,
                daysAdvanced = daysActuallySimulated,
                totalRevenue = batchRevenue,
                totalNetProfit = batchNetProfit,
                udhaarCollected = batchUdhaarCollected,
                netCashDelta = totalCashDelta,
                highlightNote = note
            )
        } else {
            working.lastTimeJumpReport
        }

        val finalized = working.copy(
            lastTickEpochMillis = System.currentTimeMillis(),
            lastTimeJumpReport = report,
            netWorthHistory = nwHist,
            dailyProfitHistory = profitHist
        )
        return evaluateAchievements(finalized)
    }

    fun advanceWeek(state: GameState): GameState =
        advanceDays(state, 7, "1-Week Business Summary (7 Days)")

    fun advanceMonth(state: GameState): GameState =
        advanceDays(state, 30, "1-Month Business Summary (30 Days)")
}
