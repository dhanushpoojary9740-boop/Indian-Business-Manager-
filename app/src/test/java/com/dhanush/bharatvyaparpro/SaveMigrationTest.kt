package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.SaveMigrationEngine
import com.dhanush.bharatvyaparpro.model.ActiveContract
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.OwnedBusiness
import com.dhanush.bharatvyaparpro.model.OwnedProductState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveMigrationTest {

    @Test
    fun migrateToLatest_remapsLegacyIdsSequentiallyToV6() {
        val legacyState = GameState(
            saveVersion = 1,
            selectedBizId = "tiffin_cart",
            ownedBusinesses = listOf(
                OwnedBusiness(
                    id = "tiffin_cart",
                    products = listOf(
                        OwnedProductState("tif_idli", "Legacy", 50, 100, 100, 40, 0.5)
                    )
                ),
                OwnedBusiness(id = "fmcg_factory")
            ),
            activeContracts = listOf(
                ActiveContract("c1", "Client", "Deal", "kirana_store", 5, 10, 1000L, 5000L, 3)
            ),
            activeFranchiseIds = listOf("fr_udupi_tiffin"),
            hiredExecutiveIds = listOf("exec_cfo"),
            treasuryPrices = emptyMap()
        )

        val migrated = SaveMigrationEngine.migrateToLatest(legacyState)
        assertEquals(6, migrated.saveVersion)
        assertEquals("agency_growth", migrated.selectedBizId)
        assertEquals("agency_growth", migrated.ownedBusinesses[0].id)
        assertEquals("sku_ag_ads", migrated.ownedBusinesses[0].products.first().skuId)
        assertEquals("cloud_ai_datacenter", migrated.ownedBusinesses[1].id)
        assertEquals("d2c_commerce", migrated.activeContracts.first().requiredBizId)
        assertTrue("fr_agency_partner" in migrated.activeFranchiseIds)
        assertTrue("exec_cfo" in migrated.executiveProfiles)
        assertTrue(migrated.treasuryPrices.isNotEmpty())
    }
}
