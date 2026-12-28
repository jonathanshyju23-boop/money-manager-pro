<p align="center"><img src="logo.png" alt="Money Manager Pro logo" width="160"></p>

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

## Download

See the latest GitHub Release for the public APK.

## Privacy

This public repository contains no personal financial records, backups, credentials, or signing keys. Release builds use a public test signing key; do not use that key for production distribution.
