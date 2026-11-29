# 📚 Bookshop Automation Software (BAS) — Version 2.0 (Heritage Edition)

**Course**: Software Engineering Lab (ESC-591)  
**Department**: Computer Science & Engineering  
**Case Study No**: 10 — Bookshop Automation Software (BAS)

---

## 🎨 Official Classy Beige Design System

The visual design has been upgraded to a **Heritage Bookstore aesthetic** featuring warm beige, roasted espresso, and warm cognac gold:

| Palette Role | Color Name | Hex Code | RGB | Usage in Application |
| :--- | :--- | :--- | :--- | :--- |
| **Official Beige** | **Warm Linen / Canvas** | `#FAF7F2` | `250, 247, 242` | Primary application canvas, breathable background |
| **Surface Beige** | **Soft Biscuit / Parchment** | `#F2ECE1` | `242, 236, 225` | Card panels, form containers, table headers |
| **Primary Roast** | **Roasted Espresso Beige** | `#7A5B42` | `122, 91, 66` | Primary action buttons, active navigation highlights |
| **Accent Gold** | **Warm Toffee / Cognac Gold**| `#C59458` | `197, 148, 88` | Metric highlights, star ratings, alert badges |
| **Deep Walnut** | **Dark Roast Espresso** | `#2B1D14` | `43, 29, 20` | High-contrast luxury headers, brand typography |
| **Heritage Border**| **Soft Warm Outline** | `#DFD7CB` | `223, 215, 203` | Clean borders, dividers, subtle card outlines |

---

## ✨ Classy Real-World UI & Animation Features

1. **Animated Button Transitions**: Custom `RoundedButton` with smooth color interpolation timers on hover and tactile 1px depression on click.
2. **Animated Toast Notifications**: Dynamic slide-in banner (`ToastNotification.java`) providing feedback on actions (e.g., *"Added to cart"*, *"Sale completed & bill generated"*, *"Delivery confirmed & stock updated"*).
3. **Status Pill Chips**: Modern table status badges (soft green for *In Stock / Delivered / Fulfilled*, soft amber for *Low Stock / Pending*, terracotta for *Out of Stock / Rejected*).
4. **Card Hover Elevation**: KPI cards (`StatCard.java`) feature subtle hover highlight and gold accent badges.
5. **Animated Login Scene**: `BrandArtPanel` — breathing lamp glow, drifting golden dust, and a bookshelf where a random book slides out and back every few seconds; `BookLogo` — an open book whose page turns.
6. **Screen Transitions**: `FadeIn` — soft fade when a window opens and a quick cross-fade on every tab change; `ShimmerLine` — gold highlight gliding under each header.
7. **Count-Up KPI Cards**: `StatCard` numbers animate up to their value.
8. **Generated Book Cover Art**: `ImageFactory` paints a hardback cover for every title (palette chosen by category); the Customer catalogue shows it in a *Book Spotlight* card that slides in on selection.
9. **Printable Classic Invoices**: High-resolution tax receipt with store header and alignment (`BillReceiptDialog.java`).

---

## 👥 Sign Up for ALL 4 Roles

The registration system (`RegisterDialog.java`) now allows creating accounts for **all four roles**:
* 👑 **Shop Owner** (`SHOP_OWNER`) — Executive store control, period-based sales reports (DFD 0.6), vendor purchase orders, demand management.
* 🛒 **Shopkeeper** (`SHOPKEEPER`) — Fast POS billing terminal (DFD 0.3), book stock additions & edits (DFD 0.2), customer demand tracking.
* 📖 **Customer** (`CUSTOMER`) — Real-time book stock verification, shopping cart, online order checkout, reviews & ratings (DFD 0.4), unavailable book requests.
* 🚚 **Vendor** (`VENDOR`) — Pending supply orders, delivery confirmation with **automatic stock update** (DFD 0.5), invoice bill generation.

---

## 🧪 Comprehensive Automated Test Suite (37/37 Passed)

An automated verification test suite (`src/com/bas/TestSuite.java`) was executed and passed with **100% success**:
* ✅ **Suite 1**: Database schema & connection integrity.
* ✅ **Suite 2**: Sign Up & Authentication for all 4 roles (Shop Owner, Shopkeeper, Customer, Vendor).
* ✅ **Suite 3**: DFD 0.2 Inventory Management (Add, Search, Update, Stock Adjustment, Delete).
* ✅ **Suite 4**: DFD 0.3 Atomic POS sales transaction with automatic stock decrement.
* ✅ **Suite 5**: Customer book requests submission & status lifecycle transitions.
* ✅ **Suite 6**: DFD 0.5 Vendor supply order confirmation with **automatic stock increment (0.5.4)**.
* ✅ **Suite 7**: DFD 0.4 Feedback validation (1–5 star boundaries) and store average rating calculation.
* ✅ **Suite 8**: DFD 0.6 Period-based sales reports and best-selling books ranking.

---

## 🚀 Deployment & Distribution

### 1. 1-Click Launch Options
* **Standard Launcher**: Double-click [`run.bat`](file:///C:/Users/user/.gemini/antigravity/scratch/BookshopAutomationSystem/run.bat).
* **Silent Windowless Launcher**: Double-click [`run-silent.vbs`](file:///C:/Users/user/.gemini/antigravity/scratch/BookshopAutomationSystem/run-silent.vbs) (opens without leaving a black terminal window open).

### 2. Standalone Portable Release
A ready-to-ship distribution is packaged at:
📁 **`BookshopAutomationSystem/release/BookshopAutomationSystem/`**
Contains the standalone executable JAR, bundled SQLite libraries, launcher scripts, and pre-seeded database. You can copy this folder to any PC or USB flash drive!

### 3. Re-Deploying and Testing
To re-compile, re-run all 37 tests, and regenerate the release package at any time:
```cmd
deploy.bat
```

## Version 2.1 — Premium UI Refresh
- **Consistent modern look on every PC**: cross-platform look-and-feel + global `Theme` (rounded fields, custom combo boxes, spinners, slim scrollbars) and bundled fonts (**Inter** + **EB Garamond**, SIL OFL) in `src/resources/fonts`.
- **Sidebar navigation** (`ModernTabbedPane`) with vector icons, sliding highlight and live clock; serif page headers.
- **Animated splash screen**, redesigned **login** (icon fields, show/hide password, loading state, shake on error, role selector (pick a role, then type your own credentials)).
- **Owner Overview & Insights**: greeting banner, KPI cards that count up, animated revenue area chart, stock donut, best sellers, stock watchlist and recent sales.
- **Customer Discover**: responsive grid of generated cover cards with live search and category chips, one-click add to cart.
- **Modern tables**: status pills, hover/selection tint, auto-fitted columns, friendly empty states, right-click **Export to CSV**.
- **Paper-style invoice** with logo, PAID stamp and barcode; print and copy supported.
- 30 days of realistic demo sales history is pre-loaded so charts look alive.

Run with `.\build.bat` then `.\run.bat` (PowerShell) or `build.bat` / `run.bat` (Command Prompt), or `java -jar` the jar in `release/BookshopAutomationSystem`.

Login credentials for each role are listed in `CREDENTIALS.md`. The Shop Owner is a single pre-provisioned account and cannot be registered from the sign-up form.
