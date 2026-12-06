package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class V31AuditFixesTest {

    @Test
    fun bug1Fix_autoRestockDoesNotDoubleChargeCashAfterTakingLargeLoan() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "DG Groups", 80_000L, 0L, "logistics_tech")
        // Deplete SKU shelf stock below 40% to force autoRestock on the next day, while keeping Net Worth eligible for a ₹2.50L loan
        val depletedBiz = base.ownedBusinesses.first().let { b ->
            b.copy(
                level = 4,
                autoRestock = true,
                products = b.products.map { it.copy(stockUnits = 5) }
            )
        }
        val preLoan = base.copy(
            ownedBusinesses = listOf(depletedBiz),
            cash = 30_000L,
            lastEventDay = 100L,
            totalDays = 100L
        )
        // Take ₹2.50 Lakh loan (reproduces exact user scenario!)
        val loanRes = FinanceManager.originateLoan(preLoan, 250_000L, "HDFC Corporate Term Loan", 12)
        assertTrue("Loan origination should succeed", loanRes.changed)
        val loaned = loanRes.nextState
        val cashAfterLoan = loaned.cash
        assertEquals(280_000L, cashAfterLoan)

        // Advance 10 days cleanly — cash must NOT crash by ~₹2L from silent autoRestock double-charging!
        var cur = loaned
        repeat(10) {
            cur = BusinessEngine.advanceDays(cur.copy(activeEvent = null), 1)
        }
        assertTrue("Expected SKUs to auto-replenish", cur.ownedBusinesses.first().products.all { it.stockUnits > 5 })
        assertTrue(
            "Cash after 10 days (${cur.cash}) should stay healthy without silent ₹2L autoRestock drain from $cashAfterLoan",
            cur.cash > cashAfterLoan - 50_000L
        )
    }

    @Test
    fun bug2Fix_dailyCogsSplitAvoids118PercentOvercharge() {
        val st = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Clean COGS Co", 400_000L, 0L, "d2c_commerce")
            .copy(supplierPayable = 0L, lastEventDay = 10L, totalDays = 10L)
        val after = BusinessEngine.advanceDays(st.copy(activeEvent = null), 1)
        val cogsTxn = after.cashTransactions.firstOrNull { it.category == "STOCK / COGS" }
        assertNotNull(cogsTxn)
        val cashCogsPaid = -cogsTxn!!.amountDelta
        val newVendorCredit = after.supplierPayable
        val pnl = after.ownedBusinesses.first().lastPnL!!
        val expectedDailyTotalCogs = ((pnl.cogs + pnl.spoilage) / 7.0).toLong()
        // Cash COGS (82%) + New Supplier Payable (18%) == 100% of daily total COGS (not 118%!)
        val combined = cashCogsPaid + newVendorCredit
        assertTrue(
            "Combined cash COGS ($cashCogsPaid) + vendor credit ($newVendorCredit) = $combined should match daily total COGS ($expectedDailyTotalCogs)",
            kotlin.math.abs(combined - expectedDailyTotalCogs) <= 5L
        )
    }

    @Test
    fun bug3Fix_dailyInterestAutoRepairAndFactoryRestockAreLoggedInCashTransactions() {
        val seed = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Transparent Co", 500_000L, 150_000L, "d2c_commerce")
        val base = seed.copy(
            totalDays = 10L,
            lastEventDay = 10L,
            corporateOffice = CorporateOfficeState(officeLevel = 1, autoRepairShops = true),
            ownedBusinesses = listOf(seed.ownedBusinesses.first().copy(shopCondition = 60)),
            ownedFactories = listOf(
                OwnedFactory("fac_1", "Karnataka Plant #1", "st_karnataka", "Karnataka", "d2c_commerce", rawMaterialUnits = 100, maxRawMaterialUnits = 600)
            )
        )
        val after = BusinessEngine.advanceDays(base.copy(activeEvent = null), 1)
        val cats = after.cashTransactions.map { it.category }.toSet()
        assertTrue("Expected LOAN INTEREST log", "LOAN INTEREST" in cats)
        assertTrue("Expected AUTO REPAIR log", "AUTO REPAIR" in cats)
        assertTrue("Expected FACTORY RESTOCK log", "FACTORY RESTOCK" in cats)
        assertTrue("Expected renamed SHOP OPEX & TAX log", "SHOP OPEX & TAX" in cats)
    }

    @Test
    fun bug4Fix_pnlAllocatedInterestUsesLockedAndRefinancedLoanRate() {
        val highRate = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Refi Co", 500_000L, 1_000_000L, "agency_growth")
            .copy(loanInterestRate = 0.145, cibilScore = 825, hiredExecutiveIds = listOf("exec_cfo"))
        val pnlBefore = BusinessEngine.calculateBusinessWeek(highRate, highRate.ownedBusinesses.first(), applyVariance = false)

        val refi = FinanceManager.refinanceLoans(highRate)
        assertTrue(refi.changed)
        val pnlAfter = BusinessEngine.calculateBusinessWeek(refi.nextState, refi.nextState.ownedBusinesses.first(), applyVariance = false)

        assertTrue(
            "P&L weekly interest before refinance (${pnlBefore.allocatedInterest}) must be strictly higher than after (${pnlAfter.allocatedInterest})",
            pnlBefore.allocatedInterest > pnlAfter.allocatedInterest
        )
    }

    @Test
    fun bug5Fix_createNewGameWithStarterDebtCreatesActiveLoanScheduleAndInvariantRepairsEmptyLoans() {
        val started = BusinessEngine.createNewGame("Dhanush", "Udupi", "Leveraged Co", 250_000L, 150_000L, "agency_growth")
        assertEquals(150_000L, started.totalDebt)
        assertEquals(1, started.activeLoans.size)
        assertEquals(150_000L, started.activeLoans.first().outstandingPrincipal)

        // Even a v11 save with empty activeLoans gets self-healed by migrateToLatest()
        val brokenV11 = started.copy(saveVersion = 11, activeLoans = emptyList())
        val healed = SaveMigrationEngine.migrateToLatest(brokenV11)
        assertEquals(1, healed.activeLoans.size)
        assertEquals(150_000L, healed.activeLoans.first().outstandingPrincipal)
    }

    @Test
    fun bug6Fix_openNewBranchScalesSkuMaxStockProportionally() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Scale Co", 500_000L, 0L, "agency_growth")
        val beforeMax = base.ownedBusinesses.first().products.sumOf { it.maxStock }

        val branched = VentureManager.openNewBranch(base)
        assertTrue(branched.changed)
        val afterBiz = branched.nextState.ownedBusinesses.first()
        assertEquals(2, afterBiz.branches)
        assertEquals(beforeMax * 2, afterBiz.products.sumOf { it.maxStock })
    }

    @Test
    fun bug7Fix_manualRestockCreditsInventoryValuePreservingNetWorth() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "StockSwap Co", 200_000L, 0L, "d2c_commerce")
        val depleted = base.copy(
            ownedBusinesses = listOf(
                base.ownedBusinesses.first().let { b ->
                    b.copy(products = b.products.map { it.copy(stockUnits = 20) })
                }
            )
        )
        val nwBefore = BusinessEngine.getNetWorth(depleted)
        val invBefore = depleted.inventoryValue
        val skuId = depleted.ownedBusinesses.first().products.first().skuId

        val res = OperationsManager.restockProduct(depleted, skuId)
        assertTrue(res.changed)
        assertTrue(res.nextState.inventoryValue > invBefore)
        assertEquals(nwBefore, BusinessEngine.getNetWorth(res.nextState))
    }

    @Test
    fun bug8Fix_activatingInsuranceChargesUpfrontMonthlyPremium() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Insured Co", 50_000L, 0L, "agency_growth")
        val res = FinanceManager.toggleInsurancePolicy(base, "ins_stock_fire")
        assertTrue(res.changed)
        assertTrue("ins_stock_fire" in res.nextState.activeInsuranceIds)
        assertEquals(base.cash - 1_800L, res.nextState.cash)
        assertTrue(res.nextState.cashTransactions.any { it.category == "INSURANCE" && it.amountDelta == -1_800L })

        // Insufficient cash blocks free activation
        val broke = base.copy(cash = 500L)
        val blocked = FinanceManager.toggleInsurancePolicy(broke, "ins_stock_fire")
        assertFalse(blocked.changed)
        assertFalse("ins_stock_fire" in blocked.nextState.activeInsuranceIds)
    }
}
