document.addEventListener("DOMContentLoaded", () => {
  let selectedStartCash = 15000;
  let selectedStartDebt = 0;
  let selectedStarterBiz = "tiffin_cart";

  const setupScreen = document.getElementById("setup-screen");
  const gameShell = document.getElementById("game-shell");
  const starterBizList = document.getElementById("starter-biz-list");
  const btnLoadExisting = document.getElementById("btn-load-existing");

  // Check existing save
  if (localStorage.getItem(SAVE_KEY)) {
    btnLoadExisting.classList.remove("hidden");
  }

  // Render starter businesses
  GAME_DATA.businesses
    .filter((b) => b.starter)
    .forEach((biz) => {
      const div = document.createElement("div");
      div.className = `starter-card ${biz.id === selectedStarterBiz ? "active" : ""}`;
      div.innerHTML = `
        <h4><span>${biz.name}</span><span>${Engine.formatINR(biz.setupCost)}</span></h4>
        <p>${biz.tagline}</p>
      `;
      div.addEventListener("click", () => {
        selectedStarterBiz = biz.id;
        document.querySelectorAll(".starter-card").forEach((c) => c.classList.remove("active"));
        div.classList.add("active");
      });
      starterBizList.appendChild(div);
    });

  // Capital selection buttons
  document.querySelectorAll(".cap-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".cap-btn").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      selectedStartCash = Number(btn.dataset.cash);
      selectedStartDebt = Number(btn.dataset.debt);
    });
  });

  // Start Game
  document.getElementById("btn-start-game").addEventListener("click", () => {
    const starter = GAME_DATA.businesses.find((b) => b.id === selectedStarterBiz);
    if (selectedStartCash < starter.setupCost) {
      showToast(`Selected business needs ${Engine.formatINR(starter.setupCost)}. Choose higher capital or Tiffin Cart!`);
      return;
    }
    Engine.createNewGame({
      playerName: document.getElementById("input-player-name").value,
      cityName: document.getElementById("input-city-name").value,
      companyName: document.getElementById("input-company-name").value,
      startCash: selectedStartCash,
      startDebt: selectedStartDebt,
      starterBizId: selectedStarterBiz
    });
    launchShell();
  });

  // Load Existing Save
  btnLoadExisting.addEventListener("click", () => {
    if (Engine.loadGame()) {
      launchShell();
      showToast("Saved business empire loaded!");
    }
  });

  function launchShell() {
    setupScreen.classList.add("hidden");
    gameShell.classList.remove("hidden");
    renderAll();
  }

  // Tab Navigation
  document.querySelectorAll(".nav-tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      document.querySelectorAll(".nav-tab").forEach((t) => t.classList.remove("active"));
      document.querySelectorAll(".tab-pane").forEach((p) => p.classList.remove("active"));
      tab.classList.add("active");
      document.getElementById(tab.dataset.tab).classList.add("active");
      renderAll();
    });
  });

  // Advance Week
  document.getElementById("btn-next-week").addEventListener("click", () => {
    if (Engine.state.activeEvent) {
      showToast("Please resolve the active business event banner above first!");
      return;
    }
    const res = Engine.advanceWeek();
    renderAll();
    showToast(`Week completed! Net Profit: ${Engine.formatINR(res.totalWeekProfit)}`);
  });

  // Manual Udhaar Follow Up
  document.getElementById("btn-collect-udhaar").addEventListener("click", () => {
    const res = Engine.collectUdhaarManually();
    showToast(res.msg);
    renderAll();
  });

  // Business Selector in Operations Tab
  document.getElementById("active-biz-select").addEventListener("change", (e) => {
    Engine.state.selectedBizId = e.target.value;
    renderAll();
  });

  // Sliders
  const sliderPrice = document.getElementById("slider-price");
  const sliderQuality = document.getElementById("slider-quality");
  const sliderMarketing = document.getElementById("slider-marketing");
  const sliderUdhaar = document.getElementById("slider-udhaar");

  sliderPrice.addEventListener("input", () => {
    const biz = Engine.getOwnedBiz(Engine.state.selectedBizId);
    biz.priceMultiplier = Number(sliderPrice.value) / 100;
    Engine.recalculateWeeklyPreview();
    Engine.saveGame();
    renderAll();
  });

  sliderQuality.addEventListener("input", () => {
    const biz = Engine.getOwnedBiz(Engine.state.selectedBizId);
    biz.qualityMultiplier = Number(sliderQuality.value) / 100;
    Engine.recalculateWeeklyPreview();
    Engine.saveGame();
    renderAll();
  });

  sliderMarketing.addEventListener("input", () => {
    const biz = Engine.getOwnedBiz(Engine.state.selectedBizId);
    biz.weeklyMarketing = Number(sliderMarketing.value);
    Engine.recalculateWeeklyPreview();
    Engine.saveGame();
    renderAll();
  });

  sliderUdhaar.addEventListener("input", () => {
    const biz = Engine.getOwnedBiz(Engine.state.selectedBizId);
    biz.udhaarPercent = Number(sliderUdhaar.value);
    Engine.recalculateWeeklyPreview();
    Engine.saveGame();
    renderAll();
  });

  document.getElementById("btn-upgrade-capacity").addEventListener("click", () => {
    const res = Engine.upgradeBusinessCapacity(Engine.state.selectedBizId);
    showToast(res.msg);
    renderAll();
  });

  document.getElementById("btn-restock-bulk").addEventListener("click", () => {
    const res = Engine.buyBulkStock(Engine.state.selectedBizId);
    showToast(res.msg);
    renderAll();
  });

  // Save Export / Import / Reset
  document.getElementById("btn-export-save").addEventListener("click", () => {
    const code = btoa(unescape(encodeURIComponent(JSON.stringify(Engine.state))));
    const box = document.getElementById("save-code-box");
    box.value = code;
    box.select();
    navigator.clipboard?.writeText(code);
    showToast("Save code copied to clipboard!");
  });

  document.getElementById("btn-import-save").addEventListener("click", () => {
    try {
      const code = document.getElementById("save-code-box").value.trim();
      const parsed = JSON.parse(decodeURIComponent(escape(atob(code))));
      Engine.state = parsed;
      Engine.saveGame();
      renderAll();
      showToast("Save code imported successfully!");
    } catch (e) {
      showToast("Invalid save code!");
    }
  });

  document.getElementById("btn-reset-game").addEventListener("click", () => {
    localStorage.removeItem(SAVE_KEY);
    location.reload();
  });

  function renderAll() {
    const s = Engine.state;
    if (!s) return;

    const activeBiz = Engine.getOwnedBiz(s.selectedBizId);
    const activeTpl = Engine.getTemplate(activeBiz.id);
    const pnl = activeBiz.lastPnL;

    // Total weekly profit across all owned businesses
    const totalProfitAll = s.ownedBusinesses.reduce((sum, b) => sum + (b.lastPnL ? b.lastPnL.netProfit : 0), 0);

    // HUD
    document.getElementById("hud-company").textContent = s.companyName;
    document.getElementById("hud-stage-badge").textContent = Engine.getCurrentStage().title;
    document.getElementById("hud-player").textContent = s.playerName;
    document.getElementById("hud-city").textContent = s.cityName;
    document.getElementById("hud-date").textContent = `Week ${s.week}, Year ${s.year}`;

    const cashEl = document.getElementById("hud-cash");
    cashEl.textContent = Engine.formatINR(s.cash);
    cashEl.className = `m-val ${s.cash >= 0 ? "cash-color" : "neg-color"}`;

    const profEl = document.getElementById("hud-profit");
    profEl.textContent = Engine.formatINR(totalProfitAll);
    profEl.className = `m-val ${totalProfitAll >= 0 ? "cash-color" : "neg-color"}`;

    document.getElementById("hud-udhaar").textContent = Engine.formatINR(s.udhaarReceivable);
    document.getElementById("hud-networth").textContent = Engine.formatINR(Engine.getNetWorth());
    document.getElementById("hud-economy").textContent = Engine.getEconomy().name;

    // Active Event Banner
    const eventBanner = document.getElementById("event-banner");
    if (s.activeEvent) {
      eventBanner.classList.remove("hidden");
      eventBanner.innerHTML = `
        <h3>Business Decision Required: ${s.activeEvent.title}</h3>
        <p>${s.activeEvent.desc}</p>
        <div class="event-choices">
          ${s.activeEvent.choices
            .map((c, idx) => `<button type="button" class="btn-primary btn-sm" data-choice="${idx}">${c.label}</button>`)
            .join("")}
        </div>
      `;
      eventBanner.querySelectorAll("button").forEach((btn) => {
        btn.addEventListener("click", () => {
          Engine.resolveEvent(Number(btn.dataset.choice));
          renderAll();
        });
      });
    } else {
      eventBanner.classList.add("hidden");
    }

    renderPnLTable(activeTpl, pnl);
    renderCashFlowBridge(activeBiz.lastCashBridge);
    renderActivityLog();
    renderOperationsTab(activeBiz, activeTpl, pnl);
    renderExpansionTab();
    renderStaffAndLicensesTab();
    renderFinanceAndRivalsTab();
    renderFounderTab();
  }

  function renderPnLTable(tpl, pnl) {
    document.getElementById("pnl-biz-name").textContent = `${tpl.name} (${pnl.weeklyUnits} units/orders)`;
    document.getElementById("pnl-table-container").innerHTML = `
      <table class="ledger-table">
        <thead>
          <tr>
            <th>Line Item (Weekly Statement)</th>
            <th class="num">Amount (₹)</th>
          </tr>
        </thead>
        <tbody>
          <tr class="ledger-section-row"><td colspan="2">A. REVENUE & SALES BREAKDOWN</td></tr>
          <tr><td>Cash & Instant UPI Sales</td><td class="num cash-color">${Engine.formatINR(pnl.cashUpiSales)}</td></tr>
          <tr><td>Credit / B2B Sales (Added to Udhaar)</td><td class="num warn-color">${Engine.formatINR(pnl.newUdhaarGiven)}</td></tr>
          <tr><td><strong>Total Gross Revenue (${pnl.weeklyUnits} orders @ ${Engine.formatINR(pnl.sellingPrice)})</strong></td><td class="num"><strong>${Engine.formatINR(pnl.grossSales)}</strong></td></tr>

          <tr class="ledger-section-row"><td colspan="2">B. DIRECT COST OF GOODS SOLD (COGS)</td></tr>
          <tr><td>Raw Materials / Stock Cost (${pnl.weeklyUnits} × ${Engine.formatINR(pnl.unitCost)})</td><td class="num">-${Engine.formatINR(pnl.cogs)}</td></tr>
          <tr><td>Spoilage, Wastage & Packaging Loss</td><td class="num">-${Engine.formatINR(pnl.spoilage)}</td></tr>
          <tr><td><strong>Gross Profit (Margin: ${pnl.grossMarginPct}%)</strong></td><td class="num"><strong>${Engine.formatINR(pnl.grossProfit)}</strong></td></tr>

          <tr class="ledger-section-row"><td colspan="2">C. OPERATING EXPENSES & GST</td></tr>
          <tr><td>Staff & Team Salaries</td><td class="num">-${Engine.formatINR(pnl.allocatedWages)}</td></tr>
          <tr><td>Shop / Factory Rent</td><td class="num">-${Engine.formatINR(pnl.rent)}</td></tr>
          <tr><td>Commercial Electricity, Gas & Fuel</td><td class="num">-${Engine.formatINR(pnl.utilities)}</td></tr>
          <tr><td>Local Marketing & Promotions</td><td class="num">-${Engine.formatINR(pnl.marketing)}</td></tr>
          <tr><td>Maintenance & Minor Repairs</td><td class="num">-${Engine.formatINR(pnl.maintenance)}</td></tr>
          <tr><td>Bank Loan Interest (Weekly Share)</td><td class="num">-${Engine.formatINR(pnl.allocatedInterest)}</td></tr>
          <tr><td>Net GST Outflow (Output ${Engine.formatINR(pnl.outputGst)} − ITC ${Engine.formatINR(pnl.inputTaxCredit)})</td><td class="num">-${Engine.formatINR(pnl.netGstPayable)}</td></tr>

          <tr class="ledger-total-row">
            <td>NET WEEKLY BUSINESS PROFIT</td>
            <td class="num ${pnl.netProfit >= 0 ? "cash-color" : "neg-color"}">${Engine.formatINR(pnl.netProfit)}</td>
          </tr>
        </tbody>
      </table>
    `;
  }

  function renderCashFlowBridge(bridge) {
    document.getElementById("cashflow-bridge-container").innerHTML = `
      <table class="ledger-table">
        <tbody>
          <tr><td>1. Accounting Net Profit (Active Business)</td><td class="num">${Engine.formatINR(bridge.netProfit)}</td></tr>
          <tr><td>2. Less: New Credit (Udhaar) Given to Buyers</td><td class="num warn-color">${Engine.formatINR(bridge.lessNewUdhaar)}</td></tr>
          <tr><td>3. Plus: Old Udhaar Collected into Bank</td><td class="num cash-color">+${Engine.formatINR(bridge.udhaarCollected)}</td></tr>
          <tr class="ledger-total-row">
            <td>NET BANK CASH FLOW FROM BUSINESS</td>
            <td class="num ${bridge.netCashImpact >= 0 ? "cash-color" : "neg-color"}">${Engine.formatINR(bridge.netCashImpact)}</td>
          </tr>
        </tbody>
      </table>
    `;
  }

  function renderActivityLog() {
    const logEl = document.getElementById("activity-log");
    logEl.innerHTML = Engine.state.logs
      .map((l) => `<div class="log-item ${l.type}">${l.text}</div>`)
      .join("");
  }

  function renderOperationsTab(biz, tpl, pnl) {
    document.getElementById("op-biz-title").textContent = `${tpl.name} (Level ${biz.level})`;
    document.getElementById("op-biz-tagline").textContent = tpl.tagline;
    document.getElementById("op-gst-badge").textContent = `GST Slab: ${(tpl.gstRate * 100).toFixed(0)}%`;

    // Populate business selector
    const sel = document.getElementById("active-biz-select");
    sel.innerHTML = Engine.state.ownedBusinesses
      .map((b) => {
        const t = Engine.getTemplate(b.id);
        return `<option value="${b.id}" ${b.id === biz.id ? "selected" : ""}>${t.name} (Lvl ${b.level})</option>`;
      })
      .join("");

    // 4-Step Blueprint
    document.getElementById("blueprint-steps").innerHTML = tpl.blueprint
      .map(
        (step) => `
        <div class="bp-step">
          <div class="bp-step-num">${step.step}</div>
          <h4>${step.title}</h4>
          <p>${step.desc}</p>
        </div>
      `
      )
      .join("");

    // Unit Economics
    document.getElementById("unit-economics-grid").innerHTML = `
      <div class="unit-box"><span>Daily Customers Served</span><strong>${pnl.actualDailyCustomers} / ${pnl.maxCap} (${pnl.capacityPct}%)</strong></div>
      <div class="unit-box"><span>Avg Selling Price</span><strong>${Engine.formatINR(pnl.sellingPrice)} / order</strong></div>
      <div class="unit-box"><span>Raw Material Cost / Unit</span><strong>${Engine.formatINR(pnl.unitCost)} / order</strong></div>
      <div class="unit-box"><span>Gross Margin %</span><strong class="cash-color">${pnl.grossMarginPct}%</strong></div>
      <div class="unit-box"><span>Break-Even Weekly Sales</span><strong class="gold-color">${Engine.formatINR(pnl.breakEvenWeeklySales)}</strong></div>
      <div class="unit-box"><span>Customer Rating</span><strong>★ ${biz.rating.toFixed(2)} / 5.00</strong></div>
      <div class="unit-box"><span>Bulk Stock Discount</span><strong>${biz.bulkStockDiscountWeeks > 0 ? `Active (${biz.bulkStockDiscountWeeks} wks left)` : "Standard Rate"}</strong></div>
      <div class="unit-box"><span>Sector</span><strong>${tpl.sector}</strong></div>
    `;

    // Sync sliders
    sliderPrice.value = Math.round(biz.priceMultiplier * 100);
    document.getElementById("val-price").textContent = `${Engine.formatINR(pnl.sellingPrice)} (${sliderPrice.value}%)`;

    sliderQuality.value = Math.round(biz.qualityMultiplier * 100);
    document.getElementById("val-quality").textContent = `${sliderQuality.value}%`;

    sliderMarketing.value = biz.weeklyMarketing;
    document.getElementById("val-marketing").textContent = `${Engine.formatINR(biz.weeklyMarketing)} / wk`;

    sliderUdhaar.value = biz.udhaarPercent;
    document.getElementById("val-udhaar").textContent = `${biz.udhaarPercent}% Credit Sales`;

    const upgradeCost = Math.round(tpl.setupCost * 0.65 * biz.level);
    document.getElementById("btn-upgrade-capacity").textContent = `Upgrade Capacity to Lvl ${biz.level + 1} (${Engine.formatINR(upgradeCost)})`;
  }

  function renderExpansionTab() {
    const container = document.getElementById("all-businesses-catalog");
    container.innerHTML = GAME_DATA.businesses
      .map((tpl) => {
        const owned = Engine.state.ownedBusinesses.find((b) => b.id === tpl.id);
        return `
          <div class="biz-catalog-card">
            <div class="card-header">
              <h3>${tpl.name}</h3>
              <span class="tag-pill ${owned ? "" : "gold"}">${owned ? `Owned (Lvl ${owned.level})` : Engine.formatINR(tpl.setupCost)}</span>
            </div>
            <p class="card-desc">${tpl.tagline}</p>
            <div class="biz-meta-row">
              <span class="meta-chip">Sector: ${tpl.sector}</span>
              <span class="meta-chip">Avg Ticket: ${Engine.formatINR(tpl.basePrice)}</span>
              <span class="meta-chip">Unit Cost: ${Engine.formatINR(tpl.baseUnitCost)}</span>
              <span class="meta-chip">GST: ${(tpl.gstRate * 100).toFixed(0)}%</span>
            </div>
            ${
              owned
                ? `<button type="button" class="btn-secondary btn-sm" data-manage="${tpl.id}">Manage Operations</button>`
                : `<button type="button" class="btn-primary btn-sm" data-buy="${tpl.id}">Launch Venture (${Engine.formatINR(tpl.setupCost)})</button>`
            }
          </div>
        `;
      })
      .join("");

    container.querySelectorAll("[data-buy]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const res = Engine.buyNewBusiness(btn.dataset.buy);
        showToast(res.msg);
        renderAll();
      });
    });

    container.querySelectorAll("[data-manage]").forEach((btn) => {
      btn.addEventListener("click", () => {
        Engine.state.selectedBizId = btn.dataset.manage;
        document.querySelector('[data-tab="tab-operations"]').click();
      });
    });
  }

  function renderStaffAndLicensesTab() {
    const bonus = Engine.getStaffBonuses();
    document.getElementById("staff-count-badge").textContent = `${bonus.count} Staff • ${Engine.formatINR(bonus.totalWages)}/wk`;

    const staffList = document.getElementById("staff-roster-list");
    staffList.innerHTML = GAME_DATA.staffRoles
      .map((role) => {
        const qty = Engine.state.staff[role.id] || 0;
        return `
          <div class="list-item-card">
            <div>
              <strong>${role.title} (${qty} hired)</strong>
              <p class="card-desc" style="margin:2px 0 0">${role.desc} • Wage: ${Engine.formatINR(role.weeklyWage)}/wk</p>
            </div>
            <div style="display:flex;gap:6px;">
              <button type="button" class="btn-primary btn-sm" data-hire="${role.id}">+ Hire</button>
              ${qty > 0 ? `<button type="button" class="btn-secondary btn-sm" data-fire="${role.id}">-</button>` : ""}
            </div>
          </div>
        `;
      })
      .join("");

    staffList.querySelectorAll("[data-hire]").forEach((b) =>
      b.addEventListener("click", () => {
        showToast(Engine.hireStaff(b.dataset.hire).msg);
        renderAll();
      })
    );
    staffList.querySelectorAll("[data-fire]").forEach((b) =>
      b.addEventListener("click", () => {
        showToast(Engine.fireStaff(b.dataset.fire).msg);
        renderAll();
      })
    );

    // Licenses
    document.getElementById("compliance-score-badge").textContent = `Compliance: ${Engine.getComplianceScore()}%`;
    const licList = document.getElementById("licenses-list");
    licList.innerHTML = GAME_DATA.licenses
      .map((lic) => {
        const has = Engine.state.licenses.includes(lic.id);
        return `
          <div class="list-item-card">
            <div>
              <strong>${lic.name}</strong>
              <p class="card-desc" style="margin:2px 0 0">${lic.desc}</p>
            </div>
            ${
              has
                ? `<span class="tag-pill">Active</span>`
                : `<button type="button" class="btn-primary btn-sm" data-lic="${lic.id}">${Engine.formatINR(lic.cost)}</button>`
            }
          </div>
        `;
      })
      .join("");

    licList.querySelectorAll("[data-lic]").forEach((b) =>
      b.addEventListener("click", () => {
        showToast(Engine.buyLicense(b.dataset.lic).msg);
        renderAll();
      })
    );
  }

  function renderFinanceAndRivalsTab() {
    const s = Engine.state;
    const weeklyInterest = Math.round(s.totalDebt * (s.loanInterestRate / 52));
    document.getElementById("debt-total-badge").textContent = `Total Debt: ${Engine.formatINR(s.totalDebt)}`;

    const bankPanel = document.getElementById("bank-loans-panel");
    bankPanel.innerHTML = `
      <div class="unit-grid mb-16">
        <div class="unit-box"><span>Active Bank Principal</span><strong class="neg-color">${Engine.formatINR(s.totalDebt)}</strong></div>
        <div class="unit-box"><span>Weekly Interest Cost</span><strong>${Engine.formatINR(weeklyInterest)} / wk</strong></div>
      </div>
      <div class="op-action-buttons mb-16">
        <button type="button" class="btn-primary btn-sm" data-loan="50000">Take ₹50,000 Mudra Loan</button>
        <button type="button" class="btn-primary btn-sm" data-loan="250000">Take ₹2.50 Lakh MSME Loan</button>
        <button type="button" class="btn-primary btn-sm" data-loan="1000000">Take ₹10 Lakh Expansion Loan</button>
      </div>
      <div class="op-action-buttons">
        <button type="button" class="btn-secondary btn-sm" data-repay="25000">Repay ₹25,000</button>
        <button type="button" class="btn-secondary btn-sm" data-repay="100000">Repay ₹1,00,000</button>
        <button type="button" class="btn-secondary btn-sm" data-repay="999999999">Close Full Loan</button>
      </div>
    `;

    bankPanel.querySelectorAll("[data-loan]").forEach((b) =>
      b.addEventListener("click", () => {
        showToast(Engine.takeLoan(Number(b.dataset.loan)).msg);
        renderAll();
      })
    );
    bankPanel.querySelectorAll("[data-repay]").forEach((b) =>
      b.addEventListener("click", () => {
        showToast(Engine.repayLoan(Number(b.dataset.repay)).msg);
        renderAll();
      })
    );

    // Rivals Leaderboard
    const playerRow = {
      name: `${s.playerName} (${s.companyName} — ${s.cityName})`,
      style: "Your Business Empire",
      netWorth: Engine.getNetWorth(),
      isPlayer: true
    };
    const board = [playerRow, ...s.rivals].sort((a, b) => b.netWorth - a.netWorth);

    document.getElementById("rivals-leaderboard").innerHTML = board
      .map((entry, idx) => {
        const rivalIdx = s.rivals.findIndex((r) => r.name === entry.name);
        return `
          <div class="list-item-card" style="${entry.isPlayer ? "border-color: var(--accent-green);" : ""}">
            <div>
              <strong>#${idx + 1} ${entry.name}</strong>
              <p class="card-desc" style="margin:2px 0 0">${entry.style} • Net Worth: <strong>${Engine.formatINR(entry.netWorth)}</strong></p>
            </div>
            ${
              entry.isPlayer
                ? `<span class="tag-pill">YOU</span>`
                : entry.acquired
                ? `<span class="tag-pill gold">ACQUIRED</span>`
                : `<button type="button" class="btn-outline btn-sm" data-acquire="${rivalIdx}">Buyout (${Engine.formatINR(entry.netWorth * 1.25)})</button>`
            }
          </div>
        `;
      })
      .join("");

    document.querySelectorAll("[data-acquire]").forEach((b) =>
      b.addEventListener("click", () => {
        showToast(Engine.acquireRival(Number(b.dataset.acquire)).msg);
        renderAll();
      })
    );
  }

  function renderFounderTab() {
    const f = Engine.state.founder;
    document.getElementById("founder-age-badge").textContent = `Age: ${f.age}`;
    document.getElementById("founder-stats-panel").innerHTML = `
      <div class="unit-grid mb-16">
        <div class="unit-box"><span>Physical Health</span><strong class="cash-color">${f.health} / 100</strong></div>
        <div class="unit-box"><span>Founder Work Stress</span><strong class="${f.stress > 65 ? "neg-color" : "warn-color"}">${f.stress} / 100</strong></div>
        <div class="unit-box"><span>Market Reputation</span><strong>${f.reputation} / 100</strong></div>
        <div class="unit-box"><span>Personal Assets Value</span><strong class="gold-color">${Engine.formatINR(f.personalAssetsValue)}</strong></div>
      </div>
      <div class="op-action-buttons mb-16">
        <button type="button" class="btn-secondary btn-sm" data-faction="rest">Weekend Break (₹3,000 • -25 Stress)</button>
        <button type="button" class="btn-secondary btn-sm" data-faction="invest_gold">Buy Gold / Index Fund (₹25,000)</button>
        <button type="button" class="btn-primary btn-sm" data-faction="buy_property">Buy Commercial Plot (₹5,00,000)</button>
      </div>
      <p class="card-desc">Owned Personal Assets: ${f.assetsOwned.length ? f.assetsOwned.join(", ") : "None yet — reinvesting 100% into business!"}</p>
    `;

    document.querySelectorAll("[data-faction]").forEach((b) =>
      b.addEventListener("click", () => {
        showToast(Engine.founderAction(b.dataset.faction).msg);
        renderAll();
      })
    );
  }

  function showToast(msg) {
    const container = document.getElementById("toast-container");
    const toast = document.createElement("div");
    toast.className = "toast";
    toast.textContent = msg;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3400);
  }
});
