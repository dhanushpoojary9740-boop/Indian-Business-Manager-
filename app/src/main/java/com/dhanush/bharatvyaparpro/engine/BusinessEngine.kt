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

    fun getTemplate(bizId: String): BusinessTemplate =
        GameCatalog.businesses.firstOrNull { it.id == bizId } ?: GameCatalog.businesses.first()

    fun getEconomy(state: GameState): EconomySeason =
        GameCatalog.economies[state.economyIndex % GameCatalog.economies.size]

    fun getNetWorth(state: GameState): Long {
        val bizAssetVal = state.ownedBusinesses.sumOf { biz ->
            getTemplate(biz.id).setupCost * biz.level
        }
        return state.cash + state.udhaarReceivable + bizAssetVal + state.founder.personalAssetsValue - state.totalDebt
    }

    fun getStageTitle(state: GameState): String {
        val nw = getNetWorth(state)
        var title = GameCatalog.stages.first().second
        for ((minNw, stTitle) in GameCatalog.stages) {
            if (nw >= minNw) title = stTitle
        }
        return title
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
        return StaffSummary(
            count = count,
            totalWages = wages,
            totalCapacity = cap,
            stressRelief = relief,
            demandBoost = salesCount * 0.12,
            gstEfficiency = if (accCount > 0) 0.15 else 0.0
        )
    }

    fun getComplianceScore(state: GameState): Int {
        var score = 25
        for (licId in state.licenses) {
            val lic = GameCatalog.licenses.firstOrNull { it.id == licId }
            if (lic != null) score += lic.trustBonus
        }
        return min(100, score)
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

        val initialBiz = OwnedBusiness(
            id = starter.id,
            level = 1,
            priceMultiplier = 1.0f,
            qualityMultiplier = 1.0f,
            weeklyMarketing = 500L,
            udhaarPercent = starter.defaultUdhaarPct,
            rating = 4.10
        )

        val baseState = GameState(
            playerName = cleanPlayer,
            cityName = cleanCity,
            companyName = cleanCompany,
            week = 1,
            year = 1,
            cash = remainingCash,
            udhaarReceivable = 0L,
            totalDebt = startDebt,
            selectedBizId = starter.id,
            ownedBusinesses = listOf(initialBiz),
            rivals = GameCatalog.initialRivals,
            logs = listOf(
                LedgerLog(
                    LogType.GOOD,
                    "Week 1: $cleanPlayer launched ${starter.name} in $cleanCity (${formatINR(starter.setupCost)} setup). Bank Cash: ${formatINR(remainingCash)}."
                )
            )
        )
        return recalculatePreview(baseState)
    }

    fun calculateBusinessWeek(
        state: GameState,
        biz: OwnedBusiness,
        applyVariance: Boolean
    ): WeeklyPnL {
        val tpl = getTemplate(biz.id)
        val econ = getEconomy(state)
        val staff = getStaffSummary(state)
        val bizCount = max(1, state.ownedBusinesses.size)

        val sellingPrice = max(1, (tpl.basePrice * biz.priceMultiplier).roundToInt())
        val bulkDiscount = if (biz.bulkStockDiscountWeeks > 0) 0.90 else 1.0
        val unitCost = max(1, (tpl.baseUnitCost * biz.qualityMultiplier * econ.costMult * bulkDiscount).roundToInt())

        val priceFactor = (1.0 / biz.priceMultiplier.toDouble()).pow(1.35)
        val qualityFactor = 0.75 + (biz.qualityMultiplier * 0.28)
        val marketingFactor = 1.0 + min(0.45, sqrt(biz.weeklyMarketing / 2500.0) * 0.12)
        val udhaarFactor = 1.0 + (biz.udhaarPercent / 100.0) * 0.25
        val ratingFactor = 0.80 + (biz.rating / 5.0) * 0.30
        val variance = if (applyVariance) Random.nextDouble(0.93, 1.08) else 1.0

        val rawDailyDemand = tpl.baseDailyCustomers *
            (1.0 + (biz.level - 1) * 0.35) *
            priceFactor *
            qualityFactor *
            marketingFactor *
            udhaarFactor *
            ratingFactor *
            econ.demandMult *
            (1.0 + staff.demandBoost) *
            variance

        val maxCap = (tpl.maxDailyCapacity * (1.0 + (biz.level - 1) * 0.45)).roundToInt() +
            (staff.totalCapacity / bizCount)

        val actualDaily = max(4, min(maxCap, rawDailyDemand.roundToInt()))
        val weeklyUnits = actualDaily * 7

        val grossSales = weeklyUnits.toLong() * sellingPrice.toLong()
        val newUdhaarGiven = (grossSales * (biz.udhaarPercent / 100.0)).roundToLong()
        val cashUpiSales = grossSales - newUdhaarGiven

        val cogs = weeklyUnits.toLong() * unitCost.toLong()
        val spoilageMult = if (biz.qualityMultiplier > 1.15f) 1.15 else 1.0
        val spoilage = (cogs * tpl.spoilageRate * spoilageMult).roundToLong()
        val grossProfit = grossSales - cogs - spoilage
        val grossMarginPct = if (grossSales > 0L) (grossProfit.toDouble() / grossSales.toDouble()) * 100.0 else 0.0

        val rent = (tpl.weeklyRent * (1.0 + (biz.level - 1) * 0.25)).roundToLong()
        val utilLoad = 0.70 + 0.30 * (actualDaily.toDouble() / max(1, maxCap).toDouble())
        val utilities = (tpl.weeklyUtilities * utilLoad * econ.costMult).roundToLong()
        val maintenance = (tpl.weeklyMaintenance * (1.0 + (biz.level - 1) * 0.20)).roundToLong()
        val marketing = biz.weeklyMarketing
        val allocatedWages = staff.totalWages / bizCount
        val allocatedInterest = ((state.totalDebt * (state.loanInterestRate / 52.0)) / bizCount).roundToLong()

        val outputGst = (grossSales * tpl.gstRate).roundToLong()
        val hasGstReg = state.licenses.contains("gst_reg")
        val rawItc = if (hasGstReg) ((cogs + utilities + maintenance) * tpl.gstRate * 0.85).roundToLong() else 0L
        val itcBonus = (rawItc * staff.gstEfficiency).roundToLong()
        val totalItc = rawItc + itcBonus
        val netGstPayable = max(0L, outputGst - totalItc)

        val totalOperatingExpenses =
            cogs + spoilage + allocatedWages + rent + utilities + marketing + maintenance + allocatedInterest + netGstPayable

        val netProfit = grossSales - totalOperatingExpenses

        val fixedCosts = allocatedWages + rent + utilities + marketing + maintenance + allocatedInterest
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
            rent = rent,
            utilities = utilities,
            marketing = marketing,
            maintenance = maintenance,
            allocatedInterest = allocatedInterest,
            outputGst = outputGst,
            inputTaxCredit = totalItc,
            netGstPayable = netGstPayable,
            totalOperatingExpenses = totalOperatingExpenses,
            netProfit = netProfit,
            breakEvenWeeklySales = breakEvenSales
        )
    }

    fun recalculatePreview(state: GameState): GameState {
        val updated = state.ownedBusinesses.map { biz ->
            val pnl = calculateBusinessWeek(state, biz, applyVariance = false)
            val bridge = CashFlowBridge(
                netProfit = pnl.netProfit,
                lessNewUdhaar = -pnl.newUdhaarGiven,
                udhaarCollected = 0L,
                netCashImpact = pnl.netProfit - pnl.newUdhaarGiven
            )
            biz.copy(lastPnL = pnl, lastCashBridge = bridge)
        }
        return state.copy(ownedBusinesses = updated)
    }

    fun advanceWeek(state: GameState): GameState {
        val econ = getEconomy(state)
        val hasAccountant = (state.staffCounts["accountant"] ?: 0) > 0
        val collectionRate = if (hasAccountant) 0.82 else 0.68
        val badDebt = (state.udhaarReceivable * econ.creditRisk * 0.25).roundToLong()
        val collectedUdhaar = ((state.udhaarReceivable - badDebt) * collectionRate).roundToLong()
        var newUdhaarBalance = max(0L, state.udhaarReceivable - collectedUdhaar - badDebt)

        var totalWeekProfit = 0L
        var totalNewUdhaar = 0L
        var totalCashChange = 0L

        val updatedBusinesses = state.ownedBusinesses.mapIndexed { idx, biz ->
            val pnl = calculateBusinessWeek(state, biz, applyVariance = true)
            val ratingShift = (biz.qualityMultiplier - 1.0f) * 0.25 - (if (pnl.capacityPct > 95) 0.05 else 0.0) + 0.01
            val nextRating = (biz.rating + ratingShift).coerceIn(2.50, 5.00)
            val nextBulkWeeks = max(0, biz.bulkStockDiscountWeeks - 1)
            val shareCollected = if (idx == 0) collectedUdhaar else 0L
            val netCashImpact = pnl.netProfit - pnl.newUdhaarGiven + shareCollected

            totalWeekProfit += pnl.netProfit
            totalNewUdhaar += pnl.newUdhaarGiven
            totalCashChange += netCashImpact

            biz.copy(
                rating = nextRating,
                bulkStockDiscountWeeks = nextBulkWeeks,
                lastPnL = pnl,
                lastCashBridge = CashFlowBridge(
                    netProfit = pnl.netProfit,
                    lessNewUdhaar = -pnl.newUdhaarGiven,
                    udhaarCollected = shareCollected,
                    netCashImpact = netCashImpact
                )
            )
        }

        val personalLivingCost = 2_200L + (state.founder.personalAssetsValue * 0.002).roundToLong()
        totalCashChange -= personalLivingCost

        var nextCash = state.cash + totalCashChange
        newUdhaarBalance += totalNewUdhaar

        val newLogs = state.logs.toMutableList()
        if (nextCash < 0L) {
            val overdraftFee = (abs(nextCash) * 0.03).roundToLong() + 500L
            nextCash -= overdraftFee
            newLogs.add(0, LedgerLog(LogType.BAD, "Overdraft Alert! Bank charged ${formatINR(overdraftFee)} penalty for negative cash."))
        }

        val staff = getStaffSummary(state)
        val netStressGain = max(-6, (state.ownedBusinesses.size * 4) - (staff.stressRelief / 3))
        val nextStress = (state.founder.stress + netStressGain).coerceIn(0, 100)
        val nextHealth = if (nextStress > 75) max(30, state.founder.health - 3) else state.founder.health

        var nextWeek = state.week + 1
        var nextYear = state.year
        var nextAge = state.founder.age
        if (nextWeek > 52) {
            nextWeek = 1
            nextYear += 1
            nextAge += 1
        }

        var nextEconIdx = state.economyIndex
        if (nextWeek % 6 == 0) {
            nextEconIdx = (nextEconIdx + 1) % GameCatalog.economies.size
            val newEcon = GameCatalog.economies[nextEconIdx]
            newLogs.add(0, LedgerLog(LogType.WARN, "Economic Shift: Market entered '${newEcon.name}' — ${newEcon.description}"))
        }

        val updatedRivals = state.rivals.map { r ->
            if (r.acquired) r else r.copy(netWorth = (r.netWorth * r.growthRate).roundToLong())
        }

        val nextEvent = if (state.activeEvent == null && Random.nextDouble() < 0.45) {
            GameCatalog.events.random()
        } else {
            state.activeEvent
        }

        val summaryType = if (totalWeekProfit >= 0L) LogType.GOOD else LogType.BAD
        newLogs.add(
            0,
            LedgerLog(
                summaryType,
                "Week $nextWeek, Yr $nextYear: Net Profit ${formatINR(totalWeekProfit)} | Udhaar Collected +${formatINR(collectedUdhaar)} | Living -${formatINR(personalLivingCost)} | Cash: ${formatINR(nextCash)}"
            )
        )

        return state.copy(
            week = nextWeek,
            year = nextYear,
            cash = nextCash,
            udhaarReceivable = newUdhaarBalance,
            economyIndex = nextEconIdx,
            ownedBusinesses = updatedBusinesses,
            rivals = updatedRivals,
            founder = state.founder.copy(age = nextAge, health = nextHealth, stress = nextStress),
            activeEvent = nextEvent,
            logs = newLogs.take(45)
        )
    }
}
