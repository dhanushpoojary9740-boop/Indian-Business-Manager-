package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.AccountingEngine
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountingEngineTest {

    @Test
    fun balanceSheetEquation_holdsWithDisaggregatedCurrentAndNonCurrent() {
        val state = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Bharat Corp", 500_000L, 150_000L, "d2c_commerce")
            .copy(
                unlockedPatentIds = listOf("pat_ai_ad_engine"),
                fixedDeposits = listOf(FixedDepositAccount("fd1", "14d FD", 50_000L, 0.07, 1L, 15L)),
                familyOfficeAssets = listOf(FamilyOfficeAsset("fo1", "Bond", "CORE", 100_000L, 102_000L, 0.0002))
            )
        val bs = AccountingEngine.calculateBalanceSheet(state)
        assertEquals(bs.currentAssetsTotal + bs.nonCurrentAssetsTotal, bs.totalAssets)
        assertEquals(bs.currentLiabilitiesTotal + bs.longTermLiabilitiesTotal, bs.totalLiabilities)
        assertEquals(bs.totalAssets - bs.totalLiabilities, bs.ownerNetEquity)
        assertEquals(140_000L, bs.intangiblePatentsValue)
        assertEquals(50_000L, bs.fixedDepositsValue)
        assertEquals(102_000L, bs.familyOfficeAndPersonalValue)
    }

    @Test
    fun cashFlowForecast_accountsForExpiringContractsNonLinearly() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Contract Co", 80_000L, 0L, "wealth_advisory")
        val withShortContract = base.copy(
            activeContracts = listOf(
                ActiveContract("c1", "Client", "10d Retainer", "wealth_advisory", 10, 10, 10_000L, 50_000L, 5)
            )
        )
        val fc = AccountingEngine.forecastCashFlow(withShortContract)
        val gain30 = fc.projected30dCash - withShortContract.cash
        val gainNext30 = fc.projected60dCash - fc.projected30dCash
        assertTrue(gain30 > gainNext30)
    }

    @Test
    fun cashFlowForecast_includesMaturingFixedDeposits() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "FD Corp", 50_000L, 0L, "agency_growth")
        val withFd = base.copy(
            fixedDeposits = listOf(FixedDepositAccount("fd1", "14d FD", 200_000L, 0.07, 1L, 15L))
        )
        val fcBase = AccountingEngine.forecastCashFlow(base)
        val fcFd = AccountingEngine.forecastCashFlow(withFd)
        assertTrue(fcFd.projected30dCash >= fcBase.projected30dCash + 200_000L)
    }

    @Test
    fun cashFlowForecast_subtractsDueSupplierCreditLines() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Credit Corp", 100_000L, 0L, "agency_growth")
        val withCredit = base.copy(
            activeSupplierCredits = listOf(ActiveSupplierCredit("sc1", "Vendor", 40_000L, 10, 14, 4, 8))
        )
        val fcBase = AccountingEngine.forecastCashFlow(base)
        val fcCred = AccountingEngine.forecastCashFlow(withCredit)
        assertEquals(fcBase.projected30dCash - 40_000L, fcCred.projected30dCash)
    }

    @Test
    fun financialRisk_handlesZeroDebtCleanly() {
        val debtFree = BusinessEngine.createNewGame("Dhanush", "Udupi", "Clean Corp", 100_000L, 0L, "agency_growth")
        val risk = AccountingEngine.evaluateFinancialRisk(debtFree)
        assertTrue(risk.hasZeroDebt)
        assertEquals(0.0, risk.debtToEquityRatio, 0.001)
        assertFalse(risk.isInsolvencyRisk)
    }

    @Test
    fun financialRisk_flagsNegativeEbitdaExplicitly() {
        val lossMaker = BusinessEngine.createNewGame("Dhanush", "Udupi", "Burn Corp", 200_000L, 0L, "agency_growth")
            .copy(
                ownedBusinesses = listOf(
                    OwnedBusiness(id = "agency_growth", weeklyMarketing = 50_000L, priceMultiplier = 0.60f)
                )
            )
        val risk = AccountingEngine.evaluateFinancialRisk(BusinessEngine.recalculatePreview(lossMaker))
        assertTrue(risk.hasNegativeEbitda)
        assertEquals("OPERATING LOSS", risk.statusLabel)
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
    }

    @Test
    fun refinanceQuote_returnsFalseWhenNoDebtOrRateAlreadyOptimal() {
        val noDebt = GameState(cash = 100_000L, totalDebt = 0L, loanInterestRate = 0.145)
        assertFalse(AccountingEngine.getRefinanceQuote(noDebt).canRefinance)

        val optimal = GameState(cash = 100_000L, totalDebt = 500_000L, loanInterestRate = 0.085, cibilScore = 720)
        assertFalse(AccountingEngine.getRefinanceQuote(optimal).canRefinance)
    }

    @Test
    fun balanceSheet_includesRealEstateAndSubsidiariesInNonCurrentAssets() {
        val state = GameState(
            cash = 50_000L,
            ownedRealEstate = listOf(OwnedRealEstate("re1", "Plaza", 450_000L, 2_400L, 1L)),
            ownedSubsidiaryIds = listOf("sub_mena_foods")
        )
        val bs = AccountingEngine.calculateBalanceSheet(state)
        assertEquals(450_000L, bs.realEstateValue)
        assertTrue(bs.subsidiariesAndHubsValue >= 4_500_000L)
        assertTrue(bs.nonCurrentAssetsTotal >= 4_950_000L)
    }
}
