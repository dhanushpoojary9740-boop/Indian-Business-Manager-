package com.dhanush.bharatvyaparpro

import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.SaveManager
import com.dhanush.bharatvyaparpro.engine.SaveMigrationEngine
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

class SaveMigrationAndRecoveryTest {

    @Test
    fun migrateV1ToV7_remapsAllLegacyIdsAndPopulatesDefaults() {
        val v1 = GameState(
            saveVersion = 1,
            selectedBizId = "tiffin_cart",
            ownedBusinesses = listOf(
                OwnedBusiness(
                    id = "tiffin_cart",
                    shopCondition = 10,
                    products = listOf(OwnedProductState("tif_idli", "Legacy", 40, 100, 80, 30, 0.5))
                ),
                OwnedBusiness(id = "fmcg_factory")
            ),
            activeContracts = listOf(ActiveContract("c1", "Client", "Deal", "kirana_store", 5, 10, 1000L, 5000L, 3)),
            activeFranchiseIds = listOf("fr_udupi_tiffin"),
            hiredExecutiveIds = listOf("exec_cfo"),
            treasuryPrices = emptyMap(),
            stockPriceHistory = emptyMap()
        )
        val migrated = SaveMigrationEngine.migrateToLatest(v1)
        assertEquals(7, migrated.saveVersion)
        assertEquals("agency_growth", migrated.selectedBizId)
        assertEquals("agency_growth", migrated.ownedBusinesses[0].id)
        assertEquals(25, migrated.ownedBusinesses[0].shopCondition)
        assertEquals("sku_ag_ads", migrated.ownedBusinesses[0].products.first().skuId)
        assertEquals("cloud_ai_datacenter", migrated.ownedBusinesses[1].id)
        assertEquals("d2c_commerce", migrated.activeContracts.first().requiredBizId)
        assertTrue("fr_agency_partner" in migrated.activeFranchiseIds)
        assertTrue("exec_cfo" in migrated.executiveProfiles)
        assertTrue(migrated.treasuryPrices.isNotEmpty())
        assertTrue(migrated.stockPriceHistory.isNotEmpty())
    }

    @Test
    fun migrateV2V3V4V5V6_eachStepsCleanlyToV7() {
        for (ver in 2..6) {
            val st = GameState(
                saveVersion = ver,
                selectedBizId = if (ver < 6) "digital_hub" else "wealth_advisory",
                ownedBusinesses = listOf(OwnedBusiness(id = if (ver < 6) "digital_hub" else "wealth_advisory")),
                ipoState = IpoState(isListed = true, promoterOwnershipPct = 80.0, institutionalOwnershipPct = 0.0)
            )
            val m = SaveMigrationEngine.migrateToLatest(st)
            assertEquals(7, m.saveVersion)
            assertEquals("wealth_advisory", m.selectedBizId)
            assertTrue(m.ipoState.institutionalOwnershipPct > 0.0)
        }
    }

    @Test
    fun saveManager_encodeAndDecodeWithValidCrc32Succeeds() {
        val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Safe Corp", 45_000L, 0L, "agency_growth")
        val encoded = SaveManager.encodeWithChecksum(st, 123456789L)
        val decoded = SaveManager.decodeAndVerify(encoded)
        assertNotNull(decoded)
        assertEquals("Safe Corp", decoded!!.first.companyName)
        assertEquals(123456789L, decoded.second)
    }

    @Test
    fun saveManager_detectsCorruptedChecksumTampering() {
        val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Tamper Corp", 45_000L, 0L, "agency_growth")
        val encoded = SaveManager.encodeWithChecksum(st, 123456789L)
        val tampered = encoded.replace("Tamper Corp", "Hacked Corp")
        assertNull(SaveManager.decodeAndVerify(tampered))
    }

    @Test
    fun saveManager_fallsBackToBackupSlotWhenPrimaryCorrupted() {
        val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Backup Corp", 60_000L, 0L, "d2c_commerce")
        val validBackup = SaveManager.encodeWithChecksum(st, 222222L)
        val corruptedPrimary = validBackup.replace("Backup Corp", "Broken Corp")
        val recovered = SaveManager.selectBestValidPayload(listOf(corruptedPrimary, "{broken_json", validBackup))
        assertNotNull(recovered)
        assertEquals("Backup Corp", recovered!!.companyName)
    }

    @Test
    fun saveManager_acceptsRawLegacyPreV25Json() {
        val rawLegacy = """{"playerName":"Dhanush","companyName":"Legacy Co","saveVersion":5,"cash":25000}"""
        val decoded = SaveManager.decodeAndVerify(rawLegacy)
        assertNotNull(decoded)
        assertEquals("Legacy Co", decoded!!.first.companyName)
        assertEquals(5, decoded.first.saveVersion)
    }

    @Test
    fun saveManager_rejectsEmptyOrGarbageStrings() {
        assertNull(SaveManager.decodeAndVerify(""))
        assertNull(SaveManager.decodeAndVerify("not_json_at_all"))
        assertNull(SaveManager.selectBestValidPayload(listOf(null, "", "bad")))
    }

    @Test
    fun migrateToLatest_repairsInvalidSelectedBusinessId() {
        val broken = GameState(
            saveVersion = 6,
            selectedBizId = "non_existent_id",
            ownedBusinesses = listOf(OwnedBusiness(id = "logistics_tech"))
        )
        val fixed = SaveMigrationEngine.migrateToLatest(broken)
        assertEquals("logistics_tech", fixed.selectedBizId)
    }
}
