package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessEngineTest {

    @Test
    fun createNewGame_usesCleanBusinessIdsAndInitializesNews() {
        val state = BusinessEngine.createNewGame("Dhanush", "Brahmavara", "Apex Group", 15_000L, 0L, "agency_growth")
        assertEquals("agency_growth", state.selectedBizId)
        assertEquals(1, state.ownedBusinesses.size)
        assertTrue(state.ownedBusinesses.first().products.isNotEmpty())
        assertTrue(state.newsFeed.isNotEmpty())
    }

    @Test
    fun effectiveLoanRate_reflectsCibilAndCfoDiscount() {
        val base = GameState(cibilScore = 800, hiredExecutiveIds = emptyList())
        val withCfo = base.copy(hiredExecutiveIds = listOf("exec_cfo"))
        assertTrue(BusinessEngine.getEffectiveLoanRate(withCfo) < BusinessEngine.getEffectiveLoanRate(base))
    }

    @Test
    fun cityCostMultiplier_scalesUpForMetroCities() {
        val hometown = GameState(unlockedCities = emptyList())
        val mumbai = GameState(unlockedCities = listOf("city_mumbai"))
        assertEquals(1.0, BusinessEngine.getCityOperatingCostMultiplier(hometown), 0.001)
        assertTrue(BusinessEngine.getCityOperatingCostMultiplier(mumbai) > 1.15)
    }

    @Test
    fun syncRealTime_preservesUnsimulatedTimeWhenInterrupted() {
        val startEpoch = 1_000_000_000L
        val state = BusinessEngine.createNewGame("Dhanush", "Udupi", "Global Corp", 50_000L, 0L, "agency_growth")
            .copy(lastTickEpochMillis = startEpoch, dayProgressMillis = 0L)
        val tenGameDaysMs = 10L * BusinessEngine.REAL_MILLIS_PER_GAME_DAY
        val synced = BusinessEngine.syncRealTime(state, startEpoch + tenGameDaysMs, isResume = true)
        val actualDays = synced.totalDays - state.totalDays
        if (actualDays < 10L) {
            assertEquals(startEpoch + actualDays * BusinessEngine.REAL_MILLIS_PER_GAME_DAY, synced.lastTickEpochMillis)
        } else {
            assertEquals(startEpoch + tenGameDaysMs, synced.lastTickEpochMillis)
        }
    }

    @Test
    fun syncRealTime_capsSingleBatchAt60DaysAndPreservesRemainder() {
        val startEpoch = 2_000_000_000L
        val state = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Titan Holdings", 100_000L, 0L, "agency_growth")
            .copy(lastTickEpochMillis = startEpoch, dayProgressMillis = 0L)
        val eightyGameDaysMs = 80L * BusinessEngine.REAL_MILLIS_PER_GAME_DAY
        val synced = BusinessEngine.syncRealTime(state, startEpoch + eightyGameDaysMs, isResume = true)
        val actualDays = synced.totalDays - state.totalDays
        assertTrue(actualDays in 1L..60L)
        assertEquals(startEpoch + actualDays * BusinessEngine.REAL_MILLIS_PER_GAME_DAY, synced.lastTickEpochMillis)
    }

    @Test
    fun syncRealTime_pausedClockDoesNotAdvanceDays() {
        val startEpoch = 3_000_000_000L
        val state = BusinessEngine.createNewGame("Dhanush", "Udupi", "Paused Corp", 25_000L, 0L, "agency_growth")
            .copy(lastTickEpochMillis = startEpoch, isLiveClockRunning = false)
        val synced = BusinessEngine.syncRealTime(state, startEpoch + (5L * BusinessEngine.REAL_MILLIS_PER_GAME_DAY), isResume = true)
        assertEquals(state.totalDays, synced.totalDays)
    }

    @Test
    fun complaintsAndSupplierDelays_reduceWeeklyRevenue() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Ops Corp", 50_000L, 0L, "agency_growth")
        val cleanBiz = base.ownedBusinesses.first().copy(openComplaints = 0, supplierDelayDays = 0)
        val troubledBiz = cleanBiz.copy(openComplaints = 6, supplierDelayDays = 2)
        val cleanPnl = BusinessEngine.calculateBusinessWeek(base, cleanBiz, applyVariance = false)
        val troubledPnl = BusinessEngine.calculateBusinessWeek(base, troubledBiz, applyVariance = false)
        assertTrue(troubledPnl.grossSales < cleanPnl.grossSales)
    }

    @Test
    fun highMorale_boostsWeeklySalesOverLowMorale() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "People Corp", 50_000L, 0L, "d2c_commerce")
        val lowMorale = base.ownedBusinesses.first().copy(employeeMorale = 30)
        val highMorale = lowMorale.copy(employeeMorale = 95)
        val lowPnl = BusinessEngine.calculateBusinessWeek(base, lowMorale, applyVariance = false)
        val highPnl = BusinessEngine.calculateBusinessWeek(base, highMorale, applyVariance = false)
        assertTrue(highPnl.grossSales > lowPnl.grossSales)
    }

    @Test
    fun patents_reduceUnitCostAndBoostDemand() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "IP Corp", 500_000L, 0L, "agency_growth")
        val withPatents = base.copy(unlockedPatentIds = listOf("pat_ai_ad_engine", "pat_upi_switch"))
        val p1 = BusinessEngine.calculateBusinessWeek(base, base.ownedBusinesses.first(), applyVariance = false)
        val p2 = BusinessEngine.calculateBusinessWeek(withPatents, withPatents.ownedBusinesses.first(), applyVariance = false)
        assertTrue(p2.unitCost < p1.unitCost)
        assertTrue(p2.actualDailyCustomers >= p1.actualDailyCustomers)
    }

    @Test
    fun advanceDay_updatesInventoryAndCashTransactions() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Daily Corp", 50_000L, 0L, "agency_growth")
        val next = BusinessEngine.advanceDays(base, 1)
        assertEquals(2L, next.totalDays)
        assertTrue(next.cashTransactions.size > base.cashTransactions.size)
    }
}
