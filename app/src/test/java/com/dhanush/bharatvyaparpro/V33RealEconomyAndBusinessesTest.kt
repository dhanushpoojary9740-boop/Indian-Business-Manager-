package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.*
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class V33RealEconomyAndBusinessesTest {

    @Test
    fun sixteenRealisticBusinesses_allHaveSkusContractsAndZeroLegacyIdCollisions() {
        assertEquals(16, GameCatalog.businesses.size)
        for (tpl in GameCatalog.businesses) {
            assertFalse(
                "Business ID ${tpl.id} must not collide with SaveMigrationEngine legacyBusinessIdMap!",
                tpl.id in SaveMigrationEngine.legacyBusinessIdMap
            )
            val skus = GameCatalog.businessProductSkus[tpl.id]
            assertNotNull("Missing SKUs for ${tpl.id}", skus)
            assertEquals("Expected 3 SKUs for ${tpl.id}", 3, skus!!.size)
            assertTrue(
                "Missing B2B contract for ${tpl.id}",
                GameCatalog.contracts.any { it.requiredBizId == tpl.id }
            )
        }
    }

    @Test
    fun realIndianGstSlabs_appliedAccuratelyAcrossSectors() {
        assertEquals(0.0, BusinessEngine.getTemplate("hospital_diagnostics").gstRate, 0.0001)
        assertEquals(0.05, BusinessEngine.getTemplate("chai_tiffin_cafe").gstRate, 0.0001)
        assertEquals(0.05, BusinessEngine.getTemplate("spice_cloud_kitchen").gstRate, 0.0001)
        assertEquals(0.05, BusinessEngine.getTemplate("fitness_gym").gstRate, 0.0001)
        assertEquals(0.05, BusinessEngine.getTemplate("ev_manufacturing").gstRate, 0.0001)
        assertEquals(0.12, BusinessEngine.getTemplate("pharmacy_store").gstRate, 0.0001)
        assertEquals(0.12, BusinessEngine.getTemplate("boutique_hotel").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("coaching_academy").gstRate, 0.0001)
        assertEquals(0.18, BusinessEngine.getTemplate("cloud_ai_datacenter").gstRate, 0.0001)
    }

    @Test
    fun allSixteenBusinesses_areProfitableAndRealisticAtLaunch() {
        for (tpl in GameCatalog.businesses) {
            val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Bharat Group", tpl.setupCost + 500_000L, 0L, tpl.id)
            val pnl = BusinessEngine.calculateBusinessWeek(st, st.ownedBusinesses.first(), applyVariance = false)
            assertTrue("${tpl.name} weekly sales should be positive", pnl.grossSales > 0L)
            assertTrue("${tpl.name} weekly net profit (${pnl.netProfit}) should be positive at default settings", pnl.netProfit > 0L)
            assertTrue("${tpl.name} should have realistic gross margin (${pnl.grossMarginPct}%) between 12% and 85%", pnl.grossMarginPct in 12.0..85.0)
        }
    }

    @Test
    fun healthcareAndPharmacy_areRecessionResistantComparedToLuxuryHotel() {
        val recShock = GameCatalog.economicShocks.first { it.id == "shk_recession" }
        val recMacro = EconomyEngine.applyEconomicShock(MacroEconomyState(), recShock, 30L)
        val pharmaDem = EconomyEngine.getIndustrySpecificMacroDemandFactor("pharmacy_store", recMacro)
        val hospDem = EconomyEngine.getIndustrySpecificMacroDemandFactor("hospital_diagnostics", recMacro)
        val hotelDem = EconomyEngine.getIndustrySpecificMacroDemandFactor("boutique_hotel", recMacro)
        assertTrue(pharmaDem > hotelDem)
        assertTrue(hospDem > hotelDem)
    }

    @Test
    fun realIndianMoneyCalibration_staffWagesRealEstateAndLuxuryMatchMarketReality() {
        val helper = GameCatalog.staffRoles.first { it.id == "helper" }
        val mgr = GameCatalog.staffRoles.first { it.id == "manager" }
        assertEquals(3_000L, helper.weeklyWage)
        assertEquals(12_000L, mgr.weeklyWage)

        val shopProp = GameCatalog.realEstateCatalog.first { it.id == "re_shop_complex" }
        assertTrue("Tier-2 commercial shop should cost at least ₹10L", shopProp.purchaseCost >= 1_000_000L)

        val evCar = GameCatalog.luxuryAssets.first { it.id == "lux_sedan" }
        assertTrue("Flagship EV car in India should cost at least ₹20L", evCar.cost >= 2_000_000L)
    }
}
