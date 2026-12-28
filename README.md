# Money Manager Pro

A free, offline-first personal money manager for Android. The app UI is a self-contained HTML/CSS/JavaScript asset wrapped in a small native Android WebView shell.

## Features

- Income and expense records with search and summaries
- Loans and EMI schedules with reducing-balance calculations
- Lent/borrowed tracking with optional interest and repayments
- Salary, overtime, payslip, and report tools
- Currency converter and calculator
- English/Malayalam language options, themes, and font-size settings
- Local backup/restore through JSON export and import
- Works offline; user data stays on the device unless the user exports or shares it

## Project layout

- `app/assets/index.html` — complete app interface and logic
- `app/src/com/moneymanagerpro/app/` — Android WebView shell and file-sharing provider
- `app/AndroidManifest.xml` and `app/res/` — Android manifest and resources

## Build note

This repository contains the app source. Build it with the Android SDK build tools (compile the Java sources against `android.jar`, package resources/assets with AAPT2, dex, zipalign, and sign with your own release keystore). Never commit a signing keystore, passwords, backups, or personal financial data.

The public source starts with no preloaded loans, records, names, or personal data.
