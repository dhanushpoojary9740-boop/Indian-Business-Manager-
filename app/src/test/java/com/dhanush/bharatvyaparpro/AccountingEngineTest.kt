package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.AccountingEngine
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.GameState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountingEngineTest {

    @Test
    fun balanceSheetEquation_alwaysHolds() {
        val state = BusinessEngine.createNewGame(
            playerName = "Dhanush",
            cityName = "Mumbai",
            companyName = "Bharat Corp",
            startCash = 250_000L,
            startDebt = 150_000L,
            starterBizId = "d2c_commerce"
        )
        val bs = AccountingEngine.calculateBalanceSheet(state)
        assertEquals(bs.totalAssets - bs.totalLiabilities, bs.ownerNetEquity)
    }

    @Test
    fun cashFlowForecast_projects30_60_90DaysConsistently() {
        val state = BusinessEngine.createNewGame(
            playerName = "Dhanush",
            cityName = "Bengaluru",
            companyName = "ScaleUp Ltd",
            startCash = 75_000L,
            startDebt = 0L,
            starterBizId = "wealth_advisory"
        )
        val fc = AccountingEngine.forecastCashFlow(state)
        assertEquals(state.cash + fc.dailyNetCashflow * 30L, fc.projected30dCash)
        assertEquals(state.cash + fc.dailyNetCashflow * 60L, fc.projected60dCash)
        assertEquals(state.cash + fc.dailyNetCashflow * 90L, fc.projected90dCash)
    }

    @Test
    fun financialRisk_flagsInsolvencyWhenLiabilitiesExceedAssets() {
        val distressed = GameState(cash = -50_000L, totalDebt = 500_000L, inventoryValue = 0L)
        val risk = AccountingEngine.evaluateFinancialRisk(distressed)
        assertTrue(risk.isInsolvencyRisk)
        assertEquals("INSOLVENCY RISK", risk.statusLabel)
    }

    @Test
    fun refinanceQuote_detectsSavingsWhenRateImproves() {
        val highRateDebt = GameState(
            cash = 100_000L,
            totalDebt = 1_000_000L,
            loanInterestRate = 0.145,
            cibilScore = 825,
            hiredExecutiveIds = listOf("exec_cfo")
        )
        val quote = AccountingEngine.getRefinanceQuote(highRateDebt)
        assertTrue(quote.canRefinance)
        assertTrue(quote.annualInterestSavings > quote.processingFee)

        val noDebt = highRateDebt.copy(totalDebt = 0L)
        assertFalse(AccountingEngine.getRefinanceQuote(noDebt).canRefinance)
    }
}
