package com.dhanush.bharatvyaparpro.data

import com.dhanush.bharatvyaparpro.model.BusinessEvent
import com.dhanush.bharatvyaparpro.model.EventChoice
import kotlin.random.Random

object EventCatalog {

    val events: List<BusinessEvent> = listOf(
        // 1. LOW CASH CRUNCH
        BusinessEvent(
            id = "sit_cash_01",
            category = "LIQUIDITY ALERT",
            sectorTag = "ALL",
            situationTag = "LOW_CASH",
            scalableMoney = false,
            title = "Tight Working Capital Alert at {COMPANY}!",
            description = "Liquid bank cash is running low ahead of payroll and vendor dues. You can offer an early-pay discount to B2B clients or draw a short bridge credit.",
            choices = listOf(
                EventChoice("Offer 1-Day Fast Settlement Discount (+₹7,500 Cash)", cashDelta = 7_500L, ratingDelta = -0.04, cibilDelta = 3, logText = "Accelerated B2B receivables via early-settlement offer."),
                EventChoice("Arrange 7-Day Vendor Bridge Credit (+₹5,000 Cash, +2 Stress)", cashDelta = 5_000L, stressDelta = 2, logText = "Secured short-term vendor liquidity for {BIZ}.")
            )
        ),
        // 2. HIGH CASH SURPLUS
        BusinessEvent(
            id = "sit_surplus_01",
            category = "GROWTH DEAL",
            sectorTag = "ALL",
            situationTag = "HIGH_CASH_SURPLUS",
            title = "Prime Enterprise Showcase Opportunity in {CITY}!",
            description = "{COMPANY} holds strong cash reserves. Sponsoring a major business summit and digital campaign can bring high-ticket corporate clients.",
            choices = listOf(
                EventChoice("Sponsor Corporate Tech Summit (₹18,000 → +₹48,000)", cashDelta = -18_000L, profitBoost = 48_000L, reputationDelta = 5, logText = "Sponsored regional corporate summit in {CITY}; enterprise leads surged!"),
                EventChoice("Preserve Treasury Cash", logText = "Kept surplus treasury cash in corporate reserves.")
            )
        ),
        // 3. PROFIT STREAK
        BusinessEvent(
            id = "sit_streak_01",
            category = "MEDIA & BRAND",
            sectorTag = "ALL",
            situationTag = "PROFIT_STREAK",
            title = "National Business Daily Profiles {COMPANY}!",
            description = "Your strong profit streak caught the attention of financial journalists covering India's fastest-growing conglomerates.",
            choices = listOf(
                EventChoice("Publish Full Executive Case Study (₹3,000 → +₹14,000)", cashDelta = -3_000L, profitBoost = 14_000L, reputationDelta = 8, logText = "Featured in national business press; enterprise inquiries jumped!"),
                EventChoice("Release Brief Statement (+4 Rep)", reputationDelta = 4, logText = "Issued an executive comment to financial media.")
            )
        ),
        // 4. HIGH RECEIVABLES (A/R)
        BusinessEvent(
            id = "sit_udhaar_01",
            category = "A/R RECOVERY",
            sectorTag = "ALL",
            situationTag = "HIGH_UDHAAR",
            scalableMoney = false,
            title = "Overdue Corporate Invoices Piling Up!",
            description = "Too much of {COMPANY}'s working capital is tied up in unpaid B2B invoices (A/R). Deploy automated payment reminders or send your finance desk.",
            choices = listOf(
                EventChoice("Trigger Automated UPI/NEFT Invoice Links (+₹14,000 Cash)", cashDelta = 14_000L, udhaarDelta = -14_000L, cibilDelta = 3, logText = "Collected ₹14,000 overdue corporate receivables!"),
                EventChoice("Escalate Top Accounts Directly (+₹18,000, +4 Stress)", cashDelta = 18_000L, udhaarDelta = -18_000L, stressDelta = 4, cibilDelta = 4, logText = "Directly closed ₹18,000 in overdue B2B accounts.")
            )
        ),
        // 5. CAPACITY BOTTLENECK
        BusinessEvent(
            id = "sit_cap_01",
            category = "CAPACITY RUSH",
            sectorTag = "ALL",
            situationTag = "OVER_CAPACITY",
            title = "{BIZ} Operating Near 100% Capacity!",
            description = "Client demand at {BIZ} is outstripping your current delivery bandwidth. Adding cloud automation or overtime shifts can capture the overflow.",
            choices = listOf(
                EventChoice("Spin Up Overflow Delivery Pod (₹3,000 → +₹11,500)", cashDelta = -3_000L, profitBoost = 11_500L, ratingDelta = 0.14, stressDelta = 3, logText = "Captured overflow enterprise demand at {BIZ}!"),
                EventChoice("Keep Standard SLA Pace", profitBoost = 2_000L, ratingDelta = -0.06, logText = "Maintained normal bandwidth; minor client wait times occurred.")
            )
        ),
        // 6. RATING DIP
        BusinessEvent(
            id = "sit_rat_01",
            category = "QUALITY AUDIT",
            sectorTag = "ALL",
            situationTag = "LOW_RATING",
            title = "Enterprise Clients Flag SLA Delays at {BIZ}",
            description = "Your client satisfaction rating dipped below 4.0 stars. Investing in a rapid QA overhaul will restore trust and prevent churn.",
            choices = listOf(
                EventChoice("Run Rapid QA & Client Success Sprint (₹3,500)", cashDelta = -3_500L, ratingDelta = 0.34, reputationDelta = 4, logText = "Completed QA sprint at {BIZ}; client rating recovered sharply!"),
                EventChoice("Review Escalations Personally (+5 Stress)", ratingDelta = 0.18, stressDelta = 5, logText = "Personally resolved key client escalations.")
            )
        ),
        // 7. HIGH STRESS
        BusinessEvent(
            id = "sit_str_01",
            category = "EXECUTIVE HEALTH",
            sectorTag = "ALL",
            situationTag = "HIGH_STRESS",
            title = "Board Advises Executive Recovery Break",
            description = "Non-stop dealmaking has pushed your stress high. Stepping back for an executive retreat keeps strategic judgment razor-sharp.",
            choices = listOf(
                EventChoice("Take Executive Retreat & Delegate (₹2,500)", cashDelta = -2_500L, stressDelta = -22, logText = "Returned refreshed from executive retreat to lead {COMPANY}!"),
                EventChoice("Push Through Quarterly Close (+₹3,000, +6 Stress)", profitBoost = 3_000L, stressDelta = 6, logText = "Worked late nights through quarterly closing.")
            )
        ),
        // 8. DEBT & CIBIL
        BusinessEvent(
            id = "sit_debt_01",
            category = "CREDIT DESK",
            sectorTag = "ALL",
            situationTag = "HIGH_DEBT",
            title = "Corporate Banker Reviews Your Credit Rating",
            description = "Prepaying a goodwill tranche of debt now strengthens your CIBIL score and improves future refinancing terms.",
            choices = listOf(
                EventChoice("Prepay ₹10,000 Goodwill Principal (+12 CIBIL)", cashDelta = -10_000L, reputationDelta = 5, stressDelta = -3, cibilDelta = 12, logText = "Prepaid corporate debt tranche; CIBIL jumped +12 points!"),
                EventChoice("Hold Liquid Cash for Operations", logText = "Retained liquid reserves and paid standard EMI.")
            )
        ),
        BusinessEvent(
            id = "sit_cibil_01",
            category = "PRIME CREDIT",
            sectorTag = "ALL",
            situationTag = "HIGH_CIBIL",
            title = "780+ Prime CIBIL Unlocks Bank Fee Rebate!",
            description = "Because {COMPANY} holds a {CIBIL_SCORE} credit rating, your corporate bank refunds annual treasury & gateway fees.",
            choices = listOf(
                EventChoice("Claim Prime Corporate Rebate (+₹9,500, +5 CIBIL)", cashDelta = 9_500L, reputationDelta = 4, cibilDelta = 5, logText = "Received ₹9,500 Prime corporate banking rebate!"),
                EventChoice("Apply Credit Toward Rating Upgrade (+8 CIBIL)", cibilDelta = 8, reputationDelta = 3, logText = "Upgraded institutional credit profile.")
            )
        ),
        // 9. IPO LISTED
        BusinessEvent(
            id = "sit_ipo_01",
            category = "DALAL STREET",
            sectorTag = "ALL",
            situationTag = "IPO_LISTED",
            title = "Institutional Fund Managers Visit {COMPANY} HQ!",
            description = "Top mutual fund analysts from Mumbai are reviewing your quarterly growth and want an investor briefing.",
            choices = listOf(
                EventChoice("Host Earnings Call & Institutional Roadshow (₹15,000)", cashDelta = -15_000L, profitBoost = 58_000L, reputationDelta = 8, cibilDelta = 10, logText = "Institutional buying surged after investor roadshow!"),
                EventChoice("Publish Digital Quarterly Deck (+₹18,000)", profitBoost = 18_000L, reputationDelta = 3, logText = "Published clean quarterly investor briefing.")
            )
        ),
        // 10. MULTI-CITY & MACRO
        BusinessEvent(
            id = "sit_city_01",
            category = "REGIONAL SYNC",
            sectorTag = "ALL",
            situationTag = "MULTI_CITY",
            title = "Unify Operations Across {CITY_COUNT} Cities",
            description = "Operating across {CITY_COUNT} hubs including {TOP_CITY} lets you consolidate procurement and cut logistics costs.",
            choices = listOf(
                EventChoice("Launch Shared Intercity ERP Hub (₹9,000 → +₹26,000)", cashDelta = -9_000L, profitBoost = 26_000L, reputationDelta = 5, logText = "Unified multi-city procurement across {CITY} and {TOP_CITY}!"),
                EventChoice("Keep Regional Branches Independent", profitBoost = 4_000L, logText = "Maintained decentralized regional teams.")
            )
        ),
        BusinessEvent(
            id = "sit_fest_01",
            category = "FESTIVE BOOM",
            sectorTag = "ALL",
            situationTag = "FESTIVE_BOOM",
            title = "India Festive Quarter Spending Surge!",
            description = "Enterprise budgets and consumer spending are booming across {CITY}. Running a targeted promo campaign can capture huge volume.",
            choices = listOf(
                EventChoice("Launch Q3 Festive Campaign (₹4,000 → +₹16,500)", cashDelta = -4_000L, profitBoost = 16_500L, ratingDelta = 0.14, logText = "Festive enterprise campaign delivered record revenue at {BIZ}!"),
                EventChoice("Ride Organic Seasonal Demand", profitBoost = 5_500L, logText = "Captured strong organic Q3 demand.")
            )
        ),
        BusinessEvent(
            id = "sit_inf_01",
            category = "MACRO SHIFT",
            sectorTag = "ALL",
            situationTag = "INFLATION",
            title = "Vendor & Power Inflation Squeezes Margins",
            description = "Input prices and commercial power tariffs climbed this month. Repricing enterprise tiers protects EBITDA.",
            choices = listOf(
                EventChoice("Launch Value-Tier Bundles & Cut Waste (₹2,000 → +₹8,000)", cashDelta = -2_000L, profitBoost = 8_000L, ratingDelta = 0.08, logText = "Protected EBITDA margins through smart tier repricing!"),
                EventChoice("Absorb Cost Increase to Win Loyalty", profitBoost = -2_000L, ratingDelta = 0.12, logText = "Held pricing flat during inflation to strengthen client trust.")
            )
        ),
        // 11. GENERAL CORPORATE EVENTS
        BusinessEvent(
            id = "corp_legal_01",
            category = "LEGAL & IP",
            sectorTag = "ALL",
            title = "Competitor Disputes Your Brand Trademark!",
            description = "A rival firm claims your new campaign overlaps with their trademark. Retaining corporate counsel quickly shuts down the claim.",
            choices = listOf(
                EventChoice("Retain IP Legal Counsel & Defend Brand (₹5,000, +6 Rep)", cashDelta = -5_000L, profitBoost = 9_500L, reputationDelta = 6, logText = "Won brand trademark dispute cleanly; market respect grew!"),
                EventChoice("Settle Quietly Out of Court (-₹4,000)", cashDelta = -4_000L, logText = "Settled minor IP dispute out of court to avoid distractions.")
            )
        ),
        BusinessEvent(
            id = "corp_tender_01",
            category = "GOVT TENDER",
            sectorTag = "ALL",
            title = "State Digital Infrastructure Tender Opens!",
            description = "A Karnataka public-sector tender matches {BIZ}'s capabilities. Submitting a strong compliance bid can win a lucrative payout.",
            choices = listOf(
                EventChoice("Submit Bid & Compliance Bond (₹6,000 → +₹21,000)", cashDelta = -6_000L, profitBoost = 21_000L, reputationDelta = 7, cibilDelta = 5, logText = "Won state public-sector tender for {BIZ}!"),
                EventChoice("Focus on Private Enterprise Clients", profitBoost = 3_000L, logText = "Focused team capacity on private enterprise accounts.")
            )
        ),
        BusinessEvent(
            id = "corp_cyber_01",
            category = "CYBER SECURITY",
            sectorTag = "ALL",
            title = "Phishing Attempt Targets Corporate Treasury",
            description = "Attackers spoofed a vendor email requesting an urgent ₹18,000 wire transfer to a new bank account.",
            choices = listOf(
                EventChoice("Verify via Dual-Auth & Upgrade Firewall (₹1,500, +5 Rep)", cashDelta = -1_500L, reputationDelta = 5, cibilDelta = 4, logText = "Blocked treasury phishing attack and hardened corporate security!"),
                EventChoice("Ignore Alert (-₹15,000 Fraud Loss)", cashDelta = -15_000L, stressDelta = 8, logText = "Suffered ₹15,000 wire fraud from spoofed vendor invoice!")
            )
        ),
        BusinessEvent(
            id = "corp_talent_01",
            category = "TALENT WAR",
            sectorTag = "ALL",
            title = "Rival Conglomerate Attempts to Poach Senior Lead",
            description = "A competing firm offered a 25% raise to hire away your top operational performer at {BIZ}.",
            choices = listOf(
                EventChoice("Grant Retention Bonus & ESOPs (₹3,500, +Rating)", cashDelta = -3_500L, ratingDelta = 0.14, stressDelta = -5, logText = "Retained star lead with ESOPs; team morale stayed high!"),
                EventChoice("Let Them Leave & Hire Replacement", profitBoost = -2_500L, ratingDelta = -0.10, stressDelta = 6, logText = "Experienced brief handover dip after senior exit.")
            )
        ),
        BusinessEvent(
            id = "corp_gst_01",
            category = "GST & AUDIT",
            sectorTag = "ALL",
            title = "Vendor GSTR-1 Delay Freezes ₹4,800 Input Credit",
            description = "A key vendor filed their GST return late, temporarily pausing ₹4,800 of your Input Tax Credit.",
            choices = listOf(
                EventChoice("Have CA Reconcile GSTR-2B Immediately (₹1,500 → +₹6,000)", cashDelta = -1_500L, profitBoost = 6_000L, cibilDelta = 4, logText = "Reconciled GSTR-2B mismatch and recovered full GST ITC!"),
                EventChoice("Absorb Extra Tax Outflow (-₹4,800)", profitBoost = -4_800L, logText = "Paid extra GST cash due to vendor filing lag.")
            )
        ),
        BusinessEvent(
            id = "corp_b2b_01",
            category = "ENTERPRISE DEAL",
            sectorTag = "ALL",
            title = "Fortune-500 India GCC Requests Pilot Program",
            description = "A Global Capability Center in Bengaluru wants {BIZ} to run a 14-day enterprise pilot with fast-track payout.",
            choices = listOf(
                EventChoice("Execute Express Enterprise Pilot (₹5,000 → +₹17,500)", cashDelta = -5_000L, profitBoost = 17_500L, ratingDelta = 0.18, reputationDelta = 6, logText = "Delivered GCC enterprise pilot ahead of schedule!"),
                EventChoice("Stick to Standard Pipeline", profitBoost = 2_500L, logText = "Kept team focused on existing client accounts.")
            )
        )
    )

    fun pickContextualEvent(
        ownedBizIds: List<String>,
        netWorth: Long,
        activeSituations: Set<String>,
        recentTitles: List<String>
    ): Pair<BusinessEvent, String> {
        val situationMatches = events.filter { evt ->
            evt.situationTag != "ANY" &&
                evt.situationTag in activeSituations &&
                evt.minNetWorth <= netWorth &&
                evt.title !in recentTitles
        }
        if (situationMatches.isNotEmpty() && Random.nextDouble() < 0.72) {
            val chosen = situationMatches.random()
            val label = when (chosen.situationTag) {
                "LOW_CASH" -> "Triggered by Tight Liquidity"
                "HIGH_CASH_SURPLUS" -> "Triggered by Strong Cash Surplus"
                "PROFIT_STREAK" -> "Triggered by Profit Streak"
                "HIGH_UDHAAR" -> "Triggered by High Receivables (A/R)"
                "OVER_CAPACITY" -> "Triggered by Capacity Bottleneck"
                "LOW_RATING" -> "Triggered by Client SLA Dip"
                "HIGH_STRESS" -> "Triggered by Executive Workload"
                "HIGH_DEBT" -> "Triggered by Corporate Leverage"
                "HIGH_CIBIL" -> "Triggered by 780+ Prime CIBIL"
                "MULTI_CITY" -> "Triggered by Multi-City Network"
                "IPO_LISTED" -> "Triggered by Public Listing"
                "FESTIVE_BOOM" -> "Triggered by Festive Quarter"
                "INFLATION" -> "Triggered by Inflation Shift"
                else -> "Live Corporate Event"
            }
            return chosen to label
        }

        val eligible = events.filter { evt ->
            (evt.situationTag == "ANY" || evt.situationTag in activeSituations) &&
                evt.minNetWorth <= netWorth
        }
        val fresh = eligible.filterNot { it.title in recentTitles }
        val pool = fresh.ifEmpty { eligible.ifEmpty { events } }
        return pool.random() to "Live Corporate Event"
    }
}
