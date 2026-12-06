package com.dhanush.bharatvyaparpro.viewmodel

import android.app.Application
import android.content.Context
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.dhanush.bharatvyaparpro.data.GameCatalog
import com.dhanush.bharatvyaparpro.engine.AccountingEngine
import com.dhanush.bharatvyaparpro.engine.BusinessEngine
import com.dhanush.bharatvyaparpro.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("bharat_vyapar_pro_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    var isGameStarted by mutableStateOf(false)
        private set

    var hasExistingSave by mutableStateOf(false)
        private set

    var state by mutableStateOf(GameState())
        private set

    var toastMessage by mutableStateOf<String?>(null)
        private set

    var lastCashDelta by mutableLongStateOf(0L)
        private set

    var deltaSequence by mutableIntStateOf(0)
        private set

    private var secondsSinceLastDiskSave = 0

    init {
        hasExistingSave = prefs.contains("saved_state_json") || prefs.contains("saved_state_json_backup")
    }

    fun clearToast() {
        toastMessage = null
    }

    private fun notifyUser(msg: String) {
        toastMessage = msg
    }

    private fun persist(newState: GameState, recordCashDelta: Boolean = true) {
        val evaluated = BusinessEngine.evaluateAchievements(newState)
        val oldCash = state.cash
        val cashDiff = evaluated.cash - oldCash
        if (recordCashDelta && cashDiff != 0L) {
            lastCashDelta = cashDiff
            deltaSequence += 1
        }
        state = evaluated
        val serialized = json.encodeToString(evaluated)
        val prevSave = prefs.getString("saved_state_json", null)
        val editor = prefs.edit().putString("saved_state_json", serialized)
        if (!prevSave.isNullOrBlank()) {
            editor.putString("saved_state_json_backup", prevSave)
        }
        editor.apply()
        hasExistingSave = true
        secondsSinceLastDiskSave = 0
    }

    fun startNewCampaign(
        playerName: String,
        cityName: String,
        companyName: String,
        startCash: Long,
        startDebt: Long,
        starterBizId: String
    ) {
        val tpl = BusinessEngine.getTemplate(starterBizId)
        if (startCash < tpl.setupCost) {
            notifyUser("Need ${BusinessEngine.formatINR(tpl.setupCost)} cash to start ${tpl.name}!")
            return
        }
        val created = BusinessEngine.createNewGame(
            playerName = playerName,
            cityName = cityName,
            companyName = companyName,
            startCash = startCash,
            startDebt = startDebt,
            starterBizId = starterBizId
        )
        persist(created, recordCashDelta = false)
        isGameStarted = true
    }

    fun continueSavedCampaign() {
        val raw = prefs.getString("saved_state_json", null)
            ?: prefs.getString("saved_state_json_backup", null)
            ?: return
        runCatching {
            val loaded = runCatching { json.decodeFromString<GameState>(raw) }
                .getOrElse {
                    val backup = prefs.getString("saved_state_json_backup", null) ?: throw it
                    json.decodeFromString<GameState>(backup)
                }
            val migrated = BusinessEngine.migrateSave(loaded)
            val recalculated = BusinessEngine.recalculatePreview(migrated)
            val synced = BusinessEngine.syncRealTime(
                state = recalculated,
                nowMillis = System.currentTimeMillis(),
                isResume = true
            )
            persist(synced, recordCashDelta = true)
            isGameStarted = true
            if (synced.totalDays > loaded.totalDays) {
                val gained = synced.totalDays - loaded.totalDays
                notifyUser("Welcome back! $gained game day(s) ran while you were away.")
            } else {
                notifyUser("Saved business loaded!")
            }
        }.onFailure {
            notifyUser("Could not load saved game.")
        }
    }

    fun tickLiveClock() {
        if (!isGameStarted || !state.isLiveClockRunning) return
        val prevDays = state.totalDays
        val synced = BusinessEngine.syncRealTime(
            state = state,
            nowMillis = System.currentTimeMillis(),
            isResume = false
        )
        if (synced.totalDays > prevDays) {
            persist(synced, recordCashDelta = true)
            notifyUser("Day ${synced.totalDays} started! Daily accounts settled.")
        } else {
            state = synced
            secondsSinceLastDiskSave += 1
            if (secondsSinceLastDiskSave >= 15) {
                val serialized = json.encodeToString(synced)
                prefs.edit().putString("saved_state_json", serialized).apply()
                secondsSinceLastDiskSave = 0
            }
        }
    }

    fun onAppResumed() {
        if (!isGameStarted) return
        val prevDays = state.totalDays
        val synced = BusinessEngine.syncRealTime(
            state = state,
            nowMillis = System.currentTimeMillis(),
            isResume = true
        )
        if (synced.totalDays > prevDays) {
            persist(synced, recordCashDelta = true)
        } else {
            state = synced
        }
    }

    fun onAppPaused() {
        if (!isGameStarted) return
        val stamped = state.copy(lastTickEpochMillis = System.currentTimeMillis())
        state = stamped
        val serialized = json.encodeToString(stamped)
        prefs.edit().putString("saved_state_json", serialized).apply()
    }

    fun toggleLiveClock() {
        val nextRunning = !state.isLiveClockRunning
        val updated = state.copy(
            isLiveClockRunning = nextRunning,
            lastTickEpochMillis = System.currentTimeMillis()
        )
        persist(updated, recordCashDelta = false)
        notifyUser(if (nextRunning) "Live Clock Resumed (2h real = 1 game day)" else "Live Clock Paused")
    }

    fun advanceDay() {
        if (state.activeEvent != null) {
            notifyUser("Please choose an option on the decision card first!")
            return
        }
        val next = BusinessEngine.advanceDays(state, 1, reportTitle = null)
        persist(next, recordCashDelta = true)
        notifyUser("Day ${next.totalDays} complete!")
    }

    fun advanceWeek() {
        if (state.activeEvent != null) {
            notifyUser("Please choose an option on the decision card first!")
            return
        }
        val next = BusinessEngine.advanceWeek(state)
        persist(next, recordCashDelta = true)
        notifyUser("Advanced 1 Week (7 Days) → Day ${next.totalDays}!")
    }

    fun advanceMonth() {
        if (state.activeEvent != null) {
            notifyUser("Please choose an option on the decision card first!")
            return
        }
        val next = BusinessEngine.advanceMonth(state)
        persist(next, recordCashDelta = true)
        notifyUser("Advanced 1 Month (30 Days) → Day ${next.totalDays}!")
    }

    fun dismissTimeJumpReport() {
        persist(state.copy(lastTimeJumpReport = null), recordCashDelta = false)
    }

    fun dismissAchievementBanner() {
        persist(state.copy(latestUnlockedAchievement = null), recordCashDelta = false)
    }

    fun claimCurrentGoal() {
        val goalStatus = BusinessEngine.getCurrentBusinessGoal(state) ?: return
        if (!goalStatus.isReadyToClaim) return
        val goal = goalStatus.goal
        val nextCash = state.cash + goal.cashReward
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "GOAL REWARD",
            "Goal Completed: ${goal.title}", "Claimed milestone cash reward",
            goal.cashReward, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Goal Completed: '${goal.title}' — Claimed +${BusinessEngine.formatINR(goal.cashReward)} reward!")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                completedGoalIds = state.completedGoalIds + goal.id,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Goal Reward: +${BusinessEngine.formatINR(goal.cashReward)}!")
    }

    fun resolveEvent(choiceIndex: Int) {
        val evt = state.activeEvent ?: return
        val choice = evt.choices.getOrNull(choiceIndex) ?: return

        val updatedBusinesses = state.ownedBusinesses.map { biz ->
            if (biz.id == state.selectedBizId) {
                biz.copy(rating = (biz.rating + choice.ratingDelta).coerceIn(2.50, 5.00))
            } else biz
        }
        val updatedFounder = state.founder.copy(
            stress = (state.founder.stress + choice.stressDelta).coerceIn(0, 100),
            reputation = (state.founder.reputation + choice.reputationDelta).coerceIn(0, 100)
        )
        val nextCibil = (state.cibilScore + choice.cibilDelta).coerceIn(300, 900)
        val cashImpact = choice.cashDelta + choice.profitBoost
        val nextCash = state.cash + cashImpact
        val txns = if (cashImpact != 0L) {
            BusinessEngine.recordCashTxn(
                state.cashTransactions, state.totalDays, "SCENARIO CASH",
                evt.title, choice.label, cashImpact, nextCash
            )
        } else {
            state.cashTransactions
        }
        val logs = listOf(LedgerLog(LogType.GOOD, "Decision [${evt.category}]: ${choice.logText}")) + state.logs
        val next = state.copy(
            cash = nextCash,
            udhaarReceivable = max(0L, state.udhaarReceivable + choice.udhaarDelta),
            cibilScore = nextCibil,
            loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
            ownedBusinesses = updatedBusinesses,
            founder = updatedFounder,
            activeEvent = null,
            activeEventSituationLabel = "",
            cashTransactions = txns,
            logs = logs.take(55)
        )
        persist(BusinessEngine.recalculatePreview(next), recordCashDelta = true)
    }

    fun consultAdvisorForNewScenario() {
        val currentEvt = state.activeEvent ?: return
        val fee = 1_000L
        if (state.cash < fee) {
            notifyUser("Need ₹1,000 cash to consult your business advisor.")
            return
        }
        val nextCash = state.cash - fee
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "ADVISOR FEE",
            "Business Advisor Reroll", "Requested alternative situation-matched option",
            -fee, nextCash
        )
        val situations = BusinessEngine.detectActiveSituations(state)
        val excludeList = (state.recentEventTitles + currentEvt.title).distinct()
        val (rawPicked, sitLabel) = GameCatalog.pickContextualEvent(
            ownedBizIds = state.ownedBusinesses.map { it.id },
            netWorth = BusinessEngine.getNetWorth(state),
            activeSituations = situations,
            recentTitles = excludeList
        )
        val adapted = BusinessEngine.adaptScenarioToState(rawPicked, state.copy(cash = nextCash))
        val logs = listOf(
            LedgerLog(LogType.WARN, "Advisor Consulted (₹1,000): Evaluated new business option '${adapted.title}'.")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                activeEvent = adapted,
                activeEventSituationLabel = sitLabel,
                recentEventTitles = (listOf(rawPicked.title) + state.recentEventTitles).take(16),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Advisor found a new option!")
    }

    fun selectActiveBusiness(bizId: String) {
        persist(state.copy(selectedBizId = bizId), recordCashDelta = false)
    }

    fun updateBusinessControls(
        priceMult: Float? = null,
        qualityMult: Float? = null,
        marketing: Long? = null,
        udhaarPct: Int? = null
    ) {
        val updated = state.ownedBusinesses.map { biz ->
            if (biz.id == state.selectedBizId) {
                biz.copy(
                    priceMultiplier = priceMult ?: biz.priceMultiplier,
                    qualityMultiplier = qualityMult ?: biz.qualityMultiplier,
                    weeklyMarketing = marketing ?: biz.weeklyMarketing,
                    udhaarPercent = udhaarPct ?: biz.udhaarPercent
                )
            } else biz
        }
        persist(BusinessEngine.recalculatePreview(state.copy(ownedBusinesses = updated)), recordCashDelta = false)
    }

    fun unlockExpansionCity(cityId: String) {
        if (cityId in state.unlockedCities) {
            notifyUser("You already operate in this city!")
            return
        }
        val city = GameCatalog.expansionCities.firstOrNull { it.id == cityId } ?: return
        if (state.cash < city.unlockCost) {
            notifyUser("Need ${BusinessEngine.formatINR(city.unlockCost)} cash to enter ${city.name}!")
            return
        }
        val nextCash = state.cash - city.unlockCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "CITY HUB",
            "Expanded to ${city.name}", "+${city.demandBonusPct}% buyer demand across ventures",
            -city.unlockCost, nextCash
        )
        val logs = listOf(
            LedgerLog(
                LogType.GOOD,
                "City Expansion: Entered ${city.name} (${BusinessEngine.formatINR(city.unlockCost)}) — +${city.demandBonusPct}% daily customers across all businesses!"
            )
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    unlockedCities = state.unlockedCities + cityId,
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 5)),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Expanded into ${city.name}! (+${city.demandBonusPct}% demand)")
    }

    fun buyBusinessUpgrade(upgradeId: String) {
        if (upgradeId in state.unlockedUpgrades) {
            notifyUser("Upgrade already installed!")
            return
        }
        val upg = GameCatalog.businessUpgrades.firstOrNull { it.id == upgradeId } ?: return
        if (state.cash < upg.cost) {
            notifyUser("Need ${BusinessEngine.formatINR(upg.cost)} cash to install ${upg.title}!")
            return
        }
        val nextCash = state.cash - upg.cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "TECH UPGRADE",
            upg.title, upg.benefitBadge,
            -upg.cost, nextCash
        )
        val logs = listOf(
            LedgerLog(
                LogType.GOOD,
                "Tech Upgrade Installed: ${upg.title} (${BusinessEngine.formatINR(upg.cost)}) — ${upg.benefitBadge}!"
            )
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    unlockedUpgrades = state.unlockedUpgrades + upgradeId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Installed ${upg.title}!")
    }

    fun openNewBranch() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        val tpl = BusinessEngine.getTemplate(biz.id)
        val branchCost = (tpl.setupCost * 0.85 * biz.branches).roundToLong()
        if (state.cash < branchCost) {
            notifyUser("Need ${BusinessEngine.formatINR(branchCost)} cash to open Branch #${biz.branches + 1}.")
            return
        }
        val nextCash = state.cash - branchCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "NEW BRANCH",
            "Opened Branch #${biz.branches + 1} (${tpl.name})", "Expanded local branch capacity in ${state.cityName}",
            -branchCost, nextCash
        )
        val updated = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(branches = it.branches + 1) else it
        }
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Opened Branch #${biz.branches + 1} of ${tpl.name} in ${state.cityName} (${BusinessEngine.formatINR(branchCost)})!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedBusinesses = updated,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Branch #${biz.branches + 1} opened!")
    }

    fun startFlashSale() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        if (biz.flashSaleDaysRemaining > 0) {
            notifyUser("Flash Offer is already running!")
            return
        }
        val tpl = BusinessEngine.getTemplate(biz.id)
        val promoCost = max(1_500L, (tpl.setupCost * 0.08).roundToLong())
        if (state.cash < promoCost) {
            notifyUser("Need ${BusinessEngine.formatINR(promoCost)} cash to run a 3-Day Flash Offer.")
            return
        }
        val nextCash = state.cash - promoCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FLASH OFFER",
            "3-Day Promo Offer (${tpl.name})", "+25% customer rush for 3 days",
            -promoCost, nextCash
        )
        val updated = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(flashSaleDaysRemaining = 3) else it
        }
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Started 3-Day Local Flash Offer for ${tpl.name} (${BusinessEngine.formatINR(promoCost)}) — +25% customer rush!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedBusinesses = updated,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("+25% Customer Rush active for 3 days!")
    }

    fun signSupplyContract(contractId: String) {
        val tpl = GameCatalog.contracts.firstOrNull { it.id == contractId } ?: return
        if (state.activeContracts.any { it.templateId == contractId }) {
            notifyUser("This contract is already running!")
            return
        }
        val ownedBiz = state.ownedBusinesses.firstOrNull { it.id == tpl.requiredBizId }
        if (ownedBiz == null) {
            val reqName = BusinessEngine.getTemplate(tpl.requiredBizId).name
            notifyUser("Requires owning $reqName first!")
            return
        }
        if (ownedBiz.rating < tpl.minRating) {
            notifyUser("Need ★ ${tpl.minRating} customer rating first!")
            return
        }
        val compliance = BusinessEngine.getComplianceScore(state)
        if (compliance < tpl.minCompliance) {
            notifyUser("Need ${tpl.minCompliance}% License Compliance first!")
            return
        }
        if (state.cash < tpl.upfrontDeposit) {
            notifyUser("Need ${BusinessEngine.formatINR(tpl.upfrontDeposit)} security deposit!")
            return
        }

        val nextCash = state.cash - tpl.upfrontDeposit
        val txns = if (tpl.upfrontDeposit > 0L) {
            BusinessEngine.recordCashTxn(
                state.cashTransactions, state.totalDays, "CONTRACT DEPOSIT",
                "Deposit: ${tpl.clientName}", "Mobilization deposit for ${tpl.title}",
                -tpl.upfrontDeposit, nextCash
            )
        } else {
            state.cashTransactions
        }

        val active = ActiveContract(
            templateId = tpl.id,
            clientName = tpl.clientName,
            title = tpl.title,
            requiredBizId = tpl.requiredBizId,
            daysRemaining = tpl.durationDays,
            totalDays = tpl.durationDays,
            dailyPayout = tpl.dailyPayout,
            completionBonus = tpl.completionBonus,
            reputationReward = tpl.reputationReward
        )
        val logs = listOf(
            LedgerLog(
                LogType.GOOD,
                "Signed Client Contract: '${tpl.title}' with ${tpl.clientName} (+${BusinessEngine.formatINR(tpl.dailyPayout)}/day for ${tpl.durationDays}d)."
            )
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                activeContracts = state.activeContracts + active,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Contract signed! Earning +${BusinessEngine.formatINR(tpl.dailyPayout)}/day.")
    }

    fun launchIpo(isMainboard: Boolean) {
        if (state.ipoState.isListed) {
            notifyUser("Your company is already listed on the stock exchange!")
            return
        }
        val netWorth = BusinessEngine.getNetWorth(state)
        val minRequiredNw = if (isMainboard) 5_000_000L else 1_500_000L
        val tierName = if (isMainboard) "NSE / BSE Mainboard" else "NSE Emerge SME"
        if (netWorth < minRequiredNw) {
            notifyUser("Need ${BusinessEngine.formatINR(minRequiredNw)} Net Worth for $tierName IPO!")
            return
        }
        val compliance = BusinessEngine.getComplianceScore(state)
        val minComp = if (isMainboard) 75 else 55
        if (compliance < minComp) {
            notifyUser("Need at least $minComp% License Compliance for IPO!")
            return
        }

        val baseSharePrice = max(85.0, (netWorth / 100_000.0) * (if (isMainboard) 1.35 else 1.20))
        val newSharesIssued = 25_000L
        val ipoProceeds = (newSharesIssued * baseSharePrice * 0.96).roundToLong()
        val ticker = BusinessEngine.generateTickerSymbol(state.companyName)
        val nextCash = state.cash + ipoProceeds
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "IPO PROCEEDS",
            "IPO Listing: $ticker ($tierName)", "Net equity raised after 4% issue expense",
            ipoProceeds, nextCash
        )

        val nextIpo = IpoState(
            isListed = true,
            exchangeTier = tierName,
            tickerSymbol = ticker,
            sharePrice = baseSharePrice,
            previousSharePrice = baseSharePrice,
            totalShares = 125_000L,
            promoterOwnershipPct = 80.0
        )
        val nextCibil = (state.cibilScore + 25).coerceIn(300, 900)
        val logs = listOf(
            LedgerLog(
                LogType.GOOD,
                "IPO LISTED! ${state.companyName} ($ticker) joined $tierName @ ${BusinessEngine.formatPrice(baseSharePrice)}/share — Raised +${BusinessEngine.formatINR(ipoProceeds)}!"
            )
        ) + state.logs

        persist(
            state.copy(
                cash = nextCash,
                ipoState = nextIpo,
                cibilScore = nextCibil,
                loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                founder = state.founder.copy(reputation = min(100, state.founder.reputation + 15)),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("IPO Listed ($ticker)! Raised ${BusinessEngine.formatINR(ipoProceeds)}.")
    }

    fun issueSecondaryShares() {
        val ipo = state.ipoState
        if (!ipo.isListed) return
        if (ipo.promoterOwnershipPct <= 52.0) {
            notifyUser("Cannot lower owner stake below 51% control!")
            return
        }
        val newShares = 10_000L
        val raised = (newShares * ipo.sharePrice * 0.97).roundToLong()
        val nextCash = state.cash + raised
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "EQUITY ISSUE",
            "Issued 10,000 Shares (${ipo.tickerSymbol})", "Raised public equity capital",
            raised, nextCash
        )
        val updatedTotal = ipo.totalShares + newShares
        val nextPromoterPct = (ipo.promoterOwnershipPct * ipo.totalShares.toDouble()) / updatedTotal.toDouble()
        val nextIpo = ipo.copy(
            totalShares = updatedTotal,
            promoterOwnershipPct = nextPromoterPct,
            previousSharePrice = ipo.sharePrice,
            sharePrice = ipo.sharePrice * 0.96
        )
        val logs = listOf(
            LedgerLog(LogType.WARN, "Issued New Shares (${ipo.tickerSymbol}): Raised +${BusinessEngine.formatINR(raised)} fresh cash.")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                ipoState = nextIpo,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Raised ${BusinessEngine.formatINR(raised)} from new shares!")
    }

    fun buyBackShares() {
        val ipo = state.ipoState
        if (!ipo.isListed) return
        if (ipo.promoterOwnershipPct >= 90.0) {
            notifyUser("Maximum owner holding (90%) reached!")
            return
        }
        val buybackShares = 5_000L
        val cost = (buybackShares * ipo.sharePrice).roundToLong()
        if (state.cash < cost) {
            notifyUser("Need ${BusinessEngine.formatINR(cost)} cash to buy back shares!")
            return
        }
        val nextCash = state.cash - cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "SHARE BUYBACK",
            "Bought Back 5,000 Shares (${ipo.tickerSymbol})", "Increased owner stake & share price +5%",
            -cost, nextCash
        )
        val updatedTotal = max(50_000L, ipo.totalShares - buybackShares)
        val nextPromoterPct = min(90.0, (ipo.promoterOwnershipPct * ipo.totalShares.toDouble()) / updatedTotal.toDouble())
        val nextIpo = ipo.copy(
            totalShares = updatedTotal,
            promoterOwnershipPct = nextPromoterPct,
            previousSharePrice = ipo.sharePrice,
            sharePrice = ipo.sharePrice * 1.05
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Share Buyback (${ipo.tickerSymbol}): Bought back 5,000 shares for ${BusinessEngine.formatINR(cost)} — Share price up +5%!")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                ipoState = nextIpo,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Share buyback done! Share price +5%.")
    }

    fun buyTreasuryStock(symbol: String, spendBudget: Long = 25_000L) {
        val price = BusinessEngine.getStockPrice(state, symbol)
        val qty = (spendBudget / price).toInt()
        if (qty <= 0) {
            notifyUser("Not enough budget for 1 share.")
            return
        }
        val totalCost = (qty * price).roundToLong()
        if (state.cash < totalCost) {
            notifyUser("Need ${BusinessEngine.formatINR(totalCost)} bank cash.")
            return
        }
        val nextCash = state.cash - totalCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "STOCK BUY",
            "Bought $qty $symbol @ ${BusinessEngine.formatPrice(price)}", "Company treasury stock investment",
            -totalCost, nextCash
        )
        val existing = state.treasuryHoldings.firstOrNull { it.symbol == symbol }
        val updatedHoldings = if (existing == null) {
            state.treasuryHoldings + TreasuryHolding(symbol = symbol, shares = qty, avgBuyPrice = price)
        } else {
            val newShares = existing.shares + qty
            val newAvg = ((existing.shares * existing.avgBuyPrice) + (qty * price)) / newShares.toDouble()
            state.treasuryHoldings.map {
                if (it.symbol == symbol) it.copy(shares = newShares, avgBuyPrice = newAvg) else it
            }
        }
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Stock Investment: Bought $qty shares of $symbol @ ${BusinessEngine.formatPrice(price)} (${BusinessEngine.formatINR(totalCost)}).")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                treasuryHoldings = updatedHoldings,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Bought $qty $symbol shares!")
    }

    fun sellTreasuryStock(symbol: String) {
        val existing = state.treasuryHoldings.firstOrNull { it.symbol == symbol } ?: return
        if (existing.shares <= 0) return
        val price = BusinessEngine.getStockPrice(state, symbol)
        val proceeds = (existing.shares * price).roundToLong()
        val nextCash = state.cash + proceeds
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "STOCK SELL",
            "Sold ${existing.shares} $symbol @ ${BusinessEngine.formatPrice(price)}", "Booked treasury stock sale proceeds",
            proceeds, nextCash
        )
        val updatedHoldings = state.treasuryHoldings.filterNot { it.symbol == symbol }
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Stock Sale: Sold ${existing.shares} shares of $symbol for ${BusinessEngine.formatINR(proceeds)}.")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                treasuryHoldings = updatedHoldings,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Sold $symbol shares for ${BusinessEngine.formatINR(proceeds)}!")
    }

    fun collectUdhaarManually() {
        if (state.udhaarReceivable <= 0L) {
            notifyUser("No pending customer Udhaar to collect.")
            return
        }
        val recovered = min(state.udhaarReceivable, max(500L, (state.udhaarReceivable * 0.45).roundToLong()))
        val nextCash = state.cash + recovered
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "UDHAAR FOLLOW-UP",
            "Collected Customer Udhaar", "Followed up pending Khata receivables into bank",
            recovered, nextCash
        )
        val logs = listOf(LedgerLog(LogType.GOOD, "Collected ${BusinessEngine.formatINR(recovered)} pending Udhaar into bank cash.")) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                udhaarReceivable = state.udhaarReceivable - recovered,
                founder = state.founder.copy(stress = min(100, state.founder.stress + 3)),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Collected ${BusinessEngine.formatINR(recovered)} in cash/UPI!")
    }


    fun runAuditCheck(isDeepCaAudit: Boolean) {
        if (state.totalDays - state.lastAuditDay < 2L) {
            notifyUser("Wait at least 2 game days between audit reviews.")
            return
        }
        val fee = if (isDeepCaAudit) 4_500L else 1_500L
        if (state.cash < fee) {
            notifyUser("Need ${BusinessEngine.formatINR(fee)} cash to run this audit.")
            return
        }
        val readiness = BusinessEngine.getAuditReadinessScore(state)
        val passChance = (readiness / 100.0).coerceIn(0.25, 0.94)
        val passed = kotlin.random.Random.nextDouble() < passChance

        var nextCash = state.cash - fee
        var txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "AUDIT FEE",
            if (isDeepCaAudit) "Chartered Accountant (CA) Audit" else "Internal Books & GST Check",
            if (isDeepCaAudit) "Full GST, stock & khata verification" else "Quick internal ledger check",
            -fee, nextCash
        )

        var nextUdhaar = state.udhaarReceivable
        var cibilDelta = 0
        var repDelta = 0
        val title: String
        val summary: String

        if (passed) {
            if (isDeepCaAudit) {
                val itcRefund = 6_500L
                nextCash += itcRefund
                txns = BusinessEngine.recordCashTxn(
                    txns, state.totalDays, "GST ITC REFUND",
                    "CA Audit Unblocked GST Credit", "Recovered input tax & clean filing bonus",
                    itcRefund, nextCash
                )
                cibilDelta = 7
                repDelta = 5
                title = "Clean CA Audit — ITC Refund & +7 CIBIL"
                summary = "Zero discrepancies found. Recovered +₹6,500 GST credit, boosted CIBIL +7, and raised reputation +5."
            } else {
                val recovered = kotlin.math.min(nextUdhaar, (nextUdhaar * 0.15).toLong())
                if (recovered > 0L) {
                    nextUdhaar -= recovered
                    nextCash += recovered
                    txns = BusinessEngine.recordCashTxn(
                        txns, state.totalDays, "KHATA AUDIT",
                        "Audit Cleared Overdue Khata", "Collected ${BusinessEngine.formatINR(recovered)} overdue customer credit",
                        recovered, nextCash
                    )
                }
                cibilDelta = 4
                repDelta = 2
                title = "Internal Check Passed — Books Clean (+4 CIBIL)"
                summary = if (recovered > 0L) {
                    "Books matched cleanly and recovered ${BusinessEngine.formatINR(recovered)} pending Udhaar (+4 CIBIL)."
                } else {
                    "All daily cash, stock, and GST entries matched cleanly (+4 CIBIL)."
                }
            }
        } else {
            val penalty = if (isDeepCaAudit) 9_000L else 4_500L
            nextCash -= penalty
            txns = BusinessEngine.recordCashTxn(
                txns, state.totalDays, "AUDIT NOTICE",
                if (isDeepCaAudit) "CA Audit Mismatch Adjustment" else "Ledger & Billing Gap Fine",
                "Corrected unrecorded cash/stock gap & compliance notice",
                -penalty, nextCash
            )
            cibilDelta = if (isDeepCaAudit) -6 else -4
            repDelta = -3
            title = "Audit Discrepancy Found (${BusinessEngine.formatINR(penalty)} Cost)"
            summary = "Found mismatch in stock/Udhaar/GST records. Paid ${BusinessEngine.formatINR(penalty)} adjustment; hire an Accountant or get licenses to raise readiness."
        }

        val nextCibil = (state.cibilScore + cibilDelta).coerceIn(300, 900)
        val record = AuditRecord(
            id = "aud_${state.totalDays}_${state.auditHistory.size}",
            dayNumber = state.totalDays,
            auditType = if (isDeepCaAudit) "CA & GST AUDIT" else "INTERNAL AUDIT",
            outcomeTitle = title,
            findingsSummary = summary,
            cashImpact = (nextCash - state.cash),
            cibilImpact = cibilDelta,
            complianceImpact = repDelta,
            passed = passed
        )

        val logs = listOf(
            LedgerLog(
                if (passed) LogType.GOOD else LogType.WARN,
                "Audit [Day ${state.totalDays}]: $title — $summary"
            )
        ) + state.logs

        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    udhaarReceivable = nextUdhaar,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    lastAuditDay = state.totalDays,
                    auditHistory = (listOf(record) + state.auditHistory).take(25),
                    cashTransactions = txns,
                    founder = state.founder.copy(
                        reputation = (state.founder.reputation + repDelta).coerceIn(0, 100)
                    ),
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser(title)
    }


    fun bookFixedDeposit(amount: Long, tenureDays: Int) {
        if (amount < 10_000L) {
            notifyUser("Minimum Fixed Deposit amount is ₹10,000.")
            return
        }
        if (state.cash < amount) {
            notifyUser("Need ${BusinessEngine.formatINR(amount)} bank cash to book this FD.")
            return
        }
        val annualRate = if (tenureDays >= 30) 0.0775 else 0.0700
        val rateText = String.format(java.util.Locale.US, "%.2f%%", annualRate * 100.0)
        val fd = FixedDepositAccount(
            id = "fd_${state.totalDays}_${state.fixedDeposits.size}",
            label = "$tenureDays-Day Bank FD ($rateText p.a.)",
            principal = amount,
            annualRate = annualRate,
            startDay = state.totalDays,
            maturityDay = state.totalDays + tenureDays.toLong(),
            weeklyInterestEarned = 0L
        )
        val nextCash = state.cash - amount
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "BANK FD BOOKED",
            "Booked ${BusinessEngine.formatINR(amount)} FD ($tenureDays days)",
            "Earning $rateText p.a. interest until Day ${fd.maturityDay}",
            -amount, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Booked Bank FD of ${BusinessEngine.formatINR(amount)} for $tenureDays days @ $rateText p.a.")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    fixedDeposits = state.fixedDeposits + fd,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Booked ${BusinessEngine.formatINR(amount)} FD @ $rateText!")
    }

    fun breakFixedDepositEarly(fdId: String) {
        val fd = state.fixedDeposits.firstOrNull { it.id == fdId } ?: return
        val penalty = (fd.weeklyInterestEarned * 0.25).roundToLong()
        val payout = max(0L, fd.principal + fd.weeklyInterestEarned - penalty)
        val nextCash = state.cash + payout
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FD PREMATURE",
            "Broke ${fd.label} Early",
            if (penalty > 0L) "Penalty ${BusinessEngine.formatINR(penalty)} on accrued interest" else "Returned principal to bank",
            payout, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.WARN, "Premature FD Withdrawal: Credited ${BusinessEngine.formatINR(payout)} from '${fd.label}'.")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    fixedDeposits = state.fixedDeposits.filterNot { it.id == fdId },
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("FD withdrawn: +${BusinessEngine.formatINR(payout)}")
    }


    fun takeSupplierCredit(offerId: String) {
        val offer = GameCatalog.supplierCreditOffers.firstOrNull { it.id == offerId } ?: return
        if (state.activeSupplierCredits.any { it.id == offerId }) {
            notifyUser("You already have an active credit line from ${offer.supplierName}.")
            return
        }
        val credit = ActiveSupplierCredit(
            id = offer.id,
            supplierName = offer.supplierName,
            principalOwed = offer.creditAmount,
            daysRemaining = offer.dueInDays,
            totalDays = offer.dueInDays,
            earlyDiscountPct = offer.discountIfPaidEarlyPct,
            latePenaltyPct = offer.penaltyLatePct
        )
        val nextCash = state.cash + offer.creditAmount
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "TRADE CREDIT",
            "Supplier Credit: ${offer.supplierName}",
            "Due in ${offer.dueInDays}d • Pay early for ${offer.discountIfPaidEarlyPct}% off",
            offer.creditAmount, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Took ${BusinessEngine.formatINR(offer.creditAmount)} trade credit from ${offer.supplierName} (${offer.dueInDays} days).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    activeSupplierCredits = state.activeSupplierCredits + credit,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Added ${BusinessEngine.formatINR(offer.creditAmount)} supplier credit!")
    }

    fun settleSupplierCreditEarly(creditId: String) {
        val credit = state.activeSupplierCredits.firstOrNull { it.id == creditId } ?: return
        val discount = (credit.principalOwed * (credit.earlyDiscountPct / 100.0)).roundToLong()
        val payAmt = max(0L, credit.principalOwed - discount)
        if (state.cash < payAmt) {
            notifyUser("Need ${BusinessEngine.formatINR(payAmt)} bank cash to settle early.")
            return
        }
        val nextCash = state.cash - payAmt
        val nextCibil = (state.cibilScore + 5).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "EARLY SETTLEMENT",
            "Early Pay: ${credit.supplierName}",
            "Saved ${BusinessEngine.formatINR(discount)} (${credit.earlyDiscountPct}% early discount) • +5 CIBIL",
            -payAmt, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Settled ${credit.supplierName} early for ${BusinessEngine.formatINR(payAmt)} (saved ${BusinessEngine.formatINR(discount)}, +5 CIBIL).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    activeSupplierCredits = state.activeSupplierCredits.filterNot { it.id == creditId },
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Saved ${BusinessEngine.formatINR(discount)} & boosted CIBIL +5!")
    }

    fun toggleInsurancePolicy(policyId: String) {
        val policy = GameCatalog.insurancePolicies.firstOrNull { it.id == policyId } ?: return
        val isActive = policyId in state.activeInsuranceIds
        val updated = if (isActive) state.activeInsuranceIds - policyId else state.activeInsuranceIds + policyId
        val logs = listOf(
            LedgerLog(
                LogType.GOOD,
                if (isActive) "Cancelled ${policy.name}." else "Activated ${policy.name} (${BusinessEngine.formatINR(policy.monthlyPremium)}/30d)."
            )
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    activeInsuranceIds = updated,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = false
        )
        notifyUser(if (isActive) "Policy cancelled" else "Policy active!")
    }


    fun launchFranchisePartner(dealId: String) {
        val deal = GameCatalog.franchiseDeals.firstOrNull { it.id == dealId } ?: return
        if (dealId in state.activeFranchiseIds) {
            notifyUser("This franchise partner is already active.")
            return
        }
        if (state.ownedBusinesses.none { it.id == deal.requiredBizId }) {
            val reqName = BusinessEngine.getTemplate(deal.requiredBizId).name
            notifyUser("Requires owning $reqName first.")
            return
        }
        if (state.founder.reputation < deal.minReputation) {
            notifyUser("Need ${deal.minReputation} Reputation to license this franchise.")
            return
        }
        val nextCash = state.cash + deal.upfrontFee
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FRANCHISE FEE",
            deal.title, "Upfront fee from ${deal.partnerCity} • +${BusinessEngine.formatINR(deal.dailyRoyalty)}/day royalty",
            deal.upfrontFee, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Franchise Signed: '${deal.title}' in ${deal.partnerCity} (+${BusinessEngine.formatINR(deal.upfrontFee)} fee, +${BusinessEngine.formatINR(deal.dailyRoyalty)}/day).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    activeFranchiseIds = state.activeFranchiseIds + dealId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Franchise active! +${BusinessEngine.formatINR(deal.dailyRoyalty)}/day royalty.")
    }

    fun toggleWarehouseTier(whId: String) {
        val wh = GameCatalog.warehouseTiers.firstOrNull { it.id == whId } ?: return
        if (whId in state.unlockedWarehouseIds) {
            notifyUser("${wh.name} is already active.")
            return
        }
        if (state.cash < wh.setupCost) {
            notifyUser("Need ${BusinessEngine.formatINR(wh.setupCost)} bank cash.")
            return
        }
        val nextCash = state.cash - wh.setupCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "WAREHOUSE HUB",
            wh.name, "${wh.capacityTag} • ${BusinessEngine.formatINR(wh.weeklyHoldCost)}/wk holding",
            -wh.setupCost, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Warehouse Unlocked: ${wh.name} (${wh.capacityTag}) for ${BusinessEngine.formatINR(wh.setupCost)}.")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    unlockedWarehouseIds = state.unlockedWarehouseIds + whId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Warehouse active (${wh.capacityTag})!")
    }

    fun toggleWelfareProgram(wId: String) {
        val wp = GameCatalog.staffWelfarePrograms.firstOrNull { it.id == wId } ?: return
        val active = wId in state.activeWelfareIds
        val updated = if (active) state.activeWelfareIds - wId else state.activeWelfareIds + wId
        val logs = listOf(
            LedgerLog(LogType.GOOD, if (active) "Paused ${wp.name}." else "Enabled ${wp.name} (+${wp.capacityGain} capacity, -${wp.stressDropWeekly} stress/wk).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    activeWelfareIds = updated,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = false
        )
        notifyUser(if (active) "Welfare program paused" else "Welfare program active!")
    }

    fun payAdvanceTaxBundle() {
        if (state.totalDays - state.taxTracker.lastAdvanceTaxDay < 14L) {
            notifyUser("Advance Tax filing can be submitted once every 14 game days.")
            return
        }
        val amt = 15_000L
        if (state.cash < amt) {
            notifyUser("Need ₹15,000 cash for Advance Tax installment.")
            return
        }
        val nextCash = state.cash - amt
        val nextCibil = (state.cibilScore + 6).coerceIn(300, 900)
        val nextStreak = state.taxTracker.cleanFilingStreakWeeks + 1
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "ADVANCE TAX",
            "Advance Tax & Clean Filing Bundle", "Streak: $nextStreak • +6 CIBIL & +3 Reputation",
            -amt, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Advance Tax Paid (₹15,000): Clean filing streak #$nextStreak (+6 CIBIL, +3 Reputation).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 3)),
                    taxTracker = TaxComplianceTracker(
                        advanceTaxPaidQuarter = state.taxTracker.advanceTaxPaidQuarter + amt,
                        cleanFilingStreakWeeks = nextStreak,
                        lastAdvanceTaxDay = state.totalDays
                    ),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Advance Tax filed! +6 CIBIL")
    }


    fun fulfillB2bExportOrder(orderId: String) {
        val ord = GameCatalog.b2bExportOrders.firstOrNull { it.id == orderId } ?: return
        if (orderId in state.completedExportOrderIds) {
            notifyUser("You already completed ${ord.buyerTitle}.")
            return
        }
        val nw = BusinessEngine.getNetWorth(state)
        if (nw < ord.minStageNetWorth) {
            notifyUser("Need ${BusinessEngine.formatINR(ord.minStageNetWorth)} Net Worth for this B2B order.")
            return
        }
        val nextCash = state.cash + ord.payoutAmount
        val nextCibil = (state.cibilScore + ord.cibilBonus).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "B2B ORDER PAYOUT",
            ord.buyerTitle, "${ord.corridorTag} • +${ord.cibilBonus} CIBIL & +${ord.repBonus} Rep",
            ord.payoutAmount, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "B2B Order Completed: '${ord.buyerTitle}' credited +${BusinessEngine.formatINR(ord.payoutAmount)} (+${ord.cibilBonus} CIBIL).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + ord.repBonus)),
                    completedExportOrderIds = state.completedExportOrderIds + orderId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("B2B Order paid: +${BusinessEngine.formatINR(ord.payoutAmount)}!")
    }

    fun closeEquityPartnerRound(roundId: String) {
        val rd = GameCatalog.equityPartnerRounds.firstOrNull { it.id == roundId } ?: return
        if (roundId in state.completedPartnerRoundIds) {
            notifyUser("You already closed ${rd.investorName}.")
            return
        }
        val nw = BusinessEngine.getNetWorth(state)
        if (nw < rd.minNetWorth) {
            notifyUser("Need ${BusinessEngine.formatINR(rd.minNetWorth)} Net Worth for ${rd.investorName}.")
            return
        }
        val nextCash = state.cash + rd.capitalInjection
        val nextCibil = (state.cibilScore + rd.cibilBoost).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "PARTNER CAPITAL",
            "Equity Round: ${rd.investorName}", "${rd.focusTag} • +${rd.cibilBoost} CIBIL",
            rd.capitalInjection, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Partner Capital Raised: +${BusinessEngine.formatINR(rd.capitalInjection)} from ${rd.investorName} (-${rd.stressRelief} Stress, +${rd.cibilBoost} CIBIL).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    founder = state.founder.copy(
                        stress = max(0, state.founder.stress - rd.stressRelief),
                        reputation = min(100, state.founder.reputation + 4)
                    ),
                    completedPartnerRoundIds = state.completedPartnerRoundIds + roundId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Raised +${BusinessEngine.formatINR(rd.capitalInjection)} partner capital!")
    }

    fun performDailyRoutineCheckin() {
        val rt = state.routineTracker
        if (rt.lastCheckinDay == state.totalDays) {
            notifyUser("Today's founder check-in is already complete!")
            return
        }
        val bonus = 2_000L
        val nextCash = state.cash + bonus
        val nextStreak = if (rt.lastCheckinDay == state.totalDays - 1L) rt.streakDays + 1 else 1
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "DAILY DISCIPLINE",
            "Founder Morning & Closing Check-In", "Streak: ${nextStreak}d • Reduced stress -3",
            bonus, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Daily Check-In (Streak ${nextStreak}d): +${BusinessEngine.formatINR(bonus)} operational efficiency & -3 Stress.")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    founder = state.founder.copy(stress = max(0, state.founder.stress - 3)),
                    routineTracker = DailyRoutineTracker(
                        lastCheckinDay = state.totalDays,
                        streakDays = nextStreak,
                        totalCheckins = rt.totalCheckins + 1
                    ),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Check-in complete! +${BusinessEngine.formatINR(bonus)} & -3 Stress")
    }

    fun runEquipmentServiceTuneup() {
        val fee = 3_500L
        if (state.cash < fee) {
            notifyUser("Need ₹3,500 cash for equipment servicing.")
            return
        }
        val nextCash = state.cash - fee
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "EQUIPMENT TUNE-UP",
            "Preventive Shop & Machinery Servicing", "Boosted active business rating +0.08 & reduced stress -4",
            -fee, nextCash
        )
        val updatedBiz = state.ownedBusinesses.map { b ->
            if (b.id == state.selectedBizId) b.copy(rating = (b.rating + 0.08).coerceIn(2.50, 5.00)) else b
        }
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Equipment Tune-Up Done: Boosted shop rating +0.08 & cut founder stress -4.")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedBusinesses = updatedBiz,
                    founder = state.founder.copy(stress = max(0, state.founder.stress - 4)),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Shop rating +0.08 & stress -4!")
    }


    fun unlockWorldZone(zoneId: String) {
        if (zoneId in state.unlockedWorldZoneIds) {
            notifyUser("This global hub is already part of your empire!")
            return
        }
        val zone = GameCatalog.worldZones.firstOrNull { it.id == zoneId } ?: return
        if (state.cash < zone.unlockCost) {
            notifyUser("Need ${BusinessEngine.formatINR(zone.unlockCost)} cash to enter ${zone.name}.")
            return
        }
        val nextCash = state.cash - zone.unlockCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "WORLD HUB",
            "Expanded to ${zone.name}", "+${zone.demandBonusPct}% demand & +${BusinessEngine.formatINR(zone.dailyGlobalPayout)}/day",
            -zone.unlockCost, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Global Expansion: Entered ${zone.name} (+${zone.demandBonusPct}% demand, +${BusinessEngine.formatINR(zone.dailyGlobalPayout)}/day).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    unlockedWorldZoneIds = state.unlockedWorldZoneIds + zoneId,
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 6)),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Unlocked ${zone.name}!")
    }

    fun executeEmpireDirective(directiveId: String) {
        if (directiveId in state.completedDirectiveIds) {
            notifyUser("This empire directive is already completed!")
            return
        }
        val dir = GameCatalog.empireDirectives.firstOrNull { it.id == directiveId } ?: return
        val nw = BusinessEngine.getNetWorth(state)
        if (nw < dir.minNetWorth) {
            notifyUser("Need ${BusinessEngine.formatINR(dir.minNetWorth)} Net Worth for this directive.")
            return
        }
        val nextCash = state.cash + dir.cashImpact
        val nextCibil = (state.cibilScore + dir.cibilGain).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "EMPIRE DIRECTIVE",
            dir.title, "+${dir.repGain} Rep & +${dir.cibilGain} CIBIL",
            dir.cashImpact, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Empire Move: '${dir.title}' (+${BusinessEngine.formatINR(dir.cashImpact)} cash, +${dir.repGain} Rep).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + dir.repGain)),
                    completedDirectiveIds = state.completedDirectiveIds + directiveId,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Directive executed! +${BusinessEngine.formatINR(dir.cashImpact)}")
    }

    fun claimWorldNo1Crown() {
        val standing = BusinessEngine.getWorldEmpireStanding(state)
        if (!standing.isWorldNo1) {
            notifyUser("Reach World No. 1 rank first!")
            return
        }
        if (state.worldCrownClaimed) {
            notifyUser("You already hold the World No. 1 Business Mogul crown!")
            return
        }
        val bonus = 5_000_000L
        val nextCash = state.cash + bonus
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "WORLD NO. 1 CROWN",
            "World No. 1 Business Mogul Bonus", "Built a global business empire from the ground up",
            bonus, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "WORLD NO. 1 TYCOON! ${state.playerName} built a global empire with ${state.companyName} (+${BusinessEngine.formatINR(bonus)} bonus)!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    worldCrownClaimed = true,
                    founder = state.founder.copy(reputation = 100),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("World No. 1 Crown Claimed! +${BusinessEngine.formatINR(bonus)}")
    }



    fun upgradeCorporateOffice() {
        val curLvl = state.corporateOffice.officeLevel
        if (curLvl >= 4) {
            notifyUser("Your Global Empire HQ is already at max Level 4!")
            return
        }
        val cost = BusinessEngine.getCorporateOfficeUpgradeCost(curLvl)
        if (state.cash < cost) {
            notifyUser("Need ${BusinessEngine.formatINR(cost)} cash to upgrade Corporate HQ.")
            return
        }
        val nextCash = state.cash - cost
        val nextOffice = state.corporateOffice.copy(officeLevel = curLvl + 1)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "CORPORATE HQ",
            BusinessEngine.getCorporateOfficeTitle(curLvl + 1),
            "Upgraded headquarters & executive capacity",
            -cost, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Corporate HQ Upgraded: ${BusinessEngine.getCorporateOfficeTitle(curLvl + 1)}!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    corporateOffice = nextOffice,
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 5)),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Corporate HQ upgraded to Level ${curLvl + 1}!")
    }

    fun toggleCorporateAutoRepair() {
        if (state.corporateOffice.officeLevel < 1) {
            notifyUser("Build at least Level 1 Corporate Office to enable Auto-Repair.")
            return
        }
        val nextVal = !state.corporateOffice.autoRepairShops
        persist(
            state.copy(corporateOffice = state.corporateOffice.copy(autoRepairShops = nextVal)),
            recordCashDelta = false
        )
        notifyUser(if (nextVal) "Auto-Repair Shops Enabled!" else "Auto-Repair Paused")
    }

    fun holdBoardMeeting() {
        if (state.corporateOffice.officeLevel < 1) {
            notifyUser("Build Level 1 Corporate Office first to hold Board Meetings.")
            return
        }
        val daysSince = state.totalDays - state.corporateOffice.lastBoardMeetingDay
        if (state.corporateOffice.lastBoardMeetingDay > 0L && daysSince < 14L) {
            notifyUser("Next Board Meeting available in ${14L - daysSince} day(s).")
            return
        }
        val bonus = 15_000L * state.corporateOffice.officeLevel.toLong() + (state.hiredExecutiveIds.size * 8_000L)
        val nextCash = state.cash + bonus
        val nextCibil = (state.cibilScore + 5).coerceIn(300, 900)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "BOARD MEETING",
            "Executive Board Review #${state.corporateOffice.boardMeetingsHeld + 1}",
            "Strategic efficiency gain • +5 CIBIL & +4 Rep",
            bonus, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Board Meeting Held: Generated +${BusinessEngine.formatINR(bonus)} efficiency bonus (+5 CIBIL, +4 Rep).")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getEffectiveLoanRate(state.copy(cibilScore = nextCibil)),
                    founder = state.founder.copy(
                        reputation = min(100, state.founder.reputation + 4),
                        stress = max(0, state.founder.stress - 5)
                    ),
                    corporateOffice = state.corporateOffice.copy(
                        boardMeetingsHeld = state.corporateOffice.boardMeetingsHeld + 1,
                        lastBoardMeetingDay = state.totalDays
                    ),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Board Meeting complete! +${BusinessEngine.formatINR(bonus)}")
    }

    fun hireExecutive(roleId: String) {
        if (state.corporateOffice.officeLevel < 1) {
            notifyUser("Build Level 1 Corporate Office before hiring C-Suite Executives.")
            return
        }
        if (roleId in state.hiredExecutiveIds) {
            notifyUser("This executive is already on your leadership team!")
            return
        }
        val role = GameCatalog.executiveRoles.firstOrNull { it.id == roleId } ?: return
        val nw = BusinessEngine.getNetWorth(state)
        if (nw < role.minNetWorth) {
            notifyUser("Need ${BusinessEngine.formatINR(role.minNetWorth)} Net Worth to attract ${role.title}.")
            return
        }
        if (state.cash < role.weeklySalary) {
            notifyUser("Need at least 1 week salary (${BusinessEngine.formatINR(role.weeklySalary)}) in bank.")
            return
        }
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Executive Hired: ${role.title} joined ${state.companyName} (${role.benefitBadge})!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    hiredExecutiveIds = state.hiredExecutiveIds + roleId,
                    executiveProfiles = state.executiveProfiles + (roleId to ExecutiveProfileState(roleId = roleId, skillLevel = 3, loyaltyScore = 80, weeksServed = 0)),
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = false
        )
        notifyUser("Hired ${role.title}!")
    }

    fun releaseExecutive(roleId: String) {
        if (roleId !in state.hiredExecutiveIds) return
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(hiredExecutiveIds = state.hiredExecutiveIds - roleId)
            ),
            recordCashDelta = false
        )
        notifyUser("Executive released.")
    }

    fun buyRealEstate(propertyId: String) {
        if (state.ownedRealEstate.any { it.propertyId == propertyId }) {
            notifyUser("You already own this commercial property!")
            return
        }
        val tpl = GameCatalog.realEstateCatalog.firstOrNull { it.id == propertyId } ?: return
        if (state.cash < tpl.purchaseCost) {
            notifyUser("Need ${BusinessEngine.formatINR(tpl.purchaseCost)} cash to buy ${tpl.name}.")
            return
        }
        val nextCash = state.cash - tpl.purchaseCost
        val owned = OwnedRealEstate(
            propertyId = tpl.id,
            name = tpl.name,
            currentValue = tpl.purchaseCost,
            dailyRentIncome = tpl.dailyRentIncome,
            purchasedDay = state.totalDays
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "REAL ESTATE BUY",
            "Purchased ${tpl.name}", "${tpl.cityTag} • +${BusinessEngine.formatINR(tpl.dailyRentIncome)}/day rent",
            -tpl.purchaseCost, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Real Estate Acquired: ${tpl.name} (${BusinessEngine.formatINR(tpl.purchaseCost)}) — earning +${BusinessEngine.formatINR(tpl.dailyRentIncome)}/day rent!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedRealEstate = state.ownedRealEstate + owned,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Bought ${tpl.name}!")
    }

    fun sellRealEstate(propertyId: String) {
        val owned = state.ownedRealEstate.firstOrNull { it.propertyId == propertyId } ?: return
        val nextCash = state.cash + owned.currentValue
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "REAL ESTATE SELL",
            "Sold ${owned.name}", "Realized appreciated commercial property value",
            owned.currentValue, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Sold Property: ${owned.name} for ${BusinessEngine.formatINR(owned.currentValue)}.")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedRealEstate = state.ownedRealEstate.filterNot { it.propertyId == propertyId },
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Sold ${owned.name} for ${BusinessEngine.formatINR(owned.currentValue)}!")
    }

    fun restockProduct(skuId: String) {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        val ensured = BusinessEngine.ensureProducts(biz)
        val prod = ensured.products.firstOrNull { it.skuId == skuId } ?: return
        val missing = max(0, prod.maxStock - prod.stockUnits)
        if (missing <= 0) {
            notifyUser("${prod.name} is already full!")
            return
        }
        val cost = missing.toLong() * prod.unitCost.toLong()
        if (state.cash < cost) {
            notifyUser("Need ${BusinessEngine.formatINR(cost)} cash to restock ${prod.name}.")
            return
        }
        val nextCash = state.cash - cost
        val updatedProds = ensured.products.map {
            if (it.skuId == skuId) it.copy(stockUnits = it.maxStock) else it
        }
        val updatedBiz = state.ownedBusinesses.map {
            if (it.id == biz.id) ensured.copy(products = updatedProds) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "PRODUCT RESTOCK",
            "Restocked ${prod.name} (+$missing units)", "Filled shelf stock to ${prod.maxStock} units",
            -cost, nextCash
        )
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(cash = nextCash, ownedBusinesses = updatedBiz, cashTransactions = txns)
            ),
            recordCashDelta = true
        )
        notifyUser("Restocked ${prod.name} (+$missing units)!")
    }

    fun restockAllProducts() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        val ensured = BusinessEngine.ensureProducts(biz)
        var totalCost = 0L
        var totalUnits = 0
        for (p in ensured.products) {
            val m = max(0, p.maxStock - p.stockUnits)
            totalUnits += m
            totalCost += m.toLong() * p.unitCost.toLong()
        }
        if (totalUnits <= 0) {
            notifyUser("All products are already fully stocked!")
            return
        }
        if (state.cash < totalCost) {
            notifyUser("Need ${BusinessEngine.formatINR(totalCost)} cash to restock all items.")
            return
        }
        val nextCash = state.cash - totalCost
        val updatedProds = ensured.products.map { it.copy(stockUnits = it.maxStock) }
        val updatedBiz = state.ownedBusinesses.map {
            if (it.id == biz.id) ensured.copy(products = updatedProds) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "PRODUCT RESTOCK",
            "Full Inventory Restock (+$totalUnits units)", "Restocked all items for ${BusinessEngine.getTemplate(biz.id).name}",
            -totalCost, nextCash
        )
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(cash = nextCash, ownedBusinesses = updatedBiz, cashTransactions = txns)
            ),
            recordCashDelta = true
        )
        notifyUser("All products restocked (+$totalUnits units)!")
    }

    fun toggleAutoRestock() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        val nextVal = !biz.autoRestock
        val updated = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(autoRestock = nextVal) else it
        }
        persist(state.copy(ownedBusinesses = updated), recordCashDelta = false)
        notifyUser(if (nextVal) "Auto-Restock Enabled" else "Auto-Restock Paused")
    }

    fun repairBusinessShop() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        if (biz.shopCondition >= 98) {
            notifyUser("Shop condition is already like new!")
            return
        }
        val tpl = BusinessEngine.getTemplate(biz.id)
        val missingCond = 100 - biz.shopCondition
        val cost = max(1_200L, (tpl.setupCost * 0.004 * missingCond).roundToLong())
        if (state.cash < cost) {
            notifyUser("Need ${BusinessEngine.formatINR(cost)} cash to repair & refresh shop.")
            return
        }
        val nextCash = state.cash - cost
        val updated = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(shopCondition = 100, rating = (it.rating + 0.06).coerceIn(2.50, 5.00)) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "SHOP REPAIR",
            "Refreshed ${tpl.name} to 100%", "Restored shop condition & boosted rating +0.06",
            -cost, nextCash
        )
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(cash = nextCash, ownedBusinesses = updated, cashTransactions = txns)
            ),
            recordCashDelta = true
        )
        notifyUser("Shop refreshed to 100% condition!")
    }

    fun settleSupplierPayables() {
        if (state.supplierPayable <= 0L) {
            notifyUser("No pending wholesaler bills to settle!")
            return
        }
        val pay = min(state.supplierPayable, max(0L, state.cash))
        if (pay <= 0L) {
            notifyUser("Not enough bank cash to settle wholesaler bills.")
            return
        }
        val nextCash = state.cash - pay
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "WHOLESALER BILL",
            "Early Wholesaler Bill Payment", "Cleared supplier dues (+4 CIBIL score)",
            -pay, nextCash
        )
        val nextCibil = (state.cibilScore + 4).coerceIn(300, 900)
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Paid Wholesaler Bills: Settled ${BusinessEngine.formatINR(pay)} supplier dues early (+4 CIBIL score).")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                supplierPayable = state.supplierPayable - pay,
                cibilScore = nextCibil,
                loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Settled ${BusinessEngine.formatINR(pay)} wholesaler dues (+4 CIBIL)!")
    }

    fun upgradeBusinessCapacity() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        val tpl = BusinessEngine.getTemplate(biz.id)
        val cost = (tpl.setupCost * 0.65 * biz.level).roundToLong()
        if (state.cash < cost) {
            notifyUser("Need ${BusinessEngine.formatINR(cost)} cash to upgrade.")
            return
        }
        val nextCash = state.cash - cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "SHOP UPGRADE",
            "Upgraded ${tpl.name} to Level ${biz.level + 1}", "Higher customer demand & capacity",
            -cost, nextCash
        )
        val updated = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(level = it.level + 1) else it
        }
        val logs = listOf(LedgerLog(LogType.GOOD, "Upgraded ${tpl.name} to Level ${biz.level + 1} for ${BusinessEngine.formatINR(cost)}.")) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedBusinesses = updated,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Upgraded to Level ${biz.level + 1}!")
    }

    fun buyBulkInventory() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        if (biz.bulkStockDiscountWeeks > 0) {
            notifyUser("Bulk stock discount is already active!")
            return
        }
        val tpl = BusinessEngine.getTemplate(biz.id)
        val cost = tpl.baseUnitCost.toLong() * tpl.baseDailyCustomers.toLong() * 14L
        if (state.cash < cost) {
            notifyUser("Need ${BusinessEngine.formatINR(cost)} cash for bulk stock.")
            return
        }
        val nextCash = state.cash - cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "BULK STOCK",
            "Bulk Stock Purchase (${tpl.name})", "10% lower material cost for 3 weeks",
            -cost, nextCash
        )
        val updated = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(bulkStockDiscountWeeks = 3) else it
        }
        val logs = listOf(LedgerLog(LogType.GOOD, "Bought bulk stock for ${tpl.name} (${BusinessEngine.formatINR(cost)}) — 10% cheaper materials for 3 weeks!")) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    inventoryValue = state.inventoryValue + cost,
                    ownedBusinesses = updated,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("10% cheaper material cost for 3 weeks!")
    }

    fun launchNewBusiness(bizId: String) {
        if (state.ownedBusinesses.any { it.id == bizId }) {
            notifyUser("You already own this business!")
            return
        }
        val tpl = BusinessEngine.getTemplate(bizId)
        if (state.cash < tpl.setupCost) {
            notifyUser("Need ${BusinessEngine.formatINR(tpl.setupCost)} cash to start.")
            return
        }
        val nextCash = state.cash - tpl.setupCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "NEW VENTURE",
            "Launched ${tpl.name}", "Initial setup capital & equipment",
            -tpl.setupCost, nextCash
        )
        val newBiz = OwnedBusiness(
            id = tpl.id,
            udhaarPercent = tpl.defaultUdhaarPct
        )
        val initialStock = tpl.baseUnitCost.toLong() * tpl.baseDailyCustomers.toLong() * 2L
        val logs = listOf(LedgerLog(LogType.GOOD, "New Business Launched: Started ${tpl.name} for ${BusinessEngine.formatINR(tpl.setupCost)}.")) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    inventoryValue = state.inventoryValue + initialStock,
                    selectedBizId = tpl.id,
                    ownedBusinesses = state.ownedBusinesses + newBiz,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Started ${tpl.name}!")
    }

    fun hireStaff(roleId: String) {
        val role = GameCatalog.staffRoles.firstOrNull { it.id == roleId } ?: return
        if (state.cash < role.weeklyWage * 2) {
            notifyUser("Keep at least 2 weeks salary (${BusinessEngine.formatINR(role.weeklyWage * 2)}) in bank.")
            return
        }
        val current = state.staffCounts[roleId] ?: 0
        val nextMap = state.staffCounts + (roleId to (current + 1))
        val logs = listOf(LedgerLog(LogType.GOOD, "Hired ${role.title} (${BusinessEngine.formatINR(role.weeklyWage)}/week).")) + state.logs
        persist(BusinessEngine.recalculatePreview(state.copy(staffCounts = nextMap, logs = logs.take(55))), recordCashDelta = false)
        notifyUser("Hired ${role.title}!")
    }

    fun releaseStaff(roleId: String) {
        val current = state.staffCounts[roleId] ?: 0
        if (current <= 0) return
        val nextMap = state.staffCounts + (roleId to (current - 1))
        persist(BusinessEngine.recalculatePreview(state.copy(staffCounts = nextMap)), recordCashDelta = false)
        notifyUser("Staff member removed.")
    }


    fun claimGovtSchemeGrant(grantId: String) {
        val grant = GameCatalog.govtSchemeGrants.firstOrNull { it.id == grantId } ?: return
        val comp = BusinessEngine.getComplianceScore(state)
        if (comp < grant.minComplianceScore) {
            notifyUser("Need ${grant.minComplianceScore}% License Compliance for this grant.")
            return
        }
        val lastDay = state.claimedGrantDays[grantId] ?: -999L
        val daysSince = state.totalDays - lastDay
        if (daysSince < grant.cooldownDays) {
            val rem = grant.cooldownDays - daysSince
            notifyUser("Available again in $rem game day(s).")
            return
        }
        val nextCash = state.cash + grant.grantAmount
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "GOVT GRANT",
            grant.name, "Disbursed under ${grant.bodyTag}",
            grant.grantAmount, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Govt Grant Credited: +${BusinessEngine.formatINR(grant.grantAmount)} from '${grant.name}'.")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    claimedGrantDays = state.claimedGrantDays + (grantId to state.totalDays),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Received +${BusinessEngine.formatINR(grant.grantAmount)} grant!")
    }

    fun obtainLicense(licId: String) {
        if (state.licenses.contains(licId)) return
        val lic = GameCatalog.licenses.firstOrNull { it.id == licId } ?: return
        if (state.cash < lic.cost) {
            notifyUser("Need ${BusinessEngine.formatINR(lic.cost)} cash.")
            return
        }
        val nextCash = state.cash - lic.cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "LICENSE FEE",
            lic.name, "Official business registration & compliance",
            -lic.cost, nextCash
        )
        val nextCibil = (state.cibilScore + 6).coerceIn(300, 900)
        val logs = listOf(LedgerLog(LogType.GOOD, "Got License: ${lic.name} (${BusinessEngine.formatINR(lic.cost)}).")) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    licenses = state.licenses + licId,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 6)),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("${lic.name} approved!")
    }

    fun takeLoan(amount: Long) {
        val maxLimit = max(50_000L, (BusinessEngine.getNetWorth(state) * 1.4).roundToLong())
        if (state.totalDebt + amount > maxLimit) {
            notifyUser("Bank loan limit is ${BusinessEngine.formatINR(maxLimit)} based on your Net Worth.")
            return
        }
        val rate = BusinessEngine.getInterestRateForCibil(state.cibilScore)
        val ratePctText = String.format(java.util.Locale.US, "%.2f%%", rate * 100.0)
        val nextCibil = (state.cibilScore - 4).coerceIn(300, 900)
        val nextCash = state.cash + amount
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "BANK LOAN",
            "Disbursed Bank Loan (${BusinessEngine.formatINR(amount)})", "Interest rate: $ratePctText p.a.",
            amount, nextCash
        )
        val logs = listOf(LedgerLog(LogType.WARN, "Took Bank Loan of ${BusinessEngine.formatINR(amount)} @ $ratePctText yearly interest.")) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    totalDebt = state.totalDebt + amount,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Added ${BusinessEngine.formatINR(amount)} loan @ $ratePctText!")
    }

    fun repayLoan(amount: Long) {
        val pay = minOf(amount, state.totalDebt, max(0L, state.cash))
        if (pay <= 0L) {
            notifyUser("Not enough cash or no active loan.")
            return
        }
        val remaining = state.totalDebt - pay
        val cibilBoost = if (remaining == 0L) 16 else 7
        val nextCibil = (state.cibilScore + cibilBoost).coerceIn(300, 900)
        val nextCash = state.cash - pay
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "LOAN REPAY",
            "Repaid Bank Loan Principal", "+$cibilBoost CIBIL credit score boost",
            -pay, nextCash
        )
        val logs = listOf(LedgerLog(LogType.GOOD, "Repaid ${BusinessEngine.formatINR(pay)} of bank loan (+$cibilBoost CIBIL score).")) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    totalDebt = remaining,
                    cibilScore = nextCibil,
                    loanInterestRate = BusinessEngine.getInterestRateForCibil(nextCibil),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Repaid ${BusinessEngine.formatINR(pay)} (+$cibilBoost CIBIL)!")
    }


    fun launchGlobalSubsidiary(subId: String) {
        if (subId in state.ownedSubsidiaryIds) {
            notifyUser("This international subsidiary is already operating!")
            return
        }
        val sub = GameCatalog.globalSubsidiaries.firstOrNull { it.id == subId } ?: return
        if (sub.zoneId !in state.unlockedWorldZoneIds) {
            val zName = GameCatalog.worldZones.firstOrNull { it.id == sub.zoneId }?.name ?: "Global Hub"
            notifyUser("Unlock $zName first before launching ${sub.name}.")
            return
        }
        if (state.cash < sub.setupCost) {
            notifyUser("Need ${BusinessEngine.formatINR(sub.setupCost)} cash to incorporate ${sub.name}.")
            return
        }
        val nextCash = state.cash - sub.setupCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "GLOBAL SUBSIDIARY",
            "Incorporated ${sub.name}", "${sub.regionLabel} • +${BusinessEngine.formatINR(sub.dailyIncome)}/day",
            -sub.setupCost, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Global Subsidiary Launched: ${sub.name} in ${sub.regionLabel} (+${BusinessEngine.formatINR(sub.dailyIncome)}/day)!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedSubsidiaryIds = state.ownedSubsidiaryIds + subId,
                    founder = state.founder.copy(reputation = min(100, state.founder.reputation + 8)),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Launched ${sub.name}!")
    }

    fun launchRivalPriceWar(index: Int) {
        val rival = state.rivals.getOrNull(index) ?: return
        if (rival.acquired) {
            notifyUser("You already acquired ${rival.name}!")
            return
        }
        if (state.activeRivalWarIndex != null) {
            notifyUser("Finish your current Price War first (${state.rivalWarDaysRemaining}d left).")
            return
        }
        val warCost = BusinessEngine.getRivalWarCost(rival)
        if (state.cash < warCost) {
            notifyUser("Need ${BusinessEngine.formatINR(warCost)} cash to fund a 7-day Price War.")
            return
        }
        val nextCash = state.cash - warCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "PRICE WAR",
            "7-Day Price War vs ${rival.name}", "Weakens rival valuation by 15% for cheaper buyout",
            -warCost, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.WARN, "Price War Started: Aggressive 7-day campaign against ${rival.name} (${BusinessEngine.formatINR(warCost)}).")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                activeRivalWarIndex = index,
                rivalWarDaysRemaining = 7,
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("7-Day Price War launched against ${rival.name}!")
    }



    fun resolveBusinessComplaints() {
        val biz = state.ownedBusinesses.firstOrNull { it.id == state.selectedBizId } ?: return
        if (biz.openComplaints <= 0) {
            notifyUser("No open client complaints right now!")
            return
        }
        val fee = biz.openComplaints * 600L
        if (state.cash < fee) {
            notifyUser("Need ${BusinessEngine.formatINR(fee)} cash to issue refunds & resolve complaints.")
            return
        }
        val nextCash = state.cash - fee
        val updated = state.ownedBusinesses.map {
            if (it.id == biz.id) it.copy(
                openComplaints = 0,
                rating = (it.rating + 0.12).coerceIn(2.50, 5.00),
                customerLoyaltyScore = min(100, it.customerLoyaltyScore + 5)
            ) else it
        }
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "CLIENT SUPPORT",
            "Resolved ${biz.openComplaints} Client Complaints", "Issued goodwill credits (+0.12★ & +5 Loyalty)",
            -fee, nextCash
        )
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(cash = nextCash, ownedBusinesses = updated, cashTransactions = txns)
            ),
            recordCashDelta = true
        )
        notifyUser("All client complaints resolved (+5 Loyalty)!")
    }

    fun refinanceLoans() {
        val quote = AccountingEngine.getRefinanceQuote(state)
        if (!quote.canRefinance) {
            notifyUser("Your loan rate is already optimal or no active debt to refinance.")
            return
        }
        if (state.cash < quote.processingFee) {
            notifyUser("Need ${BusinessEngine.formatINR(quote.processingFee)} processing fee to refinance.")
            return
        }
        val nextCash = state.cash - quote.processingFee
        val newRatePct = String.format(java.util.Locale.US, "%.2f%%", quote.newRate * 100.0)
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "LOAN REFINANCE",
            "Refinanced Debt to $newRatePct", "Est. annual savings ${BusinessEngine.formatINR(quote.annualInterestSavings)}",
            -quote.processingFee, nextCash
        )
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Debt Refinanced to $newRatePct p.a. (saving ~${BusinessEngine.formatINR(quote.annualInterestSavings)}/yr)!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    loanInterestRate = quote.newRate,
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Refinanced corporate debt to $newRatePct!")
    }

    fun trainExecutive(roleId: String) {
        if (roleId !in state.hiredExecutiveIds) return
        val cur = state.executiveProfiles[roleId] ?: ExecutiveProfileState(roleId = roleId)
        if (cur.skillLevel >= 10) {
            notifyUser("This executive is already at max Skill Level 10!")
            return
        }
        val cost = 15_000L * cur.skillLevel.toLong()
        if (state.cash < cost) {
            notifyUser("Need ${BusinessEngine.formatINR(cost)} cash for executive training & bonus.")
            return
        }
        val nextCash = state.cash - cost
        val nextProf = cur.copy(
            skillLevel = min(10, cur.skillLevel + 1),
            loyaltyScore = min(100, cur.loyaltyScore + 8)
        )
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "EXEC TRAINING",
            "Executive Bonus & Leadership Training", "Upgraded to Skill Lvl ${nextProf.skillLevel} • Loyalty ${nextProf.loyaltyScore}%",
            -cost, nextCash
        )
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    executiveProfiles = state.executiveProfiles + (roleId to nextProf),
                    cashTransactions = txns
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Executive promoted to Skill Level ${nextProf.skillLevel}!")
    }

    fun toggleDelegation(policyKey: String) {
        val cur = state.delegationPolicy
        val next = when (policyKey) {
            "receivables" -> {
                if ("exec_cfo" !in state.hiredExecutiveIds) {
                    notifyUser("Hire a CFO first to delegate Receivables (A/R) collection.")
                    return
                }
                cur.copy(autoCollectReceivables = !cur.autoCollectReceivables)
            }
            "complaints" -> {
                if ("exec_coo" !in state.hiredExecutiveIds && "exec_hr" !in state.hiredExecutiveIds) {
                    notifyUser("Hire a COO or CHRO first to delegate complaint resolution.")
                    return
                }
                cur.copy(autoResolveComplaints = !cur.autoResolveComplaints)
            }
            "wholesalers" -> {
                if ("exec_cfo" !in state.hiredExecutiveIds) {
                    notifyUser("Hire a CFO first to delegate automated vendor payments.")
                    return
                }
                cur.copy(autoPayWholesalers = !cur.autoPayWholesalers)
            }
            else -> cur
        }
        persist(state.copy(delegationPolicy = next), recordCashDelta = false)
        notifyUser("Delegation policy updated!")
    }

    fun buyLuxuryAsset(assetId: String) {
        if (assetId in state.ownedLuxuryAssetIds) {
            notifyUser("You already own this personal wealth asset!")
            return
        }
        val asset = GameCatalog.luxuryAssets.firstOrNull { it.id == assetId } ?: return
        if (state.cash < asset.cost) {
            notifyUser("Need ${BusinessEngine.formatINR(asset.cost)} cash to acquire ${asset.name}.")
            return
        }
        val nextCash = state.cash - asset.cost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "FOUNDER WEALTH",
            "Acquired ${asset.name}", "${asset.category} • +${asset.reputationGain} Rep, -${asset.stressRelief} Stress",
            -asset.cost, nextCash
        )
        val news = listOf(
            BusinessNewsItem(state.totalDays, "LIFESTYLE", "${state.playerName} acquires ${asset.name} (${BusinessEngine.formatINR(asset.cost)})!")
        ) + state.newsFeed
        val logs = listOf(
            LedgerLog(LogType.GOOD, "Founder Wealth: Acquired ${asset.name} (+${asset.reputationGain} Rep, -${asset.stressRelief} Stress)!")
        ) + state.logs
        persist(
            BusinessEngine.recalculatePreview(
                state.copy(
                    cash = nextCash,
                    ownedLuxuryAssetIds = state.ownedLuxuryAssetIds + assetId,
                    founder = state.founder.copy(
                        personalAssetsValue = state.founder.personalAssetsValue + asset.assetValue,
                        reputation = min(100, state.founder.reputation + asset.reputationGain),
                        stress = max(0, state.founder.stress - asset.stressRelief),
                        assetsOwned = state.founder.assetsOwned + asset.name
                    ),
                    newsFeed = news.take(12),
                    cashTransactions = txns,
                    logs = logs.take(55)
                )
            ),
            recordCashDelta = true
        )
        notifyUser("Acquired ${asset.name}!")
    }

    fun selectBusinessSupplier(supplierId: String) {
        val sup = BusinessEngine.getSupplierPartner(supplierId)
        val updated = state.ownedBusinesses.map { biz ->
            if (biz.id == state.selectedBizId) biz.copy(selectedSupplierId = sup.id) else biz
        }
        persist(BusinessEngine.recalculatePreview(state.copy(ownedBusinesses = updated)), recordCashDelta = false)
        notifyUser("Supplier switched to ${sup.name}!")
    }

    fun updateDepartmentBudgets(rd: Long? = null, marketing: Long? = null, hr: Long? = null) {
        val cur = state.departmentBudgets
        val nextDept = cur.copy(
            rdBudgetWeekly = rd ?: cur.rdBudgetWeekly,
            marketingBudgetWeekly = marketing ?: cur.marketingBudgetWeekly,
            hrBudgetWeekly = hr ?: cur.hrBudgetWeekly
        )
        persist(BusinessEngine.recalculatePreview(state.copy(departmentBudgets = nextDept)), recordCashDelta = false)
    }

    fun hostileTakeoverRival(index: Int) {
        val rival = state.rivals.getOrNull(index) ?: return
        if (rival.acquired) return
        val hostileCost = (rival.netWorth * 1.40).roundToLong()
        if (state.cash < hostileCost) {
            notifyUser("Need ${BusinessEngine.formatINR(hostileCost)} cash for Hostile Takeover.")
            return
        }
        val nextCash = state.cash - hostileCost
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "HOSTILE TAKEOVER",
            "Hostile Takeover: ${rival.name}", "Instant acquisition at 1.40x valuation (+12 Rep)",
            -hostileCost, nextCash
        )
        val updatedRivals = state.rivals.mapIndexed { i, r -> if (i == index) r.copy(acquired = true) else r }
        val logs = listOf(
            LedgerLog(LogType.GOOD, "HOSTILE TAKEOVER! Absorbed ${rival.name} into ${state.companyName} for ${BusinessEngine.formatINR(hostileCost)}!")
        ) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                rivals = updatedRivals,
                founder = state.founder.copy(
                    personalAssetsValue = state.founder.personalAssetsValue + rival.netWorth,
                    reputation = min(100, state.founder.reputation + 12)
                ),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Hostile Takeover of ${rival.name} succeeded!")
    }

    fun acquireRival(index: Int) {
        val rival = state.rivals.getOrNull(index) ?: return
        if (rival.acquired) return
        val buyout = (rival.netWorth * 1.25).roundToLong()
        if (state.cash < buyout) {
            notifyUser("Need ${BusinessEngine.formatINR(buyout)} cash to buy out this rival.")
            return
        }
        val nextCash = state.cash - buyout
        val txns = BusinessEngine.recordCashTxn(
            state.cashTransactions, state.totalDays, "M&A BUYOUT",
            "Acquired ${rival.name}", "Added ${BusinessEngine.formatINR(rival.netWorth)} asset value",
            -buyout, nextCash
        )
        val updatedRivals = state.rivals.mapIndexed { i, r -> if (i == index) r.copy(acquired = true) else r }
        val logs = listOf(LedgerLog(LogType.GOOD, "Rival Buyout: Bought ${rival.name} for ${BusinessEngine.formatINR(buyout)}!")) + state.logs
        persist(
            state.copy(
                cash = nextCash,
                rivals = updatedRivals,
                founder = state.founder.copy(
                    personalAssetsValue = state.founder.personalAssetsValue + rival.netWorth,
                    reputation = min(100, state.founder.reputation + 10)
                ),
                cashTransactions = txns,
                logs = logs.take(55)
            ),
            recordCashDelta = true
        )
        notifyUser("Bought out ${rival.name}!")
    }

    fun founderAction(action: String) {
        when (action) {
            "rest" -> {
                if (state.cash < 3_000L) {
                    notifyUser("Need ₹3,000 for a weekend break.")
                    return
                }
                val nextCash = state.cash - 3_000L
                val txns = BusinessEngine.recordCashTxn(
                    state.cashTransactions, state.totalDays, "FOUNDER REST",
                    "Weekend Coastal Break", "Reduced stress -25, improved health +10",
                    -3_000L, nextCash
                )
                persist(
                    state.copy(
                        cash = nextCash,
                        founder = state.founder.copy(
                            stress = max(0, state.founder.stress - 25),
                            health = min(100, state.founder.health + 10)
                        ),
                        cashTransactions = txns
                    ),
                    recordCashDelta = true
                )
                notifyUser("Stress -25, Health +10!")
            }
            "gold" -> {
                if (state.cash < 25_000L) {
                    notifyUser("Need ₹25,000 cash.")
                    return
                }
                val nextCash = state.cash - 25_000L
                val txns = BusinessEngine.recordCashTxn(
                    state.cashTransactions, state.totalDays, "PERSONAL WEALTH",
                    "Bought Gold / Index Savings", "Added ₹25,000 to personal assets",
                    -25_000L, nextCash
                )
                persist(
                    state.copy(
                        cash = nextCash,
                        founder = state.founder.copy(
                            personalAssetsValue = state.founder.personalAssetsValue + 25_000L,
                            assetsOwned = state.founder.assetsOwned + "Gold / Index Savings (₹25k)"
                        ),
                        cashTransactions = txns
                    ),
                    recordCashDelta = true
                )
                notifyUser("Saved ₹25,000 in personal gold & index funds!")
            }
            "plot" -> {
                if (state.cash < 500_000L) {
                    notifyUser("Need ₹5,00,000 cash.")
                    return
                }
                val nextCash = state.cash - 500_000L
                val txns = BusinessEngine.recordCashTxn(
                    state.cashTransactions, state.totalDays, "LAND ASSET",
                    "Commercial Land in ${state.cityName}", "Added ₹5,20,000 real-estate asset value",
                    -500_000L, nextCash
                )
                persist(
                    state.copy(
                        cash = nextCash,
                        founder = state.founder.copy(
                            personalAssetsValue = state.founder.personalAssetsValue + 520_000L,
                            assetsOwned = state.founder.assetsOwned + "Commercial Land in ${state.cityName}"
                        ),
                        cashTransactions = txns
                    ),
                    recordCashDelta = true
                )
                notifyUser("Bought commercial land in ${state.cityName}!")
            }
        }
    }

    fun exportSaveCode(): String {
        val raw = json.encodeToString(state)
        return Base64.encodeToString(raw.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }

    fun importSaveCode(code: String) {
        runCatching {
            val decoded = String(Base64.decode(code.trim(), Base64.DEFAULT), Charsets.UTF_8)
            val parsed = json.decodeFromString<GameState>(decoded)
            val updated = BusinessEngine.recalculatePreview(BusinessEngine.migrateSave(parsed)).copy(
                lastTickEpochMillis = System.currentTimeMillis()
            )
            persist(updated, recordCashDelta = false)
            notifyUser("Save backup loaded!")
        }.onFailure {
            notifyUser("Invalid save code!")
        }
    }

    fun resetToSetup() {
        prefs.edit().remove("saved_state_json").remove("saved_state_json_backup").apply()
        hasExistingSave = false
        isGameStarted = false
        lastCashDelta = 0L
    }
}
