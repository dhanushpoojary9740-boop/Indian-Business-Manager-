package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class V34TwentySixBusinessesTest {

    @Test
    fun twentySixBusinesses_allHaveSkusContractsSectorEnginesAndNoLegacyCollisions() {
        assertEquals(26, GameCatalog.businesses.size)
        val moduleTitles = mutableSetOf<String>()
        val sectorPrefixes = mutableSetOf<String>()
        for (tpl in GameCatalog.businesses) {
            assertFalse("${tpl.id} must not collide with legacyBusinessIdMap", tpl.id in SaveMigrationEngine.legacyBusinessIdMap)
            assertEquals("Expected 3 SKUs for ${tpl.id}", 3, GameCatalog.businessProductSkus[tpl.id]?.size ?: 0)
            assertTrue("Expected B2B contract for ${tpl.id}", GameCatalog.contracts.any { it.requiredBizId == tpl.id })

            val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Bharat Mega Group", tpl.setupCost + 2_000_000L, 0L, tpl.id)
            val biz = st.ownedBusinesses.first()
            val view = IndustryOperationsEngine.getTelemetryView(biz, st)
            moduleTitles.add(view.moduleTitle)
            val econ = IndustryOperationsEngine.computeIndustryWeeklyEconomics(biz, st, 200_000L)
            sectorPrefixes.add(econ.breakdownNote.substringBefore(":"))

            val pnl = BusinessEngine.calculateBusinessWeek(st, biz, applyVariance = false)
            assertTrue("${tpl.name} should be profitable on Day 1 (PAT=${pnl.netProfit})", pnl.netProfit > 0L)
            assertTrue("${tpl.name} GM (${pnl.grossMarginPct}%) should be realistic", pnl.grossMarginPct in 12.0..85.0)
        }
        assertEquals(26, moduleTitles.size)
        assertEquals(26, sectorPrefixes.size)
    }

    @Test
    fun gst2Point0Rates2026_verifiedForTechItCarsBikesGoldAndReconstruction() {
        assertEquals(0.18, BusinessEngine.getTemplate("it_software_services").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("saas_tech_startup").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("electronics_semicon").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("bike_manufacturing").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("car_manufacturing").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("building_reconstruction").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("infra_construction").gstRate, 0.0001)
        assertEquals(0.03, BusinessEngine.getTemplate("gold_jewellery").gstRate, 0.0001)
    }

    @Test
    fun housingAndTechShocks_boostReconstructionAndItCompaniesAppropriately() {
        val housingShock = GameCatalog.economicShocks.first { it.id == "shk_housing_boom" }
        val housingMacro = EconomyEngine.applyEconomicShock(MacroEconomyState(), housingShock, 30L)
        assertTrue(
            EconomyEngine.getIndustrySpecificMacroDemandFactor("building_reconstruction", housingMacro) >
                EconomyEngine.getIndustrySpecificMacroDemandFactor("agency_growth", housingMacro)
        )

        val techShock = GameCatalog.economicShocks.first { it.id == "shk_tech_disruption" }
        val techMacro = EconomyEngine.applyEconomicShock(MacroEconomyState(), techShock, 30L)
        assertTrue(
            EconomyEngine.getIndustrySpecificMacroDemandFactor("it_software_services", techMacro) >
                EconomyEngine.getIndustrySpecificMacroDemandFactor("supermarket_mart", techMacro)
        )
        assertTrue(
            EconomyEngine.getIndustrySpecificMacroDemandFactor("saas_tech_startup", techMacro) >
                EconomyEngine.getIndustrySpecificMacroDemandFactor("supermarket_mart", techMacro)
        )
    }
}
