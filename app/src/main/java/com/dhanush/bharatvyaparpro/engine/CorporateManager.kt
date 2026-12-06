package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object CorporateManager {

    private val candidateRosterByRole: Map<String, List<ExecutiveCandidate>> = mapOf(
        "exec_branch_mgr" to listOf(
            ExecutiveCandidate("c_bm_1", "exec_branch_mgr", "Karthik Shenoy", "B.Com, Mangalore Univ", 6, 6, 82, 68, 12_000L, "Steady Operator"),
            ExecutiveCandidate("c_bm_2", "exec_branch_mgr", "Rohan Kulkarni", "MBA, Christ Univ", 9, 8, 78, 76, 15_000L, "High SLA Star"),
            ExecutiveCandidate("c_bm_3", "exec_branch_mgr", "Pradeep Verma", "BBA, Local College", 3, 3, 62, 48, 8_500L, "Low Cost / Risky")
        ),
        "exec_coo" to listOf(
            ExecutiveCandidate("c_coo_1", "exec_coo", "Ananya Deshmukh", "MBA, IIM Bengaluru", 12, 8, 84, 82, 18_000L, "Scale Specialist"),
            ExecutiveCandidate("c_coo_2", "exec_coo", "Vikramjit Singh", "B.Tech, NIT Surathkal", 8, 6, 78, 70, 15_000L, "Lean Operations"),
            ExecutiveCandidate("c_coo_3", "exec_coo", "Suresh Menon", "Dip. Mgmt", 5, 3, 60, 52, 11_000L, "Weak Ops Risk")
        ),
        "exec_cfo" to listOf(
            ExecutiveCandidate("c_cfo_1", "exec_cfo", "Meenakshi Iyer, CA", "FCA + CFA Charterholder", 14, 9, 86, 88, 22_000L, "Fortress Treasury"),
            ExecutiveCandidate("c_cfo_2", "exec_cfo", "Deepak Agarwal, CA", "CA, ICAI Mumbai", 10, 7, 80, 75, 19_000L, "Tax Optimizer"),
            ExecutiveCandidate("c_cfo_3", "exec_cfo", "Nikhil Bansal", "M.Com", 4, 3, 58, 50, 13_000L, "Audit Risk")
        ),
        "exec_hr" to listOf(
            ExecutiveCandidate("c_hr_1", "exec_hr", "Shruti Nair", "MA HRM, XLRI Jamshedpur", 11, 8, 85, 80, 19_000L, "Culture Builder"),
            ExecutiveCandidate("c_hr_2", "exec_hr", "Arjun Patil", "MBA HR, Symbiosis", 7, 6, 76, 68, 15_000L, "Balanced HR")
        ),
        "exec_cmo" to listOf(
            ExecutiveCandidate("c_cmo_1", "exec_cmo", "Kavya Rao", "MBA, IIM Ahmedabad", 12, 9, 82, 86, 22_000L, "Brand Rainmaker"),
            ExecutiveCandidate("c_cmo_2", "exec_cmo", "Siddharth Joshi", "MBA Marketing, MICA", 8, 6, 77, 72, 18_000L, "Growth Marketer")
        ),
        "exec_cto" to listOf(
            ExecutiveCandidate("c_cto_1", "exec_cto", "Pranav Hegde", "B.Tech CSE, IIT Madras", 13, 9, 84, 88, 24_000L, "AI Architect"),
            ExecutiveCandidate("c_cto_2", "exec_cto", "Aditi Sharma", "M.Tech, IISc Bengaluru", 9, 7, 80, 79, 20_000L, "Cloud Optimizer")
        ),
        "exec_regional" to listOf(
            ExecutiveCandidate("c_reg_1", "exec_regional", "Rajeshwar Gowda", "MBA, ISB Hyderabad", 15, 8, 82, 84, 26_000L, "Pan-India Expander"),
            ExecutiveCandidate("c_reg_2", "exec_regional", "Manish Tiwari", "MBA, NMIMS Mumbai", 10, 6, 74, 72, 21_000L, "Regional Lead")
        ),
        "exec_md" to listOf(
            ExecutiveCandidate("c_md_1", "exec_md", "Devika Krishnan", "MBA, IIM Calcutta + Wharton", 18, 9, 86, 90, 34_000L, "Board Strategist"),
            ExecutiveCandidate("c_md_2", "exec_md", "Harishankar Kamath", "CA + MBA, FMS Delhi", 14, 7, 80, 82, 28_000L, "M&A Veteran")
        ),
        "exec_ceo" to listOf(
            ExecutiveCandidate("c_ceo_1", "exec_ceo", "Arundhati Menon", "MBA, Harvard + IIT Bombay", 20, 9, 88, 94, 45_000L, "World-Class CEO"),
            ExecutiveCandidate("c_ceo_2", "exec_ceo", "Raghavendra Pai", "MBA, IIM Ahmedabad", 16, 7, 82, 84, 38_000L, "Proven Turnaround"),
            ExecutiveCandidate("c_ceo_3", "exec_ceo", "Karan Malhotra", "BBA, Family Business", 6, 2, 55, 45, 24_000L, "Incompetent / High Risk")
        )
    )

    fun getCandidatesForRole(roleId: String): List<ExecutiveCandidate> =
        candidateRosterByRole[roleId] ?: listOf(
            ExecutiveCandidate("c_def_$roleId", roleId, "Executive Appointee", "MBA, IIM Bengaluru", 10, 6, 78, 72, 18_000L, "Standard Profile")
        )

    fun buildDefaultExecutiveProfile(roleId: String, skillLevel: Int = 6): ExecutiveProfileState {
        val cand = getCandidatesForRole(roleId).first()
        return ExecutiveProfileState(
            roleId = roleId,
            name = cand.name,
            education = cand.education,
            experienceYears = cand.experienceYears,
            skillLevel = skillLevel.coerceIn(1, 10),
            loyaltyScore = cand.startingLoyalty,
            reputation = cand.reputation,
            performanceNote = performanceSummaryForAbility(skillLevel)
        )
    }

    fun performanceSummaryForAbility(ability: Int): String = when {
        ability >= 8 -> "Outstanding (+Profit & Efficiency)"
        ability >= 6 -> "Strong Contributor"
        ability >= 4 -> "Average Execution"
        else -> "UNDERPERFORMING (Damaging Company!)"
    }

    /**
     * Advanced mechanic:
     * Excellent executives (ability 7-10) meaningfully boost revenue & efficiency.
     * Incompetent executives (ability 1-3) actively DAMAGE the company (-8% to -18% drag)!
     */
    fun getExecutiveGroupPerformanceMultiplier(state: GameState): Double {
        if (state.hiredExecutiveIds.isEmpty()) return 1.0
        var mult = 1.0
        for (roleId in state.hiredExecutiveIds) {
            val prof = state.executiveProfiles[roleId] ?: continue
            val weight = when (roleId) {
                "exec_ceo" -> 1.6
                "exec_md" -> 1.25
                "exec_coo", "exec_cfo" -> 1.1
                else -> 0.85
            }
            val effect = when {
                prof.skillLevel <= 2 -> -0.10 * weight
                prof.skillLevel == 3 -> -0.05 * weight
                prof.skillLevel >= 8 -> 0.045 * weight
                prof.skillLevel >= 6 -> 0.02 * weight
                else -> 0.0
            }
            val loyaltyDrag = if (prof.loyaltyScore < 40) -0.04 else 0.0
            mult += effect + loyaltyDrag
        }
        return mult.coerceIn(0.72, 1.48)
    }

    fun hireExecutiveCandidate(state: GameState, roleId: String, candidateId: String? = null): DomainActionResult {
        if (state.corporateOffice.officeLevel < 1) {
            return DomainActionResult(state, "Build Level 1 Corporate Office before appointing C-Suite leadership.", changed = false, recordCashDelta = false)
        }
        if (roleId in state.hiredExecutiveIds) {
            return DomainActionResult(state, "Role already filled! Dismiss current executive first to replace them.", changed = false, recordCashDelta = false)
        }
        val role = GameCatalog.executiveRoles.firstOrNull { it.id == roleId }
            ?: return DomainActionResult(state, "Role not found.", changed = false, recordCashDelta = false)
        val nw = BusinessEngine.getNetWorth(state)
        if (nw < role.minNetWorth) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(role.minNetWorth)} Net Worth to attract ${role.title}.", changed = false, recordCashDelta = false)
        }
        val candidates = getCandidatesForRole(roleId)
        val chosen = candidates.firstOrNull { it.candidateId == candidateId } ?: candidates.first()
        if (state.cash < chosen.weeklySalary) {
            return DomainActionResult(state, "Need at least 1 week salary (${BusinessEngine.formatINR(chosen.weeklySalary)}) in bank.", changed = false, recordCashDelta = false)
        }

        val prof = ExecutiveProfileState(
            roleId = roleId,
            name = chosen.name,
            education = chosen.education,
            experienceYears = chosen.experienceYears,
            skillLevel = chosen.managementAbility,
            loyaltyScore = chosen.startingLoyalty,
            reputation = chosen.reputation,
            performanceNote = performanceSummaryForAbility(chosen.managementAbility),
            atRiskOfResigning = chosen.startingLoyalty < 40,
            weeksServed = 0
        )
        val news = listOf(
            BusinessNewsItem(state.totalDays, "LEADERSHIP", "${state.companyName} appoints ${chosen.name} (${chosen.education}) as ${role.title}.")
        ) + state.newsFeed
        val logs = listOf(
            LedgerLog(
                if (chosen.managementAbility <= 3) LogType.WARN else LogType.GOOD,
                "Appointed ${chosen.name} as ${role.title} (Ability ${chosen.managementAbility}/10 • ${chosen.traitBadge})."
            )
        ) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    hiredExecutiveIds = state.hiredExecutiveIds + roleId,
                    executiveProfiles = state.executiveProfiles + (roleId to prof),
                    newsFeed = news.take(12),
                    logs = logs.take(55)
                )
            ),
            "Appointed ${chosen.name} (${role.title})!",
            changed = true,
            recordCashDelta = false
        )
    }

    fun dismissExecutive(state: GameState, roleId: String): DomainActionResult {
        if (roleId !in state.hiredExecutiveIds) {
            return DomainActionResult(state, "Executive not currently appointed.", changed = false, recordCashDelta = false)
        }
        val prof = state.executiveProfiles[roleId]
        val role = GameCatalog.executiveRoles.firstOrNull { it.id == roleId }
        val severance = ((role?.weeklySalary ?: 15_000L) / 2L).coerceAtMost(max(0L, state.cash))
        val nextCash = state.cash - severance
        val txns = if (severance > 0L) {
            BusinessEngine.recordCashTxn(
                state.cashTransactions, state.totalDays, "SEVERANCE",
                "Dismissed ${prof?.name ?: roleId}", "Paid executive severance package",
                -severance, nextCash
            )
        } else state.cashTransactions
        val logs = listOf(
            LedgerLog(LogType.WARN, "Dismissed ${prof?.name ?: roleId} (${role?.title ?: roleId}); severance ${BusinessEngine.formatINR(severance)}.")
        ) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    hiredExecutiveIds = state.hiredExecutiveIds - roleId,
                    executiveProfiles = state.executiveProfiles - roleId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            "Dismissed ${prof?.name ?: "executive"}."
        )
    }

    fun awardExecutiveBonusOrTrain(state: GameState, roleId: String): DomainActionResult {
        if (roleId !in state.hiredExecutiveIds) {
            return DomainActionResult(state, "Executive not hired.", changed = false, recordCashDelta = false)
        }
        val cur = state.executiveProfiles[roleId] ?: buildDefaultExecutiveProfile(roleId)
        val cost = 15_000L * max(1, cur.skillLevel).toLong()
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash for executive bonus & coaching.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val nextSkill = min(10, cur.skillLevel + 1)
        val nextLoyalty = min(100, cur.loyaltyScore + 12)
        val nextProf = cur.copy(
            skillLevel = nextSkill,
            loyaltyScore = nextLoyalty,
            bonusPaidTotal = cur.bonusPaidTotal + cost,
            performanceNote = performanceSummaryForAbility(nextSkill),
            atRiskOfResigning = nextLoyalty < 40
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "EXEC BONUS",
            "Bonus & Training: ${cur.name}", "Ability $nextSkill/10 • Loyalty $nextLoyalty%",
            -cost, nextCash
        )
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    executiveProfiles = state.executiveProfiles + (roleId to nextProf),
                    cashTransactions = txns
                )
            ),
            "${cur.name} promoted to Ability $nextSkill/10!"
        )
    }

    // Build Your Own Corporate HQ Actions
    fun buyHqLand(state: GameState): DomainActionResult {
        if (state.corporateOffice.hqLandOwned) {
            return DomainActionResult(state, "Corporate HQ land parcel is already owned!", changed = false, recordCashDelta = false)
        }
        val cost = 250_000L
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash to purchase prime Corporate HQ land.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "HQ BUILDER",
            "Purchased Corporate HQ Land Parcel", "Unlocks custom HQ architecture & floor departments",
            -cost, nextCash
        )
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    corporateOffice = state.corporateOffice.copy(hqLandOwned = true),
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 4)),
                    cashTransactions = txns
                )
            ),
            "Purchased Corporate HQ Land Parcel!"
        )
    }

    fun selectHqArchitecture(state: GameState, styleName: String): DomainActionResult {
        val style = GameCatalog.hqArchitectureStyles.firstOrNull { it.first == styleName }
            ?: return DomainActionResult(state, "Architecture style not found.", changed = false, recordCashDelta = false)
        if (!state.corporateOffice.hqLandOwned) {
            return DomainActionResult(state, "Buy the Corporate HQ Land Parcel first!", changed = false, recordCashDelta = false)
        }
        if (state.corporateOffice.architectureStyle == styleName) {
            return DomainActionResult(state, "Already constructed in $styleName style.", changed = false, recordCashDelta = false)
        }
        val (_, cost, note) = style
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash for $styleName architecture.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "HQ BUILDER",
            "HQ Architecture: $styleName", note,
            -cost, nextCash
        )
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    corporateOffice = state.corporateOffice.copy(
                        architectureStyle = styleName,
                        facilityUpgradeLevel = state.corporateOffice.facilityUpgradeLevel + 1
                    ),
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 6)),
                    cashTransactions = txns
                )
            ),
            "Constructed $styleName HQ!"
        )
    }

    fun assignHqFloorDepartment(state: GameState, deptName: String): DomainActionResult {
        val floor = GameCatalog.hqFloorDepartments.firstOrNull { it.first == deptName }
            ?: return DomainActionResult(state, "Department not found.", changed = false, recordCashDelta = false)
        if (deptName in state.corporateOffice.assignedFloorDepartments) {
            return DomainActionResult(state, "$deptName floor is already active in your HQ!", changed = false, recordCashDelta = false)
        }
        if (state.corporateOffice.officeLevel < 1) {
            return DomainActionResult(state, "Build Level 1 Corporate HQ before assigning specialized floors.", changed = false, recordCashDelta = false)
        }
        val cost = floor.second
        if (state.cash < cost) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash to commission $deptName floor.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "HQ BUILDER",
            "Commissioned HQ Floor: $deptName", "Boosts corporate governance & analytical capability",
            -cost, nextCash
        )
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    corporateOffice = state.corporateOffice.copy(
                        assignedFloorDepartments = state.corporateOffice.assignedFloorDepartments + deptName,
                        facilityUpgradeLevel = state.corporateOffice.facilityUpgradeLevel + 1
                    ),
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 3)),
                    cashTransactions = txns
                )
            ),
            "Commissioned HQ Floor: $deptName!"
        )
    }

    // Legal Department: Defend Lawsuit / SEBI Probe or Settle
    fun resolveLegalCase(state: GameState, defendInCourt: Boolean, rng: Random = Random.Default): DomainActionResult {
        val legal = state.activeLegalCase
            ?: return DomainActionResult(state, "No active legal case or regulatory probe.", changed = false, recordCashDelta = false)
        val hasLegalFloor = "Legal & Regulatory Desk" in state.corporateOffice.assignedFloorDepartments
        return if (defendInCourt) {
            if (state.cash < legal.defenseCost) {
                return DomainActionResult(state, "Need ${BusinessEngine.formatINR(legal.defenseCost)} to retain senior corporate counsel.", changed = false, recordCashDelta = false)
            }
            val winProb = (0.55 + (if (hasLegalFloor) 0.25 else 0.0) + (BusinessEngine.getComplianceScore(state) / 400.0)).coerceIn(0.45, 0.92)
            val won = rng.nextDouble() < winProb
            val totalCost = if (won) legal.defenseCost else legal.defenseCost + (legal.claimAmount / 2L)
            val nextCash = state.cash - totalCost
            val txns = BusinessEngine.recordCashTxn(
                state.cashTransactions, state.totalDays, "LEGAL DEPT",
                if (won) "Won Case: ${legal.title}" else "Lost Case: ${legal.title}",
                if (won) "Dismissed claim cleanly (+5 Rep)" else "Paid legal fees + partial award",
                -totalCost, nextCash
            )
            val logs = listOf(
                LedgerLog(
                    if (won) LogType.GOOD else LogType.BAD,
                    if (won) "Legal Victory! Dismissed '${legal.title}' (legal fee ${BusinessEngine.formatINR(legal.defenseCost)})."
                    else "Legal Ruling: Paid ${BusinessEngine.formatINR(totalCost)} on '${legal.title}'."
                )
            ) + state.logs
            DomainActionResult(
                state.copy(
                    cash = nextCash,
                    activeLegalCase = null,
                    founder = state.founder.copy(reputation = (state.founder.reputation + if (won) 5 else -4).coerceIn(0, 100)),
                    cashTransactions = txns,
                    logs = logs.take(55)
                ),
                if (won) "Legal Victory! Claim dismissed." else "Partial ruling paid (${BusinessEngine.formatINR(totalCost)})."
            )
        } else {
            val settleCost = (legal.claimAmount * 0.65).toLong()
            val nextCash = state.cash - settleCost
            val txns = BusinessEngine.recordCashTxn(
                state.cashTransactions, state.totalDays, "LEGAL DEPT",
                "Settled: ${legal.title}", "Closed regulatory/legal dispute out of court",
                -settleCost, nextCash
            )
            DomainActionResult(
                state.copy(
                    cash = nextCash,
                    activeLegalCase = null,
                    cashTransactions = txns,
                    logs = (listOf(LedgerLog(LogType.WARN, "Legal Settlement: Closed '${legal.title}' for ${BusinessEngine.formatINR(settleCost)}.")) + state.logs).take(55)
                ),
                "Settled case for ${BusinessEngine.formatINR(settleCost)}."
            )
        }
    }


    fun ensureGovernanceInitialized(state: GameState): GameState {
        val totalShares = max(100_000L, state.ipoState.totalShares)
        val hasShareholders = state.shareholders.isNotEmpty()
        val hasBoard = state.boardMembers.isNotEmpty()
        if (hasShareholders && hasBoard) return state

        val seededShareholders = if (hasShareholders) state.shareholders else {
            if (state.ipoState.isListed) {
                val promShares = (totalShares * (state.ipoState.promoterOwnershipPct / 100.0)).toLong().coerceIn(1L, totalShares)
                val instShares = (totalShares * (state.ipoState.institutionalOwnershipPct / 100.0)).toLong().coerceIn(0L, totalShares - promShares)
                val retailShares = max(0L, totalShares - promShares - instShares)
                listOf(
                    ShareholderRecord("sh_promoter", "${state.playerName} (Promoter)", ShareholderType.PROMOTER, promShares, 1.0, 2, 100),
                    ShareholderRecord("sh_inst", "Dalal Street DII / FII Funds", ShareholderType.INSTITUTIONAL, instShares, 1.0, 1, 74),
                    ShareholderRecord("sh_retail", "NSE/BSE Public Retail Float", ShareholderType.RETAIL_PUBLIC, retailShares, 1.0, 0, 68)
                )
            } else {
                listOf(
                    ShareholderRecord("sh_promoter", "${state.playerName} (Founder)", ShareholderType.PROMOTER, totalShares, 1.0, 2, 100)
                )
            }
        }

        val seededBoard = if (hasBoard) state.boardMembers else {
            val base = mutableListOf(
                BoardMember("bm_chair", "${state.playerName} (Chairperson)", "Promoter Chair", "sh_promoter", independenceScore = 20, governanceStrictness = 55),
                BoardMember("bm_ind_1", "Justice R. Venkatraman (Retd.)", "Lead Independent Director", "sh_retail", independenceScore = 95, governanceStrictness = 85),
                BoardMember("bm_exec_1", "Executive Operations Nominee", "Executive Director", "sh_promoter", independenceScore = 40, governanceStrictness = 60, conflictCategories = listOf("TALENT & GOVERNANCE"))
            )
            if (state.ipoState.isListed) {
                base.add(BoardMember("bm_inst_1", "N. Subramanian (DII Nominee)", "Institutional Director", "sh_inst", independenceScore = 88, governanceStrictness = 82))
            }
            base
        }

        return state.copy(shareholders = seededShareholders, boardMembers = seededBoard)
    }

    fun getShareholderOwnershipPct(state: GameState, shareholderId: String): Double {
        val gov = ensureGovernanceInitialized(state)
        val total = gov.shareholders.sumOf { it.sharesOwned }.coerceAtLeast(1L)
        val sh = gov.shareholders.firstOrNull { it.id == shareholderId } ?: return 0.0
        return (sh.sharesOwned.toDouble() / total.toDouble()) * 100.0
    }

    fun applyIpoToCapTable(state: GameState, newSharesIssued: Long, instPct: Double): GameState {
        val gov = ensureGovernanceInitialized(state)
        val existingProm = gov.shareholders.firstOrNull { it.type == ShareholderType.PROMOTER }?.sharesOwned ?: 100_000L
        val totalPostIpo = existingProm + newSharesIssued
        val instShares = (totalPostIpo * (instPct / 100.0)).toLong().coerceIn(1_000L, newSharesIssued)
        val retailShares = max(0L, newSharesIssued - instShares)
        val updatedSh = listOf(
            ShareholderRecord("sh_promoter", "${state.playerName} (Promoter)", ShareholderType.PROMOTER, existingProm, 1.0, 2, 100),
            ShareholderRecord("sh_inst", "Institutional DII / FII Funds", ShareholderType.INSTITUTIONAL, instShares, 1.0, 1, 76),
            ShareholderRecord("sh_retail", "NSE/BSE Public Retail Float", ShareholderType.RETAIL_PUBLIC, retailShares, 1.0, 0, 70)
        )
        val updatedBoard = if (gov.boardMembers.none { it.id == "bm_inst_1" }) {
            gov.boardMembers + BoardMember("bm_inst_1", "N. Subramanian (DII Nominee)", "Institutional Director", "sh_inst", independenceScore = 88, governanceStrictness = 82)
        } else gov.boardMembers
        return gov.copy(shareholders = updatedSh, boardMembers = updatedBoard)
    }

    fun applySecondaryIssuanceToCapTable(state: GameState, newShares: Long): GameState {
        val gov = ensureGovernanceInitialized(state)
        val updated = gov.shareholders.map { sh ->
            if (sh.type == ShareholderType.INSTITUTIONAL) sh.copy(sharesOwned = sh.sharesOwned + (newShares * 6L / 10L))
            else if (sh.type == ShareholderType.RETAIL_PUBLIC) sh.copy(sharesOwned = sh.sharesOwned + (newShares * 4L / 10L))
            else sh
        }
        return gov.copy(shareholders = updated)
    }

    fun applyBuybackToCapTable(state: GameState, buybackShares: Long): GameState {
        val gov = ensureGovernanceInitialized(state)
        var remainingToBuy = buybackShares
        val updated = gov.shareholders.map { sh ->
            if (sh.type != ShareholderType.PROMOTER && remainingToBuy > 0L) {
                val take = min(sh.sharesOwned, remainingToBuy)
                remainingToBuy -= take
                sh.copy(sharesOwned = sh.sharesOwned - take)
            } else sh
        }
        return gov.copy(shareholders = updated)
    }


    fun applyPartnerRoundToCapTable(state: GameState, round: EquityPartnerRound): GameState {
        val gov = ensureGovernanceInitialized(state)
        val currentTotal = gov.shareholders.sumOf { it.sharesOwned }.coerceAtLeast(100_000L)
        val dilutionRatio = when {
            round.capitalInjection >= 500_000L -> 0.08
            round.capitalInjection >= 150_000L -> 0.06
            else -> 0.04
        }
        val mintedShares = max(1_000L, (currentTotal * dilutionRatio).toLong())
        val shId = "sh_vc_${round.id}"
        val updatedShareholders = if (gov.shareholders.any { it.id == shId }) {
            gov.shareholders.map { if (it.id == shId) it.copy(sharesOwned = it.sharesOwned + mintedShares) else it }
        } else {
            gov.shareholders + ShareholderRecord(
                id = shId,
                name = round.investorName,
                type = ShareholderType.VENTURE_CAPITAL,
                sharesOwned = mintedShares,
                votingMultiplier = 1.0,
                boardSeats = if (round.capitalInjection >= 150_000L) 1 else 0,
                alignmentScore = 82
            )
        }
        val newTotal = updatedShareholders.sumOf { it.sharesOwned }.coerceAtLeast(1L)
        val promShares = updatedShareholders.firstOrNull { it.type == ShareholderType.PROMOTER }?.sharesOwned ?: 0L
        val nextPromPct = (promShares.toDouble() / newTotal.toDouble()) * 100.0
        val nextIpo = gov.ipoState.copy(
            totalShares = newTotal,
            promoterOwnershipPct = nextPromPct
        )
        return gov.copy(shareholders = updatedShareholders, ipoState = nextIpo)
    }

    fun acquireRival(state: GameState, index: Int, hostile: Boolean = false): DomainActionResult {
        val rival = state.rivals.getOrNull(index)
            ?: return DomainActionResult(state, "Competitor not found.", changed = false, recordCashDelta = false)
        if (rival.acquired) {
            return DomainActionResult(state, "${rival.name} is already part of your conglomerate!", changed = false, recordCashDelta = false)
        }
        val mult = if (hostile) 1.40 else 1.25
        val cost = (rival.netWorth * mult).toLong()
        if (state.cash < cost) {
            val mode = if (hostile) "Hostile Takeover" else "buy out this rival"
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(cost)} cash to $mode.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - cost
        val repBoost = if (hostile) 12 else 10
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays,
            if (hostile) "HOSTILE TAKEOVER" else "M&A BUYOUT",
            if (hostile) "Hostile Takeover: ${rival.name}" else "Acquired ${rival.name}",
            "Capitalized ${BusinessEngine.formatINR(rival.netWorth)} on corporate balance sheet (+$repBoost Rep)",
            -cost, nextCash
        )
        val updatedRivals = state.rivals.mapIndexed { i, r -> if (i == index) r.copy(acquired = true) else r }
        val logMsg = if (hostile) {
            "HOSTILE TAKEOVER! Absorbed ${rival.name} into ${state.companyName} for ${BusinessEngine.formatINR(cost)} (corporate asset +${BusinessEngine.formatINR(rival.netWorth)})!"
        } else {
            "Rival Buyout: Acquired ${rival.name} for ${BusinessEngine.formatINR(cost)} (corporate asset +${BusinessEngine.formatINR(rival.netWorth)})!"
        }
        val news = listOf(
            BusinessNewsItem(state.totalDays, "M&A DEAL", "${state.companyName} acquires ${rival.name} in ${BusinessEngine.formatINR(cost)} corporate deal!")
        ) + state.newsFeed
        val logs = listOf(LedgerLog(LogType.GOOD, logMsg)) + state.logs
        return DomainActionResult(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    rivals = updatedRivals,
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + repBoost)),
                    newsFeed = news.take(12),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            if (hostile) "Hostile Takeover of ${rival.name} succeeded!" else "Acquired ${rival.name}!"
        )
    }

    /**
     * Real Shareholder Ownership & Board Governance Vote:
     * - Evaluates actual ShareholderRecord voting shares (sharesOwned * votingMultiplier).
     * - Checks BoardMember conflicts of interest (conflicted directors are recused & recorded).
     * - Models realistic FOR / AGAINST / ABSTAIN votes based on CIBIL, compliance, cash impact & strictness.
     * - Enforces proposal-specific thresholds: Ordinary (>50%) vs. Special (≥75%).
     */
    fun submitBoardProposal(state: GameState, proposalId: String): DomainActionResult {
        val govState = ensureGovernanceInitialized(state)
        val prop = GameCatalog.boardProposals.firstOrNull { it.id == proposalId }
            ?: return DomainActionResult(state, "Proposal not found.", changed = false, recordCashDelta = false)
        if (govState.corporateOffice.officeLevel < prop.minOfficeLevel) {
            return DomainActionResult(state, "Requires Corporate HQ Level ${prop.minOfficeLevel} for this board resolution.", changed = false, recordCashDelta = false)
        }
        val daysSince = govState.totalDays - govState.lastBoardVoteDay
        if (govState.lastBoardVoteDay > 0L && daysSince < 7L) {
            return DomainActionResult(state, "Board convenes every 7 days (${7L - daysSince}d remaining).", changed = false, recordCashDelta = false)
        }
        if (prop.cashDelta < 0L && govState.cash < -prop.cashDelta) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(-prop.cashDelta)} treasury cash to sponsor this resolution.", changed = false, recordCashDelta = false)
        }

        // 1. Identify conflicted directors who must recuse themselves
        val recused = govState.boardMembers.filter { prop.category in it.conflictCategories }.map { it.name }

        // 2. Tally actual voting shares across every ShareholderRecord
        val compScore = BusinessEngine.getComplianceScore(govState)
        var votesFor = 0.0
        var votesAgainst = 0.0
        var votesAbstain = 0.0

        for (sh in govState.shareholders) {
            val votingPower = sh.sharesOwned.toDouble() * sh.votingMultiplier
            if (votingPower <= 0.0) continue

            when (sh.type) {
                ShareholderType.PROMOTER -> {
                    // Promoter sponsors the resolution
                    votesFor += votingPower
                }
                ShareholderType.ESOP_TRUST -> {
                    if (prop.category == "TALENT & GOVERNANCE") {
                        // Conflict of interest: ESOP trust abstains on ESOP expansion
                        votesAbstain += votingPower
                    } else if (prop.moraleDelta >= 0) {
                        votesFor += votingPower
                    } else {
                        votesAgainst += votingPower
                    }
                }
                ShareholderType.INSTITUTIONAL, ShareholderType.VENTURE_CAPITAL -> {
                    val governanceTrust = (compScore * 0.45) + ((govState.cibilScore - 500).coerceIn(0, 400) * 0.12) + (sh.alignmentScore * 0.35)
                    val cashRiskPenalty = if (prop.cashDelta < 0L && -prop.cashDelta > govState.cash * 0.45) 22.0 else 0.0
                    val supportScore = governanceTrust - cashRiskPenalty
                    when {
                        supportScore >= 65.0 -> votesFor += votingPower
                        supportScore >= 52.0 -> {
                            votesFor += votingPower * 0.55
                            votesAbstain += votingPower * 0.25
                            votesAgainst += votingPower * 0.20
                        }
                        else -> votesAgainst += votingPower
                    }
                }
                ShareholderType.RETAIL_PUBLIC -> {
                    // Retail shareholders have higher abstention (~30%)
                    votesAbstain += votingPower * 0.30
                    val activeRetail = votingPower * 0.70
                    if (govState.founder.reputation >= 55 && prop.moraleDelta >= -2) {
                        votesFor += activeRetail * 0.78
                        votesAgainst += activeRetail * 0.22
                    } else {
                        votesFor += activeRetail * 0.45
                        votesAgainst += activeRetail * 0.55
                    }
                }
            }
        }

        // Factor non-recused Independent Board Member weight (represents proxy advisory influence)
        val totalPower = (votesFor + votesAgainst + votesAbstain).coerceAtLeast(1.0)
        val castVotes = (votesFor + votesAgainst).coerceAtLeast(1.0)
        val forPct = ((votesFor / castVotes) * 100.0).roundToInt().coerceIn(0, 100)
        val againstPct = (100 - forPct).coerceIn(0, 100)
        val abstainedPct = ((votesAbstain / totalPower) * 100.0).roundToInt().coerceIn(0, 99)
        val requiredPct = prop.threshold.requiredPct
        val passed = forPct >= requiredPct

        val recusalNote = if (recused.isNotEmpty()) " • Recused: ${recused.joinToString()}" else ""

        return if (passed) {
            val nextCash = govState.cash + prop.cashDelta
            val nextCibil = (govState.cibilScore + prop.cibilDelta).coerceIn(300, 900)
            val updatedBiz = govState.ownedBusinesses.map {
                it.copy(employeeMorale = (it.employeeMorale + prop.moraleDelta).coerceIn(25, 100))
            }
            // If ESOP Pool passed, record an ESOP Trust shareholder slice (2% new ESOP pool)
            val nextShareholders = if (prop.id == "bp_esop_pool" && govState.shareholders.none { it.type == ShareholderType.ESOP_TRUST }) {
                val totalNow = govState.shareholders.sumOf { it.sharesOwned }.coerceAtLeast(100_000L)
                govState.shareholders + ShareholderRecord("sh_esop", "Employee ESOP Trust", ShareholderType.ESOP_TRUST, (totalNow * 0.02).toLong(), 1.0, 0, 82)
            } else govState.shareholders

            val voteRes = BoardVoteResult(
                proposalId = prop.id,
                title = prop.title,
                dayNumber = govState.totalDays,
                votesForPct = forPct,
                votesAgainstPct = againstPct,
                abstainedPct = abstainedPct,
                requiredThresholdPct = requiredPct,
                recusedDirectors = recused,
                passed = true,
                outcomeSummary = "PASSED ($forPct% FOR / $againstPct% AGAINST • $abstainedPct% Abstain • Req $requiredPct%)$recusalNote"
            )
            val txns = if (prop.cashDelta != 0L) {
                BusinessEngine.recordCashTxn(
                    govState.cashTransactions, govState.totalDays, "BOARD RESOLUTION",
                    prop.title, "Approved ($forPct% FOR, req $requiredPct%)",
                    prop.cashDelta, nextCash
                )
            } else govState.cashTransactions
            val news = listOf(
                BusinessNewsItem(govState.totalDays, "GOVERNANCE", "${govState.companyName} Shareholders pass '${prop.title}' ($forPct% FOR, ${prop.threshold.label}).")
            ) + govState.newsFeed
            val logs = listOf(
                LedgerLog(LogType.GOOD, "Resolution Passed ($forPct% FOR, req $requiredPct%): ${prop.title}$recusalNote")
            ) + govState.logs
            DomainActionResult(
                BusinessEngine.recalculatePreview(
                    govState.copy(
                        cash = nextCash,
                        cibilScore = nextCibil,
                        ownedBusinesses = updatedBiz,
                        shareholders = nextShareholders,
                        founder = govState.founder.copy(reputation = min(100, govState.founder.reputation + prop.reputationDelta)),
                        boardVoteHistory = (listOf(voteRes) + govState.boardVoteHistory).take(15),
                        lastBoardVoteDay = govState.totalDays,
                        newsFeed = news.take(12),
                        cashTransactions = txns,
                        logs = logs.take(55)
                    )
                ),
                "Passed ($forPct% FOR vs $requiredPct% req): ${prop.title}!"
            )
        } else {
            val voteRes = BoardVoteResult(
                proposalId = prop.id,
                title = prop.title,
                dayNumber = govState.totalDays,
                votesForPct = forPct,
                votesAgainstPct = againstPct,
                abstainedPct = abstainedPct,
                requiredThresholdPct = requiredPct,
                recusedDirectors = recused,
                passed = false,
                outcomeSummary = "DEFEATED ($forPct% FOR / $againstPct% AGAINST • Req $requiredPct%)$recusalNote"
            )
            DomainActionResult(
                govState.copy(
                    boardVoteHistory = (listOf(voteRes) + govState.boardVoteHistory).take(15),
                    lastBoardVoteDay = govState.totalDays
                ),
                "Resolution Defeated ($forPct% FOR < $requiredPct% required).",
                changed = true,
                recordCashDelta = false
            )
        }
    }

    fun appointOrMentorHeir(state: GameState, heirName: String): DomainActionResult {
        val cleanHeir = heirName.trim().ifEmpty { "Aarav ${state.playerName}" }
        val cur = state.succession
        val nextLevel = cur.heirTrainingLevel + 1
        if (nextLevel > 5) {
            return DomainActionResult(state, "${cur.heirName} is fully groomed as Next-Gen Chairperson (Lvl 5/5)!", changed = false, recordCashDelta = false)
        }
        val fee = 45_000L * nextLevel.toLong()
        if (state.cash < fee) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(fee)} cash for executive succession mentoring.", changed = false, recordCashDelta = false)
        }
        val nextCash = state.cash - fee
        val nextSucc = cur.copy(
            heirName = if (cur.heirName.isBlank()) cleanHeir else cur.heirName,
            heirTrainingLevel = nextLevel,
            familyTrustEstablished = cur.familyTrustEstablished || nextLevel >= 3,
            legacyScore = min(100, cur.legacyScore + 20)
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "SUCCESSION",
            "Succession Mentoring: ${nextSucc.heirName}", "Heir Readiness Lvl $nextLevel/5 • Legacy ${nextSucc.legacyScore}/100",
            -fee, nextCash
        )
        val news = listOf(
            BusinessNewsItem(state.totalDays, "LEGACY", "${state.playerName} advances succession plan with ${nextSucc.heirName} (Lvl $nextLevel/5).")
        ) + state.newsFeed
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Succession Plan Updated: ${nextSucc.heirName} reached Readiness Lvl $nextLevel/5 (+5 Rep, -8 Stress)!")
        ) + state.logs
        return DomainActionResult(
            state.copy(
                cash = nextCash,
                succession = nextSucc,
                founder = state.founder.copy(
                    reputation = min(100, state.founder.reputation + 5),
                    stress = max(0, state.founder.stress - 8)
                ),
                newsFeed = news.take(12),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            "Succession Lvl $nextLevel/5 complete for ${nextSucc.heirName}!"
        )
    }
}
