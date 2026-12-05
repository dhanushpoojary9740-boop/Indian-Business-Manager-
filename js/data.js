const GAME_DATA = {
  stages: [
    { minNetWorth: 0, title: "Stage 1: Street & Hometown Hustler" },
    { minNetWorth: 200000, title: "Stage 2: Established Town Merchant" },
    { minNetWorth: 1500000, title: "Stage 3: District Multi-Branch Owner" },
    { minNetWorth: 10000000, title: "Stage 4: State Industrialist & Brand" },
    { minNetWorth: 50000000, title: "Stage 5: National Conglomerate & IPO Tycoon" }
  ],

  economies: [
    { name: "Steady Growth", demandMult: 1.0, costMult: 1.0, creditRisk: 0.04, desc: "Normal local demand and stable wholesale prices." },
    { name: "Festive Season Boom", demandMult: 1.28, costMult: 1.05, creditRisk: 0.03, desc: "Dasara/Diwali rush! Footfall and orders surge across Karnataka." },
    { name: "Inflation Squeeze", demandMult: 0.94, costMult: 1.18, creditRisk: 0.07, desc: "Fuel and raw material prices are up; protect your margins." },
    { name: "Monsoon Slowdown", demandMult: 0.85, costMult: 1.02, creditRisk: 0.06, desc: "Heavy coastal rains reduce walk-in traffic; online/B2B holds better." },
    { name: "MSME Credit Expansion", demandMult: 1.14, costMult: 0.98, creditRisk: 0.04, desc: "Strong consumer spending and cheaper bank working capital." }
  ],

  businesses: [
    {
      id: "tiffin_cart",
      name: "Udupi Tiffin & Filter Coffee Cart",
      sector: "Street Food & Quick Service",
      starter: true,
      setupCost: 12000,
      baseDailyCustomers: 65,
      basePrice: 55,
      baseUnitCost: 22,
      gstRate: 0.05,
      weeklyRent: 1500,
      weeklyUtilities: 1200,
      weeklyMaintenance: 400,
      spoilageRate: 0.06,
      defaultUdhaar: 0,
      maxDailyCapacity: 110,
      tagline: "High-turnover morning idli-vada, buns, and filter coffee stall near the bus stand.",
      blueprint: [
        { step: "1. Procurement (5:00 AM)", title: "Mandi & Dairy Sourcing", desc: "Buy fresh rice, urad dal, coconut, milk, and Chikmagalur coffee powder daily at wholesale rates." },
        { step: "2. Kitchen Prep", title: "Batter & Chutney Batching", desc: "Steam idlis, fry vadas, and brew decoction. Leftover batter beyond 24 hrs creates spoilage loss." },
        { step: "3. Counter Sales", title: "Morning & Evening Rush", desc: "Serve office commuters, college students, and travelers with fast 3-minute token service." },
        { step: "4. Cash & GST Cycle", title: "Instant UPI & Cash Settlement", desc: "Almost 100% instant UPI/cash collection. 5% composition/restaurant GST applies on turnover." }
      ]
    },
    {
      id: "kirana_store",
      name: "Coastal Kirana & Provision Store",
      sector: "Daily Essentials Retail",
      starter: true,
      setupCost: 35000,
      baseDailyCustomers: 52,
      basePrice: 185,
      baseUnitCost: 142,
      gstRate: 0.05,
      weeklyRent: 3500,
      weeklyUtilities: 1100,
      weeklyMaintenance: 500,
      spoilageRate: 0.03,
      defaultUdhaar: 20,
      maxDailyCapacity: 95,
      tagline: "Neighborhood grocery store selling rice, oils, snacks, soaps, and household staples.",
      blueprint: [
        { step: "1. Procurement", title: "FMCG Distributors & APMC", desc: "Source grains, cooking oil, and branded FMCG packs from district distributors on 7-day credit." },
        { step: "2. Inventory & Display", title: "Shelf Rotation (FIFO)", desc: "Weigh loose staples, label MRP discounts, and clear near-expiry items before wastage." },
        { step: "3. Retail & Home Delivery", title: "Walk-In & Monthly Khata", desc: "Serve daily walk-ins plus regular neighborhood families buying monthly groceries on Udhaar." },
        { step: "4. Cash & GST Cycle", title: "Low Margin, High Volume", desc: "Thin 20–24% gross margins offset by repeat weekly orders and GST Input Tax Credit." }
      ]
    },
    {
      id: "digital_hub",
      name: "Digital Seva, Xerox & Mobile Hub",
      sector: "Services & Tech Accessories",
      starter: true,
      setupCost: 45000,
      baseDailyCustomers: 34,
      basePrice: 220,
      baseUnitCost: 75,
      gstRate: 0.18,
      weeklyRent: 4000,
      weeklyUtilities: 1600,
      weeklyMaintenance: 900,
      spoilageRate: 0.01,
      defaultUdhaar: 10,
      maxDailyCapacity: 65,
      tagline: "Printing, online applications, lamination, mobile chargers, tempered glass, and repairs.",
      blueprint: [
        { step: "1. Procurement", title: "Paper, Toner & Spares", desc: "Order A4 paper bundles, printer ink, and high-margin mobile accessories from Mangaluru/Bengaluru wholesalers." },
        { step: "2. Service Execution", title: "Fast Counter Processing", desc: "Handle student forms, documentation printouts, screen guards, and quick phone accessories." },
        { step: "3. Counter Sales", title: "High Gross Margin Mix", desc: "Services earn 65%+ margin while accessories boost average ticket size per customer." },
        { step: "4. Cash & GST Cycle", title: "18% GST & Instant UPI", desc: "Collect 18% GST on accessories/services and claim ITC on printer & wholesale accessory bills." }
      ]
    },
    {
      id: "cloud_kitchen",
      name: "Quick-Bite Cloud Kitchen & Delivery",
      sector: "Food Tech & Online Delivery",
      starter: true,
      setupCost: 60000,
      baseDailyCustomers: 42,
      basePrice: 260,
      baseUnitCost: 112,
      gstRate: 0.05,
      weeklyRent: 4500,
      weeklyUtilities: 2400,
      weeklyMaintenance: 1000,
      spoilageRate: 0.05,
      defaultUdhaar: 5,
      maxDailyCapacity: 85,
      tagline: "Delivery-first biryani, coastal snacks, and combo meals listed on Swiggy, Zomato & direct WhatsApp.",
      blueprint: [
        { step: "1. Procurement", title: "Meat, Spices & Packaging", desc: "Source fresh poultry, seafood, spices, and spill-proof delivery boxes every morning." },
        { step: "2. Kitchen Dispatch", title: "15-Minute Prep SLA", desc: "Cook orders upon app ping and pack with branded stickers to earn 4.5+ star delivery ratings." },
        { step: "3. Online Channels", title: "Aggregators + Direct Orders", desc: "Acquire customers via food apps, then convert repeat buyers to direct WhatsApp orders to save commission." },
        { step: "4. Cash & GST Cycle", title: "Weekly App Payouts", desc: "Aggregator payouts settle every Wednesday after platform fees and 5% restaurant GST." }
      ]
    },
    {
      id: "areca_spice_unit",
      name: "Areca Nut & Spice Processing Unit",
      sector: "Agri-Processing & B2B Trade",
      starter: false,
      setupCost: 280000,
      baseDailyCustomers: 18,
      basePrice: 1850,
      baseUnitCost: 1240,
      gstRate: 0.05,
      weeklyRent: 9500,
      weeklyUtilities: 5200,
      weeklyMaintenance: 2500,
      spoilageRate: 0.02,
      defaultUdhaar: 30,
      maxDailyCapacity: 40,
      tagline: "Grade, dry, pack, and supply coastal Karnataka areca nut, black pepper, and cashews to traders.",
      blueprint: [
        { step: "1. Farm Gate Buying", title: "Direct Malnad & Coastal Growers", desc: "Procure raw supari, pepper, and cashews directly from local farmers and cooperative societies." },
        { step: "2. Grading & Drying", title: "Moisture Control & Sorting", desc: "Sort by size/grade, sun/machine dry to export moisture standards, and vacuum-pack in 25kg bags." },
        { step: "3. Wholesale B2B Sales", title: "Mandi & Interstate Buyers", desc: "Sell bulk lots to wholesale merchants in Mangaluru, Hubballi, Mumbai, and North India." },
        { step: "4. Cash & GST Cycle", title: "15–30 Day Trade Credit", desc: "Large invoice sizes with 30% B2B credit terms; working capital management is crucial." }
      ]
    },
    {
      id: "apparel_showroom",
      name: "Multi-Brand Apparel & Footwear Showroom",
      sector: "Branded Retail Showroom",
      starter: false,
      setupCost: 750000,
      baseDailyCustomers: 38,
      basePrice: 1450,
      baseUnitCost: 820,
      gstRate: 0.12,
      weeklyRent: 22000,
      weeklyUtilities: 6500,
      weeklyMaintenance: 3000,
      spoilageRate: 0.02,
      defaultUdhaar: 5,
      maxDailyCapacity: 80,
      tagline: "Air-conditioned main-road fashion showroom stocking ethnic wear, casuals, and footwear.",
      blueprint: [
        { step: "1. Sourcing", title: "Tiruppur, Surat & Mumbai Mills", desc: "Purchase seasonal garment lots and footwear directly from textile hubs for 43%+ gross margins." },
        { step: "2. Visual Merchandising", title: "Showroom Display & Billing", desc: "Barcode inventory, run festive combo discounts, and train floor staff to upsell accessories." },
        { step: "3. Retail Footfall", title: "Weekend & Wedding Shoppers", desc: "High weekend traffic and wedding-season bulk family purchases drive strong revenue spikes." },
        { step: "4. Cash & GST Cycle", title: "Card/UPI + 12% GST ITC", desc: "Instant card/UPI payments; claim full GST Input Tax Credit on textile and rent invoices." }
      ]
    },
    {
      id: "logistics_fleet",
      name: "Intercity Logistics & Mini-Truck Fleet",
      sector: "B2B Transport & Supply Chain",
      starter: false,
      setupCost: 2200000,
      baseDailyCustomers: 16,
      basePrice: 5400,
      baseUnitCost: 2650,
      gstRate: 0.12,
      weeklyRent: 18000,
      weeklyUtilities: 28000,
      weeklyMaintenance: 12000,
      spoilageRate: 0.0,
      defaultUdhaar: 35,
      maxDailyCapacity: 36,
      tagline: "Commercial pickup trucks & containers moving goods along NH-66 between Udupi, Mangaluru, Goa & Bengaluru.",
      blueprint: [
        { step: "1. Fleet & Fuel Prep", title: "Diesel, Fastag & Route Plan", desc: "Schedule preventive servicing, diesel cards, and return-load matching to avoid empty runs." },
        { step: "2. Dispatch & GPS Tracking", title: "On-Time Cargo Transit", desc: "Assign drivers to industrial, FMCG, and port cargo routes with live GPS delivery proof." },
        { step: "3. Corporate Contracts", title: "Recurring B2B Clients", desc: "Lock in monthly retainer contracts with factories, distributors, and e-commerce warehouses." },
        { step: "4. Cash & GST Cycle", title: "30-Day Corporate Billing", desc: "High ticket trips with 35% corporate invoice credit; diesel & maintenance discipline drives profit." }
      ]
    },
    {
      id: "fmcg_factory",
      name: "Bharat Consumer Foods & FMCG Factory",
      sector: "Large-Scale Manufacturing & IPO",
      starter: false,
      setupCost: 8500000,
      baseDailyCustomers: 45,
      basePrice: 12500,
      baseUnitCost: 6800,
      gstRate: 0.12,
      weeklyRent: 55000,
      weeklyUtilities: 48000,
      weeklyMaintenance: 24000,
      spoilageRate: 0.02,
      defaultUdhaar: 30,
      maxDailyCapacity: 110,
      tagline: "Automated packaged snacks, spices, and ready-to-cook food manufacturing supplying super-stockists across India.",
      blueprint: [
        { step: "1. Bulk Commodity Contracts", title: "Forward Raw Material Buying", desc: "Lock in multi-ton grain, oil, and packaging film contracts to stabilize factory unit costs." },
        { step: "2. Automated Production", title: "2-Shift Packaging Line", desc: "Run high-speed roasting, blending, nitrogen-flushed pouch packing, and FSSAI lab testing." },
        { step: "3. Distributor Network", title: "Super-Stockists & Modern Trade", desc: "Dispatch full truckloads to super-stockists, supermarkets, and export buyers nationwide." },
        { step: "4. Cash & GST Cycle", title: "Corporate Working Capital", desc: "High weekly cash generation, full GST ITC offset, and institutional valuation for Dalal Street IPO." }
      ]
    }
  ],

  staffRoles: [
    { id: "helper", title: "Shop / Kitchen Helper", weeklyWage: 2500, capacityBonus: 18, stressReduction: 4, desc: "Handles cleaning, packing, loading, and faster customer turnaround (+18 daily capacity)." },
    { id: "operator", title: "Skilled Cook / Technician / Driver", weeklyWage: 4500, capacityBonus: 28, stressReduction: 6, desc: "Improves service speed and quality consistency (+28 daily capacity)." },
    { id: "accountant", title: "Accountant & GST Compliance Clerk", weeklyWage: 5500, capacityBonus: 8, stressReduction: 8, desc: "Saves 15% on GST/wastage leaks and speeds up pending Udhaar recovery." },
    { id: "sales_exec", title: "B2B Sales & Marketing Executive", weeklyWage: 6000, capacityBonus: 20, stressReduction: 5, desc: "Brings +12% extra customer demand every week through local & B2B outreach." },
    { id: "manager", title: "Branch Operations Manager", weeklyWage: 9500, capacityBonus: 40, stressReduction: 14, desc: "Runs day-to-day operations independently (+40 daily capacity, major stress relief)." }
  ],

  licenses: [
    { id: "udyam", name: "Udyam MSME Registration", cost: 1500, trustBonus: 10, desc: "Official Govt of India MSME certificate. Unlocks lower bank loan interest and subsidies." },
    { id: "shop_act", name: "Karnataka Shops & Commercial Establishment License", cost: 3000, trustBonus: 12, desc: "Mandatory municipal labor & shop compliance; prevents local inspection fines." },
    { id: "fssai", name: "FSSAI Food Safety License", cost: 4500, trustBonus: 15, desc: "Required for food/agri businesses; boosts customer trust and Swiggy/Zomato onboarding." },
    { id: "gst_reg", name: "Regular GSTIN & E-Way Bill Setup", cost: 5000, trustBonus: 18, desc: "Allows B2B corporate billing and full Input Tax Credit (ITC) savings on purchases." },
    { id: "iso_noc", name: "Fire Safety, Pollution NOC & ISO 9001", cost: 25000, trustBonus: 25, desc: "Required for factories, showrooms, and fleet contracts; boosts valuation." }
  ],

  rivals: [
    { name: "Ramesh Pai (Pai Traders, Udupi)", style: "Conservative & Cash-Rich", netWorth: 450000, growthRate: 1.028 },
    { name: "Divya Hegde (Coastal Fresh Foods)", style: "Quality & Brand Focused", netWorth: 1200000, growthRate: 1.036 },
    { name: "Suresh Shetty (Shetty Logistics & Infra)", style: "Aggressive Debt Expansion", netWorth: 3800000, growthRate: 1.044 },
    { name: "Vikram Kamath (Kaveri Retail Group)", style: "Multi-City Chain Builder", netWorth: 12500000, growthRate: 1.048 },
    { name: "Ananya Rao (Deccan Consumer Brands)", style: "FMCG & Export Specialist", netWorth: 42000000, growthRate: 1.052 }
  ],

  events: [
    {
      title: "Wholesale Supplier Offers Bulk Cash Discount",
      desc: "Your main raw material distributor in Mangaluru offers an immediate 12% discount if you pay cash upfront for this week's stock.",
      choices: [
        { label: "Pay Upfront (Save ₹2,500 on COGS)", cashDelta: -4000, profitBoost: 6500, ratingDelta: 0.1, log: "Negotiated bulk wholesale discount with supplier." },
        { label: "Stick to Normal Weekly Order", cashDelta: 0, profitBoost: 0, ratingDelta: 0, log: "Kept standard weekly supplier terms." }
      ]
    },
    {
      title: "Local College Fest / Temple Jatre Rush!",
      desc: "A major local event near your town is bringing thousands of visitors over the weekend.",
      choices: [
        { label: "Run Extra Shift & Stock Up (₹3,000 prep)", cashDelta: -3000, profitBoost: 11500, ratingDelta: 0.15, log: "Captured massive Jatre festival crowd with extra stock!" },
        { label: "Operate Normal Hours", cashDelta: 0, profitBoost: 3500, ratingDelta: 0, log: "Enjoyed modest festive footfall during regular hours." }
      ]
    },
    {
      title: "Municipal & GST Compliance Inspection",
      desc: "Local inspectors are checking trade licenses, hygiene, and GST billing records across commercial roads.",
      choices: [
        { label: "Present Clean Registers & Audit (₹1,500 CA fee)", cashDelta: -1500, profitBoost: 0, ratingDelta: 0.2, log: "Passed inspection cleanly with CA-verified GST records." },
        { label: "Ignore & Hope They Skip Your Shop", cashDelta: -6500, profitBoost: 0, ratingDelta: -0.2, log: "Fined ₹6,500 during municipal & billing inspection!" }
      ]
    },
    {
      title: "Regular B2B Buyer Requests Bulk Order on 15-Day Udhaar",
      desc: "A reputed local caterer/office wants a ₹18,000 bulk order immediately, payable next week.",
      choices: [
        { label: "Accept Order (Add ₹18,000 Udhaar)", cashDelta: -7000, udhaarDelta: 18000, profitBoost: 4000, ratingDelta: 0.1, log: "Dispatched ₹18,000 B2B credit order; receivable added to ledger." },
        { label: "Decline Credit — Cash Only", cashDelta: 0, profitBoost: 0, ratingDelta: -0.05, log: "Declined B2B credit order to protect liquid cash." }
      ]
    },
    {
      title: "Viral Local Instagram Reel Feature!",
      desc: "A coastal Karnataka food & business vlogger featured your business in a reel that crossed 1.2 lakh views.",
      choices: [
        { label: "Boost Reel & Offer 10% Promo (₹2,000)", cashDelta: -2000, profitBoost: 9500, ratingDelta: 0.25, log: "Viral Instagram reel brought a wave of new customers!" },
        { label: "Enjoy Free Organic Reach", cashDelta: 0, profitBoost: 5000, ratingDelta: 0.15, log: "Gained new walk-in customers from viral local reel." }
      ]
    },
    {
      title: "Power Fluctuation & Equipment Servicing",
      desc: "Voltage surges affected your refrigeration/machinery. Quick servicing will prevent breakdown during peak hours.",
      choices: [
        { label: "Call Technician & Install Stabilizer (₹3,500)", cashDelta: -3500, profitBoost: 1500, ratingDelta: 0.1, log: "Installed heavy-duty stabilizer; zero downtime!" },
        { label: "Delay Repair Until Next Month", cashDelta: 0, profitBoost: -4500, ratingDelta: -0.2, log: "Equipment slowdown cost you lost orders this week." }
      ]
    }
  ]
};
