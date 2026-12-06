package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object CorporateManager {

    fun submitBoardProposal(state: GameState, proposalId: String): DomainActionResult {
        val prop = GameCatalog.boardProposals.firstOrNull { it.id == proposalId }
            ?: return DomainActionResult(state, "Proposal not found.", changed = false, recordCashDelta = false)
        if (state.corporateOffice.officeLevel < prop.minOfficeLevel) {
            return DomainActionResult(state, "Requires Corporate HQ Level ${prop.minOfficeLevel} for this board resolution.", changed = false, recordCashDelta = false)
        }
        val daysSince = state.totalDays - state.lastBoardVoteDay
        if (state.lastBoardVoteDay > 0L && daysSince < 7L) {
            return DomainActionResult(state, "Board convenes every 7 days (${7L - daysSince}d remaining).", changed = false, recordCashDelta = false)
        }
        if (prop.cashDelta < 0L && state.cash < -prop.cashDelta) {
            return DomainActionResult(state, "Need ${BusinessEngine.formatINR(-prop.cashDelta)} treasury cash to sponsor this resolution.", changed = false, recordCashDelta = false)
        }

        // Compute weighted shareholder + executive board vote %
        val promoterWeight = (state.ipoState.promoterOwnershipPct * 0.55).coerceIn(25.0, 55.0)
        val avgExecLoyalty = if (state.hiredExecutiveIds.isEmpty()) 75.0 else {
            state.hiredExecutiveIds.map { state.executiveProfiles[it]?.loyaltyScore ?: 78 }.average()
        }
        val execWeight = (avgExecLoyalty / 100.0) * 25.0
        val instAlignment = if (state.cibilScore >= 720 && state.founder.reputation >= 55) 16.0 else 6.0
        val votesForPct = (promoterWeight + execWeight + instAlignment).roundToInt().coerceIn(30, 98)
        val passed = votesForPct >= 51

        return if (passed) {
            val nextCash = state.cash + prop.cashDelta
            val nextCibil = (state.cibilScore + prop.cibilDelta).coerceIn(300, 900)
            val updatedBiz = state.ownedBusinesses.map {
                it.copy(employeeMorale = (it.employeeMorale + prop.moraleDelta).coerceIn(25, 100))
            }
            val voteRes = BoardVoteResult(
                proposalId = prop.id,
                title = prop.title,
                dayNumber = state.totalDays,
                votesForPct = votesForPct,
                passed = true,
                outcomeSummary = "PASSED ($votesForPct% FOR) • Rep +${prop.reputationDelta}, CIBIL +${prop.cibilDelta}"
            )
            val txns = if (prop.cashDelta != 0L) {
                BusinessEngine.recordCashTxn(
                    state.cashTransactions, state.totalDays, "BOARD RESOLUTION",
                    prop.title, "Approved with $votesForPct% board majority",
                    prop.cashDelta, nextCash
                )
            } else {
                state.cashTransactions
            }
            val news = listOf(
                BusinessNewsItem(state.totalDays, "GOVERNANCE", "${state.companyName} Board passes '${prop.title}' ($votesForPct% majority).")
            ) + state.newsFeed
            val logs = listOf(
                LedgerLog(LogType.GOOD, "Board Resolution Passed ($votesForPct%): ${prop.title}.")
            ) + state.logs
            DomainActionResult(
                BusinessEngine.recalculatePreview(
                    state.copy(
                        cash = nextCash,
                        cibilScore = nextCibil,
                        ownedBusinesses = updatedBiz,
                        founder = state.founder.copy(reputation = min(100, state.founder.reputation + prop.reputationDelta)),
                        boardVoteHistory = (listOf(voteRes) + state.boardVoteHistory).take(12),
                        lastBoardVoteDay = state.totalDays,
                        newsFeed = news.take(12),
                        cashTransactions = txns,
                        logs = logs.take(55)
                    )
                ),
                "Board Passed '${prop.title}' ($votesForPct% FOR)!"
            )
        } else {
            val voteRes = BoardVoteResult(
                proposalId = prop.id,
                title = prop.title,
                dayNumber = state.totalDays,
                votesForPct = votesForPct,
                passed = false,
                outcomeSummary = "REJECTED ($votesForPct% FOR) • Improve executive loyalty or CIBIL to pass."
            )
            DomainActionResult(
                state.copy(
                    boardVoteHistory = (listOf(voteRes) + state.boardVoteHistory).take(12),
                    lastBoardVoteDay = state.totalDays
                ),
                "Board Rejected '${prop.title}' ($votesForPct% FOR).",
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
