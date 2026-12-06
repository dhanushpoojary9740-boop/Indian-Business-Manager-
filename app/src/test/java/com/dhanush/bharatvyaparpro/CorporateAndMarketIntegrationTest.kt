package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class CorporateAndMarketIntegrationTest {

    @Test
    fun economyEngine_fuelShockCascadesHarderOnLogisticsThanAdvisory() {
        val shockMacro = MacroEconomyState(fuelCostIndex = 1.22, inflationPct = 6.8)
        val logMult = EconomyEngine.getSectorFuelAndMacroCostMultiplier("logistics_tech", shockMacro)
        val advMult = EconomyEngine.getSectorFuelAndMacroCostMultiplier("wealth_advisory", shockMacro)
        assertTrue(logMult > advMult)
        assertTrue(logMult > 1.25)
    }

    @Test
    fun economyEngine_marketRegimeDrivesStockBiasAndIpoSubscription() {
        val bullState = GameState(macroEconomy = MacroEconomyState(marketRegime = MarketRegime.BULL_RUN))
        val crashState = GameState(macroEconomy = MacroEconomyState(marketRegime = MarketRegime.MARKET_CRASH))
        val bullSub = EconomyEngine.calculateIpoSubscriptionMultiple(bullState)
        val crashSub = EconomyEngine.calculateIpoSubscriptionMultiple(crashState)
        assertTrue(bullSub > crashSub * 2.0)

        val bullDrift = EconomyEngine.getStockRegimeAndMacroBias("NIFTYBEES", bullState.macroEconomy)
        val crashDrift = EconomyEngine.getStockRegimeAndMacroBias("NIFTYBEES", crashState.macroEconomy)
        assertTrue(bullDrift > 0.0)
        assertTrue(crashDrift < 0.0)
    }

    @Test
    fun economyEngine_stepMonthlyMacroCycleStaysWithinRealisticBounds() {
        var macro = MacroEconomyState()
        val rng = Random(42)
        for (m in 1..24) {
            macro = EconomyEngine.stepMonthlyMacroCycle(macro, m * 30L, rng)
            assertTrue(macro.rbiRepoRatePct in 5.0..8.75)
            assertTrue(macro.inflationPct in 2.8..8.9)
            assertTrue(macro.fuelCostIndex in 0.84..1.35)
            assertTrue(macro.gdpGrowthPct in 3.5..9.6)
            assertTrue(macro.policyNote.isNotBlank())
        }
    }

    @Test
    fun operationsManager_researchPatentAddsIntangibleAssetAndDeductsCash() {
        val state = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "IP Titans", 250_000L, 0L, "agency_growth")
        val res = OperationsManager.researchPatent(state, "pat_ai_ad_engine")
        assertTrue(res.changed)
        assertTrue("pat_ai_ad_engine" in res.nextState.unlockedPatentIds)
        assertEquals(state.cash - 95_000L, res.nextState.cash)
        assertEquals(140_000L, AccountingEngine.calculateBalanceSheet(res.nextState).intangiblePatentsValue)
    }

    @Test
    fun corporateManager_boardProposalPassesWithStrongMajority() {
        val state = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Board Corp", 300_000L, 0L, "agency_growth")
            .copy(
                corporateOffice = CorporateOfficeState(officeLevel = 2),
                cibilScore = 760,
                founder = FounderProfile(reputation = 70)
            )
        val res = CorporateManager.submitBoardProposal(state, "bp_esop_pool")
        assertTrue(res.changed)
        assertTrue(res.nextState.boardVoteHistory.first().passed)
        assertEquals(state.cash - 35_000L, res.nextState.cash)
    }

    @Test
    fun corporateManager_successionBuildsLegacyAndFamilyTrustAtLevel3() {
        var st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Dynasty Corp", 900_000L, 0L, "agency_growth")
        for (lvl in 1..3) {
            val r = CorporateManager.appointOrMentorHeir(st, "Aarav")
            assertTrue(r.changed)
            st = r.nextState
        }
        assertEquals("Aarav", st.succession.heirName)
        assertEquals(3, st.succession.heirTrainingLevel)
        assertTrue(st.succession.familyTrustEstablished)
        assertEquals(60, st.succession.legacyScore)
    }

    @Test
    fun financeManager_launchIpoSetsSubscriptionAndInstitutionalStake() {
        val state = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Dalal Tech", 2_500_000L, 0L, "d2c_commerce")
            .copy(
                licenses = listOf("udyam", "shop_act", "fssai", "gst_reg"),
                macroEconomy = MacroEconomyState(marketRegime = MarketRegime.BULL_RUN)
            )
        val res = FinanceManager.launchIpo(state, isMainboard = false)
        assertTrue(res.changed)
        assertTrue(res.nextState.ipoState.isListed)
        assertTrue(res.nextState.ipoState.ipoSubscriptionMultiple > 2.5)
        assertTrue(res.nextState.ipoState.institutionalOwnershipPct > 10.0)
        assertTrue(res.nextState.cash > state.cash)
    }

    @Test
    fun financeManager_familyOfficeInvestAndRedeemRoundTrip() {
        val state = BusinessEngine.createNewGame("Dhanush", "Udupi", "Wealth Co", 500_000L, 0L, "agency_growth")
        val inv = FinanceManager.investInFamilyOffice(state, "fo_sovereign_bond")
        assertTrue(inv.changed)
        assertEquals(state.cash - 100_000L, inv.nextState.cash)
        assertEquals(100_000L, AccountingEngine.getFamilyOfficeTotalValue(inv.nextState))

        val red = FinanceManager.redeemFamilyOfficeAsset(inv.nextState, "fo_sovereign_bond")
        assertTrue(red.changed)
        assertEquals(state.cash, red.nextState.cash)
        assertEquals(0L, AccountingEngine.getFamilyOfficeTotalValue(red.nextState))
    }

    @Test
    fun financeManager_refinanceLoansReducesLoanRateAndDeductsFee() {
        val state = GameState(
            cash = 100_000L,
            totalDebt = 1_000_000L,
            loanInterestRate = 0.145,
            cibilScore = 825,
            hiredExecutiveIds = listOf("exec_cfo")
        )
        val res = FinanceManager.refinanceLoans(state)
        assertTrue(res.changed)
        assertTrue(res.nextState.loanInterestRate < 0.10)
        assertTrue(res.nextState.cash < state.cash)
    }

    @Test
    fun endToEndIntegration_30DaySimulationGeneratesMonthlySummaryAndCompoundsFamilyOffice() {
        var st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Scale Empire", 500_000L, 0L, "agency_growth")
        st = FinanceManager.investInFamilyOffice(st, "fo_sovereign_bond").nextState
        for (i in 1..30) {
            st = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        }
        assertEquals(31L, st.totalDays)
        assertTrue(st.monthlySummaries.isNotEmpty())
        assertTrue(AccountingEngine.getFamilyOfficeTotalValue(st) > 100_000L)
        assertTrue(st.newsFeed.size >= 2)
    }
}
