package com.dhanush.bharatvyaparpro.data

import com.dhanush.bharatvyaparpro.model.*

object GameCatalog {

    val stages: List<Pair<Long, String>> = listOf(
        0L to "Stage 1: Hometown Starter",
        200_000L to "Stage 2: Established Town Shopkeeper",
        1_500_000L to "Stage 3: District Multi-Branch Owner",
        10_000_000L to "Stage 4: State Business Leader",
        50_000_000L to "Stage 5: National Brand & IPO Tycoon"
    )


    val indianSeasons: List<IndianSeason> = listOf(
        IndianSeason(
            id = "monsoon_kharif",
            name = "South-West Monsoon (Kharif)",
            monthsLabel = "Jun – Sep (Days 1–120)",
            demandMult = 0.88,
            costMult = 1.07,
            weatherTag = "Heavy Coastal Rain",
            description = "Heavy rain slows walk-in footfall, delays highway supply trucks, and raises vegetable/transport costs.",
            businessTip = "Focus on delivery/repeat buyers, keep 2+ weeks stock buffer, and avoid high Udhaar."
        ),
        IndianSeason(
            id = "festive_autumn",
            name = "Festive & Wedding Peak (Sharad)",
            monthsLabel = "Oct – Dec (Days 121–215)",
            demandMult = 1.32,
            costMult = 1.06,
            weatherTag = "Pleasant & Festive",
            description = "Dasara, Diwali, wedding dates, and year-end celebrations drive peak customer spending across India.",
            businessTip = "Boost capacity, hire helpers/sales staff, and run 3-day Flash Offers to capture rush."
        ),
        IndianSeason(
            id = "winter_rabi",
            name = "Winter Harvest & Trade Rush (Rabi)",
            monthsLabel = "Jan – Feb (Days 216–275)",
            demandMult = 1.12,
            costMult = 0.96,
            weatherTag = "Cool & Clear",
            description = "Cool weather, harvest arrivals, and clear highways keep wholesale costs lower and steady.",
            businessTip = "Great time to buy bulk inventory at lower rates and sign B2B supply contracts."
        ),
        IndianSeason(
            id = "summer_grishma",
            name = "Summer Heat & Exam Rush (Grishma)",
            monthsLabel = "Mar – May (Days 276–365)",
            demandMult = 0.97,
            costMult = 1.11,
            weatherTag = "Hot & Dry",
            description = "High heat raises AC/power/cold-storage bills, while school/exam admissions lift local services.",
            businessTip = "Install Commercial Solar & Cold-Chain upgrades to cut summer power and spoilage bills."
        )
    )

    val economies: List<EconomySeason> = listOf(
        EconomySeason("Normal Market", 1.00, 1.00, 0.04, "Steady daily customers and stable wholesale prices."),
        EconomySeason("Festive Rush", 1.28, 1.05, 0.03, "Dasara & Diwali rush! Customer orders are booming."),
        EconomySeason("High Inflation", 0.94, 1.18, 0.07, "Raw material and fuel costs are high; watch your profit margin."),
        EconomySeason("Monsoon Season", 0.85, 1.02, 0.06, "Heavy rain slows walk-in buyers; delivery & bulk orders hold steady."),
        EconomySeason("Easy Loan Boom", 1.14, 0.98, 0.04, "Strong buyer spending and cheaper business credit.")
    )

    val expansionCities: List<ExpansionCity> = listOf(
        ExpansionCity(
            id = "city_udupi",
            name = "Udupi & Manipal",
            regionTag = "Coastal Hub",
            unlockCost = 85_000L,
            demandBonusPct = 10,
            specialty = "Student & temple town rush (+10% daily buyers across all ventures).",
            mapX = 0.30f,
            mapY = 0.68f
        ),
        ExpansionCity(
            id = "city_mangaluru",
            name = "Mangaluru Port City",
            regionTag = "Trade & Port",
            unlockCost = 260_000L,
            demandBonusPct = 15,
            specialty = "Busy port & wholesale trade hub (+15% daily buyers across all ventures).",
            mapX = 0.33f,
            mapY = 0.78f
        ),
        ExpansionCity(
            id = "city_hubballi",
            name = "Hubballi-Dharwad",
            regionTag = "North Karnataka",
            unlockCost = 650_000L,
            demandBonusPct = 18,
            specialty = "Commercial junction connecting North Karnataka (+18% daily buyers).",
            mapX = 0.36f,
            mapY = 0.56f
        ),
        ExpansionCity(
            id = "city_bengaluru",
            name = "Bengaluru Tech Capital",
            regionTag = "Metro IT Hub",
            unlockCost = 1_800_000L,
            demandBonusPct = 25,
            specialty = "High-spending metro crowd & corporate orders (+25% daily buyers).",
            mapX = 0.48f,
            mapY = 0.74f
        ),
        ExpansionCity(
            id = "city_mumbai",
            name = "Mumbai Financial Hub",
            regionTag = "West India Metro",
            unlockCost = 5_500_000L,
            demandBonusPct = 32,
            specialty = "India's financial powerhouse & mega retail market (+32% daily buyers).",
            mapX = 0.25f,
            mapY = 0.44f
        ),
        ExpansionCity(
            id = "city_delhi",
            name = "Delhi NCR National Market",
            regionTag = "North India Metro",
            unlockCost = 14_000_000L,
            demandBonusPct = 40,
            specialty = "Massive North India distribution & national brand reach (+40% daily buyers).",
            mapX = 0.46f,
            mapY = 0.20f
        )
    )







    val businessProductSkus: Map<String, List<ProductSku>> = mapOf(
        "tiffin_cart" to listOf(
            ProductSku("tif_idli", "Idli-Vada & Chutney Plate", 50, 18, 0.45, 220),
            ProductSku("tif_coffee", "Udupi Filter Coffee", 35, 12, 0.35, 260),
            ProductSku("tif_buns", "Mangalore Buns & Kurma", 65, 26, 0.20, 140)
        ),
        "kirana_store" to listOf(
            ProductSku("kir_rice", "Sona Masoori Rice (5kg)", 280, 232, 0.40, 120),
            ProductSku("kir_oil", "Cooking Oil & Dal Pack", 195, 154, 0.35, 150),
            ProductSku("kir_fmcg", "Snacks, Tea & Soaps", 110, 76, 0.25, 200)
        ),
        "digital_hub" to listOf(
            ProductSku("dig_forms", "Online Govt Forms & Print", 120, 22, 0.45, 300),
            ProductSku("dig_glass", "Tempered Glass & Cables", 240, 85, 0.35, 180),
            ProductSku("dig_repair", "Fast Phone Servicing", 420, 150, 0.20, 80)
        ),
        "cloud_kitchen" to listOf(
            ProductSku("cld_biryani", "Coastal Dum Biryani Box", 260, 108, 0.45, 160),
            ProductSku("cld_ghee", "Kundapura Ghee Roast", 310, 140, 0.30, 120),
            ProductSku("cld_combo", "Evening Snack & Chai Box", 180, 72, 0.25, 150)
        ),
        "areca_spice_unit" to listOf(
            ProductSku("sp_areca", "Graded Areca Nut Lot", 1950, 1320, 0.45, 90),
            ProductSku("sp_pepper", "Malnad Black Pepper Bag", 1750, 1140, 0.35, 80),
            ProductSku("sp_cashew", "Coastal Roasted Cashews", 1800, 1180, 0.20, 60)
        ),
        "apparel_showroom" to listOf(
            ProductSku("app_ethnic", "Festive Ethnic & Sarees", 1850, 1040, 0.40, 120),
            ProductSku("app_casual", "Cotton Shirts & Denims", 1250, 700, 0.35, 160),
            ProductSku("app_foot", "Family Footwear Range", 1100, 620, 0.25, 140)
        ),
        "logistics_fleet" to listOf(
            ProductSku("log_nh66", "NH-66 Coastal Cargo Trip", 5200, 2550, 0.45, 60),
            ProductSku("log_port", "Mangaluru Port Container", 6100, 3050, 0.35, 50),
            ProductSku("log_metro", "Bengaluru Overnight Run", 5000, 2400, 0.20, 45)
        ),
        "fmcg_factory" to listOf(
            ProductSku("fac_snacks", "Namkeen & Chips Master Box", 11800, 6300, 0.45, 180),
            ProductSku("fac_masala", "Blended Spices Case", 13200, 7100, 0.35, 150),
            ProductSku("fac_rtc", "Ready-to-Cook Mix Case", 12600, 6900, 0.20, 120)
        )
    )


    val executiveRoles: List<ExecutiveRole> = listOf(
        ExecutiveRole(
            id = "exec_coo",
            title = "Chief Operating Officer (COO)",
            weeklySalary = 18_000L,
            minNetWorth = 300_000L,
            benefitBadge = "+25% Capacity • Auto-Maintain",
            description = "Manages daily shop operations, boosts capacity by 25%, and slows equipment wear."
        ),
        ExecutiveRole(
            id = "exec_cfo",
            title = "Chief Financial Officer (CFO)",
            weeklySalary = 22_000L,
            minNetWorth = 750_000L,
            benefitBadge = "-1.25% Loan Rate • +15% GST Credit",
            description = "Negotiates lower bank interest rates, maximizes GST credits, and strengthens CIBIL."
        ),
        ExecutiveRole(
            id = "exec_regional",
            title = "Regional Expansion Director",
            weeklySalary = 26_000L,
            minNetWorth = 1_500_000L,
            benefitBadge = "+18% Multi-City Buyers",
            description = "Drives aggressive marketing and buyer traffic across all your Indian & global hubs."
        ),
        ExecutiveRole(
            id = "exec_ceo",
            title = "Group CEO (Empire Automation)",
            weeklySalary = 45_000L,
            minNetWorth = 5_000_000L,
            benefitBadge = "-12 Stress/wk • +15% All Sales",
            description = "Runs your entire conglomerate day-to-day so you focus on global M&A and World #1."
        )
    )

    val realEstateCatalog: List<RealEstateTemplate> = listOf(
        RealEstateTemplate(
            id = "re_shop_complex",
            name = "Main-Road Commercial Shop Complex",
            cityTag = "Udupi – Brahmavara",
            purchaseCost = 450_000L,
            dailyRentIncome = 2_400L,
            weeklyAppreciationPct = 0.0025,
            rentDiscountPct = 10,
            description = "Own your own commercial building: earn daily rent and cut shop rent bills by 10%."
        ),
        RealEstateTemplate(
            id = "re_logistics_park",
            name = "NH-66 Logistics & Warehouse Park",
            cityTag = "Mangaluru Port Corridor",
            purchaseCost = 1_850_000L,
            dailyRentIncome = 9_500L,
            weeklyAppreciationPct = 0.0032,
            rentDiscountPct = 15,
            description = "High-yield industrial storage leased to FMCG & transport firms (-15% rent bills)."
        ),
        RealEstateTemplate(
            id = "re_city_mall",
            name = "Metro High-Street Retail Mall",
            cityTag = "Bengaluru",
            purchaseCost = 7_500_000L,
            dailyRentIncome = 38_000L,
            weeklyAppreciationPct = 0.0040,
            rentDiscountPct = 20,
            description = "Flagship retail destination generating steady metro rental cash flow."
        ),
        RealEstateTemplate(
            id = "re_business_tower",
            name = "Bharat Corporate IT & Trade Tower",
            cityTag = "Mumbai BKC",
            purchaseCost = 28_000_000L,
            dailyRentIncome = 145_000L,
            weeklyAppreciationPct = 0.0048,
            rentDiscountPct = 25,
            description = "Iconic Grade-A corporate tower with blue-chip tenants and strong long-term appreciation."
        )
    )


    val globalSubsidiaries: List<GlobalSubsidiary> = listOf(
        GlobalSubsidiary(
            id = "sub_mena_foods",
            name = "Bharat Foods MENA LLC",
            zoneId = "wz_gulf_uae",
            regionLabel = "Dubai, UAE",
            setupCost = 4_500_000L,
            dailyIncome = 28_000L,
            worldScoreBonus = 8,
            description = "Regional food & spice distribution subsidiary serving Gulf supermarkets."
        ),
        GlobalSubsidiary(
            id = "sub_apac_commerce",
            name = "Bharat Commerce APAC Pte Ltd",
            zoneId = "wz_apac_sgp",
            regionLabel = "Singapore",
            setupCost = 14_000_000L,
            dailyIncome = 85_000L,
            worldScoreBonus = 12,
            description = "Asia-Pacific trade, supply chain & digital retail holding company."
        ),
        GlobalSubsidiary(
            id = "sub_eu_retail",
            name = "Bharat Brands Europe Ltd",
            zoneId = "wz_eu_london",
            regionLabel = "London, UK",
            setupCost = 36_000_000L,
            dailyIncome = 220_000L,
            worldScoreBonus = 16,
            description = "European flagship retail and consumer brands subsidiary."
        ),
        GlobalSubsidiary(
            id = "sub_us_holdings",
            name = "Bharat Global Holdings Inc.",
            zoneId = "wz_us_ny",
            regionLabel = "New York, USA",
            setupCost = 85_000_000L,
            dailyIncome = 520_000L,
            worldScoreBonus = 24,
            description = "North American headquarters competing directly for World No. 1 status."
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
            description = "Export spices, foods & retail goods across Gulf trade routes (+12% demand & daily global income)."
        ),
        GlobalMarketZone(
            id = "wz_apac_sgp",
            name = "Singapore & APAC Hub",
            regionLabel = "Asia-Pacific",
            unlockCost = 8_000_000L,
            demandBonusPct = 18,
            dailyGlobalPayout = 42_000L,
            description = "Connect Asian supply chains and digital commerce hubs (+18% demand & daily global income)."
        ),
        GlobalMarketZone(
            id = "wz_eu_london",
            name = "London & Europe Market",
            regionLabel = "Europe",
            unlockCost = 22_000_000L,
            demandBonusPct = 24,
            dailyGlobalPayout = 115_000L,
            description = "Build European distribution and premium global brand trust (+24% demand & daily global income)."
        ),
        GlobalMarketZone(
            id = "wz_us_ny",
            name = "New York & Americas HQ",
            regionLabel = "Global No. 1 Arena",
            unlockCost = 60_000_000L,
            demandBonusPct = 35,
            dailyGlobalPayout = 310_000L,
            description = "Compete at the top of global business to claim World No. 1 Tycoon status (+35% demand)."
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
            description = "Streamlines cross-border shipping and unlocks stronger trade margins."
        ),
        EmpireDirective(
            id = "dir_world_brand",
            title = "Worldwide Brand & Flagship Launch",
            categoryTag = "BRAND EMPIRE",
            minNetWorth = 3_000_000L,
            cashImpact = 240_000L,
            repGain = 10,
            cibilGain = 10,
            description = "Positions your company as a recognized international household brand."
        ),
        EmpireDirective(
            id = "dir_world_monopoly",
            title = "Global Conglomerate & World #1 Push",
            categoryTag = "WORLD DOMINION",
            minNetWorth = 25_000_000L,
            cashImpact = 1_200_000L,
            repGain = 15,
            cibilGain = 15,
            description = "Unifies all branches, cities, and global hubs into a top-ranked world empire."
        )
    )

    val b2bExportOrders: List<B2bExportOrder> = listOf(
        B2bExportOrder(
            id = "exp_coastal_spice",
            buyerTitle = "Coastal Foods & Spice Distributor",
            corridorTag = "Udupi – Mangaluru Corridor",
            minStageNetWorth = 50_000L,
            payoutAmount = 18_500L,
            cibilBonus = 4,
            repBonus = 3,
            description = "Fulfill a verified batch supply order with timely dispatch documentation."
        ),
        B2bExportOrder(
            id = "exp_deccan_retail",
            buyerTitle = "Deccan Retail & Hostel Chain",
            corridorTag = "Karnataka – Goa Route",
            minStageNetWorth = 250_000L,
            payoutAmount = 52_000L,
            cibilBonus = 6,
            repBonus = 5,
            description = "Supply multi-branch staples, packaging, or service slots under GST billing."
        ),
        B2bExportOrder(
            id = "exp_national_mandi",
            buyerTitle = "National Trade & Export House",
            corridorTag = "Pan-India B2B",
            minStageNetWorth = 1_500_000L,
            payoutAmount = 165_000L,
            cibilBonus = 9,
            repBonus = 8,
            description = "Large-scale commercial supply fulfillment for scaling enterprises."
        )
    )

    val equityPartnerRounds: List<EquityPartnerRound> = listOf(
        EquityPartnerRound(
            id = "eq_angel_hometown",
            investorName = "Karavali Business Angels",
            focusTag = "Seed & Working Capital",
            minNetWorth = 100_000L,
            capitalInjection = 45_000L,
            cibilBoost = 5,
            stressRelief = 6
        ),
        EquityPartnerRound(
            id = "eq_growth_fund",
            investorName = "Sahyadri Growth Partners",
            focusTag = "Multi-Branch Scale",
            minNetWorth = 750_000L,
            capitalInjection = 180_000L,
            cibilBoost = 8,
            stressRelief = 10
        ),
        EquityPartnerRound(
            id = "eq_pre_ipo_syndicate",
            investorName = "Dalal Street Pre-IPO Syndicate",
            focusTag = "Pre-Listing Expansion",
            minNetWorth = 2_500_000L,
            capitalInjection = 600_000L,
            cibilBoost = 12,
            stressRelief = 14
        )
    )

    val franchiseDeals: List<FranchisePartnerDeal> = listOf(
        FranchisePartnerDeal(
            id = "fr_udupi_tiffin",
            partnerCity = "Manipal & Kundapura",
            title = "Udupi Tiffin Express Franchise",
            requiredBizId = "tiffin_cart",
            upfrontFee = 28_000L,
            dailyRoyalty = 650L,
            minReputation = 52
        ),
        FranchisePartnerDeal(
            id = "fr_coastal_kirana",
            partnerCity = "Brahmavara & Karkala",
            title = "Bharat Kirana Mini-Mart Franchise",
            requiredBizId = "kirana_store",
            upfrontFee = 65_000L,
            dailyRoyalty = 1_350L,
            minReputation = 58
        ),
        FranchisePartnerDeal(
            id = "fr_metro_kitchen",
            partnerCity = "Bengaluru & Mysuru",
            title = "Quick-Bite Kitchen Partner Model",
            requiredBizId = "cloud_kitchen",
            upfrontFee = 140_000L,
            dailyRoyalty = 2_800L,
            minReputation = 65
        )
    )

    val warehouseTiers: List<WarehouseBufferTier> = listOf(
        WarehouseBufferTier(
            id = "wh_local_godown",
            name = "Taluk Dry Godown & Racks",
            capacityTag = "-4% Raw Cost",
            setupCost = 32_000L,
            weeklyHoldCost = 950L,
            cogsDiscountPct = 4,
            description = "Keeps extra dry stock & packaging safe so sudden price spikes hurt less."
        ),
        WarehouseBufferTier(
            id = "wh_regional_hub",
            name = "Regional Cold & Bulk Depot",
            capacityTag = "-7% Raw Cost",
            setupCost = 115_000L,
            weeklyHoldCost = 2_600L,
            cogsDiscountPct = 7,
            description = "Centralized bulk storage with temperature control across coastal/state routes."
        )
    )

    val staffWelfarePrograms: List<StaffWelfareProgram> = listOf(
        StaffWelfareProgram(
            id = "welf_meals_commute",
            name = "Free Staff Meals & Bus Pass",
            weeklyCost = 1_800L,
            capacityGain = 14,
            stressDropWeekly = 4,
            description = "Keeps staff punctual, energetic, and loyal while cutting weekly founder stress."
        ),
        StaffWelfareProgram(
            id = "welf_health_bonus",
            name = "Medical Cover & Monthly Target Bonus",
            weeklyCost = 3_400L,
            capacityGain = 24,
            stressDropWeekly = 7,
            description = "Boosts daily order throughput and sharpens team accountability."
        )
    )

    val govtSchemeGrants: List<GovtSchemeGrant> = listOf(
        GovtSchemeGrant(
            id = "gr_udyam_digital",
            name = "MSME Digital & UPI Onboarding Subsidy",
            bodyTag = "Udyam MSME",
            minComplianceScore = 25,
            grantAmount = 8_000L,
            cooldownDays = 21,
            description = "Reimburses smart UPI billing, soundbox, and digital accounting setup for MSMEs."
        ),
        GovtSchemeGrant(
            id = "gr_karnataka_export",
            name = "Karnataka Coastal & Agri Export Promotion",
            bodyTag = "GSTIN + 45% Lic",
            minComplianceScore = 45,
            grantAmount = 22_000L,
            cooldownDays = 30,
            description = "Supports regional suppliers & spice/trade businesses scaling B2B and intercity orders."
        ),
        GovtSchemeGrant(
            id = "gr_make_in_bharat",
            name = "Make-in-Bharat Clean & Solar Expansion Grant",
            bodyTag = "65% Lic Score",
            minComplianceScore = 65,
            grantAmount = 55_000L,
            cooldownDays = 45,
            description = "Grants capital support for green energy, cold storage, and multi-branch compliance."
        )
    )

    val supplierCreditOffers: List<SupplierCreditOffer> = listOf(
        SupplierCreditOffer(
            id = "sup_coastal_mandi",
            supplierName = "Coastal Mandi & Dairy Supply",
            sectorHint = "Food, Tiffin & Cloud Kitchen",
            creditAmount = 18_000L,
            dueInDays = 14,
            discountIfPaidEarlyPct = 4,
            penaltyLatePct = 8
        ),
        SupplierCreditOffer(
            id = "sup_bharat_fmcg",
            supplierName = "Western Ghats FMCG & Grains",
            sectorHint = "Kirana, Spice & Retail",
            creditAmount = 45_000L,
            dueInDays = 21,
            discountIfPaidEarlyPct = 5,
            penaltyLatePct = 9
        ),
        SupplierCreditOffer(
            id = "sup_metro_tech",
            supplierName = "Mangaluru Tech & Print Wholesale",
            sectorHint = "Digital Hub, Showrooms & Fleet",
            creditAmount = 110_000L,
            dueInDays = 21,
            discountIfPaidEarlyPct = 6,
            penaltyLatePct = 10
        )
    )

    val insurancePolicies: List<InsurancePolicy> = listOf(
        InsurancePolicy(
            id = "ins_stock_fire",
            name = "Shop Stock, Fire & Monsoon Cover",
            monthlyPremium = 1_800L,
            coverageTag = "STOCK & MONSOON",
            maxClaimPayout = 35_000L,
            description = "Covers monsoon/fire stock loss and refunds part of spoilage & weather shocks."
        ),
        InsurancePolicy(
            id = "ins_credit_shield",
            name = "Udhaar Trade Credit Shield",
            monthlyPremium = 2_400L,
            coverageTag = "UDHAAR & BAD DEBT",
            maxClaimPayout = 50_000L,
            description = "Protects against unpaid customer Udhaar bad debts and boosts collection recovery."
        ),
        InsurancePolicy(
            id = "ins_key_founder",
            name = "Founder Health & Business Continuity",
            monthlyPremium = 3_200L,
            coverageTag = "HEALTH & STRESS",
            maxClaimPayout = 75_000L,
            description = "Reduces weekly founder stress and cushions unexpected operational disruptions."
        )
    )

    val businessUpgrades: List<BusinessUpgrade> = listOf(
        BusinessUpgrade(
            id = "upg_pos_billing",
            title = "Smart UPI Soundbox & Fast POS",
            cost = 12_000L,
            benefitBadge = "+12% Speed & Capacity",
            description = "Instant QR billing and barcode checkout cut queues and boost daily capacity by 12%."
        ),
        BusinessUpgrade(
            id = "upg_whatsapp_crm",
            title = "WhatsApp Store & Loyalty Club",
            cost = 24_000L,
            benefitBadge = "+14% Repeat Buyers",
            description = "Sends automated WhatsApp bills, festival offers, and repeat-buyer points (+14% customers)."
        ),
        BusinessUpgrade(
            id = "upg_solar_grid",
            title = "Commercial Solar & Lithium Backup",
            cost = 55_000L,
            benefitBadge = "-25% Power Bills",
            description = "Cuts electricity & diesel generator costs by 25% across every business you own."
        ),
        BusinessUpgrade(
            id = "upg_cold_chain",
            title = "Smart Storage & Cold-Chain Setup",
            cost = 95_000L,
            benefitBadge = "-45% Spoilage Loss",
            description = "Keeps raw materials fresh longer and cuts spoilage/wastage losses by 45%."
        ),
        BusinessUpgrade(
            id = "upg_ai_autopilot",
            title = "AI Inventory & GST Auto-Pilot",
            cost = 220_000L,
            benefitBadge = "+15% GST Credit • -4 Stress",
            description = "Automates stock ordering, saves 15% extra GST Input Credit, and reduces founder stress weekly."
        )
    )

    val businesses: List<BusinessTemplate> = listOf(
        BusinessTemplate(
            id = "tiffin_cart",
            name = "Udupi Tiffin & Filter Coffee Cart",
            sector = "Street Food & Quick Service",
            isStarter = true,
            setupCost = 12_000L,
            baseDailyCustomers = 65,
            basePrice = 55,
            baseUnitCost = 22,
            gstRate = 0.05,
            weeklyRent = 1_500L,
            weeklyUtilities = 1_200L,
            weeklyMaintenance = 400L,
            spoilageRate = 0.06,
            defaultUdhaarPct = 0,
            maxDailyCapacity = 110,
            tagline = "Fast morning idli-vada, Mangalore buns, and filter coffee stall near the bus stand.",
            workingHours = "05:30 AM – 11:30 AM & 04:30 PM – 08:30 PM",
            keyRawMaterials = "Idli rice, urad dal, fresh coconut, Nandini milk, Chikmagalur coffee powder, sunflower oil, banana leaves & paper cups.",
            unitBreakdownNote = "₹55 Avg Bill = ₹17 Ingredients + ₹5 Commercial LPG/Packing = ₹22 Direct Cost (60% Gross Margin).",
            requiredPermitsNote = "FSSAI Basic Registration + Municipal Street Vendor / Trade License + Udyam MSME.",
            realLifeTips = listOf(
                "Peak 75% of daily sales happen between 7:00 AM and 10:00 AM—never run out of chutney or coffee decoction.",
                "Leftover idli/dosa batter turns sour after 24 hours; batch carefully to keep spoilage under 6%.",
                "Zero Udhaar policy keeps 100% cash/UPI flowing into your bank every single day."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.005,
            blueprint = listOf(
                BlueprintStep("1. Morning Buying (5:00 AM)", "Fresh Mandi & Dairy Stock", "Buy rice, urad dal, coconut, Nandini milk, and coffee powder every morning at wholesale rates."),
                BlueprintStep("2. Kitchen Prep", "Batter & Chutney Batching", "Steam idlis, fry vadas, and brew decoction. Leftover batter after 24 hours creates spoilage loss."),
                BlueprintStep("3. Counter Rush", "Morning & Evening Crowd", "Serve office commuters, college students, and travelers with fast 3-minute token service."),
                BlueprintStep("4. Cash & Tax", "Instant UPI & Cash", "Almost 100% instant cash/UPI payments. 5% restaurant GST applies on sales.")
            )
        ),
        BusinessTemplate(
            id = "kirana_store",
            name = "Neighborhood Kirana & Grocery Store",
            sector = "Daily Essentials Retail",
            isStarter = true,
            setupCost = 35_000L,
            baseDailyCustomers = 52,
            basePrice = 185,
            baseUnitCost = 142,
            gstRate = 0.05,
            weeklyRent = 3_500L,
            weeklyUtilities = 1_100L,
            weeklyMaintenance = 500L,
            spoilageRate = 0.03,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 95,
            tagline = "Local grocery shop selling Sona Masoori rice, cooking oil, pulses, soaps, and daily home items.",
            workingHours = "07:00 AM – 10:00 PM (All 7 Days)",
            keyRawMaterials = "Sona Masoori rice bags, toor/urad dal, refined & coconut oil, atta, sugar, tea, soaps, biscuits & dairy packs.",
            unitBreakdownNote = "₹185 Avg Basket = ₹138 Wholesale FMCG/Grains + ₹4 Carry Bags/Weighing = ₹142 Cost (23% Gross Margin).",
            requiredPermitsNote = "Karnataka Shops & Establishment Act + FSSAI Basic License + Legal Metrology Weighing Stamp.",
            realLifeTips = listOf(
                "Staples like rice & oil give 12–15% margin, while snacks, spices, and soaps give 25–32% margin.",
                "Always sell older expiry packets first (FIFO) to avoid expired-stock write-offs.",
                "Keep monthly family Khata (Udhaar) under 20% so your bank cash doesn't get trapped."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Stock Buying", "Wholesale Distributors & APMC", "Buy grains, oils, and packed FMCG items from district distributors on 7-day credit."),
                BlueprintStep("2. Shelf Care", "FIFO Stock Rotation", "Pack loose staples, offer MRP discounts, and sell older packs before expiry."),
                BlueprintStep("3. Shop & Khata", "Walk-In & Monthly Udhaar", "Serve daily walk-ins plus trusted local families buying groceries on monthly Khata."),
                BlueprintStep("4. Cash & Tax", "High Volume Repeat Sales", "Steady 20–24% margins powered by repeat weekly family orders and GST Input Tax Credits.")
            )
        ),
        BusinessTemplate(
            id = "digital_hub",
            name = "Digital Seva, Xerox & Mobile Shop",
            sector = "Services & Tech Accessories",
            isStarter = true,
            setupCost = 45_000L,
            baseDailyCustomers = 34,
            basePrice = 220,
            baseUnitCost = 75,
            gstRate = 0.18,
            weeklyRent = 4_000L,
            weeklyUtilities = 1_600L,
            weeklyMaintenance = 900L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 65,
            tagline = "Printouts, online govt/exam forms, lamination, fast chargers, tempered glass, and phone fixes.",
            workingHours = "09:00 AM – 09:00 PM (Peak during College & Govt Portal Hours)",
            keyRawMaterials = "JK Copier A4 paper reams, laser toner cartridges, lamination pouches, PVC ID cards, tempered glass, cables & chargers.",
            unitBreakdownNote = "₹220 Avg Bill = ₹55 Wholesale Accessories/Paper + ₹20 Toner/Power = ₹75 Cost (66% Gross Margin).",
            requiredPermitsNote = "Municipal Trade License + Udyam MSME + Regular GSTIN (for 18% ITC on printers & accessories).",
            realLifeTips = listOf(
                "Online application & printout services have almost zero raw material cost—upsell tempered glass & cables at billing.",
                "Keep spare printer toner and drum units ready before university exam & scholarship deadlines.",
                "Claim 18% GST Input Tax Credit on all wholesale mobile accessory and paper invoices."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.012,
            blueprint = listOf(
                BlueprintStep("1. Stock Buying", "Paper, Toner & Phone Spares", "Order A4 paper bundles, toner, and mobile accessories from Mangaluru/Bengaluru wholesalers."),
                BlueprintStep("2. Counter Work", "Fast Form & Print Service", "Help students and citizens with online applications, printouts, lamination, and screen guards."),
                BlueprintStep("3. High Margins", "Services + Accessories", "Print services earn 65%+ margin while mobile accessories boost average bill value."),
                BlueprintStep("4. Cash & Tax", "18% GST & Instant UPI", "Collect 18% GST on accessories and claim GST credit on wholesale purchase bills.")
            )
        ),
        BusinessTemplate(
            id = "cloud_kitchen",
            name = "Quick-Bite Cloud Kitchen & Delivery",
            sector = "Online Food Delivery",
            isStarter = true,
            setupCost = 60_000L,
            baseDailyCustomers = 42,
            basePrice = 260,
            baseUnitCost = 112,
            gstRate = 0.05,
            weeklyRent = 4_500L,
            weeklyUtilities = 2_400L,
            weeklyMaintenance = 1_000L,
            spoilageRate = 0.05,
            defaultUdhaarPct = 5,
            maxDailyCapacity = 85,
            tagline = "Delivery-only biryani, coastal ghee roast, snacks, and meal boxes on Swiggy, Zomato & WhatsApp.",
            workingHours = "11:30 AM – 03:30 PM (Lunch) & 06:30 PM – 11:30 PM (Dinner)",
            keyRawMaterials = "Fresh chicken, coastal fish/prawns, basmati rice, cold-pressed oils, whole spices, spill-proof containers & tamper-evident bags.",
            unitBreakdownNote = "₹260 Avg Order = ₹92 Meat/Spices + ₹20 Leak-Proof Packaging = ₹112 Direct Cost (57% Gross Margin).",
            requiredPermitsNote = "Mandatory FSSAI License (required for Swiggy/Zomato) + Municipal Trade License + Fire Extinguisher NOC.",
            realLifeTips = listOf(
                "Keep kitchen prep under 15 minutes—ratings above 4.4 stars unlock higher visibility on delivery apps.",
                "Put a direct WhatsApp reorder card inside every parcel to convert app buyers into zero-commission repeat orders.",
                "Weekend dinner orders (Fri–Sun) generate nearly 50% of weekly cloud kitchen profit."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.045,
            blueprint = listOf(
                BlueprintStep("1. Morning Buying", "Fresh Meat, Spices & Boxes", "Buy fresh chicken, seafood, spices, and leak-proof delivery boxes every morning."),
                BlueprintStep("2. Fast Cooking", "15-Minute Order Prep", "Cook orders on app alert and pack neatly to keep a 4.5+ star customer rating."),
                BlueprintStep("3. Delivery Apps", "Apps + Direct WhatsApp", "Get new buyers on food apps, then turn repeat buyers into direct WhatsApp orders."),
                BlueprintStep("4. Cash & Tax", "Weekly App Settlements", "Food apps transfer payouts every week after platform fees and 5% GST.")
            )
        ),
        BusinessTemplate(
            id = "areca_spice_unit",
            name = "Areca Nut & Spice Processing Unit",
            sector = "Agri-Processing & Wholesale",
            isStarter = false,
            setupCost = 280_000L,
            baseDailyCustomers = 18,
            basePrice = 1_850,
            baseUnitCost = 1_240,
            gstRate = 0.05,
            weeklyRent = 9_500L,
            weeklyUtilities = 5_200L,
            weeklyMaintenance = 2_500L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 30,
            maxDailyCapacity = 40,
            tagline = "Grade, sun/machine dry, pack, and supply coastal Karnataka areca nut, black pepper, and cashews.",
            workingHours = "08:00 AM – 06:30 PM (Grading, Drying & Dispatch Shifts)",
            keyRawMaterials = "Raw Malnad/coastal supari (areca nut), bold black pepper, raw cashew nuts, jute/PP 25kg bags & moisture meters.",
            unitBreakdownNote = "₹1,850 Wholesale Lot = ₹1,190 Farm-Gate Produce + ₹50 Drying/Grading/Bags = ₹1,240 Cost (33% Margin).",
            requiredPermitsNote = "APMC Mandi Trader License + FSSAI State License + GSTIN + E-Way Bill Portal.",
            realLifeTips = listOf(
                "Moisture level below 11% prevents fungal spoilage and commands a 10–15% higher mandi price.",
                "B2B spice buyers usually ask for 15–30 day credit—hire an Accountant early to recover Udhaar faster.",
                "Buying directly from grower cooperatives during harvest locks in your lowest raw material cost."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Farm Buying", "Direct From Local Growers", "Buy raw supari, black pepper, and cashews directly from farmers and societies."),
                BlueprintStep("2. Drying & Sorting", "Quality & Moisture Check", "Grade by size, dry to export standards, and pack in clean 25kg bags."),
                BlueprintStep("3. Bulk Selling", "Mandi & Interstate Buyers", "Supply bulk lots to wholesale merchants in Mangaluru, Hubballi, and Mumbai."),
                BlueprintStep("4. Cash & Tax", "15–30 Day Buyer Credit", "Big order values with 30% trade credit; collecting Udhaar on time is key.")
            )
        ),
        BusinessTemplate(
            id = "apparel_showroom",
            name = "Family Clothing & Footwear Showroom",
            sector = "Branded Retail Showroom",
            isStarter = false,
            setupCost = 750_000L,
            baseDailyCustomers = 38,
            basePrice = 1_450,
            baseUnitCost = 820,
            gstRate = 0.12,
            weeklyRent = 22_000L,
            weeklyUtilities = 6_500L,
            weeklyMaintenance = 3_000L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 5,
            maxDailyCapacity = 80,
            tagline = "Main-road air-conditioned showroom selling ethnic wear, casuals, kids' wear, and footwear.",
            workingHours = "09:30 AM – 09:30 PM (Peak on Weekends & Wedding Muhurat Dates)",
            keyRawMaterials = "Tiruppur cotton knitwear, Surat sarees & ethnic sets, Mumbai denims/shirts, branded footwear & barcode tags.",
            unitBreakdownNote = "₹1,450 Avg Bill = ₹790 Textile Hub Sourcing + ₹30 Packaging/Alteration = ₹820 Cost (43% Margin).",
            requiredPermitsNote = "Karnataka Shops & Establishment License + Regular GSTIN (12% ITC on textiles & commercial rent) + Fire NOC.",
            realLifeTips = listOf(
                "Sourcing directly from Tiruppur & Surat instead of local sub-agents adds 12–15% straight to gross margin.",
                "Wedding muhurat weeks and Dasara/Diwali drive huge family basket sizes—stock festive combos ahead of time.",
                "Commercial AC power is a major fixed bill; Commercial Solar & Lithium Backup cuts it by 25%."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.015,
            blueprint = listOf(
                BlueprintStep("1. Direct Sourcing", "Tiruppur, Surat & Mumbai", "Buy seasonal clothing lots and footwear straight from textile hubs for 43%+ margins."),
                BlueprintStep("2. Store Display", "Combo Offers & Billing", "Tag items cleanly, run festive family combos, and train staff to suggest add-ons."),
                BlueprintStep("3. Store Footfall", "Weekend & Wedding Shoppers", "Strong weekend traffic and wedding family shopping bring high daily sales."),
                BlueprintStep("4. Cash & Tax", "Card/UPI + 12% GST Credit", "Instant card/UPI payments plus full GST credit on rent and clothing bills.")
            )
        ),
        BusinessTemplate(
            id = "logistics_fleet",
            name = "Intercity Mini-Truck & Cargo Fleet",
            sector = "Transport & Supply Chain",
            isStarter = false,
            setupCost = 2_200_000L,
            baseDailyCustomers = 16,
            basePrice = 5_400,
            baseUnitCost = 2_650,
            gstRate = 0.12,
            weeklyRent = 18_000L,
            weeklyUtilities = 28_000L,
            weeklyMaintenance = 12_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 35,
            maxDailyCapacity = 36,
            tagline = "Commercial pickup trucks moving goods along NH-66 between Udupi, Mangaluru, Goa & Bengaluru.",
            workingHours = "24×7 Linehaul Dispatch (Night Highway Runs + Morning Unloading)",
            keyRawMaterials = "Commercial diesel, NHAI FASTag tolls, engine oil & radial tyres, GPS tracking & E-Way bill PODs.",
            unitBreakdownNote = "₹5,400 Avg Trip = ₹2,150 Diesel & Tolls + ₹500 Driver Trip Bata = ₹2,650 Cost (51% Gross Margin).",
            requiredPermitsNote = "RTO Commercial Goods Permit + E-Way Bill Portal + Regular GSTIN + Fleet Insurance.",
            realLifeTips = listOf(
                "Avoid empty return trips—matching return cargo from Mangaluru/Bengaluru doubles profit per kilometer.",
                "Corporate factories pay in 30 days (35% Udhaar), so maintain a healthy bank buffer for weekly diesel bills.",
                "Preventive servicing every 10,000 km avoids costly highway breakdowns."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Truck Readiness", "Diesel, FASTag & Servicing", "Plan regular servicing, diesel cards, and return loads so trucks never run empty."),
                BlueprintStep("2. Live Dispatch", "On-Time Cargo Trips", "Send drivers on factory, FMCG, and port cargo routes with digital delivery proof."),
                BlueprintStep("3. Monthly Clients", "Factory & Warehouse Deals", "Sign monthly transport contracts with local factories and wholesale depots."),
                BlueprintStep("4. Cash & Tax", "30-Day Corporate Billing", "High-value trips with 35% corporate credit; fuel efficiency drives your profit.")
            )
        ),
        BusinessTemplate(
            id = "fmcg_factory",
            name = "Bharat Packaged Foods & Snacks Factory",
            sector = "Manufacturing & National Brand",
            isStarter = false,
            setupCost = 8_500_000L,
            baseDailyCustomers = 45,
            basePrice = 12_500,
            baseUnitCost = 6_800,
            gstRate = 0.12,
            weeklyRent = 55_000L,
            weeklyUtilities = 48_000L,
            weeklyMaintenance = 24_000L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 30,
            maxDailyCapacity = 110,
            tagline = "Automated snacks, spices, and ready-to-cook food plant supplying super-stockists across India.",
            workingHours = "06:00 AM – 10:00 PM (2 Automated Production Shifts + Lab QA)",
            keyRawMaterials = "Bulk grains & pulses, edible oils, roasted spices, nitrogen-flushed laminated film rolls & corrugated master cartons.",
            unitBreakdownNote = "₹12,500 Distributor Case Lot = ₹5,900 Bulk Ingredients + ₹900 Nitrogen Pouch/Carton = ₹6,800 Cost (46% Margin).",
            requiredPermitsNote = "FSSAI Central Manufacturing License + KSPCB Pollution NOC + Fire Safety + ISO 9001 + GSTIN.",
            realLifeTips = listOf(
                "Running 2 shifts spreads fixed factory rent and machine depreciation across larger production volumes.",
                "Nitrogen-flushed packaging gives a 6-month shelf life, allowing distribution across South & West India.",
                "Once listed on NSE/BSE, use IPO equity funds rather than high-interest debt to scale nationwide."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.005,
            blueprint = listOf(
                BlueprintStep("1. Bulk Buying", "Forward Grain & Oil Deals", "Lock in multi-ton grain, cooking oil, and pouch film rates to protect unit cost."),
                BlueprintStep("2. Factory Line", "2-Shift Packing Plant", "Run automated roasting, spice blending, pouch sealing, and food safety lab checks."),
                BlueprintStep("3. Wide Reach", "State Super-Stockists", "Send full truckloads to super-stockists, supermarket chains, and export buyers."),
                BlueprintStep("4. Cash & Tax", "High Cash & Market Value", "Strong weekly cash flow, full GST credits, and high Dalal Street valuation.")
            )
        )
    )

    val staffRoles: List<StaffRole> = listOf(
        StaffRole("helper", "Shop / Kitchen Helper", 2_500L, 18, 4, "Helps with cleaning, packing, and faster customer service (+18 daily capacity)."),
        StaffRole("operator", "Skilled Cook / Technician / Driver", 4_500L, 28, 6, "Boosts order speed and product quality (+28 daily capacity)."),
        StaffRole("accountant", "Accountant & GST Clerk", 5_500L, 8, 8, "Cuts GST leaks by 15% and speeds up pending Udhaar recovery."),
        StaffRole("sales_exec", "Sales & Marketing Executive", 6_000L, 20, 5, "Brings +12% extra customers every week through local outreach."),
        StaffRole("manager", "Branch Operations Manager", 9_500L, 40, 14, "Handles daily operations smoothly (+40 daily capacity, big stress relief).")
    )

    val licenses: List<BusinessLicense> = listOf(
        BusinessLicense("udyam", "Udyam MSME Certificate", 1_500L, 10, "Official Govt MSME registration. Unlocks lower bank loan rates and subsidies."),
        BusinessLicense("shop_act", "Municipal Shop & Trade License", 3_000L, 12, "Required local shop permit; protects you from municipal inspection fines."),
        BusinessLicense("fssai", "FSSAI Food Safety License", 4_500L, 15, "Needed for food & spice businesses; builds buyer trust and app approvals."),
        BusinessLicense("gst_reg", "Regular GSTIN & E-Way Bill", 5_000L, 18, "Lets you bill corporate clients and claim full GST Input Tax Credits."),
        BusinessLicense("iso_noc", "Fire Safety, Pollution NOC & ISO 9001", 25_000L, 25, "Required for factories, showrooms, and fleet contracts; raises company value.")
    )

    val initialRivals: List<RivalCompany> = listOf(
        RivalCompany("Ramesh Pai (Pai Traders, Udupi)", "Safe & Cash-Rich", 450_000L, 1.028),
        RivalCompany("Divya Hegde (Coastal Fresh Foods)", "Quality & Brand Focused", 1_200_000L, 1.036),
        RivalCompany("Suresh Shetty (Shetty Logistics)", "Fast Loan Expansion", 3_800_000L, 1.044),
        RivalCompany("Vikram Kamath (Kaveri Retail Group)", "Multi-City Store Chain", 12_500_000L, 1.048),
        RivalCompany("Ananya Rao (Deccan Consumer Brands)", "FMCG & Export Leader", 42_000_000L, 1.052)
    )

    val businessGoals: List<BusinessGoalStep> = listOf(
        BusinessGoalStep("goal_cash_25k", "Build ₹25,000 Cash Reserve", "Keep ₹25,000 liquid cash in your bank account.", 5_000L),
        BusinessGoalStep("goal_hire_1", "Hire Your First Staff Member", "Go to Staff & Licenses tab and hire 1 helper or operator.", 6_500L),
        BusinessGoalStep("goal_upgrade_1", "Upgrade Shop or Open Branch", "Upgrade your business level or open a 2nd branch in Ops.", 12_000L),
        BusinessGoalStep("goal_tech_1", "Install Your First Tech Upgrade", "Buy Smart UPI POS or WhatsApp Club in How It Works & Ops.", 14_000L),
        BusinessGoalStep("goal_contract_1", "Sign a Client Supply Contract", "Sign any client supply contract in How It Works & Ops.", 16_000L),
        BusinessGoalStep("goal_city_1", "Expand to a New Business City", "Unlock Udupi, Mangaluru, or Bengaluru in Cities & Ventures.", 25_000L),
        BusinessGoalStep("goal_nw_15l", "Reach ₹15.00 Lakh & Go Public", "Grow net worth to ₹15 Lakh to launch your SME IPO.", 125_000L)
    )

    val contracts: List<SupplyContractTemplate> = listOf(
        SupplyContractTemplate(
            id = "cnt_tiffin_campus",
            clientName = "Manipal Student Hostel Mess",
            title = "Morning Idli & Coffee Daily Supply",
            requiredBizId = "tiffin_cart",
            minRating = 4.10,
            minCompliance = 25,
            durationDays = 14,
            dailyPayout = 1_150L,
            upfrontDeposit = 2_500L,
            completionBonus = 5_500L,
            reputationReward = 4
        ),
        SupplyContractTemplate(
            id = "cnt_kirana_pg",
            clientName = "Udupi Working Women's Hostel",
            title = "Weekly Rice, Oil & Grocery Supply",
            requiredBizId = "kirana_store",
            minRating = 4.10,
            minCompliance = 35,
            durationDays = 14,
            dailyPayout = 1_850L,
            upfrontDeposit = 5_000L,
            completionBonus = 9_500L,
            reputationReward = 5
        ),
        SupplyContractTemplate(
            id = "cnt_digital_taluk",
            clientName = "District School & College Group",
            title = "Exam Hall Tickets & Smart ID Cards",
            requiredBizId = "digital_hub",
            minRating = 4.15,
            minCompliance = 35,
            durationDays = 14,
            dailyPayout = 2_400L,
            upfrontDeposit = 6_000L,
            completionBonus = 12_000L,
            reputationReward = 6
        ),
        SupplyContractTemplate(
            id = "cnt_cloud_itpark",
            clientName = "Mangaluru IT Park Offices",
            title = "Daily Office Lunch Box Subscription",
            requiredBizId = "cloud_kitchen",
            minRating = 4.20,
            minCompliance = 40,
            durationDays = 21,
            dailyPayout = 3_200L,
            upfrontDeposit = 9_000L,
            completionBonus = 18_500L,
            reputationReward = 7
        ),
        SupplyContractTemplate(
            id = "cnt_areca_export",
            clientName = "New Mangalore Port Export House",
            title = "Export-Grade Pepper & Supari Order",
            requiredBizId = "areca_spice_unit",
            minRating = 4.20,
            minCompliance = 50,
            durationDays = 21,
            dailyPayout = 8_500L,
            upfrontDeposit = 35_000L,
            completionBonus = 55_000L,
            reputationReward = 9
        ),
        SupplyContractTemplate(
            id = "cnt_apparel_uniform",
            clientName = "Coastal Hospital & Hotel Chain",
            title = "Annual Staff Uniforms & Ethnic Wear",
            requiredBizId = "apparel_showroom",
            minRating = 4.25,
            minCompliance = 55,
            durationDays = 30,
            dailyPayout = 14_500L,
            upfrontDeposit = 75_000L,
            completionBonus = 120_000L,
            reputationReward = 10
        ),
        SupplyContractTemplate(
            id = "cnt_logistics_nh66",
            clientName = "NH-66 E-Commerce Warehouse",
            title = "Dedicated Night Cargo Truck Route",
            requiredBizId = "logistics_fleet",
            minRating = 4.25,
            minCompliance = 65,
            durationDays = 30,
            dailyPayout = 28_000L,
            upfrontDeposit = 180_000L,
            completionBonus = 260_000L,
            reputationReward = 12
        ),
        SupplyContractTemplate(
            id = "cnt_fmcg_national",
            clientName = "South India Supermarket Chain",
            title = "House-Brand Snacks & Spices Supply",
            requiredBizId = "fmcg_factory",
            minRating = 4.30,
            minCompliance = 75,
            durationDays = 30,
            dailyPayout = 65_000L,
            upfrontDeposit = 450_000L,
            completionBonus = 650_000L,
            reputationReward = 15
        )
    )

    val treasuryStocks: List<TreasuryStockTemplate> = listOf(
        TreasuryStockTemplate("NIFTYBEES", "Nippon Nifty 50 Index ETF", "Index ETF", 268.0, 0.018, 0.0004),
        TreasuryStockTemplate("HDFCBANK", "HDFC Bank Ltd.", "Banking", 1_740.0, 0.024, 0.0005),
        TreasuryStockTemplate("BEL", "Bharat Electronics Ltd.", "Defence & PSU", 315.0, 0.032, 0.0004),
        TreasuryStockTemplate("TATASTEEL", "Tata Steel Ltd.", "Metals & Infra", 156.0, 0.036, 0.0006),
        TreasuryStockTemplate("NTPC", "NTPC Power & Green Energy", "Power & Energy", 385.0, 0.026, 0.0007),
        TreasuryStockTemplate("GOLDETF", "Sovereign Gold ETF", "Gold Safety", 64.0, 0.014, 0.0002)
    )

    val achievements: List<VyaparAchievement> = listOf(
        VyaparAchievement("ach_first_lakh", "Lakhpati Business Owner", "Save ₹1,00,000 cash in your bank account.", 15_000L, 4),
        VyaparAchievement("ach_contract_pro", "Trusted B2B Supplier", "Sign your first client supply contract.", 10_000L, 5),
        VyaparAchievement("ach_multi_venture", "Multi-Business Owner", "Run 2 or more different businesses at once.", 25_000L, 6),
        VyaparAchievement("ach_branch_network", "Regional Chain Builder", "Expand to 3 or more total branches.", 30_000L, 6),
        VyaparAchievement("ach_city_network", "Multi-City Brand", "Expand your business network into 2 or more cities.", 45_000L, 7),
        VyaparAchievement("ach_tech_pioneer", "Modern Digital Business", "Install 3 or more business tech & R&D upgrades.", 35_000L, 6),
        VyaparAchievement("ach_cibil_elite", "800+ CIBIL Prime Borrower", "Achieve a 800+ Business CIBIL credit score.", 30_000L, 7),
        VyaparAchievement("ach_govt_compliant", "100% License Compliant", "Get all 5 government licenses & permits.", 35_000L, 8),
        VyaparAchievement("ach_district_owner", "District Multi-Branch Leader", "Reach ₹15.00 Lakh total company net worth.", 75_000L, 8),
        VyaparAchievement("ach_rival_buyout", "Competitor Buyout Boss", "Buy out your first rival company.", 100_000L, 10),
        VyaparAchievement("ach_dalal_ipo", "Dalal Street Listed Company", "List your company on NSE/BSE stock exchange.", 250_000L, 15),
        VyaparAchievement("ach_ipo_tycoon", "National Business Tycoon", "Reach ₹5.00 Crore total company net worth.", 1_500_000L, 20)
    )

    val events: List<BusinessEvent> = listOf(
        // ================= SITUATION-SPECIFIC DYNAMIC SCENARIOS =================
        // 1. LOW CASH CRUNCH
        BusinessEvent(
            id = "sit_cash_01",
            category = "CASH CRUNCH",
            sectorTag = "ALL",
            situationTag = "LOW_CASH",
            scalableMoney = false,
            title = "Low Bank Balance Alert in {CITY}!",
            description = "Your liquid bank cash is running tight before weekly rent, salaries, and supplier bills. A friendly wholesaler offers 7-day emergency stock credit, or you can run a quick cash-only clearance sale.",
            choices = listOf(
                EventChoice("Run 1-Day Cash-Only Clearance Sale (+₹6,500 Cash)", cashDelta = 6_500L, ratingDelta = -0.05, cibilDelta = 3, logText = "Ran an urgent cash clearance sale to protect bank liquidity."),
                EventChoice("Take Short-Term Supplier Credit (+₹4,500 Cash, +2 Stress)", cashDelta = 4_500L, stressDelta = 2, logText = "Arranged 7-day supplier credit to keep {BIZ} running smoothly.")
            )
        ),
        BusinessEvent(
            id = "sit_cash_02",
            category = "CASH CRUNCH",
            sectorTag = "ALL",
            situationTag = "LOW_CASH",
            scalableMoney = false,
            title = "Local Merchant Association Working-Capital Support",
            description = "Because your bank balance is low, the {CITY} Traders Association offers a quick working-capital grant if you attend their morning cash-flow workshop.",
            choices = listOf(
                EventChoice("Attend Workshop & Claim ₹5,000 Micro-Grant", cashDelta = 5_000L, reputationDelta = 2, cibilDelta = 2, logText = "Received ₹5,000 working capital support from {CITY} Traders Association."),
                EventChoice("Stay at {BIZ} & Push Instant UPI Sales (+₹3,500)", cashDelta = 3_500L, stressDelta = 3, logText = "Focused on instant UPI and cash counter sales today.")
            )
        ),

        // 2. HIGH CASH SURPLUS
        BusinessEvent(
            id = "sit_surplus_01",
            category = "GROWTH DEAL",
            sectorTag = "ALL",
            situationTag = "HIGH_CASH_SURPLUS",
            title = "Prime Main-Road Corner Spot Available in {CITY}!",
            description = "{COMPANY} has strong bank cash reserves! A landlord on the busiest main road offers a discounted billboard + pop-up kiosk spot for 30 days.",
            choices = listOf(
                EventChoice("Book Main-Road Billboard & Kiosk (₹18,000 → +₹46,000)", cashDelta = -18_000L, profitBoost = 46_000L, reputationDelta = 5, logText = "Booked prime main-road visibility in {CITY}; walk-in sales surged!"),
                EventChoice("Keep Cash Safely in Bank", logText = "Held onto surplus cash reserves.")
            )
        ),
        BusinessEvent(
            id = "sit_surplus_02",
            category = "BULK BUY",
            sectorTag = "ALL",
            situationTag = "HIGH_CASH_SURPLUS",
            title = "Wholesaler Offers Season-Long Bulk Lock Rate",
            description = "With plenty of cash in {COMPANY}'s bank account, your supplier lets you pre-buy raw materials at a steep upfront cash discount.",
            choices = listOf(
                EventChoice("Pre-Buy Season Stock (₹22,000 → +₹52,000 Return)", cashDelta = -22_000L, profitBoost = 52_000L, logText = "Used surplus cash to lock in wholesale season stock at huge savings!"),
                EventChoice("Buy Weekly as Usual", logText = "Kept regular weekly stock purchases.")
            )
        ),

        // 3. PROFIT STREAK
        BusinessEvent(
            id = "sit_streak_01",
            category = "FRANCHISE OFFER",
            sectorTag = "ALL",
            situationTag = "PROFIT_STREAK",
            title = "Local Entrepreneur Wants a {BIZ} Franchise!",
            description = "Seeing {BIZ} make steady daily profits, a young investor in {TOP_CITY} offers an upfront franchise fee to copy your exact setup!",
            choices = listOf(
                EventChoice("Sign Franchise Partner (+₹28,000 Fee, +6 Rep)", cashDelta = 28_000L, reputationDelta = 6, stressDelta = 4, cibilDelta = 5, logText = "Signed first franchise partner for {BIZ}; earned ₹28,000 franchise fee!"),
                EventChoice("Keep Full Brand Control For Now (+3 Rep)", reputationDelta = 3, logText = "Declined outside franchise to keep 100% brand quality control.")
            )
        ),
        BusinessEvent(
            id = "sit_streak_02",
            category = "MEDIA FEATURE",
            sectorTag = "ALL",
            situationTag = "PROFIT_STREAK",
            title = "Karnataka Business Magazine Profiles {COMPANY}!",
            description = "Your consistent profit streak caught the eye of regional business reporters covering successful hometown founders.",
            choices = listOf(
                EventChoice("Give Founder Interview & Photo Shoot (₹2,500 → +₹12,000)", cashDelta = -2_500L, profitBoost = 12_000L, reputationDelta = 8, logText = "Featured in Karnataka Business Magazine; trust and orders climbed!"),
                EventChoice("Share Brief Phone Quote (+4 Rep)", reputationDelta = 4, logText = "Shared short quote with business reporters.")
            )
        ),

        // 4. HIGH UDHAAR (PENDING CREDIT)
        BusinessEvent(
            id = "sit_udhaar_01",
            category = "UDHAAR RECOVERY",
            sectorTag = "ALL",
            situationTag = "HIGH_UDHAAR",
            scalableMoney = false,
            title = "Heavy Pending Udhaar on Your Khata Book!",
            description = "A lot of {COMPANY}'s money is stuck in customer Udhaar. Sending polite WhatsApp UPI payment links with a small early-pay discount can bring cash back fast.",
            choices = listOf(
                EventChoice("Send WhatsApp UPI Links (Recover ₹12,000 Cash)", cashDelta = 12_000L, udhaarDelta = -13_000L, cibilDelta = 3, logText = "Collected ₹12,000 overdue Udhaar via automated WhatsApp UPI reminders!"),
                EventChoice("Visit Top Credit Buyers in Person (Recover ₹16,000, +5 Stress)", cashDelta = 16_000L, udhaarDelta = -16_000L, stressDelta = 5, cibilDelta = 4, logText = "Personally visited credit buyers in {CITY} and recovered ₹16,000!")
            )
        ),
        BusinessEvent(
            id = "sit_udhaar_02",
            category = "UDHAAR RECOVERY",
            sectorTag = "ALL",
            situationTag = "HIGH_UDHAAR",
            scalableMoney = false,
            title = "Regular Khata Buyer Asks for More Credit",
            description = "A repeat buyer who already owes you money wants another large order on credit today. How do you handle it?",
            choices = listOf(
                EventChoice("Ask for 50% Old Dues First (+₹8,000 Cash)", cashDelta = 8_000L, udhaarDelta = -4_000L, ratingDelta = 0.04, logText = "Set strict 50-50 Khata rule; collected ₹8,000 upfront cash."),
                EventChoice("Switch Buyer to Cash/UPI Only Until Cleared", ratingDelta = -0.06, logText = "Paused extra credit for overdue Khata customer to protect cash flow.")
            )
        ),

        // 5. OVER CAPACITY / HEAVY RUSH
        BusinessEvent(
            id = "sit_cap_01",
            category = "HEAVY RUSH",
            sectorTag = "ALL",
            situationTag = "OVER_CAPACITY",
            title = "Long Queues Outside {BIZ} — Near 100% Capacity!",
            description = "Your {BIZ} in {CITY} is packed! Some customers are walking away because wait times are getting long.",
            choices = listOf(
                EventChoice("Set Up Express Token Counter (₹2,500 → +₹9,500 Profit)", cashDelta = -2_500L, profitBoost = 9_500L, ratingDelta = 0.14, stressDelta = 4, logText = "Added an express counter during peak rush; served every waiting customer!"),
                EventChoice("Keep Normal Pace (Save Cost, Slight Wait Delay)", profitBoost = 2_000L, ratingDelta = -0.08, logText = "Handled heavy rush at normal speed; a few buyers faced wait times.")
            )
        ),
        BusinessEvent(
            id = "sit_cap_02",
            category = "HEAVY RUSH",
            sectorTag = "ALL",
            situationTag = "OVER_CAPACITY",
            title = "Peak Hour Bottleneck — Pre-Pack Combos?",
            description = "Your current setup is running at full stretch. Pre-packing top-selling items before rush hour can double counter speed.",
            choices = listOf(
                EventChoice("Pre-Pack Top Combos (₹1,800 → +₹7,200 Profit)", cashDelta = -1_800L, profitBoost = 7_200L, ratingDelta = 0.12, logText = "Pre-packed peak-hour combos for {BIZ}; queue times dropped by half!"),
                EventChoice("Make Everything Fresh on Order", ratingDelta = 0.05, stressDelta = 5, logText = "Kept made-to-order pace despite heavy crowd.")
            )
        ),

        // 6. LOW CUSTOMER RATING
        BusinessEvent(
            id = "sit_rat_01",
            category = "QUALITY FIX",
            sectorTag = "ALL",
            situationTag = "LOW_RATING",
            title = "Google Maps & Local Reviews Mention Slow Service at {BIZ}",
            description = "Your customer rating has dipped below 4.0 stars. Fixing quality and offering a free welcome sample this week can win back trust.",
            choices = listOf(
                EventChoice("Run Quality Fix & Free Welcome Sample (₹3,000)", cashDelta = -3_000L, ratingDelta = 0.32, reputationDelta = 4, logText = "Upgraded service quality at {BIZ}; customer star rating jumped back up!"),
                EventChoice("Personally Apologize & Supervise Counter (+5 Stress)", ratingDelta = 0.18, stressDelta = 5, logText = "Supervised every order personally to improve customer reviews.")
            )
        ),

        // 7. HIGH FOUNDER STRESS
        BusinessEvent(
            id = "sit_str_01",
            category = "FOUNDER HEALTH",
            sectorTag = "ALL",
            situationTag = "HIGH_STRESS",
            title = "High Workload Warning — You Need a Break!",
            description = "Running {COMPANY} non-stop has pushed your stress high. Taking an evening off along the coast will keep your decisions sharp.",
            choices = listOf(
                EventChoice("Take Coastal Evening Break & Delegate (₹2,000)", cashDelta = -2_000L, stressDelta = -22, logText = "Took a refreshing coastal break; returned energized to lead {COMPANY}!"),
                EventChoice("Keep Working Late Tonight (+₹2,500, +6 Stress)", profitBoost = 2_500L, stressDelta = 6, logText = "Pushed through late-night work despite high fatigue.")
            )
        ),

        // 8. HIGH DEBT / CIBIL CREDIT DESK
        BusinessEvent(
            id = "sit_debt_01",
            category = "CIBIL & LOAN DESK",
            sectorTag = "ALL",
            situationTag = "HIGH_DEBT",
            title = "Bank Credit Officer Reviews Your CIBIL & Loan Repayment",
            description = "Your active bank debt is noticeable. Making an extra goodwill principal payment now boosts your CIBIL credit score and lowers future loan interest.",
            choices = listOf(
                EventChoice("Pay ₹10,000 Extra Principal (+12 CIBIL, +5 Rep)", cashDelta = -10_000L, reputationDelta = 5, stressDelta = -3, cibilDelta = 12, logText = "Made goodwill loan payment; CIBIL score rose +12 points!"),
                EventChoice("Keep Cash in Hand & Pay Regular Weekly Interest", logText = "Kept liquid cash reserve and paid standard weekly EMI.")
            )
        ),
        BusinessEvent(
            id = "sit_cibil_01",
            category = "CIBIL PRIME",
            sectorTag = "ALL",
            situationTag = "HIGH_CIBIL",
            title = "780+ CIBIL Prime Score Unlocks Bank Fee Waiver!",
            description = "Because {COMPANY} maintains a strong CIBIL credit score ({CIBIL_SCORE}), your bank waives annual OD renewal & POS fees!",
            choices = listOf(
                EventChoice("Claim Prime Borrower Fee Refund (+₹8,500 Cash, +5 CIBIL)", cashDelta = 8_500L, reputationDelta = 4, cibilDelta = 5, logText = "Received ₹8,500 CIBIL Prime borrower fee refund from bank!"),
                EventChoice("Apply Credit Toward Lower Rate (+8 CIBIL)", cibilDelta = 8, reputationDelta = 3, logText = "Strengthened CIBIL credit profile with bank.")
            )
        ),

        // 9. NO STAFF / SOLO OPERATOR
        BusinessEvent(
            id = "sit_staff_01",
            category = "TEAM & HIRING",
            sectorTag = "ALL",
            situationTag = "NO_STAFF",
            title = "Running {BIZ} Alone Is Slowing You Down",
            description = "You are handling buying, billing, and cleaning all by yourself. A part-time local youth wants to help out this week.",
            choices = listOf(
                EventChoice("Hire Part-Time Trainee for 1 Week (₹1,500 → +₹5,500)", cashDelta = -1_500L, profitBoost = 5_500L, stressDelta = -6, logText = "Brought in a local trainee helper; served more customers with less stress!"),
                EventChoice("Continue Handling Everything Solo", stressDelta = 4, logText = "Continued running {BIZ} solo to save wages.")
            )
        ),

        // 10. MULTI-BRANCH & MULTI-CITY EXPANSION
        BusinessEvent(
            id = "sit_branch_01",
            category = "MULTI-BRANCH",
            sectorTag = "ALL",
            situationTag = "MULTI_BRANCH",
            title = "Keep Same Taste & Quality Across All Branches",
            description = "With multiple branches of {BIZ} running, customers expect the exact same quality and billing speed at every branch.",
            choices = listOf(
                EventChoice("Roll Out Central Checklist & Billing App (₹4,500)", cashDelta = -4_500L, profitBoost = 14_000L, ratingDelta = 0.16, logText = "Standardized operations across all branches of {BIZ}!"),
                EventChoice("Let Each Branch Run Independently", profitBoost = 3_000L, logText = "Allowed branch teams to manage locally.")
            )
        ),
        BusinessEvent(
            id = "sit_city_01",
            category = "CITY NETWORK",
            sectorTag = "ALL",
            situationTag = "MULTI_CITY",
            title = "Intercity Supply & Branding Sync ({CITY_COUNT} Cities)",
            description = "Now that {COMPANY} operates across {CITY_COUNT} cities including {TOP_CITY}, connecting city warehouses cuts transport costs!",
            choices = listOf(
                EventChoice("Launch Shared Intercity Supply Route (₹9,000 → +₹24,000)", cashDelta = -9_000L, profitBoost = 24_000L, reputationDelta = 5, logText = "Connected {CITY} and {TOP_CITY} supply routes; saved big on freight!"),
                EventChoice("Source Separately in Each City", profitBoost = 4_000L, logText = "Kept local city-by-city sourcing.")
            )
        ),

        // 11. NO TECH UPGRADES
        BusinessEvent(
            id = "sit_tech_01",
            category = "DIGITAL BOOST",
            sectorTag = "ALL",
            situationTag = "NO_UPGRADES",
            title = "Customers Ask for Instant Digital Bills & WhatsApp Orders",
            description = "Competitors in {CITY} are using digital POS and WhatsApp repeat-order reminders. A local tech vendor offers a starter trial!",
            choices = listOf(
                EventChoice("Run 7-Day Smart Billing & QR Trial (₹2,200 → +₹6,800)", cashDelta = -2_200L, profitBoost = 6_800L, ratingDelta = 0.14, logText = "Tested digital billing at {BIZ}; repeat orders jumped immediately!"),
                EventChoice("Stick to Paper Bills for Now", logText = "Continued using manual paper billing.")
            )
        ),

        // 12. IPO LISTED COMPANY
        BusinessEvent(
            id = "sit_ipo_01",
            category = "DALAL STREET",
            sectorTag = "ALL",
            situationTag = "IPO_LISTED",
            title = "Mutual Fund Analysts Visit {COMPANY} HQ!",
            description = "Institutional investors from Mumbai are impressed by your listed growth and want a quarterly earnings presentation.",
            choices = listOf(
                EventChoice("Host Investor Meet & Live Plant Tour (₹15,000)", cashDelta = -15_000L, profitBoost = 55_000L, reputationDelta = 8, cibilDelta = 10, logText = "Hosted Mumbai fund managers; institutional buying boosted {COMPANY}!"),
                EventChoice("Publish Simple Digital Earnings Note (+₹18,000)", profitBoost = 18_000L, reputationDelta = 3, logText = "Released clean quarterly investor update.")
            )
        ),

        // 13. SEASONAL / ECONOMY-ADAPTIVE SCENARIOS
        BusinessEvent(
            id = "sit_fest_01",
            category = "FESTIVE BOOM",
            sectorTag = "ALL",
            situationTag = "FESTIVE_BOOM",
            title = "Dasara & Diwali Festive Shopping Explosion!",
            description = "Festive lights are up across {CITY}! Families are spending freely on food, gifts, clothes, and services.",
            choices = listOf(
                EventChoice("Launch Festive Gift Packs & Late Hours (₹3,500)", cashDelta = -3_500L, profitBoost = 14_500L, ratingDelta = 0.16, logText = "Festive gift packs and late hours brought record sales to {BIZ}!"),
                EventChoice("Run Regular Hours With Festive Greeting", profitBoost = 5_000L, logText = "Enjoyed strong festive walk-in sales.")
            )
        ),
        BusinessEvent(
            id = "sit_monsoon_01",
            category = "MONSOON SEASON",
            sectorTag = "ALL",
            situationTag = "MONSOON",
            title = "Heavy Coastal Monsoon Rain Slows Walk-Ins",
            description = "Non-stop rain in {CITY} is keeping people indoors. Offering free home delivery within 3 km can turn rain into an advantage!",
            choices = listOf(
                EventChoice("Start Rainy-Day Raincoat Delivery (₹2,000)", cashDelta = -2_000L, profitBoost = 8_200L, ratingDelta = 0.15, logText = "Launched rainy-day doorstep delivery; orders stayed strong despite heavy rain!"),
                EventChoice("Wait for Rain to Clear", profitBoost = -1_800L, logText = "Walk-in footfall stayed quiet during heavy monsoon showers.")
            )
        ),
        BusinessEvent(
            id = "sit_inf_01",
            category = "INFLATION SHIELD",
            sectorTag = "ALL",
            situationTag = "INFLATION",
            title = "Commercial LPG, Diesel & Wholesale Rates Jump",
            description = "Fuel and raw material costs have risen across Karnataka. Smart combo pricing helps protect profit without upsetting buyers.",
            choices = listOf(
                EventChoice("Introduce Value Combos & Trim Waste (₹1,500)", cashDelta = -1_500L, profitBoost = 6_800L, ratingDelta = 0.08, logText = "Protected margins during inflation using smart value combos!"),
                EventChoice("Absorb Higher Costs for Now", profitBoost = -2_200L, ratingDelta = 0.10, logText = "Kept old prices steady despite rising wholesale costs.")
            )
        ),

        BusinessEvent(
            id = "sit_stock_01",
            category = "STOCK RUNWAY",
            sectorTag = "ALL",
            situationTag = "LOW_STOCK_RUNWAY",
            title = "Raw Material Stock Running Low at {BIZ}!",
            description = "Your current stock buffer is thin compared to daily sales in {CITY}. Topping up inventory now prevents lost orders tomorrow.",
            choices = listOf(
                EventChoice("Replenish Fresh Stock Now (₹4,500 → +₹11,000 Profit)", cashDelta = -4_500L, profitBoost = 11_000L, ratingDelta = 0.12, logText = "Restocked {BIZ} before running out of key items; sales kept flowing!"),
                EventChoice("Order Only Bare Minimum Today (₹1,800)", cashDelta = -1_800L, profitBoost = 3_200L, logText = "Ordered minimal stock for {BIZ} to keep cash tight.")
            )
        ),
        BusinessEvent(
            id = "sit_margin_01",
            category = "MARGIN DOCTOR",
            sectorTag = "ALL",
            situationTag = "STRESSED_MARGINS",
            title = "Tight Profit Margin Alert at {BIZ}!",
            description = "Expenses are eating into {BIZ}'s profit margin. Bundling high-margin items and cutting small waste can lift net profit right away.",
            choices = listOf(
                EventChoice("Launch High-Margin Combo & Cut Waste (₹2,000 → +₹8,500)", cashDelta = -2_000L, profitBoost = 8_500L, ratingDelta = 0.08, logText = "Fixed tight margins at {BIZ} with smart combo pricing & waste control!"),
                EventChoice("Keep Current Menu & Pricing", profitBoost = 1_500L, logText = "Kept current menu and pricing structure at {BIZ}.")
            )
        ),
        // ================= GENERAL & SECTOR SCENARIOS (SIMPLE ENGLISH) =================
        BusinessEvent(
            id = "sc_01",
            category = "SUPPLIER DEAL",
            sectorTag = "ALL",
            title = "Mangaluru Wholesaler Offers 14% Cash Discount",
            description = "Your main supplier offers an instant 14% discount if you pay cash upfront for this cycle's raw materials.",
            choices = listOf(
                EventChoice("Pay Cash Upfront (Spend ₹4,000 → Earn +₹6,500)", cashDelta = -4_000L, profitBoost = 6_500L, ratingDelta = 0.08, logText = "Saved 14% on raw materials with upfront cash deal."),
                EventChoice("Keep Normal Weekly Payment", logText = "Continued regular weekly supplier billing.")
            )
        ),
        BusinessEvent(
            id = "sc_02",
            category = "SUPPLY DELAY",
            sectorTag = "ALL",
            title = "Western Ghats Landslide Delays Highway Trucks",
            description = "Heavy rain on Agumbe & Shiradi Ghat delayed supply trucks for 48 hours. Local backup stock is available at a small premium.",
            choices = listOf(
                EventChoice("Buy Local Backup Stock (₹3,200)", cashDelta = -3_200L, ratingDelta = 0.12, stressDelta = 3, logText = "Bought local backup stock during highway delay; zero empty shelves!"),
                EventChoice("Sell Existing Stock & Close Early", profitBoost = -2_800L, ratingDelta = -0.14, logText = "Closed early after running out of stock during highway delay.")
            )
        ),
        BusinessEvent(
            id = "sc_03",
            category = "MANDI RATES",
            sectorTag = "FOOD",
            title = "Tomato, Onion & Coconut Mandi Prices Jump 45%",
            description = "Wholesale vegetable and coconut rates spiked overnight in {CITY}. How should {BIZ} respond?",
            choices = listOf(
                EventChoice("Keep Menu Prices Same for Loyal Buyers", profitBoost = -2_200L, ratingDelta = 0.18, logText = "Held menu prices steady during vegetable spike; customers loved it!"),
                EventChoice("Add Small Temporary ₹5 Plate Surcharge", profitBoost = 1_400L, ratingDelta = -0.10, logText = "Added temporary ₹5 surcharge to cover mandi price jump.")
            )
        ),
        BusinessEvent(
            id = "sc_04",
            category = "BRANDING",
            sectorTag = "ALL",
            title = "Upgrade to Printed Eco-Friendly Carry Bags",
            description = "A Bengaluru packaging company offers custom-printed paper bags and boxes with {COMPANY}'s logo.",
            choices = listOf(
                EventChoice("Order Custom Logo Packaging (₹3,500)", cashDelta = -3_500L, profitBoost = 5_200L, ratingDelta = 0.20, reputationDelta = 4, logText = "Launched custom logo packaging for {BIZ}; brand recall jumped!"),
                EventChoice("Use Plain Packaging", logText = "Kept standard plain bags to save cash.")
            )
        ),
        BusinessEvent(
            id = "sc_05",
            category = "FARM DIRECT",
            sectorTag = "AGRI",
            minNetWorth = 150_000L,
            title = "Direct Farmer Cooperative Supply Tie-Up",
            description = "A Malnad growers' group wants to sell graded spices and areca nut directly to you with zero broker fees.",
            choices = listOf(
                EventChoice("Sign Direct Grower Deal (₹25,000)", cashDelta = -25_000L, profitBoost = 38_000L, reputationDelta = 5, logText = "Signed direct farmer cooperative tie-up; cut middleman costs!"),
                EventChoice("Buy at Regular APMC Mandi", profitBoost = 4_500L, logText = "Bought regular lots at APMC auction.")
            )
        ),
        BusinessEvent(
            id = "mkt_01",
            category = "LOCAL RUSH",
            sectorTag = "ALL",
            title = "Grand Temple Jatre & College Fest in {CITY}",
            description = "Thousands of visitors and students are gathering near {BIZ} for the annual Jatre festival and college fest.",
            choices = listOf(
                EventChoice("Run Extra Hours & Double Stock (₹3,000)", cashDelta = -3_000L, profitBoost = 12_000L, ratingDelta = 0.15, stressDelta = 5, logText = "Served huge Jatre & college fest crowd with extended hours!"),
                EventChoice("Stay Open Regular Hours", profitBoost = 3_800L, logText = "Enjoyed good festive footfall during regular hours.")
            )
        ),
        BusinessEvent(
            id = "mkt_02",
            category = "WEDDING SEASON",
            sectorTag = "RETAIL",
            title = "Wedding Season Family Shopping Rush",
            description = "Multiple auspicious wedding dates have sparked heavy family shopping across {CITY}.",
            choices = listOf(
                EventChoice("Launch Wedding Family Combo Offers (₹6,000)", cashDelta = -6_000L, profitBoost = 19_500L, ratingDelta = 0.18, logText = "Wedding family combo packs sold out at {BIZ}!"),
                EventChoice("Give Flat 5% Cash Discount", profitBoost = 7_200L, logText = "Attracted steady wedding shoppers with 5% discount.")
            )
        ),
        BusinessEvent(
            id = "mkt_03",
            category = "EXAM RUSH",
            sectorTag = "TECH",
            title = "Govt Exam Hall Ticket & Scholarship Deadline",
            description = "State exam and scholarship portals close in 48 hours. Students are queuing outside {BIZ}.",
            choices = listOf(
                EventChoice("Open Late-Night Express Counter (₹1,200)", cashDelta = -1_200L, profitBoost = 7_800L, ratingDelta = 0.22, stressDelta = 4, logText = "Helped 150+ students beat exam deadlines with late-night desk!"),
                EventChoice("Serve Daytime Walk-Ins Only", profitBoost = 3_200L, logText = "Completed daytime student applications steadily.")
            )
        ),
        BusinessEvent(
            id = "mkt_04",
            category = "BULK ORDER",
            sectorTag = "FOOD",
            title = "450-Plate Wedding Breakfast Catering Order",
            description = "A marriage hall manager in {CITY} wants 450 plates of hot coastal breakfast delivered by 7:30 AM tomorrow.",
            choices = listOf(
                EventChoice("Accept Catering Order (₹4,500 Prep)", cashDelta = -4_500L, profitBoost = 14_500L, ratingDelta = 0.20, stressDelta = 6, logText = "Delivered 450-plate wedding breakfast on time; earned huge praise!"),
                EventChoice("Focus on Regular Counter Customers", ratingDelta = -0.04, logText = "Passed on bulk catering to serve regular walk-in buyers.")
            )
        ),
        BusinessEvent(
            id = "mkt_05",
            category = "WEATHER BOOST",
            sectorTag = "ALL",
            title = "Sunny Coastal Heatwave Doubles Afternoon Demand",
            description = "Warm coastal weather has doubled afternoon demand for cold drinks, buttermilk, and quick refreshments.",
            choices = listOf(
                EventChoice("Add Chiller & Summer Specials (₹2,200)", cashDelta = -2_200L, profitBoost = 7_400L, ratingDelta = 0.12, logText = "Added summer chiller specials; afternoon sales jumped!"),
                EventChoice("Keep Regular Menu", profitBoost = 1_800L, logText = "Saw steady afternoon sales.")
            )
        ),
        BusinessEvent(
            id = "dig_01",
            category = "VIRAL REEL",
            sectorTag = "ALL",
            title = "Local Instagram Vlogger Reel Crosses 2.5 Lakh Views!",
            description = "A popular Karnataka food & business vlogger posted a reel praising {BIZ} in {CITY}!",
            choices = listOf(
                EventChoice("Boost Reel & Run 10% Welcome Offer (₹2,500)", cashDelta = -2_500L, profitBoost = 11_500L, ratingDelta = 0.25, reputationDelta = 5, logText = "Boosted viral Instagram reel; weekend crowd lined up outside {BIZ}!"),
                EventChoice("Enjoy Free Organic Crowd", profitBoost = 5_500L, ratingDelta = 0.15, logText = "Welcomed new customers from viral local reel.")
            )
        ),
        BusinessEvent(
            id = "dig_02",
            category = "DIGITAL UPGRADE",
            sectorTag = "ALL",
            title = "Smart UPI Soundbox & WhatsApp Loyalty QR",
            description = "Your bank offers an instant UPI soundbox plus automatic WhatsApp digital bills and repeat-buyer points.",
            choices = listOf(
                EventChoice("Install Smart UPI & Loyalty System (₹2,000)", cashDelta = -2_000L, profitBoost = 5_200L, ratingDelta = 0.14, logText = "Upgraded to Smart UPI Soundbox & WhatsApp repeat-buyer rewards."),
                EventChoice("Keep Existing QR Sticker", logText = "Continued using basic QR code.")
            )
        ),
        BusinessEvent(
            id = "dig_03",
            category = "APP FEES",
            sectorTag = "FOOD",
            title = "Delivery Apps Increase Commission by 4%",
            description = "Food delivery apps raised platform fees in {CITY}, cutting into your online order profits.",
            choices = listOf(
                EventChoice("Put Direct WhatsApp Order Cards in Bags (₹1,500)", cashDelta = -1_500L, profitBoost = 5_800L, ratingDelta = 0.10, logText = "Moved 35% of repeat app buyers to zero-commission WhatsApp orders!"),
                EventChoice("Raise Online App Prices by 8%", profitBoost = 2_400L, ratingDelta = -0.08, logText = "Adjusted online delivery prices to protect margin.")
            )
        ),
        BusinessEvent(
            id = "dig_04",
            category = "FRAUD ALERT",
            sectorTag = "ALL",
            title = "Fake Supplier Payment Message on WhatsApp",
            description = "Someone using your supplier's photo asks for an urgent ₹15,000 transfer to a new bank account.",
            choices = listOf(
                EventChoice("Call Supplier First & Block Scammer (+2 Rep)", reputationDelta = 2, logText = "Verified by phone and blocked a fake WhatsApp payment scam!"),
                EventChoice("Send Money Without Calling (-₹15,000)", cashDelta = -15_000L, stressDelta = 10, logText = "Lost ₹15,000 to a fake supplier WhatsApp scam!")
            )
        ),
        BusinessEvent(
            id = "dig_05",
            category = "BULK PRINT",
            sectorTag = "TECH",
            title = "900 Student Smart ID Cards & Lamination Order",
            description = "A private school group in {CITY} needs 900 smart ID cards, lanyards, and booklets printed within 5 days.",
            choices = listOf(
                EventChoice("Accept Order & Buy Bulk PVC Cards (₹8,000)", cashDelta = -8_000L, profitBoost = 24_000L, reputationDelta = 4, logText = "Delivered 900 school ID cards ahead of deadline!"),
                EventChoice("Pass Order to Focus on Walk-Ins", logText = "Declined bulk school ID card order.")
            )
        ),
        BusinessEvent(
            id = "tax_01",
            category = "GST & TAX",
            sectorTag = "ALL",
            title = "GSTR-3B Monthly Filing & Supplier ITC Mismatch (₹4,200)",
            description = "One wholesaler filed GSTR-1 late, putting ₹4,200 of your Input Tax Credit on hold before monthly GSTR-3B filing.",
            choices = listOf(
                EventChoice("Have CA Follow Up & Clear Mismatch (₹1,500)", cashDelta = -1_500L, profitBoost = 5_200L, reputationDelta = 3, cibilDelta = 4, logText = "CA cleared GSTR-2B mismatch and unlocked full ₹4,200 tax credit!"),
                EventChoice("Pay Extra GST This Cycle (-₹4,200)", profitBoost = -4_200L, logText = "Paid ₹4,200 extra GST due to supplier filing delay.")
            )
        ),
        BusinessEvent(
            id = "tax_02",
            category = "INSPECTION",
            sectorTag = "ALL",
            title = "Municipal Trade License & Cleanliness Check",
            description = "Town inspectors are checking shop permits, hygiene, and GST bills across {CITY}.",
            choices = listOf(
                EventChoice("Show Clean Registers & Deep Clean (₹1,500)", cashDelta = -1_500L, ratingDelta = 0.18, reputationDelta = 4, cibilDelta = 3, logText = "Passed municipal inspection cleanly with updated registers!"),
                EventChoice("Take a Chance Without Prep (-₹6,500 Fine)", cashDelta = -6_500L, ratingDelta = -0.18, reputationDelta = -5, cibilDelta = -6, logText = "Fined ₹6,500 during municipal inspection!")
            )
        ),
        BusinessEvent(
            id = "tax_03",
            category = "GOVT SUBSIDY",
            sectorTag = "ALL",
            title = "Karnataka MSME Power Bill Rebate Open",
            description = "District Industries Centre is offering a 3-month electricity rebate for Udyam-registered businesses.",
            choices = listOf(
                EventChoice("Submit Udyam Rebate Form (₹1,000 → +₹6,400)", cashDelta = -1_000L, profitBoost = 6_400L, logText = "Approved for Karnataka MSME electricity bill subsidy!"),
                EventChoice("Skip Form", logText = "Skipped MSME power subsidy application.")
            )
        ),
        BusinessEvent(
            id = "tax_04",
            category = "FOOD SAFETY",
            sectorTag = "FOOD",
            title = "5-Star FSSAI Hygiene & Water Test Certificate",
            description = "Displaying a verified 5-star FSSAI hygiene badge builds huge trust with families and office buyers.",
            choices = listOf(
                EventChoice("Complete Hygiene & Water Lab Audit (₹2,800)", cashDelta = -2_800L, profitBoost = 6_500L, ratingDelta = 0.25, reputationDelta = 5, logText = "Earned 5-star FSSAI hygiene certificate; family orders grew!"),
                EventChoice("Do It Next Quarter", logText = "Postponed optional FSSAI star audit.")
            )
        ),
        BusinessEvent(
            id = "fin_01",
            category = "BANK REWARD",
            sectorTag = "ALL",
            title = "Bank Rewards Your Clean Digital UPI Turnover",
            description = "Impressed by {COMPANY}'s steady UPI collections, your bank offers a ₹12,000 merchant cashback grant.",
            choices = listOf(
                EventChoice("Activate Merchant Growth Pack (+₹12,000 Cash, +6 CIBIL)", cashDelta = 12_000L, reputationDelta = 4, cibilDelta = 6, logText = "Bank credited ₹12,000 merchant loyalty reward and raised CIBIL!"),
                EventChoice("Claim Basic Cashback (+₹3,000 Cash)", cashDelta = 3_000L, logText = "Claimed ₹3,000 UPI cashback.")
            )
        ),
        BusinessEvent(
            id = "fin_02",
            category = "B2B CREDIT",
            sectorTag = "ALL",
            title = "Local College Hostel Wants ₹20,000 Order on Credit",
            description = "A trusted hostel warden wants a ₹20,000 supply order today, payable in 15 days.",
            choices = listOf(
                EventChoice("Supply Order (+₹20,000 Udhaar, +₹4,500 Profit)", cashDelta = -7_500L, udhaarDelta = 20_000L, profitBoost = 4_500L, ratingDelta = 0.12, logText = "Delivered ₹20,000 hostel order on 15-day credit."),
                EventChoice("Cash Payment Only", ratingDelta = -0.04, logText = "Declined credit order to keep cash in bank.")
            )
        ),
        BusinessEvent(
            id = "fin_03",
            category = "UPI OUTAGE",
            sectorTag = "ALL",
            title = "Bank UPI Servers Down During Evening Rush",
            description = "UPI payments across banks are failing for 4 hours during your busiest evening window.",
            choices = listOf(
                EventChoice("Use Offline UPI Lite & Cash Change Box", profitBoost = 1_800L, ratingDelta = 0.10, logText = "Handled bank UPI outage smoothly with cash change & UPI Lite!"),
                EventChoice("Turn Away UPI-Only Buyers", profitBoost = -3_000L, ratingDelta = -0.12, logText = "Lost evening sales during bank UPI downtime.")
            )
        ),
        BusinessEvent(
            id = "hr_01",
            category = "STAFF RETENTION",
            sectorTag = "ALL",
            title = "Rival Shop Tries to Hire Away Your Best Worker",
            description = "A nearby competitor offered your top worker ₹1,500/week extra to leave tomorrow.",
            choices = listOf(
                EventChoice("Match Pay & Give Loyalty Bonus (₹3,000)", cashDelta = -3_000L, ratingDelta = 0.12, stressDelta = -5, logText = "Kept top worker with a loyalty bonus; team spirit stayed high!"),
                EventChoice("Let Them Go & Train New Helper", profitBoost = -2_500L, ratingDelta = -0.14, stressDelta = 7, logText = "Lost experienced worker to rival; service slowed briefly.")
            )
        ),
        BusinessEvent(
            id = "hr_02",
            category = "TEAM TRAINING",
            sectorTag = "ALL",
            title = "Sunday Speed & Customer Service Workshop",
            description = "Training your team on fast billing and order prep cuts wait times during busy hours.",
            choices = listOf(
                EventChoice("Run Sunday Paid Training (₹2,000 → +₹5,500)", cashDelta = -2_000L, profitBoost = 5_500L, ratingDelta = 0.16, stressDelta = -6, logText = "Trained team on fast counter workflow; speed jumped 20%!"),
                EventChoice("Learn During Work Hours", logText = "Skipped Sunday training workshop.")
            )
        ),
        BusinessEvent(
            id = "hr_03",
            category = "FESTIVE BONUS",
            sectorTag = "ALL",
            title = "Ayudha Puja & Diwali Staff Bonus Tradition",
            description = "Festive celebrations are here, and your staff are hoping for sweets and a small festive bonus.",
            choices = listOf(
                EventChoice("Give Festive Bonus & Sweets (₹3,500)", cashDelta = -3_500L, profitBoost = 4_200L, ratingDelta = 0.15, stressDelta = -8, reputationDelta = 4, logText = "Celebrated Ayudha Puja with staff bonus; team gave 110% effort!"),
                EventChoice("Give Sweets Box Only (₹600)", cashDelta = -600L, logText = "Shared festive sweets with the team.")
            )
        ),
        BusinessEvent(
            id = "inf_01",
            category = "POWER & GEAR",
            sectorTag = "ALL",
            title = "Thunderstorm Voltage Surge Hits {BIZ}",
            description = "Coastal lightning tripped your power board. Installing a heavy stabilizer prevents peak-hour breakdown.",
            choices = listOf(
                EventChoice("Install Heavy Stabilizer & Service (₹3,500)", cashDelta = -3_500L, profitBoost = 2_000L, ratingDelta = 0.10, logText = "Installed heavy stabilizer; zero equipment downtime!"),
                EventChoice("Delay Repair Until Later", profitBoost = -4_500L, ratingDelta = -0.18, logText = "Power trip mid-rush caused lost orders!")
            )
        ),
        BusinessEvent(
            id = "inf_02",
            category = "RENT LOCK",
            sectorTag = "ALL",
            title = "Landlord Offers 3-Year Fixed Rent Agreement",
            description = "Commercial rents in {CITY} are climbing. Your landlord offers a 3-year fixed rent lock-in.",
            choices = listOf(
                EventChoice("Sign 3-Year Fixed Rent Deal (₹5,000)", cashDelta = -5_000L, profitBoost = 9_500L, reputationDelta = 3, logText = "Locked in affordable fixed rent for 3 full years!"),
                EventChoice("Stay Month-to-Month", logText = "Kept flexible monthly rent agreement.")
            )
        ),
        BusinessEvent(
            id = "cmp_01",
            category = "RIVAL MOVE",
            sectorTag = "ALL",
            title = "New Discount Rival Opens 200 Meters Away",
            description = "A new competitor opened nearby offering 20% opening discounts to attract your regular customers.",
            choices = listOf(
                EventChoice("Give Regulars VIP Loyalty Card & Free Add-On (₹2,800)", cashDelta = -2_800L, profitBoost = 6_200L, ratingDelta = 0.22, logText = "Kept 92% of regular buyers loyal with VIP perks!"),
                EventChoice("Cut All Prices by 15%", profitBoost = -3_200L, logText = "Matched rival discounts; profit margins narrowed.")
            )
        ),
        BusinessEvent(
            id = "cmp_02",
            category = "BARGAIN DEAL",
            sectorTag = "ALL",
            title = "Closing Shop Offers Near-New Counters at 60% Off",
            description = "A closing store in the next town is selling clean commercial racks, counters, and appliances cheap.",
            choices = listOf(
                EventChoice("Buy Discounted Fixtures (₹7,500 → +₹14,000 Value)", cashDelta = -7_500L, profitBoost = 14_000L, logText = "Bought commercial equipment at 60% discount!"),
                EventChoice("Skip Used Equipment", logText = "Passed on clearance equipment sale.")
            )
        ),
        BusinessEvent(
            id = "b2b_01",
            category = "EXPORT DEAL",
            sectorTag = "AGRI",
            minNetWorth = 250_000L,
            title = "New Mangalore Port Spice Export Order",
            description = "An exporter at Mangaluru port needs 2 tons of graded black pepper and processed cashews.",
            choices = listOf(
                EventChoice("Ship Export Lot (₹45,000 → +₹82,000 Return)", cashDelta = -45_000L, profitBoost = 82_000L, reputationDelta = 9, logText = "Shipped export-grade spice lot to New Mangalore Port!"),
                EventChoice("Sell to Local Mandi Only", profitBoost = 12_000L, logText = "Sold produce to domestic wholesale buyers.")
            )
        ),
        BusinessEvent(
            id = "b2b_02",
            category = "FLEET DEAL",
            sectorTag = "INDUSTRIAL",
            minNetWorth = 1_500_000L,
            title = "NH-66 Factory Corridor Annual Cargo Contract",
            description = "Three industrial plants along NH-66 want a dedicated annual transport & supply partner.",
            choices = listOf(
                EventChoice("Sign Annual Fleet Retainer (₹60,000 → +₹1,15,000)", cashDelta = -60_000L, profitBoost = 115_000L, reputationDelta = 8, logText = "Signed multi-factory NH-66 annual retainer contract!"),
                EventChoice("Take Spot Trips Only", profitBoost = 18_000L, logText = "Continued flexible spot cargo trips.")
            )
        ),
        BusinessEvent(
            id = "fnd_01",
            category = "RECOGNITION",
            sectorTag = "ALL",
            title = "Udupi Chamber of Commerce Young Founder Award",
            description = "Business leaders invited you to speak at the District MSME Meet on growing profitable local ventures.",
            choices = listOf(
                EventChoice("Deliver Keynote & Network (₹2,000 → +10 Rep)", cashDelta = -2_000L, profitBoost = 7_500L, reputationDelta = 10, stressDelta = -4, logText = "Spoke at District MSME Meet; gained valuable B2B contacts!"),
                EventChoice("Send Thank-You Note & Stay at Work", reputationDelta = 3, logText = "Stayed focused on daily shop operations.")
            )
        ),
        BusinessEvent(
            id = "fnd_02",
            category = "COMMUNITY",
            sectorTag = "ALL",
            title = "Sponsor Local Floodlight Tennis-Ball Cricket Cup",
            description = "Your hometown youth club is hosting a night floodlight cricket tournament and wants {COMPANY} as Title Sponsor.",
            choices = listOf(
                EventChoice("Become Title Sponsor With Stalls (₹4,000 → +₹9,800)", cashDelta = -4_000L, profitBoost = 9_800L, ratingDelta = 0.20, reputationDelta = 8, stressDelta = -6, logText = "Sponsored local floodlight cricket cup; {COMPANY} became famous in {CITY}!"),
                EventChoice("Sponsor Winner Trophy Only (₹1,000)", cashDelta = -1_000L, reputationDelta = 3, logText = "Sponsored trophies for the local cricket tournament.")
            )
        )
    )

    fun pickContextualEvent(
        ownedBizIds: List<String>,
        netWorth: Long,
        activeSituations: Set<String>,
        recentTitles: List<String>
    ): Pair<BusinessEvent, String> {
        val allowedTags = mutableSetOf("ALL")
        if (ownedBizIds.any { it == "tiffin_cart" || it == "cloud_kitchen" }) allowedTags.add("FOOD")
        if (ownedBizIds.any { it == "kirana_store" || it == "apparel_showroom" }) allowedTags.add("RETAIL")
        if (ownedBizIds.any { it == "digital_hub" }) allowedTags.add("TECH")
        if (ownedBizIds.any { it == "areca_spice_unit" }) allowedTags.add("AGRI")
        if (ownedBizIds.any { it == "logistics_fleet" || it == "fmcg_factory" }) allowedTags.add("INDUSTRIAL")

        val situationMatches = events.filter { evt ->
            evt.situationTag != "ANY" &&
                evt.situationTag in activeSituations &&
                evt.minNetWorth <= netWorth &&
                (evt.sectorTag in allowedTags) &&
                evt.title !in recentTitles
        }
        if (situationMatches.isNotEmpty() && kotlin.random.Random.nextDouble() < 0.72) {
            val chosen = situationMatches.random()
            val label = when (chosen.situationTag) {
                "LOW_CASH" -> "Triggered by Low Bank Cash"
                "HIGH_CASH_SURPLUS" -> "Triggered by Strong Cash Surplus"
                "PROFIT_STREAK" -> "Triggered by Profit Winning Streak"
                "HIGH_UDHAAR" -> "Triggered by High Pending Udhaar"
                "OVER_CAPACITY" -> "Triggered by Heavy Customer Rush"
                "LOW_RATING" -> "Triggered by Customer Rating Dip"
                "HIGH_STRESS" -> "Triggered by High Founder Stress"
                "HIGH_DEBT" -> "Triggered by Active Bank Debt"
                "HIGH_CIBIL" -> "Triggered by 780+ CIBIL Prime Score"
                "LOW_STOCK_RUNWAY" -> "Triggered by Thin Stock Runway"
                "STRESSED_MARGINS" -> "Triggered by Tight Profit Margin"
                "NO_STAFF" -> "Triggered by Solo Workload"
                "MULTI_BRANCH" -> "Triggered by Multi-Branch Ops"
                "MULTI_CITY" -> "Triggered by Multi-City Network"
                "NO_UPGRADES" -> "Triggered by Manual Shop Setup"
                "IPO_LISTED" -> "Triggered by Dalal Street Listing"
                "FESTIVE_BOOM" -> "Triggered by Festive Rush Season"
                "MONSOON" -> "Triggered by Coastal Monsoon"
                "INFLATION" -> "Triggered by High Inflation"
                else -> "Live Market Situation"
            }
            return chosen to label
        }

        val eligible = events.filter { evt ->
            (evt.situationTag == "ANY" || evt.situationTag in activeSituations) &&
                evt.minNetWorth <= netWorth &&
                (evt.sectorTag in allowedTags)
        }
        val fresh = eligible.filterNot { it.title in recentTitles }
        val pool = fresh.ifEmpty { eligible.ifEmpty { events } }
        val picked = pool.random()
        return picked to "Live Business Situation"
    }
}
