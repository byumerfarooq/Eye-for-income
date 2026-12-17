package com.example.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

object AuditEngine {
    const val FX_PKR_PER_USD = 278.5
    private val FX_RATES_FROM_PKR = mapOf(
        "PKR" to 1.0,
        "USD" to 1.0 / 278.5,
        "EUR" to 1.0 / 302.0,
        "GBP" to 1.0 / 354.0,
        "INR" to 1.0 / 3.30,
        "AED" to 1.0 / 75.8,
        "JPY" to 1.0 / 1.82,
        "CAD" to 1.0 / 201.0,
        "AUD" to 1.0 / 181.0
    )

    val SHORT_MONTHS = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    val FULL_MONTHS = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    fun toPaisa(amount: Double): Long =
        if (amount.isNaN() || amount.isInfinite()) 0L else (amount * 100.0).roundToLong()

    fun fromPaisa(paisa: Long): Double = paisa / 100.0

    fun convertFromPkr(pkrAmount: Double, currencyCode: String): Double {
        val factor = FX_RATES_FROM_PKR[currencyCode] ?: 1.0
        return pkrAmount * factor
    }

    fun convertToPkr(displayAmount: Double, currencyCode: String): Double {
        val factor = FX_RATES_FROM_PKR[currencyCode] ?: 1.0
        return if (factor == 0.0) displayAmount else displayAmount / factor
    }

    fun formatMoney(
        pkrAmount: Double,
        currency: CurrencyOption,
        showDecimals: Boolean = false
    ): String {
        val converted = convertFromPkr(pkrAmount, currency.code)
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = if (showDecimals) 2 else 0
            maximumFractionDigits = if (showDecimals) 2 else 0
        }
        val sign = if (converted < 0) "-" else ""
        val absFormatted = nf.format(kotlin.math.abs(converted))
        return "$sign${currency.symbol}$absFormatted"
    }

    fun getDoubleEntryLegs(
        tx: FinanceTransaction,
        accountsById: Map<String, FinancialAccount>,
        categoriesById: Map<String, FinanceCategory>,
        currency: CurrencyOption
    ): DoubleEntryLegs {
        val fromName = accountsById[tx.accountId]?.name ?: "Primary Account"
        val toName = tx.toAccountId?.let { accountsById[it]?.name } ?: "Destination Account"
        val catLabel = categoriesById[tx.categoryId]?.name ?: tx.categoryName.ifBlank { "General" }
        return when (tx.resolvedXpendType()) {
            XpendTxType.INCOME -> DoubleEntryLegs(
                debit = "$fromName (+)",
                credit = "Income: $catLabel (-)"
            )
            XpendTxType.TRANSFER -> DoubleEntryLegs(
                debit = "$toName (+)",
                credit = "$fromName (-)"
            )
            XpendTxType.SAVINGS -> DoubleEntryLegs(
                debit = "${tx.toAccountId?.let { accountsById[it]?.name } ?: "Savings Pot"} (+)",
                credit = "$fromName (-)"
            )
            XpendTxType.INVESTMENT -> DoubleEntryLegs(
                debit = "Asset: $catLabel (+)",
                credit = "$fromName (-)"
            )
            XpendTxType.LOAN_REPAYMENT -> {
                val principal = if (tx.principalAmount > 0.0) tx.principalAmount else tx.amount
                val fee = tx.feeAmount.coerceAtLeast(0.0)
                DoubleEntryLegs(
                    debit = "Liability Principal (${formatMoney(principal, currency)}) + Fee (${formatMoney(fee, currency)})",
                    credit = "$fromName (-)"
                )
            }
            XpendTxType.EXPENSE -> DoubleEntryLegs(
                debit = "Expense: $catLabel (+)",
                credit = "$fromName (-)"
            )
        }
    }

    fun computeAccountBalance(
        account: FinancialAccount,
        allTransactions: List<FinanceTransaction>
    ): Double {
        var paisa = toPaisa(account.openingBalance)
        for (tx in allTransactions) {
            if (tx.resolvedStatus() != TxStatus.COMPLETED) continue
            val amtP = toPaisa(tx.amount)
            when (tx.resolvedXpendType()) {
                XpendTxType.INCOME -> {
                    if (tx.accountId == account.id) paisa += amtP
                }
                XpendTxType.EXPENSE,
                XpendTxType.INVESTMENT,
                XpendTxType.LOAN_REPAYMENT -> {
                    if (tx.accountId == account.id) paisa -= amtP
                }
                XpendTxType.TRANSFER,
                XpendTxType.SAVINGS -> {
                    if (tx.accountId == account.id) paisa -= amtP
                    if (tx.toAccountId == account.id) paisa += amtP
                }
            }
        }
        return fromPaisa(paisa)
    }

    fun computeTotalLiquidBalance(
        accounts: List<FinancialAccount>,
        allTransactions: List<FinanceTransaction>
    ): Double {
        var totalP = 0L
        for (acc in accounts) {
            if (acc.enabled) {
                totalP += toPaisa(computeAccountBalance(acc, allTransactions))
            }
        }
        return fromPaisa(totalP)
    }

    fun computeTotalSavingsBalance(
        accounts: List<FinancialAccount>,
        allTransactions: List<FinanceTransaction>
    ): Double {
        val savingsAccs = accounts.filter { it.enabled && it.type == AccountType.SAVINGS }
        var totalP = 0L
        for (acc in savingsAccs) {
            totalP += toPaisa(computeAccountBalance(acc, allTransactions))
        }
        return fromPaisa(totalP)
    }

    fun computeNetWorth(
        accounts: List<FinancialAccount>,
        allTransactions: List<FinanceTransaction>,
        goldValue: Double,
        kamaiti: KamaitiGroup?,
        loanRemaining: Double,
        extraAssetsValue: Double = 0.0
    ): Double {
        val liquidP = toPaisa(computeTotalLiquidBalance(accounts, allTransactions))
        val goldP = toPaisa(goldValue.coerceAtLeast(0.0))
        val extraAssetsP = toPaisa(extraAssetsValue.coerceAtLeast(0.0))
        val kamaitiP = if (kamaiti?.active == true) toPaisa(kamaiti.accruedReceivable) else 0L
        val debtP = toPaisa(loanRemaining.coerceAtLeast(0.0))
        return fromPaisa(liquidP + goldP + extraAssetsP + kamaitiP - debtP)
    }

    fun summarizeTransactions(txList: List<FinanceTransaction>): AuditPeriodSummary {
        var incomeP = 0L
        var expenseP = 0L
        var financingFeeP = 0L
        var principalPaidP = 0L
        var transferP = 0L
        var savingsP = 0L
        var investmentP = 0L
        var completedCount = 0

        for (tx in txList) {
            if (tx.resolvedStatus() != TxStatus.COMPLETED) continue
            completedCount++
            val amtP = toPaisa(tx.amount)
            when (tx.resolvedXpendType()) {
                XpendTxType.INCOME -> incomeP += amtP
                XpendTxType.EXPENSE -> expenseP += amtP
                XpendTxType.TRANSFER -> transferP += amtP
                XpendTxType.SAVINGS -> savingsP += amtP
                XpendTxType.INVESTMENT -> investmentP += amtP
                XpendTxType.LOAN_REPAYMENT -> {
                    val pAmt = if (tx.principalAmount > 0.0) tx.principalAmount else tx.amount
                    principalPaidP += toPaisa(pAmt)
                    financingFeeP += toPaisa(tx.feeAmount)
                }
            }
        }

        val totalConsumptionAndFeesP = expenseP + financingFeeP
        val netCashMovementP = incomeP - totalConsumptionAndFeesP

        return AuditPeriodSummary(
            income = fromPaisa(incomeP),
            expenses = fromPaisa(expenseP),
            financingFees = fromPaisa(financingFeeP),
            loanPrincipal = fromPaisa(principalPaidP),
            totalOutflow = fromPaisa(totalConsumptionAndFeesP),
            netCashMovement = fromPaisa(netCashMovementP),
            transfers = fromPaisa(transferP),
            savings = fromPaisa(savingsP),
            investments = fromPaisa(investmentP),
            completedCount = completedCount
        )
    }

    fun getCategoryBreakdown(
        txList: List<FinanceTransaction>,
        categories: List<FinanceCategory>,
        budgetsByCategoryId: Map<String, Double>
    ): List<CategoryMonthlySummary> {
        val completedExpenses = txList.filter {
            it.resolvedStatus() == TxStatus.COMPLETED && it.resolvedXpendType() == XpendTxType.EXPENSE
        }
        val totalExpP = completedExpenses.sumOf { toPaisa(it.amount) }

        val categoriesById = categories.associateBy { it.id }
        val categoriesByName = categories.associateBy { it.name.lowercase() }

        val groupedPaisa = mutableMapOf<String, Long>()
        val groupedCounts = mutableMapOf<String, Int>()
        val resolvedCategories = mutableMapOf<String, FinanceCategory>()

        for (cat in categories) {
            if (!cat.archived && cat.entryType() == EntryType.EXPENSE) {
                resolvedCategories[cat.id] = cat
                groupedPaisa.putIfAbsent(cat.id, 0L)
                groupedCounts.putIfAbsent(cat.id, 0)
            }
        }

        for (tx in completedExpenses) {
            val matched = categoriesById[tx.categoryId]
                ?: categoriesByName[tx.categoryName.lowercase()]
                ?: FinanceCategory(
                    id = tx.categoryId.ifBlank { "cat_custom_${tx.categoryName.lowercase()}" },
                    name = tx.categoryName.ifBlank { "Other" },
                    type = EntryType.EXPENSE.name,
                    colorHex = 0xFF8B5CF6L
                )
            resolvedCategories[matched.id] = matched
            groupedPaisa[matched.id] = (groupedPaisa[matched.id] ?: 0L) + toPaisa(tx.amount)
            groupedCounts[matched.id] = (groupedCounts[matched.id] ?: 0) + 1
        }

        return resolvedCategories.values
            .mapNotNull { cat ->
                val spentP = groupedPaisa[cat.id] ?: 0L
                val count = groupedCounts[cat.id] ?: 0
                val budget = budgetsByCategoryId[cat.id] ?: 0.0
                if (spentP == 0L && budget <= 0.0) {
                    null
                } else {
                    val pct = if (totalExpP > 0L) ((spentP * 100.0) / totalExpP).roundToLong().toInt() else 0
                    CategoryMonthlySummary(
                        category = cat,
                        spent = fromPaisa(spentP),
                        allocated = budget,
                        transactionCount = count,
                        sharePct = pct
                    )
                }
            }
            .sortedWith(
                compareByDescending<CategoryMonthlySummary> { it.spent }
                    .thenByDescending { it.allocated }
            )
    }

    fun getDailySpendingSeries(
        txList: List<FinanceTransaction>,
        daysInMonth: Int = 31
    ): List<DailySpendPoint> {
        val buckets = LongArray(daysInMonth)
        val cal = java.util.Calendar.getInstance()
        for (tx in txList) {
            if (tx.resolvedStatus() != TxStatus.COMPLETED || tx.resolvedXpendType() != XpendTxType.EXPENSE) continue
            cal.timeInMillis = tx.dateMillis
            val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
            if (day in 1..daysInMonth) {
                buckets[day - 1] += toPaisa(tx.amount)
            }
        }
        return (1..daysInMonth).map { day ->
            DailySpendPoint(day = day, amount = fromPaisa(buckets[day - 1]))
        }
    }

    fun getYearlyMonthlySeries(
        year: Int,
        yearTransactions: List<FinanceTransaction>
    ): List<YearlyMonthBucket> {
        val byYm = yearTransactions.groupBy { it.yearMonth }
        return (0 until 12).map { idx ->
            val ymKey = String.format(Locale.US, "%04d-%02d", year, idx + 1)
            val txs = byYm[ymKey].orEmpty()
            YearlyMonthBucket(
                monthIndex = idx,
                shortLabel = SHORT_MONTHS[idx],
                fullLabel = "${FULL_MONTHS[idx]} $year",
                summary = summarizeTransactions(txs)
            )
        }
    }

    fun getSubcategoryBreakdown(
        txList: List<FinanceTransaction>
    ): List<SubcategoryBreakdownRow> {
        val completed = txList.filter { it.resolvedStatus() == TxStatus.COMPLETED }
        val totalP = completed.sumOf { toPaisa(it.amount) }
        val map = mutableMapOf<String, Long>()
        for (tx in completed) {
            val sub = tx.subcategory.ifBlank { "General" }
            map[sub] = (map[sub] ?: 0L) + toPaisa(tx.amount)
        }
        return map.entries
            .map { (name, paisa) ->
                val pct = if (totalP > 0L) ((paisa * 100.0) / totalP).roundToLong().toInt() else 0
                SubcategoryBreakdownRow(name = name, amount = fromPaisa(paisa), pct = pct)
            }
            .sortedByDescending { it.amount }
    }

    fun diagnoseStage(monthlyIncomePkr: Double): FinancialStage = when {
        monthlyIncomePkr <= 120000.0 -> FinancialStage.STABILITY
        monthlyIncomePkr < 350000.0 -> FinancialStage.SECURITY
        else -> FinancialStage.GROWTH
    }

    fun parseNaturalLanguageOfflineFallback(
        input: String,
        accounts: List<FinancialAccount>,
        categories: List<FinanceCategory>,
        currencyCode: String
    ): AiParsedTransactionDraft {
        val raw = input.trim()
        val lower = raw.lowercase()
        val match = Regex("(\\d[\\d,]*(?:\\.\\d+)?)\\s*(k)?\\b", RegexOption.IGNORE_CASE).find(raw)
        val parsedVal = match?.let { m ->
            val base = m.groupValues[1].replace(",", "").toDoubleOrNull() ?: 0.0
            if (m.groupValues[2].equals("k", ignoreCase = true)) base * 1000.0 else base
        } ?: 0.0
        val hasExplicitAmount = parsedVal > 0.0
        val amountPkr = if (!hasExplicitAmount) {
            0.0
        } else if (currencyCode == "PKR") {
            parsedVal
        } else {
            convertToPkr(parsedVal, currencyCode)
        }

        val txType = when {
            Regex("(received|earned|salary|income|bonus|freelance|client paid|mila|aaye|aaya)").containsMatchIn(lower) ->
                XpendTxType.INCOME
            Regex("(transfer|moved|sent to my|top.?up|bheje|bheja)").containsMatchIn(lower) ->
                XpendTxType.TRANSFER
            Regex("(saving|emergency pot|earmark|bachat)").containsMatchIn(lower) ->
                XpendTxType.SAVINGS
            Regex("(mutual fund|invest|gold|stock|crypto|psx)").containsMatchIn(lower) ->
                XpendTxType.INVESTMENT
            Regex("(loan|installment|qist|emi)").containsMatchIn(lower) ->
                XpendTxType.LOAN_REPAYMENT
            else -> XpendTxType.EXPENSE
        }

        var category = when (txType) {
            XpendTxType.INCOME -> categories.firstOrNull { it.entryType() == EntryType.INCOME }?.name ?: "Salary"
            XpendTxType.TRANSFER -> "Own Transfer"
            XpendTxType.SAVINGS -> "Emergency Fund"
            XpendTxType.INVESTMENT -> "Gold & Funds"
            XpendTxType.LOAN_REPAYMENT -> "Personal Loan"
            XpendTxType.EXPENSE -> categories.firstOrNull { it.entryType() == EntryType.EXPENSE }?.name ?: "Food & Dining"
        }
        var subcategory = "General"

        if (txType == XpendTxType.EXPENSE) {
            when {
                Regex("(petrol|fuel|diesel|cng|shell|total parco|pso|flight|hotel|trip)").containsMatchIn(lower) -> {
                    category = categories.firstOrNull {
                        it.entryType() == EntryType.EXPENSE &&
                            (it.name.contains("Travel", true) || it.name.contains("Transport", true))
                    }?.name ?: "Travel"
                    subcategory = if (Regex("(petrol|fuel|diesel|cng|shell|pso)").containsMatchIn(lower)) "Fuel" else "Travel"
                }
                Regex("(uber|careem|indrive|metro|commute|rickshaw|cab|taxi)").containsMatchIn(lower) -> {
                    category = categories.firstOrNull {
                        it.entryType() == EntryType.EXPENSE && it.name.contains("Transport", true)
                    }?.name ?: "Transport"
                    subcategory = "Commute"
                }
                Regex("(food|biryani|dinner|lunch|breakfast|coffee|chai|burger|pizza|grocery|groceries|gross|khan|restaurant)").containsMatchIn(lower) -> {
                    category = categories.firstOrNull {
                        it.entryType() == EntryType.EXPENSE && it.name.contains("Food", true)
                    }?.name ?: "Food & Dining"
                    subcategory = if (Regex("(grocery|groceries|gross)").containsMatchIn(lower)) "Groceries" else "Dining Out"
                }
                Regex("(rent|house|housing|apartment|maintenance)").containsMatchIn(lower) -> {
                    category = categories.firstOrNull {
                        it.entryType() == EntryType.EXPENSE && it.name.contains("Housing", true)
                    }?.name ?: "Housing"
                    subcategory = "Rent"
                }
                Regex("(electricity|bill|internet|wifi|gas|lesco|stormfiber|nayatel|bijli|water|phone|recharge)").containsMatchIn(lower) -> {
                    category = categories.firstOrNull {
                        it.entryType() == EntryType.EXPENSE && it.name.contains("Bills", true)
                    }?.name ?: "Bills & Utilities"
                    subcategory = "Utilities"
                }
                Regex("(clothes|shoes|shopping|daraz|mall|shirt)").containsMatchIn(lower) -> {
                    category = categories.firstOrNull {
                        it.entryType() == EntryType.EXPENSE && it.name.contains("Shopping", true)
                    }?.name ?: "Shopping"
                    subcategory = "Apparel"
                }
                Regex("(doctor|medicine|pharmacy|health|clinix|hospital|dentist)").containsMatchIn(lower) -> {
                    category = categories.firstOrNull {
                        it.entryType() == EntryType.EXPENSE && it.name.contains("Health", true)
                    }?.name ?: "Health"
                    subcategory = "Pharmacy"
                }
            }
        } else if (txType == XpendTxType.INCOME && Regex("(freelance|upwork|fiverr|client|usd)").containsMatchIn(lower)) {
            category = categories.firstOrNull {
                it.entryType() == EntryType.INCOME && it.name.contains("Freelanc", true)
            }?.name ?: "Freelancing"
            subcategory = "Client Milestone"
        }

        val activeAccs = accounts.ifEmpty { StarterAccounts.defaults }
        val mentionedAccs = activeAccs.mapNotNull { acc ->
            val words = acc.name.lowercase().split(Regex("\\s+")).filter { it.length >= 3 }
            val idx = words.mapNotNull { w -> lower.indexOf(w).takeIf { it >= 0 } }.minOrNull()
            if (idx != null) idx to acc else null
        }.sortedBy { it.first }.map { it.second }

        val fromAcc = when {
            mentionedAccs.isNotEmpty() -> mentionedAccs.first()
            lower.contains("cash") -> activeAccs.firstOrNull { it.type == AccountType.CASH } ?: activeAccs.first()
            lower.contains("wallet") || lower.contains("sadapay") || lower.contains("nayapay") || lower.contains("easypaisa") || lower.contains("jazzcash") ->
                activeAccs.firstOrNull { it.type == AccountType.WALLET } ?: activeAccs.first()
            lower.contains("bank") || lower.contains("card") ->
                activeAccs.firstOrNull { it.type == AccountType.BANK } ?: activeAccs.first()
            else -> activeAccs.first()
        }

        val toAcc = if (txType == XpendTxType.TRANSFER || txType == XpendTxType.SAVINGS) {
            mentionedAccs.firstOrNull { it.id != fromAcc.id }
                ?: if (txType == XpendTxType.SAVINGS) {
                    activeAccs.firstOrNull { it.type == AccountType.SAVINGS && it.id != fromAcc.id }
                        ?: activeAccs.firstOrNull { it.id != fromAcc.id }
                } else {
                    activeAccs.firstOrNull { it.id != fromAcc.id }
                }
        } else {
            null
        }

        val methodLabel = when {
            lower.contains("cash") -> "Cash"
            lower.contains("card") -> "Debit Card"
            fromAcc.type == AccountType.WALLET -> "${fromAcc.name.substringBefore(" ")} Wallet"
            fromAcc.type == AccountType.BANK || lower.contains("bank") -> "Bank Transfer"
            else -> "AI Confirmed"
        }

        return AiParsedTransactionDraft(
            type = txType,
            amount = amountPkr,
            category = category,
            subcategory = subcategory,
            title = if (raw.length > 48) raw.take(48) + "…" else raw.ifEmpty { "$category Entry" },
            accountId = fromAcc.id,
            toAccountId = toAcc?.id,
            paymentMethodLabel = methodLabel,
            confidenceLabel = if (hasExplicitAmount) "Offline Quick Parse — Verify" else "Amount Missing — Enter Below",
            isOfflineFallback = true
        )
    }
}
