package com.dhanush.bharatvyaparpro.engine

import android.content.SharedPreferences
import com.dhanush.bharatvyaparpro.model.GameState
import com.dhanush.bharatvyaparpro.model.SaveSlotMetadata
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.zip.CRC32

@Serializable
data class SaveEnvelope(
    val envelopeVersion: Int = 1,
    val savedAtMillis: Long = 0L,
    val crc32: Long = 0L,
    val payloadJson: String = ""
)

object SaveManager {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    const val LEGACY_PRIMARY_KEY = "saved_state_json"
    const val LEGACY_BACKUP_KEY = "saved_state_json_backup"
    val SLOT_KEYS = listOf("saved_state_slot_0", "saved_state_slot_1", "saved_state_slot_2")

    fun computeCrc32(text: String): Long {
        val crc = CRC32()
        crc.update(text.toByteArray(Charsets.UTF_8))
        return crc.value
    }

    fun encodeWithChecksum(state: GameState, nowMillis: Long = System.currentTimeMillis()): String {
        val payload = json.encodeToString(state)
        // Pre-commit decode check prevents persisting broken JSON
        json.decodeFromString<GameState>(payload)
        val env = SaveEnvelope(
            envelopeVersion = 1,
            savedAtMillis = nowMillis,
            crc32 = computeCrc32(payload),
            payloadJson = payload
        )
        return json.encodeToString(env)
    }

    fun decodeAndVerify(raw: String): Pair<GameState, Long>? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null

        // 1. Try CRC32-protected SaveEnvelope
        val envResult = runCatching { json.decodeFromString<SaveEnvelope>(trimmed) }.getOrNull()
        if (envResult != null && envResult.payloadJson.isNotBlank()) {
            val expected = computeCrc32(envResult.payloadJson)
            if (expected != envResult.crc32) {
                return null
            }
            val parsed = runCatching { json.decodeFromString<GameState>(envResult.payloadJson) }.getOrNull()
            if (parsed != null) {
                return parsed to envResult.savedAtMillis
            }
            return null
        }

        // 2. Fallback for raw legacy pre-v25 GameState JSON
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null
        val legacy = runCatching { json.decodeFromString<GameState>(trimmed) }.getOrNull() ?: return null
        if (legacy.companyName.isBlank() && legacy.playerName.isBlank()) return null
        return legacy to legacy.lastTickEpochMillis
    }

    /**
     * Decodes ALL valid candidates and selects the newest verified save by savedAtMillis
     * (tie-breaking by highest totalDays) instead of blindly returning the first key found.
     */
    fun selectBestValidPayload(candidates: List<String?>): GameState? {
        val validDecoded = candidates.mapNotNull { raw ->
            if (raw.isNullOrBlank()) null else decodeAndVerify(raw)
        }
        if (validDecoded.isEmpty()) return null
        return validDecoded.maxWithOrNull(
            compareBy<Pair<GameState, Long>> { it.second }
                .thenBy { it.first.totalDays }
        )?.first
    }

    fun saveWithRotation(
        prefs: SharedPreferences,
        state: GameState,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        return runCatching {
            val encodedEnvelope = encodeWithChecksum(state, nowMillis)
            val prevSlot0 = prefs.getString(SLOT_KEYS[0], null)
            val prevSlot1 = prefs.getString(SLOT_KEYS[1], null)
            val prevLegacy = prefs.getString(LEGACY_PRIMARY_KEY, null)

            val editor = prefs.edit()
            if (!prevSlot1.isNullOrBlank() && decodeAndVerify(prevSlot1) != null) {
                editor.putString(SLOT_KEYS[2], prevSlot1)
            }
            if (!prevSlot0.isNullOrBlank() && decodeAndVerify(prevSlot0) != null) {
                editor.putString(SLOT_KEYS[1], prevSlot0)
            }
            editor.putString(SLOT_KEYS[0], encodedEnvelope)
            editor.putString(LEGACY_PRIMARY_KEY, encodedEnvelope)
            if (!prevLegacy.isNullOrBlank() && decodeAndVerify(prevLegacy) != null) {
                editor.putString(LEGACY_BACKUP_KEY, prevLegacy)
            }
            editor.apply()
            true
        }.getOrDefault(false)
    }

    fun hasAnyValidSave(prefs: SharedPreferences): Boolean {
        return loadLatestValidSave(prefs) != null
    }

    fun loadLatestValidSave(prefs: SharedPreferences): GameState? {
        val candidates = listOf(
            prefs.getString(SLOT_KEYS[0], null),
            prefs.getString(SLOT_KEYS[1], null),
            prefs.getString(SLOT_KEYS[2], null),
            prefs.getString(LEGACY_PRIMARY_KEY, null),
            prefs.getString(LEGACY_BACKUP_KEY, null)
        )
        return selectBestValidPayload(candidates)
    }

    fun loadSpecificSlot(prefs: SharedPreferences, slotIndex: Int): GameState? {
        val key = SLOT_KEYS.getOrNull(slotIndex) ?: return null
        val raw = prefs.getString(key, null) ?: return null
        return decodeAndVerify(raw)?.first
    }

    fun listSlotMetadata(prefs: SharedPreferences): List<SaveSlotMetadata> {
        return SLOT_KEYS.mapIndexedNotNull { idx, key ->
            val raw = prefs.getString(key, null) ?: return@mapIndexedNotNull null
            val verified = decodeAndVerify(raw)
            if (verified != null) {
                val (st, savedAt) = verified
                SaveSlotMetadata(
                    slotIndex = idx,
                    savedAtMillis = savedAt,
                    dayNumber = st.totalDays,
                    companyName = st.companyName,
                    netWorth = AccountingEngine.calculateBalanceSheet(st).ownerNetEquity,
                    checksumValid = true
                )
            } else {
                SaveSlotMetadata(
                    slotIndex = idx,
                    savedAtMillis = 0L,
                    dayNumber = 0L,
                    companyName = "Corrupted Slot #${idx + 1}",
                    netWorth = 0L,
                    checksumValid = false
                )
            }
        }
    }

    fun clearAllSaves(prefs: SharedPreferences) {
        val editor = prefs.edit()
        SLOT_KEYS.forEach { editor.remove(it) }
        editor.remove(LEGACY_PRIMARY_KEY).remove(LEGACY_BACKUP_KEY).apply()
    }
}
