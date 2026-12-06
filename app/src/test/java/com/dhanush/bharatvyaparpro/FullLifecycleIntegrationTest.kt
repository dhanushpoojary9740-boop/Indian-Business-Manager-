package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class FullLifecycleIntegrationTest {

    @Test
    fun businessPurchaseAndSale_updatesPortfolioAndPreventsSellingLastCompany() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Venture Co", 200_000L, 0L, "agency_growth")
        // Cannot sell last remaining business
        val blocked = VentureManager.sellBusiness(base, "agency_growth")
        assertFalse(blocked.changed)

        // Launch second business
        val launched = VentureManager.launchNewBusiness(base, "d2c_commerce")
        assertTrue(launched.changed)
        assertEquals(2, launched.nextState.ownedBusinesses.size)

        // Sell second business
        val sold = VentureManager.sellBusiness(launched.nextState, "d2c_commerce")
        assertTrue(sold.changed)
        assertEquals(1, sold.nextState.ownedBusinesses.size)
        assertTrue(sold.nextState.cash > launched.nextState.cash)
    }

    @Test
    fun employeeRecruitmentAndPayroll_increasesCapacityAndWageExpense() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Staff Co", 100_000L, 0L, "agency_growth")
        val staffed = base.copy(staffCounts = mapOf("helper" to 2, "sales_exec" to 1))
        val p1 = BusinessEngine.calculateBusinessWeek(base, base.ownedBusinesses.first(), false)
        val p2 = BusinessEngine.calculateBusinessWeek(staffed, staffed.ownedBusinesses.first(), false)
        assertTrue(p2.allocatedWages > p1.allocatedWages)
        assertTrue(p2.maxCapacity > p1.maxCapacity)
    }

    @Test
    fun scheduledLoanRepayment_amortizesDebtPrincipalOnDay30() {
        var st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Debt Co", 500_000L, 200_000L, "agency_growth")
            .copy(totalDays = 29L)
        st = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1) // Hits Day 30
        assertEquals(30L, st.totalDays)
        assertTrue(st.totalDebt < 200_000L)
    }

    @Test
    fun gstAndIncomeTax_applyInputTaxCreditWhenGstRegistered() {
        val noGst = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Tax Co", 300_000L, 0L, "d2c_commerce")
            .copy(licenses = listOf("udyam"))
        val withGst = noGst.copy(licenses = listOf("udyam", "gst_reg"))
        val p1 = BusinessEngine.calculateBusinessWeek(noGst, noGst.ownedBusinesses.first(), false)
        val p2 = BusinessEngine.calculateBusinessWeek(withGst, withGst.ownedBusinesses.first(), false)
        assertEquals(0L, p1.inputTaxCredit)
        assertTrue(p2.inputTaxCredit > 0L)
        assertTrue(p2.netGstPayable < p1.netGstPayable)
    }

    @Test
    fun treasuryDividends_creditCashOnWeekBoundary() {
        val st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Div Co", 500_000L, 0L, "agency_growth")
            .copy(
                totalDays = 6L,
                treasuryHoldings = listOf(TreasuryHolding("NTPC", 500, 385.0))
            )
        val after = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1) // Hits Day 7
        assertTrue(after.cashTransactions.any { it.category == "STOCK DIVIDEND" })
    }

    @Test
    fun ipoListing_dilutesPromoterStakeAndCreditsShareCapital() {
        val st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Public Co", 3_000_000L, 0L, "d2c_commerce")
            .copy(licenses = listOf("udyam", "shop_act", "fssai", "gst_reg"))
        val startCap = st.shareCapitalPaidIn
        val res = FinanceManager.launchIpo(st, isMainboard = false)
        assertTrue(res.changed)
        assertEquals(80.0, res.nextState.ipoState.promoterOwnershipPct, 0.01)
        assertEquals(125_000L, res.nextState.ipoState.totalShares)
        assertTrue(res.nextState.shareCapitalPaidIn > startCap)
    }

    @Test
    fun franchiseRevenue_creditsDailyRoyalties() {
        val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Fran Co", 200_000L, 0L, "agency_growth")
            .copy(activeFranchiseIds = listOf("fr_agency_partner"))
        val after = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        assertTrue(after.cashTransactions.any { it.category == "FRANCHISE ROYALTY" })
    }

    @Test
    fun contractExpiry_paysDailyAndCompletionBonusThenRemovesContract() {
        val st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Cnt Co", 100_000L, 0L, "agency_growth")
            .copy(
                activeContracts = listOf(
                    ActiveContract("c1", "Accel", "Retainer", "agency_growth", 2, 14, 2_000L, 15_000L, 5)
                )
            )
        val d1 = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        assertEquals(1, d1.activeContracts.size)
        val d2 = BusinessEngine.advanceDays(d1.copy(activeEvent = null), 1)
        assertTrue(d2.activeContracts.isEmpty())
        assertTrue(d2.cashTransactions.any { it.category == "CONTRACT BONUS" })
    }

    @Test
    fun inventoryShortage_drasticallyReducesSalesFulfillment() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Stock Co", 100_000L, 0L, "d2c_commerce")
        val fullBiz = base.ownedBusinesses.first()
        val emptyProds = fullBiz.products.map { it.copy(stockUnits = 0) }
        val emptyBiz = fullBiz.copy(products = emptyProds)
        val pFull = BusinessEngine.calculateBusinessWeek(base, fullBiz, false)
        val pEmpty = BusinessEngine.calculateBusinessWeek(base, emptyBiz, false)
        assertTrue(pEmpty.grossSales < pFull.grossSales * 0.5)
    }

    @Test
    fun insolvencyAndRecovery_detectsBankruptcyRiskAndRecoversAfterCapitalInjection() {
        val bankrupt = GameState(cash = -80_000L, totalDebt = 600_000L, inventoryValue = 0L)
        assertTrue(AccountingEngine.evaluateFinancialRisk(bankrupt).isInsolvencyRisk)

        val rescued = bankrupt.copy(cash = 900_000L, totalDebt = 100_000L)
        assertFalse(AccountingEngine.evaluateFinancialRisk(rescued).isInsolvencyRisk)
    }

    @Test
    fun internationalTrade_dispatchesAndSettlesOnMaturityDay() {
        val st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Global Trade", 500_000L, 0L, "agency_growth")
        val dispatched = TreasuryManager.launchTradeContract(st, "tr_imp_lithium")
        assertTrue(dispatched.changed)
        assertEquals(1, dispatched.nextState.activeTradeContracts.size)

        var cur = dispatched.nextState
        for (i in 1..10) {
            cur = BusinessEngine.advanceDays(cur.copy(activeEvent = null), 1)
        }
        assertTrue(cur.activeTradeContracts.isEmpty())
        assertTrue(cur.cashTransactions.any { it.title.startsWith("Settled IMPORT") })
    }

    @Test
    fun ventureCapital_investGrowAndExitStartupStake() {
        val st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "VC Holdings", 500_000L, 0L, "agency_growth")
        val inv = TreasuryManager.investInVcStartup(st, "vc_upi_agri")
        assertTrue(inv.changed)
        assertEquals(75_000L, AccountingEngine.getVcPortfolioTotalValue(inv.nextState))

        var cur = inv.nextState
        for (i in 1..14) {
            cur = BusinessEngine.advanceDays(cur.copy(activeEvent = null), 1)
        }
        val exited = TreasuryManager.exitVcStartup(cur, "vc_upi_agri")
        assertTrue(exited.changed)
        assertEquals(0L, AccountingEngine.getVcPortfolioTotalValue(exited.nextState))
    }

    @Test
    fun govtTender_awardsPayoutAndBoostsCibilAndReputation() {
        val st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Infra Co", 400_000L, 0L, "agency_growth")
            .copy(licenses = listOf("udyam", "shop_act", "fssai"))
        val res = TreasuryManager.bidGovtTender(st, "ten_smart_city")
        assertTrue(res.changed)
        assertTrue("ten_smart_city" in res.nextState.completedTenderIds)
        assertTrue(res.nextState.cash > st.cash)
        assertTrue(res.nextState.cibilScore > st.cibilScore)
    }

    @Test
    fun longOfflineProgression_60DaySyncAdvancesAndPreservesAccountingInvariants() {
        val startEpoch = 5_000_000_000L
        val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Offline Co", 300_000L, 0L, "d2c_commerce")
            .copy(lastTickEpochMillis = startEpoch, dayProgressMillis = 0L)
        val sixtyDaysMs = 60L * BusinessEngine.REAL_MILLIS_PER_GAME_DAY
        val synced = BusinessEngine.syncRealTime(st, startEpoch + sixtyDaysMs, isResume = true)
        assertTrue(synced.totalDays > st.totalDays)
        val bs = AccountingEngine.calculateBalanceSheet(synced)
        assertEquals(bs.totalAssets - bs.totalLiabilities, bs.ownerNetEquity)
        assertEquals(bs.ownerNetEquity, bs.shareCapital + bs.retainedEarnings + bs.otherEquityReserves)
    }

    @Test
    fun operationalFailure_lowConditionAndComplaintsCompressMargins() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Fail Co", 100_000L, 0L, "ev_manufacturing")
        val healthy = base.ownedBusinesses.first().copy(shopCondition = 100, openComplaints = 0)
        val failing = healthy.copy(
            shopCondition = 30,
            openComplaints = 8,
            industryOps = IndustryOpsState(defectOrReturnPct = 12.0, uptimeOrSlaPct = 87.0)
        )
        val pGood = BusinessEngine.calculateBusinessWeek(base, healthy, false)
        val pFail = BusinessEngine.calculateBusinessWeek(base, failing, false)
        assertTrue(pFail.netProfit < pGood.netProfit)
    }

    @Test
    fun retainedEarnings_accumulatesOverMultiWeekSimulation() {
        var st = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Compound Co", 400_000L, 0L, "wealth_advisory")
        for (i in 1..14) {
            st = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        }
        assertNotEquals(0L, st.cumulativeRetainedEarnings)
        val bs = AccountingEngine.calculateBalanceSheet(st)
        assertEquals(st.cumulativeRetainedEarnings, bs.retainedEarnings)
    }
}
