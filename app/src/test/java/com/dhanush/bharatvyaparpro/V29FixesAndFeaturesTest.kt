package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class V29FixesAndFeaturesTest {

    @Test
    fun loanRefinance_preservesCfoAndRepoDiscountAfterRecalculatePreview() {
        val state = GameState(
            cash = 200_000L,
            totalDebt = 1_000_000L,
            loanInterestRate = 0.145,
            cibilScore = 825,
            hiredExecutiveIds = listOf("exec_cfo"),
            ownedBusinesses = listOf(OwnedBusiness(id = "agency_growth"))
        )
        val expectedTargetRate = BusinessEngine.getEffectiveLoanRate(state)
        assertTrue(expectedTargetRate < BusinessEngine.getInterestRateForCibil(825))

        val refi = FinanceManager.refinanceLoans(state)
        assertTrue(refi.changed)
        // Refinanced rate MUST NOT be overwritten back to plain CIBIL tier rate by recalculatePreview()!
        assertEquals(expectedTargetRate, refi.nextState.loanInterestRate, 0.0001)

        val recalculatedAgain = BusinessEngine.recalculatePreview(refi.nextState)
        assertEquals(expectedTargetRate, recalculatedAgain.loanInterestRate, 0.0001)
    }

    @Test
    fun buyHqLand_capitalizesOnStandaloneCorporateBalanceSheetNotPersonalWealth() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "HQ Corp", 1_000_000L, 0L, "agency_growth")
        val beforePersonal = base.founder.personalAssetsValue
        val beforeBs = AccountingEngine.calculateBalanceSheet(base)
        assertEquals(0L, beforeBs.corporateHqValue)

        val res = CorporateManager.buyHqLand(base)
        assertTrue(res.changed)
        val afterBs = AccountingEngine.calculateBalanceSheet(res.nextState)

        // Personal wealth MUST remain untouched; HQ Land belongs to Standalone Corporate Assets!
        assertEquals(beforePersonal, res.nextState.founder.personalAssetsValue)
        assertEquals(beforePersonal, afterBs.founderPersonalNetWorth)
        assertEquals(250_000L, afterBs.corporateHqValue)
        // Net worth stays neutral on cash-for-land asset swap (₹2.5L cash -> ₹2.5L corporate land)
        assertEquals(beforeBs.ownerNetEquity, afterBs.ownerNetEquity)
    }

    @Test
    fun acquireAndHostileTakeoverRival_capitalizeOnCorporateBalanceSheetNotPersonalWealth() {
        val base = BusinessEngine.createNewGame("Dhanush", "Mumbai", "M&A Titan", 5_000_000L, 0L, "d2c_commerce")
        val beforePersonal = base.founder.personalAssetsValue
        val rival0 = base.rivals[0]

        val friendly = CorporateManager.acquireRival(base, 0, hostile = false)
        assertTrue(friendly.changed)
        assertTrue(friendly.nextState.rivals[0].acquired)
        assertEquals(beforePersonal, friendly.nextState.founder.personalAssetsValue)

        val bsFriendly = AccountingEngine.calculateBalanceSheet(friendly.nextState)
        assertEquals(rival0.netWorth, bsFriendly.acquiredRivalsValue)
        assertEquals(beforePersonal, bsFriendly.founderPersonalNetWorth)

        val rival1 = friendly.nextState.rivals[1]
        val hostile = CorporateManager.acquireRival(friendly.nextState, 1, hostile = true)
        assertTrue(hostile.changed)
        assertTrue(hostile.nextState.rivals[1].acquired)
        assertEquals(beforePersonal, hostile.nextState.founder.personalAssetsValue)

        val bsHostile = AccountingEngine.calculateBalanceSheet(hostile.nextState)
        assertEquals(rival0.netWorth + rival1.netWorth, bsHostile.acquiredRivalsValue)
    }

    @Test
    fun equityPartnerRound_updatesShareCapitalPaidInAndAddsVcToCapTable() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "ScaleUp Co", 250_000L, 0L, "agency_growth")
        val beforeShareCap = base.shareCapitalPaidIn
        val beforeTotalShares = base.shareholders.sumOf { it.sharesOwned }

        val res = FinanceManager.closeEquityPartnerRound(base, "eq_angel_hometown")
        assertTrue(res.changed)
        assertEquals(beforeShareCap + 45_000L, res.nextState.shareCapitalPaidIn)
        assertTrue("eq_angel_hometown" in res.nextState.completedPartnerRoundIds)
        assertTrue(res.nextState.shareholders.any { it.type == ShareholderType.VENTURE_CAPITAL })
        assertTrue(res.nextState.shareholders.sumOf { it.sharesOwned } > beforeTotalShares)

        // Balance sheet equation remains exact after partner equity injection
        val bs = AccountingEngine.calculateBalanceSheet(res.nextState)
        assertEquals(bs.ownerNetEquity, bs.shareCapital + bs.retainedEarnings + bs.otherEquityReserves)
    }

    @Test
    fun monthlyFinancialSummary_accumulatesTrueDailyRevenueAndResetsOnDay30() {
        var st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Accurate Books Co", 500_000L, 0L, "agency_growth")
            .copy(totalDays = 25L, lastEventDay = 25L, currentMonthRevenueAcc = 0L, currentMonthProfitAcc = 0L)

        // Advance day-by-day for 4 days (Days 26, 27, 28, 29)
        repeat(4) {
            st = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        }
        assertEquals(29L, st.totalDays)
        val accBeforeDay30 = st.currentMonthRevenueAcc
        assertTrue(accBeforeDay30 > 0L)
        assertTrue(st.monthlySummaries.isEmpty())

        // Advance onto Day 30 -> records exact accumulated revenue and resets running accumulator to 0
        st = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        assertEquals(30L, st.totalDays)
        assertEquals(1, st.monthlySummaries.size)
        assertTrue(st.monthlySummaries.first().revenue > accBeforeDay30)
        assertEquals(0L, st.currentMonthRevenueAcc)
        assertEquals(0L, st.currentMonthProfitAcc)
    }

    @Test
    fun saveMigration_v9UpgradesCleanlyToV10() {
        val v9 = BusinessEngine.createNewGame("Dhanush", "Udupi", "V9 Corp", 100_000L, 0L, "agency_growth")
            .copy(saveVersion = 9, currentMonthRevenueAcc = -500L)
        val v10 = SaveMigrationEngine.migrateToLatest(v9)
        assertEquals(10, v10.saveVersion)
        assertEquals(0L, v10.currentMonthRevenueAcc)
    }
}
