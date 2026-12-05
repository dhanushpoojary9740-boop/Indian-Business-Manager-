package com.dhanush.bharatvyaparpro.data

import com.dhanush.bharatvyaparpro.model.*

object GameCatalog {

    val stages: List<Pair<Long, String>> = listOf(
        0L to "Stage 1: Street & Hometown Hustler",
        200_000L to "Stage 2: Established Town Merchant",
        1_500_000L to "Stage 3: District Multi-Branch Owner",
        10_000_000L to "Stage 4: State Industrialist & Brand",
        50_000_000L to "Stage 5: National Conglomerate & IPO Tycoon"
    )

    val economies: List<EconomySeason> = listOf(
        EconomySeason("Steady Growth", 1.00, 1.00, 0.04, "Normal local demand and stable wholesale prices."),
        EconomySeason("Festive Season Boom", 1.28, 1.05, 0.03, "Dasara & Diwali rush! Footfall and orders surge across Karnataka."),
        EconomySeason("Inflation Squeeze", 0.94, 1.18, 0.07, "Fuel and raw material prices are up; protect your gross margins."),
        EconomySeason("Monsoon Slowdown", 0.85, 1.02, 0.06, "Heavy coastal rains reduce walk-ins; online & B2B hold better."),
        EconomySeason("MSME Credit Expansion", 1.14, 0.98, 0.04, "Strong consumer spending and cheaper working capital.")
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
            tagline = "High-turnover morning idli-vada, buns, and filter coffee stall near the bus stand.",
            blueprint = listOf(
                BlueprintStep("1. Procurement (5 AM)", "Mandi & Dairy Sourcing", "Buy fresh rice, urad dal, coconut, milk, and Chikmagalur coffee powder daily at wholesale rates."),
                BlueprintStep("2. Kitchen Prep", "Batter & Chutney Batching", "Steam idlis, fry vadas, and brew decoction. Leftover batter beyond 24 hrs creates spoilage loss."),
                BlueprintStep("3. Counter Sales", "Morning & Evening Rush", "Serve office commuters, college students, and travelers with fast 3-minute token service."),
                BlueprintStep("4. Cash & GST Cycle", "Instant UPI & Cash", "Near-100% instant UPI/cash collection. 5% restaurant GST applies on turnover.")
            )
        ),
        BusinessTemplate(
            id = "kirana_store",
            name = "Coastal Kirana & Provision Store",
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
            tagline = "Neighborhood grocery store selling rice, cooking oils, snacks, soaps, and household staples.",
            blueprint = listOf(
                BlueprintStep("1. Procurement", "FMCG Distributors & APMC", "Source grains, oils, and branded FMCG packs from district distributors on 7-day credit."),
                BlueprintStep("2. Shelf Rotation", "FIFO Stock Management", "Weigh loose staples, label MRP discounts, and clear near-expiry stock before wastage."),
                BlueprintStep("3. Retail & Khata", "Walk-In & Monthly Udhaar", "Serve daily walk-ins plus regular neighborhood families buying groceries on monthly Khata."),
                BlueprintStep("4. Cash & GST Cycle", "High Volume Turnover", "20–24% gross margins offset by repeat weekly orders and GST Input Tax Credit.")
            )
        ),
        BusinessTemplate(
            id = "digital_hub",
            name = "Digital Seva, Xerox & Mobile Hub",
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
            tagline = "Printing, online applications, lamination, mobile chargers, tempered glass, and quick repairs.",
            blueprint = listOf(
                BlueprintStep("1. Procurement", "Paper, Toner & Spares", "Order A4 paper bundles, ink, and high-margin mobile accessories from Mangaluru/Bengaluru wholesalers."),
                BlueprintStep("2. Service Execution", "Fast Counter Processing", "Handle student forms, printouts, screen guards, and quick phone accessories."),
                BlueprintStep("3. Counter Sales", "High Gross Margin Mix", "Services earn 65%+ margin while mobile accessories boost average ticket value."),
                BlueprintStep("4. Cash & GST Cycle", "18% GST & Instant UPI", "Collect 18% GST on accessories/services and claim ITC on printer & wholesale bills.")
            )
        ),
        BusinessTemplate(
            id = "cloud_kitchen",
            name = "Quick-Bite Cloud Kitchen & Delivery",
            sector = "Food Tech & Online Delivery",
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
            tagline = "Delivery-first biryani, coastal snacks, and combo meals on Swiggy, Zomato & direct WhatsApp.",
            blueprint = listOf(
                BlueprintStep("1. Procurement", "Fresh Meat, Spices & Boxes", "Source fresh poultry, seafood, spices, and spill-proof delivery containers every morning."),
                BlueprintStep("2. Kitchen Dispatch", "15-Minute Prep SLA", "Cook orders on app ping and pack with branded stickers to maintain 4.5+ star ratings."),
                BlueprintStep("3. Online Channels", "Aggregators + WhatsApp", "Acquire buyers via food apps, then convert repeat buyers to direct WhatsApp orders."),
                BlueprintStep("4. Cash & GST Cycle", "Weekly App Payouts", "Aggregator payouts settle weekly after platform fees and 5% restaurant GST.")
            )
        ),
        BusinessTemplate(
            id = "areca_spice_unit",
            name = "Areca Nut & Spice Processing Unit",
            sector = "Agri-Processing & B2B Trade",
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
            tagline = "Grade, dry, pack, and supply coastal Karnataka areca nut, black pepper, and cashews to traders.",
            blueprint = listOf(
                BlueprintStep("1. Farm Gate Buying", "Malnad & Coastal Growers", "Procure raw supari, pepper, and cashews directly from local growers and societies."),
                BlueprintStep("2. Grading & Drying", "Moisture Control & Sorting", "Sort by size/grade, sun/machine dry to export standards, and pack in 25kg bags."),
                BlueprintStep("3. Wholesale B2B", "Mandi & Interstate Buyers", "Sell bulk lots to wholesale merchants in Mangaluru, Hubballi, Mumbai & North India."),
                BlueprintStep("4. Cash & GST Cycle", "15–30 Day Trade Credit", "Large invoice sizes with 30% B2B credit; working capital discipline is crucial.")
            )
        ),
        BusinessTemplate(
            id = "apparel_showroom",
            name = "Multi-Brand Apparel & Footwear Showroom",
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
            tagline = "Air-conditioned main-road fashion showroom stocking ethnic wear, casuals, and footwear.",
            blueprint = listOf(
                BlueprintStep("1. Sourcing", "Tiruppur, Surat & Mumbai", "Purchase seasonal garment lots and footwear directly from textile hubs for 43%+ margins."),
                BlueprintStep("2. Merchandising", "Showroom Display & POS", "Barcode inventory, run festive combo offers, and train staff to upsell accessories."),
                BlueprintStep("3. Retail Footfall", "Weekend & Wedding Buyers", "High weekend traffic and wedding-season bulk family shopping drive strong revenue."),
                BlueprintStep("4. Cash & GST Cycle", "Card/UPI + 12% GST ITC", "Instant card/UPI payments; claim full GST Input Tax Credit on textile and rent bills.")
            )
        ),
        BusinessTemplate(
            id = "logistics_fleet",
            name = "Intercity Logistics & Mini-Truck Fleet",
            sector = "B2B Transport & Supply Chain",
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
            tagline = "Commercial pickup trucks & containers moving cargo along NH-66 between Udupi, Mangaluru, Goa & Bengaluru.",
            blueprint = listOf(
                BlueprintStep("1. Fleet & Fuel Prep", "Diesel, FASTag & Routes", "Schedule preventive servicing, diesel cards, and return-load matching to prevent empty runs."),
                BlueprintStep("2. GPS Dispatch", "On-Time Cargo Transit", "Assign drivers to industrial, FMCG, and port cargo routes with live delivery proof."),
                BlueprintStep("3. B2B Contracts", "Recurring Corporate Clients", "Lock in monthly retainer contracts with factories, distributors, and warehouses."),
                BlueprintStep("4. Cash & GST Cycle", "30-Day Corporate Billing", "High-ticket trips with 35% corporate invoice credit; diesel efficiency drives profit.")
            )
        ),
        BusinessTemplate(
            id = "fmcg_factory",
            name = "Bharat Consumer Foods & FMCG Factory",
            sector = "Large-Scale Manufacturing & IPO",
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
            tagline = "Automated packaged snacks, spices, and ready-to-cook food plant supplying super-stockists across India.",
            blueprint = listOf(
                BlueprintStep("1. Bulk Contracts", "Forward Commodity Buying", "Lock in multi-ton grain, oil, and packaging film contracts to stabilize unit costs."),
                BlueprintStep("2. Automated Line", "2-Shift Packaging Plant", "Run high-speed roasting, blending, nitrogen-flushed pouch packing, and FSSAI lab QA."),
                BlueprintStep("3. Super-Stockists", "National Distribution", "Dispatch full truckloads to super-stockists, supermarkets, and export buyers."),
                BlueprintStep("4. Cash & GST Cycle", "IPO-Scale Cash Generation", "High weekly cash flow, full GST ITC offset, and Dalal Street institutional valuation.")
            )
        )
    )

    val staffRoles: List<StaffRole> = listOf(
        StaffRole("helper", "Shop / Kitchen Helper", 2_500L, 18, 4, "Handles cleaning, packing, loading, and faster customer turnaround (+18 daily capacity)."),
        StaffRole("operator", "Skilled Cook / Technician / Driver", 4_500L, 28, 6, "Improves service speed and quality consistency (+28 daily capacity)."),
        StaffRole("accountant", "Accountant & GST Compliance Clerk", 5_500L, 8, 8, "Saves 15% on GST leaks and speeds up pending Udhaar recovery."),
        StaffRole("sales_exec", "B2B Sales & Marketing Executive", 6_000L, 20, 5, "Brings +12% extra customer demand every week via local & B2B outreach."),
        StaffRole("manager", "Branch Operations Manager", 9_500L, 40, 14, "Runs day-to-day operations independently (+40 daily capacity, major stress relief).")
    )

    val licenses: List<BusinessLicense> = listOf(
        BusinessLicense("udyam", "Udyam MSME Registration", 1_500L, 10, "Govt of India MSME certificate. Unlocks lower bank loan rates and subsidies."),
        BusinessLicense("shop_act", "Karnataka Shops & Commercial Establishment License", 3_000L, 12, "Mandatory municipal shop compliance; prevents local inspection fines."),
        BusinessLicense("fssai", "FSSAI Food Safety License", 4_500L, 15, "Required for food & agri ventures; boosts customer trust and Swiggy/Zomato onboarding."),
        BusinessLicense("gst_reg", "Regular GSTIN & E-Way Bill Setup", 5_000L, 18, "Enables B2B corporate billing and full Input Tax Credit (ITC) savings."),
        BusinessLicense("iso_noc", "Fire Safety, Pollution NOC & ISO 9001", 25_000L, 25, "Required for factories, showrooms, and fleet contracts; boosts valuation.")
    )

    val initialRivals: List<RivalCompany> = listOf(
        RivalCompany("Ramesh Pai (Pai Traders, Udupi)", "Conservative & Cash-Rich", 450_000L, 1.028),
        RivalCompany("Divya Hegde (Coastal Fresh Foods)", "Quality & Brand Focused", 1_200_000L, 1.036),
        RivalCompany("Suresh Shetty (Shetty Logistics & Infra)", "Aggressive Debt Expansion", 3_800_000L, 1.044),
        RivalCompany("Vikram Kamath (Kaveri Retail Group)", "Multi-City Chain Builder", 12_500_000L, 1.048),
        RivalCompany("Ananya Rao (Deccan Consumer Brands)", "FMCG & Export Specialist", 42_000_000L, 1.052)
    )

    val contracts: List<SupplyContractTemplate> = listOf(
        SupplyContractTemplate(
            id = "cnt_tiffin_campus",
            clientName = "Manipal Student Hostel Mess",
            title = "Morning Idli & Filter Coffee Retainer",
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
            clientName = "Udupi Working Women's Hostel Chain",
            title = "Weekly Grains, Oil & Staples Supply",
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
            clientName = "District School & College Consortium",
            title = "Exam Hall Tickets, Lamination & ID Tender",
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
            clientName = "Mangaluru IT Park Tech Offices",
            title = "Corporate Lunch Box Subscription SLA",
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
            clientName = "New Mangalore Port Commodity House",
            title = "Export-Grade Black Pepper & Supari Lot",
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
            clientName = "Coastal Hospital & Hotel Group",
            title = "Annual Staff Uniform & Ethnic Wear Contract",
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
            clientName = "NH-66 E-Commerce Fulfillment Hub",
            title = "Dedicated Night Linehaul Truck Retainer",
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
            clientName = "Southern Modern Retail Supermarket Chain",
            title = "Private-Label Snacks & Spices National Supply",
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
        TreasuryStockTemplate("NIFTYBEES", "Nippon India Nifty 50 ETF", "Index ETF", 268.0, 0.018, 0.0004),
        TreasuryStockTemplate("HDFCBANK", "HDFC Bank Ltd.", "Banking & Finance", 1_740.0, 0.024, 0.0005),
        TreasuryStockTemplate("BEL", "Bharat Electronics Ltd.", "Defence & PSU", 315.0, 0.032, 0.0004),
        TreasuryStockTemplate("TATASTEEL", "Tata Steel Ltd.", "Metals & Infra", 156.0, 0.036, 0.0006),
        TreasuryStockTemplate("NTPC", "NTPC Power & Green Energy", "Energy & Utilities", 385.0, 0.026, 0.0007),
        TreasuryStockTemplate("GOLDETF", "Sovereign Gold BeES ETF", "Bullion Hedge", 64.0, 0.014, 0.0002)
    )

    val achievements: List<VyaparAchievement> = listOf(
        VyaparAchievement("ach_first_lakh", "Lakhpati Entrepreneur", "Accumulate ₹1,00,000 in liquid bank cash.", 15_000L, 4),
        VyaparAchievement("ach_contract_pro", "Trusted B2B Vendor", "Sign your first corporate or institutional supply contract.", 10_000L, 5),
        VyaparAchievement("ach_multi_venture", "Multi-Venture Group", "Own and operate 2 or more businesses simultaneously.", 25_000L, 6),
        VyaparAchievement("ach_govt_compliant", "100% Sarkari Compliant", "Obtain all 5 Indian government licenses & NOCs.", 35_000L, 8),
        VyaparAchievement("ach_town_merchant", "Established Town Merchant", "Reach ₹2.00 Lakh total company Net Worth.", 20_000L, 5),
        VyaparAchievement("ach_district_owner", "District Multi-Branch Owner", "Reach ₹15.00 Lakh total company Net Worth.", 75_000L, 8),
        VyaparAchievement("ach_rival_buyout", "M&A Deal Maker", "Acquire your first regional competitor company.", 100_000L, 10),
        VyaparAchievement("ach_dalal_ipo", "Dalal Street Listed Promoter", "Take your enterprise public via SME or Mainboard IPO.", 250_000L, 15),
        VyaparAchievement("ach_state_industrialist", "State Industrialist", "Reach ₹1.00 Crore total company Net Worth.", 400_000L, 12),
        VyaparAchievement("ach_ipo_tycoon", "National Conglomerate Tycoon", "Reach ₹5.00 Crore total company Net Worth.", 1_500_000L, 20)
    )

    val events: List<BusinessEvent> = listOf(
        BusinessEvent(
            id = "sc_01",
            category = "SUPPLY CHAIN",
            sectorTag = "ALL",
            title = "Mangaluru Distributor Offers Bulk Cash Rebate",
            description = "Your primary raw material distributor in Mangaluru offers an immediate 14% rebate if you settle this cycle's stock in upfront cash.",
            choices = listOf(
                EventChoice("Pay Upfront (Invest ₹4,000, Net Gain +₹6,500)", cashDelta = -4_000L, profitBoost = 6_500L, ratingDelta = 0.08, logText = "Locked in 14% bulk distributor rebate with upfront cash."),
                EventChoice("Stick to Standard Weekly Billing", logText = "Maintained normal weekly supplier payment cycle.")
            )
        ),
        BusinessEvent(
            id = "sc_02",
            category = "SUPPLY CHAIN",
            sectorTag = "ALL",
            title = "Agumbe / Shiradi Ghat Landslide Delays Cargo",
            description = "Heavy Western Ghats rains have blocked transport trucks for 48 hours. Local wholesale prices just jumped.",
            choices = listOf(
                EventChoice("Source Emergency Local Stock (₹3,200)", cashDelta = -3_200L, ratingDelta = 0.12, stressDelta = 4, logText = "Secured local backup inventory during Ghat road blockade; zero stockouts!"),
                EventChoice("Ration Inventory & Close Early", profitBoost = -2_800L, ratingDelta = -0.15, logText = "Ran out of key items early due to Ghat transport delay.")
            )
        ),
        BusinessEvent(
            id = "sc_03",
            category = "SUPPLY CHAIN",
            sectorTag = "FOOD",
            title = "Tomato, Onion & Coconut Mandi Price Spike",
            description = "APMC wholesale mandi rates for vegetables and coconuts surged 45% overnight due to unseasonal rain.",
            choices = listOf(
                EventChoice("Absorb Cost to Protect Loyal Customers", profitBoost = -2_400L, ratingDelta = 0.18, logText = "Kept menu prices unchanged during mandi spike; customer loyalty surged!"),
                EventChoice("Add Temporary ₹5 Surcharge", profitBoost = 1_200L, ratingDelta = -0.12, logText = "Added temporary surcharge to offset mandi vegetable price surge.")
            )
        ),
        BusinessEvent(
            id = "sc_04",
            category = "SUPPLY CHAIN",
            sectorTag = "ALL",
            title = "Packaging & Eco-Friendly Paper Bag Upgrade",
            description = "A Bengaluru packaging startup offers custom-printed biodegradable bags and boxes with your brand logo.",
            choices = listOf(
                EventChoice("Order Custom Branded Packaging (₹3,500)", cashDelta = -3_500L, profitBoost = 4_800L, ratingDelta = 0.20, reputationDelta = 4, logText = "Upgraded to custom-branded eco packaging; repeat brand recall jumped!"),
                EventChoice("Continue Plain Generic Packaging", logText = "Stuck with standard plain packaging to save upfront cash.")
            )
        ),
        BusinessEvent(
            id = "sc_05",
            category = "SUPPLY CHAIN",
            sectorTag = "AGRI",
            minNetWorth = 150_000L,
            title = "Direct Farm-Gate Cooperative Tie-Up",
            description = "A Malnad growers' cooperative offers to supply graded A-grade produce directly without middleman commission.",
            choices = listOf(
                EventChoice("Sign Seasonal Advance Contract (₹25,000)", cashDelta = -25_000L, profitBoost = 38_000L, reputationDelta = 5, logText = "Partnered directly with growers' cooperative; boosted margins significantly!"),
                EventChoice("Buy Spot Lots at APMC Auction", profitBoost = 4_500L, logText = "Purchased spot lots at APMC mandi.")
            )
        ),
        BusinessEvent(
            id = "mkt_01",
            category = "MARKET RUSH",
            sectorTag = "ALL",
            title = "Grand Temple Jatre & College Fest Weekend",
            description = "Thousands of devotees and students are gathering in town for the annual Temple Jatre and inter-college fest.",
            choices = listOf(
                EventChoice("Run Extended Shifts & Extra Stock (₹3,000)", cashDelta = -3_000L, profitBoost = 12_000L, ratingDelta = 0.15, stressDelta = 6, logText = "Captured massive Jatre & college fest crowd with extended hours!"),
                EventChoice("Operate Standard Business Hours", profitBoost = 3_800L, logText = "Enjoyed solid organic festive footfall during normal hours.")
            )
        ),
        BusinessEvent(
            id = "mkt_02",
            category = "MARKET RUSH",
            sectorTag = "RETAIL",
            title = "Wedding Muhurat & Festive Gifting Surge",
            description = "A cluster of auspicious wedding dates has triggered heavy family shopping across the district.",
            choices = listOf(
                EventChoice("Launch VIP Family Combo Hampers (₹6,000)", cashDelta = -6_000L, profitBoost = 19_500L, ratingDelta = 0.18, logText = "Wedding season VIP combo hampers sold out across the showroom!"),
                EventChoice("Offer Flat 5% Cash Discount", profitBoost = 7_200L, logText = "Drove steady wedding season walk-ins with 5% cash discount.")
            )
        ),
        BusinessEvent(
            id = "mkt_03",
            category = "MARKET RUSH",
            sectorTag = "TECH",
            title = "Govt Exam Hall Ticket & Scholarship Portal Rush",
            description = "State recruitment and scholarship deadlines close in 48 hours. Students are lining up outside your counter.",
            choices = listOf(
                EventChoice("Open Late Night Express Desk (₹1,200)", cashDelta = -1_200L, profitBoost = 7_800L, ratingDelta = 0.22, stressDelta = 5, logText = "Ran late-night exam portal desk; helped 150+ students beat the deadline!"),
                EventChoice("Serve Walk-Ins Till Regular Closing", profitBoost = 3_200L, logText = "Processed daytime student applications steadily.")
            )
        ),
        BusinessEvent(
            id = "mkt_04",
            category = "MARKET RUSH",
            sectorTag = "FOOD",
            title = "Corporate & Wedding Breakfast Catering Contract",
            description = "A local marriage hall manager wants 450 plates of authentic coastal breakfast delivered by 7:30 AM tomorrow.",
            choices = listOf(
                EventChoice("Accept Bulk Catering Order (₹4,500 prep)", cashDelta = -4_500L, profitBoost = 14_500L, ratingDelta = 0.20, stressDelta = 7, logText = "Delivered 450-plate wedding catering flawlessly; earned rave reviews!"),
                EventChoice("Decline to Protect Regular Counter", ratingDelta = -0.04, logText = "Declined large catering order to focus on daily walk-ins.")
            )
        ),
        BusinessEvent(
            id = "mkt_05",
            category = "MARKET RUSH",
            sectorTag = "ALL",
            title = "Coastal Heatwave Spikes Beverage & Impulse Demand",
            description = "Unusually humid coastal heat has doubled afternoon demand for cold drinks, buttermilk, and quick refreshments.",
            choices = listOf(
                EventChoice("Add Chiller Display & Summer Specials (₹2,200)", cashDelta = -2_200L, profitBoost = 7_400L, ratingDelta = 0.12, logText = "Added summer refreshment counter during heatwave; high-margin sales boomed!"),
                EventChoice("Keep Current Inventory Mix", profitBoost = 1_800L, logText = "Saw mild afternoon bump from warm weather.")
            )
        ),
        BusinessEvent(
            id = "dig_01",
            category = "VIRAL & TECH",
            sectorTag = "ALL",
            title = "Kannada Food & Business Vlogger Reel Goes Viral!",
            description = "A popular coastal Karnataka creator posted a 60-second reel praising your quality—it just crossed 2.5 lakh views!",
            choices = listOf(
                EventChoice("Run Geo-Targeted Insta Promo & Offer (₹2,500)", cashDelta = -2_500L, profitBoost = 11_500L, ratingDelta = 0.25, reputationDelta = 5, logText = "Amplified viral reel with geo-ads; weekend queue stretched down the street!"),
                EventChoice("Enjoy Free Organic Footfall", profitBoost = 5_500L, ratingDelta = 0.15, logText = "Welcomed waves of new customers from organic viral reel.")
            )
        ),
        BusinessEvent(
            id = "dig_02",
            category = "VIRAL & TECH",
            sectorTag = "ALL",
            title = "UPI Soundbox & Instant Loyalty QR Upgrade",
            description = "Your bank offers a smart UPI soundbox + automated WhatsApp digital bill & loyalty cashback system.",
            choices = listOf(
                EventChoice("Activate Smart POS & WhatsApp CRM (₹2,000)", cashDelta = -2_000L, profitBoost = 5_200L, ratingDelta = 0.14, logText = "Deployed Smart UPI POS & WhatsApp repeat-customer reminders."),
                EventChoice("Keep Basic Static QR Sticker", logText = "Continued using existing static UPI QR.")
            )
        ),
        BusinessEvent(
            id = "dig_03",
            category = "VIRAL & TECH",
            sectorTag = "FOOD",
            title = "Swiggy & Zomato Hike Aggregator Commission by 4%",
            description = "Food delivery apps revised platform fees upward in your zone, squeezing online order margins.",
            choices = listOf(
                EventChoice("Insert Direct WhatsApp Order Cards in Bags (₹1,500)", cashDelta = -1_500L, profitBoost = 5_800L, ratingDelta = 0.10, logText = "Converted 35% of app buyers to zero-commission direct WhatsApp orders!"),
                EventChoice("Raise Online Menu Prices by 8%", profitBoost = 2_400L, ratingDelta = -0.10, logText = "Adjusted online aggregator menu prices to protect margin.")
            )
        ),
        BusinessEvent(
            id = "dig_04",
            category = "VIRAL & TECH",
            sectorTag = "ALL",
            title = "Fake Supplier Phishing Invoice on WhatsApp",
            description = "A scammer spoofing your distributor's display picture asks for an urgent ₹15,000 NEFT transfer to a new bank account.",
            choices = listOf(
                EventChoice("Verify via Phone Call & Block Fraudster", reputationDelta = 2, logText = "Caught fake supplier phishing attempt before transferring a single rupee!"),
                EventChoice("Rush Payment Without Verification (-₹15,000)", cashDelta = -15_000L, stressDelta = 12, logText = "Lost ₹15,000 to a spoofed WhatsApp supplier invoice scam!")
            )
        ),
        BusinessEvent(
            id = "dig_05",
            category = "VIRAL & TECH",
            sectorTag = "TECH",
            title = "Corporate Bulk ID Card & Lamination Tender",
            description = "A private school group wants 900 employee/student smart ID cards, lanyards, and booklets printed within 5 days.",
            choices = listOf(
                EventChoice("Accept Tender & Buy Bulk PVC Cards (₹8,000)", cashDelta = -8_000L, profitBoost = 24_000L, reputationDelta = 4, logText = "Completed 900-card institutional tender ahead of schedule!"),
                EventChoice("Pass Tender to Focus on Walk-Ins", logText = "Declined institutional print tender.")
            )
        ),
        BusinessEvent(
            id = "tax_01",
            category = "TAX & GST",
            sectorTag = "ALL",
            title = "GST Input Tax Credit (ITC) Reconciliation Notice",
            description = "One of your wholesale suppliers delayed filing GSTR-1, temporarily flagging ₹4,200 of your Input Tax Credit.",
            choices = listOf(
                EventChoice("Hire CA to Reconcile & Follow Up (₹1,500)", cashDelta = -1_500L, profitBoost = 5_200L, reputationDelta = 3, logText = "CA reconciled GSTR-2B mismatch and recovered full ₹4,200 ITC!"),
                EventChoice("Let ITC Lapse & Pay Extra Tax", profitBoost = -4_200L, logText = "Paid ₹4,200 extra GST outflow due to un-reconciled supplier filing.")
            )
        ),
        BusinessEvent(
            id = "tax_02",
            category = "TAX & GST",
            sectorTag = "ALL",
            title = "Municipal Trade License & Hygiene Drive",
            description = "Town municipal officers and health inspectors are conducting surprise checks across main commercial roads.",
            choices = listOf(
                EventChoice("Display Updated Registers & Deep Clean (₹1,500)", cashDelta = -1_500L, ratingDelta = 0.18, reputationDelta = 4, logText = "Passed municipal & hygiene inspection with zero remarks!"),
                EventChoice("Ignore & Hope Inspectors Skip Your Lane", cashDelta = -6_500L, ratingDelta = -0.20, reputationDelta = -5, logText = "Fined ₹6,500 during surprise municipal compliance drive!")
            )
        ),
        BusinessEvent(
            id = "tax_03",
            category = "TAX & GST",
            sectorTag = "ALL",
            title = "Karnataka MSME Electricity Tariff Subsidy Window",
            description = "The District Industries Centre opened applications for a 3-month power tariff rebate for Udyam-registered businesses.",
            choices = listOf(
                EventChoice("File Udyam Power Rebate Dossier (₹1,000)", cashDelta = -1_000L, profitBoost = 6_400L, logText = "Approved for Karnataka MSME electricity tariff subsidy!"),
                EventChoice("Skip Paperwork", logText = "Skipped MSME power subsidy filing window.")
            )
        ),
        BusinessEvent(
            id = "tax_04",
            category = "TAX & GST",
            sectorTag = "FOOD",
            title = "FSSAI Hygiene Rating & Water Lab Certification",
            description = "Displaying an official 5-star FSSAI hygiene audit certificate boosts family and corporate customer trust.",
            choices = listOf(
                EventChoice("Complete FSSAI Lab & Hygiene Audit (₹2,800)", cashDelta = -2_800L, profitBoost = 6_500L, ratingDelta = 0.25, reputationDelta = 5, logText = "Earned 5-star FSSAI hygiene badge; family footfall rose sharply!"),
                EventChoice("Postpone Audit to Next Quarter", logText = "Deferred optional FSSAI hygiene star audit.")
            )
        ),
        BusinessEvent(
            id = "tax_05",
            category = "TAX & GST",
            sectorTag = "INDUSTRIAL",
            minNetWorth = 500_000L,
            title = "E-Way Bill & Highway Commercial Checkpost Audit",
            description = "Commercial tax officers flagged an interstate consignment for E-Way Bill documentation verification.",
            choices = listOf(
                EventChoice("Submit Digital E-Way & Weighbridge Logs (₹2,500)", cashDelta = -2_500L, reputationDelta = 3, logText = "Cleared highway commercial tax checkpost within 20 minutes!"),
                EventChoice("Pay Spot Compounding Penalty (-₹18,000)", cashDelta = -18_000L, reputationDelta = -4, logText = "Paid ₹18,000 compounding fee due to incomplete transit paperwork.")
            )
        ),
        BusinessEvent(
            id = "fin_01",
            category = "FINANCE & BANK",
            sectorTag = "ALL",
            title = "Pre-Approved Mudra Working Capital Cashback",
            description = "Impressed by your consistent UPI turnover, your bank offers a ₹15,000 merchant loyalty grant & zero-fee overdraft buffer.",
            choices = listOf(
                EventChoice("Activate Merchant Overdraft & Claim Grant (+₹12,000)", cashDelta = 12_000L, reputationDelta = 4, logText = "Bank credited ₹12,000 merchant turnover reward for clean UPI history!"),
                EventChoice("Keep Current Account Unchanged", cashDelta = 3_000L, logText = "Claimed basic ₹3,000 UPI cashback bonus.")
            )
        ),
        BusinessEvent(
            id = "fin_02",
            category = "FINANCE & BANK",
            sectorTag = "ALL",
            title = "Bulk B2B Order on 15-Day Credit (Udhaar)",
            description = "A reputed local college hostel and office wants an ₹20,000 supply order today, payable in 15 days.",
            choices = listOf(
                EventChoice("Fulfill Order (+₹20,000 Udhaar, +₹4,500 Profit)", cashDelta = -7_500L, udhaarDelta = 20_000L, profitBoost = 4_500L, ratingDelta = 0.12, logText = "Supplied ₹20,000 institutional order on 15-day credit."),
                EventChoice("Insist on 100% Advance Cash", ratingDelta = -0.05, logText = "Declined credit terms to preserve immediate bank cash.")
            )
        ),
        BusinessEvent(
            id = "fin_03",
            category = "FINANCE & BANK",
            sectorTag = "ALL",
            title = "Slow-Paying Khata Customer Offers Early Settlement",
            description = "A regular credit buyer owing ₹14,000 offers to pay ₹12,500 right now in cash if you waive ₹1,500.",
            choices = listOf(
                EventChoice("Accept ₹12,500 Instant Cash Settlement", cashDelta = 12_500L, udhaarDelta = -14_000L, logText = "Settled overdue ₹14,000 Udhaar for ₹12,500 instant bank cash."),
                EventChoice("Demand Full ₹14,000 Next Month", logText = "Held firm for 100% recovery of pending Udhaar.")
            )
        ),
        BusinessEvent(
            id = "fin_04",
            category = "FINANCE & BANK",
            sectorTag = "ALL",
            title = "National Banking Server Outage During Peak Hours",
            description = "UPI payments are failing intermittently across banks for 4 hours during peak evening rush.",
            choices = listOf(
                EventChoice("Use Offline UPI Lite & Petty Cash Float", profitBoost = 1_500L, ratingDelta = 0.10, logText = "Handled UPI outage smoothly with cash change & UPI Lite!"),
                EventChoice("Turn Away Digital-Only Customers", profitBoost = -3_200L, ratingDelta = -0.14, logText = "Lost evening sales during bank UPI server downtime.")
            )
        ),
        BusinessEvent(
            id = "fin_05",
            category = "FINANCE & BANK",
            sectorTag = "ALL",
            minNetWorth = 1_000_000L,
            title = "Bengaluru Angel Syndicate Offers Growth Capital",
            description = "An HNI investor group tracking coastal Karnataka brands wants to co-invest in your next branch expansion.",
            choices = listOf(
                EventChoice("Host Investor Pitch & Audit (+₹1,50,000 Grant/Co-Invest)", cashDelta = 150_000L, reputationDelta = 8, stressDelta = 5, logText = "Secured ₹1.50 Lakh strategic co-investment boost from Bengaluru angels!"),
                EventChoice("Remain 100% Bootstrapped Solo Owner", reputationDelta = 3, logText = "Declined outside investors to retain 100% equity control.")
            )
        ),
        BusinessEvent(
            id = "hr_01",
            category = "STAFF & HR",
            sectorTag = "ALL",
            title = "Competitor Tries to Poach Your Best Staff Member",
            description = "A rival shop down the road offered your most experienced worker ₹1,500/week extra to switch tomorrow.",
            choices = listOf(
                EventChoice("Match Pay + Give Performance Bonus (₹3,000)", cashDelta = -3_000L, ratingDelta = 0.12, stressDelta = -5, logText = "Retained key employee with loyalty bonus; team morale soared!"),
                EventChoice("Let Them Leave & Train Replacement", profitBoost = -2_500L, ratingDelta = -0.15, stressDelta = 8, logText = "Lost key staffer to rival; service speed dipped temporarily.")
            )
        ),
        BusinessEvent(
            id = "hr_02",
            category = "STAFF & HR",
            sectorTag = "ALL",
            title = "Staff Cross-Training & SOP Checklist Workshop",
            description = "Training your team to handle multiple stations reduces peak-hour bottlenecks and customer wait times.",
            choices = listOf(
                EventChoice("Run Sunday Paid Training Workshop (₹2,000)", cashDelta = -2_000L, profitBoost = 5_500L, ratingDelta = 0.16, stressDelta = -6, logText = "Cross-trained staff on peak-hour SOPs; turnaround speed jumped 20%!"),
                EventChoice("Learn On The Job", logText = "Skipped formal training session.")
            )
        ),
        BusinessEvent(
            id = "hr_03",
            category = "STAFF & HR",
            sectorTag = "ALL",
            title = "Festive Diwali / Ayudha Puja Bonus Tradition",
            description = "Ayudha Puja & Diwali are here. Your staff and helpers are hoping for traditional festive sweets and bonus.",
            choices = listOf(
                EventChoice("Distribute Festive Bonus & Sweets (₹3,500)", cashDelta = -3_500L, profitBoost = 4_000L, ratingDelta = 0.15, stressDelta = -8, reputationDelta = 4, logText = "Celebrated Ayudha Puja with staff bonus; team worked with extra pride!"),
                EventChoice("Give Sweets Only (₹600)", cashDelta = -600L, logText = "Distributed festive sweets box to staff.")
            )
        ),
        BusinessEvent(
            id = "hr_04",
            category = "STAFF & HR",
            sectorTag = "ALL",
            title = "Key Team Member Takes Urgent Family Leave",
            description = "One of your core operators had to travel home for a family wedding during a busy week.",
            choices = listOf(
                EventChoice("Step In Yourself & Hire Temp Helper (₹1,500)", cashDelta = -1_500L, stressDelta = 7, ratingDelta = 0.05, logText = "Covered shift personally with temp helper; zero customer complaints."),
                EventChoice("Run Short-Staffed", profitBoost = -2_200L, ratingDelta = -0.12, stressDelta = 5, logText = "Longer queues this week while operating short-staffed.")
            )
        ),
        BusinessEvent(
            id = "inf_01",
            category = "INFRA & POWER",
            sectorTag = "ALL",
            title = "Monsoon Voltage Surge & Equipment Servicing",
            description = "Coastal thunderstorm fluctuations tripped your main breaker. Servicing now prevents peak-hour breakdown.",
            choices = listOf(
                EventChoice("Install Heavy Servo Stabilizer & Service (₹3,500)", cashDelta = -3_500L, profitBoost = 2_000L, ratingDelta = 0.10, logText = "Installed heavy stabilizer and serviced equipment; zero downtime!"),
                EventChoice("Reset Breaker & Delay Servicing", profitBoost = -4_800L, ratingDelta = -0.20, logText = "Equipment tripped mid-rush, causing lost orders and refunds!")
            )
        ),
        BusinessEvent(
            id = "inf_02",
            category = "INFRA & POWER",
            sectorTag = "ALL",
            title = "Solar Rooftop / Inverter Backup Upgrade Offer",
            description = "Frequent afternoon power cuts are forcing noisy generator usage. A lithium inverter setup cuts utility waste.",
            choices = listOf(
                EventChoice("Install Commercial Lithium Backup (₹8,500)", cashDelta = -8_500L, profitBoost = 12_500L, ratingDelta = 0.12, logText = "Installed silent commercial power backup; saved diesel & kept AC/lights running!"),
                EventChoice("Continue With Existing Power Setup", profitBoost = -1_500L, logText = "Endured brief afternoon power interruptions.")
            )
        ),
        BusinessEvent(
            id = "inf_03",
            category = "INFRA & POWER",
            sectorTag = "ALL",
            title = "Landlord Offers 3-Year Lease Lock-In",
            description = "Commercial rents in your area are rising. Your landlord offers a fixed-rent 3-year agreement for a small deposit.",
            choices = listOf(
                EventChoice("Sign 3-Year Fixed Rent Lock-In (₹5,000)", cashDelta = -5_000L, profitBoost = 9_500L, reputationDelta = 3, logText = "Locked in below-market commercial rent for 3 full years!"),
                EventChoice("Stay on Month-to-Month Renewal", logText = "Kept flexible month-to-month lease.")
            )
        ),
        BusinessEvent(
            id = "cmp_01",
            category = "COMPETITOR WAR",
            sectorTag = "ALL",
            title = "New Discount Competitor Opens 200 Meters Away",
            description = "A flashier rival just opened nearby with 20% inaugural discounts trying to lure your regular buyers.",
            choices = listOf(
                EventChoice("Launch Free Add-On & VIP Card for Regulars (₹2,800)", cashDelta = -2_800L, profitBoost = 6_200L, ratingDelta = 0.22, logText = "Defended turf with VIP loyalty perks; 92% of regulars stayed loyal!"),
                EventChoice("Slash Prices by 15% Across Board", profitBoost = -3_500L, logText = "Entered price war; margins compressed while matching rival discounts.")
            )
        ),
        BusinessEvent(
            id = "cmp_02",
            category = "COMPETITOR WAR",
            sectorTag = "ALL",
            title = "Distressed Local Rival Offers Clearance Fixtures",
            description = "A poorly managed shop in the next town is shutting down and selling near-new counters, racks, and appliances at 40% cost.",
            choices = listOf(
                EventChoice("Acquire Discounted Commercial Equipment (₹7,500)", cashDelta = -7_500L, profitBoost = 14_000L, logText = "Bought near-new commercial equipment at 60% discount!"),
                EventChoice("Pass on Used Equipment", logText = "Declined liquidation auction.")
            )
        ),
        BusinessEvent(
            id = "cmp_03",
            category = "COMPETITOR WAR",
            sectorTag = "INDUSTRIAL",
            minNetWorth = 800_000L,
            title = "Super-Stockist Exclusive District Distribution Deal",
            description = "A major Karnataka distributor wants exclusive rights to carry your brand across 45 retail outlets.",
            choices = listOf(
                EventChoice("Sign 45-Outlet Distribution Deal (₹35,000)", cashDelta = -35_000L, profitBoost = 68_000L, reputationDelta = 8, logText = "Rolled out brand across 45 district retail outlets via super-stockist!"),
                EventChoice("Sell Direct Only", profitBoost = 8_000L, logText = "Kept direct distribution control.")
            )
        ),
        BusinessEvent(
            id = "b2b_01",
            category = "B2B & EXPORT",
            sectorTag = "AGRI",
            minNetWorth = 250_000L,
            title = "Dubai & Mangaluru Port Spice Export Inquiry",
            description = "A merchant exporter at New Mangalore Port needs 2 tons of graded pepper and processed cashews.",
            choices = listOf(
                EventChoice("Fulfill Export-Grade Lot (₹45,000)", cashDelta = -45_000L, profitBoost = 82_000L, reputationDelta = 9, logText = "Dispatched export-grade spice consignment to New Mangalore Port!"),
                EventChoice("Supply Domestic Mandi Only", profitBoost = 12_000L, logText = "Sold inventory to domestic wholesale buyers.")
            )
        ),
        BusinessEvent(
            id = "b2b_02",
            category = "B2B & EXPORT",
            sectorTag = "INDUSTRIAL",
            minNetWorth = 1_500_000L,
            title = "NH-66 Industrial Corridor Annual Retainer",
            description = "Three manufacturing plants along NH-66 want a dedicated annual logistics and supply contract.",
            choices = listOf(
                EventChoice("Deploy Dedicated Fleet & SLA (₹60,000)", cashDelta = -60_000L, profitBoost = 115_000L, reputationDelta = 8, logText = "Signed multi-factory NH-66 annual retainer contract!"),
                EventChoice("Bid for Spot Trips Only", profitBoost = 18_000L, logText = "Continued high-flexibility spot cargo trips.")
            )
        ),
        BusinessEvent(
            id = "b2b_03",
            category = "B2B & EXPORT",
            sectorTag = "RETAIL",
            minNetWorth = 400_000L,
            title = "Private-Label House Brand Launch Opportunity",
            description = "Launching your own house-brand staples/apparel line raises gross margins by 12% over third-party brands.",
            choices = listOf(
                EventChoice("Launch Signature House Label (₹22,000)", cashDelta = -22_000L, profitBoost = 39_000L, ratingDelta = 0.18, reputationDelta = 6, logText = "Launched signature house-label products with 45%+ gross margins!"),
                EventChoice("Stock Third-Party Brands Only", logText = "Kept existing third-party product mix.")
            )
        ),
        BusinessEvent(
            id = "fnd_01",
            category = "FOUNDER LIFE",
            sectorTag = "ALL",
            title = "Udupi District Chamber of Commerce Young Entrepreneur Award",
            description = "Local business leaders nominated you to speak at the annual MSME Conclave on building profitable hometown ventures.",
            choices = listOf(
                EventChoice("Deliver Keynote & Network (₹2,000)", cashDelta = -2_000L, profitBoost = 7_500L, reputationDelta = 10, stressDelta = -4, logText = "Honored at District MSME Conclave; gained high-value B2B contacts!"),
                EventChoice("Send Thank-You Note & Stay at Operations", reputationDelta = 3, logText = "Stayed focused on shop-floor execution.")
            )
        ),
        BusinessEvent(
            id = "fnd_02",
            category = "FOUNDER LIFE",
            sectorTag = "ALL",
            title = "Sponsor Local Floodlight Tennis-Ball Cricket Tournament",
            description = "Your hometown youth club is organizing a night floodlight cricket cup and wants your company as Title Sponsor.",
            choices = listOf(
                EventChoice("Become Title Sponsor with Banner & Stalls (₹4,000)", cashDelta = -4_000L, profitBoost = 9_800L, ratingDelta = 0.20, reputationDelta = 8, stressDelta = -6, logText = "Sponsored local floodlight cricket cup; brand became a household name!"),
                EventChoice("Donate Trophy Only (₹1,000)", cashDelta = -1_000L, reputationDelta = 3, logText = "Sponsored Best Bowler & Winner trophies for local tournament.")
            )
        ),
        BusinessEvent(
            id = "fnd_03",
            category = "FOUNDER LIFE",
            sectorTag = "ALL",
            title = "Late-Night Accounting & Founder Burnout Warning",
            description = "You've been personally checking every bill at midnight. Taking a short coastal reset can sharpen your decision-making.",
            choices = listOf(
                EventChoice("Delegate Closing & Take Coastal Sunset Break (₹1,500)", cashDelta = -1_500L, stressDelta = -18, reputationDelta = 2, logText = "Recharged along the coast; returned with crystal-clear focus!"),
                EventChoice("Push Through With Extra Coffee", profitBoost = 1_500L, stressDelta = 10, logText = "Grinded late nights; squeezed minor extra output at the cost of fatigue.")
            )
        ),
        BusinessEvent(
            id = "fnd_04",
            category = "FOUNDER LIFE",
            sectorTag = "ALL",
            title = "Senior Mentor Shares Working Capital Formula",
            description = "A veteran Mangaluru industrialist shares a proven inventory-turnover & credit-control checklist over filter coffee.",
            choices = listOf(
                EventChoice("Implement Lean Inventory Checklist Immediately", profitBoost = 6_000L, stressDelta = -5, reputationDelta = 4, logText = "Applied veteran industrialist's working-capital formula; freed up trapped cash!"),
                EventChoice("File Notes for Later", profitBoost = 1_500L, logText = "Saved mentor's advice for future expansion.")
            )
        )
    )

    fun pickContextualEvent(
        ownedBizIds: List<String>,
        netWorth: Long,
        recentTitles: List<String>
    ): BusinessEvent {
        val allowedTags = mutableSetOf("ALL", "FOUNDER LIFE")
        if (ownedBizIds.any { it == "tiffin_cart" || it == "cloud_kitchen" }) allowedTags.add("FOOD")
        if (ownedBizIds.any { it == "kirana_store" || it == "apparel_showroom" }) allowedTags.add("RETAIL")
        if (ownedBizIds.any { it == "digital_hub" }) allowedTags.add("TECH")
        if (ownedBizIds.any { it == "areca_spice_unit" }) allowedTags.add("AGRI")
        if (ownedBizIds.any { it == "logistics_fleet" || it == "fmcg_factory" }) allowedTags.add("INDUSTRIAL")

        val eligible = events.filter { evt ->
            evt.minNetWorth <= netWorth && (evt.sectorTag in allowedTags)
        }
        val fresh = eligible.filterNot { it.title in recentTitles }
        val pool = fresh.ifEmpty { eligible.ifEmpty { events } }
        return pool.random()
    }
}
