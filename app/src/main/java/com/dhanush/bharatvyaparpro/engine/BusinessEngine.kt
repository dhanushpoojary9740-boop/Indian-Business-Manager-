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

    fun getDayProgressFraction(state: GameState): Float {
        return (state.dayProgressMillis.toDouble() / REAL_MILLIS_PER_GAME_DAY.toDouble())
            .toFloat()
            .coerceIn(0f, 1f)
    }

    fun formatInGameTimeOfDay(state: GameState): String {
        val frac = getDayProgressFraction(state).toDouble()
        // Business day starts at 06:00 AM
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
        val frac = getDayProgressFraction(state)
        // 06:00 AM start -> 0.50 is 6:00 PM
        return frac >= 0.52f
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
        val now = System.currentTimeMillis()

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
            totalDays = 1L,
            dayProgressMillis = 0L,
            lastTickEpochMillis = now,
            isLiveClockRunning = true,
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
                    "Day 1 (Wk 1): $cleanPlayer launched ${starter.name} in $cleanCity (${formatINR(starter.setupCost)} setup). Live clock active (2h real = 1 game day)."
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

        // Cap offline catch-up at 60 in-game days (120 real hours) per resume
        val daysToSimulate = min(60, rawCompletedDays)
        val reportTitle = if (isResume) {
            val realHours = elapsedRealMs / 3_600_000L
            val realMins = (elapsedRealMs % 3_600_000L) / 60_000L
            "Offline Operations Report (${realHours}h ${realMins}m = $daysToSimulate Days)"
        } else {
            null
        }

        val simulated = advanceDays(
            state = state.copy(dayProgressMillis = leftoverProgress, lastTickEpochMillis = nowMillis),
            days = daysToSimulate,
            reportTitle = reportTitle
        )
        return simulated.copy(
            dayProgressMillis = leftoverProgress,
            lastTickEpochMillis = nowMillis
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
        var triggeredEvent = working.activeEvent
        val recentTitles = working.recentEventTitles.toMutableList()

        for (step in 1..safeDays) {
            val econ = getEconomy(working)
            val hasAccountant = (working.staffCounts["accountant"] ?: 0) > 0
            val dailyCollectionRate = if (hasAccountant) 0.22 else 0.15
            val dailyBadDebt = (working.udhaarReceivable * econ.creditRisk * 0.04).roundToLong()
            val collectedToday = ((working.udhaarReceivable - dailyBadDebt) * dailyCollectionRate).roundToLong()
            var nextUdhaar = max(0L, working.udhaarReceivable - collectedToday - dailyBadDebt)

            var dayRevenue = 0L
            var dayProfit = 0L
            var dayNewUdhaar = 0L
            var dayCashDelta = 0L

            val isWeekBoundary = ((working.totalDays + 1L) % 7L == 0L)

            val updatedBusinesses = working.ownedBusinesses.mapIndexed { idx, biz ->
                val weeklyPnl = calculateBusinessWeek(working, biz, applyVariance = true)
                val dailySales = (weeklyPnl.grossSales / 7.0).roundToLong()
                val dailyProfit = (weeklyPnl.netProfit / 7.0).roundToLong()
                val dailyNewCredit = (weeklyPnl.newUdhaarGiven / 7.0).roundToLong()

                val ratingShift = ((biz.qualityMultiplier - 1.0f) * 0.035) -
                    (if (weeklyPnl.capacityPct > 95) 0.008 else 0.0) + 0.002
                val nextRating = (biz.rating + ratingShift).coerceIn(2.50, 5.00)
                val nextBulkWeeks = if (isWeekBoundary) max(0, biz.bulkStockDiscountWeeks - 1) else biz.bulkStockDiscountWeeks
                val shareCollected = if (idx == 0) collectedToday else 0L
                val cashImpact = dailyProfit - dailyNewCredit + shareCollected

                dayRevenue += dailySales
                dayProfit += dailyProfit
                dayNewUdhaar += dailyNewCredit
                dayCashDelta += cashImpact

                biz.copy(
                    rating = nextRating,
                    bulkStockDiscountWeeks = nextBulkWeeks,
                    lastPnL = weeklyPnl,
                    lastCashBridge = CashFlowBridge(
                        netProfit = weeklyPnl.netProfit,
                        lessNewUdhaar = -weeklyPnl.newUdhaarGiven,
                        udhaarCollected = shareCollected * 7L,
                        netCashImpact = weeklyPnl.netProfit - weeklyPnl.newUdhaarGiven + (shareCollected * 7L)
                    )
                )
            }

            val dailyLivingCost = 320L + ((working.founder.personalAssetsValue * 0.002) / 7.0).roundToLong()
            dayCashDelta -= dailyLivingCost
            var nextCash = working.cash + dayCashDelta
            nextUdhaar += dayNewUdhaar

            if (nextCash < 0L && isWeekBoundary) {
                val overdraftFee = (abs(nextCash) * 0.025).roundToLong() + 400L
                nextCash -= overdraftFee
                newLogs.add(0, LedgerLog(LogType.BAD, "Overdraft Alert! Bank charged ${formatINR(overdraftFee)} penalty for negative balance."))
            }

            val staff = getStaffSummary(working)
            val nextTotalDays = working.totalDays + 1L
            val nextWeek = ((nextTotalDays - 1L) / 7L).toInt() + 1
            val nextYear = ((nextTotalDays - 1L) / 365L).toInt() + 1
            val yearRolled = nextYear > working.year

            val nextStress = if (isWeekBoundary) {
                val netStressGain = max(-6, (working.ownedBusinesses.size * 4) - (staff.stressRelief / 3))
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

            var nextEconIdx = working.economyIndex
            if (nextTotalDays % 42L == 0L) {
                nextEconIdx = (nextEconIdx + 1) % GameCatalog.economies.size
                val newEcon = GameCatalog.economies[nextEconIdx]
                newLogs.add(0, LedgerLog(LogType.WARN, "Market Cycle Shift: Economy entered '${newEcon.name}' — ${newEcon.description}"))
            }

            val updatedRivals = if (isWeekBoundary) {
                working.rivals.map { r ->
                    if (r.acquired) r else r.copy(netWorth = (r.netWorth * r.growthRate).roundToLong())
                }
            } else {
                working.rivals
            }

            // Scenario trigger (~18% daily chance -> roughly once every 4-5 in-game days)
            if (triggeredEvent == null && Random.nextDouble() < 0.18) {
                val picked = GameCatalog.pickContextualEvent(
                    ownedBizIds = working.ownedBusinesses.map { it.id },
                    netWorth = getNetWorth(working),
                    recentTitles = recentTitles
                )
                triggeredEvent = picked
                recentTitles.add(0, picked.title)
                if (recentTitles.size > 14) {
                    recentTitles.removeAt(recentTitles.lastIndex)
                }
            }

            batchRevenue += dayRevenue
            batchNetProfit += dayProfit
            batchUdhaarCollected += collectedToday

            // Log daily summary if single-day step, or weekly milestone if multi-day jump
            if (safeDays == 1 || isWeekBoundary || step == safeDays) {
                val logType = if (dayProfit >= 0L) LogType.GOOD else LogType.BAD
                val label = if (safeDays == 1) {
                    "Day $nextTotalDays (Wk $nextWeek): Profit ${formatINR(dayProfit)} | Udhaar +${formatINR(collectedToday)} | Cash: ${formatINR(nextCash)}"
                } else {
                    "Day $nextTotalDays (Wk $nextWeek, Yr $nextYear): Batch Profit ${formatINR(batchNetProfit)} | Bank Cash: ${formatINR(nextCash)}"
                }
                newLogs.add(0, LedgerLog(logType, label))
            }

            working = working.copy(
                totalDays = nextTotalDays,
                week = nextWeek,
                year = nextYear,
                cash = nextCash,
                udhaarReceivable = nextUdhaar,
                economyIndex = nextEconIdx,
                ownedBusinesses = updatedBusinesses,
                rivals = updatedRivals,
                founder = working.founder.copy(age = nextAge, health = nextHealth, stress = nextStress),
                activeEvent = triggeredEvent,
                recentEventTitles = recentTitles,
                logs = newLogs.take(55)
            )
        }

        val totalCashDelta = working.cash - startingCash
        val report = if (reportTitle != null) {
            val note = buildString {
                append("Simulated $safeDays full business days across ${working.ownedBusinesses.size} venture(s). ")
                if (triggeredEvent != null) {
                    append("New Decision Alert: '${triggeredEvent.title}' awaits your call!")
                } else {
                    append("All daily GST, salaries, and Udhaar collections settled cleanly.")
                }
            }
            TimeJumpReport(
                title = reportTitle,
                daysAdvanced = safeDays,
                totalRevenue = batchRevenue,
                totalNetProfit = batchNetProfit,
                udhaarCollected = batchUdhaarCollected,
                netCashDelta = totalCashDelta,
                highlightNote = note
            )
        } else {
            working.lastTimeJumpReport
        }

        return working.copy(
            lastTickEpochMillis = System.currentTimeMillis(),
            lastTimeJumpReport = report
        )
    }

    fun advanceWeek(state: GameState): GameState =
        advanceDays(state, 7, "7-Day Weekly Operations Report")

    fun advanceMonth(state: GameState): GameState =
        advanceDays(state, 30, "30-Day Monthly Closing Statement")
}
