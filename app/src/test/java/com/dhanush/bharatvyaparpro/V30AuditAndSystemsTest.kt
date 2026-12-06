package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class V30AuditAndSystemsTest {

    @Test
    fun bug1Fix_logisticsUtilizationScalesRevenueSmoothlyWithFloatingPoint() {
        val base = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Fleet Co", 500_000L, 0L, "logistics_tech")
        val biz = base.ownedBusinesses.first()
        val ops60 = biz.copy(industryOps = IndustryOpsState(utilizationPct = 60, activeContractsOrNodes = 14))
        val ops75 = biz.copy(industryOps = IndustryOpsState(utilizationPct = 75, activeContractsOrNodes = 14))
        val ops100 = biz.copy(industryOps = IndustryOpsState(utilizationPct = 100, activeContractsOrNodes = 14))

        val e60 = IndustryOperationsEngine.computeIndustryWeeklyEconomics(ops60, base, 100_000L)
        val e75 = IndustryOperationsEngine.computeIndustryWeeklyEconomics(ops75, base, 100_000L)
        val e100 = IndustryOperationsEngine.computeIndustryWeeklyEconomics(ops100, base, 100_000L)

        assertTrue(e75.sectorRevenueAddon > e60.sectorRevenueAddon)
        assertTrue(e100.sectorRevenueAddon > e75.sectorRevenueAddon)
    }

    @Test
    fun bug2Fix_digitalAgencyBillableHoursDirectlyIncreaseSectorRevenue() {
        val base = BusinessEngine.createNewGame("Dhanush", "Bengaluru", "Agency Co", 200_000L, 0L, "agency_growth")
            .copy(staffCounts = mapOf("helper" to 3))
        val bizLow = base.ownedBusinesses.first().copy(industryOps = IndustryOpsState(utilizationPct = 50, activeContractsOrNodes = 5))
        val bizHigh = base.ownedBusinesses.first().copy(industryOps = IndustryOpsState(utilizationPct = 95, activeContractsOrNodes = 5))

        val eLow = IndustryOperationsEngine.computeIndustryWeeklyEconomics(bizLow, base, 100_000L)
        val eHigh = IndustryOperationsEngine.computeIndustryWeeklyEconomics(bizHigh, base, 100_000L)

        assertTrue(eHigh.sectorRevenueAddon > eLow.sectorRevenueAddon)
    }

    @Test
    fun bug3Fix_unknownBusinessIdFallsBackSafelyInsteadOfCloudAiDatacenter() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Legacy Co", 200_000L, 0L, "agency_growth")
        val unknownBiz = OwnedBusiness(id = "unknown_legacy_id")
        val econ = IndustryOperationsEngine.computeIndustryWeeklyEconomics(unknownBiz, base, 50_000L)
        assertEquals(0L, econ.sectorRevenueAddon)
        assertEquals(0L, econ.sectorDirectCostAddon)
        assertTrue(econ.breakdownNote.startsWith("Standard Operations"))
    }

    @Test
    fun individualLoanSchedules_originateRepayAndRefinanceCleanly() {
        val base = BusinessEngine.createNewGame("Dhanush", "Mumbai", "Debt Desk Co", 500_000L, 0L, "d2c_commerce")
            .copy(cibilScore = 760)
        val l1 = FinanceManager.originateLoan(base, 100_000L, "SBI MSME Mudra Loan", 12)
        assertTrue(l1.changed)
        assertEquals(1, l1.nextState.activeLoans.size)
        assertEquals(100_000L, l1.nextState.totalDebt)
        assertTrue(l1.nextState.activeLoans.first().emiAmount > 0L)

        val l2 = FinanceManager.originateLoan(l1.nextState, 150_000L, "HDFC Corporate Term Loan", 12)
        assertTrue(l2.changed)
        assertEquals(2, l2.nextState.activeLoans.size)
        assertEquals(250_000L, l2.nextState.totalDebt)

        val repaid = FinanceManager.repayLoans(l2.nextState, 120_000L)
        assertTrue(repaid.changed)
        assertEquals(1, repaid.nextState.activeLoans.size)
        assertEquals(130_000L, repaid.nextState.totalDebt)
        assertEquals(130_000L, repaid.nextState.activeLoans.sumOf { it.outstandingPrincipal })
    }

    @Test
    fun insuranceClaim_appliesDeductibleAndPaysOutNetCoverage() {
        val base = BusinessEngine.createNewGame("Dhanush", "Udupi", "Shield Co", 200_000L, 0L, "agency_growth")
            .copy(activeInsuranceIds = listOf("ins_stock_fire"))
        val res = FinanceManager.fileInsuranceClaim(base, "ins_stock_fire", "Server Outage", 25_000L)
        assertTrue(res.changed)
        assertEquals(1, res.nextState.insuranceClaims.size)
        val claim = res.nextState.insuranceClaims.first()
        assertEquals(3_500L, claim.deductible) // 10% of ₹35,000 max coverage
        assertEquals(21_500L, claim.approvedPayout)
        assertEquals(base.cash + 21_500L, res.nextState.cash)
    }

    @Test
    fun saveMigration_v10WithLegacyDebtAutoCreatesLoanRecordInV11() {
        val v10 = BusinessEngine.createNewGame("Dhanush", "Udupi", "V10 Corp", 200_000L, 120_000L, "agency_growth")
            .copy(saveVersion = 10, activeLoans = emptyList())
        val v11 = SaveMigrationEngine.migrateToLatest(v10)
        assertEquals(11, v11.saveVersion)
        assertEquals(1, v11.activeLoans.size)
        assertEquals(120_000L, v11.activeLoans.first().outstandingPrincipal)
    }
}
