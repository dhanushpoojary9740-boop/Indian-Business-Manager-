package com.dhanush.bharatvyaparpro.data

import com.dhanush.bharatvyaparpro.model.*

object CompanyCatalog {

    val businesses: List<BusinessTemplate> = listOf(
        // ============================================================
        // TIER 1 — STARTER BUSINESSES (Launchable on Day 1)
        // ============================================================
        BusinessTemplate(
            id = "chai_tiffin_cafe",
            name = "Udupi Chai & Darshini Cafe",
            sector = "Food, Tea & Quick Snacks",
            isStarter = true,
            setupCost = 60_000L,
            baseDailyCustomers = 82,
            basePrice = 60,
            baseUnitCost = 26,
            gstRate = 0.05,
            weeklyRent = 4_500L,
            weeklyUtilities = 2_400L,
            weeklyMaintenance = 700L,
            spoilageRate = 0.04,
            defaultUdhaarPct = 0,
            maxDailyCapacity = 160,
            tagline = "High-footfall neighborhood filter coffee, masala chai, idli-vada, and bun-maska counter.",
            workingHours = "06:30 AM – 09:30 PM (Morning Rush & Evening Chai)",
            keyRawMaterials = "Fresh milk, tea dust, Udupi coffee decoction, batter, oil, and commercial LPG.",
            unitBreakdownNote = "57% Gross Margin • 100% instant cash & UPI sales with zero credit risk.",
            requiredPermitsNote = "Basic FSSAI Registration (₹100/yr) + Municipal Shop Act + 5% Restaurant GST.",
            realLifeTips = listOf(
                "Zero Udhaar means every single rupee enters your bank/UPI immediately.",
                "Watch morning milk & batter wastage—cold storage cuts spoilage nearly in half.",
                "Peak hours are 7–10 AM and 4–7 PM; add a helper before opening a second outlet."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Prime Corner Spot", "Near Bus Stand or College", "Rent a compact 150 sq ft high-footfall shop near offices, colleges, or transit stops."),
                BlueprintStep("2. Fast Menu", "Chai, Coffee & Tiffin", "Keep 8–10 fast-moving items so wait times stay under 2 minutes."),
                BlueprintStep("3. UPI Counter", "Instant Digital Cash", "Collect 100% instant UPI/cash payments with zero stuck bills."),
                BlueprintStep("4. Scale Out", "Second Outlet & Franchise", "Standardize masala chai & sambar recipes to franchise across nearby towns.")
            )
        ),
        BusinessTemplate(
            id = "agency_growth",
            name = "Apex Digital & Growth Agency",
            sector = "Digital Services & Marketing",
            isStarter = true,
            setupCost = 45_000L,
            baseDailyCustomers = 12,
            basePrice = 340,
            baseUnitCost = 130,
            gstRate = 0.18,
            weeklyRent = 3_500L,
            weeklyUtilities = 1_500L,
            weeklyMaintenance = 600L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 15,
            maxDailyCapacity = 38,
            tagline = "Lean performance marketing, social media reels, and web design agency for Indian brands.",
            workingHours = "09:30 AM – 07:30 PM (Client Sprints & Campaigns)",
            keyRawMaterials = "Laptops, design software, AI/analytics tools, and freelance creator payouts.",
            unitBreakdownNote = "62% Gross Margin • Low setup cost, zero inventory spoilage, 18% B2B GST.",
            requiredPermitsNote = "Udyam MSME Registration + Current Account + GSTIN (18% services).",
            realLifeTips = listOf(
                "Take 50% advance before starting client work to keep pending bills under 15%.",
                "Retainer clients give predictable monthly cash flow even during monsoon slowdowns.",
                "Use profits from this low-investment agency to fund larger retail or tech ventures."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. First Clients", "Local & Startup Outreach", "Sign 4–5 small businesses on monthly Instagram, Google Ads, and website retainers."),
                BlueprintStep("2. Lean Delivery", "Cloud Design & Ads", "Deliver measurable leads using lean cloud tools and small specialist teams."),
                BlueprintStep("3. Retainer Growth", "Recurring Monthly Fees", "Convert one-time website jobs into ongoing monthly growth packages."),
                BlueprintStep("4. Tax Efficiency", "18% GST & Input Credit", "Invoice clients cleanly via NEFT/UPI and claim GST credit on software bills.")
            )
        ),
        BusinessTemplate(
            id = "d2c_commerce",
            name = "Bharat D2C E-Commerce Brand",
            sector = "Direct-to-Consumer Commerce",
            isStarter = true,
            setupCost = 125_000L,
            baseDailyCustomers = 18,
            basePrice = 490,
            baseUnitCost = 285,
            gstRate = 0.12,
            weeklyRent = 5_000L,
            weeklyUtilities = 1_900L,
            weeklyMaintenance = 800L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 65,
            tagline = "Online-first Indian consumer brand selling wellness, personal care, and smart home products.",
            workingHours = "24×7 Online Store + Daily 5:00 PM Courier Pickup",
            keyRawMaterials = "Contract-manufactured products, printed rigid boxes, courier labels, and ad spend.",
            unitBreakdownNote = "42% Gross Margin • Watch COD returns (RTO) and festive Q3 demand spikes.",
            requiredPermitsNote = "GSTIN (Mandatory for Amazon/Flipkart) + Trademark + Udyam MSME.",
            realLifeTips = listOf(
                "Prepaid UPI orders avoid Cash-on-Delivery return shipping losses.",
                "Boost marketing during Dasara & Diwali when online shopping jumps 30%+.",
                "Open regional warehouses to speed up delivery and cut courier fees."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.025,
            blueprint = listOf(
                BlueprintStep("1. Product Batch", "Indian Contract Makers", "Manufacture your first 500–1,000 branded units through verified factories."),
                BlueprintStep("2. Online Store", "Website & Marketplaces", "Launch on your own D2C site alongside Amazon, Flipkart, and quick-commerce."),
                BlueprintStep("3. Fast Dispatch", "Courier & RTO Control", "Confirm COD orders on WhatsApp to cut failed deliveries and returns."),
                BlueprintStep("4. Repeat Buyers", "Subscriptions & Bundles", "Build loyal repeat buyers so marketing costs drop over time.")
            )
        ),
        BusinessTemplate(
            id = "spice_cloud_kitchen",
            name = "SpiceBox Cloud Kitchen",
            sector = "Delivery-Only Food & Cloud Kitchen",
            isStarter = true,
            setupCost = 160_000L,
            baseDailyCustomers = 32,
            basePrice = 280,
            baseUnitCost = 105,
            gstRate = 0.05,
            weeklyRent = 6_500L,
            weeklyUtilities = 3_200L,
            weeklyMaintenance = 1_000L,
            spoilageRate = 0.04,
            defaultUdhaarPct = 0,
            maxDailyCapacity = 85,
            tagline = "Delivery-only biryani, thali, and comfort-meal kitchen serving Swiggy, Zomato, and direct orders.",
            workingHours = "11:00 AM – 11:30 PM (Lunch, Dinner & Late-Night Orders)",
            keyRawMaterials = "Fresh meats/paneer, basmati rice, spices, leak-proof meal boxes, and commercial gas.",
            unitBreakdownNote = "62% Food Margin before ~18% blended delivery-app commissions • 5% Food GST.",
            requiredPermitsNote = "FSSAI Registration/State Licence + Commercial LPG + Fire Safety + 5% GST.",
            realLifeTips = listOf(
                "Delivery apps take 20–25% commission—convert repeat buyers to direct WhatsApp orders.",
                "Stick to 10–12 hero dishes using shared gravies to cut raw food waste.",
                "Low back-lane rent keeps fixed overhead far below a dine-in restaurant."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.180,
            blueprint = listOf(
                BlueprintStep("1. Back-Lane Kitchen", "Low-Rent Prep Space", "Lease an affordable 300 sq ft commercial kitchen inside a dense delivery radius."),
                BlueprintStep("2. App Onboarding", "Swiggy & Zomato Listing", "Launch with crisp food photos, spill-proof packaging, and 25-minute prep times."),
                BlueprintStep("3. Multi-Brand Menu", "Shared Ingredients", "Run lunch thalis and dinner biryani bowls from the same burners to boost orders."),
                BlueprintStep("4. Direct Orders", "Cut App Commissions", "Drop loyalty coupons inside bags to bring repeat customers to direct ordering.")
            )
        ),
        BusinessTemplate(
            id = "wealth_advisory",
            name = "Dalal Quant & Wealth Advisory",
            sector = "Financial Services & Wealth",
            isStarter = true,
            setupCost = 180_000L,
            baseDailyCustomers = 12,
            basePrice = 560,
            baseUnitCost = 175,
            gstRate = 0.18,
            weeklyRent = 6_000L,
            weeklyUtilities = 2_200L,
            weeklyMaintenance = 900L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 40,
            tagline = "Boutique mutual fund, equity research, and family wealth advisory desk.",
            workingHours = "09:00 AM – 04:30 PM (NSE Market Hours & Reviews)",
            keyRawMaterials = "Market data feeds, portfolio analytics software, and SEBI compliance filings.",
            unitBreakdownNote = "69% Gross Margin • Zero spoilage and growing AUM advisory fees.",
            requiredPermitsNote = "SEBI RIA / AMFI Registration + GSTIN (18%) + Clean Audit Record.",
            realLifeTips = listOf(
                "No physical inventory means cash stays clean and predictable.",
                "High trust and ratings unlock wealthy HNI family accounts.",
                "Grow Assets Under Management (AUM) in the Sector module for steady weekly fee income."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Research Desk", "Market & Fund Analysis", "Build disciplined equity, gold, and debt allocation models for Indian families."),
                BlueprintStep("2. Client Onboarding", "SIPs & HNI Portfolios", "Onboard salaried professionals and business owners looking for long-term wealth."),
                BlueprintStep("3. Recurring AUM", "Compounding Advisory Fees", "Earn steady advisory fees as client portfolios grow year after year."),
                BlueprintStep("4. Trust & Audit", "SEBI Clean Compliance", "Maintain spotless compliance and audit scores to win corporate treasury mandates.")
            )
        ),
        BusinessTemplate(
            id = "logistics_tech",
            name = "SwiftRoute Logistics & Fleet",
            sector = "Transport & Supply Chain",
            isStarter = true,
            setupCost = 220_000L,
            baseDailyCustomers = 22,
            basePrice = 580,
            baseUnitCost = 325,
            gstRate = 0.12,
            weeklyRent = 7_500L,
            weeklyUtilities = 4_200L,
            weeklyMaintenance = 1_600L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 68,
            tagline = "Intercity B2B parcel transport, tempo fleet dispatch, and cold-chain highway delivery.",
            workingHours = "24×7 Dispatch Desk & Highway Tracking",
            keyRawMaterials = "Diesel/CNG fuel, partner tempo & truck hires, GPS trackers, and loading crews.",
            unitBreakdownNote = "44% Gross Margin • Sensitive to diesel prices and corporate B2B credit cycles.",
            requiredPermitsNote = "GSTIN (12% GTA) + E-Way Bill Portal + Commercial Transport Permits.",
            realLifeTips = listOf(
                "B2B logistics clients often pay after 15–30 days—collect pending bills regularly.",
                "Keep fleet utilization above 80% so trucks never run empty on return trips.",
                "Diesel price spikes directly raise transport costs—sign fuel/procurement hedges."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.018,
            blueprint = listOf(
                BlueprintStep("1. Local Routes", "Town-to-City Parcels", "Start with daily cargo runs connecting nearby industrial areas and city hubs."),
                BlueprintStep("2. Smart Loads", "Avoid Empty Returns", "Match return-trip cargo so every kilometer earns revenue."),
                BlueprintStep("3. B2B Accounts", "Pharma & E-Commerce", "Sign steady monthly contracts with distributors and e-commerce warehouses."),
                BlueprintStep("4. Pan-India Grid", "Multi-State Corridors", "Expand into Karnataka, Maharashtra, and Tamil Nadu for nationwide freight.")
            )
        ),

        // ============================================================
        // TIER 2 — REAL-LIFE INDIAN RETAIL, EDUCATION & HEALTHCARE SMEs
        // ============================================================
        BusinessTemplate(
            id = "coaching_academy",
            name = "RankUp Coaching & Skill Academy",
            sector = "Education & Exam Coaching",
            isStarter = false,
            setupCost = 350_000L,
            baseDailyCustomers = 24,
            basePrice = 420,
            baseUnitCost = 145,
            gstRate = 0.18,
            weeklyRent = 8_500L,
            weeklyUtilities = 3_000L,
            weeklyMaintenance = 1_200L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 75,
            tagline = "Competitive exam (NEET, JEE, Banking) and job-ready coding & Tally coaching institute.",
            workingHours = "07:00 AM – 08:30 PM (Morning, Evening & Weekend Batches)",
            keyRawMaterials = "Printed study modules, mock test portals, smart boards, and guest faculty fees.",
            unitBreakdownNote = "65% Gross Margin • Strong batch economics with 18% Education Services GST.",
            requiredPermitsNote = "Shop & Establishment Act + Fire Safety NOC + GSTIN (18% Coaching).",
            realLifeTips = listOf(
                "Fill morning and evening classroom slots to double revenue on the same rent.",
                "Top exam results bring organic word-of-mouth admissions every season.",
                "Add online live batches to teach students across India without extra classrooms."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.012,
            blueprint = listOf(
                BlueprintStep("1. Classroom Hub", "3 Smart Classrooms", "Lease an accessible center near colleges with neat seating and smart boards."),
                BlueprintStep("2. Star Faculty", "Result-Driven Batches", "Hire experienced teachers and run weekly mock tests with parent scorecards."),
                BlueprintStep("3. Hybrid App", "Online + Offline Classes", "Record lectures to sell affordable online test series across Tier-2/3 cities."),
                BlueprintStep("4. Multi-Center", "Citywide Brand", "Open branches in neighboring towns once your first batch produces top rankers.")
            )
        ),
        BusinessTemplate(
            id = "supermarket_mart",
            name = "Bharat Fresh Mini-Supermarket",
            sector = "Grocery & Retail Mart",
            isStarter = false,
            setupCost = 550_000L,
            baseDailyCustomers = 92,
            basePrice = 275,
            baseUnitCost = 198,
            gstRate = 0.05,
            weeklyRent = 6_500L,
            weeklyUtilities = 3_800L,
            weeklyMaintenance = 1_200L,
            spoilageRate = 0.025,
            defaultUdhaarPct = 8,
            maxDailyCapacity = 185,
            tagline = "Modern air-conditioned neighborhood supermarket selling staples, FMCG, dairy, and fresh produce.",
            workingHours = "07:30 AM – 10:00 PM (Daily Household Shopping)",
            keyRawMaterials = "FMCG distributor stock, rice/dal staples, dairy freezers, and barcode billing rolls.",
            unitBreakdownNote = "22% Realistic Grocery Gross Margin • High daily footfall, recession-proof essentials.",
            requiredPermitsNote = "FSSAI Licence + Shop Act + Weights & Measures + GSTIN (5% blended grocery).",
            realLifeTips = listOf(
                "Grocery margins are thin (~10% net)—high daily turnover and low waste are key.",
                "Keep private-label dals, dry fruits, and home essentials for higher margins.",
                "WhatsApp 30-minute home delivery keeps neighborhood families loyal."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Store Fit-Out", "Racks, Freezers & POS", "Set up 800 sq ft with neat aisles, chest freezers, and fast barcode billing."),
                BlueprintStep("2. Smart Stocking", "Fast-Moving Staples", "Order 2 weeks of fast-moving staples and FMCG to prevent dead stock."),
                BlueprintStep("3. Margin Mix", "Private Label & Dairy", "Blend low-margin staples with higher-margin snacks, spices, and home care."),
                BlueprintStep("4. Neighborhood Chain", "Multi-Store Buying Power", "Negotiate bulk distributor rebates as you open 2nd and 3rd stores.")
            )
        ),
        BusinessTemplate(
            id = "pharmacy_store",
            name = "Arogya 24×7 Medical & Pharmacy",
            sector = "Healthcare & Retail Pharmacy",
            isStarter = false,
            setupCost = 650_000L,
            baseDailyCustomers = 60,
            basePrice = 365,
            baseUnitCost = 270,
            gstRate = 0.12,
            weeklyRent = 6_000L,
            weeklyUtilities = 2_600L,
            weeklyMaintenance = 1_000L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 5,
            maxDailyCapacity = 130,
            tagline = "Trusted 24×7 neighborhood pharmacy stocking prescription drugs, quality generics, and wellness care.",
            workingHours = "07:00 AM – 11:30 PM (Extended Emergency Medical Hours)",
            keyRawMaterials = "Branded & generic medicines, insulin cold-chain stock, surgicals, and baby care.",
            unitBreakdownNote = "26% Blended Margin (16% DPCO branded + 35% generics/OTC) • Recession-proof repeat refills.",
            requiredPermitsNote = "State Drug Licence (Forms 20 & 21) + Registered Pharmacist + Cold-Chain Fridge + GSTIN.",
            realLifeTips = listOf(
                "Chronic diabetes & BP patients refill every 30 days—guaranteed steady income!",
                "Track batch expiry dates closely (FEFO) so medicines never expire on the shelf.",
                "Healthcare stays steady even during economic slowdowns and heavy monsoons."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Clinic Proximity", "Near Doctors & Hospitals", "Open near clinics or dense residential blocks with a mandatory cold-chain fridge."),
                BlueprintStep("2. Balanced Stock", "Branded + Generics + OTC", "Combine high-volume prescriptions with better-margin generics and supplements."),
                BlueprintStep("3. Expiry Control", "FEFO Batch Billing", "Use batch-tracked billing software to return near-expiry stock to distributors."),
                BlueprintStep("4. Monthly Refills", "WhatsApp Chronic Care", "Send automated refill reminders with free local delivery to chronic patients.")
            )
        ),
        BusinessTemplate(
            id = "fintech_payments",
            name = "BharatPay FinTech & Payments",
            sector = "FinTech & Digital Banking",
            isStarter = false,
            setupCost = 950_000L,
            baseDailyCustomers = 24,
            basePrice = 1_550,
            baseUnitCost = 790,
            gstRate = 0.18,
            weeklyRent = 16_000L,
            weeklyUtilities = 7_500L,
            weeklyMaintenance = 4_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 70,
            tagline = "Merchant UPI Soundbox network, payment gateway, and MSME invoice software.",
            workingHours = "24×7 Cloud Switch (99.95% Uptime Target)",
            keyRawMaterials = "Cloud servers, NPCI/banking API rails, merchant Soundbox devices, and anti-fraud AI.",
            unitBreakdownNote = "49% Gross Margin • High scalability and strong IPO valuation multiples.",
            requiredPermitsNote = "RBI Payment Aggregator Norms + ISO 27001 + GSTIN (18% SaaS/FinTech).",
            realLifeTips = listOf(
                "Hire a CFO to optimize GST credits and lower corporate borrowing costs.",
                "Keep switch uptime above 99.8% and fraud rates near zero to retain merchants.",
                "High recurring SaaS fees make FinTech ideal for an NSE/BSE IPO."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Merchant Rollout", "UPI & Soundbox Network", "Deploy reliable payment QR boxes and billing APIs to thousands of Indian shops."),
                BlueprintStep("2. B2B Software", "Payroll & Invoicing", "Upsell subscription accounting and automated payroll to your merchant base."),
                BlueprintStep("3. Risk Engine", "Anti-Fraud AI & Capital", "Maintain strong RBI capital buffers and real-time fraud monitoring."),
                BlueprintStep("4. Public Listing", "High-Multiple Valuation", "Scale transaction volumes across India to command premium market cap.")
            )
        ),
        BusinessTemplate(
            id = "fitness_gym",
            name = "IronPulse Fitness & Gym Studio",
            sector = "Fitness & Wellness",
            isStarter = false,
            setupCost = 1_450_000L,
            baseDailyCustomers = 30,
            basePrice = 470,
            baseUnitCost = 110,
            gstRate = 0.05,
            weeklyRent = 16_000L,
            weeklyUtilities = 7_500L,
            weeklyMaintenance = 3_200L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 5,
            maxDailyCapacity = 90,
            tagline = "Modern 1,800 sq ft air-conditioned gym with commercial cardio, free weights, and personal training.",
            workingHours = "05:30 AM – 10:30 PM (Morning & Evening Workout Slots)",
            keyRawMaterials = "Commercial treadmills, power racks, AC electricity, trainer commissions, and hygiene supplies.",
            unitBreakdownNote = "77% Gross Margin before high fixed rent & AC power • 5% Indian Gym GST slab.",
            requiredPermitsNote = "Trade Licence + Music Licence (PPL) + Fire NOC + 5% Fitness GST.",
            realLifeTips = listOf(
                "Gyms have high fixed rent and AC bills—growing active memberships is everything.",
                "Personal training and quarterly/annual plans bring upfront cash into your bank.",
                "Install Commercial Solar to cut heavy gym AC electricity bills by 25%."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.012,
            blueprint = listOf(
                BlueprintStep("1. Studio Build", "Commercial Cardio & Racks", "Outfit 1,500–2,000 sq ft with durable treadmills, rubber flooring, and AC."),
                BlueprintStep("2. Membership Plans", "Quarterly & Annual Packs", "Sell 3-month and 12-month memberships to lock in predictable member cash."),
                BlueprintStep("3. Personal Training", "High-Margin Add-On", "Offer certified personal coaching and nutrition plans to lift revenue per member."),
                BlueprintStep("4. Multi-Club Chain", "City Fitness Brand", "Replicate your layout across residential suburbs once member retention crosses 80%.")
            )
        ),

        // ============================================================
        // TIER 3 — INDUSTRIAL, ENERGY & HOSPITALITY
        // ============================================================
        BusinessTemplate(
            id = "solar_energy",
            name = "SuryaGrid Solar & Green Energy",
            sector = "Renewable Energy & EPC",
            isStarter = false,
            setupCost = 2_400_000L,
            baseDailyCustomers = 22,
            basePrice = 2_450,
            baseUnitCost = 1_420,
            gstRate = 0.12,
            weeklyRent = 24_000L,
            weeklyUtilities = 8_500L,
            weeklyMaintenance = 5_000L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 15,
            maxDailyCapacity = 65,
            tagline = "Commercial rooftop solar EPC, PM Surya Ghar installations, and lithium battery storage.",
            workingHours = "07:30 AM – 07:00 PM (Site Installs & Grid Dispatch)",
            keyRawMaterials = "Mono-PERC/TOPCon solar panels, string inverters, mounting structures, and lithium packs.",
            unitBreakdownNote = "42% Gross Margin • Strong tailwinds from India's clean energy & infra push.",
            requiredPermitsNote = "MNRE Empanelment + DISCOM Net-Metering Approval + Electrical Contractor Licence.",
            realLifeTips = listOf(
                "Sign fixed-price silicon & component contracts to protect against commodity spikes.",
                "Government infra capex booms strongly boost solar installation demand.",
                "Commissioning more MW capacity generates steady long-term power revenue."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. EPC Team", "Certified Solar Engineers", "Build a licensed engineering team for factory rooftops and residential subsidies."),
                BlueprintStep("2. Bulk Panels", "Tier-1 Module Supply", "Lock in wholesale solar panel supply contracts to protect project margins."),
                BlueprintStep("3. Grid PPAs", "Recurring Power Sales", "Install captive solar plants earning steady monthly electricity revenue."),
                BlueprintStep("4. Carbon Credits", "Green ESG Bonus", "Monetize verified clean-energy credits with large corporate buyers.")
            )
        ),
        BusinessTemplate(
            id = "ev_manufacturing",
            name = "VayuMotors EV & Auto Plant",
            sector = "EV Manufacturing & Mobility",
            isStarter = false,
            setupCost = 2_600_000L,
            baseDailyCustomers = 16,
            basePrice = 5_400,
            baseUnitCost = 3_250,
            gstRate = 0.05,
            weeklyRent = 32_000L,
            weeklyUtilities = 26_000L,
            weeklyMaintenance = 12_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 45,
            tagline = "Electric two-wheeler assembly, delivery EV cargo vans, and fast-charging station kits.",
            workingHours = "24×7 Automated Assembly Shifts",
            keyRawMaterials = "LFP lithium battery cells, BLDC hub motors, aluminum frames, and smart BMS controllers.",
            unitBreakdownNote = "40% Gross Margin • 5% Indian EV GST advantage & massive delivery-fleet demand.",
            requiredPermitsNote = "ARAI Vehicle Certification + Factory Licence + ISO 9001 + 5% EV GST.",
            realLifeTips = listOf(
                "India charges only 5% GST on electric vehicles—use that price edge to scale fast.",
                "Build factories in Tamil Nadu or Gujarat and sign lithium hedges to cut unit costs.",
                "Keep battery defect rates low to avoid expensive warranty replacement claims."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Assembly Line", "Modular EV Tooling", "Set up an efficient assembly plant for urban electric scooters and cargo vans."),
                BlueprintStep("2. Battery QC", "Tropical LFP Packs", "Test every battery pack rigorously for Indian summer heat and monsoon rain."),
                BlueprintStep("3. Dealer Network", "Showrooms & Fleets", "Sell direct to quick-commerce delivery fleets and regional dealerships."),
                BlueprintStep("4. Global Export", "Asia, Gulf & Europe", "Ship affordable Indian-made EVs into global hubs for strong FX earnings.")
            )
        ),
        BusinessTemplate(
            id = "boutique_hotel",
            name = "Coastal Crown Boutique Resort",
            sector = "Hotels, Resorts & Hospitality",
            isStarter = false,
            setupCost = 6_800_000L,
            baseDailyCustomers = 22,
            basePrice = 3_800,
            baseUnitCost = 1_520,
            gstRate = 0.12,
            weeklyRent = 68_000L,
            weeklyUtilities = 29_000L,
            weeklyMaintenance = 15_000L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 5,
            maxDailyCapacity = 52,
            tagline = "24-room coastal boutique hotel & banquet resort serving tourists, weddings, and corporate retreats.",
            workingHours = "24×7 Front Desk, Housekeeping & Dining",
            keyRawMaterials = "Housekeeping linens, in-house restaurant kitchen, pool upkeep, and OTA bookings.",
            unitBreakdownNote = "60% Room Margin • 12% Hotel GST slab; huge revenue spikes in Festive & Winter seasons.",
            requiredPermitsNote = "Tourism Dept Registration + FSSAI Kitchen + Fire NOC + 12% Hotel GST.",
            realLifeTips = listOf(
                "Occupancy rate drives profit—most hotel costs are fixed whether rooms are full or empty.",
                "Raise room prices 10–15% during Festive Peak and Winter wedding seasons.",
                "Book corporate offsites and wedding banquets to keep weekday rooms busy."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.080,
            blueprint = listOf(
                BlueprintStep("1. Property Setup", "24 Premium Rooms", "Lease and furnish a scenic coastal or business hotel with banquet space."),
                BlueprintStep("2. High Ratings", "4.5★ Guest Experience", "Deliver spotless rooms and great local dining to earn top travel reviews."),
                BlueprintStep("3. Direct Bookings", "Cut OTA Commissions", "Drive repeat wedding and corporate bookings directly to save 15% portal fees."),
                BlueprintStep("4. Resort Chain", "Pan-India Hospitality", "Expand into Goa, Kerala, Bengaluru, and heritage destinations.")
            )
        ),

        // ============================================================
        // TIER 4 — LARGE CONGLOMERATE & NATIONAL INFRASTRUCTURE
        // ============================================================
        BusinessTemplate(
            id = "cloud_ai_datacenter",
            name = "BharatCloud AI & Data Centers",
            sector = "Cloud Computing & AI Infrastructure",
            isStarter = false,
            setupCost = 14_500_000L,
            baseDailyCustomers = 24,
            basePrice = 12_000,
            baseUnitCost = 6_100,
            gstRate = 0.18,
            weeklyRent = 95_000L,
            weeklyUtilities = 78_000L,
            weeklyMaintenance = 34_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 85,
            tagline = "Tier-4 sovereign cloud hosting, enterprise GPU clusters, and AI inference data centers.",
            workingHours = "24×7 Tier-4 Mission-Critical Uptime",
            keyRawMaterials = "Enterprise GPU server racks, precision liquid cooling, fiber links, and green power PPAs.",
            unitBreakdownNote = "49% Gross Margin • Massive enterprise contracts; requires high power & uptime.",
            requiredPermitsNote = "Tier-4 Data Center Cert + CERT-In Compliance + ISO 27001 + 18% GST.",
            realLifeTips = listOf(
                "Electricity & cooling are your biggest utility bill—install Solar Grid upgrades immediately.",
                "Keep Tier-4 uptime above 99.9% to avoid enterprise SLA outage rebates.",
                "Pair with Global Subsidiaries in Dubai, Singapore, London, and New York."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.005,
            blueprint = listOf(
                BlueprintStep("1. Server Hall", "Tier-4 GPU Clusters", "Deploy high-density AI compute racks in Bengaluru, Mumbai, or Hyderabad."),
                BlueprintStep("2. Sovereign Cloud", "Bank & Govt Hosting", "Host Indian banks, SaaS leaders, and public digital infrastructure securely."),
                BlueprintStep("3. Cooling & Power", "Green Power PPAs", "Cut energy PUE with liquid cooling and captive solar contracts."),
                BlueprintStep("4. Global Cloud", "World #1 Tech Engine", "Rent AI inference capacity worldwide to build a multi-crore conglomerate.")
            )
        ),
        BusinessTemplate(
            id = "hospital_diagnostics",
            name = "Sanjeevani Multi-Specialty Hospital",
            sector = "Healthcare, Hospitals & Diagnostics",
            isStarter = false,
            setupCost = 24_000_000L,
            baseDailyCustomers = 48,
            basePrice = 7_800,
            baseUnitCost = 4_450,
            gstRate = 0.0,
            weeklyRent = 135_000L,
            weeklyUtilities = 68_000L,
            weeklyMaintenance = 40_000L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 120,
            tagline = "35-bed multi-specialty hospital with 24×7 ICU, MRI/CT diagnostics, and surgical theatres.",
            workingHours = "24×7 Emergency, OPD, ICU & Diagnostic Labs",
            keyRawMaterials = "Medical consumables, diagnostic lab reagents, specialist doctor payouts, and oxygen/power backup.",
            unitBreakdownNote = "43% Gross Margin • 0% GST (Healthcare is GST-exempt in India!) • Recession-proof.",
            requiredPermitsNote = "Clinical Establishment Act + NABH Accreditation + Bio-Medical Waste & Radiation NOC.",
            realLifeTips = listOf(
                "Healthcare services in India carry 0% GST, letting you keep strong cash margins.",
                "Diagnostic labs (MRI/CT/Pathology) and high bed occupancy drive steady daily cash.",
                "Healthcare demand stays rock-solid even during recessions and market crashes."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Clinical Wing", "OPD, ICU & Diagnostics", "Commission modern diagnostic labs, modular OTs, and 35 inpatient beds."),
                BlueprintStep("2. Specialist Team", "Trusted Senior Doctors", "Partner with top cardiologists, orthopedics, and surgeons for high trust."),
                BlueprintStep("3. Cashless Desk", "Insurance & TPA Tie-Ups", "Integrate health insurance desks so families get smooth cashless care."),
                BlueprintStep("4. Hospital Chain", "Regional Healthcare Leader", "Expand diagnostic clinics and hospitals across South & West India.")
            )
        ),
        // ============================================================
        // TIER 5 — TECH, IT, AUTOMOBILE (CAR & BIKE), RECONSTRUCTION & MORE
        // ============================================================
        BusinessTemplate(
            id = "it_software_services",
            name = "BharatCode IT & Software Services",
            sector = "IT Services & Software Consulting",
            isStarter = true,
            setupCost = 95_000L,
            baseDailyCustomers = 12,
            basePrice = 420,
            baseUnitCost = 185,
            gstRate = 0.18,
            weeklyRent = 5_500L,
            weeklyUtilities = 2_200L,
            weeklyMaintenance = 900L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 46,
            tagline = "Custom web apps, ERP integration, mobile development, and global IT outsourcing desk.",
            workingHours = "09:30 AM – 08:30 PM (India + Global Client Timezones)",
            keyRawMaterials = "Developer workstations, cloud dev servers, GitHub/CI licenses, and specialist engineers.",
            unitBreakdownNote = "56% Gross Margin • 18% IT Services GST; earns more when USD/INR rises on export work.",
            requiredPermitsNote = "Udyam MSME + STPI / Export LUT + GSTIN (18% IT Services).",
            realLifeTips = listOf(
                "IT firms bill corporate clients on 15–30 day credit—watch pending bills closely.",
                "Rupee depreciation boosts overseas software export earnings.",
                "Lock in yearly AMC maintenance retainers for guaranteed monthly cash flow."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Dev Office", "Core Engineering Team", "Start with a compact IT studio building apps and ERP tools for Indian SMEs."),
                BlueprintStep("2. Global Projects", "US, UK & Gulf Outsourcing", "Win steady international software development contracts priced in dollars."),
                BlueprintStep("3. Annual AMC", "Recurring Support Income", "Sign yearly support & cloud maintenance contracts so income stays steady."),
                BlueprintStep("4. Tech Giant", "Scale Multi-City Campuses", "Expand into Bengaluru, Hyderabad, and Pune to compete with top IT majors.")
            )
        ),
        BusinessTemplate(
            id = "building_reconstruction",
            name = "Nirmaan Renovation & Reconstruction",
            sector = "Building Reconstruction & Interiors",
            isStarter = true,
            setupCost = 210_000L,
            baseDailyCustomers = 14,
            basePrice = 720,
            baseUnitCost = 415,
            gstRate = 0.18,
            weeklyRent = 6_500L,
            weeklyUtilities = 2_800L,
            weeklyMaintenance = 1_500L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 48,
            tagline = "Old-building reconstruction, house remodeling, waterproofing, modular kitchens, and commercial interiors.",
            workingHours = "08:00 AM – 06:30 PM (Site Civil Work & Design Studio)",
            keyRawMaterials = "Cement, TMT steel, tiles, waterproofing chemicals, plywood, paints, and mason crews.",
            unitBreakdownNote = "42% Gross Margin • 18% GST on cement, paints & reconstruction works contracts.",
            requiredPermitsNote = "Civil Contractor Registration + Municipal Permits + GSTIN (18% Works Contract).",
            realLifeTips = listOf(
                "Collect milestone advances (30% start, 40% mid-work, 30% handover) to stay cash-safe.",
                "Urban housing booms and low interest rates strongly increase renovation demand.",
                "Sign bulk cement & hardware supply contracts to protect against raw material spikes."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. Site Crew", "Masons, Carpenters & Architects", "Assemble reliable civil engineers and interior teams for turnkey home reconstruction."),
                BlueprintStep("2. Fixed Quotes", "Clear BOQ Estimates", "Price cement, steel, and finishing cleanly so project margins never slip."),
                BlueprintStep("3. Fast Handover", "45-Day Turnkey Remodels", "Finish homes and shops on schedule to win neighborhood word-of-mouth referrals."),
                BlueprintStep("4. Redevelopment", "Old Apartments & Shops", "Scale from home renovations into full building reconstruction projects.")
            )
        ),
        BusinessTemplate(
            id = "saas_tech_startup",
            name = "CloudPulse AI & SaaS Tech Studio",
            sector = "Tech Company, AI & Mobile Apps",
            isStarter = false,
            setupCost = 420_000L,
            baseDailyCustomers = 18,
            basePrice = 560,
            baseUnitCost = 185,
            gstRate = 0.18,
            weeklyRent = 10_000L,
            weeklyUtilities = 4_500L,
            weeklyMaintenance = 2_200L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 75,
            tagline = "Product-led Indian tech company building AI SaaS subscriptions, billing apps, and mobile games.",
            workingHours = "24×7 Automated App Store & Cloud Subscriptions",
            keyRawMaterials = "Cloud hosting, AI inference APIs, app-store fees, and product engineering sprints.",
            unitBreakdownNote = "67% High Software Margin • Recurring monthly subscriptions with fast global scale.",
            requiredPermitsNote = "Startup India DPIIT Recognition + Trademark/Copyright + GSTIN (18% SaaS).",
            realLifeTips = listOf(
                "Software scales globally without physical inventory—reinvest profits into R&D patents.",
                "Keep monthly subscriber churn low by shipping clean updates and fast support.",
                "AI & Tech disruption waves give this business a huge demand boost."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.020,
            blueprint = listOf(
                BlueprintStep("1. MVP Launch", "Solve One Real Problem", "Build a crisp AI workflow app or mobile game loved by Indian & global users."),
                BlueprintStep("2. Subscriptions", "Recurring Monthly ARR", "Convert free users into paid monthly plans via UPI AutoPay and cards."),
                BlueprintStep("3. Global Store", "Export Software Worldwide", "Sell subscriptions across India, US, Europe, and APAC with zero shipping cost."),
                BlueprintStep("4. Unicorn Path", "Patents & IPO Valuation", "Protect your product moat with patents and scale toward Mainboard IPO.")
            )
        ),
        BusinessTemplate(
            id = "auto_dealership_service",
            name = "DesiWheels Car & Bike Showroom",
            sector = "Car & Bike Dealership & Service",
            isStarter = false,
            setupCost = 1_250_000L,
            baseDailyCustomers = 26,
            basePrice = 1_450,
            baseUnitCost = 990,
            gstRate = 0.18,
            weeklyRent = 24_000L,
            weeklyUtilities = 8_500L,
            weeklyMaintenance = 5_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 10,
            maxDailyCapacity = 75,
            tagline = "Multi-brand car & bike dealership, certified used cars, spare parts, and express service bays.",
            workingHours = "09:00 AM – 08:00 PM (Showroom Sales & Service Workshop)",
            keyRawMaterials = "Vehicle inventory financing, OEM spare parts, synthetic oils, and diagnostic lifts.",
            unitBreakdownNote = "32% Blended Margin (Thin new-vehicle margin + high-margin servicing & spares) • 18% GST.",
            requiredPermitsNote = "RTO Trade Certificate + Pollution Control Consent + GSTIN (18% Parts & Service).",
            realLifeTips = listOf(
                "Real dealership profits come from periodic servicing, spare parts, and insurance renewals.",
                "Dasara, Diwali, and Gudi Padwa trigger massive spikes in car and bike deliveries.",
                "Add express service bays in Sector Ops to earn steady cash every week."
            ),
            equipmentDepreciationRate = 0.004,
            platformFeeRate = 0.012,
            blueprint = listOf(
                BlueprintStep("1. Highway Frontage", "Showroom + Service Bays", "Lease a main-road showroom paired with a 6-bay car & two-wheeler service workshop."),
                BlueprintStep("2. Sales & Used Auto", "New + Certified Pre-Owned", "Offer exchange bonuses and bank auto loans to close showroom buyers fast."),
                BlueprintStep("3. Service Annuity", "Spares, Oils & AMC", "Bring every buyer back every 6 months for high-margin servicing and genuine spares."),
                BlueprintStep("4. Regional Chain", "Multi-City Auto Group", "Open showrooms across coastal and metro highways.")
            )
        ),
        BusinessTemplate(
            id = "gold_jewellery",
            name = "Suvarna Gold & Diamond Jewellers",
            sector = "Gold, Silver & Diamond Retail",
            isStarter = false,
            setupCost = 2_800_000L,
            baseDailyCustomers = 20,
            basePrice = 5_800,
            baseUnitCost = 4_420,
            gstRate = 0.03,
            weeklyRent = 35_000L,
            weeklyUtilities = 10_000L,
            weeklyMaintenance = 7_500L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 5,
            maxDailyCapacity = 62,
            tagline = "BIS-hallmarked 22K gold wedding showroom, diamond ornaments, and monthly gold savings schemes.",
            workingHours = "10:00 AM – 08:30 PM (Bridal & Festive Showroom)",
            keyRawMaterials = "22K BIS-hallmarked gold bullion, certified diamonds, karigar making charges, and vault security.",
            unitBreakdownNote = "24% Making + Studded Margin • Authentic 3% Indian Gold Jewellery GST!",
            requiredPermitsNote = "BIS Hallmark HUID Registration + Vault Security + 3% Special Gold GST.",
            realLifeTips = listOf(
                "India charges a special 3% GST on gold jewellery—keeping tax friction very low.",
                "Wedding seasons (Winter & Akshaya Tritiya/Diwali) drive giant ticket sizes.",
                "Diamond & bridal sets carry far higher margins than plain gold coins."
            ),
            equipmentDepreciationRate = 0.003,
            platformFeeRate = 0.010,
            blueprint = listOf(
                BlueprintStep("1. BIS Trust", "100% HUID Hallmarked Gold", "Win family trust with transparent karat-meter testing and BIS hallmarking."),
                BlueprintStep("2. Bridal Mix", "Gold + High-Margin Diamonds", "Balance 22K wedding gold with high-margin diamond and antique collections."),
                BlueprintStep("3. Monthly Schemes", "Advance Customer Cash", "Run 11-month gold saving plans so families commit bridal purchases early."),
                BlueprintStep("4. Heritage Chain", "South & West India Showrooms", "Expand flagship showrooms into major Tier-1 and Tier-2 wedding markets.")
            )
        ),
        BusinessTemplate(
            id = "bike_manufacturing",
            name = "Garuda Bikes & Two-Wheeler Plant",
            sector = "Motorcycles & Scooters Manufacturing",
            isStarter = false,
            setupCost = 4_800_000L,
            baseDailyCustomers = 22,
            basePrice = 4_600,
            baseUnitCost = 2_950,
            gstRate = 0.18,
            weeklyRent = 52_000L,
            weeklyUtilities = 34_000L,
            weeklyMaintenance = 18_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 68,
            tagline = "High-volume Indian commuter motorcycles (125cc–350cc), family scooters, and export two-wheelers.",
            workingHours = "24×7 Automated Engine & Chassis Assembly",
            keyRawMaterials = "Steel frames, fuel-injected engines, alloy wheels, tyres, and Tier-1 auto components.",
            unitBreakdownNote = "36% Gross Margin • 18% GST 2.0 rate for commuter bikes & scooters up to 350cc!",
            requiredPermitsNote = "ARAI Homologation + Factory Act + Pollution NOC + 18% Auto GST (≤350cc).",
            realLifeTips = listOf(
                "Under India's GST 2.0 reform, bikes up to 350cc dropped from 28% to 18% GST—huge demand boost!",
                "Sign fixed-price metal & component contracts to protect margins from commodity swings.",
                "Build plants in Tamil Nadu or Maharashtra to cut production cost per bike."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Mass Models", "110cc–350cc Commuters", "Launch reliable high-mileage bikes and family scooters suited for Indian roads."),
                BlueprintStep("2. Vendor Ecosystem", "Tier-1 Auto Parts", "Source tyres, brakes, and wiring locally to keep production costs lean."),
                BlueprintStep("3. Dealer Grid", "Pan-India Showrooms", "Ship bikes to dealers across Tier-1, Tier-2, and rural Indian districts."),
                BlueprintStep("4. Global Exports", "Africa, Latin America & Asia", "Export rugged Indian motorcycles worldwide for strong dollar earnings.")
            )
        ),
        BusinessTemplate(
            id = "infra_construction",
            name = "BharatBuild Construction & Towers",
            sector = "Construction, Apartments & Highways",
            isStarter = false,
            setupCost = 9_000_000L,
            baseDailyCustomers = 18,
            basePrice = 10_500,
            baseUnitCost = 6_500,
            gstRate = 0.18,
            weeklyRent = 78_000L,
            weeklyUtilities = 42_000L,
            weeklyMaintenance = 24_000L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 25,
            maxDailyCapacity = 58,
            tagline = "Large-scale residential apartments, commercial IT towers, highway EPC, and urban redevelopment.",
            workingHours = "07:00 AM – 07:00 PM (Multi-Site Heavy Construction)",
            keyRawMaterials = "Ready-mix concrete, TMT steel bars, cranes, earthmovers, cement, and structural engineers.",
            unitBreakdownNote = "38% Project Margin • 18% GST on cement & commercial construction; surges in housing & infra booms.",
            requiredPermitsNote = "RERA Project Registration + Class-1 PWD Contractor Licence + Environmental NOC.",
            realLifeTips = listOf(
                "Government infrastructure budgets and housing booms multiply construction profits.",
                "Keep healthy cash reserves—large construction projects have 25% milestone receivables.",
                "Use commodity procurement hedges to lock in steel and cement costs."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. RERA Projects", "Residential & Commercial", "Develop RERA-approved apartments, business parks, and urban redevelopment towers."),
                BlueprintStep("2. Heavy Fleet", "Cranes & RMC Batching", "Own concrete batching plants and cranes to cut contractor delays."),
                BlueprintStep("3. Public EPC", "Highways, Bridges & Metro", "Win high-margin state and national infrastructure construction contracts."),
                BlueprintStep("4. Mega Developer", "National Skyline Builder", "Deliver landmark projects across Bengaluru, Mumbai, Delhi NCR, and Hyderabad.")
            )
        ),
        BusinessTemplate(
            id = "cinema_media",
            name = "Navrang Multiplex & Film Studios",
            sector = "Cinema, Multiplex & Entertainment",
            isStarter = false,
            setupCost = 12_000_000L,
            baseDailyCustomers = 95,
            basePrice = 1_650,
            baseUnitCost = 790,
            gstRate = 0.18,
            weeklyRent = 125_000L,
            weeklyUtilities = 52_000L,
            weeklyMaintenance = 28_000L,
            spoilageRate = 0.02,
            defaultUdhaarPct = 5,
            maxDailyCapacity = 220,
            tagline = "Luxury Dolby Atmos multiplex cinema chain, high-margin gourmet F&B, and pan-India film distribution.",
            workingHours = "09:00 AM – 01:00 AM (4–5 Daily Shows + Weekend Blockbusters)",
            keyRawMaterials = "Film distributor revenue share, 4K laser projectors, gourmet popcorn/F&B, and mall leases.",
            unitBreakdownNote = "52% Blended Margin (Tickets + 75%-margin F&B & on-screen ads) • 18% GST.",
            requiredPermitsNote = "District Cinema Licence + Fire & Electrical Safety NOC + FSSAI F&B + GSTIN.",
            realLifeTips = listOf(
                "Popcorn, beverages, and pre-show ads generate the highest profit per moviegoer!",
                "Festive holidays and summer vacations pack weekend shows to 95%+ occupancy.",
                "Add IMAX/Dolby premium screens in Sector Ops to raise average ticket prices."
            ),
            equipmentDepreciationRate = 0.005,
            platformFeeRate = 0.045,
            blueprint = listOf(
                BlueprintStep("1. Mall Multiplex", "6–8 Dolby Screens", "Open a prime mall multiplex with recliner lounges and crystal-clear 4K laser projection."),
                BlueprintStep("2. Gourmet F&B", "High-Margin Concessions", "Design fast-service popcorn, coffee, and snack counters that double spend per guest."),
                BlueprintStep("3. Screen Ads", "Brand & Trailer Revenue", "Sell local and national cinema ad slots before every movie screening."),
                BlueprintStep("4. Film Studio", "Regional & Pan-India Hits", "Co-produce and distribute Kannada, Hindi, Tamil, and Telugu blockbusters.")
            )
        ),
        BusinessTemplate(
            id = "electronics_semicon",
            name = "IndiChip Electronics & Semicon Plant",
            sector = "Electronics, Phones & Semiconductors",
            isStarter = false,
            setupCost = 19_500_000L,
            baseDailyCustomers = 26,
            basePrice = 10_800,
            baseUnitCost = 6_350,
            gstRate = 0.18,
            weeklyRent = 128_000L,
            weeklyUtilities = 78_000L,
            weeklyMaintenance = 42_000L,
            spoilageRate = 0.01,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 85,
            tagline = "Make-in-India smartphone & smart TV assembly, SMT PCB fabrication, and OSAT chip packaging.",
            workingHours = "24×7 ISO Cleanroom Manufacturing Shifts",
            keyRawMaterials = "Silicon wafers, OLED display panels, SMT chips, lithium cells, and cleanroom power.",
            unitBreakdownNote = "41% Gross Margin • 18% GST (Phones, TVs & ACs under GST 2.0) + Export PLI tailwinds.",
            requiredPermitsNote = "BIS Electronics Certification + MeitY PLI / ISM Approval + ISO Cleanroom.",
            realLifeTips = listOf(
                "Cleanroom yield is everything—upgrade defect testing to keep scrap losses under 2%.",
                "Export booms and Tech Disruption waves dramatically lift electronics & chip orders.",
                "Sign fixed-price component hedges to cushion global chip & dollar swings."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. SMT Assembly", "Phones, PCBs & Wearables", "Launch automated surface-mount electronics lines for smartphones and smart appliances."),
                BlueprintStep("2. Cleanroom OSAT", "Chip Testing & Packaging", "Step into high-value semiconductor assembly and testing under India's chip mission."),
                BlueprintStep("3. Quality Yield", "98%+ Defect-Free Output", "Invest in optical inspection robotics to qualify for global OEM supply chains."),
                BlueprintStep("4. Global OEM", "Export Made-in-India Tech", "Supply devices and chips to domestic brands, EV makers, and international buyers.")
            )
        ),
        BusinessTemplate(
            id = "car_manufacturing",
            name = "Maharaja Motors Car & SUV Plant",
            sector = "Automobile & Car Manufacturing",
            isStarter = false,
            setupCost = 36_000_000L,
            baseDailyCustomers = 24,
            basePrice = 21_500,
            baseUnitCost = 12_900,
            gstRate = 0.18,
            weeklyRent = 210_000L,
            weeklyUtilities = 125_000L,
            weeklyMaintenance = 72_000L,
            spoilageRate = 0.0,
            defaultUdhaarPct = 20,
            maxDailyCapacity = 72,
            tagline = "Full-scale Indian automobile factory building hatchbacks, compact SUVs, and flagship hybrid/SUV cars.",
            workingHours = "24×7 Robotic Press, Paint & Final Assembly Plant",
            keyRawMaterials = "Automotive sheet steel, powertrains, alloy wheels, infotainment chips, and robotic paint lines.",
            unitBreakdownNote = "40% Gross Margin • 18% GST 2.0 on compact cars (<4m) & strong export volume (40% on luxury >4m SUVs).",
            requiredPermitsNote = "ARAI Crash & Emission Approval (BS6+) + Mega Factory Licence + Global Export IEC.",
            realLifeTips = listOf(
                "India's GST 2.0 cut small car GST to 18%, making mass-market Indian cars boom!",
                "Build supporting factories in Tamil Nadu, Gujarat, or Maharashtra to slash unit costs.",
                "Pair with Global Hubs to export Indian-engineered cars to Middle East, Africa, and Europe."
            ),
            equipmentDepreciationRate = 0.006,
            platformFeeRate = 0.008,
            blueprint = listOf(
                BlueprintStep("1. Mega Auto Plant", "Stamping, Weld & Paint", "Commission a modern robotic automotive plant for compact hatchbacks and SUVs."),
                BlueprintStep("2. 5-Star Safety", "Bharat NCAP Engineered", "Design safe, high-mileage Indian cars with strong after-sales spare networks."),
                BlueprintStep("3. Dealer Empire", "Nationwide Showrooms", "Deliver monthly wholesale car lots to dealerships across every Indian state."),
                BlueprintStep("4. Global Automaker", "World #1 Auto Conglomerate", "Export flagship SUVs globally to power your climb to World Rank #1.")
            )
        )
    )

    // 16 Businesses × 3 Product SKUs = 48 Authentic Indian Product Lines
    val businessProductSkus: Map<String, List<ProductSku>> = mapOf(
        "chai_tiffin_cafe" to listOf(
            ProductSku("sku_ct_chai", "Masala Chai & Filter Coffee", 35, 14, 0.45, 260),
            ProductSku("sku_ct_tiffin", "Udupi Idli-Vada & Dosa Plate", 85, 36, 0.35, 180),
            ProductSku("sku_ct_snack", "Bun Maska, Samosa & Mangalore Buns", 60, 25, 0.20, 200)
        ),
        "agency_growth" to listOf(
            ProductSku("sku_ag_ads", "Performance Ad Campaigns", 1_800, 620, 0.45, 140),
            ProductSku("sku_ag_design", "Brand & UI Design Retainer", 2_400, 800, 0.35, 120),
            ProductSku("sku_ag_seo", "SEO & Growth Analytics", 1_500, 480, 0.20, 120)
        ),
        "d2c_commerce" to listOf(
            ProductSku("sku_d2c_well", "Ayurvedic Wellness D2C Kit", 850, 420, 0.40, 140),
            ProductSku("sku_d2c_home", "Smart Home Accessories", 1_250, 680, 0.35, 120),
            ProductSku("sku_d2c_box", "Monthly Self-Care Box", 650, 310, 0.25, 160)
        ),
        "spice_cloud_kitchen" to listOf(
            ProductSku("sku_ck_biryani", "Signature Dum Biryani Bowl", 290, 110, 0.45, 180),
            ProductSku("sku_ck_thali", "Homestyle Executive Meal Thali", 250, 95, 0.35, 160),
            ProductSku("sku_ck_combo", "Late-Night Kebab & Roll Combo", 320, 125, 0.20, 140)
        ),
        "wealth_advisory" to listOf(
            ProductSku("sku_wa_algo", "SIP & Mutual Fund Portfolio Plan", 2_200, 450, 0.45, 160),
            ProductSku("sku_wa_hni", "HNI Equity & Tax Advisory", 3_500, 900, 0.35, 120),
            ProductSku("sku_wa_corp", "Corporate Treasury Desk", 4_800, 1_400, 0.20, 80)
        ),
        "logistics_tech" to listOf(
            ProductSku("sku_lt_exp", "Same-Day Intercity Parcel Load", 1_450, 680, 0.45, 150),
            ProductSku("sku_lt_cold", "Cold-Chain Pharma Transport", 2_100, 980, 0.30, 110),
            ProductSku("sku_lt_hub", "E-Commerce Last-Mile Delivery", 950, 440, 0.25, 170)
        ),
        "coaching_academy" to listOf(
            ProductSku("sku_ca_comp", "NEET / JEE Foundation Batch", 2_400, 750, 0.45, 150),
            ProductSku("sku_ca_govt", "Banking, SSC & UPSC Prep", 1_800, 560, 0.35, 140),
            ProductSku("sku_ca_code", "Full-Stack Coding & Tally Course", 2_900, 920, 0.20, 110)
        ),
        "supermarket_mart" to listOf(
            ProductSku("sku_sm_staple", "Rice, Atta, Dal & Cooking Oils", 340, 275, 0.45, 280),
            ProductSku("sku_sm_fmcg", "Packaged Snacks, Soaps & Home Care", 240, 185, 0.35, 260),
            ProductSku("sku_sm_dairy", "Fresh Dairy, Bakery & Frozen Goods", 190, 142, 0.20, 220)
        ),
        "pharmacy_store" to listOf(
            ProductSku("sku_ph_rx", "Prescription & Chronic Care Meds", 420, 335, 0.45, 220),
            ProductSku("sku_ph_gen", "Quality Generic Medicines", 280, 175, 0.35, 200),
            ProductSku("sku_ph_otc", "Supplements, Baby & First-Aid OTC", 360, 245, 0.20, 180)
        ),
        "fintech_payments" to listOf(
            ProductSku("sku_fp_upi", "Merchant UPI & Soundbox Plan", 2_800, 950, 0.45, 130),
            ProductSku("sku_fp_inv", "MSME Invoice Credit API", 3_600, 1_450, 0.35, 100),
            ProductSku("sku_fp_pay", "Enterprise Payroll Suite", 4_200, 1_600, 0.20, 85)
        ),
        "fitness_gym" to listOf(
            ProductSku("sku_fg_mem", "Monthly & Quarterly Gym Passes", 1_800, 380, 0.50, 180),
            ProductSku("sku_fg_pt", "Certified Personal Training Pack", 4_200, 1_350, 0.30, 100),
            ProductSku("sku_fg_grp", "Zumba, CrossFit & Nutrition Plan", 2_200, 520, 0.20, 120)
        ),
        "solar_energy" to listOf(
            ProductSku("sku_se_roof", "Industrial Rooftop Solar kW", 6_500, 3_400, 0.40, 120),
            ProductSku("sku_se_batt", "Grid-Scale Lithium Backup", 8_200, 4_500, 0.35, 100),
            ProductSku("sku_se_esg", "PM Surya Ghar Home Kit", 4_800, 2_200, 0.25, 140)
        ),
        "ev_manufacturing" to listOf(
            ProductSku("sku_ev_2w", "Electric 2-Wheeler Lot", 14_500, 8_200, 0.45, 80),
            ProductSku("sku_ev_van", "Commercial EV Cargo Van", 19_000, 11_400, 0.35, 65),
            ProductSku("sku_ev_chg", "Fast-Charging Station Kit", 12_000, 6_500, 0.20, 75)
        ),
        "boutique_hotel" to listOf(
            ProductSku("sku_bh_room", "Deluxe Sea-View & Executive Rooms", 4_200, 1_550, 0.50, 120),
            ProductSku("sku_bh_banq", "Wedding & Corporate Banquet Halls", 14_000, 5_600, 0.30, 60),
            ProductSku("sku_bh_dine", "Fine Dining, Spa & Coastal Tours", 2_800, 1_050, 0.20, 110)
        ),
        "cloud_ai_datacenter" to listOf(
            ProductSku("sku_ai_gpu", "GPU AI Inference Clusters", 28_000, 12_500, 0.45, 140),
            ProductSku("sku_ai_rack", "Enterprise Cloud Hosting Rack", 22_000, 9_800, 0.35, 130),
            ProductSku("sku_ai_vault", "Sovereign Data Security Vault", 34_000, 15_000, 0.20, 100)
        ),
        "hospital_diagnostics" to listOf(
            ProductSku("sku_hd_opd", "Specialist OPD & Health Checkups", 3_200, 1_500, 0.40, 180),
            ProductSku("sku_hd_diag", "MRI, CT Scan & Pathology Panels", 6_500, 3_100, 0.35, 140),
            ProductSku("sku_hd_surg", "Inpatient Ward, ICU & Surgery", 18_500, 9_800, 0.25, 90)
        ),
        "it_software_services" to listOf(
            ProductSku("sku_it_web", "Custom Web & Mobile App Sprints", 2_800, 1_150, 0.45, 130),
            ProductSku("sku_it_erp", "Enterprise ERP & Cloud Setup", 4_200, 1_750, 0.35, 100),
            ProductSku("sku_it_amc", "24×7 Managed IT & AMC Support", 2_100, 820, 0.20, 140)
        ),
        "building_reconstruction" to listOf(
            ProductSku("sku_br_home", "Full Home Remodeling & Civil Work", 4_800, 2_750, 0.45, 110),
            ProductSku("sku_br_int", "Modular Kitchen & Office Interiors", 6_200, 3_400, 0.35, 95),
            ProductSku("sku_br_wp", "Structural Repair & Waterproofing", 3_100, 1_650, 0.20, 125)
        ),
        "saas_tech_startup" to listOf(
            ProductSku("sku_sa_pro", "B2B AI SaaS Pro Subscription", 1_950, 580, 0.45, 180),
            ProductSku("sku_sa_app", "Mobile App & Game In-App Packs", 1_200, 360, 0.35, 220),
            ProductSku("sku_sa_ent", "Enterprise API & White-Label Plan", 5_400, 1_650, 0.20, 100)
        ),
        "auto_dealership_service" to listOf(
            ProductSku("sku_ad_sale", "New & Used Car/Bike Delivery", 9_500, 6_800, 0.40, 110),
            ProductSku("sku_ad_srv", "Periodic Service & Detailing Bay", 3_400, 1_650, 0.35, 150),
            ProductSku("sku_ad_prt", "OEM Spare Parts, Tyres & Insurance", 2_600, 1_450, 0.25, 170)
        ),
        "gold_jewellery" to listOf(
            ProductSku("sku_gj_22k", "22K BIS-Hallmarked Bridal Gold", 16_500, 13_400, 0.50, 100),
            ProductSku("sku_gj_dia", "Certified Diamond & Polki Sets", 24_000, 16_200, 0.30, 75),
            ProductSku("sku_gj_slv", "Silver Pooja Articles & Coins", 5_500, 4_100, 0.20, 140)
        ),
        "bike_manufacturing" to listOf(
            ProductSku("sku_bm_125", "125cc Commuter Motorcycle Lot", 14_000, 8_900, 0.45, 95),
            ProductSku("sku_bm_sct", "Family Automatic Scooter Lot", 12_500, 7_950, 0.35, 105),
            ProductSku("sku_bm_350", "350cc Highway Cruiser Bike Lot", 22_000, 13_500, 0.20, 70)
        ),
        "infra_construction" to listOf(
            ProductSku("sku_ic_apt", "Residential Apartment Tower Floors", 26_000, 16_200, 0.45, 90),
            ProductSku("sku_ic_com", "Commercial IT Park & Mall Builds", 32_000, 19_800, 0.35, 75),
            ProductSku("sku_ic_hwy", "Highway, Flyover & Civil EPC", 22_000, 13_600, 0.20, 85)
        ),
        "cinema_media" to listOf(
            ProductSku("sku_cm_tkt", "Dolby Atmos & Recliner Tickets", 1_400, 720, 0.45, 260),
            ProductSku("sku_cm_fnb", "Gourmet Popcorn, Nachos & Combos", 950, 260, 0.35, 300),
            ProductSku("sku_cm_ads", "Cinema Screen Ads & Distribution", 4_800, 1_850, 0.20, 120)
        ),
        "electronics_semicon" to listOf(
            ProductSku("sku_es_phn", "5G Smartphone & Tablet Batch", 18_500, 11_200, 0.45, 110),
            ProductSku("sku_es_tv", "4K Smart TV & Appliance PCB Lot", 14_500, 8_600, 0.35, 120),
            ProductSku("sku_es_chp", "OSAT Packaged IC & Auto Chips", 28_000, 15_500, 0.20, 90)
        ),
        "car_manufacturing" to listOf(
            ProductSku("sku_cm_hat", "Compact Hatchback (<4m) Dealer Lot", 32_000, 19_600, 0.45, 85),
            ProductSku("sku_cm_suv", "5-Star Compact & Mid-Size SUV Lot", 44_000, 26_200, 0.35, 75),
            ProductSku("sku_cm_exp", "Export Hybrid & Fleet Car Lot", 38_000, 22_400, 0.20, 70)
        )
    )

    val supplierPartners: List<SupplierPartner> = listOf(
        SupplierPartner(
            id = "sup_budget",
            name = "Budget Local Vendor",
            reliabilityPct = 82,
            costMultiplier = 0.92,
            description = "8% cheaper stock, but occasional delivery delays and complaints."
        ),
        SupplierPartner(
            id = "sup_std",
            name = "Standard National Distributor",
            reliabilityPct = 94,
            costMultiplier = 1.00,
            description = "Balanced wholesale pricing and reliable Indian delivery."
        ),
        SupplierPartner(
            id = "sup_prime",
            name = "ISO Prime Verified Partner",
            reliabilityPct = 99,
            costMultiplier = 1.06,
            description = "+6% cost, but 99% on-time delivery that boosts ratings and loyalty."
        )
    )

    // 16 Tailored Client Contracts (1 per business!)
    val contracts: List<SupplyContractTemplate> = listOf(
        SupplyContractTemplate("cnt_chai_campus", "Manipal Tech Campus Canteen", "Daily Faculty Chai & Breakfast Supply", "chai_tiffin_cafe", 4.05, 25, 14, 1_100L, 2_000L, 5_500L, 4),
        SupplyContractTemplate("cnt_agency_startup", "Bengaluru SaaS Accelerator", "Monthly Growth & Ad Retainer", "agency_growth", 4.10, 25, 14, 1_450L, 3_000L, 7_500L, 4),
        SupplyContractTemplate("cnt_d2c_retail", "Metro Corporate Gifting Portal", "Festive Wellness Box Supply", "d2c_commerce", 4.10, 35, 14, 2_200L, 6_000L, 12_000L, 5),
        SupplyContractTemplate("cnt_kitchen_office", "IT Park Corporate Lunch Desk", "Daily 150-Box Executive Lunch Meal Plan", "spice_cloud_kitchen", 4.10, 35, 14, 2_500L, 7_000L, 14_000L, 5),
        SupplyContractTemplate("cnt_wealth_family", "Deccan Family Office Group", "Quarterly Wealth & Tax Advisory", "wealth_advisory", 4.15, 35, 14, 2_800L, 7_500L, 15_000L, 6),
        SupplyContractTemplate("cnt_logistics_pharma", "South India Pharma Network", "Dedicated Cold-Chain Express Corridor", "logistics_tech", 4.20, 40, 21, 3_800L, 12_000L, 22_000L, 7),
        SupplyContractTemplate("cnt_coaching_school", "District PU College Alliance", "Weekend NEET/JEE Integrated Coaching", "coaching_academy", 4.15, 40, 21, 4_200L, 14_000L, 26_000L, 7),
        SupplyContractTemplate("cnt_mart_hostel", "University Hostel & Mess Group", "Bulk Weekly Grocery & Dairy Supply", "supermarket_mart", 4.15, 40, 21, 5_200L, 18_000L, 32_000L, 7),
        SupplyContractTemplate("cnt_pharma_clinic", "Coastal Polyclinic Network", "24×7 Clinic Medicine & Surgical Refill", "pharmacy_store", 4.20, 45, 21, 5_800L, 22_000L, 38_000L, 8),
        SupplyContractTemplate("cnt_fintech_bank", "National Cooperative Bank Union", "Enterprise UPI & Payroll Gateway SLA", "fintech_payments", 4.20, 50, 21, 9_500L, 38_000L, 65_000L, 9),
        SupplyContractTemplate("cnt_gym_corp", "Bengaluru IT Wellness Program", "Annual Employee Gym & Fitness Passes", "fitness_gym", 4.20, 45, 30, 6_500L, 25_000L, 48_000L, 8),
        SupplyContractTemplate("cnt_solar_itpark", "Electronic City Tech Parks", "25 MW Clean Solar PPA Contract", "solar_energy", 4.25, 55, 30, 16_500L, 85_000L, 140_000L, 10),
        SupplyContractTemplate("cnt_ev_fleet", "Pan-India Quick-Commerce Fleet", "2,500 Electric Delivery Fleet Order", "ev_manufacturing", 4.25, 65, 30, 32_000L, 190_000L, 290_000L, 12),
        SupplyContractTemplate("cnt_hotel_mice", "India Tech Summit Organizers", "Annual Executive Retreat & Banquet Booking", "boutique_hotel", 4.25, 60, 21, 28_000L, 120_000L, 210_000L, 11),
        SupplyContractTemplate("cnt_cloud_sovereign", "Bharat Digital Public Cloud Tender", "Sovereign AI GPU Cluster Hosting", "cloud_ai_datacenter", 4.30, 75, 30, 72_000L, 480_000L, 720_000L, 15),
        SupplyContractTemplate("cnt_hosp_tpa", "State Govt & Corporate Health Panel", "Cashless Multi-Specialty Care & Diagnostics", "hospital_diagnostics", 4.30, 75, 30, 88_000L, 550_000L, 850_000L, 16),
        SupplyContractTemplate("cnt_it_us_client", "Silicon Valley SaaS Partner", "Offshore Full-Stack Dev & Cloud SLA", "it_software_services", 4.10, 30, 14, 2_100L, 5_000L, 12_000L, 5),
        SupplyContractTemplate("cnt_recon_bank", "Coastal Bank Branch Rollout", "12-Branch Interior & Civil Reconstruction", "building_reconstruction", 4.10, 35, 21, 3_200L, 10_000L, 20_000L, 6),
        SupplyContractTemplate("cnt_saas_enterprise", "Pan-India Retail Tech Alliance", "5,000-Seat Annual AI SaaS Licence", "saas_tech_startup", 4.15, 40, 21, 5_400L, 16_000L, 35_000L, 7),
        SupplyContractTemplate("cnt_auto_dealer_fleet", "State Taxi & Corporate Fleet", "Annual Fleet Servicing & Spares AMC", "auto_dealership_service", 4.15, 45, 21, 8_200L, 30_000L, 52_000L, 8),
        SupplyContractTemplate("cnt_gold_corporate", "Festive Corporate Gold Coin Order", "BIS 22K Diwali Employee Gold Coins", "gold_jewellery", 4.20, 50, 14, 15_000L, 65_000L, 95_000L, 9),
        SupplyContractTemplate("cnt_bike_export", "East Africa Mobility Importers", "1,500 Commuter Motorcycle Export Order", "bike_manufacturing", 4.20, 55, 30, 26_000L, 140_000L, 220_000L, 11),
        SupplyContractTemplate("cnt_infra_metro", "Urban Smart-City Authority", "Elevated Corridor & Civic Reconstruction", "infra_construction", 4.25, 65, 30, 48_000L, 280_000L, 420_000L, 13),
        SupplyContractTemplate("cnt_cinema_studio", "Pan-India Blockbuster Studio", "Festive 12-City Theatrical Showcase", "cinema_media", 4.20, 55, 21, 52_000L, 220_000L, 360_000L, 12),
        SupplyContractTemplate("cnt_semicon_oem", "Global Smartphone & EV OEM", "Custom PCB & Semiconductor Chip Supply", "electronics_semicon", 4.30, 70, 30, 82_000L, 480_000L, 760_000L, 15),
        SupplyContractTemplate("cnt_car_export", "Gulf & Europe Auto Distributors", "2,000 Made-in-India Compact SUV Export", "car_manufacturing", 4.30, 75, 30, 125_000L, 750_000L, 1_200_000L, 18)
    )

    // 6 Franchise Deals (including legacy IDs preserved for backward compatibility!)
    val franchiseDeals: List<FranchisePartnerDeal> = listOf(
        FranchisePartnerDeal("fr_chai_express", "Mangaluru & Udupi Highway", "Udupi Chai & Darshini Kiosk Franchise", "chai_tiffin_cafe", 35_000L, 900L, 50),
        FranchisePartnerDeal("fr_agency_partner", "Pune & Ahmedabad", "Apex Digital Licensed Partner Office", "agency_growth", 45_000L, 1_100L, 52),
        FranchisePartnerDeal("fr_kitchen_cloud", "Bengaluru & Mysuru", "SpiceBox Cloud Kitchen Brand Franchise", "spice_cloud_kitchen", 75_000L, 1_650L, 55),
        FranchisePartnerDeal("fr_d2c_kiosk", "Kochi & Hyderabad", "Bharat D2C Flagship Experience Hub", "d2c_commerce", 85_000L, 1_850L, 58),
        FranchisePartnerDeal("fr_pharmacy_chain", "Hubballi & Belagavi", "Arogya 24×7 Franchise Medical Store", "pharmacy_store", 160_000L, 3_400L, 62),
        FranchisePartnerDeal("fr_logistics_hub", "Chennai & Kolkata", "SwiftRoute Regional Franchise Depot", "logistics_tech", 180_000L, 3_600L, 65),
        FranchisePartnerDeal("fr_recon_studio", "Mysuru & Mangaluru", "Nirmaan Renovation & Interior Studio Franchise", "building_reconstruction", 95_000L, 2_100L, 56),
        FranchisePartnerDeal("fr_auto_service", "Pune, Surat & Nashik", "DesiWheels Express Car & Bike Service Hub", "auto_dealership_service", 240_000L, 5_200L, 64)
    )

    val businessUpgrades: List<BusinessUpgrade> = listOf(
        BusinessUpgrade("upg_pos_billing", "Smart Billing & Cloud ERP Suite", 18_000L, "+12% Capacity & Speed", "Speeds up billing, invoicing, and daily order handling (+12% capacity)."),
        BusinessUpgrade("upg_whatsapp_crm", "WhatsApp Loyalty & Repeat Buyer CRM", 32_000L, "+14% Repeat Buyers", "Sends offers and refill reminders automatically (+14% customers)."),
        BusinessUpgrade("upg_solar_grid", "Rooftop Commercial Solar Power", 85_000L, "-25% Electricity Bills", "Cuts shop, AC, freezer, and server power bills by 25% across all businesses."),
        BusinessUpgrade("upg_cold_chain", "Cold Storage & Quality Control Tech", 125_000L, "-45% Waste & Spoilage", "Cuts food, grocery, medicine, and return losses by 45%."),
        BusinessUpgrade("upg_ai_autopilot", "AI Accounting & GST Auto-Pilot", 260_000L, "+15% GST Credit • -4 Stress", "Captures extra GST Input Credits and reduces founder stress every week.")
    )

    val patentCatalog: List<PatentTemplate> = listOf(
        PatentTemplate("pat_ai_ad_engine", "Neural Ad-Targeting & Conversion Engine", "Digital & D2C", 95_000L, 140_000L, 4, 6, 10, "Cuts ad waste and lifts buyer demand across digital & consumer brands."),
        PatentTemplate("pat_upi_switch", "Zero-Latency Sovereign UPI Switch IP", "FinTech & Advisory", 320_000L, 480_000L, 5, 7, 16, "High-speed payment settlement IP creating a strong competitive moat."),
        PatentTemplate("pat_perovskite_solar", "High-Yield Perovskite Solar Cell Patent", "Clean Energy", 900_000L, 1_350_000L, 6, 8, 22, "Higher-efficiency solar cells lowering energy costs and winning PPAs."),
        PatentTemplate("pat_solid_state_ev", "Tropical Solid-State EV Battery Patent", "EV & Mobility", 2_400_000L, 3_600_000L, 7, 10, 28, "Fast-charging heat-resistant EV battery IP slowing rivals and boosting exports."),
        PatentTemplate("pat_liquid_gpu", "Immersion Liquid-Cooled AI Cluster IP", "Cloud & AI", 6_500_000L, 9_500_000L, 9, 12, 35, "Hyperscale sovereign cloud cooling patent powering World #1 margins.")
    )
}
