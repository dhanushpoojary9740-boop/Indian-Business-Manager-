package com.dhanush.bharatvyaparpro.model

import kotlinx.serialization.Serializable

@Serializable
data class BlueprintStep(
    val stepLabel: String,
    val title: String,
    val description: String
)

@Serializable
data class BusinessTemplate(
    val id: String,
    val name: String,
    val sector: String,
    val isStarter: Boolean,
    val setupCost: Long,
    val baseDailyCustomers: Int,
    val basePrice: Int,
    val baseUnitCost: Int,
    val gstRate: Double,
    val weeklyRent: Long,
    val weeklyUtilities: Long,
    val weeklyMaintenance: Long,
    val spoilageRate: Double,
    val defaultUdhaarPct: Int,
    val maxDailyCapacity: Int,
    val tagline: String,
    val blueprint: List<BlueprintStep>,
    val workingHours: String = "09:00 AM – 07:30 PM",
    val keyRawMaterials: String = "",
    val unitBreakdownNote: String = "",
    val requiredPermitsNote: String = "",
    val realLifeTips: List<String> = emptyList(),
    val equipmentDepreciationRate: Double = 0.004,
    val platformFeeRate: Double = 0.015
)

@Serializable
data class WeeklyPnL(
    val businessId: String,
    val businessName: String,
    val sellingPrice: Int,
    val unitCost: Int,
    val actualDailyCustomers: Int,
    val maxCapacity: Int,
    val capacityPct: Int,
    val weeklyUnits: Int,
    val grossSales: Long,
    val cashUpiSales: Long,
    val newUdhaarGiven: Long,
    val cogs: Long,
    val spoilage: Long,
    val grossProfit: Long,
    val grossMarginPct: Double,
    val allocatedWages: Long,
    val staffPfEsic: Long = 0L,
    val rent: Long,
    val utilities: Long,
    val marketing: Long,
    val maintenance: Long,
    val platformAndPosFees: Long = 0L,
    val allocatedInterest: Long,
    val outputGst: Long,
    val inputTaxCredit: Long,
    val netGstPayable: Long,
    val ebitda: Long = 0L,
    val equipmentDepreciation: Long = 0L,
    val ebit: Long = 0L,
    val sectorBreakdownNote: String = "",
    val profitBeforeTax: Long = 0L,
    val incomeTaxProvision: Long = 0L,
    val totalOperatingExpenses: Long,
    val netProfit: Long,
    val netProfitPerOrder: Double = 0.0,
    val breakEvenWeeklySales: Long
)

@Serializable
data class CashFlowBridge(
    val netProfit: Long,
    val addBackDepreciation: Long = 0L,
    val lessNewUdhaar: Long,
    val udhaarCollected: Long,
    val netCashImpact: Long
)

@Serializable
data class BalanceSheetSnapshot(
    val bankCash: Long,
    val customerUdhaar: Long,
    val inventoryOnHand: Long,
    val fixedDepositsValue: Long = 0L,
    val shortTermInvestments: Long = 0L,
    val currentAssetsTotal: Long = 0L,
    val fixedAssetsNet: Long,
    val factoriesAndSupplyValue: Long = 0L,
    val corporateHqValue: Long = 0L,
    val acquiredRivalsValue: Long = 0L,
    val realEstateValue: Long = 0L,
    val subsidiariesAndHubsValue: Long = 0L,
    val intangiblePatentsValue: Long = 0L,
    val vcPortfolioValue: Long = 0L,
    val familyOfficeAndPersonalValue: Long = 0L,
    val nonCurrentAssetsTotal: Long = 0L,
    val cityHubsAndStocks: Long,
    val totalAssets: Long,
    val bankLoans: Long,
    val supplierPayables: Long,
    val supplierCreditLinesOwed: Long = 0L,
    val gstLiabilityPayable: Long = 0L,
    val currentLiabilitiesTotal: Long = 0L,
    val longTermLiabilitiesTotal: Long = 0L,
    val totalLiabilities: Long,
    val shareCapital: Long = 0L,
    val retainedEarnings: Long = 0L,
    val otherEquityReserves: Long = 0L,
    val netWorthChangeFromPrev: Long = 0L,
    val netWorthAttributionNote: String = "",
    val ownerNetEquity: Long,
    val founderPersonalNetWorth: Long = 0L,
    val familyOfficeNetWorth: Long = 0L,
    val consolidatedGroupNetWorth: Long = 0L
)

@Serializable
data class CashFlowForecast(
    val dailyNetCashflow: Long,
    val projected30dCash: Long,
    val projected60dCash: Long,
    val projected90dCash: Long,
    val runwayDays: Int,
    val scheduledDebtPrincipalOutflow: Long = 0L,
    val scheduledTaxOutflow: Long = 0L,
    val inventoryReplenishmentOutflow: Long = 0L,
    val plannedCapexOutflow: Long = 0L,
    val receivablesInflow: Long = 0L,
    val unexpectedBufferOutflow: Long = 0L
)

@Serializable
data class CashFlowStatementSnapshot(
    val periodLabel: String,
    val operatingCashFlow: Long,
    val investingCashFlow: Long,
    val financingCashFlow: Long,
    val netCashChange: Long,
    val closingCash: Long
)

@Serializable
enum class ReportPeriod { WEEKLY, MONTHLY, QUARTERLY, ANNUAL }

@Serializable
data class FinancialPeriodReport(
    val period: ReportPeriod,
    val label: String,
    val revenue: Long,
    val previousRevenue: Long,
    val budgetRevenue: Long,
    val operatingExpenses: Long,
    val netProfit: Long,
    val previousNetProfit: Long,
    val budgetNetProfit: Long,
    val endingCash: Long,
    val endingNetWorth: Long
)

@Serializable
data class FinancialRiskSnapshot(
    val statusLabel: String,
    val debtToEquityRatio: Double,
    val currentRatio: Double,
    val interestCoverageRatio: Double,
    val hasZeroDebt: Boolean = false,
    val hasNegativeEbitda: Boolean = false,
    val isInsolvencyRisk: Boolean,
    val advisoryNote: String
)

@Serializable
data class ProductSku(
    val id: String,
    val name: String,
    val basePrice: Int,
    val baseCost: Int,
    val demandShare: Double,
    val maxStock: Int
)

@Serializable
data class OwnedProductState(
    val skuId: String,
    val name: String,
    val stockUnits: Int,
    val maxStock: Int,
    val sellingPrice: Int,
    val unitCost: Int,
    val demandShare: Double
)

@Serializable
data class IndustryOpsState(
    val utilizationPct: Int = 78,
    val activeContractsOrNodes: Int = 4,
    val defectOrReturnPct: Double = 3.2,
    val scaleMetricValue: Double = 1.2,
    val uptimeOrSlaPct: Double = 98.2,
    val reserveOrComplianceBuffer: Long = 0L,
    val machineryOrInfraLevel: Int = 1
)

@Serializable
data class OwnedBusiness(
    val id: String,
    val level: Int = 1,
    val branches: Int = 1,
    val priceMultiplier: Float = 1.0f,
    val qualityMultiplier: Float = 1.0f,
    val weeklyMarketing: Long = 500L,
    val udhaarPercent: Int = 15,
    val rating: Double = 4.10,
    val bulkStockDiscountWeeks: Int = 0,
    val flashSaleDaysRemaining: Int = 0,
    val accumulatedDepreciation: Long = 0L,
    val shopCondition: Int = 100,
    val selectedSupplierId: String = "sup_std",
    val customerLoyaltyScore: Int = 62,
    val openComplaints: Int = 0,
    val employeeMorale: Int = 78,
    val supplierDelayDays: Int = 0,
    val autoRestock: Boolean = true,
    val industryOps: IndustryOpsState = IndustryOpsState(),
    val products: List<OwnedProductState> = emptyList(),
    val lastPnL: WeeklyPnL? = null,
    val lastCashBridge: CashFlowBridge? = null
)

@Serializable
data class StaffRole(
    val id: String,
    val title: String,
    val weeklyWage: Long,
    val capacityBonus: Int,
    val stressReduction: Int,
    val description: String
)

@Serializable
data class BusinessLicense(
    val id: String,
    val name: String,
    val cost: Long,
    val trustBonus: Int,
    val description: String
)

@Serializable
data class RivalCompany(
    val name: String,
    val style: String,
    val netWorth: Long,
    val growthRate: Double,
    val acquired: Boolean = false
)

@Serializable
data class EventChoice(
    val label: String,
    val cashDelta: Long = 0L,
    val profitBoost: Long = 0L,
    val udhaarDelta: Long = 0L,
    val ratingDelta: Double = 0.0,
    val stressDelta: Int = 0,
    val reputationDelta: Int = 0,
    val cibilDelta: Int = 0,
    val logText: String
)

@Serializable
data class BusinessEvent(
    val id: String = "",
    val category: String = "MARKET",
    val sectorTag: String = "ALL",
    val situationTag: String = "ANY",
    val minNetWorth: Long = 0L,
    val scalableMoney: Boolean = true,
    val title: String,
    val description: String,
    val choices: List<EventChoice>
)

@Serializable
data class EconomySeason(
    val name: String,
    val demandMult: Double,
    val costMult: Double,
    val creditRisk: Double,
    val description: String
)

@Serializable
data class FounderProfile(
    val age: Int = 27,
    val health: Int = 92,
    val stress: Int = 18,
    val reputation: Int = 55,
    val personalAssetsValue: Long = 0L,
    val assetsOwned: List<String> = emptyList()
)

@Serializable
data class LuxuryAssetTemplate(
    val id: String,
    val name: String,
    val category: String,
    val cost: Long,
    val assetValue: Long,
    val reputationGain: Int,
    val stressRelief: Int,
    val description: String
)

@Serializable
enum class LogType { GOOD, WARN, BAD }

@Serializable
data class CashTransactionEntry(
    val id: String = "",
    val dayNumber: Long = 1L,
    val category: String = "CASHFLOW",
    val title: String = "",
    val detail: String = "",
    val amountDelta: Long = 0L,
    val balanceAfter: Long = 0L,
    val isInflow: Boolean = true
)

@Serializable
data class LedgerLog(
    val type: LogType,
    val text: String
)

@Serializable
data class BusinessNewsItem(
    val dayNumber: Long,
    val category: String,
    val headline: String
)

@Serializable
data class TimeJumpReport(
    val title: String,
    val daysAdvanced: Int,
    val totalRevenue: Long,
    val totalNetProfit: Long,
    val udhaarCollected: Long,
    val netCashDelta: Long,
    val highlightNote: String
)

@Serializable
data class SupplyContractTemplate(
    val id: String,
    val clientName: String,
    val title: String,
    val requiredBizId: String,
    val minRating: Double,
    val minCompliance: Int,
    val durationDays: Int,
    val dailyPayout: Long,
    val upfrontDeposit: Long,
    val completionBonus: Long,
    val reputationReward: Int
)

@Serializable
data class ActiveContract(
    val templateId: String,
    val clientName: String,
    val title: String,
    val requiredBizId: String,
    val daysRemaining: Int,
    val totalDays: Int,
    val dailyPayout: Long,
    val completionBonus: Long,
    val reputationReward: Int
)

@Serializable
data class TreasuryStockTemplate(
    val symbol: String,
    val name: String,
    val sector: String,
    val basePrice: Double,
    val volatility: Double,
    val weeklyDividendYield: Double
)

@Serializable
data class TreasuryHolding(
    val symbol: String,
    val shares: Int,
    val avgBuyPrice: Double
)

@Serializable
data class IpoState(
    val isListed: Boolean = false,
    val exchangeTier: String = "Private Company",
    val tickerSymbol: String = "",
    val sharePrice: Double = 100.0,
    val previousSharePrice: Double = 100.0,
    val totalShares: Long = 100_000L,
    val promoterOwnershipPct: Double = 100.0,
    val institutionalOwnershipPct: Double = 0.0,
    val ipoSubscriptionMultiple: Double = 0.0,
    val totalDividendsPaid: Long = 0L
)

@Serializable
data class VyaparAchievement(
    val id: String,
    val title: String,
    val subtitle: String,
    val cashReward: Long,
    val reputationReward: Int
)

@Serializable
data class BusinessGoalStep(
    val id: String,
    val title: String,
    val hint: String,
    val cashReward: Long
)

@Serializable
data class ExpansionCity(
    val id: String,
    val name: String,
    val regionTag: String,
    val unlockCost: Long,
    val demandBonusPct: Int,
    val costOverheadPct: Int = 0,
    val specialty: String,
    val mapX: Float,
    val mapY: Float
)

@Serializable
data class BusinessUpgrade(
    val id: String,
    val title: String,
    val cost: Long,
    val benefitBadge: String,
    val description: String
)

@Serializable
data class AuditRecord(
    val id: String = "",
    val dayNumber: Long = 1L,
    val auditType: String = "INTERNAL AUDIT",
    val outcomeTitle: String = "",
    val findingsSummary: String = "",
    val cashImpact: Long = 0L,
    val cibilImpact: Int = 0,
    val complianceImpact: Int = 0,
    val passed: Boolean = true
)

@Serializable
data class IndianSeason(
    val id: String,
    val name: String,
    val monthsLabel: String,
    val demandMult: Double,
    val costMult: Double,
    val weatherTag: String,
    val description: String,
    val businessTip: String
)

@Serializable
data class FixedDepositAccount(
    val id: String,
    val label: String,
    val principal: Long,
    val annualRate: Double,
    val startDay: Long,
    val maturityDay: Long,
    val weeklyInterestEarned: Long = 0L
)

@Serializable
data class AdvisorRecommendation(
    val priorityBadge: String,
    val headline: String,
    val reason: String,
    val actionHint: String
)

@Serializable
data class SupplierCreditOffer(
    val id: String,
    val supplierName: String,
    val sectorHint: String,
    val creditAmount: Long,
    val dueInDays: Int,
    val discountIfPaidEarlyPct: Int,
    val penaltyLatePct: Int
)

@Serializable
data class ActiveSupplierCredit(
    val id: String,
    val supplierName: String,
    val principalOwed: Long,
    val daysRemaining: Int,
    val totalDays: Int,
    val earlyDiscountPct: Int,
    val latePenaltyPct: Int
)

@Serializable
data class InsurancePolicy(
    val id: String,
    val name: String,
    val monthlyPremium: Long,
    val coverageTag: String,
    val maxClaimPayout: Long,
    val description: String
)

@Serializable
data class GovtSchemeGrant(
    val id: String,
    val name: String,
    val bodyTag: String,
    val minComplianceScore: Int,
    val grantAmount: Long,
    val cooldownDays: Int,
    val description: String
)

@Serializable
data class FranchisePartnerDeal(
    val id: String,
    val partnerCity: String,
    val title: String,
    val requiredBizId: String,
    val upfrontFee: Long,
    val dailyRoyalty: Long,
    val minReputation: Int
)

@Serializable
data class WarehouseBufferTier(
    val id: String,
    val name: String,
    val capacityTag: String,
    val setupCost: Long,
    val weeklyHoldCost: Long,
    val cogsDiscountPct: Int,
    val description: String
)

@Serializable
data class StaffWelfareProgram(
    val id: String,
    val name: String,
    val weeklyCost: Long,
    val capacityGain: Int,
    val stressDropWeekly: Int,
    val description: String
)

@Serializable
data class TaxComplianceTracker(
    val advanceTaxPaidQuarter: Long = 0L,
    val cleanFilingStreakWeeks: Int = 0,
    val lastAdvanceTaxDay: Long = 0L
)

@Serializable
data class B2bExportOrder(
    val id: String,
    val buyerTitle: String,
    val corridorTag: String,
    val minStageNetWorth: Long,
    val payoutAmount: Long,
    val cibilBonus: Int,
    val repBonus: Int,
    val description: String
)

@Serializable
data class EquityPartnerRound(
    val id: String,
    val investorName: String,
    val focusTag: String,
    val minNetWorth: Long,
    val capitalInjection: Long,
    val cibilBoost: Int,
    val stressRelief: Int
)

@Serializable
data class DailyRoutineTracker(
    val lastCheckinDay: Long = 0L,
    val streakDays: Int = 0,
    val totalCheckins: Int = 0
)

@Serializable
data class GlobalMarketZone(
    val id: String,
    val name: String,
    val regionLabel: String,
    val unlockCost: Long,
    val demandBonusPct: Int,
    val dailyGlobalPayout: Long,
    val description: String
)

@Serializable
data class EmpireDirective(
    val id: String,
    val title: String,
    val categoryTag: String,
    val minNetWorth: Long,
    val cashImpact: Long,
    val repGain: Int,
    val cibilGain: Int,
    val description: String
)

@Serializable
data class ExecutiveRole(
    val id: String,
    val title: String,
    val weeklySalary: Long,
    val minNetWorth: Long,
    val benefitBadge: String,
    val description: String
)

@Serializable
data class ExecutiveProfileState(
    val roleId: String,
    val name: String = "Appointed Executive",
    val education: String = "MBA, IIM Bengaluru",
    val experienceYears: Int = 10,
    val skillLevel: Int = 5,
    val loyaltyScore: Int = 78,
    val reputation: Int = 70,
    val bonusPaidTotal: Long = 0L,
    val performanceNote: String = "Meets expectations",
    val atRiskOfResigning: Boolean = false,
    val weeksServed: Int = 0
)

@Serializable
data class ExecutiveCandidate(
    val candidateId: String,
    val roleId: String,
    val name: String,
    val education: String,
    val experienceYears: Int,
    val managementAbility: Int,
    val startingLoyalty: Int,
    val reputation: Int,
    val weeklySalary: Long,
    val traitBadge: String
)

@Serializable
data class DelegationPolicy(
    val autoCollectReceivables: Boolean = false,
    val autoResolveComplaints: Boolean = false,
    val autoPayWholesalers: Boolean = false
)

@Serializable
data class CorporateOfficeState(
    val officeLevel: Int = 0,
    val boardMeetingsHeld: Int = 0,
    val lastBoardMeetingDay: Long = 0L,
    val autoRepairShops: Boolean = false,
    val hqLandOwned: Boolean = false,
    val architectureStyle: String = "Modern Glass",
    val assignedFloorDepartments: List<String> = listOf("Executive Boardroom"),
    val facilityUpgradeLevel: Int = 0
)

@Serializable
data class RealEstateTemplate(
    val id: String,
    val name: String,
    val cityTag: String,
    val purchaseCost: Long,
    val dailyRentIncome: Long,
    val weeklyAppreciationPct: Double,
    val rentDiscountPct: Int,
    val description: String
)

@Serializable
data class OwnedRealEstate(
    val propertyId: String,
    val name: String,
    val currentValue: Long,
    val dailyRentIncome: Long,
    val purchasedDay: Long
)


@Serializable
data class LoanRecord(
    val id: String,
    val lenderName: String,
    val originalPrincipal: Long,
    val outstandingPrincipal: Long,
    val annualInterestRate: Double,
    val emiAmount: Long,
    val startDay: Long,
    val maturityDay: Long,
    val remainingInstallments: Int,
    val collateralNote: String = "Unsecured MSME / Corporate Line",
    val status: String = "ACTIVE"
)

@Serializable
data class InsuranceClaimRecord(
    val id: String,
    val policyId: String,
    val policyName: String,
    val dayFiled: Long,
    val incidentTitle: String,
    val lossAmount: Long,
    val deductible: Long,
    val approvedPayout: Long,
    val status: String = "SETTLED"
)

@Serializable
data class MonthlyFinancialSummary(
    val monthNumber: Int,
    val revenue: Long,
    val netProfit: Long,
    val endingCash: Long,
    val endingNetWorth: Long,
    val operatingExpenses: Long = 0L,
    val budgetRevenue: Long = 0L,
    val budgetProfit: Long = 0L,
    val topSectorName: String = ""
)

@Serializable
data class AnnualFinancialSummary(
    val yearNumber: Int,
    val revenue: Long,
    val netProfit: Long,
    val endingNetWorth: Long
)

@Serializable
data class SupplierPartner(
    val id: String,
    val name: String,
    val reliabilityPct: Int,
    val costMultiplier: Double,
    val description: String
)

@Serializable
data class DepartmentBudgetState(
    val rdBudgetWeekly: Long = 0L,
    val marketingBudgetWeekly: Long = 0L,
    val hrBudgetWeekly: Long = 0L
)

@Serializable
enum class MarketRegime { BULL_RUN, STEADY_GROWTH, CORRECTION, MARKET_CRASH }

@Serializable
data class EconomicShockTemplate(
    val id: String,
    val title: String,
    val tag: String,
    val durationDays: Int,
    val repoDeltaPct: Double,
    val inflationDeltaPct: Double,
    val fuelDelta: Double,
    val gdpDeltaPct: Double,
    val usdInrDelta: Double,
    val consumerConfidenceDelta: Double,
    val commodityDelta: Double,
    val bankingLiquidityDelta: Double,
    val description: String,
    val managementTip: String
)

@Serializable
data class MacroEconomyState(
    val rbiRepoRatePct: Double = 6.50,
    val inflationPct: Double = 5.10,
    val fuelCostIndex: Double = 1.00,
    val gdpGrowthPct: Double = 6.80,
    val unemploymentPct: Double = 7.40,
    val usdInrRate: Double = 84.50,
    val consumerConfidence: Double = 72.0,
    val industrialProductionPct: Double = 5.40,
    val govtSpendingIndex: Double = 1.00,
    val importExportPriceIndex: Double = 1.00,
    val commodityPriceIndex: Double = 1.00,
    val regionalGrowthMultiplier: Double = 1.02,
    val bankingLiquidityIndex: Double = 1.00,
    val currencyVolatilityPct: Double = 2.10,
    val housingPriceIndex: Double = 1.00,
    val exportDemandIndex: Double = 1.00,
    val employmentGrowthPct: Double = 3.20,
    val sectorBusinessConfidence: Double = 74.0,
    val economicCyclePhase: EconomicCyclePhase = EconomicCyclePhase.EXPANSION,
    val cycleDaysRemaining: Int = 240,
    val marketRegime: MarketRegime = MarketRegime.STEADY_GROWTH,
    val activeShockId: String = "",
    val activeShockTitle: String = "",
    val activeShockDaysRemaining: Int = 0,
    val lastPolicyDay: Long = 1L,
    val policyNote: String = "RBI holds Repo Rate steady at 6.50%."
)

@Serializable
data class GlobalSubsidiary(
    val id: String,
    val name: String,
    val zoneId: String,
    val regionLabel: String,
    val setupCost: Long,
    val dailyIncome: Long,
    val worldScoreBonus: Int,
    val description: String
)


@Serializable
data class PatentTemplate(
    val id: String,
    val name: String,
    val sectorTag: String,
    val researchCost: Long,
    val assetValuation: Long,
    val costReductionPct: Int,
    val demandBoostPct: Int,
    val moatStrength: Int,
    val description: String
)

@Serializable
data class BoardProposalTemplate(
    val id: String,
    val title: String,
    val category: String,
    val cashDelta: Long,
    val reputationDelta: Int,
    val cibilDelta: Int,
    val moraleDelta: Int,
    val minOfficeLevel: Int,
    val threshold: ResolutionThreshold = ResolutionThreshold.ORDINARY,
    val description: String
)

@Serializable
data class BoardVoteResult(
    val proposalId: String,
    val title: String,
    val dayNumber: Long,
    val votesForPct: Int,
    val votesAgainstPct: Int = 0,
    val abstainedPct: Int = 0,
    val requiredThresholdPct: Int = 51,
    val recusedDirectors: List<String> = emptyList(),
    val passed: Boolean,
    val outcomeSummary: String
)

@Serializable
data class FamilyOfficeAsset(
    val id: String,
    val name: String,
    val riskTag: String,
    val principalInvested: Long,
    val currentValue: Long,
    val dailyYieldRate: Double
)

@Serializable
data class SuccessionState(
    val heirName: String = "",
    val heirTrainingLevel: Int = 0,
    val familyTrustEstablished: Boolean = false,
    val legacyScore: Int = 0
)

@Serializable
data class SaveSlotMetadata(
    val slotIndex: Int,
    val savedAtMillis: Long,
    val dayNumber: Long,
    val companyName: String,
    val netWorth: Long,
    val checksumValid: Boolean
)


@Serializable
data class TradeContractOffer(
    val id: String,
    val direction: String,
    val partnerCountry: String,
    val commodityLabel: String,
    val capitalRequired: Long,
    val customsDutyPct: Double,
    val durationDays: Int,
    val baseReturnPct: Double,
    val fxSensitivity: Double
)

@Serializable
data class TradeContractActive(
    val id: String,
    val direction: String,
    val partnerCountry: String,
    val commodityLabel: String,
    val capitalCommitted: Long,
    val customsDutyPaid: Long,
    val daysRemaining: Int,
    val totalDays: Int,
    val expectedPayout: Long,
    val fxSensitivity: Double
)

@Serializable
data class VentureStartupOffer(
    val id: String,
    val startupName: String,
    val sector: String,
    val ticketSize: Long,
    val growthPotentialPct: Double,
    val failureRiskPct: Double,
    val description: String
)

@Serializable
data class VentureInvestment(
    val id: String,
    val startupName: String,
    val sector: String,
    val investedAmount: Long,
    val currentValuation: Long,
    val daysHeld: Int = 0,
    val status: String = "ACTIVE"
)

@Serializable
data class GovtTenderTemplate(
    val id: String,
    val ministry: String,
    val title: String,
    val minComplianceScore: Int,
    val minNetWorth: Long,
    val bidBondCost: Long,
    val contractPayout: Long,
    val repGain: Int,
    val cibilGain: Int
)

@Serializable
data class LegalCaseState(
    val id: String,
    val title: String,
    val category: String,
    val claimAmount: Long,
    val defenseCost: Long,
    val description: String
)

@Serializable
data class GameState(
    val playerName: String = "Dhanush",
    val cityName: String = "Brahmavara, Karnataka",
    val companyName: String = "Coastal Bharat Enterprises",
    val totalDays: Long = 1L,
    val dayProgressMillis: Long = 0L,
    val lastTickEpochMillis: Long = 0L,
    val isLiveClockRunning: Boolean = true,
    val week: Int = 1,
    val year: Int = 1,
    val cash: Long = 3000L,
    val udhaarReceivable: Long = 0L,
    val supplierPayable: Long = 0L,
    val inventoryValue: Long = 2_500L,
    val cibilScore: Int = 725,
    val totalDebt: Long = 0L,
    val loanInterestRate: Double = 0.11,
    val economyIndex: Int = 0,
    val selectedBizId: String = "agency_growth",
    val ownedBusinesses: List<OwnedBusiness> = emptyList(),
    val staffCounts: Map<String, Int> = emptyMap(),
    val licenses: List<String> = listOf("udyam"),
    val rivals: List<RivalCompany> = emptyList(),
    val founder: FounderProfile = FounderProfile(),
    val activeEvent: BusinessEvent? = null,
    val activeEventSituationLabel: String = "",
    val recentEventTitles: List<String> = emptyList(),
    val lastTimeJumpReport: TimeJumpReport? = null,
    val activeContracts: List<ActiveContract> = emptyList(),
    val ipoState: IpoState = IpoState(),
    val treasuryPrices: Map<String, Double> = emptyMap(),
    val treasuryHoldings: List<TreasuryHolding> = emptyList(),
    val unlockedAchievements: List<String> = emptyList(),
    val latestUnlockedAchievement: VyaparAchievement? = null,
    val completedGoalIds: List<String> = emptyList(),
    val unlockedCities: List<String> = emptyList(),
    val unlockedUpgrades: List<String> = emptyList(),
    val profitStreakDays: Int = 0,
    val netWorthHistory: List<Long> = emptyList(),
    val dailyProfitHistory: List<Long> = emptyList(),
    val cashTransactions: List<CashTransactionEntry> = emptyList(),
    val auditHistory: List<AuditRecord> = emptyList(),
    val fixedDeposits: List<FixedDepositAccount> = emptyList(),
    val activeSupplierCredits: List<ActiveSupplierCredit> = emptyList(),
    val activeInsuranceIds: List<String> = emptyList(),
    val claimedGrantDays: Map<String, Long> = emptyMap(),
    val activeFranchiseIds: List<String> = emptyList(),
    val unlockedWarehouseIds: List<String> = emptyList(),
    val activeWelfareIds: List<String> = emptyList(),
    val taxTracker: TaxComplianceTracker = TaxComplianceTracker(),
    val completedExportOrderIds: List<String> = emptyList(),
    val completedPartnerRoundIds: List<String> = emptyList(),
    val unlockedWorldZoneIds: List<String> = emptyList(),
    val completedDirectiveIds: List<String> = emptyList(),
    val worldCrownClaimed: Boolean = false,
    val routineTracker: DailyRoutineTracker = DailyRoutineTracker(),
    val lastAuditDay: Long = 0L,
    val lastEventDay: Long = 0L,
    val saveVersion: Int = 11,
    val activeLoans: List<LoanRecord> = emptyList(),
    val insuranceClaims: List<InsuranceClaimRecord> = emptyList(),
    val currentMonthRevenueAcc: Long = 0L,
    val currentMonthProfitAcc: Long = 0L,
    val gstLiabilityPayable: Long = 0L,
    val shareholders: List<ShareholderRecord> = emptyList(),
    val boardMembers: List<BoardMember> = emptyList(),
    val ownedFactories: List<OwnedFactory> = emptyList(),
    val activeProcurementContracts: List<ActiveProcurementContract> = emptyList(),
    val unlockedStateIds: List<String> = listOf("st_karnataka"),
    val shareCapitalPaidIn: Long = 15_000L,
    val cumulativeRetainedEarnings: Long = 0L,
    val previousPeriodNetWorth: Long = 15_000L,
    val plannedCapexReserve: Long = 0L,
    val monthlyRevenueTarget: Long = 120_000L,
    val monthlyProfitTarget: Long = 35_000L,
    val quarterlySummaries: List<MonthlyFinancialSummary> = emptyList(),
    val activeTradeContracts: List<TradeContractActive> = emptyList(),
    val vcPortfolio: List<VentureInvestment> = emptyList(),
    val completedTenderIds: List<String> = emptyList(),
    val activeLegalCase: LegalCaseState? = null,
    val unlockedPatentIds: List<String> = emptyList(),
    val boardVoteHistory: List<BoardVoteResult> = emptyList(),
    val lastBoardVoteDay: Long = 0L,
    val familyOfficeAssets: List<FamilyOfficeAsset> = emptyList(),
    val succession: SuccessionState = SuccessionState(),
    val monthlySummaries: List<MonthlyFinancialSummary> = emptyList(),
    val annualSummaries: List<AnnualFinancialSummary> = emptyList(),
    val departmentBudgets: DepartmentBudgetState = DepartmentBudgetState(),
    val executiveProfiles: Map<String, ExecutiveProfileState> = emptyMap(),
    val delegationPolicy: DelegationPolicy = DelegationPolicy(),
    val newsFeed: List<BusinessNewsItem> = emptyList(),
    val ownedLuxuryAssetIds: List<String> = emptyList(),
    val ownedSubsidiaryIds: List<String> = emptyList(),
    val activeRivalWarIndex: Int? = null,
    val rivalWarDaysRemaining: Int = 0,
    val stockPriceHistory: Map<String, List<Double>> = emptyMap(),
    val ipoPriceHistory: List<Double> = emptyList(),
    val corporateOffice: CorporateOfficeState = CorporateOfficeState(),
    val hiredExecutiveIds: List<String> = emptyList(),
    val ownedRealEstate: List<OwnedRealEstate> = emptyList(),
    val macroEconomy: MacroEconomyState = MacroEconomyState(),
    val logs: List<LedgerLog> = emptyList()
)
