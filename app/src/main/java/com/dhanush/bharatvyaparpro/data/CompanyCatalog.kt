package com.dhanush.bharatvyaparpro.data

import com.dhanush.bharatvyaparpro.model.*

object CompanyCatalog {

    val businesses: List<BusinessTemplate> = listOf(
        BusinessTemplate(
            id = "agency_growth",
            name = "Apex Digital & Growth Agency",
            sector = "Digital Services & Marketing",
            isStarter = true,
            setupCost = 12_000L,
            baseDailyCustomers = 32,
            basePrice = 180,
            baseUnitCost = 62,
            gstRate = 0.18,
            weeklyRent = 1_500L,
            weeklyUtilities = 1_000L,
            weeklyMaintenance = 400L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 75,
            tagline = "High-margin performance marketing, branding, and web growth agency for Indian startups.",
            workingHours = "09:30 AM – 07:30 PM (Client Sprints & Campaign Ops)",
            keyRawMaterials = "Cloud design tools, ad-tech software seats, analytics APIs, and creator networks.",
            unitBreakdownNote = "65% Gross Margin — lean overhead with strong recurring monthly retainers.",
            requiredPermitsNote = "Udyam MSME Registration + Current Account + GSTIN (18% B2B services).",
            realLifeTips = listOf(
                "Lock in 6-month retainer contracts to turn one-off projects into predictable cash flow.",
                "Keep Receivables (A/R) under 15% by billing 50% upfront before campaign launch.",
                "Reinvest early agency profits into higher-scale D2C or FinTech ventures."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Client Acquisition", "Outbound & Founder Network", "Pitch growing Indian brands on ROI-driven digital marketing and UI/UX retainers."),
                BlueprintStep("2. Sprint Delivery", "Design, Ads & Analytics", "Execute campaigns with lean cloud tools and track conversion metrics daily."),
                BlueprintStep("3. Retainer Scaling", "Recurring Monthly Billing", "Upgrade clients from one-off projects to high-margin annual growth retainers."),
                BlueprintStep("4. Cash & Tax", "18% GST & Input Credits", "Collect B2B invoices via NEFT/UPI and claim GST Input Tax Credit on software.")
            )
        ),
        BusinessTemplate(
            id = "d2c_commerce",
            name = "Bharat D2C E-Commerce Brand",
            sector = "Direct-to-Consumer Commerce",
            isStarter = true,
            setupCost = 35_000L,
            baseDailyCustomers = 48,
            basePrice = 240,
            baseUnitCost = 135,
            gstRate = 0.12,
            weeklyRent = 3_200L,
            weeklyUtilities = 1_200L,
            weeklyMaintenance = 600L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 95,
            tagline = "Online-first consumer brand selling lifestyle, wellness, and smart home goods across India.",
            workingHours = "24×7 Automated Storefront + Daily Dispatch Cut-Off at 5:00 PM",
            keyRawMaterials = "Contract-manufactured SKUs, branded rigid boxes, courier labels, and fulfillment storage.",
            unitBreakdownNote = "44% Gross Margin — scales rapidly with performance marketing and repeat buyers.",
            requiredPermitsNote = "Company Registration + GSTIN (Mandatory for Online Marketplaces) + Trademark.",
            realLifeTips = listOf(
                "Prepaid UPI orders convert faster and cut COD return losses.",
                "Scale marketing spend during Festive Peak seasons to multiply order volume.",
                "Unlock multi-city hubs to cut shipping times and boost nationwide demand."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.020,
            blueprint = listOf(
                BlueprintStep("1. Contract Manufacturing", "White-Label Sourcing", "Source high-margin consumer SKUs from verified Indian manufacturers."),
                BlueprintStep("2. Brand & Storefront", "Website + Marketplaces", "Sell direct on your website and major Indian e-commerce platforms."),
                BlueprintStep("3. Pan-India Fulfillment", "Express Courier Dispatch", "Pack and ship daily orders with automated tracking and WhatsApp updates."),
                BlueprintStep("4. Cash & Scale", "Prepaid UPI & Repeat Buyers", "Reinvest cash flow into new product lines and regional warehouses.")
            )
        ),
        BusinessTemplate(
            id = "wealth_advisory",
            name = "Dalal Quant & Wealth Advisory",
            sector = "Financial Services & Trading",
            isStarter = true,
            setupCost = 45_000L,
            baseDailyCustomers = 30,
            basePrice = 310,
            baseUnitCost = 88,
            gstRate = 0.18,
            weeklyRent = 4_000L,
            weeklyUtilities = 1_500L,
            weeklyMaintenance = 800L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 68,
            tagline = "Boutique wealth management, algorithmic research, and corporate treasury advisory desk.",
            workingHours = "09:00 AM – 04:00 PM (Market Hours + Evening Research)",
            keyRawMaterials = "Market data terminals, quant servers, compliance software, and research reports.",
            unitBreakdownNote = "71% Gross Margin — zero inventory spoilage and elite EBITDA margins.",
            requiredPermitsNote = "SEBI RIA / Research Registration + GSTIN + Corporate Compliance.",
            realLifeTips = listOf(
                "Zero inventory spoilage makes this one of the cleanest cash-generating businesses.",
                "High customer ratings attract HNI clients willing to pay premium advisory fees.",
                "Use surplus profits to buy NSE/BSE stocks and commercial real estate."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Market Intelligence", "Live Data & Quant Models", "Track Nifty, RBI policy, and sector trends using automated models."),
                BlueprintStep("2. Client Portfolios", "HNI & Startup Treasuries", "Advise founders and families on equity, debt, and risk management."),
                BlueprintStep("3. Performance Fees", "High-Margin Retainers", "Earn recurring advisory fees with minimal direct operating costs."),
                BlueprintStep("4. Compliance", "SEBI & GST Clean Books", "Maintain top audit readiness to build institutional credibility.")
            )
        ),
        BusinessTemplate(
            id = "logistics_tech",
            name = "SwiftRoute Logistics Tech",
            sector = "Tech-Enabled Supply Chain",
            isStarter = true,
            setupCost = 60_000L,
            baseDailyCustomers = 42,
            basePrice = 290,
            baseUnitCost = 128,
            gstRate = 0.12,
            weeklyRent = 4_500L,
            weeklyUtilities = 2_200L,
            weeklyMaintenance = 1_100L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 15,
            maxDailyCapacity = 88,
            tagline = "Asset-light B2B express delivery and cold-chain routing platform connecting Indian hubs.",
            workingHours = "24×7 Automated Dispatch & Route Optimization",
            keyRawMaterials = "GPS telematics, route-optimization cloud, partner fleet contracts, and hub scanners.",
            unitBreakdownNote = "56% Gross Margin — strong enterprise volume with scalable hub networks.",
            requiredPermitsNote = "GSTIN + E-Way Bill Integration + Commercial Transport Aggregator Permit.",
            realLifeTips = listOf(
                "Corporate clients pay on 15-day credit—keep an eye on Receivables (A/R).",
                "Expanding into Bengaluru, Mumbai, and Delhi multiplies B2B shipping volume.",
                "Watch the RBI Fuel & Power Index in Corp/RE to protect margins."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.018,
            blueprint = listOf(
                BlueprintStep("1. Fleet Aggregation", "Partner Carrier Network", "Onboard commercial vans and trucks without buying heavy vehicles upfront."),
                BlueprintStep("2. Smart Routing", "Live GPS & Load Matching", "Eliminate empty return trips with AI route matching."),
                BlueprintStep("3. Enterprise Contracts", "E-Commerce & Pharma", "Lock in high-volume daily B2B shipping lanes."),
                BlueprintStep("4. Cash & Tax", "12% GST & Fast Settlement", "Invoice enterprises digitally with automated E-Way bills.")
            )
        ),
        BusinessTemplate(
            id = "fintech_payments",
            name = "BharatPay FinTech & Payments",
            sector = "FinTech & Digital Banking",
            isStarter = false,
            setupCost = 280_000L,
            baseDailyCustomers = 24,
            basePrice = 1_950,
            baseUnitCost = 880,
            gstRate = 0.18,
            weeklyRent = 9_500L,
            weeklyUtilities = 4_800L,
            weeklyMaintenance = 2_400L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 52,
            tagline = "Merchant payment gateway, B2B invoice financing, and automated corporate payroll platform.",
            workingHours = "24×7 Cloud Uptime (99.99% SLA)",
            keyRawMaterials = "Cloud banking APIs, NPCI/UPI switches, cybersecurity audits, and merchant hardware.",
            unitBreakdownNote = "55% Gross Margin — massive transaction scale and high IPO valuation multiples.",
            requiredPermitsNote = "RBI Payment Aggregator License + ISO 27001 + GSTIN.",
            realLifeTips = listOf(
                "Hire a CFO early to maximize GST credits and lower corporate borrowing costs.",
                "High compliance scores unlock government digital infrastructure grants.",
                "Strong EBITDA makes FinTech a prime anchor for an NSE/BSE Mainboard IPO."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Core Switch", "UPI & Card Gateway", "Process millions in merchant payments with instant settlement APIs."),
                BlueprintStep("2. B2B Credit", "Invoice Financing", "Offer short-term working capital to verified MSMEs on your network."),
                BlueprintStep("3. Enterprise SaaS", "Payroll & Compliance", "Cross-sell automated payroll and tax software to corporate clients."),
                BlueprintStep("4. Valuation", "IPO & Global Scale", "High recurring revenue drives premium Dalal Street market cap.")
            )
        ),
        BusinessTemplate(
            id = "solar_energy",
            name = "SuryaGrid Solar & Green Energy",
            sector = "Renewable Energy & Infrastructure",
            isStarter = false,
            setupCost = 750_000L,
            baseDailyCustomers = 36,
            basePrice = 1_650,
            baseUnitCost = 860,
            gstRate = 0.12,
            weeklyRent = 20_000L,
            weeklyUtilities = 5_800L,
            weeklyMaintenance = 3_200L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 15,
            maxDailyCapacity = 78,
            tagline = "Utility-scale solar parks, industrial rooftop EPC, and grid-scale battery storage systems.",
            workingHours = "07:00 AM – 07:00 PM (Plant Ops & Grid Dispatch)",
            keyRawMaterials = "Mono-PERC solar modules, inverters, lithium storage packs, and substation switchgear.",
            unitBreakdownNote = "48% Gross Margin — backed by long-term power purchase agreements (PPAs).",
            requiredPermitsNote = "MNRE Approval + State Electricity Grid NOC + Pollution & Fire NOC.",
            realLifeTips = listOf(
                "Green energy projects qualify for lower-cost infrastructure debt and subsidies.",
                "Commercial real estate ownership cuts your industrial lease costs.",
                "Predictable power sales cushion your conglomerate during economic slowdowns."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Land & Grid", "Solar Park Development", "Acquire high-irradiance land and grid connectivity."),
                BlueprintStep("2. EPC Execution", "Industrial Installations", "Deploy rooftop solar and lithium backup for factories and tech parks."),
                BlueprintStep("3. Power Sales", "Long-Term PPAs", "Sell clean electricity to corporate campuses and state grids."),
                BlueprintStep("4. Carbon Credits", "Global ESG Revenue", "Monetize verified carbon credits with international buyers.")
            )
        ),
        BusinessTemplate(
            id = "ev_manufacturing",
            name = "VayuMotors EV & Auto Plant",
            sector = "EV Manufacturing & Mobility",
            isStarter = false,
            setupCost = 2_200_000L,
            baseDailyCustomers = 20,
            basePrice = 5_800,
            baseUnitCost = 2_950,
            gstRate = 0.12,
            weeklyRent = 22_000L,
            weeklyUtilities = 24_000L,
            weeklyMaintenance = 11_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 25,
            maxDailyCapacity = 44,
            tagline = "Automated electric two-wheeler, cargo EV van, and highway fast-charging manufacturing plant.",
            workingHours = "24×7 Automated Robotic Assembly Lines",
            keyRawMaterials = "Lithium-ion battery cells, BLDC motors, aluminum chassis, and smart BMS chips.",
            unitBreakdownNote = "49% Gross Margin — high ticket size with huge national & export demand.",
            requiredPermitsNote = "ARAI Vehicle Homologation + Factory License + ISO 9001 + GSTIN.",
            realLifeTips = listOf(
                "Hire a COO to boost plant capacity by +25% and slow equipment wear.",
                "Expand into Dubai, Singapore, and Europe hubs to export EV fleets globally.",
                "Use IPO capital instead of expensive debt to fund mega-factory expansion."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Battery & R&D", "Powertrain Engineering", "Design high-range battery packs built for Indian roads and climate."),
                BlueprintStep("2. Giga-Assembly", "Robotic Production", "Manufacture electric scooters and commercial EV vans at scale."),
                BlueprintStep("3. Charging Grid", "Nationwide Fast Chargers", "Build recurring revenue from highway and city fast-charging stations."),
                BlueprintStep("4. Global Export", "International Markets", "Ship Indian-engineered EVs across Asia, Middle East, and Europe.")
            )
        ),
        BusinessTemplate(
            id = "cloud_ai_datacenter",
            name = "BharatCloud AI & Data Centers",
            sector = "Global Cloud, AI & Sovereign Tech",
            isStarter = false,
            setupCost = 8_500_000L,
            baseDailyCustomers = 48,
            basePrice = 13_500,
            baseUnitCost = 6_200,
            gstRate = 0.18,
            weeklyRent = 55_000L,
            weeklyUtilities = 45_000L,
            weeklyMaintenance = 22_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 115,
            tagline = "Hyperscale AI GPU clusters, sovereign cloud data centers, and global enterprise infrastructure.",
            workingHours = "24×7 Tier-4 Hyperscale Operations",
            keyRawMaterials = "AI GPU server racks, liquid cooling systems, fiber-optic subsea links, and green power.",
            unitBreakdownNote = "54% Gross Margin — the ultimate trillion-dollar engine to reach World No. 1.",
            requiredPermitsNote = "Tier-4 Data Center Certification + CERT-In Compliance + ISO 27001 + GSTIN.",
            realLifeTips = listOf(
                "Pair with Global Subsidiaries in Dubai, Singapore, London, and New York to dominate World #1.",
                "Install Commercial Solar upgrades to slash massive data-center power bills by 25%.",
                "Use your Group CEO executive to automate operations while you execute global M&A."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.005,
            blueprint = listOf(
                BlueprintStep("1. Hyperscale Build", "Tier-4 GPU Campuses", "Deploy liquid-cooled AI compute clusters in Mumbai, Bengaluru, and Hyderabad."),
                BlueprintStep("2. Enterprise Cloud", "Mission-Critical Hosting", "Host banks, telecoms, and global SaaS platforms on sovereign infrastructure."),
                BlueprintStep("3. AI Compute", "Global Inference Cloud", "Rent high-margin GPU capacity to AI labs worldwide."),
                BlueprintStep("4. World No. 1", "Global Tech Titan", "Generate massive daily cash flow to surpass every global conglomerate.")
            )
        )
    )

    val businessProductSkus: Map<String, List<ProductSku>> = mapOf(
        "agency_growth" to listOf(
            ProductSku("sku_ag_ads", "Performance Ad Campaigns", 1_800, 620, 0.45, 180),
            ProductSku("sku_ag_design", "Brand & UI Design Retainer", 2_400, 800, 0.35, 150),
            ProductSku("sku_ag_seo", "SEO & Growth Analytics", 1_500, 480, 0.20, 140)
        ),
        "d2c_commerce" to listOf(
            ProductSku("sku_d2c_well", "Premium Wellness D2C Kit", 850, 420, 0.40, 160),
            ProductSku("sku_d2c_home", "Smart Home Accessories", 1_250, 680, 0.35, 140),
            ProductSku("sku_d2c_box", "Subscription Lifestyle Box", 650, 310, 0.25, 200)
        ),
        "wealth_advisory" to listOf(
            ProductSku("sku_wa_algo", "Algo Trading & Quant Signals", 2_200, 450, 0.45, 220),
            ProductSku("sku_wa_hni", "HNI Portfolio Advisory", 3_500, 900, 0.35, 150),
            ProductSku("sku_wa_corp", "Corporate Treasury Desk", 4_800, 1_400, 0.20, 90)
        ),
        "logistics_tech" to listOf(
            ProductSku("sku_lt_exp", "Same-Day B2B Express Fleet", 1_450, 680, 0.45, 160),
            ProductSku("sku_lt_cold", "Cold-Chain Pharma Delivery", 2_100, 980, 0.30, 120),
            ProductSku("sku_lt_hub", "E-Commerce Last-Mile Hub", 950, 440, 0.25, 180)
        ),
        "fintech_payments" to listOf(
            ProductSku("sku_fp_upi", "Merchant UPI & Soundbox API", 2_800, 950, 0.45, 140),
            ProductSku("sku_fp_inv", "Instant B2B Invoice Credit", 3_600, 1_450, 0.35, 110),
            ProductSku("sku_fp_pay", "Enterprise Payroll Gateway", 4_200, 1_600, 0.20, 90)
        ),
        "solar_energy" to listOf(
            ProductSku("sku_se_roof", "Industrial Rooftop Solar MW", 6_500, 3_400, 0.40, 120),
            ProductSku("sku_se_batt", "Grid-Scale Lithium Storage", 8_200, 4_500, 0.35, 100),
            ProductSku("sku_se_esg", "Green Carbon Credit Lots", 4_800, 1_900, 0.25, 140)
        ),
        "ev_manufacturing" to listOf(
            ProductSku("sku_ev_2w", "Electric 2-Wheeler Fleet Lot", 14_500, 8_200, 0.45, 80),
            ProductSku("sku_ev_van", "Commercial EV Cargo Van", 19_000, 11_400, 0.35, 65),
            ProductSku("sku_ev_chg", "Fast-Charging Station Kit", 12_000, 6_500, 0.20, 75)
        ),
        "cloud_ai_datacenter" to listOf(
            ProductSku("sku_ai_gpu", "GPU AI Inference Clusters", 28_000, 12_500, 0.45, 160),
            ProductSku("sku_ai_rack", "Enterprise Cloud Hosting Rack", 22_000, 9_800, 0.35, 150),
            ProductSku("sku_ai_vault", "Sovereign Data Security Vault", 34_000, 15_000, 0.20, 120)
        )
    )

    val supplierPartners: List<SupplierPartner> = listOf(
        SupplierPartner(
            id = "sup_budget",
            name = "Budget Local Vendor",
            reliabilityPct = 82,
            costMultiplier = 0.92,
            description = "8% lower unit costs, but occasional delays & quality complaints (-2 loyalty/wk)."
        ),
        SupplierPartner(
            id = "sup_std",
            name = "Standard National Distributor",
            reliabilityPct = 94,
            costMultiplier = 1.00,
            description = "Balanced pricing and reliable pan-India corporate fulfillment."
        ),
        SupplierPartner(
            id = "sup_prime",
            name = "ISO Prime Global Partner",
            reliabilityPct = 99,
            costMultiplier = 1.06,
            description = "+6% cost, but 99% SLA eliminates delays and lifts client loyalty & ratings."
        )
    )

    val contracts: List<SupplyContractTemplate> = listOf(
        SupplyContractTemplate(
            id = "cnt_agency_startup",
            clientName = "Bengaluru SaaS Accelerator",
            title = "Annual Growth & Performance Retainer",
            requiredBizId = "agency_growth",
            minRating = 4.10,
            minCompliance = 25,
            durationDays = 14,
            dailyPayout = 1_250L,
            upfrontDeposit = 2_500L,
            completionBonus = 6_000L,
            reputationReward = 4
        ),
        SupplyContractTemplate(
            id = "cnt_d2c_retail",
            clientName = "Metro Corporate Gifting Portal",
            title = "Enterprise Wellness Box Supply",
            requiredBizId = "d2c_commerce",
            minRating = 4.10,
            minCompliance = 35,
            durationDays = 14,
            dailyPayout = 1_950L,
            upfrontDeposit = 5_000L,
            completionBonus = 10_000L,
            reputationReward = 5
        ),
        SupplyContractTemplate(
            id = "cnt_wealth_family",
            clientName = "Deccan Family Office Group",
            title = "Quarterly Quant & Treasury Advisory",
            requiredBizId = "wealth_advisory",
            minRating = 4.15,
            minCompliance = 35,
            durationDays = 14,
            dailyPayout = 2_600L,
            upfrontDeposit = 6_000L,
            completionBonus = 13_000L,
            reputationReward = 6
        ),
        SupplyContractTemplate(
            id = "cnt_logistics_pharma",
            clientName = "South India Pharma Network",
            title = "Dedicated Cold-Chain Express Corridor",
            requiredBizId = "logistics_tech",
            minRating = 4.20,
            minCompliance = 40,
            durationDays = 21,
            dailyPayout = 3_400L,
            upfrontDeposit = 9_000L,
            completionBonus = 19_500L,
            reputationReward = 7
        ),
        SupplyContractTemplate(
            id = "cnt_fintech_bank",
            clientName = "National Cooperative Bank Union",
            title = "Enterprise UPI & Payroll Gateway SLA",
            requiredBizId = "fintech_payments",
            minRating = 4.20,
            minCompliance = 50,
            durationDays = 21,
            dailyPayout = 9_000L,
            upfrontDeposit = 35_000L,
            completionBonus = 60_000L,
            reputationReward = 9
        ),
        SupplyContractTemplate(
            id = "cnt_solar_itpark",
            clientName = "Electronic City Tech Parks",
            title = "25 MW Clean Solar PPA Contract",
            requiredBizId = "solar_energy",
            minRating = 4.25,
            minCompliance = 55,
            durationDays = 30,
            dailyPayout = 15_500L,
            upfrontDeposit = 75_000L,
            completionBonus = 130_000L,
            reputationReward = 10
        ),
        SupplyContractTemplate(
            id = "cnt_ev_fleet",
            clientName = "Pan-India Quick-Commerce Fleet",
            title = "2,500 Electric Delivery Fleet Order",
            requiredBizId = "ev_manufacturing",
            minRating = 4.25,
            minCompliance = 65,
            durationDays = 30,
            dailyPayout = 29_500L,
            upfrontDeposit = 180_000L,
            completionBonus = 275_000L,
            reputationReward = 12
        ),
        SupplyContractTemplate(
            id = "cnt_cloud_sovereign",
            clientName = "Bharat Digital Public Cloud Tender",
            title = "Sovereign AI GPU Cluster Hosting",
            requiredBizId = "cloud_ai_datacenter",
            minRating = 4.30,
            minCompliance = 75,
            durationDays = 30,
            dailyPayout = 68_000L,
            upfrontDeposit = 450_000L,
            completionBonus = 680_000L,
            reputationReward = 15
        )
    )

    val franchiseDeals: List<FranchisePartnerDeal> = listOf(
        FranchisePartnerDeal(
            id = "fr_agency_partner",
            partnerCity = "Pune & Ahmedabad",
            title = "Apex Digital Licensed Partner Office",
            requiredBizId = "agency_growth",
            upfrontFee = 28_000L,
            dailyRoyalty = 700L,
            minReputation = 52
        ),
        FranchisePartnerDeal(
            id = "fr_d2c_kiosk",
            partnerCity = "Kochi & Hyderabad",
            title = "Bharat D2C Flagship Experience Hub",
            requiredBizId = "d2c_commerce",
            upfrontFee = 65_000L,
            dailyRoyalty = 1_450L,
            minReputation = 58
        ),
        FranchisePartnerDeal(
            id = "fr_logistics_hub",
            partnerCity = "Chennai & Kolkata",
            title = "SwiftRoute Regional Franchise Depot",
            requiredBizId = "logistics_tech",
            upfrontFee = 140_000L,
            dailyRoyalty = 2_900L,
            minReputation = 65
        )
    )

    val businessUpgrades: List<BusinessUpgrade> = listOf(
        BusinessUpgrade(
            id = "upg_pos_billing",
            title = "Automated ERP & Cloud Billing Suite",
            cost = 12_000L,
            benefitBadge = "+12% Capacity & Speed",
            description = "Automates invoicing, order routing, and client onboarding (+12% capacity)."
        ),
        BusinessUpgrade(
            id = "upg_whatsapp_crm",
            title = "Enterprise CRM & Client Retention AI",
            cost = 24_000L,
            benefitBadge = "+14% Repeat Clients",
            description = "Automates client follow-ups, renewals, and loyalty rewards (+14% demand)."
        ),
        BusinessUpgrade(
            id = "upg_solar_grid",
            title = "Commercial Solar & Captive Green Power",
            cost = 55_000L,
            benefitBadge = "-25% Power & Utility Bills",
            description = "Slashes electricity and server cooling costs by 25% across every company you own."
        ),
        BusinessUpgrade(
            id = "upg_cold_chain",
            title = "Automated Quality Assurance & Smart Logistics",
            cost = 95_000L,
            benefitBadge = "-45% Defect & Spoilage Loss",
            description = "Cuts operational defects, returns, and fulfillment losses by 45%."
        ),
        BusinessUpgrade(
            id = "upg_ai_autopilot",
            title = "AI Treasury & GST Compliance Auto-Pilot",
            cost = 220_000L,
            benefitBadge = "+15% GST Credit • -4 Stress",
            description = "Optimizes working capital, captures 15% extra GST ITC, and lowers executive stress."
        )
    )

    val patentCatalog: List<PatentTemplate> = listOf(
        PatentTemplate(
            id = "pat_ai_ad_engine",
            name = "Neural Ad-Targeting & Conversion Engine",
            sectorTag = "Digital & D2C",
            researchCost = 95_000L,
            assetValuation = 140_000L,
            costReductionPct = 4,
            demandBoostPct = 6,
            moatStrength = 10,
            description = "Proprietary attribution model slashing client acquisition costs and lifting digital demand."
        ),
        PatentTemplate(
            id = "pat_upi_switch",
            name = "Zero-Latency Sovereign UPI Switch IP",
            sectorTag = "FinTech & Advisory",
            researchCost = 320_000L,
            assetValuation = 480_000L,
            costReductionPct = 5,
            demandBoostPct = 7,
            moatStrength = 16,
            description = "High-throughput payment settlement architecture creating a strong FinTech competitive moat."
        ),
        PatentTemplate(
            id = "pat_perovskite_solar",
            name = "High-Yield Perovskite Solar Cell Patent",
            sectorTag = "Clean Energy",
            researchCost = 900_000L,
            assetValuation = 1_350_000L,
            costReductionPct = 6,
            demandBoostPct = 8,
            moatStrength = 22,
            description = "Next-gen solar module efficiency cutting energy costs and winning utility-scale PPAs."
        ),
        PatentTemplate(
            id = "pat_solid_state_ev",
            name = "Tropical Solid-State EV Battery Patent",
            sectorTag = "EV & Mobility",
            researchCost = 2_400_000L,
            assetValuation = 3_600_000L,
            costReductionPct = 7,
            demandBoostPct = 10,
            moatStrength = 28,
            description = "Fast-charging heat-resistant EV battery IP slowing rival expansion and boosting exports."
        ),
        PatentTemplate(
            id = "pat_liquid_gpu",
            name = "Immersion Liquid-Cooled AI Cluster IP",
            sectorTag = "Cloud & AI",
            researchCost = 6_500_000L,
            assetValuation = 9_500_000L,
            costReductionPct = 9,
            demandBoostPct = 12,
            moatStrength = 35,
            description = "Hyperscale sovereign cloud cooling patent powering World No. 1 data-center margins."
        )
    )
}
