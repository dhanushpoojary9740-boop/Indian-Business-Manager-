package com.dhanush.bharatvyaparpro.engine

import com.dhanush.bharatvyaparpro.model.*
import kotlin.math.max
import kotlin.math.roundToLong

object ObligationScheduler {

    /**
     * Generates a unified chronological list of all upcoming scheduled cash inflows and outflows
     * across [horizonDays] (default 90 days) for forecasting and executive treasury calendars.
     */
    fun buildUpcomingObligations(state: GameState, horizonDays: Int = 90): List<ScheduledObligation> {
        val list = mutableListOf<ScheduledObligation>()
        val pnls = state.ownedBusinesses.map { biz ->
            biz.lastPnL ?: BusinessEngine.calculateBusinessWeek(state, biz, applyVariance = false)
        }
        val baseWeeklyCogs = pnls.sumOf { it.cogs + it.spoilage }
        val baseWeeklyGst = pnls.sumOf { it.netGstPayable }
        val baseWeeklyIncomeTax = pnls.sumOf { it.incomeTaxProvision }
        val baseWeeklyInterest = pnls.sumOf { it.allocatedInterest }
        val monthlyInsurance = BusinessEngine.getMonthlyInsurancePremium(state)
        val hasAccountant = (state.staffCounts["accountant"] ?: 0) > 0
        val arWeeklyRecovery = (state.udhaarReceivable * (if (hasAccountant) 0.45 else 0.30)).roundToLong()

        var simDebt = state.totalDebt

        for (offset in 1..horizonDays) {
            val futureDay = state.totalDays + offset.toLong()

            // 1. Scheduled GST Settlement (20th of every 30-day cycle)
            if (futureDay % 30L == 20L) {
                val gstDue = if (offset <= 30 && state.gstLiabilityPayable > 0L) {
                    state.gstLiabilityPayable + (baseWeeklyGst * 2.0).roundToLong()
                } else {
                    (baseWeeklyGst * 4.28).roundToLong()
                }
                if (gstDue > 0L) {
                    list.add(
                        ScheduledObligation(
                            id = "gst_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "GST SETTLEMENT",
                            title = "GSTR-3B Monthly Tax Remittance",
                            amount = gstDue,
                            direction = ObligationDirection.OUTFLOW
                        )
                    )
                }
            }

            // 2. Scheduled Income Tax & Debt Principal EMI (30th of every 30-day cycle)
            if (futureDay % 30L == 0L) {
                val incTaxDue = (baseWeeklyIncomeTax * 4.28).roundToLong()
                if (incTaxDue > 0L) {
                    list.add(
                        ScheduledObligation(
                            id = "tax_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "INCOME TAX",
                            title = "Corporate Advance Tax Installment",
                            amount = incTaxDue,
                            direction = ObligationDirection.OUTFLOW
                        )
                    )
                }
                if (simDebt > 0L) {
                    val principalDue = max(1_000L, (simDebt * 0.025).roundToLong()).coerceAtMost(simDebt)
                    simDebt -= principalDue
                    list.add(
                        ScheduledObligation(
                            id = "debt_prin_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "LOAN PRINCIPAL",
                            title = "Scheduled Bank EMI Principal Amortization",
                            amount = principalDue,
                            direction = ObligationDirection.OUTFLOW
                        )
                    )
                }
                if (monthlyInsurance > 0L) {
                    list.add(
                        ScheduledObligation(
                            id = "ins_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "INSURANCE",
                            title = "Corporate Insurance Premiums",
                            amount = monthlyInsurance,
                            direction = ObligationDirection.OUTFLOW
                        )
                    )
                }
            }

            // 3. Weekly Interest & A/R Collection Milestone (every 7 days)
            if (offset % 7 == 0) {
                if (baseWeeklyInterest > 0L) {
                    list.add(
                        ScheduledObligation(
                            id = "int_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "LOAN INTEREST",
                            title = "Weekly Debt Interest Servicing",
                            amount = baseWeeklyInterest,
                            direction = ObligationDirection.OUTFLOW
                        )
                    )
                }
                if (offset <= 28 && arWeeklyRecovery > 0L) {
                    list.add(
                        ScheduledObligation(
                            id = "ar_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "A/R COLLECTION",
                            title = "Scheduled B2B Invoice Settlement",
                            amount = arWeeklyRecovery / 2L,
                            direction = ObligationDirection.INFLOW
                        )
                    )
                }
            }

            // 4. Inventory & Factory Raw Material Replenishment (every 10 days)
            if (offset % 10 == 0 && baseWeeklyCogs > 0L) {
                val invCost = (baseWeeklyCogs * 0.08).roundToLong()
                list.add(
                    ScheduledObligation(
                        id = "inv_$futureDay",
                        dueDay = futureDay,
                        daysFromNow = offset,
                        category = "INVENTORY",
                        title = "Scheduled Inventory & Raw Material Replenishment",
                        amount = invCost,
                        direction = ObligationDirection.OUTFLOW
                    )
                )
            }

            // 5. Planned Factory / CapEx Investment Tranches
            if (offset % 30 == 0 && state.plannedCapexReserve > 0L) {
                list.add(
                    ScheduledObligation(
                        id = "capex_$futureDay",
                        dueDay = futureDay,
                        daysFromNow = offset,
                        category = "PLANNED CAPEX",
                        title = "Scheduled Factory / Capital Expenditure Tranche",
                        amount = state.plannedCapexReserve / 3L,
                        direction = ObligationDirection.OUTFLOW
                    )
                )
            }

            // 6. Expiring B2B Contract Completion Bonuses
            for (cnt in state.activeContracts) {
                if (offset == cnt.daysRemaining && cnt.completionBonus > 0L) {
                    list.add(
                        ScheduledObligation(
                            id = "cnt_${cnt.templateId}_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "B2B CONTRACT",
                            title = "Completion Bonus: ${cnt.clientName}",
                            amount = cnt.completionBonus,
                            direction = ObligationDirection.INFLOW
                        )
                    )
                }
            }

            // 7. International Trade Shipment Settlements
            for (tc in state.activeTradeContracts) {
                if (offset == tc.daysRemaining) {
                    list.add(
                        ScheduledObligation(
                            id = "tr_${tc.id}_$futureDay",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "INTL TRADE",
                            title = "${tc.direction} Settlement: ${tc.commodityLabel}",
                            amount = tc.expectedPayout,
                            direction = ObligationDirection.INFLOW
                        )
                    )
                }
            }

            // 8. Bank Fixed Deposit Maturities
            for (fd in state.fixedDeposits) {
                if (futureDay == fd.maturityDay) {
                    val remDays = max(0L, fd.maturityDay - state.totalDays)
                    val extraInt = ((fd.principal * fd.annualRate * remDays) / 365.0).roundToLong()
                    list.add(
                        ScheduledObligation(
                            id = "fd_${fd.id}",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "FD MATURITY",
                            title = "Maturing ${fd.label}",
                            amount = fd.principal + fd.weeklyInterestEarned + extraInt,
                            direction = ObligationDirection.INFLOW
                        )
                    )
                }
            }

            // 9. Supplier Credit Line Due Dates
            for (sc in state.activeSupplierCredits) {
                if (offset == sc.daysRemaining) {
                    list.add(
                        ScheduledObligation(
                            id = "sc_${sc.id}",
                            dueDay = futureDay,
                            daysFromNow = offset,
                            category = "SUPPLIER CREDIT",
                            title = "Trade Credit Due: ${sc.supplierName}",
                            amount = sc.principalOwed,
                            direction = ObligationDirection.OUTFLOW
                        )
                    )
                }
            }
        }

        return list.sortedBy { it.dueDay }
    }
}
