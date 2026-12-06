package com.dhanush.bharatvyaparpro.data

import com.dhanush.bharatvyaparpro.model.*

/**
 * Modular catalog facade delegating to CompanyCatalog, CorporateCatalog, and EventCatalog.
 */
object GameCatalog {
    val stages get() = CorporateCatalog.stages
    val indianSeasons get() = CorporateCatalog.indianSeasons
    val economies get() = CorporateCatalog.economies
    val expansionCities get() = CorporateCatalog.expansionCities
    val executiveRoles get() = CorporateCatalog.executiveRoles
    val realEstateCatalog get() = CorporateCatalog.realEstateCatalog
    val luxuryAssets get() = CorporateCatalog.luxuryAssets
    val globalSubsidiaries get() = CorporateCatalog.globalSubsidiaries
    val worldZones get() = CorporateCatalog.worldZones
    val empireDirectives get() = CorporateCatalog.empireDirectives
    val staffRoles get() = CorporateCatalog.staffRoles
    val licenses get() = CorporateCatalog.licenses
    val initialRivals get() = CorporateCatalog.initialRivals
    val treasuryStocks get() = CorporateCatalog.treasuryStocks
    val businessGoals get() = CorporateCatalog.businessGoals
    val achievements get() = CorporateCatalog.achievements
    val b2bExportOrders get() = CorporateCatalog.b2bExportOrders
    val equityPartnerRounds get() = CorporateCatalog.equityPartnerRounds
    val warehouseTiers get() = CorporateCatalog.warehouseTiers
    val staffWelfarePrograms get() = CorporateCatalog.staffWelfarePrograms
    val govtSchemeGrants get() = CorporateCatalog.govtSchemeGrants
    val supplierCreditOffers get() = CorporateCatalog.supplierCreditOffers
    val insurancePolicies get() = CorporateCatalog.insurancePolicies

    val businesses get() = CompanyCatalog.businesses
    val businessProductSkus get() = CompanyCatalog.businessProductSkus
    val supplierPartners get() = CompanyCatalog.supplierPartners
    val contracts get() = CompanyCatalog.contracts
    val franchiseDeals get() = CompanyCatalog.franchiseDeals
    val businessUpgrades get() = CompanyCatalog.businessUpgrades
    val patentCatalog get() = CompanyCatalog.patentCatalog
    val boardProposals get() = CorporateCatalog.boardProposals
    val familyOfficeOfferings get() = CorporateCatalog.familyOfficeOfferings
    val hqArchitectureStyles get() = CorporateCatalog.hqArchitectureStyles
    val hqFloorDepartments get() = CorporateCatalog.hqFloorDepartments
    val tradeContractOffers get() = CorporateCatalog.tradeContractOffers
    val vcStartupOffers get() = CorporateCatalog.vcStartupOffers
    val govtTenders get() = CorporateCatalog.govtTenders
    val economicShocks get() = CorporateCatalog.economicShocks
    val indianStates get() = CorporateCatalog.indianStates
    val procurementContracts get() = CorporateCatalog.procurementContracts

    val events get() = EventCatalog.events

    fun pickContextualEvent(
        ownedBizIds: List<String>,
        netWorth: Long,
        activeSituations: Set<String>,
        recentTitles: List<String>
    ): Pair<BusinessEvent, String> = EventCatalog.pickContextualEvent(
        ownedBizIds = ownedBizIds,
        netWorth = netWorth,
        activeSituations = activeSituations,
        recentTitles = recentTitles
    )
}
