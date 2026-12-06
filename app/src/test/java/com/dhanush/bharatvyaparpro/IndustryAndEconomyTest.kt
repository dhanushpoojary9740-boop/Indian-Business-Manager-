package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class IndustryAndEconomyTest {

    @Test
    fun industryOperations_allEightSectorsHaveDistinctTelemetryAndActions() {
        val titles = mutableSetOf<String>()
        for (tpl in GameCatalog.businesses) {
            val st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Multi Corp", tpl.setupCost + 2_000_000L, 0L, tpl.id)
            val view = IndustryOperationsEngine.getTelemetryView(st.ownedBusinesses.first(), st)
            titles.add(view.moduleTitle)
            assertTrue(view.primaryActionCost > 0L)
            assertTrue(view.secondaryActionCost > 0L)
            assertTrue(view.demandMultiplier in 0.65..1.90)
            assertTrue(view.costMultiplier in 0.70..1.50)

            val res1 = IndustryOperationsEngine.performIndustryAction(st, isPrimary = true)
            assertTrue(res1.changed)
            val res2 = IndustryOperationsEngine.performIndustryAction(res1.nextState, isPrimary = false)
            assertTrue(res2.changed)
        }
        assertEquals(GameCatalog.businesses.size, titles.size)
    }

    @Test
    fun incompetentCeo_damagesCompanyPerformanceComparedToWorldClassCeo() {
        val base = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Leader Co", 10_000_000L, 0L, "d2c_commerce")
            .copy(corporateOffice = CorporateOfficeState(officeLevel = 2))
        val badRes = CorporateManager.hireExecutiveCandidate(base, "exec_ceo", "c_ceo_3") // Ability 2/10
        val goodRes = CorporateManager.hireExecutiveCandidate(base, "exec_ceo", "c_ceo_1") // Ability 9/10

        assertTrue(badRes.changed && goodRes.changed)
        val badMult = CorporateManager.getExecutiveGroupPerformanceMultiplier(badRes.nextState)
        val goodMult = CorporateManager.getExecutiveGroupPerformanceMultiplier(goodRes.nextState)
        assertTrue(badMult < 1.0)
        assertTrue(goodMult > 1.0)
        assertTrue(goodMult > badMult + 0.15)

        val badPnl = BusinessEngine.calculateBusinessWeek(badRes.nextState, badRes.nextState.ownedBusinesses.first(), false)
        val goodPnl = BusinessEngine.calculateBusinessWeek(goodRes.nextState, goodRes.nextState.ownedBusinesses.first(), false)
        assertTrue(goodPnl.grossSales > badPnl.grossSales)
    }

    @Test
    fun executiveResignation_triggersWhenLoyaltyFallsCriticallyLow() {
        val st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Crisis Co", 50_000L, 0L, "agency_growth")
            .copy(
                totalDays = 6L,
                lastEventDay = 6L,
                cash = -500_000L,
                hiredExecutiveIds = listOf("exec_coo"),
                executiveProfiles = mapOf(
                    "exec_coo" to ExecutiveProfileState(roleId = "exec_coo", name = "Test COO", skillLevel = 6, loyaltyScore = 25)
                )
            )
        // Advance 1 day from Day 6 -> Day 7 (week boundary) with negative cash (-6 loyalty -> 19 <= 22 -> resigns!)
        val after = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        assertEquals(7L, after.totalDays)
        assertFalse("exec_coo" in after.hiredExecutiveIds)
    }

    @Test
    fun executiveDismissAndBonus_updateStateAndCashCleanly() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Exec Co", 600_000L, 0L, "agency_growth")
            .copy(corporateOffice = CorporateOfficeState(officeLevel = 1))
        val hired = CorporateManager.hireExecutiveCandidate(base, "exec_branch_mgr", "c_bm_1").nextState
        assertTrue("exec_branch_mgr" in hired.hiredExecutiveIds)

        val coached = CorporateManager.awardExecutiveBonusOrTrain(hired, "exec_branch_mgr")
        assertTrue(coached.changed)
        assertEquals(7, coached.nextState.executiveProfiles["exec_branch_mgr"]?.skillLevel)

        val dismissed = CorporateManager.dismissExecutive(coached.nextState, "exec_branch_mgr")
        assertTrue(dismissed.changed)
        assertFalse("exec_branch_mgr" in dismissed.nextState.hiredExecutiveIds)
    }

    @Test
    fun livingIndianEconomy_allElevenShockScenariosApplyValidMacroEffects() {
        assertEquals(11, GameCatalog.economicShocks.size)
        val base = MacroEconomyState()
        for (shock in GameCatalog.economicShocks) {
            val next = EconomyEngine.applyEconomicShock(base, shock, 30L)
            assertEquals(shock.id, next.activeShockId)
            assertEquals(shock.title, next.activeShockTitle)
            assertTrue(next.rbiRepoRatePct in 5.0..8.75)
            assertTrue(next.inflationPct in 2.8..8.9)
            assertTrue(next.consumerConfidence in 38.0..95.0)
            assertTrue(next.bankingLiquidityIndex in 0.70..1.25)
        }
    }

    @Test
    fun rbiRateHikeShock_raisesLoanRateAndLowersConsumerConfidence() {
        val base = MacroEconomyState()
        val hike = GameCatalog.economicShocks.first { it.id == "shk_rbi_hike" }
        val shocked = EconomyEngine.applyEconomicShock(base, hike, 30L)
        assertTrue(shocked.rbiRepoRatePct > base.rbiRepoRatePct)
        assertTrue(shocked.consumerConfidence < base.consumerConfidence)
        assertTrue(shocked.bankingLiquidityIndex < base.bankingLiquidityIndex)
    }

    @Test
    fun oilCrisisShock_raisesFuelAndLogisticsCostMoreThanAdvisory() {
        val oil = GameCatalog.economicShocks.first { it.id == "shk_oil_crisis" }
        val shocked = EconomyEngine.applyEconomicShock(MacroEconomyState(), oil, 30L)
        val logCost = EconomyEngine.getSectorFuelAndMacroCostMultiplier("logistics_tech", shocked)
        val advCost = EconomyEngine.getSectorFuelAndMacroCostMultiplier("wealth_advisory", shocked)
        assertTrue(logCost > advCost)
        assertTrue(logCost > 1.20)
    }

    @Test
    fun rupeeDepreciationShock_boostsExportPayoutRelativeToSteadyRate() {
        val base = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Export Co", 500_000L, 0L, "agency_growth")
        val depShock = GameCatalog.economicShocks.first { it.id == "shk_rupee_dep" }
        val weakInrState = base.copy(macroEconomy = EconomyEngine.applyEconomicShock(base.macroEconomy, depShock, 30L))

        val normalTrade = TreasuryManager.launchTradeContract(base, "tr_exp_saas_gulf").nextState.activeTradeContracts.first()
        val weakInrTrade = TreasuryManager.launchTradeContract(weakInrState, "tr_exp_saas_gulf").nextState.activeTradeContracts.first()
        assertTrue(weakInrTrade.expectedPayout > normalTrade.expectedPayout)
    }

    @Test
    fun festivalBoomShock_liftsD2cDemandMultiplier() {
        val base = MacroEconomyState()
        val fest = GameCatalog.economicShocks.first { it.id == "shk_festival_boom" }
        val shocked = EconomyEngine.applyEconomicShock(base, fest, 30L)
        val normalDem = EconomyEngine.getIndustrySpecificMacroDemandFactor("d2c_commerce", base)
        val festDem = EconomyEngine.getIndustrySpecificMacroDemandFactor("d2c_commerce", shocked)
        assertTrue(festDem > normalDem * 1.15)
    }

    @Test
    fun recessionShock_triggersMarketCrashRegime() {
        val rec = GameCatalog.economicShocks.first { it.id == "shk_recession" }
        val shocked = EconomyEngine.applyEconomicShock(MacroEconomyState(), rec, 30L)
        assertEquals(MarketRegime.MARKET_CRASH, shocked.marketRegime)
        assertTrue(EconomyEngine.getStockRegimeAndMacroBias("NIFTYBEES", shocked) < 0.0)
    }

    @Test
    fun hqBuilder_purchaseLandArchitectureAndFloorDepartments() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Tower Co", 1_500_000L, 0L, "agency_growth")
            .copy(corporateOffice = CorporateOfficeState(officeLevel = 1))
        val landRes = CorporateManager.buyHqLand(base)
        assertTrue(landRes.changed)
        assertTrue(landRes.nextState.corporateOffice.hqLandOwned)

        val archRes = CorporateManager.selectHqArchitecture(landRes.nextState, "Neo-Classical Heritage")
        assertTrue(archRes.changed)
        assertEquals("Neo-Classical Heritage", archRes.nextState.corporateOffice.architectureStyle)

        val floorRes = CorporateManager.assignHqFloorDepartment(archRes.nextState, "Legal & Regulatory Desk")
        assertTrue(floorRes.changed)
        assertTrue("Legal & Regulatory Desk" in floorRes.nextState.corporateOffice.assignedFloorDepartments)
    }

    @Test
    fun legalDepartment_canDefendOrSettleActiveCases() {
        val lc = LegalCaseState("leg1", "SEBI Disclosure Notice", "SEBI PROBE", 50_000L, 10_000L, "Review")
        val st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Legal Co", 200_000L, 0L, "agency_growth")
            .copy(activeLegalCase = lc)
        val settled = CorporateManager.resolveLegalCase(st, defendInCourt = false)
        assertTrue(settled.changed)
        assertNull(settled.nextState.activeLegalCase)
        assertEquals(st.cash - 32_500L, settled.nextState.cash)
    }

    @Test
    fun nineExecutiveHierarchyRoles_existInCatalog() {
        assertEquals(9, GameCatalog.executiveRoles.size)
        val ids = GameCatalog.executiveRoles.map { it.id }.toSet()
        assertTrue("exec_md" in ids)
        assertTrue("exec_ceo" in ids)
        assertTrue("exec_branch_mgr" in ids)
    }

    @Test
    fun govtInfraShock_boostsDefenceAndSolarDemand() {
        val infra = GameCatalog.economicShocks.first { it.id == "shk_govt_infra" }
        val shocked = EconomyEngine.applyEconomicShock(MacroEconomyState(), infra, 30L)
        assertTrue(shocked.govtSpendingIndex > 1.05)
        assertTrue(EconomyEngine.getIndustrySpecificMacroDemandFactor("solar_energy", shocked) > 1.15)
    }
}
