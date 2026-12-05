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

    val events: List<BusinessEvent> = listOf(
        BusinessEvent(
            title = "Wholesale Supplier Offers Bulk Cash Discount",
            description = "Your raw material distributor in Mangaluru offers an immediate 12% discount if you pay cash upfront for this week's stock.",
            choices = listOf(
                EventChoice("Pay Upfront (Save ₹2,500 on COGS)", cashDelta = -4_000L, profitBoost = 6_500L, ratingDelta = 0.10, logText = "Negotiated bulk wholesale discount with Mangaluru supplier."),
                EventChoice("Stick to Normal Weekly Order", logText = "Kept standard weekly supplier terms.")
            )
        ),
        BusinessEvent(
            title = "Local College Fest & Temple Jatre Rush!",
            description = "A major local festival near your town is bringing thousands of visitors over the weekend.",
            choices = listOf(
                EventChoice("Run Extra Shift & Stock Up (₹3,000 prep)", cashDelta = -3_000L, profitBoost = 11_500L, ratingDelta = 0.15, logText = "Captured massive Jatre festival crowd with extra stock!"),
                EventChoice("Operate Normal Hours", profitBoost = 3_500L, logText = "Enjoyed modest festive footfall during regular hours.")
            )
        ),
        BusinessEvent(
            title = "Municipal & GST Compliance Inspection",
            description = "Local inspectors are checking trade licenses, hygiene, and GST billing records across commercial roads.",
            choices = listOf(
                EventChoice("Present Clean Registers & CA Audit (₹1,500)", cashDelta = -1_500L, ratingDelta = 0.20, logText = "Passed inspection cleanly with CA-verified GST records."),
                EventChoice("Ignore & Hope They Skip Your Shop", cashDelta = -6_500L, ratingDelta = -0.20, logText = "Fined ₹6,500 during municipal & billing inspection!")
            )
        ),
        BusinessEvent(
            title = "B2B Buyer Requests Bulk Order on 15-Day Udhaar",
            description = "A reputed local caterer/office wants a ₹18,000 bulk order immediately, payable next week.",
            choices = listOf(
                EventChoice("Accept Order (+₹18,000 Udhaar)", cashDelta = -7_000L, udhaarDelta = 18_000L, profitBoost = 4_000L, ratingDelta = 0.10, logText = "Dispatched ₹18,000 B2B credit order; receivable added to ledger."),
                EventChoice("Decline Credit — Cash Only", ratingDelta = -0.05, logText = "Declined B2B credit order to protect liquid bank cash.")
            )
        ),
        BusinessEvent(
            title = "Viral Local Instagram Reel Feature!",
            description = "A coastal Karnataka food & business vlogger featured your business in a reel that crossed 1.2 lakh views.",
            choices = listOf(
                EventChoice("Boost Reel & Offer 10% Promo (₹2,000)", cashDelta = -2_000L, profitBoost = 9_500L, ratingDelta = 0.25, logText = "Viral Instagram reel brought a wave of new customers!"),
                EventChoice("Enjoy Free Organic Reach", profitBoost = 5_000L, ratingDelta = 0.15, logText = "Gained new walk-in customers from viral local reel.")
            )
        ),
        BusinessEvent(
            title = "Power Fluctuation & Equipment Servicing",
            description = "Voltage surges affected your refrigeration/machinery. Quick servicing prevents breakdown during peak hours.",
            choices = listOf(
                EventChoice("Install Heavy Stabilizer & Service (₹3,500)", cashDelta = -3_500L, profitBoost = 1_500L, ratingDelta = 0.10, logText = "Installed stabilizer and serviced equipment; zero downtime!"),
                EventChoice("Delay Repair Until Next Month", profitBoost = -4_500L, ratingDelta = -0.20, logText = "Equipment slowdown cost you lost orders this week.")
            )
        )
    )
}
