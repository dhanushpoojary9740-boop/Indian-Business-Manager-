package com.dhanush.bharatvyaparpro.model

import kotlinx.serialization.Serializable

@Serializable
enum class ShareholderType { PROMOTER, VENTURE_CAPITAL, INSTITUTIONAL, RETAIL_PUBLIC, ESOP_TRUST }

@Serializable
data class ShareholderRecord(
    val id: String,
    val name: String,
    val type: ShareholderType,
    val sharesOwned: Long,
    val votingMultiplier: Double = 1.0,
    val boardSeats: Int = 0,
    val alignmentScore: Int = 80
)

@Serializable
data class BoardMember(
    val id: String,
    val name: String,
    val seatType: String,
    val representingShareholderId: String,
    val independenceScore: Int = 70,
    val governanceStrictness: Int = 65,
    val conflictCategories: List<String> = emptyList()
)

@Serializable
enum class ResolutionThreshold(val requiredPct: Int, val label: String) {
    ORDINARY(51, "Ordinary (>50%)"),
    SPECIAL(75, "Special (≥75%)")
}
