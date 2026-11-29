# Deployment Guide (read this first)

## A) Website via GitHub (public link)
The website is a single static file: `docs/index.html`. Only the `docs/` folder is published, so the source code, database and jars are never exposed. It needs no server and no database.

1. Commit and push the project to GitHub (the `.gitignore` already keeps the database, credentials and build output out of the repo).
2. Pick one host:
   - **Vercel**: Add New, Project, import the repo, then click Deploy. `vercel.json` already points it at `docs/`.
   - **Netlify**: Add new site, Import from Git, then Deploy. `netlify.toml` already points it at `docs/`.
   - **GitHub Pages**: repo Settings, Pages, Source = branch `main`, folder `/docs`, Save.
3. Open the link it gives you and sign in with the accounts in your local `CREDENTIALS.md` (select a role first).

Accounts and data live in each visitor's own browser, so changes are not shared between visitors. It is a front-end-only demo: its login demonstrates the flow but is not real security, because anyone can read the page source. Do not put real customer data or real passwords in it.

If you committed `data/bookshop.db`, `dist/` or `release/` earlier, adding them to `.gitignore` does not remove them from git. Run this once:
`git rm -r --cached data dist release build target CREDENTIALS.md` then commit.

## B) Desktop application (the real system, with the SQLite database)
Build with `build.bat`, then run `run.bat` (or `run-silent.vbs`). They need Java 11 or newer. Login details are in `CREDENTIALS.md`.

## Not recommended for public hosting
`Dockerfile` / `render.yaml` deploy the older Java web dashboard (`BASWebServer`). That dashboard has no login and exposes an unauthenticated checkout endpoint, so do not put it on a public URL.

---

# 🚀 Deployment & Distribution Guide

**Bookshop Automation Software (BAS) — Version 2.0 (Heritage Bookstore Edition)**

---

## 📦 What Was Built & Packaged

The system has been compiled, tested (37/37 tests passed), and packaged into a self-contained portable distribution:
📂 **`BookshopAutomationSystem/release/BookshopAutomationSystem/`**

### Folder Contents:
* ☕ **`BookshopAutomationSystem.jar`**: Standalone executable application archive.
* 🗄️ **`data/bookshop.db`**: Pre-seeded SQLite database (DB Browser compatible).
* 📚 **`lib/`**: SQLite JDBC Driver and SLF4J logging libraries.
* ⚡ **`run.bat`**: Standard command launcher.
* 🔕 **`run-silent.vbs`**: Silent launcher (launches the GUI directly without keeping a black command prompt open).
* 📄 **`README.md`**: Technical manual & DFD mapping.

---

## 🛠️ How to Deploy

### Option 1: Standalone Local Desktop Deployment (Recommended)
1. Copy the entire folder **`release/BookshopAutomationSystem/`** to any directory on your computer (e.g. `C:\BookshopAutomationSystem` or your `Desktop`).
2. **Double-click `run-silent.vbs`** to launch the app cleanly without any console window.
3. *(Optional)* Right-click `run-silent.vbs` ➔ **Create shortcut** ➔ Drag the shortcut to your Desktop and rename it to **"Bookshop Automation System"**.

---

### Option 2: Portable USB Drive Deployment
Because SQLite is embedded into a single `.db` file, the entire bookstore software is 100% portable:
1. Copy `release/BookshopAutomationSystem` to any USB Flash Drive.
2. Plug the USB into any Windows computer with Java 17+ installed.
3. Double-click `run.bat` or `run-silent.vbs` directly from the USB drive!

---

### Option 3: Deploy via Apache NetBeans
1. Open **Apache NetBeans**.
2. Click **File ➔ Open Project...**
3. Select `C:\Users\user\.gemini\antigravity\scratch\BookshopAutomationSystem`.
4. Press **F6** (or right-click project and click **Clean and Build**, then **Run**).

---

## 🧪 How to Re-Run the Automated Test Suite

We created a built-in automated test suite (`com.bas.TestSuite`) that tests 37 distinct functional units:
* Sign Up for all 4 roles (Shop Owner, Shopkeeper, Customer, Vendor).
* Authentication & invalid password rejection.
* DFD 0.2 Book inventory CRUD & stock delta adjustments.
* DFD 0.3 Atomic POS sales transaction with stock decrement.
* DFD 0.4 Feedback submission and rating boundary validation.
* DFD 0.5 Vendor supply delivery confirmation with **automatic stock update**.
* DFD 0.6 Period-based sales reports and best-selling books rankings.

To run all 37 tests yourself at any time:

### Using Batch Script:
```cmd
cd C:\Users\user\.gemini\antigravity\scratch\BookshopAutomationSystem
deploy.bat
```

### Using PowerShell:
```powershell
cd C:\Users\user\.gemini\antigravity\scratch\BookshopAutomationSystem
java -cp "build/classes;lib/*" com.bas.TestSuite
```
