package com.dhanush.bharatvyaparpro.data

import com.dhanush.bharatvyaparpro.model.*

object CorporateCatalog {

    val stages: List<Pair<Long, String>> = listOf(
        0L to "Stage 1: Lean Startup Founder",
        200_000L to "Stage 2: Growth-Stage CEO",
        1_500_000L to "Stage 3: Multi-Company Chairman",
        10_000_000L to "Stage 4: National Conglomerate",
        50_000_000L to "Stage 5: Global Business Titan"
    )

    val indianSeasons: List<IndianSeason> = listOf(
        IndianSeason(
            id = "monsoon_kharif",
            name = "South-West Monsoon (Kharif)",
            monthsLabel = "Jun – Sep (Days 1–120)",
            demandMult = 0.88,
            costMult = 1.07,
            weatherTag = "Heavy Coastal Rain",
            description = "Heavy rain slows highway logistics and raises freight & fulfillment costs.",
            businessTip = "Focus on digital/SaaS retainers, keep liquidity high, and avoid excess receivables."
        ),
        IndianSeason(
            id = "festive_autumn",
            name = "Festive & Corporate Peak (Sharad)",
            monthsLabel = "Oct – Dec (Days 121–215)",
            demandMult = 1.32,
            costMult = 1.06,
            weatherTag = "Festive Spending Boom",
            description = "Dasara, Diwali, and Q3 enterprise budgets drive peak consumer & B2B spending across India.",
            businessTip = "Scale marketing budgets, boost operational capacity, and run 3-day Promo Campaigns."
        ),
        IndianSeason(
            id = "winter_rabi",
            name = "Winter Fiscal Surge (Rabi)",
            monthsLabel = "Jan – Feb (Days 216–275)",
            demandMult = 1.12,
            costMult = 0.96,
            weatherTag = "Clear & High Trade",
            description = "Stable supply chains, fiscal year-end corporate buying, and lower energy costs.",
            businessTip = "Lock in enterprise contracts, buy bulk capacity, and review debt refinancing."
        ),
        IndianSeason(
            id = "summer_grishma",
            name = "Summer Fiscal Reset (Grishma)",
            monthsLabel = "Mar – May (Days 276–365)",
            demandMult = 0.97,
            costMult = 1.11,
            weatherTag = "Peak Power Load",
            description = "High summer power tariffs raise office, plant, and data-center cooling bills.",
            businessTip = "Deploy Commercial Solar & Captive Green Power to slash utility bills by 25%."
        )
    )

    val economies: List<EconomySeason> = listOf(
        EconomySeason("Steady Growth", 1.00, 1.00, 0.04, "Balanced GDP expansion and stable corporate input prices."),
        EconomySeason("Festive Demand Boom", 1.28, 1.05, 0.03, "High consumer confidence and strong enterprise spending."),
        EconomySeason("Inflationary Pressure", 0.94, 1.18, 0.07, "Rising raw material and fuel costs squeeze thin margins."),
        EconomySeason("Monsoon Slowdown", 0.85, 1.02, 0.06, "Supply chain friction slows physical movement; digital & B2B hold firm."),
        EconomySeason("Easy Credit Expansion", 1.14, 0.98, 0.04, "Strong liquidity and favorable corporate borrowing conditions.")
    )

    val expansionCities: List<ExpansionCity> = listOf(
        ExpansionCity(
            id = "city_udupi",
            name = "Udupi & Manipal",
            regionTag = "Coastal Tech & Edu Hub",
            unlockCost = 85_000L,
            demandBonusPct = 10,
            costOverheadPct = 2,
            specialty = "High-literacy coastal talent & student market (+10% demand, +2% regional opex).",
            mapX = 0.30f,
            mapY = 0.68f
        ),
        ExpansionCity(
            id = "city_mangaluru",
            name = "Mangaluru Port & IT",
            regionTag = "Port & Export Hub",
            unlockCost = 260_000L,
            demandBonusPct = 15,
            costOverheadPct = 5,
            specialty = "Sea-port logistics & emerging coastal IT corridor (+15% demand, +5% opex).",
            mapX = 0.33f,
            mapY = 0.78f
        ),
        ExpansionCity(
            id = "city_hubballi",
            name = "Hubballi-Dharwad",
            regionTag = "Industrial Corridor",
            unlockCost = 650_000L,
            demandBonusPct = 18,
            costOverheadPct = 6,
            specialty = "North Karnataka manufacturing & logistics junction (+18% demand, +6% opex).",
            mapX = 0.36f,
            mapY = 0.56f
        ),
        ExpansionCity(
            id = "city_bengaluru",
            name = "Bengaluru Tech Capital",
            regionTag = "Silicon Valley of India",
            unlockCost = 1_800_000L,
            demandBonusPct = 25,
            costOverheadPct = 14,
            specialty = "Massive startup, VC & enterprise tech spending (+25% demand, +14% metro opex).",
            mapX = 0.48f,
            mapY = 0.74f
        ),
        ExpansionCity(
            id = "city_mumbai",
            name = "Mumbai Financial Capital",
            regionTag = "Dalal Street & Finance",
            unlockCost = 5_500_000L,
            demandBonusPct = 32,
            costOverheadPct = 22,
            specialty = "India's banking, corporate HQ & capital markets hub (+32% demand, +22% metro opex).",
            mapX = 0.25f,
            mapY = 0.44f
        ),
        ExpansionCity(
            id = "city_delhi",
            name = "Delhi NCR National Hub",
            regionTag = "North India Enterprise",
            unlockCost = 14_000_000L,
            demandBonusPct = 40,
            costOverheadPct = 18,
            specialty = "Largest North India consumer & government tender market (+40% demand, +18% opex).",
            mapX = 0.46f,
            mapY = 0.20f
        )
    )

    val executiveRoles: List<ExecutiveRole> = listOf(
        ExecutiveRole(
            id = "exec_coo",
            title = "Chief Operating Officer (COO)",
            weeklySalary = 18_000L,
            minNetWorth = 300_000L,
            benefitBadge = "+25% Capacity • Auto-Maintain",
            description = "Runs daily company operations, boosts capacity by 25%, and unlocks auto-complaint resolution."
        ),
        ExecutiveRole(
            id = "exec_cfo",
            title = "Chief Financial Officer (CFO)",
            weeklySalary = 22_000L,
            minNetWorth = 750_000L,
            benefitBadge = "-1.25% Loan Rate • +15% GST Credit",
            description = "Cuts borrowing costs, maximizes GST credits, and unlocks auto-receivables & bill settlement."
        ),
        ExecutiveRole(
            id = "exec_hr",
            title = "Chief Human Resources Officer (CHRO)",
            weeklySalary = 19_000L,
            minNetWorth = 600_000L,
            benefitBadge = "+Morale • -8 Stress/wk • Productivity",
            description = "Elevates employee morale, prevents attrition, and boosts team productivity across all companies."
        ),
        ExecutiveRole(
            id = "exec_cmo",
            title = "Chief Marketing Officer (CMO)",
            weeklySalary = 22_000L,
            minNetWorth = 900_000L,
            benefitBadge = "+15% Client Demand • +Loyalty",
            description = "Builds national brand recall, lifting client acquisition and loyalty across all companies."
        ),
        ExecutiveRole(
            id = "exec_cto",
            title = "Chief Technology Officer (CTO)",
            weeklySalary = 24_000L,
            minNetWorth = 1_000_000L,
            benefitBadge = "+12% Efficiency • -8% Direct Cost",
            description = "Automates tech stacks, lowers unit costs by 8%, and cuts defect/complaint rates."
        ),
        ExecutiveRole(
            id = "exec_regional",
            title = "Regional Expansion Director",
            weeklySalary = 26_000L,
            minNetWorth = 1_500_000L,
            benefitBadge = "+18% Multi-City Demand",
            description = "Drives aggressive commercial expansion across all your Indian & global trade hubs."
        ),
        ExecutiveRole(
            id = "exec_branch_mgr",
            title = "National Branch Operations Manager",
            weeklySalary = 12_000L,
            minNetWorth = 120_000L,
            benefitBadge = "+14% Branch Efficiency • -Defect Rate",
            description = "Supervises local branch staff, cuts service defects, and improves client SLA across outlets."
        ),
        ExecutiveRole(
            id = "exec_md",
            title = "Managing Director (MD)",
            weeklySalary = 34_000L,
            minNetWorth = 2_800_000L,
            benefitBadge = "+12% Synergy • +Board Control",
            description = "Bridges Founder/Chairman strategy with operating heads, lifting group synergy and board stability."
        ),
        ExecutiveRole(
            id = "exec_ceo",
            title = "Group CEO (Empire Automation)",
            weeklySalary = 45_000L,
            minNetWorth = 5_000_000L,
            benefitBadge = "-12 Stress/wk • +15% All Revenue",
            description = "Directs your entire conglomerate day-to-day. High-ability CEOs surge profit; weak ones hurt margins!"
        )
    )

    val realEstateCatalog: List<RealEstateTemplate> = listOf(
        RealEstateTemplate(
            id = "re_shop_complex",
            name = "High-Street Commercial Shop",
            cityTag = "Udupi – Brahmavara",
            purchaseCost = 1_500_000L,
            dailyRentIncome = 2_200L,
            weeklyAppreciationPct = 0.0025,
            rentDiscountPct = 10,
            description = "Own a prime Tier-2 town commercial shop (₹15L): earn daily rent and cut shop rent by 10%."
        ),
        RealEstateTemplate(
            id = "re_logistics_park",
            name = "NH-66 Warehouse & Logistics Shed",
            cityTag = "Mangaluru Port Corridor",
            purchaseCost = 4_500_000L,
            dailyRentIncome = 6_800L,
            weeklyAppreciationPct = 0.0032,
            rentDiscountPct = 15,
            description = "Industrial warehouse plot (₹45L) leased to corporate distributors (-15% own rent)."
        ),
        RealEstateTemplate(
            id = "re_city_mall",
            name = "Bengaluru Commercial & IT Floor",
            cityTag = "Bengaluru ORR",
            purchaseCost = 15_000_000L,
            dailyRentIncome = 24_000L,
            weeklyAppreciationPct = 0.0040,
            rentDiscountPct = 20,
            description = "Grade-A Bengaluru commercial floor (₹1.50 Cr) with strong IT lease yields (-20% rent)."
        ),
        RealEstateTemplate(
            id = "re_business_tower",
            name = "Mumbai BKC Corporate Tower Floor",
            cityTag = "Mumbai BKC",
            purchaseCost = 65_000_000L,
            dailyRentIncome = 105_000L,
            weeklyAppreciationPct = 0.0048,
            rentDiscountPct = 25,
            description = "Prime Mumbai BKC landmark commercial asset (₹6.50 Cr) leased to blue-chip banks."
        )
    )

    val luxuryAssets: List<LuxuryAssetTemplate> = listOf(
        LuxuryAssetTemplate(
            id = "lux_sedan",
            name = "Luxury Electric SUV / Sedan",
            category = "CAR",
            cost = 2_400_000L,
            assetValue = 2_100_000L,
            reputationGain = 4,
            stressRelief = 8,
            description = "₹24 Lakh flagship EV car for comfortable highway and city travel."
        ),
        LuxuryAssetTemplate(
            id = "lux_villa",
            name = "Coastal Sea-View Estate Villa",
            category = "HOME",
            cost = 18_000_000L,
            assetValue = 19_500_000L,
            reputationGain = 8,
            stressRelief = 18,
            description = "₹1.80 Cr private villa along the Karnataka coast that builds family wealth."
        ),
        LuxuryAssetTemplate(
            id = "lux_yacht",
            name = "Arabian Sea Motor Yacht",
            category = "YACHT",
            cost = 85_000_000L,
            assetValue = 80_000_000L,
            reputationGain = 14,
            stressRelief = 25,
            description = "₹8.50 Cr luxury yacht to host global investors and business partners."
        ),
        LuxuryAssetTemplate(
            id = "lux_jet",
            name = "Private Business Jet",
            category = "JET",
            cost = 350_000_000L,
            assetValue = 330_000_000L,
            reputationGain = 20,
            stressRelief = 30,
            description = "₹35 Cr long-range private jet for direct Mumbai, Dubai, London, and New York trips."
        )
    )

    val globalSubsidiaries: List<GlobalSubsidiary> = listOf(
        GlobalSubsidiary(
            id = "sub_mena_foods",
            name = "Bharat Ventures MENA LLC",
            zoneId = "wz_gulf_uae",
            regionLabel = "Dubai, UAE",
            setupCost = 4_500_000L,
            dailyIncome = 28_000L,
            worldScoreBonus = 8,
            description = "Middle East trade, FinTech & enterprise distribution subsidiary in DIFC Dubai."
        ),
        GlobalSubsidiary(
            id = "sub_apac_commerce",
            name = "Bharat Commerce APAC Pte Ltd",
            zoneId = "wz_apac_sgp",
            regionLabel = "Singapore",
            setupCost = 14_000_000L,
            dailyIncome = 85_000L,
            worldScoreBonus = 12,
            description = "Asia-Pacific treasury, supply chain & digital commerce holding company."
        ),
        GlobalSubsidiary(
            id = "sub_eu_retail",
            name = "Bharat Tech & Energy Europe Ltd",
            zoneId = "wz_eu_london",
            regionLabel = "London, UK",
            setupCost = 36_000_000L,
            dailyIncome = 220_000L,
            worldScoreBonus = 16,
            description = "European headquarters driving clean-tech, EV exports, and institutional partnerships."
        ),
        GlobalSubsidiary(
            id = "sub_us_holdings",
            name = "Bharat Global Holdings Inc.",
            zoneId = "wz_us_ny",
            regionLabel = "New York, USA",
            setupCost = 85_000_000L,
            dailyIncome = 520_000L,
            worldScoreBonus = 24,
            description = "North American flagship conglomerate competing directly for World No. 1 status."
        )
    )

    val worldZones: List<GlobalMarketZone> = listOf(
        GlobalMarketZone(
            id = "wz_gulf_uae",
            name = "Dubai & Gulf Trade Hub",
            regionLabel = "Middle East",
            unlockCost = 2_500_000L,
            demandBonusPct = 12,
            dailyGlobalPayout = 14_000L,
            description = "Expand exports, FinTech & B2B services across Gulf corridors (+12% demand & daily FX income)."
        ),
        GlobalMarketZone(
            id = "wz_apac_sgp",
            name = "Singapore & APAC Hub",
            regionLabel = "Asia-Pacific",
            unlockCost = 8_000_000L,
            demandBonusPct = 18,
            dailyGlobalPayout = 42_000L,
            description = "Connect Asian supply chains and sovereign cloud clients (+18% demand & daily FX income)."
        ),
        GlobalMarketZone(
            id = "wz_eu_london",
            name = "London & Europe Market",
            regionLabel = "Europe",
            unlockCost = 22_000_000L,
            demandBonusPct = 24,
            dailyGlobalPayout = 115_000L,
            description = "Build European institutional trust and green-energy exports (+24% demand & daily FX income)."
        ),
        GlobalMarketZone(
            id = "wz_us_ny",
            name = "New York & Americas HQ",
            regionLabel = "Global No. 1 Arena",
            unlockCost = 60_000_000L,
            demandBonusPct = 35,
            dailyGlobalPayout = 310_000L,
            description = "Compete at the summit of global business to claim World No. 1 Tycoon status (+35% demand)."
        )
    )

    val empireDirectives: List<EmpireDirective> = listOf(
        EmpireDirective(
            id = "dir_global_supply",
            title = "Launch Global Container & Air Freight Network",
            categoryTag = "GLOBAL LOGISTICS",
            minNetWorth = 500_000L,
            cashImpact = 65_000L,
            repGain = 6,
            cibilGain = 6,
            description = "Streamlines cross-border trade and unlocks stronger international margins."
        ),
        EmpireDirective(
            id = "dir_world_brand",
            title = "Worldwide Brand & Flagship Launch",
            categoryTag = "BRAND EMPIRE",
            minNetWorth = 3_000_000L,
            cashImpact = 240_000L,
            repGain = 10,
            cibilGain = 10,
            description = "Positions your conglomerate as a premier international household name."
        ),
        EmpireDirective(
            id = "dir_world_monopoly",
            title = "Global Conglomerate & World #1 Push",
            categoryTag = "WORLD DOMINION",
            minNetWorth = 25_000_000L,
            cashImpact = 1_200_000L,
            repGain = 15,
            cibilGain = 15,
            description = "Unifies all companies, cities, and global subsidiaries into a World #1 empire."
        )
    )

    val staffRoles: List<StaffRole> = listOf(
        StaffRole("helper", "Shop / Ops Helper (₹13K/mo)", 3_000L, 18, 4, "Helps with daily orders, packing, and counters (+18 daily capacity)."),
        StaffRole("operator", "Skilled Chef / Tech / Pharmacist (₹22K/mo)", 5_000L, 28, 6, "Boosts daily output and service quality (+28 daily capacity)."),
        StaffRole("accountant", "Accountant & GST Executive (₹28K/mo)", 6_500L, 8, 8, "Saves 15% GST leaks and collects pending customer bills faster."),
        StaffRole("sales_exec", "Sales & Marketing Lead (₹35K/mo)", 8_000L, 20, 5, "Brings +12% more daily buyers across your businesses."),
        StaffRole("manager", "Store / Operations Manager (₹52K/mo)", 12_000L, 40, 14, "Manages daily branches smoothly (+40 capacity, big stress relief).")
    )

    val licenses: List<BusinessLicense> = listOf(
        BusinessLicense("udyam", "Udyam MSME & Startup India", 1_500L, 10, "Official Govt Startup/MSME recognition. Unlocks lower bank rates and grants."),
        BusinessLicense("shop_act", "Private Limited Incorporation (MCA)", 3_000L, 12, "Corporate entity status; protects against compliance fines and unlocks B2B deals."),
        BusinessLicense("fssai", "Trademark & Brand IP Protection", 4_500L, 15, "Protects your brand nationwide and boosts enterprise buyer trust."),
        BusinessLicense("gst_reg", "Regular GSTIN & Export IEC Code", 5_000L, 18, "Enables corporate B2B invoicing, global exports, and full GST Input Credits."),
        BusinessLicense("iso_noc", "ISO 9001, SOC2 & SEBI Readiness", 25_000L, 25, "Enterprise-grade governance required for Mainboard IPO and global subsidiaries.")
    )

    val initialRivals: List<RivalCompany> = listOf(
        RivalCompany("Pai Digital Holdings (Bengaluru)", "Cash-Rich & Conservative", 450_000L, 1.028),
        RivalCompany("Hegde D2C & Commerce Group", "Brand & Margin Focused", 1_200_000L, 1.036),
        RivalCompany("Shetty Mobility & Infra Corp", "Aggressive Debt Expansion", 3_800_000L, 1.044),
        RivalCompany("Kaveri FinTech & Capital Group", "Multi-City Tech Conglomerate", 12_500_000L, 1.048),
        RivalCompany("Deccan Global Industries Ltd.", "Energy, EV & Cloud Titan", 42_000_000L, 1.052)
    )

    val treasuryStocks: List<TreasuryStockTemplate> = listOf(
        TreasuryStockTemplate("NIFTYBEES", "Nippon Nifty 50 Index ETF", "Index ETF", 268.0, 0.018, 0.0004),
        TreasuryStockTemplate("HDFCBANK", "HDFC Bank Ltd.", "Banking", 1_740.0, 0.024, 0.0005),
        TreasuryStockTemplate("BEL", "Bharat Electronics Ltd.", "Defence & PSU", 315.0, 0.032, 0.0004),
        TreasuryStockTemplate("TATASTEEL", "Tata Steel Ltd.", "Metals & Infra", 156.0, 0.036, 0.0006),
        TreasuryStockTemplate("NTPC", "NTPC Power & Green Energy", "Power & Energy", 385.0, 0.026, 0.0007),
        TreasuryStockTemplate("GOLDETF", "Sovereign Gold ETF", "Gold Safety", 64.0, 0.014, 0.0002)
    )

    val businessGoals: List<BusinessGoalStep> = listOf(
        BusinessGoalStep("goal_cash_25k", "Build ₹25,000 Treasury Cash", "Keep ₹25,000 liquid cash in your corporate bank account.", 5_000L),
        BusinessGoalStep("goal_hire_1", "Hire Your First Team Member", "Open Bank/Acc → Talent and hire an Operations Analyst or Engineer.", 6_500L),
        BusinessGoalStep("goal_upgrade_1", "Scale Company or Open Division", "Upgrade your company level or open Division #2 in Companies.", 12_000L),
        BusinessGoalStep("goal_city_1", "Expand to a New Indian City", "Unlock Udupi, Mangaluru, or Bengaluru in the World tab.", 25_000L),
        BusinessGoalStep("goal_nw_15l", "Reach ₹15.00 Lakh & Launch IPO", "Grow company net worth to ₹15 Lakh to list on NSE Emerge SME.", 125_000L)
    )

    val achievements: List<VyaparAchievement> = listOf(
        VyaparAchievement("ach_first_lakh", "Lakhpati Startup Founder", "Build ₹1,00,000 cash in your corporate bank account.", 15_000L, 4),
        VyaparAchievement("ach_contract_pro", "Enterprise B2B Partner", "Sign your first corporate client contract.", 10_000L, 5),
        VyaparAchievement("ach_multi_venture", "Multi-Company Chairman", "Operate 2 or more companies simultaneously.", 25_000L, 6),
        VyaparAchievement("ach_branch_network", "National Division Network", "Scale to 3 or more total operating divisions.", 30_000L, 6),
        VyaparAchievement("ach_city_network", "Multi-City Conglomerate", "Expand operations into 2 or more Indian cities.", 45_000L, 7),
        VyaparAchievement("ach_tech_pioneer", "Enterprise Automation Leader", "Deploy 3 or more corporate tech upgrades.", 35_000L, 6),
        VyaparAchievement("ach_cibil_elite", "800+ Prime Corporate Credit", "Achieve an 800+ Corporate CIBIL credit score.", 30_000L, 7),
        VyaparAchievement("ach_govt_compliant", "100% Corporate Governance", "Complete all 5 corporate registrations & governance certs.", 35_000L, 8),
        VyaparAchievement("ach_district_owner", "Growth-Stage Conglomerate", "Reach ₹15.00 Lakh total net worth.", 75_000L, 8),
        VyaparAchievement("ach_rival_buyout", "M&A Dealmaker", "Acquire your first competitor company.", 100_000L, 10),
        VyaparAchievement("ach_dalal_ipo", "Dalal Street Public Company", "List your conglomerate on the NSE/BSE stock exchange.", 250_000L, 15),
        VyaparAchievement("ach_ipo_tycoon", "Global Business Titan", "Reach ₹5.00 Crore total conglomerate net worth.", 1_500_000L, 20)
    )

    val b2bExportOrders: List<B2bExportOrder> = listOf(
        B2bExportOrder("exp_coastal_spice", "South India Tech & Retail Consortium", "Bengaluru – Mangaluru Corridor", 50_000L, 18_500L, 4, 3, "Execute a verified enterprise fulfillment batch under GST billing."),
        B2bExportOrder("exp_deccan_retail", "Western India Corporate Supply Group", "Mumbai – Pune Route", 250_000L, 52_000L, 6, 5, "Deliver multi-division enterprise services & hardware under SLA."),
        B2bExportOrder("exp_national_mandi", "Pan-India Institutional Trade House", "National B2B Tender", 1_500_000L, 165_000L, 9, 8, "Large-scale national fulfillment order for institutional clients.")
    )

    val equityPartnerRounds: List<EquityPartnerRound> = listOf(
        EquityPartnerRound("eq_angel_hometown", "Bharat Seed Angels", "Pre-Seed & Working Capital", 100_000L, 45_000L, 5, 6),
        EquityPartnerRound("eq_growth_fund", "Sahyadri Venture Partners", "Series A Multi-City Scale", 750_000L, 180_000L, 8, 10),
        EquityPartnerRound("eq_pre_ipo_syndicate", "Dalal Street Pre-IPO Fund", "Pre-Listing Global Expansion", 2_500_000L, 600_000L, 12, 14)
    )

    val warehouseTiers: List<WarehouseBufferTier> = listOf(
        WarehouseBufferTier("wh_local_godown", "Regional Fulfillment & Server Node", "-4% Direct Cost", 32_000L, 950L, 4, "Improves supply reliability and cushions sudden vendor cost spikes."),
        WarehouseBufferTier("wh_regional_hub", "Automated National Logistics Hub", "-7% Direct Cost", 115_000L, 2_600L, 7, "Centralized high-speed fulfillment & bulk purchasing depot.")
    )

    val staffWelfarePrograms: List<StaffWelfareProgram> = listOf(
        StaffWelfareProgram("welf_meals_commute", "Hybrid Perks & Wellness Plan", 1_800L, 14, 4, "Boosts team morale & productivity while cutting weekly founder stress."),
        StaffWelfareProgram("welf_health_bonus", "ESOP Pool & Executive Health Cover", 3_400L, 24, 7, "Attracts top talent, raises morale, and drives higher quarterly output.")
    )

    val govtSchemeGrants: List<GovtSchemeGrant> = listOf(
        GovtSchemeGrant("gr_udyam_digital", "Startup India Digital Innovation Grant", "Startup India", 25, 8_000L, 21, "Supports cloud infrastructure, ERP billing, and MSME digitization."),
        GovtSchemeGrant("gr_karnataka_export", "Export Promotion & IEC Trade Rebate", "GSTIN + 45% Gov", 45, 22_000L, 30, "Incentivizes Indian companies scaling B2B exports and inter-state commerce."),
        GovtSchemeGrant("gr_make_in_bharat", "PLI Make-in-Bharat Clean & EV Incentive", "65% Gov Score", 65, 55_000L, 45, "Production-linked incentive for clean energy, EVs, and sovereign cloud buildout.")
    )

    val supplierCreditOffers: List<SupplierCreditOffer> = listOf(
        SupplierCreditOffer("sup_coastal_mandi", "Cloud & SaaS Vendor Credit Line", "Services & Digital", 18_000L, 14, 4, 8),
        SupplierCreditOffer("sup_bharat_fmcg", "National Contract Manufacturing Line", "D2C & Logistics", 45_000L, 21, 5, 9),
        SupplierCreditOffer("sup_metro_tech", "Enterprise Hardware & Solar Credit", "FinTech, EV & Cloud", 110_000L, 21, 6, 10)
    )

    val insurancePolicies: List<InsurancePolicy> = listOf(
        InsurancePolicy("ins_stock_fire", "Corporate Cyber & Asset Shield", 1_800L, "CYBER & ASSETS", 35_000L, "Covers server outages, supply disruptions, and asset losses."),
        InsurancePolicy("ins_credit_shield", "B2B Trade Receivables Shield", 2_400L, "A/R & DEFAULT", 50_000L, "Protects against unpaid corporate B2B invoices and bad debt."),
        InsurancePolicy("ins_key_founder", "Key-Executive & Continuity Cover", 3_200L, "CONTINUITY", 75_000L, "Reduces executive stress and cushions unexpected operational shocks.")
    )

    val boardProposals: List<BoardProposalTemplate> = listOf(
        BoardProposalTemplate(
            id = "bp_esop_pool",
            title = "Expand Employee ESOP & Retention Pool",
            category = "TALENT & GOVERNANCE",
            cashDelta = -35_000L,
            reputationDelta = 6,
            cibilDelta = 4,
            moraleDelta = 12,
            minOfficeLevel = 1,
            description = "Board votes on allocating ₹35K into employee ESOPs to lift morale +12 across all companies."
        ),
        BoardProposalTemplate(
            id = "bp_rd_grant",
            title = "Authorize Corporate R&D Innovation Reserve",
            category = "INNOVATION",
            cashDelta = -60_000L,
            reputationDelta = 8,
            cibilDelta = 6,
            moraleDelta = 6,
            minOfficeLevel = 1,
            description = "Funds internal engineering sprints, boosting institutional trust (+8 Rep, +6 CIBIL)."
        ),
        BoardProposalTemplate(
            id = "bp_cost_audit",
            title = "Mandate Zero-Based Expense Restructuring",
            category = "EFFICIENCY",
            cashDelta = 85_000L,
            reputationDelta = 3,
            cibilDelta = 8,
            moraleDelta = -4,
            minOfficeLevel = 1,
            description = "Trims corporate overhead to unlock +₹85K immediate cash and +8 CIBIL (minor morale dip)."
        ),
        BoardProposalTemplate(
            id = "bp_esg_mandate",
            title = "Adopt Net-Zero ESG & Global Governance Charter",
            category = "GLOBAL ESG",
            cashDelta = -120_000L,
            reputationDelta = 14,
            cibilDelta = 12,
            moraleDelta = 8,
            minOfficeLevel = 2,
            threshold = ResolutionThreshold.SPECIAL,
            description = "Attracts global institutional funds and lifts CIBIL +12 & Reputation +14."
        ),
        BoardProposalTemplate(
            id = "bp_war_chest",
            title = "Release Syndicate M&A Capital Tranche",
            category = "M&A WAR CHEST",
            cashDelta = 450_000L,
            reputationDelta = 5,
            cibilDelta = 5,
            moraleDelta = 4,
            minOfficeLevel = 3,
            threshold = ResolutionThreshold.SPECIAL,
            description = "Board approves strategic co-investment tranche (+₹4.50L cash) for global acquisitions."
        )
    )

    val familyOfficeOfferings: List<Triple<String, String, Pair<Long, Double>>> = listOf(
        Triple("fo_sovereign_bond", "RBI Sovereign Bond Ladder (8.2% p.a.)", 100_000L to 0.00022),
        Triple("fo_startup_syndicate", "India Deep-Tech Seed Fund (High Growth)", 350_000L to 0.00042),
        Triple("fo_global_endowment", "Global Multi-Asset Family Endowment", 1_500_000L to 0.00035)
    )

    val hqArchitectureStyles: List<Triple<String, Long, String>> = listOf(
        Triple("Modern Glass Tower", 120_000L, "+4 Reputation • Contemporary Bengaluru Tech HQ"),
        Triple("Neo-Classical Heritage", 220_000L, "+7 Reputation • Iconic Dalal Street Banking HQ"),
        Triple("Net-Zero Biophilic Campus", 420_000L, "+11 Reputation • -8% HQ Power & ESG Prestige")
    )

    val hqFloorDepartments: List<Pair<String, Long>> = listOf(
        "Legal & Regulatory Desk" to 40_000L,
        "Business Intelligence & Market Analytics" to 55_000L,
        "Venture Capital & M&A War Room" to 85_000L,
        "Global Trade & FX Treasury Floor" to 110_000L,
        "Founder Trophy & Achievement Gallery" to 35_000L
    )

    val tradeContractOffers: List<TradeContractOffer> = listOf(
        TradeContractOffer(
            id = "tr_imp_lithium",
            direction = "IMPORT",
            partnerCountry = "South Korea / Taiwan",
            commodityLabel = "Semiconductor & Lithium Cell Components",
            capitalRequired = 80_000L,
            customsDutyPct = 5.5,
            durationDays = 10,
            baseReturnPct = 14.0,
            fxSensitivity = -0.8
        ),
        TradeContractOffer(
            id = "tr_exp_saas_gulf",
            direction = "EXPORT",
            partnerCountry = "UAE & Saudi Arabia",
            commodityLabel = "Enterprise FinTech & AI Services Export",
            capitalRequired = 150_000L,
            customsDutyPct = 2.0,
            durationDays = 14,
            baseReturnPct = 18.5,
            fxSensitivity = 1.2
        ),
        TradeContractOffer(
            id = "tr_exp_ev_eu",
            direction = "EXPORT",
            partnerCountry = "European Union (Rotterdam)",
            commodityLabel = "Solar Modules & Electric 2W Export Container",
            capitalRequired = 450_000L,
            customsDutyPct = 4.0,
            durationDays = 21,
            baseReturnPct = 24.0,
            fxSensitivity = 1.5
        )
    )

    val vcStartupOffers: List<VentureStartupOffer> = listOf(
        VentureStartupOffer(
            id = "vc_upi_agri",
            startupName = "KrishiPay Agri-FinTech",
            sector = "Rural FinTech",
            ticketSize = 75_000L,
            growthPotentialPct = 0.012,
            failureRiskPct = 0.08,
            description = "Voice-based UPI lending startup serving Karnataka & Maharashtra mandis."
        ),
        VentureStartupOffer(
            id = "vc_drone_log",
            startupName = "Garuda Autonomous Cargo",
            sector = "Deep-Tech Logistics",
            ticketSize = 220_000L,
            growthPotentialPct = 0.018,
            failureRiskPct = 0.14,
            description = "Middle-mile autonomous drone & EV logistics network for pharma corridors."
        ),
        VentureStartupOffer(
            id = "vc_indic_llm",
            startupName = "BhashaAI Sovereign Compute",
            sector = "Enterprise AI",
            ticketSize = 600_000L,
            growthPotentialPct = 0.024,
            failureRiskPct = 0.18,
            description = "Indic-language foundation model startup targeting banks and state governments."
        )
    )

    val govtTenders: List<GovtTenderTemplate> = listOf(
        GovtTenderTemplate(
            id = "ten_smart_city",
            ministry = "Karnataka Urban Infrastructure",
            title = "Smart City Digital Payments & Transit Grid",
            minComplianceScore = 45,
            minNetWorth = 250_000L,
            bidBondCost = 20_000L,
            contractPayout = 115_000L,
            repGain = 6,
            cibilGain = 5
        ),
        GovtTenderTemplate(
            id = "ten_solar_rail",
            ministry = "Ministry of Railways & MNRE",
            title = "Konkan & Southern Railway Solar Electrification",
            minComplianceScore = 65,
            minNetWorth = 1_200_000L,
            bidBondCost = 85_000L,
            contractPayout = 460_000L,
            repGain = 10,
            cibilGain = 8
        ),
        GovtTenderTemplate(
            id = "ten_india_ai_mission",
            ministry = "MeitY — IndiaAI Sovereign Mission",
            title = "National GPU Cloud & Public Sector AI Cluster",
            minComplianceScore = 80,
            minNetWorth = 6_000_000L,
            bidBondCost = 350_000L,
            contractPayout = 1_850_000L,
            repGain = 16,
            cibilGain = 12
        )
    )

    val economicShocks: List<EconomicShockTemplate> = listOf(
        EconomicShockTemplate(
            id = "shk_rbi_hike",
            title = "RBI Hikes Repo Rate by +50 bps",
            tag = "MONETARY SHOCK",
            durationDays = 30,
            repoDeltaPct = 0.50,
            inflationDeltaPct = -0.30,
            fuelDelta = 0.01,
            gdpDeltaPct = -0.35,
            usdInrDelta = -0.40,
            consumerConfidenceDelta = -5.5,
            commodityDelta = -0.02,
            bankingLiquidityDelta = -0.10,
            description = "Borrowing becomes costlier, consumer spending cools, and leveraged valuations tighten.",
            managementTip = "Prepay high-cost loans, preserve cash reserves, and lock in higher FD yields."
        ),
        EconomicShockTemplate(
            id = "shk_oil_crisis",
            title = "Global Crude Oil Price Crisis",
            tag = "ENERGY SHOCK",
            durationDays = 30,
            repoDeltaPct = 0.25,
            inflationDeltaPct = 0.90,
            fuelDelta = 0.16,
            gdpDeltaPct = -0.45,
            usdInrDelta = 1.40,
            consumerConfidenceDelta = -6.0,
            commodityDelta = 0.14,
            bankingLiquidityDelta = -0.05,
            description = "Crude oil surges past $105/bbl, driving up freight, diesel, power, and logistics COGS.",
            managementTip = "Install Solar upgrades, hedge Logistics fuel costs, and shift toward digital margins."
        ),
        EconomicShockTemplate(
            id = "shk_rupee_dep",
            title = "Sharp Rupee Depreciation (USD/INR Spike)",
            tag = "FX VOLATILITY",
            durationDays = 30,
            repoDeltaPct = 0.25,
            inflationDeltaPct = 0.45,
            fuelDelta = 0.06,
            gdpDeltaPct = -0.15,
            usdInrDelta = 2.60,
            consumerConfidenceDelta = -3.0,
            commodityDelta = 0.08,
            bankingLiquidityDelta = -0.04,
            description = "Imported chips & components cost more, but global subsidiaries & export contracts surge in INR.",
            managementTip = "Launch Export trade contracts and scale global subsidiaries to capture FX tailwinds."
        ),
        EconomicShockTemplate(
            id = "shk_inflation_surge",
            title = "Consumer & Wholesale Inflation Surge",
            tag = "INFLATION SPIKE",
            durationDays = 30,
            repoDeltaPct = 0.25,
            inflationDeltaPct = 1.15,
            fuelDelta = 0.05,
            gdpDeltaPct = -0.30,
            usdInrDelta = 0.70,
            consumerConfidenceDelta = -7.0,
            commodityDelta = 0.12,
            bankingLiquidityDelta = -0.06,
            description = "CPI climbs above RBI comfort band, squeezing input margins across physical businesses.",
            managementTip = "Raise pricing carefully on high-loyalty lines and research cost-cutting R&D patents."
        ),
        EconomicShockTemplate(
            id = "shk_recession",
            title = "Global Slowdown & Domestic Recession Risk",
            tag = "RECESSION",
            durationDays = 30,
            repoDeltaPct = -0.50,
            inflationDeltaPct = -0.60,
            fuelDelta = -0.08,
            gdpDeltaPct = -1.40,
            usdInrDelta = 1.10,
            consumerConfidenceDelta = -12.0,
            commodityDelta = -0.10,
            bankingLiquidityDelta = -0.12,
            description = "Enterprise IT & consumer demand contract sharply; equity valuations dip into buy zones.",
            managementTip = "Cut non-essential department spend, protect runway, and accumulate discounted NSE stocks."
        ),
        EconomicShockTemplate(
            id = "shk_housing_boom",
            title = "Urban Real Estate & Commercial Housing Boom",
            tag = "PROPERTY BOOM",
            durationDays = 30,
            repoDeltaPct = 0.0,
            inflationDeltaPct = 0.20,
            fuelDelta = 0.01,
            gdpDeltaPct = 0.55,
            usdInrDelta = -0.30,
            consumerConfidenceDelta = 7.5,
            commodityDelta = 0.05,
            bankingLiquidityDelta = 0.08,
            description = "Tier-1 & coastal commercial rents jump and property valuations appreciate rapidly.",
            managementTip = "Acquire commercial real estate plazas and IT campuses to lock in rental cash flow."
        ),
        EconomicShockTemplate(
            id = "shk_tech_disruption",
            title = "AI & Automation Technology Disruption Wave",
            tag = "TECH SHIFT",
            durationDays = 30,
            repoDeltaPct = 0.0,
            inflationDeltaPct = -0.25,
            fuelDelta = -0.02,
            gdpDeltaPct = 0.65,
            usdInrDelta = -0.50,
            consumerConfidenceDelta = 5.0,
            commodityDelta = -0.03,
            bankingLiquidityDelta = 0.05,
            description = "AI Cloud, FinTech, and Digital agencies boom while unautomated legacy processes lag.",
            managementTip = "Fund R&D Patents and expand BharatCloud AI or Venture Capital deep-tech stakes."
        ),
        EconomicShockTemplate(
            id = "shk_banking_crisis",
            title = "NBFC & Banking Liquidity Crunch",
            tag = "CREDIT CRUNCH",
            durationDays = 30,
            repoDeltaPct = 0.25,
            inflationDeltaPct = 0.10,
            fuelDelta = 0.0,
            gdpDeltaPct = -0.75,
            usdInrDelta = 0.90,
            consumerConfidenceDelta = -8.5,
            commodityDelta = -0.04,
            bankingLiquidityDelta = -0.22,
            description = "Banks tighten corporate credit limits and B2B receivables take longer to settle.",
            managementTip = "Collect overdue B2B A/R immediately and keep 30+ days of liquid bank cash."
        ),
        EconomicShockTemplate(
            id = "shk_govt_infra",
            title = "Union Budget Mega Infrastructure Capex Push",
            tag = "FISCAL BOOST",
            durationDays = 30,
            repoDeltaPct = 0.0,
            inflationDeltaPct = 0.15,
            fuelDelta = 0.02,
            gdpDeltaPct = 0.85,
            usdInrDelta = -0.45,
            consumerConfidenceDelta = 8.0,
            commodityDelta = 0.06,
            bankingLiquidityDelta = 0.09,
            description = "Record government spending boosts Solar, EV, Logistics, Defence stocks, and public tenders.",
            managementTip = "Bid on Government Tenders and expand into industrial cities & clean energy."
        ),
        EconomicShockTemplate(
            id = "shk_festival_boom",
            title = "Record Pan-India Festival Season Demand Surge",
            tag = "FESTIVE SURGE",
            durationDays = 30,
            repoDeltaPct = 0.0,
            inflationDeltaPct = 0.25,
            fuelDelta = 0.02,
            gdpDeltaPct = 0.70,
            usdInrDelta = -0.25,
            consumerConfidenceDelta = 11.0,
            commodityDelta = 0.03,
            bankingLiquidityDelta = 0.07,
            description = "Record Diwali/Dasara spending drives explosive order volumes across D2C, EV, and FinTech.",
            managementTip = "Refill inventory to 100%, run Flash Offers, and maximize fulfillment capacity."
        ),
        EconomicShockTemplate(
            id = "shk_export_growth",
            title = "Global Supply Chain Shift — India Export Boom",
            tag = "EXPORT BOOM",
            durationDays = 30,
            repoDeltaPct = -0.25,
            inflationDeltaPct = -0.15,
            fuelDelta = -0.03,
            gdpDeltaPct = 0.90,
            usdInrDelta = -0.60,
            consumerConfidenceDelta = 7.0,
            commodityDelta = 0.02,
            bankingLiquidityDelta = 0.10,
            description = "Global buyers shift orders to India, surging international trade returns and IPO demand.",
            managementTip = "Execute Export Trade Contracts, open Global Hubs, and consider launching your IPO!"
        )
    )

    val indianStates: List<IndianStateRegion> = listOf(
        IndianStateRegion(
            id = "st_karnataka",
            stateName = "Karnataka",
            capitalHub = "Bengaluru & Udupi-Brahmavara",
            zoneLabel = "South Tech & HQ",
            entryCost = 0L,
            regionalDemandBonusPct = 8,
            regionalOpexPct = 4,
            workforceScore = 92,
            competitorIntensity = "High (Tech & Coastal)",
            specialtySector = "Cloud AI, Digital Agency & FinTech",
            mapX = 0.34f,
            mapY = 0.72f
        ),
        IndianStateRegion(
            id = "st_maharashtra",
            stateName = "Maharashtra",
            capitalHub = "Mumbai & Pune",
            zoneLabel = "West Financial & Logistics",
            entryCost = 320_000L,
            regionalDemandBonusPct = 22,
            regionalOpexPct = 16,
            workforceScore = 90,
            competitorIntensity = "Very High (Dalal St)",
            specialtySector = "Wealth Advisory, Distribution & FinTech",
            mapX = 0.28f,
            mapY = 0.56f
        ),
        IndianStateRegion(
            id = "st_tamil_nadu",
            stateName = "Tamil Nadu",
            capitalHub = "Chennai & Hosur",
            zoneLabel = "South Auto & EV Belt",
            entryCost = 240_000L,
            regionalDemandBonusPct = 16,
            regionalOpexPct = 7,
            workforceScore = 88,
            competitorIntensity = "Moderate-High",
            specialtySector = "EV Manufacturing & Industrial Supply",
            mapX = 0.44f,
            mapY = 0.81f
        ),
        IndianStateRegion(
            id = "st_gujarat",
            stateName = "Gujarat",
            capitalHub = "Ahmedabad, Surat & Mundra",
            zoneLabel = "West Export & Solar",
            entryCost = 280_000L,
            regionalDemandBonusPct = 18,
            regionalOpexPct = 6,
            workforceScore = 84,
            competitorIntensity = "Moderate",
            specialtySector = "Solar Energy, Ports & Manufacturing",
            mapX = 0.19f,
            mapY = 0.44f
        ),
        IndianStateRegion(
            id = "st_telangana",
            stateName = "Telangana",
            capitalHub = "Hyderabad HITEC City",
            zoneLabel = "Deccan Cloud & Pharma",
            entryCost = 220_000L,
            regionalDemandBonusPct = 15,
            regionalOpexPct = 8,
            workforceScore = 89,
            competitorIntensity = "Moderate-High",
            specialtySector = "AI Data Centers & Pharma Logistics",
            mapX = 0.43f,
            mapY = 0.63f
        ),
        IndianStateRegion(
            id = "st_delhi_ncr",
            stateName = "Delhi NCR",
            capitalHub = "New Delhi, Gurugram & Noida",
            zoneLabel = "North Capital & Tenders",
            entryCost = 450_000L,
            regionalDemandBonusPct = 28,
            regionalOpexPct = 18,
            workforceScore = 87,
            competitorIntensity = "Very High",
            specialtySector = "D2C Commerce, Govt Tenders & SaaS",
            mapX = 0.39f,
            mapY = 0.27f
        ),
        IndianStateRegion(
            id = "st_west_bengal",
            stateName = "West Bengal",
            capitalHub = "Kolkata & Haldia Port",
            zoneLabel = "East Trade Corridor",
            entryCost = 190_000L,
            regionalDemandBonusPct = 12,
            regionalOpexPct = 5,
            workforceScore = 80,
            competitorIntensity = "Low-Moderate",
            specialtySector = "Eastern Logistics & Retail Distribution",
            mapX = 0.67f,
            mapY = 0.48f
        ),
        IndianStateRegion(
            id = "st_kerala",
            stateName = "Kerala",
            capitalHub = "Kochi & Thiruvananthapuram",
            zoneLabel = "Coastal High-Literacy",
            entryCost = 160_000L,
            regionalDemandBonusPct = 10,
            regionalOpexPct = 5,
            workforceScore = 91,
            competitorIntensity = "Low-Moderate",
            specialtySector = "Digital Services, D2C & Wealth Tech",
            mapX = 0.35f,
            mapY = 0.86f
        )
    )

    val procurementContracts: List<ProcurementContractOffer> = listOf(
        ProcurementContractOffer(
            id = "proc_bulk_packaging",
            supplierName = "Deccan Industrial & Packaging Consortium",
            materialType = "D2C Packaging & Warehouse Consumables",
            contractType = "BULK REBATE",
            durationDays = 21,
            upfrontCommitment = 18_000L,
            cogsDiscountPct = 6,
            rawMaterialBonusUnits = 250,
            priceHedgeProtection = false,
            description = "Locks in 6% unit cost discount for 21 days and refills +250 raw material units across factories."
        ),
        ProcurementContractOffer(
            id = "proc_fixed_hedge",
            supplierName = "Gujarat Metals, Silicon & Battery Syndicate",
            materialType = "Lithium Cells, Solar Wafers & Components",
            contractType = "FIXED-PRICE HEDGE",
            durationDays = 30,
            upfrontCommitment = 55_000L,
            cogsDiscountPct = 9,
            rawMaterialBonusUnits = 450,
            priceHedgeProtection = true,
            description = "9% COGS discount for 30 days + full hedge shielding factories against commodity & fuel price spikes."
        ),
        ProcurementContractOffer(
            id = "proc_jit_cloud",
            supplierName = "National Fiber, Power PPA & Tier-1 Vendor Pool",
            materialType = "Green Power PPA, Cloud Seats & Express Freight",
            contractType = "TIER-1 SLA BID",
            durationDays = 30,
            upfrontCommitment = 125_000L,
            cogsDiscountPct = 12,
            rawMaterialBonusUnits = 750,
            priceHedgeProtection = true,
            description = "Enterprise tender procurement cutting direct unit costs by 12% and securing priority delivery."
        )
    )
}
