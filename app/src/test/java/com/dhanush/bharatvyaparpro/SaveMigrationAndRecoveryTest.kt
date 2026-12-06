package com.dhanush.bharatvyaparpro

import android.content.SharedPreferences
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.engine.SaveManager
import com.dhanush.bharatvyaparpro.engine.SaveMigrationEngine
import com.dhanush.bharatvyaparpro.model.*
import org.junit.Assert.*
import org.junit.Test

private class InMemoryPrefs : SharedPreferences {
    val data = mutableMapOf<String, Any?>()
    override fun getAll(): MutableMap<String, *> = data.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? = (data[key] as? String) ?: defValue
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? = (data[key] as? MutableSet<String>) ?: defValues
    override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = (data[key] as? Boolean) ?: defValue
    override fun contains(key: String?): Boolean = data.containsKey(key)
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()
        private var clearAll = false
        override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
        override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) pending[key] = values }
        override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
        override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
        override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
        override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
        override fun remove(key: String?) = apply { if (key != null) removals.add(key) }
        override fun clear() = apply { clearAll = true }
        override fun commit(): Boolean { apply(); return true }
        override fun apply() {
            if (clearAll) data.clear()
            removals.forEach { data.remove(it) }
            pending.forEach { (k, v) -> if (v == null) data.remove(k) else data[k] = v }
        }
    }
}

class SaveMigrationAndRecoveryTest {

    @Test
    fun migrateV1ToV11_remapsAllLegacyIdsAndPopulatesDefaults() {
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
        assertEquals(11, migrated.saveVersion)
        assertTrue(migrated.shareholders.isNotEmpty())
        assertTrue(migrated.boardMembers.isNotEmpty())
        assertTrue("st_karnataka" in migrated.unlockedStateIds)
        assertEquals("agency_growth", migrated.selectedBizId)
        assertEquals("agency_growth", migrated.ownedBusinesses[0].id)
        assertEquals(25, migrated.ownedBusinesses[0].shopCondition)
        assertEquals("sku_ag_ads", migrated.ownedBusinesses[0].products.first().skuId)
        assertEquals("cloud_ai_datacenter", migrated.ownedBusinesses[1].id)
        assertEquals("d2c_commerce", migrated.activeContracts.first().requiredBizId)
        assertTrue("fr_agency_partner" in migrated.activeFranchiseIds)
        assertTrue("exec_cfo" in migrated.executiveProfiles)
        assertNotEquals("Appointed Executive", migrated.executiveProfiles["exec_cfo"]?.name)
        assertTrue(migrated.treasuryPrices.isNotEmpty())
        assertTrue(migrated.stockPriceHistory.isNotEmpty())
    }

    @Test
    fun migrateConsecutiveVersions_v2ThroughV10StepCleanlyToV11() {
        for (ver in 2..10) {
            val st = GameState(
                saveVersion = ver,
                selectedBizId = if (ver < 6) "digital_hub" else "wealth_advisory",
                ownedBusinesses = listOf(OwnedBusiness(id = if (ver < 6) "digital_hub" else "wealth_advisory")),
                ipoState = IpoState(isListed = true, promoterOwnershipPct = 80.0, institutionalOwnershipPct = 0.0)
            )
            val m = SaveMigrationEngine.migrateToLatest(st)
            assertEquals(11, m.saveVersion)
            assertEquals("wealth_advisory", m.selectedBizId)
            assertTrue(m.ipoState.institutionalOwnershipPct > 0.0)
            assertTrue(m.shareCapitalPaidIn > 0L)
        }
    }

    @Test
    fun saveManager_hasAnyValidSaveReturnsFalseWhenAllStoredSavesCorrupted() {
        val prefs = InMemoryPrefs()
        prefs.edit()
            .putString(SaveManager.SLOT_KEYS[0], "{corrupted_truncated_json")
            .putString(SaveManager.SLOT_KEYS[1], "not_even_json")
            .putString(SaveManager.LEGACY_PRIMARY_KEY, """{"envelopeVersion":1,"crc32":999,"payloadJson":"{}"}""")
            .apply()
        assertFalse(SaveManager.hasAnyValidSave(prefs))
        assertNull(SaveManager.loadLatestValidSave(prefs))
    }

    @Test
    fun saveManager_recoversFromInterruptedPrimaryWriteUsingRotatedBackupSlot() {
        val prefs = InMemoryPrefs()
        val day5 = BusinessEngine.createNewGame("Dhanush", "Udupi", "Rotate Corp", 50_000L, 0L, "agency_growth").copy(totalDays = 5L)
        val day8 = day5.copy(totalDays = 8L, cash = 88_000L)
        assertTrue(SaveManager.saveWithRotation(prefs, day5, 1000L))
        assertTrue(SaveManager.saveWithRotation(prefs, day8, 2000L))

        // Simulate interrupted write corrupting slot 0 and legacy primary
        prefs.edit()
            .putString(SaveManager.SLOT_KEYS[0], """{"envelopeVersion":1,"savedAtMillis":3000,"crc32":12345,"payloadJson":"TRUNCATED""")
            .putString(SaveManager.LEGACY_PRIMARY_KEY, "{broken")
            .apply()

        assertTrue(SaveManager.hasAnyValidSave(prefs))
        val recovered = SaveManager.loadLatestValidSave(prefs)
        assertNotNull(recovered)
        assertEquals(5L, recovered!!.totalDays)
        assertEquals("Rotate Corp", recovered.companyName)
    }

    @Test
    fun saveManager_threeConsecutiveSavesRotateAcrossAllThreeSlots() {
        val prefs = InMemoryPrefs()
        val base = BusinessEngine.createNewGame("Dhanush", "Brahmavara", "Slot Corp", 40_000L, 0L, "d2c_commerce")
        SaveManager.saveWithRotation(prefs, base.copy(totalDays = 1L), 100L)
        SaveManager.saveWithRotation(prefs, base.copy(totalDays = 2L), 200L)
        SaveManager.saveWithRotation(prefs, base.copy(totalDays = 3L), 300L)

        val meta = SaveManager.listSlotMetadata(prefs)
        assertEquals(3, meta.size)
        assertTrue(meta.all { it.checksumValid })
        assertEquals(3L, meta[0].dayNumber)
        assertEquals(2L, meta[1].dayNumber)
        assertEquals(1L, meta[2].dayNumber)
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

    @Test
    fun saveManager_clearAllSavesRemovesEverySlot() {
        val prefs = InMemoryPrefs()
        val st = BusinessEngine.createNewGame("Dhanush", "Udupi", "Clear Corp", 45_000L, 0L, "agency_growth")
        SaveManager.saveWithRotation(prefs, st)
        assertTrue(SaveManager.hasAnyValidSave(prefs))
        SaveManager.clearAllSaves(prefs)
        assertFalse(SaveManager.hasAnyValidSave(prefs))
        assertTrue(SaveManager.listSlotMetadata(prefs).isEmpty())
    }

    @Test
    fun saveManager_loadLatestValidSaveSelectsNewestTimestampAcrossAllSlots() {
        val prefs = InMemoryPrefs()
        val older = BusinessEngine.createNewGame("Dhanush", "Udupi", "Older Co", 30_000L, 0L, "agency_growth").copy(totalDays = 4L)
        val newest = older.copy(companyName = "Newest Co", totalDays = 12L)
        val middle = older.copy(companyName = "Middle Co", totalDays = 7L)

        // Deliberately place the newest timestamp in slot 2 and older in slot 0!
        prefs.edit()
            .putString(SaveManager.SLOT_KEYS[0], SaveManager.encodeWithChecksum(older, 100_000L))
            .putString(SaveManager.SLOT_KEYS[1], SaveManager.encodeWithChecksum(middle, 200_000L))
            .putString(SaveManager.SLOT_KEYS[2], SaveManager.encodeWithChecksum(newest, 999_000L))
            .apply()

        val loaded = SaveManager.loadLatestValidSave(prefs)
        assertNotNull(loaded)
        assertEquals("Newest Co", loaded!!.companyName)
        assertEquals(12L, loaded.totalDays)
    }
}
