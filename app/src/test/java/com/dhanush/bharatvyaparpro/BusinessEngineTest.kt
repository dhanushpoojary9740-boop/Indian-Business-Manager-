package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BusinessEngineTest {

    @Test
    fun createNewGame_initializesProductsAndBalanceSheet() {
        val state = BusinessEngine.createNewGame(
            playerName = "Dhanush",
            cityName = "Brahmavara",
            companyName = "Apex Group",
            startCash = 15_000L,
            startDebt = 0L,
            starterBizId = "tiffin_cart"
        )
        assertEquals(1, state.ownedBusinesses.size)
        assertTrue(state.ownedBusinesses.first().products.isNotEmpty())
        val bs = BusinessEngine.calculateBalanceSheet(state)
        assertEquals(bs.totalAssets - bs.totalLiabilities, bs.ownerNetEquity)
    }

    @Test
    fun migrateSave_upgradesOldVersionAndInitializesDefaults() {
        val legacy = GameState(saveVersion = 1, treasuryPrices = emptyMap())
        val migrated = BusinessEngine.migrateSave(legacy)
        assertEquals(5, migrated.saveVersion)
        assertTrue(migrated.treasuryPrices.isNotEmpty())
    }

    @Test
    fun effectiveLoanRate_reflectsCibilAndCfoDiscount() {
        val base = GameState(cibilScore = 800, hiredExecutiveIds = emptyList())
        val withCfo = base.copy(hiredExecutiveIds = listOf("exec_cfo"))
        val rateBase = BusinessEngine.getEffectiveLoanRate(base)
        val rateCfo = BusinessEngine.getEffectiveLoanRate(withCfo)
        assertTrue(rateCfo < rateBase)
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
            starterBizId = "tiffin_cart"
        ).copy(lastTickEpochMillis = startEpoch, dayProgressMillis = 0L)

        // Simulate 10 real days elapsed (10 * 2h)
        val tenGameDaysMs = 10L * BusinessEngine.REAL_MILLIS_PER_GAME_DAY
        val synced = BusinessEngine.syncRealTime(state, startEpoch + tenGameDaysMs, isResume = true)
        val actualDays = synced.totalDays - state.totalDays
        if (actualDays < 10L) {
            assertEquals(startEpoch + actualDays * BusinessEngine.REAL_MILLIS_PER_GAME_DAY, synced.lastTickEpochMillis)
        } else {
            assertEquals(startEpoch + tenGameDaysMs, synced.lastTickEpochMillis)
        }
    }
}
