package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.model.ExecutiveProfileState
import com.dhanush.bharatvyaparpro.model.GameState

object SaveMigrationEngine {

    const val CURRENT_SAVE_VERSION = 11

    val legacyBusinessIdMap: Map<String, String> = mapOf(
        "tiffin_cart" to "agency_growth",
        "kirana_store" to "d2c_commerce",
        "digital_hub" to "wealth_advisory",
        "cloud_kitchen" to "logistics_tech",
        "areca_spice_unit" to "fintech_payments",
        "apparel_showroom" to "solar_energy",
        "logistics_fleet" to "ev_manufacturing",
        "fmcg_factory" to "cloud_ai_datacenter"
    )

    val legacySkuIdMap: Map<String, String> = mapOf(
        "tif_idli" to "sku_ag_ads",
        "tif_coffee" to "sku_ag_design",
        "tif_buns" to "sku_ag_seo",
        "kir_rice" to "sku_d2c_well",
        "kir_oil" to "sku_d2c_home",
        "kir_fmcg" to "sku_d2c_box",
        "dig_forms" to "sku_wa_algo",
        "dig_glass" to "sku_wa_hni",
        "dig_repair" to "sku_wa_corp",
        "cld_biryani" to "sku_lt_exp",
        "cld_ghee" to "sku_lt_cold",
        "cld_combo" to "sku_lt_hub",
        "sp_areca" to "sku_fp_upi",
        "sp_pepper" to "sku_fp_inv",
        "sp_cashew" to "sku_fp_pay",
        "app_ethnic" to "sku_se_roof",
        "app_casual" to "sku_se_batt",
        "app_foot" to "sku_se_esg",
        "log_nh66" to "sku_ev_2w",
        "log_port" to "sku_ev_van",
        "log_metro" to "sku_ev_chg",
        "fac_snacks" to "sku_ai_gpu",
        "fac_masala" to "sku_ai_rack",
        "fac_rtc" to "sku_ai_vault"
    )

    val legacyFranchiseIdMap: Map<String, String> = mapOf(
        "fr_udupi_tiffin" to "fr_agency_partner",
        "fr_coastal_kirana" to "fr_d2c_kiosk",
        "fr_metro_kitchen" to "fr_logistics_hub"
    )

    fun mapBusinessId(id: String): String = legacyBusinessIdMap[id] ?: id

    fun migrateToLatest(raw: GameState): GameState {
        var current = raw
        if (current.saveVersion < 2) current = migrateV1ToV2(current)
        if (current.saveVersion < 3) current = migrateV2ToV3(current)
        if (current.saveVersion < 4) current = migrateV3ToV4(current)
        if (current.saveVersion < 5) current = migrateV4ToV5(current)
        if (current.saveVersion < 6) current = migrateV5ToV6(current)
        if (current.saveVersion < 7) current = migrateV6ToV7(current)
        if (current.saveVersion < 8) current = migrateV7ToV8(current)
        if (current.saveVersion < 9) current = migrateV8ToV9(current)
        if (current.saveVersion < 10) current = migrateV9ToV10(current)
        if (current.saveVersion < 11) current = migrateV10ToV11(current)
        return ensureInvariants(current)
    }

    private fun migrateV1ToV2(state: GameState): GameState =
        state.copy(saveVersion = 2, treasuryPrices = BusinessEngine.ensureDefaultTreasuryPrices(state))

    private fun migrateV2ToV3(state: GameState): GameState =
        state.copy(
            saveVersion = 3,
            ownedBusinesses = state.ownedBusinesses.map { biz ->
                biz.copy(shopCondition = biz.shopCondition.coerceIn(25, 100))
            }
        )

    private fun migrateV3ToV4(state: GameState): GameState {
        val histMap = state.stockPriceHistory.ifEmpty {
            BusinessEngine.ensureDefaultTreasuryPrices(state).mapValues { listOf(it.value) }
        }
        return state.copy(saveVersion = 4, stockPriceHistory = histMap)
    }

    private fun migrateV4ToV5(state: GameState): GameState =
        state.copy(
            saveVersion = 5,
            ownedBusinesses = state.ownedBusinesses.map { biz ->
                biz.copy(
                    selectedSupplierId = biz.selectedSupplierId.ifBlank { "sup_std" },
                    customerLoyaltyScore = biz.customerLoyaltyScore.coerceIn(10, 100)
                )
            }
        )

    private fun migrateV5ToV6(state: GameState): GameState {
        val remappedBiz = state.ownedBusinesses.map { biz ->
            val cleanBizId = mapBusinessId(biz.id)
            val remappedProducts = biz.products.map { p ->
                p.copy(skuId = legacySkuIdMap[p.skuId] ?: p.skuId)
            }
            val fixedBiz = biz.copy(
                id = cleanBizId,
                products = remappedProducts,
                employeeMorale = biz.employeeMorale.coerceIn(20, 100),
                openComplaints = biz.openComplaints.coerceAtLeast(0),
                supplierDelayDays = biz.supplierDelayDays.coerceAtLeast(0)
            )
            BusinessEngine.ensureProducts(fixedBiz)
        }
        val remappedContracts = state.activeContracts.map { cnt ->
            cnt.copy(requiredBizId = mapBusinessId(cnt.requiredBizId))
        }
        val remappedFranchises = state.activeFranchiseIds.map { fId ->
            legacyFranchiseIdMap[fId] ?: fId
        }.distinct()
        val execProfiles = state.executiveProfiles.toMutableMap()
        for (execId in state.hiredExecutiveIds) {
            if (execId !in execProfiles) {
                execProfiles[execId] = ExecutiveProfileState(roleId = execId, skillLevel = 5, loyaltyScore = 80, weeksServed = 1)
            }
        }
        return state.copy(
            saveVersion = 6,
            selectedBizId = mapBusinessId(state.selectedBizId),
            ownedBusinesses = remappedBiz,
            activeContracts = remappedContracts,
            activeFranchiseIds = remappedFranchises,
            executiveProfiles = execProfiles
        )
    }

    private fun migrateV6ToV7(state: GameState): GameState {
        val nextIpo = if (state.ipoState.isListed && state.ipoState.institutionalOwnershipPct <= 0.0) {
            state.ipoState.copy(
                institutionalOwnershipPct = (100.0 - state.ipoState.promoterOwnershipPct).coerceIn(5.0, 45.0),
                ipoSubscriptionMultiple = if (state.ipoState.ipoSubscriptionMultiple <= 0.0) 2.4 else state.ipoState.ipoSubscriptionMultiple
            )
        } else {
            state.ipoState
        }
        return state.copy(saveVersion = 7, ipoState = nextIpo)
    }

    private fun migrateV7ToV8(state: GameState): GameState {
        val nextBiz = state.ownedBusinesses.map { biz ->
            biz.copy(industryOps = IndustryOperationsEngine.ensureDefaults(biz.id, biz.industryOps))
        }
        val upgradedExecs = state.executiveProfiles.mapValues { (roleId, prof) ->
            if (prof.name == "Appointed Executive") {
                val defaultProfile = CorporateManager.buildDefaultExecutiveProfile(roleId, prof.skillLevel)
                prof.copy(
                    name = defaultProfile.name,
                    education = defaultProfile.education,
                    experienceYears = defaultProfile.experienceYears,
                    reputation = defaultProfile.reputation
                )
            } else prof
        }
        return state.copy(
            saveVersion = 8,
            ownedBusinesses = nextBiz,
            executiveProfiles = upgradedExecs,
            shareCapitalPaidIn = if (state.shareCapitalPaidIn <= 0L) 15_000L else state.shareCapitalPaidIn
        )
    }

    private fun migrateV8ToV9(state: GameState): GameState {
        val seededStates = (state.unlockedStateIds + "st_karnataka").distinct()
        val withCapTable = CorporateManager.ensureGovernanceInitialized(state)
        return withCapTable.copy(
            saveVersion = 9,
            unlockedStateIds = seededStates
        )
    }

    private fun migrateV9ToV10(state: GameState): GameState {
        return state.copy(
            saveVersion = 10,
            currentMonthRevenueAcc = state.currentMonthRevenueAcc.coerceAtLeast(0L)
        )
    }

    private fun migrateV10ToV11(state: GameState): GameState {
        val migratedLoans = if (state.totalDebt > 0L && state.activeLoans.isEmpty()) {
            listOf(
                com.dhanush.bharatvyaparpro.model.LoanRecord(
                    id = "loan_legacy_1",
                    lenderName = "SBI Corporate Term Loan",
                    originalPrincipal = state.totalDebt,
                    outstandingPrincipal = state.totalDebt,
                    annualInterestRate = state.loanInterestRate.coerceIn(0.065, 0.195),
                    emiAmount = kotlin.math.max(1_500L, (state.totalDebt * 0.035).toLong()),
                    startDay = state.totalDays,
                    maturityDay = state.totalDays + 360L,
                    remainingInstallments = 12,
                    collateralNote = "Migrated Corporate Credit Facility",
                    status = "ACTIVE"
                )
            )
        } else {
            state.activeLoans
        }
        return state.copy(
            saveVersion = CURRENT_SAVE_VERSION,
            activeLoans = migratedLoans
        )
    }

    private fun ensureInvariants(state: GameState): GameState {
        val validBiz = state.ownedBusinesses.map { biz ->
            val mappedId = mapBusinessId(biz.id)
            BusinessEngine.ensureProducts(
                biz.copy(
                    id = mappedId,
                    industryOps = IndustryOperationsEngine.ensureDefaults(mappedId, biz.industryOps)
                )
            )
        }
        val validSelected = if (validBiz.any { it.id == state.selectedBizId }) {
            state.selectedBizId
        } else {
            validBiz.firstOrNull()?.id ?: "agency_growth"
        }
        val repairedIpo = if (state.ipoState.isListed && state.ipoState.institutionalOwnershipPct <= 0.0) {
            state.ipoState.copy(
                institutionalOwnershipPct = (100.0 - state.ipoState.promoterOwnershipPct).coerceIn(5.0, 45.0),
                ipoSubscriptionMultiple = if (state.ipoState.ipoSubscriptionMultiple <= 0.0) 2.4 else state.ipoState.ipoSubscriptionMultiple
            )
        } else {
            state.ipoState
        }
        val repairedLoans = if (state.totalDebt > 0L && state.activeLoans.isEmpty()) {
            listOf(
                com.dhanush.bharatvyaparpro.model.LoanRecord(
                    id = "loan_repaired_1",
                    lenderName = "SBI Corporate Term Loan",
                    originalPrincipal = state.totalDebt,
                    outstandingPrincipal = state.totalDebt,
                    annualInterestRate = state.loanInterestRate.coerceIn(0.065, 0.195),
                    emiAmount = kotlin.math.max(1_500L, (state.totalDebt * 0.035).toLong()),
                    startDay = state.totalDays,
                    maturityDay = state.totalDays + 360L,
                    remainingInstallments = 12,
                    collateralNote = "Repaired Corporate Credit Facility",
                    status = "ACTIVE"
                )
            )
        } else {
            state.activeLoans
        }
        val withGov = CorporateManager.ensureGovernanceInitialized(state.copy(ipoState = repairedIpo))
        return withGov.copy(
            saveVersion = CURRENT_SAVE_VERSION,
            selectedBizId = validSelected,
            ownedBusinesses = validBiz,
            ipoState = repairedIpo,
            activeLoans = repairedLoans,
            unlockedStateIds = (withGov.unlockedStateIds + "st_karnataka").distinct(),
            treasuryPrices = BusinessEngine.ensureDefaultTreasuryPrices(withGov)
        )
    }
}
