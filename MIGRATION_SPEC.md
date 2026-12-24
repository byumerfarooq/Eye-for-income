# xpend — React Native (Expo + TypeScript + Expo Router) Migration Specification (`MIGRATION_SPEC.md`)

**Source Baseline:** Kotlin / Jetpack Compose Android App (`applicationId`: `com.aistudio.fincontrol.kmpqzv`, `namespace`: `com.example`, `versionName`: `1.0`, `versionCode`: `1`, `minSdk`: 24, `targetSdk`: 36, `compileSdk`: 36.1)  
**Target Stack:** React Native (Expo SDK 52+, TypeScript, Expo Router v4, supporting Android, iOS, and Web)

---

## 1. App Overview & Core Purpose

- **App Name:** `xpend` (previous legacy build alias: `EyeForIncome`; local SQLite file still named `eye_for_income_local.db`)
- **Tagline:** `"Money follows my friend."`
- **Brand Promise:** *"Decide where your money goes — not just where it went."*
- **Core Purpose:** A calm, layman-friendly personal finance tracker, category budgeting app, double-entry ledger, savings/Kamaiti (rotating savings pool) planner, and natural-language (chat + voice) quick-entry companion.
- **Target Audience:**
  - **Pakistan-first users** (PKR base currency, built-in Kamaiti/ROSCA group pool tracking, Roman Urdu + English AI/offline parsing, Pakistani bank/wallet presets such as Meezan Bank and SadaPay, StormFiber/SNGPL bill presets).
  - **Global multi-currency users** (display conversion across 9 currencies and 6 UI languages including RTL support for Urdu and Arabic).
- **Main Value Proposition:**
  1. **Unified Balances Without Double-Counting:** Moving money between your own bank, wallet, cash, and savings pot (`TRANSFER` / `SAVINGS`) never inflates earned income or consumption expenses.
  2. **Dedicated Monthly Category Budgets:** Every expense category has its own monthly allocation with real-time spent, remaining, and over-budget tracking on a dedicated **Budgets** bottom tab.
  3. **Effortless AI + Offline Quick Entry:** Type or speak naturally in English or Roman Urdu (*"Spent Rs. 500 on petrol today"*, *"Meri salary 185000 aayi"*). The app **never auto-posts**—it generates an editable draft for explicit user confirmation.
  4. **Offline-First Vault + Optional Google Cloud Sync:** Users can run completely offline with local PBKDF2-HMAC-SHA256 credential hashing + SQLite, or sign in with Google for Firebase Firestore sync.

---

## 2. Complete Feature List & Business Logic

### 2.1 Authentication & Dual Storage Mode
- **Two Storage Modes (`StorageMode`):** `UNDECIDED`, `LOCAL_DEVICE`, `GOOGLE_CLOUD`.
- **Local Vault Account (`LOCAL_DEVICE`):**
  - **Password Hashing (`PasswordHasher`):** `PBKDF2WithHmacSHA256`, `120,000` iterations, `16-byte` random salt (`SecureRandom`), `256-bit` derived key, Base64 (`NO_WRAP`), constant-time equality check (`MessageDigest.isEqual`). Password char arrays cleared after use.
  - **Sign Up Validation (`AuthValidator`):**
    - `displayName`: trimmed, required, 2–50 chars.
    - `email`: trimmed & lowercased, required, no whitespace, max `120` chars, no consecutive dots (`..`), regex:
      ```ts
      /^[A-Za-z0-9+_%-]+(\.[A-Za-z0-9+_%-]+)*@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$/
      ```
    - Duplicate email check runs debounced (`220ms`) while typing in Sign Up mode.
    - `password`: 8–72 chars, no whitespace, >=1 uppercase (`A-Z`), >=1 lowercase (`a-z`), >=1 digit (`0-9`), >=1 special char (`!letter && !digit && !whitespace`). All 6 checks displayed as live pill badges.
    - `confirmPassword`: non-empty and exact match.
  - **Verification Sub-Screen (`VERIFY_EMAIL`):** UI shows a 4-digit OTP input with a `120s` countdown timer (`02:00` → `00:00`) and Resend button. *(See Section 8 — currently a client-side placeholder; fix in RN rebuild.)*
  - **Forgot Password Sub-Screen (`FORGOT_PASSWORD`):** Checks if the normalized email exists locally and displays feedback. *(No email reset flow exists yet; see Section 8.)*
- **Google Sign-In (`GOOGLE_CLOUD`):**
  - Uses Android Credential Manager (`GetSignInWithGoogleOption` / `GetGoogleIdOption` auto-select) exchanged for a Firebase `GoogleAuthProvider` credential.
  - Switching Local → Cloud: signs into Google, exports local snapshot, uploads to Firestore if transactions or categories are non-empty, updates `storage_mode = GOOGLE_CLOUD`.
  - Backup / Restore actions in Profile trigger Google Sign-In on demand to push or pull snapshots.

### 2.2 First-Run Pre-Auth & 3-Step Onboarding Flow
1. **Splash (`XpendSplashScreen`):** `2600ms` simulated progress bar ticking every `50ms` (tap anywhere to skip immediately). Rotates 4 status messages:
   - `"Setting up your money tracker..."`
   - `"Loading your accounts & budgets..."`
   - `"Preparing your monthly overview..."`
   - `"Ready! Launching xpend..."`
   - On completion: if signed in → Authenticated Root; else if `intro_seen == true` → `AUTH`; else → `WELCOME`.
2. **Welcome (`XpendWelcomeScreen`):**
   - Header chip: `"PKR • Pakistan First"`.
   - Hero card badge: `"Beyond Expense Tracking"`, headline: `"Take complete control of your financial life."`, 3 mini pills (`Clear / Budgets & Goals`, `Chat + Voice / Quick Entry`, `Reports / CSV & History`).
   - CTAs: `"Get Started →"` (goes to Intro Slides with `initialSignupMode = true`) and `"I Already Have an Account • Log In"` (marks `intro_seen = true`, goes to `AUTH` in Log In mode).
3. **Intro Slides (`XpendIntroSlidesScreen`):** 3 swipe/button slides with `Skip`, `Back`, `Continue →` / `Create Account →`:
   - `01 / 03 • Complete Picture` — `🏦` **Simple Money Tracking**
   - `02 / 03 • Effortless Entry` — `🎙️` **Quick Chat & Voice Entry**
   - `03 / 03 • Clear Planning` — `🧭` **Category Budgets & Goals**
4. **3-Step Onboarding Wizard (`OnboardingWizardScreen`):** Shown whenever `userProfile.onboardingCompleted === false`. Collects:
   - Full name, country (default `"Pakistan"`), currency code (9 options), timezone (default `"Asia/Karachi"`), occupation/role (default `"Salaried Professional"`).
   - Preferred entry modes (`Manual,Xpend Chat,Xpend Voice`) and `aiConsent` toggle (default `true`).
   - Income streams (`IncomeStreamEntry[]`), legacy salary employer/amount & freelance platform/amount.
   - Financial accounts (`blankTemplates` or edited opening balances), primary savings goal, `includeKamaiti` toggle, gold value, remaining personal loan, custom wealth assets (`WealthAssetItem[]`).
   - `loadSampleTransactions` toggle (seeds sample dataset vs blank ledger).

### 2.3 Multi-Currency & Fixed FX Conversion (`AuditEngine`)
- **Internal Storage Currency:** **All monetary amounts are stored internally in PKR** and converted on the fly for display/input.
- **Integer Arithmetic:** All summation/balance math uses integer **paisa** (`Math.round(amount * 100)`), converting `NaN`/`Infinity` to `0`.
- **Static FX Rates (`FX_RATES_FROM_PKR`):**
  | Code | Symbol | Display Name | Rate from 1 PKR | Inverse (PKR per 1 unit) |
  |---|---|---|---|---|
  | `PKR` | `Rs. ` | Pakistani Rupee (Rs.) | `1.0` | `1.0` |
  | `USD` | `$` | US Dollar ($) | `1 / 278.5` | `278.5` |
  | `EUR` | `€` | Euro (€) | `1 / 302.0` | `302.0` |
  | `GBP` | `£` | British Pound (£) | `1 / 354.0` | `354.0` |
  | `INR` | `₹` | Indian Rupee (₹) | `1 / 3.30` | `3.30` |
  | `AED` | `د.إ ` | UAE Dirham (د.إ) | `1 / 75.8` | `75.8` |
  | `JPY` | `¥` | Japanese Yen (¥) | `1 / 1.82` | `1.82` |
  | `CAD` | `C$` | Canadian Dollar (C$) | `1 / 201.0` | `201.0` |
  | `AUD` | `A$` | Australian Dollar (A$) | `1 / 181.0` | `181.0` |
- **Formatting Rules:**
  - `AuditEngine.formatMoney(pkrAmount, currency, showDecimals = false)`: converts from PKR, formats with US grouping (`en-US`), `0` decimals by default (`2` if `showDecimals`), negative sign placed **before** symbol (e.g., `-Rs. 1,500`).
  - `formatCompactCurrency`: `>= 1,000,000` → `1.2M`; `>= 1,000` → `12.5k`; else integer.
  - `formatCurrency` (in `CategoryVisuals.kt`): `includeDecimals = currency.code !== 'JPY'`.

### 2.4 Double-Entry Accounting & Balance Formulas (`AuditEngine`)
- **6 Transaction Types (`XpendTxType`):** `INCOME`, `EXPENSE`, `TRANSFER` ("Own Transfer"), `SAVINGS`, `INVESTMENT`, `LOAN_REPAYMENT`.
- **Legacy Firestore Compat Type (`EntryType`):** `EXPENSE`, `INCOME`.
- **Transaction Resolution Rule (`resolvedXpendType()`):**
  - If `xpendType` is non-empty AND NOT the mismatched case (`xpendType === 'EXPENSE' && type === 'INCOME'`), use `xpendType`.
  - Else if `type === 'INCOME'`, use `INCOME`.
  - Else `EXPENSE`.
- **Transaction Status (`TxStatus`):** `COMPLETED` | `CANCELLED`. **Cancelled transactions are excluded from all sums, balances, charts, and category breakdowns.**
- **Account Balance Formula (`computeAccountBalance`):**
  ```ts
  balancePaisa = toPaisa(account.openingBalance)
  for tx of allTransactions where tx.status === 'COMPLETED':
    INCOME:
      if tx.accountId === account.id: balancePaisa += amtP
    EXPENSE | INVESTMENT | LOAN_REPAYMENT:
      if tx.accountId === account.id: balancePaisa -= amtP
    TRANSFER | SAVINGS:
      if tx.accountId === account.id: balancePaisa -= amtP
      if tx.toAccountId === account.id: balancePaisa += amtP
  ```
- **Total Liquid Balance:** Sum of `computeAccountBalance` for all `enabled === true` accounts *(note: includes `SAVINGS` type accounts)*.
- **Total Savings Balance:** Sum of `computeAccountBalance` for all `enabled === true && type === 'SAVINGS'` accounts.
- **Net Worth Formula:**
  ```ts
  netWorth = totalLiquidBalance
    + max(0, goldValue)
    + max(0, sum(wealthAssets.map(a => max(0, a.valuePkr))))
    + (kamaiti?.active ? kamaiti.accruedReceivable : 0)
    - max(0, loanRemaining)
  ```
- **Period Summary (`summarizeTransactions`):**
  - `LOAN_REPAYMENT` splits: `principalPaid = tx.principalAmount > 0 ? tx.principalAmount : tx.amount`, `financingFees = tx.feeAmount`.
  - `totalOutflow = expenses + financingFees` *(excludes transfers, savings, investments, and loan principal)*.
  - `netCashMovement = income - totalOutflow`.
- **Double-Entry Display Legs (`getDoubleEntryLegs`):**
  - `INCOME`: Debit `fromAccount (+)`, Credit `Income: category (-)`
  - `TRANSFER`: Debit `toAccount (+)`, Credit `fromAccount (-)`
  - `SAVINGS`: Debit `toAccount || "Savings Pot" (+)`, Credit `fromAccount (-)`
  - `INVESTMENT`: Debit `Asset: category (+)`, Credit `fromAccount (-)`
  - `LOAN_REPAYMENT`: Debit `Liability Principal (X) + Fee (Y)`, Credit `fromAccount (-)`
  - `EXPENSE`: Debit `Expense: category (+)`, Credit `fromAccount (-)`
- **Category Breakdown (`getCategoryBreakdown`):**
  - Includes only `COMPLETED` + `EXPENSE` transactions.
  - Shows any non-archived `EXPENSE` category if `spent > 0 || allocated > 0`.
  - Matches category by `categoryId` first, then case-insensitive `categoryName`, else synthesizes `cat_custom_<lowercase_name>` (`#8B5CF6`).
  - `sharePct = round((spentPaisa * 100) / totalExpPaisa)`.
  - Sorted by `spent DESC`, then `allocated DESC`.
  - `progressRatio = allocated > 0 ? spent / allocated : (spent > 0 ? 1.0 : 0.0)`.
- **Financial Stage Diagnosis (`diagnoseStage(monthlyIncomePkr)`):**
  - `<= 120,000`: `STABILITY` — Label: `"Getting Started"`, Badge: `"Starter"`
  - `< 350,000`: `SECURITY` — Label: `"On Track"`, Badge: `"Steady"`
  - `>= 350,000`: `GROWTH` — Label: `"Saving Well"`, Badge: `"Growing"`

### 2.5 AI Chat & Voice Assistant (`AiAssistantRepository` + `parseNaturalLanguageOfflineFallback`)
- **Primary Model:** `gemini-4-hydrogen` (`ThinkingLevel.LOW`, `25,000ms` timeout).
- **Failover Model:** `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`, `35,000ms` timeout).
- **Failover Rules (`isTransientAiFailure`):**
  - Trigger failover on: `RequestTimeoutException`, `QuotaExceededException`, `TimeoutCancellationException`, HTTP status `429|503|504`, or message containing `"unavailable"`, `"overloaded"`, `"high demand"`, `"resource exhausted"`, `"resource_exhausted"`, `"quota"`, `"rate limit"`, `"too many requests"`, `"deadline exceeded"`.
  - **Do NOT fail over** on: `"app check"` in message, HTTP status `400|401|403`, or coroutine cancellation.
- **Generation Config:** `responseMimeType: "application/json"`, `maxOutputTokens: 4096`, strict JSON schema (see Section 5.4).
- **History Context:** Last **6** non-error messages excluding `"ai_welcome"`, plus the active currency, accounts list (`id: name (TYPE)`), distinct category names, financial snapshot string, and any currently open pending draft summary.
- **Streaming:** Uses `startChat(history)` + `sendMessageStream(fullPrompt)` accumulating JSON text deltas before parsing.
- **Currency Handling:** Gemini returns `amount` in the user's **active display currency**; client converts back to PKR via `convertToPkr()`.
- **Offline Quick Parse Fallback (`AuditEngine.parseNaturalLanguageOfflineFallback`):**
  - Amount regex: `/(\d[\d,]*(?:\.\d+)?)\s*(k)?\b/i` (multiplies by `1000` if trailing `k`).
  - Transaction type keyword rules (case-insensitive, English + **Roman Urdu**):
    - `INCOME`: `(received|earned|salary|income|bonus|freelance|client paid|mila|aaye|aaya)`
    - `TRANSFER`: `(transfer|moved|sent to my|top.?up|bheje|bheja)`
    - `SAVINGS`: `(saving|emergency pot|earmark|bachat)`
    - `INVESTMENT`: `(mutual fund|invest|gold|stock|crypto|psx)`
    - `LOAN_REPAYMENT`: `(loan|installment|qist|emi)`
    - Default: `EXPENSE`.
  - Expense category/subcategory keyword matchers:
    - Fuel/Travel: `(petrol|fuel|diesel|cng|shell|total parco|pso|flight|hotel|trip)` → `Travel`/`Transport` (`Fuel` vs `Travel`)
    - Commute: `(uber|careem|indrive|metro|commute|rickshaw|cab|taxi)` → `Transport` (`Commute`)
    - Food/Groceries: `(food|biryani|dinner|lunch|breakfast|coffee|chai|burger|pizza|grocery|groceries|gross|khan|restaurant)` → `Food & Dining` (`Groceries` vs `Dining Out`)
    - Housing: `(rent|house|housing|apartment|maintenance)` → `Housing` (`Rent`)
    - Utilities: `(electricity|bill|internet|wifi|gas|lesco|stormfiber|nayatel|bijli|water|phone|recharge)` → `Bills & Utilities` (`Utilities`)
    - Shopping: `(clothes|shoes|shopping|daraz|mall|shirt)` → `Shopping` (`Apparel`)
    - Health: `(doctor|medicine|pharmacy|health|clinix|hospital|dentist)` → `Health` (`Pharmacy`)
  - Account hint matching: finds accounts where any word (`length >= 3`) appears in input sorted by earliest occurrence; falls back to keyword (`cash`, `wallet/sadapay/nayapay/easypaisa/jazzcash`, `bank/card`), then first active account. For `TRANSFER`/`SAVINGS`, picks second mentioned account or first `SAVINGS` account.
  - Title truncated to `48` chars + `…`.
  - Confidence label: `"Offline Quick Parse — Verify"` (if amount > 0) or `"Amount Missing — Enter Below"`.
- **Voice Capture (`AiVoiceScreen`):**
  - Requests `RECORD_AUDIO` runtime permission.
  - Uses inline `SpeechRecognizer` with fallback button `"Use System Voice Popup"` (`RecognizerIntent.ACTION_RECOGNIZE_SPEECH`).
  - Handles all error codes cleanly (`ERROR_AUDIO`, `ERROR_CLIENT`, `ERROR_INSUFFICIENT_PERMISSIONS`, `ERROR_NETWORK`, `ERROR_NETWORK_TIMEOUT`, `ERROR_NO_MATCH`, `ERROR_RECOGNIZER_BUSY`, `ERROR_SERVER`, `ERROR_SPEECH_TIMEOUT`, `ERROR_TOO_MANY_REQUESTS`).
  - User reviews/edits transcript (with tappable sample chips) and taps `"Review Entry →"` to pass phrase to Quick Chat/Draft parser.

### 2.6 Kamaiti (ROSCA Rotating Savings Pool) & Savings Goals
- **Kamaiti Group Calculations:**
  - `totalPool = monthlyContribution * totalMonths`
  - `accruedReceivable = monthlyContribution * monthsPaid`
  - `totalMonths = max(1, input)`, `monthsPaid = clamp(input, 0, totalMonths)`.
  - If `active === true`, `accruedReceivable` is included in Net Worth.
- **Savings Goals CRUD:** Name (required), saved amount, target amount (`> 0` required), deadline (defaults to `"Flexible"`), optional `deadlineNote`.

### 2.7 CSV Audit Export (`CsvExportEngine`)
- **Encoding:** UTF-8 with BOM (`\uFEFF`) for Excel compatibility, CRLF (`\r\n`) line endings, RFC 4180 cell escaping (quote cells containing `"`, `,`, `\r`, or `\n`, doubling internal quotes).
- **Sections Generated:**
  1. Metadata header (`xpend Financial Audit Report`, `Account Holder`, `Selected Period`, `Filter Scope`, `Timezone / Base Currency`).
  2. `PERIOD FINANCIAL SUMMARY` (`AMOUNT (PKR)`, `ACCOUNTING RULE`) — 8 summary rows.
  3. Optional `MONTHLY BREAKDOWN` (only when `isYearlyScope === true`) — 12 rows (`Jan..Dec`).
  4. Optional Transaction Log (`includeFullLog === true`) — 13 columns:
     `Date, Time, Status, Transaction Type, Category, Subcategory, Description, Amount, Currency, Payment Method, Account, Recurring Status, Transaction ID`
     - Dates formatted `yyyy-MM-dd`, amounts formatted `%.2f` in PKR.

### 2.8 Internationalization (6 Languages + RTL)
- Supported codes (`AppLanguage`): `en` (English, LTR), `ur` (اردو, **RTL**), `ar` (العربية, **RTL**), `es` (Español, LTR), `fr` (Français, LTR), `hi` (हिन्दी, LTR).
- Layout direction automatically switches to RTL for `ur` and `ar`.

### 2.9 Destructive & Utility Actions
- **Apply Recurring Bills & Loan Deductions:** Inserts scheduled recurring entries into the selected month (`recurring = true`, default account `acc-meezan`).
- **Reset Month:** Deletes selected month's transactions (checkbox to optionally reset that month's category budgets).
- **Clear All History:** Deletes all transactions (checkbox to optionally clear category budgets across all months).
- **Backup / Restore / Switch Storage Mode:** Accessible inside Profile.

### 2.10 Core User Flows (Step-by-Step)
1. **New User Launch:** Splash (2.6s or tap) → Welcome → 3 Intro Slides → Auth (`Sign Up` tab) → Password check pills → `Continue to Verification →` → 4-digit OTP UI → 3-Step Onboarding Wizard → Home Dashboard.
2. **Returning Signed-In User:** Splash (2.6s or tap) → Authenticated Root → Home Dashboard (or Onboarding Wizard if `onboardingCompleted === false`).
3. **Add Transaction (Manual):** Tap center `+` FAB → `AddFinancialEventSheet` → `Manual` → `ManualTxEditorModal` (select type, amount in active currency, category, subcategory, account, destination account if Transfer/Savings, date, payment method, principal/fee if Loan Repayment, recurring/loan flags, note) → Save → Room/Firestore write + UI recalculates balances, donut, budgets, and ledger.
4. **Add Transaction (Chat/Voice):** Tap center `+` FAB (or top-bar Chat icon) → `Quick Chat` or `Voice` → Speak/type phrase → AI streams structured JSON (or user taps Offline Quick Parse on error) → Draft card appears (editable) → Confirm → Persists as completed transaction.
5. **Manage Budgets:** Tap `Budgets` bottom tab → View summary banner + category budget cards (allocated, spent, remaining, progress bar, over-budget red indicator) → Edit individual category allocations or open `CategoryManagerSheet` / `PlanningKamaitiScreen`.
6. **Reports & Export:** Profile tab → Monthly Audit / Yearly Audit / Category Audit → Filter / tap monthly bars to drill down → `ExportAuditDialog` → Share UTF-8 BOM CSV file.

---

## 3. Screens & Navigation Architecture

### 3.1 Existing Route Enum (`XpendRoute`) & Tab Mapping
| Route Key | Screen Composable | Type | Parent Tab / Highlight |
|---|---|---|---|
| Pre-auth `SPLASH` | `XpendSplashScreen` | Fullscreen | Pre-auth |
| Pre-auth `WELCOME` | `XpendWelcomeScreen` | Fullscreen | Pre-auth |
| Pre-auth `INTRO_SLIDES` | `XpendIntroSlidesScreen` | Fullscreen | Pre-auth |
| Pre-auth `AUTH` | `AuthScreen` (`CREDENTIALS`, `VERIFY_EMAIL`, `FORGOT_PASSWORD`) | Fullscreen | Pre-auth |
| Gate | `OnboardingWizardScreen` | Fullscreen | Post-auth gate (`!onboardingCompleted`) |
| `HOME` | `HomeDashboardScreen` | Bottom Tab 1 | **Home** |
| `ACTIVITY` | `ActivityLedgerScreen` | Bottom Tab 2 | **Activity** |
| *(Center Notch)* | `AddFinancialEventSheet` | Center `+` FAB | Opens modal sheet |
| `BUDGETS` | `BudgetsScreen` | Bottom Tab 3 | **Budgets** |
| `PLANNING` | `PlanningKamaitiScreen` | Sub-screen | **Budgets** |
| `PROFILE` | `ProfileWealthScreen` | Bottom Tab 4 | **Profile** |
| `AUDIT_MONTHLY` | `MonthlyAuditScreen` | Sub-screen | **Profile** *(relocated from bottom bar)* |
| `AUDIT_YEARLY` | `YearlyAuditScreen` | Sub-screen | **Profile** |
| `AUDIT_CATEGORY` | `CategoryAuditScreen` | Sub-screen | **Profile** |
| `AI_CHAT` | `AiChatScreen` | Fullscreen / Push | Accessible from top bar Chat icon & `+` sheet |
| `AI_VOICE` | `AiVoiceScreen` | Fullscreen / Push | Accessible from `+` sheet |

### 3.2 Modals, Bottom Sheets & Dialogs
- **Bottom Sheets:**
  - `AddFinancialEventSheet` — 3 choice cards: `Manual`, `Quick Chat`, `Voice`.
  - `ManualTxEditorModal` — Create/edit any `XpendTxType` transaction with delete confirmation.
  - `CategoryManagerSheet` — Create, edit, reorder, archive, delete categories (icon + color picker).
- **Dialogs:**
  - `TxDoubleEntryAuditModal` — Shows debit/credit legs (`ADDED TO (+)` / `TAKEN FROM (-)`), TX ID, metadata, Edit & Delete actions.
  - `AlertsNotificationModal` — Lists upcoming recurring bills with links to Activity & Goals.
  - `ExportAuditDialog` — Scope summary, toggle full transaction log, generate & share CSV.
  - `ResetMonthConfirmDialog` — Checkbox: `"Also reset category budgets"`.
  - `ClearAllHistoryConfirmDialog` — Checkbox: `"Also clear category budgets across all months"`.
  - `AccountEditorDialog` (in Profile) — Add/edit `FinancialAccount` + opening balance + `AccountType` chips.
  - `WealthEditorDialog` (in Profile) — Edit legacy 24K Gold Value & Personal Loan Remaining.
  - `AssetItemEditorDialog` (in Profile) — Add/edit `WealthAssetItem` (`24K Gold`, `Crypto`, `Stocks`, `Property`, `Other`).
  - `GoalEditorDialog` (in Planning) — Add/edit `SavingsGoal` with positive target validation.
  - `KamaitiEditorDialog` (in Planning) — Toggle active, pool name, monthly contribution, months paid, total months, payout month.
  - Sign-out confirmation dialog (in Profile).

### 3.3 Recommended Expo Router File Hierarchy
```text
app/
├── _layout.tsx                  # Root providers: Theme, i18n/RTL, Auth, SQLite/Firestore, Fonts
├── index.tsx                    # Splash -> redirect to welcome / auth / (tabs)
├── (preauth)/
│   ├── welcome.tsx
│   ├── intro.tsx
│   └── auth.tsx                 # Tabs: Sign Up / Log In + Verify & Forgot modals
├── onboarding.tsx               # 3-step setup wizard
├── (tabs)/
│   ├── _layout.tsx              # Custom CurvedNotchBottomBar (mobile) / NavigationRail (>=700px)
│   ├── index.tsx                # Home
│   ├── activity.tsx             # Activity Ledger
│   ├── budgets.tsx              # Dedicated Budgets tab (summary + category cards + manage)
│   └── profile.tsx              # Profile, Accounts, Wealth, Settings, Backup, Audit links
├── planning.tsx                 # Savings Goals & Kamaiti Pool
├── audit/
│   ├── monthly.tsx              # Monthly Report (params: ?yearMonth=YYYY-MM)
│   ├── yearly.tsx               # Yearly Report (params: ?year=YYYY)
│   └── category.tsx             # Category Deep-Dive (params: ?categoryId=...&yearMonth=...)
├── ai/
│   ├── chat.tsx                 # Quick Chat (params: ?prefill=...)
│   └── voice.tsx                # Voice Entry
└── modals/
    ├── add-event.tsx            # presentation: 'transparentModal' / bottom sheet
    ├── tx-editor.tsx            # params: ?txId=...&initialType=EXPENSE
    └── category-manager.tsx
```

### 3.4 Responsive Layout & Back Handling
- **Breakpoint:** `width >= 700` dp/px swaps `CurvedNotchBottomBar` → left `NavigationRail` + floating `+` FAB; central content constrained to `maxWidth: 760`. Auth screen constrained to `maxWidth: 440`.
- **Android Hardware Back:** Handled in `INTRO_SLIDES` (previous slide → Welcome), `AUTH` sub-screens (`VERIFY_EMAIL` / `FORGOT_PASSWORD` → `CREDENTIALS` → Welcome), and all secondary screens (`PLANNING`, `AUDIT_*`, `AI_CHAT`, `AI_VOICE`) returning cleanly to parent tab.

---

## 4. UI/UX & Design System

### 4.1 Five-Color Botanical & Lime Palette (Exact Hex/RGBA)
**Core 5 Colors:**
| Token | Hex | Role |
|---|---|---|
| `BotanicalAlabaster` | `#FAFAF8` | Light canvas & Dark primary ink |
| `BotanicalCream` | `#F9F9D8` | Light cards/surfaces & Dark secondary ink |
| `BotanicalSage` | `#456154` | Sage Forest accents, borders, Dark cards |
| `BotanicalMoss` | `#2E3B1E` | Deep Moss light ink, Dark canvas, `onLime` ink |
| `BotanicalLime` | `#EDF886` | Electric Lime highlights, CTAs, active pill, center `+` FAB |

**Alert-Only Soft Red** *(strictly for errors, over-budget alerts, destructive actions, active mic recording)*:
- Light: `#C94A4A` (`BotanicalAlertRedLight`)
- Dark Moss: `#E57373` (`BotanicalAlertRedDark`)

**Extended Semantic Tokens (Light vs Dark Moss):**
| Token | Light Mode (Default) | Dark Moss Mode |
|---|---|---|
| `canvasTop` | `#FAFAF8` | `#2E3B1E` |
| `canvasBottom` | `rgba(249, 249, 216, 0.35)` | `#2E3B1E` |
| `glassBg` | `#F9F9D8` | `rgba(69, 97, 84, 0.86)` |
| `glassElevated` | `#FAFAF8` | `#456154` |
| `glassSubtle` | `rgba(69, 97, 84, 0.08)` | `rgba(46, 59, 30, 0.44)` |
| `glassBorder` | `rgba(69, 97, 84, 0.22)` | `rgba(237, 248, 134, 0.24)` |
| `glassBorderStrong` | `rgba(69, 97, 84, 0.50)` | `rgba(237, 248, 134, 0.48)` |
| `heroStart` / `heroEnd` | `#F9F9D8` | `#456154` |
| `heroMid` | `#FAFAF8` | `#2E3B1E` |
| `navBg` | `rgba(250, 250, 248, 0.90)` | `rgba(46, 59, 30, 0.90)` |
| `inputBg` | `#FAFAF8` | `rgba(46, 59, 30, 0.78)` |
| `textPrimary` | `#2E3B1E` | `#FAFAF8` |
| `textSecondary` | `#456154` | `#F9F9D8` |
| `textMuted` | `rgba(69, 97, 84, 0.68)` | `rgba(249, 249, 216, 0.68)` |
| `mint` (income/healthy) | `#456154` | `#EDF886` |
| `rose` (alerts/error) | `#C94A4A` | `#E57373` |
| `purple` (accent) | `#2E3B1E` | `#EDF886` |
| `cyan` (neutral transfer) | `#456154` | `#F9F9D8` |
| `amber` (bills/warning) | `#456154` | `#F9F9D8` |
| `lime` | `#EDF886` | `#EDF886` |
| `onLime` | `#2E3B1E` | `#2E3B1E` |
| `onAccent` | `#FAFAF8` | `#2E3B1E` |
| `expenseInk` | `#456154` | `#F9F9D8` |

**Pie / Donut Category Palette ONLY (`CategoryChartPalette`):**
`#8B5CF6`, `#F43F5E`, `#3B82F6`, `#38BDF8`, `#10E584`, `#FBBF24`, `#EC4899`, `#6366F1`  
*(All other UI outside the pie/donut & category dot color picker strictly uses the 5-color Botanical palette + Alert Red.)*

**Ambient Canvas Radial Glows:**
- Light: top-right `#EDF886` @ `0.30` (`center=(0.85w, 0.10h)`, `r=0.48*maxDim`), bottom-left `#F9F9D8` @ `0.70` (`center=(0.14w, 0.78h)`, `r=0.45*maxDim`).
- Dark Moss: top-right `#456154` @ `0.40`, bottom-left `#EDF886` @ `0.10`.

**Theme Toggle Behavior:** Default theme on fresh install is `LIGHT` (`AppThemeMode.LIGHT`). Enum supports `SYSTEM | LIGHT | DARK`; top-bar toggle switches Light ↔ Dark Moss and persists immediately.

### 4.2 Typography
- **Font Families:** `Plus Jakarta Sans` (400, 500, 600, 700, 800) + `JetBrains Mono` (400, 500, 700). All numeric amounts use `fontVariant: ['tabular-nums']` (`fontFeatureSettings: "tnum"`).
- **Scale:**
| Style | Font | Weight | Size | Line Height | Letter Spacing |
|---|---|---|---|---|---|
| `displaySmall` | Plus Jakarta Sans | 800 | `32` | `38` | `-0.5` |
| `headlineMedium` | Plus Jakarta Sans | 800 | `24` | `30` | `-0.3` |
| `headlineSmall` | Plus Jakarta Sans | 700 | `20` | `26` | `-0.2` |
| `titleLarge` | Plus Jakarta Sans | 800 | `18` | `24` | `0` |
| `titleMedium` | Plus Jakarta Sans | 700 | `15` | `20` | `0` |
| `titleSmall` | Plus Jakarta Sans | 600 | `13` | `18` | `0` |
| `bodyLarge` | Plus Jakarta Sans | 400 | `14` | `20` | `0` |
| `bodyMedium` | Plus Jakarta Sans | 400 | `13` | `18` | `0` |
| `bodySmall` | Plus Jakarta Sans | 400 | `12` | `16` | `0` |
| `labelLarge` | Plus Jakarta Sans | 700 | `13` | `18` | `0` |
| `labelMedium` | Plus Jakarta Sans | 600 | `11.5` | `15` | `0` |
| `labelSmall` | Plus Jakarta Sans | 600 | `10.5` | `13` | `+0.2` |
| `Ledger.heroAmount` | Plus Jakarta Sans | 800 | `28` | `32` | `tnum` |
| `Ledger.cardAmount` | Plus Jakarta Sans | 800 | `17` | `22` | `tnum` |
| `Ledger.rowAmount` | Plus Jakarta Sans | 700 | `14` | `18` | `tnum` |
| `Ledger.axisLabel` | JetBrains Mono | 500 | `10.5` | `14` | `tnum` |

### 4.3 Spacing, Radii, Elevation & Custom Geometry
- **Shape Tokens (`XpendShapes`):** `small: 12`, `medium: 18`, `large: 22`, `extraLarge: 26`.
- **Component Dimensions:**
  - `GlassCard`: radius `20`, padding `14`, border `1`, elevation/shadow `4` (light) / `8` (dark).
  - `HeroBalanceCard`: radius `24`, padding `16`, shadow `10`.
  - `CtaGradientButton`: radius `16`, height `48`, lime fill (`#EDF886`) with `#2E3B1E` text.
  - `XpendLogoEmblem`: `34×34`, radius `10`, `"x"` in `#EDF886` on moss-to-sage gradient (`28×28`/`r=8` in Auth; `96×96`/`r=28` in Splash).
  - **Minimum touch target:** `48×48` on all interactive buttons, chips, and icon buttons.
- **Frosted Top Bar (`XpendFrostedTopBar`):**
  - Translucent backdrop (`navBg`) with `18px` Gaussian blur behind foreground content (use `expo-blur` `BlurView` on iOS/Web/Android API 31+, translucent fallback on older Android).
  - Bottom hairline divider: `0.8px` `glassBorderStrong`.
  - Right actions: Quick Chat icon (`mint`) + Light/Dark toggle icon (`textPrimary`).
- **Curved Center Notch Bottom Bar (`XpendCurvedNotchBottomBar`):**
  - Implement via `react-native-svg` `<Path>` using exact Bézier geometry:
    - `fabRadius = 27` (54×54 circular FAB in `#EDF886`, `+` icon `28px` in `#2E3B1E`, shadow `8`)
    - `cutoutMargin = 7` → `notchRadius = 34`
    - `cornerRadius = Math.min(20, width * 0.08, height * 0.35)`
    - `shoulder = notchRadius * 0.48` (`16.32`)
    - `outerSpread = Math.min(notchRadius + shoulder, cx - cornerRadius - 4)`
    - `depth = Math.min(39, height * 0.72)`
    - Surface top padding: `22` (so the raised FAB sits cleanly inside the cutout with **zero side background strips**!).
    - Top edge cubic Bézier control points:
      - Left curve: `C (cx - notchRadius * 0.85, 0), (cx - notchRadius * 1.05, depth), (cx, depth)`
      - Right curve: `C (cx + notchRadius * 1.05, depth), (cx + notchRadius * 0.85, 0), (cx + outerSpread, 0)`
    - Top border stroke: `1px` `glassBorderStrong`.
    - Active tab pill: `#EDF886` rounded rect (`radius=14`, `ph=12`, `pv=4`), icon `21px` `#2E3B1E`; inactive icon `textSecondary`. Label `10.5px` (800 selected / 500 unselected).

### 4.4 Icons
- **Navigation Icons (Material Rounded / Outlined):** `Home`, `ReceiptLong` (Activity), `AccountBalanceWallet` (Budgets), `Person` (Profile), `Add`, `Chat`, `LightMode`, `DarkMode`, `Mic`, `Stop`, `GraphicEq`, `Send`, `Refresh`, `AutoFixHigh`, `Download`, `Tune`, `ContentCopy`, `Repeat`, `KeyboardArrowLeft/Right`, `Visibility`/`VisibilityOff`, `Lock`, `Check`, `Close`, `Edit`, `DeleteOutline`, `AccountBalance`, `ErrorOutline`, `CalendarMonth`.
- **19 Category Icon Keys (`availableCategoryIcons`):**
  `home`, `shopping_cart`, `bolt`, `directions_car`, `restaurant`, `medical_services`, `shopping_bag`, `movie`, `school`, `savings`, `flight`, `fitness_center`, `pets`, `card_giftcard`, `account_balance`, `payments`, `work`, `trending_up`, `more_horiz`. *(Note: Starter category `cat_business` uses icon key `"store"`, which isn't in the 19-item list and falls back to `more_horiz`!)*
- Map to `@expo/vector-icons` (`MaterialIcons` / `MaterialCommunityIcons`).

### 4.5 Charts, Animations & States
- **Donut Chart:** Stroke width `21`, gap `2.2°` between slices, starts at `-90°`, focused slice adds `+3` stroke width and dims others to `alpha=0.26`. Tap slice to isolate category. Center text shows focused category or `"Total"`.
- **Daily Trend Sparkline:** Height `82`, vertical gradient fill (`strokeColor @ 0.36 → transparent`), stroke `2.4` rounded cap/join, footer labels: `Day 1`, `Peak: Day X (Rs. Y)`, `Day N`.
- **Yearly Grouped Bars:** Height `106`, max bar height `80`, min visible `4`, bar width `6`, pair gap `2`, top radius `3`, `Income` (`mint`) vs `Expenses` (`expenseInk`). Tap any month bar to jump to that month.
- **Splash Animations:** Emblem vertical float `0 → -8px` (`1600ms` reverse ease-in-out); pulsing ring scale `0.88 → 1.68` & alpha `0.65 → 0` (`2200ms` repeat).
- **Empty / Error / Loading States:**
  - `LedgerEmptyState`: rounded `20` card with icon inside `primaryContainer` box, centered title + subtitle.
  - `ErrorBannerCard`: rounded `16` `errorContainer` box with `ErrorOutline` icon.
  - Auth loading spinner (`22px`) and Google button inline spinner (`20px`).
  - Chat error bubbles include `"Retry"` and `"Offline Quick Parse"` action affordances.

---

## 5. Data Models & Database / Storage Schema

### 5.1 TypeScript-Ready Interfaces
```ts
export type EntryType = 'EXPENSE' | 'INCOME';
export type XpendTxType = 'INCOME' | 'EXPENSE' | 'TRANSFER' | 'SAVINGS' | 'INVESTMENT' | 'LOAN_REPAYMENT';
export type TxStatus = 'COMPLETED' | 'CANCELLED';
export type AccountType = 'BANK' | 'WALLET' | 'CASH' | 'SAVINGS';
export type PaymentMethod = 'CARD' | 'CASH' | 'BANK' | 'WALLET';
export type CurrencyCode = 'PKR' | 'USD' | 'EUR' | 'GBP' | 'INR' | 'AED' | 'JPY' | 'CAD' | 'AUD';
export type LanguageCode = 'en' | 'ur' | 'ar' | 'es' | 'fr' | 'hi';
export type StorageMode = 'UNDECIDED' | 'GOOGLE_CLOUD' | 'LOCAL_DEVICE';
export type AppThemeMode = 'SYSTEM' | 'LIGHT' | 'DARK';

export interface IncomeStreamEntry {
  type: string;
  label: string;
  monthlyAmount: number;
}

export interface WealthAssetItem {
  id: string;
  name: string;
  category: string; // '24K Gold' | 'Crypto' | 'Stocks' | 'Property' | 'Other'
  valuePkr: number;
}

export interface UserProfile {
  id: string;
  userId: string;
  displayName: string;
  profileRole: string; // default 'Salaried Professional'
  languageCode: LanguageCode; // default 'en'
  currencyCode: CurrencyCode; // default 'PKR'
  monthlyTargetBudget: number;
  seededDefaults: boolean;
  country: string; // default 'Pakistan'
  timezone: string; // default 'Asia/Karachi'
  aiConsent: boolean; // default true
  entryModesCsv: string; // default 'Manual,Xpend Chat,Xpend Voice'
  incomeSourcesCsv: string;
  monthlySalaryEstimate: number;
  monthlyFreelanceEstimate: number;
  salaryEmployer: string;
  freelancePlatform: string;
  goldValue: number;
  loanRemaining: number;
  incomeStreamsJson: string; // JSON.stringify(IncomeStreamEntry[])
  assetsJson: string; // JSON.stringify(WealthAssetItem[])
  onboardingCompleted: boolean;
  createdAt?: number | string | null;
  updatedAt?: number | string | null;
}

export interface FinanceCategory {
  id: string;
  name: string;
  type: EntryType;
  iconKey: string; // default 'more_horiz'
  colorHex: number; // e.g. 0xFF8B5CF6
  sortOrder: number;
  archived: boolean;
  recurring: boolean;
  loan: boolean;
  createdAt?: number | string | null;
  updatedAt?: number | string | null;
}

export interface MonthlyBudget {
  id: string; // `${yearMonth}_${categoryId}`
  yearMonth: string; // 'YYYY-MM'
  categoryId: string;
  allocatedAmount: number;
  createdAt?: number | string | null;
  updatedAt?: number | string | null;
}

export interface FinanceTransaction {
  id: string;
  amount: number; // Stored in PKR!
  type: EntryType;
  xpendType: XpendTxType | '';
  status: TxStatus;
  categoryId: string;
  categoryName: string;
  subcategory: string;
  title: string;
  dateMillis: number;
  timeLabel: string; // 'HH:mm'
  yearMonth: string; // 'YYYY-MM'
  year: number;
  accountId: string; // default 'acc-meezan'
  toAccountId?: string | null;
  paymentMethod: PaymentMethod;
  paymentMethodLabel: string;
  note: string;
  principalAmount: number;
  feeAmount: number;
  recurring: boolean;
  loan: boolean;
  createdAt?: number | string | null;
  updatedAt?: number | string | null;
}

export interface FinancialAccount {
  id: string;
  name: string;
  type: AccountType;
  openingBalance: number;
  colorHex: number;
  enabled: boolean;
  sortOrder: number;
}

export interface SavingsGoal {
  id: string;
  name: string;
  savedAmount: number;
  targetAmount: number;
  deadline: string;
  deadlineNote: string;
}

export interface KamaitiGroup {
  id: string; // default 'kamaiti-default'
  active: boolean;
  groupName: string;
  monthlyContribution: number;
  totalPool: number;
  monthsPaid: number;
  totalMonths: number;
  payoutMonth: string;
  accruedReceivable: number;
}

export interface RecurringBill {
  id: string;
  name: string;
  amount: number;
  dueLabel: string;
  accountName: string;
}

export interface AiParsedTransactionDraft {
  id: string;
  type: XpendTxType;
  amount: number; // PKR
  category: string;
  subcategory: string;
  title: string;
  accountId: string;
  toAccountId?: string | null;
  paymentMethodLabel: string;
  confidenceLabel: string;
  isOfflineFallback: boolean;
}

export interface ChatMessageItem {
  id: string;
  isUser: boolean;
  text: string;
  isError?: boolean;
  errorTitle?: string | null;
  recoveryHint?: string | null;
  promptForRetry?: string | null;
  canParseOffline?: boolean;
}
```

### 5.2 Local Persistence Schema (`eye_for_income_local.db`, Room v3 → `expo-sqlite`)
**9 SQLite Tables:**
1. `local_accounts` — PK: `userId`; UNIQUE INDEX: `emailNormalized` (`displayName`, `passwordSalt`, `passwordHash`, `createdAtMillis`).
2. `local_profiles` — PK: `userId` (all `UserProfile` fields + `createdAtMillis`, `updatedAtMillis`).
3. `local_categories` — PK: `(userId, id)`.
4. `local_budgets` — PK: `(userId, id)` (id format: `${yearMonth}_${categoryId}`).
5. `local_transactions` — PK: `(userId, id)`; INDEX: `(userId, year)`, `(userId, yearMonth)`.
6. `local_financial_accounts` — PK: `(userId, id)`.
7. `local_savings_goals` — PK: `(userId, id)`.
8. `local_kamaiti` — PK: `userId`.
9. `local_recurring_bills` — PK: `(userId, id)`.

**Starter Seed Records:**
- **11 Categories (`StarterCategories.defaults`):**
  - Expense (`101,000 PKR` total default budgets): `cat_housing` (40,000, recurring), `cat_food` (18,000), `cat_transport` (12,000), `cat_travel` (8,000), `cat_shopping` (10,000), `cat_utilities` (8,000, recurring), `cat_health` (5,000).
  - Income: `cat_salary` (recurring), `cat_freelance`, `cat_business`, `cat_other_income`.
- **4 Sample Accounts (`StarterAccounts.defaults`):** `acc-meezan` (`BANK`, 165,000), `acc-sadapay` (`WALLET`, 42,500), `acc-cash` (`CASH`, 18,000), `acc-savings` (`SAVINGS`, 110,000).
- **4 Blank Accounts (`blankTemplates`):** `Primary Bank`, `Mobile Wallet`, `Cash in Wallet`, `Savings Pot` (all `0.0`).
- **2 Sample Goals:** `goal-1` (`Emergency Reserve (6 Months)`, 340k/500k, `Jun 2027`), `goal-2` (`Honda Civic Upgrade Fund`, 650k/1.8M, `Dec 2027`).
- **3 Sample Recurring Bills:** `bill-1` (`StormFiber Internet`, 4,850, `18 Dec`), `bill-2` (`SNGPL Winter Gas Bill`, 6,400, `22 Dec`), `bill-3` (`Kamaiti Installment #7`, 20,000, `25 Dec`).

**Key-Value Session Store (`SharedPreferences` `"xpend_session_prefs"` → `AsyncStorage` / `expo-secure-store`):**
| Key | Type | Default | Purpose |
|---|---|---|---|
| `storage_mode` | string | `'UNDECIDED'` | `UNDECIDED \| GOOGLE_CLOUD \| LOCAL_DEVICE` |
| `theme_mode` | string | `'LIGHT'` | `SYSTEM \| LIGHT \| DARK` |
| `local_uid` | string \| null | `null` | Active local vault user ID |
| `local_email` | string | `''` | Active local vault normalized email |
| `local_name` | string | `''` | Active local vault display name |
| `intro_seen` | boolean | `false` | Skips Welcome + Intro Slides after first visit |

### 5.3 Firebase Firestore Schema & Zero-Trust Rules
- **Database:** Named Firestore DB (`firestore_database_id`).
- **Document Paths:**
  - `/users/{userId}` — `UserProfile` core subset only: `userId`, `displayName` (<=50), `profileRole` (<=40), `languageCode` (allowlist of 6), `currencyCode` (allowlist of 9), `monthlyTargetBudget` (0..1e9), `seededDefaults`, `createdAt`, `updatedAt`.
  - `/users/{userId}/categories/{categoryId}` — `name` (1..40), `type` (`EXPENSE|INCOME`), `iconKey` (1..32), `colorHex` (`0..4294967295`), `sortOrder` (`0..10000`), `archived`, `recurring`, `loan`, `createdAt`, `updatedAt`.
  - `/users/{userId}/budgets/{yearMonth}_{categoryId}` — `yearMonth` (`^\d{4}-\d{2}$`), `categoryId`, `allocatedAmount` (0..1e9), `createdAt`, `updatedAt`.
  - `/users/{userId}/transactions/{transactionId}` — `amount` (`>0..1e9`), `type` (`EXPENSE|INCOME`), `categoryId`, `dateMillis` (`>0`), `yearMonth`, `year` (`1970..2100`), `paymentMethod` (`CASH|CARD|BANK|WALLET`), `note` (<=160), `recurring`, `loan`, `createdAt`, `updatedAt`.
- **Global Rules Constraints:** Default deny; `isOwner(userId)` required; ID regex `^[a-zA-Z0-9_\-]+$` (1..128 chars); `createdAt` immutable on update; server timestamps must satisfy `ts <= request.time`; `hasOnly(...)` strictly blocks unlisted fields.

### 5.4 Gemini Structured JSON Response Schema (`AiAssistantRepository`)
```json
{
  "type": "object",
  "required": ["assistantReply", "hasTransaction", "txType", "amount", "category", "subcategory", "title"],
  "properties": {
    "assistantReply": { "type": "string" },
    "hasTransaction": { "type": "boolean" },
    "txType": { "type": "string", "enum": ["EXPENSE", "INCOME", "TRANSFER", "SAVINGS", "INVESTMENT", "LOAN_REPAYMENT"] },
    "amount": { "type": "number", "description": "In user active display currency (0.0 if missing)" },
    "category": { "type": "string" },
    "subcategory": { "type": "string" },
    "title": { "type": "string" },
    "accountHint": { "type": "string" },
    "toAccountHint": { "type": "string" },
    "paymentMethod": { "type": "string" },
    "confidence": { "type": "string" }
  }
}
```
*(In RN/Expo Web, route Gemini calls through a lightweight server proxy or Firebase AI Logic JS SDK with App Check to avoid exposing keys in client bundles.)*

---

## 6. Native Dependencies & Hardware APIs

### 6.1 Permissions (`AndroidManifest.xml`)
- `android.permission.INTERNET` (install-time) — Firebase Auth, Firestore, AI Logic, online speech.
- `android.permission.RECORD_AUDIO` (runtime) — Voice entry dictation (`AiVoiceScreen`).
- `<queries>` intents: `android.speech.RecognitionService`, `android.speech.action.RECOGNIZE_SPEECH`.
- `FileProvider` (`${applicationId}.fileprovider`) — sharing generated CSV files.

### 6.2 Library Mapping (Android → Expo / React Native Web)
| Android Library (Version) | Purpose | Recommended Expo / RN Web Equivalent |
|---|---|---|
| Jetpack Compose BOM (`2024.09.00`) + Material 3 | UI framework | React Native + Expo SDK + custom Botanical token theme |
| `androidx.lifecycle` (`2.8.7`) / StateFlow | State & lifecycle | Zustand or React Context + `useMemo` |
| `androidx.room` (`2.7.0`, KSP `2.3.14`) | Offline SQLite DB | `expo-sqlite` (native) + `wa-sqlite` / IndexedDB / Dexie (web) |
| `SharedPreferences` | Session & theme prefs | `@react-native-async-storage/async-storage` (+ `expo-secure-store` for sensitive tokens) |
| `PBKDF2WithHmacSHA256` (`javax.crypto`) | Local password hashing | `@noble/hashes` (`pbkdf2`) or `expo-crypto` + Web Crypto API |
| `firebase-bom` (`35.1.0`): `auth`, `firestore`, `ai`, `appcheck` | Cloud auth, DB, Gemini AI | `firebase` JS SDK v11+ (Auth, Firestore, AI Logic, App Check) or `@react-native-firebase/*` (native builds) |
| `androidx.credentials` (`1.5.0`) + `googleid` (`1.1.1`) | Google Sign-In | `expo-auth-session` / `@react-native-google-signin/google-signin` + Firebase `signInWithPopup` (Web) |
| `android.speech.SpeechRecognizer` | Voice-to-text dictation | `expo-speech-recognition` (iOS/Android) + Web Speech API (`window.SpeechRecognition`) |
| `FileProvider` + `ACTION_SEND` | CSV export & share | `expo-file-system` + `expo-sharing` (native) / Blob download `<a download>` (web) |
| Custom `Canvas` / `Shape` | Donut, sparkline, curved notch bar | `react-native-svg` |
| `Modifier.blur(18.dp)` | Frosted top bar | `expo-blur` (`BlurView`) + CSS `backdrop-filter: blur(18px)` (web) |
| Material Icons Core & Extended | Vector icons | `@expo/vector-icons` (`MaterialIcons`) |
| Bundled `.ttf` fonts | Plus Jakarta Sans & JetBrains Mono | `expo-font` + `@expo-google-fonts/plus-jakarta-sans` & `@expo-google-fonts/jetbrains-mono` |
| `kotlinx.coroutines` (`1.10.2`) | Async/timeout/cancel | Native Promises + `AbortController` |

---

## 7. Environment Variables & Configuration

> **Security Note:** Only variable names and config file locations are listed below. No literal secret values are included.

### 7.1 Android Project Config Files (Source)
- `app/google-services.json` — Firebase project identifiers and OAuth client config (generates `default_web_client_id`).
- `app/src/main/res/values/firebase_applet_config.xml` — contains:
  - `firestore_database_id` (named Firestore database ID)
  - `recaptcha_site_key` (App Check reCAPTCHA Enterprise site key for release builds)
- `.env` / `.env.example` (managed via Secrets Gradle Plugin; `FIREBASE_APPCHECK_DEBUG_TOKEN` intentionally ignored from `BuildConfig`).
- `Intent` extra `FIREBASE_APPCHECK_DEBUG_TOKEN` — injected by AI Studio runtime into debug builds only.
- Signing env vars used in `release` buildType: `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`.

### 7.2 Recommended Expo Environment Variables (`.env.example`)
```env
EXPO_PUBLIC_FIREBASE_API_KEY=
EXPO_PUBLIC_FIREBASE_AUTH_DOMAIN=
EXPO_PUBLIC_FIREBASE_PROJECT_ID=
EXPO_PUBLIC_FIREBASE_STORAGE_BUCKET=
EXPO_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=
EXPO_PUBLIC_FIREBASE_APP_ID=
EXPO_PUBLIC_FIREBASE_DATABASE_ID=
EXPO_PUBLIC_RECAPTCHA_SITE_KEY=
EXPO_PUBLIC_GOOGLE_WEB_CLIENT_ID=
EXPO_PUBLIC_GOOGLE_IOS_CLIENT_ID=
EXPO_PUBLIC_GOOGLE_ANDROID_CLIENT_ID=
```
*(In Expo, prefix only safe client-side Firebase/OAuth identifiers with `EXPO_PUBLIC_`. Keep any server proxy Gemini API keys strictly server-side without `EXPO_PUBLIC_`.)*

---

## 8. Known Issues, Limitations & Future Improvements

Fix these verified defects during the React Native rebuild:

1. **Cloud Mode Schema Mismatch / Data Loss (CRITICAL):** `firestore.rules` uses strict `hasOnly(...)` allowing only legacy fields. As a result, `FinanceRepository` drops extended transaction fields (`xpendType`, `status`, `categoryName`, `subcategory`, `title`, `timeLabel`, `accountId`, `toAccountId`, `paymentMethodLabel`, `principalAmount`, `feeAmount`), extended `UserProfile` fields (`country`, `timezone`, `aiConsent`, `incomeStreamsJson`, `assetsJson`, `goldValue`, `loanRemaining`, `onboardingCompleted`, etc.), and **never syncs** `financial_accounts`, `savings_goals`, `kamaiti`, or `recurring_bills` to Firestore (even during Backup/Restore). **Fix:** Expand Firestore schema & rules + add subcollections for accounts, goals, Kamaiti, and bills.
2. **Fake 4-Digit Email Verification OTP (`AuthScreen.kt`):** The `VERIFY_EMAIL` subscreen accepts **any 4 digits** while `secondsLeft > 0` without dispatching an email or validating a code, AND inserts the local account into SQLite *before* verification completes. **Fix:** Remove the fake OTP step for local-only accounts, or back cloud email verification with Firebase `sendEmailVerification()`.
3. **Cloud `loadSampleDataset` & `saveTransaction` Bugs:**
   - Sample transactions uploaded to Firestore omit `xpendType`, `status`, `accountId`, `toAccountId`, `principalAmount`, `feeAmount`, `subcategory`, and `title`, collapsing `TRANSFER`/`SAVINGS`/`INVESTMENT`/`LOAN_REPAYMENT` into `EXPENSE` after reload.
   - `RoomFinanceDataSource.loadSampleDataset` forgets to seed `StarterAccounts.defaultBills`.
   - `FinanceRepository.saveTransaction` flattens `note` with `title` (`cleanNote = (title.ifBlank { note }).trim().take(160)`).
4. **App Check Invalid Token in Sideloaded Debug APKs:** Sideloaded debug builds don't receive the host runtime's `FIREBASE_APPCHECK_DEBUG_TOKEN` Intent extra, generating an unregistered debug token and causing `"Firebase App Check token is invalid"` in Quick Chat. **Fix:** Register debug tokens per device/build flavor or configure a secure backend proxy endpoint for AI requests.
5. **Transaction ID Formatting Bug (`RoomFinanceDataSource.kt:767`):** Generates `"TX-${ym.takeLast(2)}${ym.takeLast(2)}-..."` repeating the **month twice** (e.g., `TX-1212-...` instead of `TX-2612-...`). **Fix:** Use `year.slice(-2) + month`.
6. **Hardcoded Static FX Rates & CSV Currency:** `FX_RATES_FROM_PKR` are hardcoded constants; `CsvExportEngine` hardcodes `"PKR"` regardless of active display currency. **Fix:** Support optional live FX fetch (with cached fallback) and record original transaction currency + FX snapshot at write time.
7. **Hardcoded Legacy Defaults & Category Icon Key Gap:**
   - SQLite database file still named `"eye_for_income_local.db"`.
   - `FinControlViewModel.monthlyTargetBudget` falls back to `99000.0` (while starter expense budgets sum to `101000.0`).
   - `applyRecurringAndLoanEntries` hardcodes `accountId = "acc-meezan"`.
   - Starter category `cat_business` uses icon key `"store"`, which is missing from `availableCategoryIcons` (falls back to `more_horiz`).
   - `MIGRATION_1_2` seeds hardcoded sample defaults (`Systems Limited`, `185000.0`, `65000.0`).
8. **No Real Local Password Reset:** `FORGOT_PASSWORD` only checks whether the email exists locally; no recovery key or encrypted backup phrase exists. **Fix:** Offer recovery code generation or guide users to Google Cloud accounts for real password recovery.
9. **Incomplete Localization:** Only core strings in `AppStrings.kt` are localized across the 6 languages; many modals, onboarding labels, chart labels, and error banners remain hardcoded in English. **Fix:** Move 100% of copy into `i18next` / `react-i18next` JSON bundles.
10. **Android Backup Rules Empty:** `backup_rules.xml` is empty comments, meaning Android Auto Backup behavior isn't tuned.
11. **Voice Engine Availability:** `SpeechRecognizer` fails on emulators/devices lacking Google Speech Services (`ERROR_CLIENT` / `ERROR_SERVER`). On RN Web, note `SpeechRecognition` is Chromium-only; always keep the editable transcript + manual chip fallback prominent.
12. **Liquid Balance / Stage Diagnosis Semantics:** `computeTotalLiquidBalance` includes `SAVINGS` accounts (overlapping with `totalSavingsBalance`), and `diagnoseStage()` evaluates only monthly income without factoring in expenses or debt ratio.
13. **Duplicated Repository Logic:** `applyRecurringAndLoanEntries` and `completeOnboarding` are duplicated between `RoomFinanceDataSource` and `FinanceRepository` with subtle behavioral drift. **Fix:** Unify behind a single shared TypeScript repository engine with pluggable storage adapters.
14. **Destructive Local Migration Risk:** Room uses `fallbackToDestructiveMigration(dropAllTables = true)`. **Fix:** Enforce explicit versioned SQL migrations in `expo-sqlite` with pre-migration backup.
15. **Performance & Blur Fallbacks:** `observeAllTransactions` loads the entire history into memory for balance/net-worth calculations; `Home` & `Activity` lack pagination/virtualization; `Modifier.blur(18.dp)` only renders on Android 12+ (API 31+). **Fix:** Use `FlashList`/`SectionList`, SQL aggregate queries for balances/summaries, and CSS `backdrop-filter` / `expo-blur` with clean translucent fallbacks.

---

### Quick Parity Checklist for Kickoff
- [ ] Configure 5-color Botanical + Lime theme (Light default + Dark Moss toggle) and Alert Red strictly for errors/over-budget.
- [ ] Bundle `Plus Jakarta Sans` + `JetBrains Mono` with `tabular-nums`.
- [ ] Implement SVG `CurvedNotchBottomBar` (zero side strip) + `FrostedTopBar` + `>= 700px` `NavigationRail`.
- [ ] Implement unified repository schema syncing **all 9 entities** cleanly across SQLite + Firestore.
- [ ] Port `AuditEngine` integer paisa math, FX table, CSV BOM export, and Roman Urdu offline parser **with unit tests**.
- [ ] Implement AI Chat (streaming structured JSON + 6-msg history + failover + Offline Quick Parse) and Voice capture.
