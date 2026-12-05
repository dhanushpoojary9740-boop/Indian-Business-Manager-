const SAVE_KEY = "bharat_vyapar_pro_save_v1";

const Engine = {
  state: null,

  formatINR(amount) {
    const num = Math.round(Number(amount) || 0);
    const sign = num < 0 ? "-" : "";
    const abs = Math.abs(num);
    if (abs >= 10000000) {
      return `${sign}₹${(abs / 10000000).toFixed(2)} Cr`;
    }
    return `${sign}₹${abs.toLocaleString("en-IN")}`;
  },

  createNewGame({ playerName, cityName, companyName, startCash, startDebt, starterBizId }) {
    const starterBiz = GAME_DATA.businesses.find((b) => b.id === starterBizId) || GAME_DATA.businesses[0];
    const remainingCash = Math.max(2000, startCash - starterBiz.setupCost);

    this.state = {
      playerName: playerName.trim() || "Dhanush",
      cityName: cityName.trim() || "Brahmavara, Karnataka",
      companyName: companyName.trim() || "Coastal Bharat Enterprises",
      week: 1,
      year: 1,
      cash: remainingCash,
      udhaarReceivable: 0,
      totalDebt: startDebt,
      loanInterestRate: 0.11,
      economyIndex: 0,
      selectedBizId: starterBiz.id,
      ownedBusinesses: [
        this.createBusinessInstance(starterBiz)
      ],
      staff: {
        helper: 0,
        operator: 0,
        accountant: 0,
        sales_exec: 0,
        manager: 0
      },
      licenses: ["udyam"],
      rivals: GAME_DATA.rivals.map((r) => ({ ...r, acquired: false })),
      founder: {
        age: 27,
        health: 92,
        stress: 18,
        reputation: 55,
        personalAssetsValue: 0,
        assetsOwned: []
      },
      activeEvent: null,
      logs: [
        {
          type: "good",
          text: `Week 1: ${playerName} launched ${starterBiz.name} in ${cityName} with ${this.formatINR(starterBiz.setupCost)} setup investment. Liquid Bank Cash: ${this.formatINR(remainingCash)}.`
        }
      ]
    };

    this.recalculateWeeklyPreview();
    this.saveGame();
    return this.state;
  },

  createBusinessInstance(template) {
    return {
      id: template.id,
      level: 1,
      priceMultiplier: 1.0,
      qualityMultiplier: 1.0,
      weeklyMarketing: 500,
      udhaarPercent: template.defaultUdhaar,
      rating: 4.1,
      bulkStockDiscountWeeks: 0,
      lastPnL: null,
      lastCashBridge: null
    };
  },

  getTemplate(bizId) {
    return GAME_DATA.businesses.find((b) => b.id === bizId);
  },

  getOwnedBiz(bizId) {
    return this.state.ownedBusinesses.find((b) => b.id === bizId) || this.state.ownedBusinesses[0];
  },

  getEconomy() {
    return GAME_DATA.economies[this.state.economyIndex % GAME_DATA.economies.length];
  },

  getStaffBonuses() {
    const s = this.state.staff;
    let totalWages = 0;
    let totalCapacity = 0;
    let stressRelief = 0;
    let count = 0;

    GAME_DATA.staffRoles.forEach((role) => {
      const qty = s[role.id] || 0;
      count += qty;
      totalWages += qty * role.weeklyWage;
      totalCapacity += qty * role.capacityBonus;
      stressRelief += qty * role.stressReduction;
    });

    const demandBoost = (s.sales_exec || 0) * 0.12;
    const gstEfficiency = (s.accountant || 0) > 0 ? 0.15 : 0;

    return { totalWages, totalCapacity, stressRelief, count, demandBoost, gstEfficiency };
  },

  getComplianceScore() {
    let score = 25;
    this.state.licenses.forEach((licId) => {
      const lic = GAME_DATA.licenses.find((l) => l.id === licId);
      if (lic) score += lic.trustBonus;
    });
    return Math.min(100, score);
  },

  calculateBusinessWeek(bizInstance, applyRandomVariance = false) {
    const tpl = this.getTemplate(bizInstance.id);
    const econ = this.getEconomy();
    const staffBonus = this.getStaffBonuses();
    const bizCount = this.state.ownedBusinesses.length;

    // Effective selling price & unit COGS
    const sellingPrice = Math.round(tpl.basePrice * bizInstance.priceMultiplier);
    const bulkDiscount = bizInstance.bulkStockDiscountWeeks > 0 ? 0.9 : 1.0;
    const unitCost = Math.round(tpl.baseUnitCost * bizInstance.qualityMultiplier * econ.costMult * bulkDiscount);

    // Demand model: price elasticity + quality + marketing + udhaar + economy
    const priceFactor = Math.pow(1 / bizInstance.priceMultiplier, 1.35);
    const qualityFactor = 0.75 + (bizInstance.qualityMultiplier * 0.28);
    const marketingFactor = 1 + Math.min(0.45, Math.sqrt(bizInstance.weeklyMarketing / 2500) * 0.12);
    const udhaarFactor = 1 + (bizInstance.udhaarPercent / 100) * 0.25;
    const ratingFactor = 0.8 + (bizInstance.rating / 5) * 0.3;
    const variance = applyRandomVariance ? (0.93 + Math.random() * 0.15) : 1.0;

    const rawDailyDemand =
      tpl.baseDailyCustomers *
      (1 + (bizInstance.level - 1) * 0.35) *
      priceFactor *
      qualityFactor *
      marketingFactor *
      udhaarFactor *
      ratingFactor *
      econ.demandMult *
      (1 + staffBonus.demandBoost) *
      variance;

    const maxCap = Math.round(
      tpl.maxDailyCapacity * (1 + (bizInstance.level - 1) * 0.45) + Math.round(staffBonus.totalCapacity / bizCount)
    );

    const actualDailyCustomers = Math.max(4, Math.min(maxCap, Math.round(rawDailyDemand)));
    const weeklyUnits = actualDailyCustomers * 7;

    // Revenue Breakdown
    const grossSales = weeklyUnits * sellingPrice;
    const newUdhaarGiven = Math.round(grossSales * (bizInstance.udhaarPercent / 100));
    const cashUpiSales = grossSales - newUdhaarGiven;

    // Expenses Breakdown
    const cogs = weeklyUnits * unitCost;
    const spoilage = Math.round(cogs * tpl.spoilageRate * (bizInstance.qualityMultiplier > 1.15 ? 1.15 : 1.0));
    const grossProfit = grossSales - cogs - spoilage;
    const grossMarginPct = grossSales > 0 ? ((grossProfit / grossSales) * 100).toFixed(1) : "0.0";

    const rent = Math.round(tpl.weeklyRent * (1 + (bizInstance.level - 1) * 0.25));
    const utilities = Math.round(tpl.weeklyUtilities * (0.7 + 0.3 * (actualDailyCustomers / maxCap)) * econ.costMult);
    const maintenance = Math.round(tpl.weeklyMaintenance * (1 + (bizInstance.level - 1) * 0.2));
    const marketing = bizInstance.weeklyMarketing;
    const allocatedWages = Math.round(staffBonus.totalWages / bizCount);
    const allocatedInterest = Math.round((this.state.totalDebt * (this.state.loanInterestRate / 52)) / bizCount);

    // GST Calculation (Output GST - Input Tax Credit on COGS/Rent/Utilities)
    const outputGst = Math.round(grossSales * tpl.gstRate);
    const hasGstReg = this.state.licenses.includes("gst_reg");
    const rawItc = hasGstReg ? Math.round((cogs + utilities + maintenance) * tpl.gstRate * 0.85) : 0;
    const itcBonus = Math.round(rawItc * staffBonus.gstEfficiency);
    const netGstPayable = Math.max(0, outputGst - rawItc - itcBonus);

    const totalOperatingExpenses =
      cogs + spoilage + allocatedWages + rent + utilities + marketing + maintenance + allocatedInterest + netGstPayable;

    const netProfit = grossSales - totalOperatingExpenses;

    // Break-even weekly revenue calculation
    const fixedCosts = allocatedWages + rent + utilities + marketing + maintenance + allocatedInterest;
    const contributionMarginRatio = sellingPrice > 0 ? Math.max(0.1, (sellingPrice - unitCost) / sellingPrice) : 0.3;
    const breakEvenWeeklySales = Math.round(fixedCosts / contributionMarginRatio);

    return {
      tpl,
      sellingPrice,
      unitCost,
      actualDailyCustomers,
      maxCap,
      capacityPct: Math.min(100, Math.round((actualDailyCustomers / maxCap) * 100)),
      weeklyUnits,
      grossSales,
      cashUpiSales,
      newUdhaarGiven,
      cogs,
      spoilage,
      grossProfit,
      grossMarginPct,
      allocatedWages,
      rent,
      utilities,
      marketing,
      maintenance,
      allocatedInterest,
      outputGst,
      inputTaxCredit: rawItc + itcBonus,
      netGstPayable,
      totalOperatingExpenses,
      netProfit,
      breakEvenWeeklySales
    };
  },

  recalculateWeeklyPreview() {
    this.state.ownedBusinesses.forEach((biz) => {
      const calc = this.calculateBusinessWeek(biz, false);
      biz.lastPnL = calc;
      biz.lastCashBridge = {
        netProfit: calc.netProfit,
        lessNewUdhaar: -calc.newUdhaarGiven,
        udhaarCollected: 0,
        netCashImpact: calc.netProfit - calc.newUdhaarGiven
      };
    });
  },

  advanceWeek() {
    const s = this.state;
    const econ = this.getEconomy();
    let totalWeekProfit = 0;
    let totalCashChange = 0;
    let totalNewUdhaar = 0;

    // 1. Collect old Udhaar receivable (65% to 85% collected each week, minus small bad-debt risk)
    const collectionRate = this.state.staff.accountant > 0 ? 0.82 : 0.68;
    const badDebt = Math.round(s.udhaarReceivable * econ.creditRisk * 0.25);
    const collectedUdhaar = Math.round((s.udhaarReceivable - badDebt) * collectionRate);
    s.udhaarReceivable = Math.max(0, s.udhaarReceivable - collectedUdhaar - badDebt);

    // 2. Run each owned business
    s.ownedBusinesses.forEach((biz, idx) => {
      const calc = this.calculateBusinessWeek(biz, true);

      // Update rating smoothly based on quality & capacity strain
      const ratingShift =
        (biz.qualityMultiplier - 1.0) * 0.25 - (calc.capacityPct > 95 ? 0.05 : 0) + 0.01;
      biz.rating = Math.max(2.5, Math.min(5.0, Number((biz.rating + ratingShift).toFixed(2))));

      if (biz.bulkStockDiscountWeeks > 0) {
        biz.bulkStockDiscountWeeks -= 1;
      }

      const shareCollected = idx === 0 ? collectedUdhaar : 0;
      const netCashImpact = calc.netProfit - calc.newUdhaarGiven + shareCollected;

      biz.lastPnL = calc;
      biz.lastCashBridge = {
        netProfit: calc.netProfit,
        lessNewUdhaar: -calc.newUdhaarGiven,
        udhaarCollected: shareCollected,
        netCashImpact
      };

      totalWeekProfit += calc.netProfit;
      totalNewUdhaar += calc.newUdhaarGiven;
      totalCashChange += netCashImpact;
    });

    // 3. Personal living expense & founder stress/health
    const personalLivingCost = 2200 + Math.round(s.founder.personalAssetsValue * 0.002);
    totalCashChange -= personalLivingCost;

    s.cash += totalCashChange;
    s.udhaarReceivable += totalNewUdhaar;

    const staffBonus = this.getStaffBonuses();
    const netStressGain = Math.max(-6, (s.ownedBusinesses.length * 4) - Math.round(staffBonus.stressRelief / 3));
    s.founder.stress = Math.max(0, Math.min(100, s.founder.stress + netStressGain));
    if (s.founder.stress > 75) {
      s.founder.health = Math.max(30, s.founder.health - 3);
    }

    // 4. Advance calendar & economy cycles
    s.week += 1;
    if (s.week > 52) {
      s.week = 1;
      s.year += 1;
      s.founder.age += 1;
    }

    if (s.week % 6 === 0) {
      s.economyIndex = (s.economyIndex + 1) % GAME_DATA.economies.length;
      this.addLog("warn", `Economic Shift: Market entered "${this.getEconomy().name}" — ${this.getEconomy().desc}`);
    }

    // 5. Update AI Rivals
    s.rivals.forEach((r) => {
      if (!r.acquired) {
        r.netWorth = Math.round(r.netWorth * r.growthRate);
      }
    });

    // 6. Trigger random realistic business event (45% chance)
    if (!s.activeEvent && Math.random() < 0.45) {
      const evt = GAME_DATA.events[Math.floor(Math.random() * GAME_DATA.events.length)];
      s.activeEvent = evt;
    }

    // 7. Log weekly summary
    const summaryType = totalWeekProfit >= 0 ? "good" : "bad";
    this.addLog(
      summaryType,
      `Week ${s.week}, Yr ${s.year}: Net Business Profit ${this.formatINR(totalWeekProfit)} | Udhaar Collected +${this.formatINR(collectedUdhaar)} | Living Cost -${this.formatINR(personalLivingCost)} | Bank Cash: ${this.formatINR(s.cash)}.`
    );

    if (s.cash < 0) {
      const overdraftFee = Math.round(Math.abs(s.cash) * 0.03) + 500;
      s.cash -= overdraftFee;
      this.addLog("bad", `Overdraft Alert! Bank charged ${this.formatINR(overdraftFee)} penalty for negative cash balance.`);
    }

    this.saveGame();
    return { totalWeekProfit, totalCashChange, collectedUdhaar };
  },

  resolveEvent(choiceIndex) {
    const s = this.state;
    if (!s.activeEvent) return;
    const choice = s.activeEvent.choices[choiceIndex];
    if (!choice) return;

    s.cash += (choice.cashDelta || 0) + (choice.profitBoost || 0);
    s.udhaarReceivable += choice.udhaarDelta || 0;

    const biz = this.getOwnedBiz(s.selectedBizId);
    if (biz && choice.ratingDelta) {
      biz.rating = Math.max(2.5, Math.min(5.0, Number((biz.rating + choice.ratingDelta).toFixed(2))));
    }

    this.addLog("good", `Decision Taken: ${choice.log}`);
    s.activeEvent = null;
    this.saveGame();
  },

  collectUdhaarManually() {
    const s = this.state;
    if (s.udhaarReceivable <= 0) {
      return { ok: false, msg: "No pending customer Udhaar to collect right now." };
    }
    const recovered = Math.max(500, Math.round(s.udhaarReceivable * 0.45));
    const actual = Math.min(s.udhaarReceivable, recovered);
    s.udhaarReceivable -= actual;
    s.cash += actual;
    s.founder.stress = Math.min(100, s.founder.stress + 3);
    this.addLog("good", `Followed up with buyers and collected ${this.formatINR(actual)} pending Udhaar into bank cash.`);
    this.saveGame();
    return { ok: true, msg: `Collected ${this.formatINR(actual)} in cash/UPI!` };
  },

  upgradeBusinessCapacity(bizId) {
    const biz = this.getOwnedBiz(bizId);
    const tpl = this.getTemplate(biz.id);
    const upgradeCost = Math.round(tpl.setupCost * 0.65 * biz.level);

    if (this.state.cash < upgradeCost) {
      return { ok: false, msg: `Need ${this.formatINR(upgradeCost)} cash to upgrade.` };
    }

    this.state.cash -= upgradeCost;
    biz.level += 1;
    this.recalculateWeeklyPreview();
    this.addLog("good", `Upgraded ${tpl.name} to Level ${biz.level} for ${this.formatINR(upgradeCost)} (+45% customer capacity).`);
    this.saveGame();
    return { ok: true, msg: `${tpl.name} upgraded to Level ${biz.level}!` };
  },

  buyBulkStock(bizId) {
    const biz = this.getOwnedBiz(bizId);
    const tpl = this.getTemplate(biz.id);
    const bulkCost = Math.round(tpl.baseUnitCost * tpl.baseDailyCustomers * 14);

    if (this.state.cash < bulkCost) {
      return { ok: false, msg: `Need ${this.formatINR(bulkCost)} cash for 3-week bulk inventory.` };
    }
    if (biz.bulkStockDiscountWeeks > 0) {
      return { ok: false, msg: "You already have active bulk stock discount!" };
    }

    this.state.cash -= bulkCost;
    biz.bulkStockDiscountWeeks = 3;
    this.recalculateWeeklyPreview();
    this.addLog("good", `Bought bulk raw materials for ${tpl.name} (${this.formatINR(bulkCost)}) — 10% lower COGS for 3 weeks!`);
    this.saveGame();
    return { ok: true, msg: "Bulk inventory stocked! 10% COGS discount active for 3 weeks." };
  },

  buyNewBusiness(bizId) {
    const tpl = this.getTemplate(bizId);
    if (!tpl) return { ok: false, msg: "Business not found." };
    if (this.state.ownedBusinesses.some((b) => b.id === bizId)) {
      return { ok: false, msg: "You already own this business!" };
    }
    if (this.state.cash < tpl.setupCost) {
      return { ok: false, msg: `Need ${this.formatINR(tpl.setupCost)} liquid cash to launch.` };
    }

    this.state.cash -= tpl.setupCost;
    this.state.ownedBusinesses.push(this.createBusinessInstance(tpl));
    this.state.selectedBizId = tpl.id;
    this.recalculateWeeklyPreview();
    this.addLog("good", `Expanded Empire! Launched ${tpl.name} for ${this.formatINR(tpl.setupCost)}.`);
    this.saveGame();
    return { ok: true, msg: `Launched ${tpl.name}!` };
  },

  hireStaff(roleId) {
    const role = GAME_DATA.staffRoles.find((r) => r.id === roleId);
    if (!role) return { ok: false, msg: "Invalid role." };
    if (this.state.cash < role.weeklyWage * 2) {
      return { ok: false, msg: `Keep at least 2 weeks' salary (${this.formatINR(role.weeklyWage * 2)}) in bank before hiring.` };
    }
    this.state.staff[roleId] = (this.state.staff[roleId] || 0) + 1;
    this.recalculateWeeklyPreview();
    this.addLog("good", `Hired 1 ${role.title} (${this.formatINR(role.weeklyWage)}/week).`);
    this.saveGame();
    return { ok: true, msg: `Hired ${role.title}!` };
  },

  fireStaff(roleId) {
    if ((this.state.staff[roleId] || 0) <= 0) return { ok: false, msg: "No staff in this role." };
    this.state.staff[roleId] -= 1;
    this.recalculateWeeklyPreview();
    this.addLog("warn", `Reduced headcount in ${roleId}.`);
    this.saveGame();
    return { ok: true, msg: "Staff member released." };
  },

  buyLicense(licId) {
    const lic = GAME_DATA.licenses.find((l) => l.id === licId);
    if (!lic || this.state.licenses.includes(licId)) return { ok: false, msg: "Already registered." };
    if (this.state.cash < lic.cost) return { ok: false, msg: `Need ${this.formatINR(lic.cost)} cash.` };

    this.state.cash -= lic.cost;
    this.state.licenses.push(licId);
    this.state.founder.reputation = Math.min(100, this.state.founder.reputation + 6);
    this.recalculateWeeklyPreview();
    this.addLog("good", `Obtained ${lic.name} (${this.formatINR(lic.cost)}).`);
    this.saveGame();
    return { ok: true, msg: `${lic.name} approved!` };
  },

  takeLoan(amount) {
    const maxLoan = Math.max(50000, Math.round(this.getNetWorth() * 1.4));
    if (this.state.totalDebt + amount > maxLoan) {
      return { ok: false, msg: `Bank credit limit is ${this.formatINR(maxLoan)} based on your Net Worth.` };
    }
    this.state.cash += amount;
    this.state.totalDebt += amount;
    this.recalculateWeeklyPreview();
    this.addLog("warn", `Disbursed Bank Loan of ${this.formatINR(amount)} @ 11% annual interest.`);
    this.saveGame();
    return { ok: true, msg: `Loan of ${this.formatINR(amount)} credited to your bank!` };
  },

  repayLoan(amount) {
    const pay = Math.min(amount, this.state.totalDebt, Math.max(0, this.state.cash));
    if (pay <= 0) return { ok: false, msg: "Insufficient cash or no active debt." };
    this.state.cash -= pay;
    this.state.totalDebt -= pay;
    this.recalculateWeeklyPreview();
    this.addLog("good", `Repaid ${this.formatINR(pay)} toward bank loan principal.`);
    this.saveGame();
    return { ok: true, msg: `Repaid ${this.formatINR(pay)} of loan!` };
  },

  acquireRival(index) {
    const rival = this.state.rivals[index];
    if (!rival || rival.acquired) return { ok: false, msg: "Unavailable." };
    const buyoutPrice = Math.round(rival.netWorth * 1.25);
    if (this.state.cash < buyoutPrice) {
      return { ok: false, msg: `Need ${this.formatINR(buyoutPrice)} cash for buyout.` };
    }
    this.state.cash -= buyoutPrice;
    rival.acquired = true;
    this.state.founder.personalAssetsValue += rival.netWorth;
    this.state.founder.reputation = Math.min(100, this.state.founder.reputation + 10);
    this.addLog("good", `MAJOR ACQUISITION: Bought out ${rival.name} for ${this.formatINR(buyoutPrice)}!`);
    this.saveGame();
    return { ok: true, msg: `Acquired ${rival.name}!` };
  },

  founderAction(type) {
    const s = this.state;
    if (type === "rest") {
      if (s.cash < 3000) return { ok: false, msg: "Need ₹3,000 for a weekend getaway." };
      s.cash -= 3000;
      s.founder.stress = Math.max(0, s.founder.stress - 25);
      s.founder.health = Math.min(100, s.founder.health + 10);
      this.addLog("good", "Took a short coastal break — stress reduced and health restored!");
      this.saveGame();
      return { ok: true, msg: "Stress -25, Health +10!" };
    }
    if (type === "invest_gold") {
      if (s.cash < 25000) return { ok: false, msg: "Need ₹25,000 cash." };
      s.cash -= 25000;
      s.founder.personalAssetsValue += 25000;
      s.founder.assetsOwned.push("Sovereign Gold / Index Portfolio (₹25k)");
      this.addLog("good", "Invested ₹25,000 into personal wealth portfolio.");
      this.saveGame();
      return { ok: true, msg: "Invested ₹25,000 in personal assets!" };
    }
    if (type === "buy_property") {
      if (s.cash < 500000) return { ok: false, msg: "Need ₹5,00,000 cash." };
      s.cash -= 500000;
      s.founder.personalAssetsValue += 520000;
      s.founder.assetsOwned.push(`Commercial Plot in ${s.cityName}`);
      this.addLog("good", `Purchased commercial real estate in ${s.cityName} for ₹5,00,000!`);
      this.saveGame();
      return { ok: true, msg: "Commercial plot added to personal wealth!" };
    }
    return { ok: false, msg: "Unknown action." };
  },

  getNetWorth() {
    if (!this.state) return 0;
    const bizAssetVal = this.state.ownedBusinesses.reduce((sum, b) => {
      const tpl = this.getTemplate(b.id);
      return sum + tpl.setupCost * b.level;
    }, 0);
    return (
      this.state.cash +
      this.state.udhaarReceivable +
      bizAssetVal +
      this.state.founder.personalAssetsValue -
      this.state.totalDebt
    );
  },

  getCurrentStage() {
    const nw = this.getNetWorth();
    let current = GAME_DATA.stages[0];
    for (const st of GAME_DATA.stages) {
      if (nw >= st.minNetWorth) current = st;
    }
    return current;
  },

  addLog(type, text) {
    this.state.logs.unshift({ type, text });
    if (this.state.logs.length > 40) this.state.logs.pop();
  },

  saveGame() {
    try {
      localStorage.setItem(SAVE_KEY, JSON.stringify(this.state));
    } catch (e) {
      console.warn("Save failed:", e);
    }
  },

  loadGame() {
    try {
      const raw = localStorage.getItem(SAVE_KEY);
      if (!raw) return false;
      this.state = JSON.parse(raw);
      return true;
    } catch (e) {
      return false;
    }
  }
};
