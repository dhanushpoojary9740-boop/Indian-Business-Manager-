package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessEngineTest {

    @Test
    fun createNewGame_usesCleanBusinessIdsAndInitializesNews() {
        val state = BusinessEngine.createNewGame(
            playerName = "Dhanush",
            cityName = "Brahmavara",
            companyName = "Apex Group",
            startCash = 15_000L,
            startDebt = 0L,
            starterBizId = "agency_growth"
        )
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
        val state = BusinessEngine.createNewGame(
            playerName = "Dhanush",
            cityName = "Udupi",
            companyName = "Global Corp",
            startCash = 50_000L,
            startDebt = 0L,
            starterBizId = "agency_growth"
        ).copy(lastTickEpochMillis = startEpoch, dayProgressMillis = 0L)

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
        val state = BusinessEngine.createNewGame(
            playerName = "Dhanush",
            cityName = "Bengaluru",
            companyName = "Titan Holdings",
            startCash = 100_000L,
            startDebt = 0L,
            starterBizId = "agency_growth"
        ).copy(lastTickEpochMillis = startEpoch, dayProgressMillis = 0L)

        val eightyGameDaysMs = 80L * BusinessEngine.REAL_MILLIS_PER_GAME_DAY
        val synced = BusinessEngine.syncRealTime(state, startEpoch + eightyGameDaysMs, isResume = true)
        val actualDays = synced.totalDays - state.totalDays
        assertTrue(actualDays in 1L..60L)
        assertEquals(startEpoch + actualDays * BusinessEngine.REAL_MILLIS_PER_GAME_DAY, synced.lastTickEpochMillis)
    }
}
