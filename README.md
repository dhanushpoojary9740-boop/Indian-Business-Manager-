# Bharat Vyapar Pro — Indian Business Manager Simulation

**Bharat Vyapar Pro** is a realistic, long-term Indian business management and accounting simulation game built with pure HTML5, CSS3, and Vanilla JavaScript (zero external dependencies).

Start from zero in your hometown (default: **Brahmavara, Karnataka**), run real Indian businesses with full **Profit & Loss (P&L) statements**, **GST Input Tax Credit (ITC)**, **Cash Flow Reconciliation**, **Udhaar (credit) cycles**, staff management, government licenses, AI rivals, and grow all the way to a Dalal Street IPO conglomerate.

---

## Features

- **Custom Hometown Start:** Enter your name, hometown/city, starting capital tier, and choose your first business.
- **8 Realistic Indian Businesses Across 5 Growth Stages:**
  1. *Udupi Tiffin & Filter Coffee Cart* (Street Hustle)
  2. *Coastal Kirana & General Store* (Hometown Retail)
  3. *Cloud Kitchen & Online Delivery Outlet* (Food Tech)
  4. *Digital Seva, Xerox & Mobile Hub* (Service & Tech)
  5. *Areca Nut & Spice Processing Unit* (Agri-Processing & Wholesale)
  6. *Multi-Brand Apparel & Footwear Showroom* (Regional Retail)
  7. *Intercity Logistics & Mini-Truck Fleet* (B2B Transport)
  8. *Bharat Consumer Foods & FMCG Factory* (National Manufacturing & IPO)
- **Detailed Operational Blueprint ("How This Business Works"):** Every business breaks down its exact 4-step workflow (*Procurement → Production/Service → Sales → Cash & GST Cycle*) plus live unit economics (Daily Customers, Selling Price, Cost/Unit, Gross Margin %, Break-Even Weekly Sales, Capacity %, and GST Slab).
- **Real Line-by-Line Accounting & Cash Flow Bridge:** Tracks Cash/UPI sales vs. pending Udhaar, COGS, spoilage, staff wages, rent, electricity, marketing, loan interest, and Net GST after Input Tax Credit.
- **Anti-Repetition Systems:** Dynamic Indian economic seasons (*Festive Boom*, *Steady Growth*, *Inflation Squeeze*, *Monsoon Slowdown*, *Credit Crunch*), 28+ interactive business decisions, compliance licenses, and 6 AI rivals.
- **Auto-Save & Exportable Save Codes:** Automatically saves to `localStorage` every week, plus one-click Save Code export/import.

---

## Folder Structure

```text
bharat-vyapar-pro/
├── index.html          # Main game interface & setup screen
├── css/
│   └── style.css       # Responsive dark-emerald & gold fintech UI
├── js/
│   ├── data.js         # Businesses, blueprints, events, licenses & rivals
│   ├── engine.js       # Weekly P&L, GST, cash flow, loans & simulation math
│   └── ui.js           # UI rendering, sliders, tables & player interactions
├── .gitignore
└── README.md
```

---

## How to Upload to GitHub & Host Free on GitHub Pages

### Option A: Upload Directly on GitHub Website (No Git Setup Needed)
1. Go to [github.com](https://github.com) and click **New repository**.
2. Name it `bharat-vyapar-pro`, select **Public**, and click **Create repository**.
3. Click **uploading an existing file**.
4. Extract this ZIP file on your computer, select all files and folders (`index.html`, `css/`, `js/`, `README.md`, `.gitignore`), and drag them into GitHub.
5. Click **Commit changes**.
6. Go to **Settings → Pages**, set **Branch** to `main` and folder to `/ (root)`, and click **Save**. Your live playable game link will appear in ~1 minute!

### Option B: Push Using Git CLI
```bash
git init
git add .
git commit -m "Initial commit: Bharat Vyapar Pro business simulation"
git branch -M main
git remote add origin https://github.com/<YOUR-USERNAME>/bharat-vyapar-pro.git
git push -u origin main
```
