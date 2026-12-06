package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class V28AuditAndSystemsTest {

    @Test
    fun accountingClassifications_pnlSeparatesCogsOpexEbitdaEbitInterestTaxAndGst() {
        val st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "IndAS Corp", 500_000L, 200_000L, "d2c_commerce")
            .copy(staffCounts = mapOf("helper" to 2, "accountant" to 1))
        val pnl = BusinessEngine.calculateBusinessWeek(st, st.ownedBusinesses.first(), applyVariance = false)

        // Exact accounting identities
        assertEquals(pnl.grossSales - pnl.cogs - pnl.spoilage, pnl.grossProfit)
        val expectedPureOpex = pnl.allocatedWages + pnl.staffPfEsic + pnl.rent + pnl.utilities +
            pnl.marketing + pnl.maintenance + pnl.platformAndPosFees
        assertEquals(expectedPureOpex, pnl.totalOperatingExpenses)
        // EBITDA strictly excludes GST, Depreciation, Interest & Income Tax
        assertEquals(pnl.grossProfit - pnl.totalOperatingExpenses, pnl.ebitda)
        // EBIT = EBITDA - Depreciation
        assertEquals(pnl.ebitda - pnl.equipmentDepreciation, pnl.ebit)
        // PBT = EBIT - Interest
        assertEquals(pnl.ebit - pnl.allocatedInterest, pnl.profitBeforeTax)
        // PAT = PBT - Income Tax
        assertEquals(pnl.profitBeforeTax - pnl.incomeTaxProvision, pnl.netProfit)
        // GST tracked in its own liability ledger (non-zero output GST)
        assertTrue(pnl.outputGst > 0L)
    }

    @Test
    fun gstLiabilityLedger_accruesDailyAndRemitsOnDay20AndManually() {
        var st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "GST Corp", 400_000L, 0L, "agency_growth")
            .copy(totalDays = 17L, gstLiabilityPayable = 0L)
        // Days 18 & 19 accrue GST liability
        st = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        st = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        assertTrue(st.gstLiabilityPayable > 0L)
        assertTrue(AccountingEngine.calculateBalanceSheet(st).gstLiabilityPayable > 0L)

        // Manual remittance clears GST liability & boosts CIBIL
        val beforeCibil = st.cibilScore
        val remitted = FinanceManager.remitGstLiabilityManually(st)
        assertTrue(remitted.changed)
        assertEquals(0L, remitted.nextState.gstLiabilityPayable)
        assertEquals(beforeCibil + 3, remitted.nextState.cibilScore)

        // Accrue again and verify automatic Day-20 remittance
        val preDay20 = remitted.nextState.copy(totalDays = 19L, gstLiabilityPayable = 12_000L)
        val day20 = BusinessEngine.advanceDays(preDay20.copy(activeEvent = null), 1)
        assertEquals(20L, day20.totalDays)
        assertEquals(0L, day20.gstLiabilityPayable)
        assertTrue(day20.cashTransactions.any { it.category == "GST REMITTANCE" })
    }

    @Test
    fun fourScopeWealthSeparation_excludesPersonalAndFamilyOfficeFromCompanyEquity() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Clean Scope Co", 400_000L, 100_000L, "agency_growth")
        val bsBase = AccountingEngine.calculateBalanceSheet(base)

        val withPersonal = base.copy(
            founder = base.founder.copy(personalAssetsValue = 2_000_000L),
            familyOfficeAssets = listOf(FamilyOfficeAsset("fo1", "Bond Ladder", "CORE", 500_000L, 550_000L, 0.0002))
        )
        val bsWith = AccountingEngine.calculateBalanceSheet(withPersonal)

        // Standalone Company Net Worth & Assets MUST NOT be inflated by Personal or Family Office wealth!
        assertEquals(bsBase.ownerNetEquity, bsWith.ownerNetEquity)
        assertEquals(bsBase.totalAssets, bsWith.totalAssets)
        assertEquals(2_000_000L, bsWith.founderPersonalNetWorth)
        assertEquals(550_000L, bsWith.familyOfficeNetWorth)
        assertEquals(bsBase.ownerNetEquity + 2_550_000L, bsWith.consolidatedGroupNetWorth)
    }

    @Test
    fun obligationScheduler_tracksAllUpcomingCashEventsInChronologicalOrder() {
        val st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Sched Co", 500_000L, 300_000L, "d2c_commerce")
            .copy(
                totalDays = 15L,
                udhaarReceivable = 50_000L,
                gstLiabilityPayable = 8_000L,
                plannedCapexReserve = 90_000L,
                fixedDeposits = listOf(FixedDepositAccount("fd1", "FD", 100_000L, 0.075, 10L, 25L)),
                activeSupplierCredits = listOf(ActiveSupplierCredit("sc1", "Vendor", 20_000L, 7, 14, 4, 8))
            )
        val obligations = ObligationScheduler.buildUpcomingObligations(st, 90)
        assertTrue(obligations.isNotEmpty())
        val cats = obligations.map { it.category }.toSet()
        assertTrue("GST SETTLEMENT" in cats)
        assertTrue("INCOME TAX" in cats)
        assertTrue("LOAN PRINCIPAL" in cats)
        assertTrue("LOAN INTEREST" in cats)
        assertTrue("INVENTORY" in cats)
        assertTrue("PLANNED CAPEX" in cats)
        assertTrue("FD MATURITY" in cats)
        assertTrue("SUPPLIER CREDIT" in cats)
        // Chronologically sorted
        for (i in 1 until obligations.size) {
            assertTrue(obligations[i].dueDay >= obligations[i - 1].dueDay)
        }
    }

    @Test
    fun distinctIndustryModels_allEightSectorsProduceSectorSpecificEconomics() {
        val notes = mutableSetOf<String>()
        for (tpl in GameCatalog.businesses) {
            val st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Sector Co", tpl.setupCost + 2_000_000L, 0L, tpl.id)
            val biz = st.ownedBusinesses.first()
            val econ = IndustryOperationsEngine.computeIndustryWeeklyEconomics(biz, st, 250_000L)
            assertTrue(econ.breakdownNote.isNotBlank())
            notes.add(econ.breakdownNote.substringBefore(":"))
            val pnl = BusinessEngine.calculateBusinessWeek(st, biz, false)
            assertEquals(econ.breakdownNote, pnl.sectorBreakdownNote)
        }
        assertEquals(GameCatalog.businesses.size, notes.size)
    }

    @Test
    fun realShareholderGovernance_tracksCapTableConflictsAbstentionsAndSpecialThresholds() {
        val base = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Gov Corp", 3_000_000L, 0L, "d2c_commerce")
            .copy(
                corporateOffice = CorporateOfficeState(officeLevel = 3),
                licenses = listOf("udyam", "shop_act", "fssai", "gst_reg", "iso_noc")
            )
        // Launch IPO -> real Cap Table now has Promoter + Institutional + Retail Public
        val ipoState = FinanceManager.launchIpo(base, isMainboard = false).nextState
        assertEquals(3, ipoState.shareholders.size)
        assertEquals(4, ipoState.boardMembers.size)

        // Submit ESOP Pool (TALENT & GOVERNANCE -> Executive Director recuses for conflict of interest!)
        val voteRes = CorporateManager.submitBoardProposal(ipoState, "bp_esop_pool")
        assertTrue(voteRes.changed)
        val record = voteRes.nextState.boardVoteHistory.first()
        assertTrue(record.passed)
        assertTrue(record.recusedDirectors.isNotEmpty())
        assertTrue(record.abstainedPct >= 0)
        assertEquals(51, record.requiredThresholdPct)
        assertTrue(voteRes.nextState.shareholders.any { it.type == ShareholderType.ESOP_TRUST })
    }

    @Test
    fun specialResolution_requires75PercentAndCanFailWhenPromoterDilutedAndTrustLow() {
        val diluted = GameState(
            companyName = "Diluted Ltd",
            cash = 200_000L,
            cibilScore = 540,
            licenses = emptyList(),
            corporateOffice = CorporateOfficeState(officeLevel = 3),
            founder = FounderProfile(reputation = 30),
            shareholders = listOf(
                ShareholderRecord("sh_prom", "Founder", ShareholderType.PROMOTER, 52_000L, 1.0, 2, 100),
                ShareholderRecord("sh_inst", "Institutions", ShareholderType.INSTITUTIONAL, 48_000L, 1.0, 2, 40)
            )
        )
        // Special Resolution (bp_esg_mandate) requires >= 75% FOR; with 52% promoter and skeptical institutions, it fails!
        val res = CorporateManager.submitBoardProposal(diluted, "bp_esg_mandate")
        assertTrue(res.changed)
        val record = res.nextState.boardVoteHistory.first()
        assertEquals(75, record.requiredThresholdPct)
        assertFalse(record.passed)
        assertTrue(record.votesForPct < 75)
    }

    @Test
    fun supplyChain_buildFactoryAndUpgradeAutomationCutsUnitCostAndAddsAssetValue() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "MakeInIndia Co", 900_000L, 0L, "d2c_commerce")
        val beforePnl = BusinessEngine.calculateBusinessWeek(base, base.ownedBusinesses.first(), false)

        val built = SupplyChainEngine.buildFactoryInState(base, "st_karnataka", "d2c_commerce")
        assertTrue(built.changed)
        assertEquals(1, built.nextState.ownedFactories.size)
        assertTrue(AccountingEngine.calculateBalanceSheet(built.nextState).factoriesAndSupplyValue > 0L)

        val facId = built.nextState.ownedFactories.first().id
        val upgraded = SupplyChainEngine.upgradeFactoryAutomation(built.nextState, facId)
        assertTrue(upgraded.changed)
        assertEquals(2, upgraded.nextState.ownedFactories.first().level)

        val afterPnl = BusinessEngine.calculateBusinessWeek(upgraded.nextState, upgraded.nextState.ownedBusinesses.first(), false)
        assertTrue(afterPnl.unitCost < beforePnl.unitCost)
        assertTrue(afterPnl.maxCapacity > beforePnl.maxCapacity)
    }

    @Test
    fun procurementContract_discountsCogsAndActivatesCommodityPriceHedge() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Supply Co", 3_000_000L, 0L, "ev_manufacturing")
        assertFalse(SupplyChainEngine.hasCommodityPriceHedge(base))

        val signed = SupplyChainEngine.signProcurementContract(base, "proc_fixed_hedge")
        assertTrue(signed.changed)
        assertTrue(SupplyChainEngine.hasCommodityPriceHedge(signed.nextState))
        assertTrue(SupplyChainEngine.getTotalFactoryCostDiscountMultiplier(signed.nextState, "ev_manufacturing") < 0.92)

        // Price hedge reduces impact of crude oil / commodity spike
        val oilShock = EconomyEngine.applyEconomicShock(MacroEconomyState(), GameCatalog.economicShocks.first { it.id == "shk_oil_crisis" }, 30L)
        val unhedgedCost = EconomyEngine.getSectorFuelAndMacroCostMultiplier("ev_manufacturing", oilShock, hasPriceHedge = false)
        val hedgedCost = EconomyEngine.getSectorFuelAndMacroCostMultiplier("ev_manufacturing", oilShock, hasPriceHedge = true)
        assertTrue(hedgedCost < unhedgedCost)
    }

    @Test
    fun indiaBusinessMap_expandStateAndBuildRegionalFactory() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Bharat Grid", 1_000_000L, 0L, "d2c_commerce")
        // Cannot build factory in locked state first
        val blocked = SupplyChainEngine.buildFactoryInState(base, "st_tamil_nadu", "d2c_commerce")
        assertFalse(blocked.changed)

        // Expand into Tamil Nadu
        val expanded = SupplyChainEngine.unlockIndianState(base, "st_tamil_nadu")
        assertTrue(expanded.changed)
        assertTrue("st_tamil_nadu" in expanded.nextState.unlockedStateIds)
        assertTrue(SupplyChainEngine.getStateDemandBonusMultiplier(expanded.nextState) > SupplyChainEngine.getStateDemandBonusMultiplier(base))

        // Now factory construction in Tamil Nadu succeeds
        val factory = SupplyChainEngine.buildFactoryInState(expanded.nextState, "st_tamil_nadu", "d2c_commerce")
        assertTrue(factory.changed)
        assertEquals("Tamil Nadu", factory.nextState.ownedFactories.first().stateName)
    }

    @Test
    fun multiYearEconomicCycles_transitionThroughAllFiveMacroPhases() {
        var phase = EconomicCyclePhase.EXPANSION
        val visited = mutableSetOf(phase)
        repeat(5) {
            phase = EconomyEngine.nextEconomicCyclePhase(phase)
            visited.add(phase)
        }
        assertEquals(5, visited.size)

        // Multi-month stepping advances cycleDaysRemaining and transitions phases
        var macro = MacroEconomyState(economicCyclePhase = EconomicCyclePhase.EXPANSION, cycleDaysRemaining = 30)
        macro = EconomyEngine.stepMonthlyMacroCycle(macro, 30L, Random(7))
        assertEquals(EconomicCyclePhase.PEAK_BOOM, macro.economicCyclePhase)
        assertTrue(macro.housingPriceIndex in 0.85..1.45)
        assertTrue(macro.exportDemandIndex in 0.82..1.35)
    }

    @Test
    fun secondaryIssuanceAndBuyback_updateRealShareholderCapTableCounts() {
        val base = BusinessEngine.createNewGame("Dhanush", "Mumbai", "CapTable Ltd", 3_000_000L, 0L, "d2c_commerce")
            .copy(licenses = listOf("udyam", "shop_act", "fssai", "gst_reg"))
        val listed = FinanceManager.launchIpo(base, isMainboard = false).nextState
        val beforeTotal = listed.shareholders.sumOf { it.sharesOwned }

        val issued = CorporateManager.applySecondaryIssuanceToCapTable(listed, 10_000L)
        assertEquals(beforeTotal + 10_000L, issued.shareholders.sumOf { it.sharesOwned })

        val boughtBack = CorporateManager.applyBuybackToCapTable(issued, 5_000L)
        assertEquals(beforeTotal + 5_000L, boughtBack.shareholders.sumOf { it.sharesOwned })
    }

    @Test
    fun eightIndianStates_existWithValidMapCoordinatesAndEconomics() {
        assertEquals(8, GameCatalog.indianStates.size)
        for (st in GameCatalog.indianStates) {
            assertTrue(st.mapX in 0.1f..0.9f)
            assertTrue(st.mapY in 0.1f..0.95f)
            assertTrue(st.workforceScore in 60..100)
        }
    }

    @Test
    fun ipoEligibility_usesStandaloneCompanyNetWorthNotPersonalWealth() {
        // Low corporate cash/equity, huge personal wealth -> MUST NOT qualify for ₹15L SME IPO!
        val personalRichCorpSmall = BusinessEngine.createNewGame("Dhanush", "Udupi", "Small Co", 50_000L, 0L, "agency_growth")
            .copy(
                licenses = listOf("udyam", "shop_act", "fssai", "gst_reg"),
                founder = FounderProfile(personalAssetsValue = 5_000_000L)
            )
        val res = FinanceManager.launchIpo(personalRichCorpSmall, isMainboard = false)
        assertFalse(res.changed)
        assertFalse(res.nextState.ipoState.isListed)
    }
}
