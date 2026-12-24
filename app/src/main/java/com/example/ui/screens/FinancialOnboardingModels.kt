package com.example.ui.screens

import com.example.data.AccountType
import com.example.data.FinancialAccount
import com.example.data.IncomeStreamEntry
import com.example.data.SavingsGoal
import com.example.data.WealthAssetItem
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

data class FinObCountryOption(
    val name: String,
    val currencyCode: String,
    val timezone: String
)

data class FinObCurrencyOption(
    val code: String,
    val label: String
)

object FinObCatalog {
    val countries: List<FinObCountryOption> = listOf(
        FinObCountryOption("Pakistan", "PKR", "Asia/Karachi"),
        FinObCountryOption("United Arab Emirates", "AED", "Asia/Dubai"),
        FinObCountryOption("Saudi Arabia", "SAR", "Asia/Riyadh"),
        FinObCountryOption("United Kingdom", "GBP", "Europe/London"),
        FinObCountryOption("United States", "USD", "America/New_York"),
        FinObCountryOption("Canada", "CAD", "America/Toronto"),
        FinObCountryOption("Germany", "EUR", "Europe/Berlin"),
        FinObCountryOption("Australia", "AUD", "Australia/Sydney"),
        FinObCountryOption("India", "INR", "Asia/Kolkata"),
        FinObCountryOption("Malaysia", "USD", "Asia/Kuala_Lumpur"),
        FinObCountryOption("Singapore", "USD", "Asia/Singapore")
    )

    val currencies: List<FinObCurrencyOption> = listOf(
        FinObCurrencyOption("PKR", "PKR — Pakistani Rupee"),
        FinObCurrencyOption("USD", "USD — US Dollar"),
        FinObCurrencyOption("GBP", "GBP — British Pound"),
        FinObCurrencyOption("EUR", "EUR — Euro"),
        FinObCurrencyOption("AED", "AED — UAE Dirham"),
        FinObCurrencyOption("SAR", "SAR — Saudi Riyal"),
        FinObCurrencyOption("CAD", "CAD — Canadian Dollar"),
        FinObCurrencyOption("AUD", "AUD — Australian Dollar"),
        FinObCurrencyOption("INR", "INR — Indian Rupee")
    )

    val incomeSources = listOf(
        "Salary",
        "Business",
        "Freelancing",
        "Investments",
        "Rental Income",
        "Other"
    )

    val incomeFrequencies = listOf(
        "Monthly",
        "Weekly",
        "Biweekly",
        "Irregular"
    )

    val accountTypes = listOf(
        "Bank Account",
        "Cash",
        "Mobile Wallet",
        "Other"
    )

    val expenseCategories = listOf(
        "Household",
        "Rent",
        "Utilities",
        "Transport",
        "Subscriptions",
        "Other"
    )

    val savingsTypes = listOf(
        "Emergency Fund",
        "General Savings",
        "Investments",
        "Other Savings"
    )

    val assetTypes = listOf(
        "Property",
        "Vehicle",
        "Gold",
        "Other"
    )
}

data class FinObIncomeDraft(
    val id: Int,
    val source: String = "Salary",
    val frequency: String = "Monthly",
    val amount: String = ""
)

data class FinObAccountDraft(
    val id: Int,
    val name: String = "",
    val type: String = "Bank Account",
    val balance: String = ""
)

data class FinObExpenseDraft(
    val id: Int,
    val category: String = "Household",
    val amount: String = ""
)

data class FinObSavingsDraft(
    val id: Int,
    val type: String = "Emergency Fund",
    val value: String = ""
)

data class FinObAssetDraft(
    val id: Int,
    val name: String = "",
    val type: String = "Vehicle",
    val value: String = ""
)

data class FinObLiabilityDraft(
    val id: Int,
    val name: String = "",
    val amount: String = ""
)

data class FinancialSnapshotSummary(
    val monthlyIncome: Double?,
    val monthlyExpenses: Double?,
    val accountBalances: Double?,
    val savingsAndInvestments: Double?,
    val totalAssets: Double?,
    val outstandingLiabilities: Double?,
    val estimatedNetWorth: Double?,
    val isPartial: Boolean
)

data class FinObCompletionPayload(
    val fullName: String,
    val country: String,
    val currencyCode: String,
    val timezone: String,
    val selectedIncomes: List<String>,
    val salaryEmployer: String,
    val salaryAmount: Double,
    val freelancePlatform: String,
    val freelanceAmount: Double,
    val accounts: List<FinancialAccount>,
    val primaryGoal: SavingsGoal,
    val goldValue: Double,
    val loanRemaining: Double,
    val incomeStreams: List<IncomeStreamEntry>,
    val wealthAssets: List<WealthAssetItem>,
    val monthlyTargetBudget: Double
)

fun parseFinObAmount(raw: String): Double? {
    val trimmed = raw.trim().replace(",", "")
    if (trimmed.isEmpty()) return null
    val parsed = trimmed.toDoubleOrNull() ?: return null
    return if (parsed.isFinite() && parsed >= 0.0) parsed else null
}

fun isInvalidFinObAmount(raw: String): Boolean {
    val trimmed = raw.trim().replace(",", "")
    if (trimmed.isEmpty()) return false
    val parsed = trimmed.toDoubleOrNull() ?: return true
    return !parsed.isFinite() || parsed < 0.0
}

fun formatFinObMoney(currencyCode: String, amount: Double): String {
    val nf = NumberFormat.getIntegerInstance(Locale.US)
    val rounded = amount.roundToLong()
    return if (rounded < 0L) {
        "−$currencyCode ${nf.format(-rounded)}"
    } else {
        "$currencyCode ${nf.format(rounded)}"
    }
}

fun computeFinancialSnapshot(
    incomes: List<FinObIncomeDraft>,
    accounts: List<FinObAccountDraft>,
    expenses: List<FinObExpenseDraft>,
    savings: List<FinObSavingsDraft>,
    assets: List<FinObAssetDraft>,
    liabilities: List<FinObLiabilityDraft>
): FinancialSnapshotSummary {
    var incomeTotal = 0.0
    var hasIncome = false
    incomes.forEach { entry ->
        val amount = parseFinObAmount(entry.amount)
        if (amount != null) {
            hasIncome = true
            incomeTotal += when (entry.frequency) {
                "Weekly" -> amount * 4.33
                "Biweekly" -> amount * 2.17
                else -> amount
            }
        }
    }

    var expenseTotal = 0.0
    var hasExpense = false
    expenses.forEach { entry ->
        val amount = parseFinObAmount(entry.amount)
        if (amount != null) {
            hasExpense = true
            expenseTotal += amount
        }
    }

    var accountTotal = 0.0
    var hasAccount = false
    accounts.forEach { entry ->
        val bal = parseFinObAmount(entry.balance)
        if (bal != null) {
            hasAccount = true
            accountTotal += bal
        }
    }

    var savingsTotal = 0.0
    var hasSavings = false
    savings.forEach { entry ->
        val value = parseFinObAmount(entry.value)
        if (value != null) {
            hasSavings = true
            savingsTotal += value
        }
    }

    var assetsTotal = 0.0
    var hasAssets = false
    assets.forEach { entry ->
        val value = parseFinObAmount(entry.value)
        if (value != null) {
            hasAssets = true
            assetsTotal += value
        }
    }

    var liabilitiesTotal = 0.0
    var hasLiabilities = false
    liabilities.forEach { entry ->
        val amount = parseFinObAmount(entry.amount)
        if (amount != null) {
            hasLiabilities = true
            liabilitiesTotal += amount
        }
    }

    val incomeVal = if (hasIncome) incomeTotal else null
    val expenseVal = if (hasExpense) expenseTotal else null
    val accountVal = if (hasAccount) accountTotal else null
    val savingsVal = if (hasSavings) savingsTotal else null
    val assetsVal = if (hasAssets) assetsTotal else null
    val liabilitiesVal = if (hasLiabilities) liabilitiesTotal else null

    // Strictly avoid double-counting accounts, savings/investments, and physical assets.
    // Only calculate Estimated Net Worth when at least one asset-side figure is entered.
    val hasAnyNetAsset = accountVal != null || savingsVal != null || assetsVal != null
    val netWorth = if (hasAnyNetAsset) {
        (accountVal ?: 0.0) + (savingsVal ?: 0.0) + (assetsVal ?: 0.0) - (liabilitiesVal ?: 0.0)
    } else {
        null
    }

    val missingCount = listOf(
        incomeVal,
        expenseVal,
        accountVal,
        savingsVal,
        assetsVal,
        liabilitiesVal
    ).count { it == null }

    return FinancialSnapshotSummary(
        monthlyIncome = incomeVal,
        monthlyExpenses = expenseVal,
        accountBalances = accountVal,
        savingsAndInvestments = savingsVal,
        totalAssets = assetsVal,
        outstandingLiabilities = liabilitiesVal,
        estimatedNetWorth = netWorth,
        isPartial = missingCount > 0
    )
}

fun buildFinObCompletionPayload(
    fullName: String,
    countryName: String,
    currencyCode: String,
    incomes: List<FinObIncomeDraft>,
    accounts: List<FinObAccountDraft>,
    expenses: List<FinObExpenseDraft>,
    savings: List<FinObSavingsDraft>,
    assets: List<FinObAssetDraft>,
    liabilities: List<FinObLiabilityDraft>
): FinObCompletionPayload {
    val cleanName = fullName.trim().take(50)
    val timezone = FinObCatalog.countries
        .firstOrNull { it.name.equals(countryName, ignoreCase = true) }
        ?.timezone ?: "Asia/Karachi"

    val incomeStreams = incomes.mapNotNull { entry ->
        val rawAmount = parseFinObAmount(entry.amount) ?: return@mapNotNull null
        val monthly = when (entry.frequency) {
            "Weekly" -> rawAmount * 4.33
            "Biweekly" -> rawAmount * 2.17
            else -> rawAmount
        }
        IncomeStreamEntry(
            type = entry.source,
            label = entry.frequency,
            monthlyAmount = monthly
        )
    }

    val selectedIncomes = incomeStreams.map { it.type }.distinct()
    val salarySum = incomeStreams.filter { it.type == "Salary" }.sumOf { it.monthlyAmount }
    val freelanceSum = incomeStreams.filter { it.type == "Freelancing" }.sumOf { it.monthlyAmount }

    val accountColors = listOf(0xFF0066FFL, 0xFF00A8FFL, 0xFF10B981L, 0xFFF59E0BL, 0xFF8B5CF6L)
    val mappedAccounts = accounts.mapIndexedNotNull { idx, entry ->
        val hasName = entry.name.trim().isNotEmpty()
        val parsedBal = parseFinObAmount(entry.balance)
        if (!hasName && parsedBal == null) return@mapIndexedNotNull null
        val mappedType = when (entry.type) {
            "Cash" -> AccountType.CASH
            "Mobile Wallet" -> AccountType.WALLET
            else -> AccountType.BANK
        }
        val finalName = entry.name.trim().ifEmpty { entry.type }.take(40)
        FinancialAccount(
            id = "acc_ob_${idx + 1}",
            name = finalName,
            type = mappedType,
            openingBalance = parsedBal ?: 0.0,
            colorHex = accountColors[idx % accountColors.size],
            enabled = true,
            sortOrder = idx.toLong()
        )
    }

    val savingsWealthItems = savings.mapIndexedNotNull { idx, entry ->
        val value = parseFinObAmount(entry.value) ?: return@mapIndexedNotNull null
        WealthAssetItem(
            id = "sav_ob_${idx + 1}",
            name = entry.type,
            category = "Savings & Investments",
            valuePkr = value
        )
    }

    var goldTotal = 0.0
    val assetWealthItems = assets.mapIndexedNotNull { idx, entry ->
        val value = parseFinObAmount(entry.value) ?: return@mapIndexedNotNull null
        if (entry.type.equals("Gold", ignoreCase = true)) {
            goldTotal += value
            return@mapIndexedNotNull null
        }
        WealthAssetItem(
            id = "asset_ob_${idx + 1}",
            name = entry.name.trim().ifEmpty { entry.type }.take(50),
            category = entry.type,
            valuePkr = value
        )
    }

    val totalSavings = savings.mapNotNull { parseFinObAmount(it.value) }.sum()
    val primaryGoal = if (totalSavings > 0.0) {
        SavingsGoal(
            id = "goal_ob_primary",
            name = savings.firstOrNull { parseFinObAmount(it.value) != null }?.type ?: "Savings Reserve",
            savedAmount = totalSavings,
            targetAmount = totalSavings,
            deadline = "",
            deadlineNote = "Initial onboarding balance"
        )
    } else {
        SavingsGoal(id = "", name = "", savedAmount = 0.0, targetAmount = 0.0, deadline = "")
    }

    val totalLiabilities = liabilities.mapNotNull { parseFinObAmount(it.amount) }.sum()
    val totalMonthlyExpenses = expenses.mapNotNull { parseFinObAmount(it.amount) }.sum()

    return FinObCompletionPayload(
        fullName = cleanName,
        country = countryName.trim().ifEmpty { "Pakistan" },
        currencyCode = currencyCode,
        timezone = timezone,
        selectedIncomes = selectedIncomes,
        salaryEmployer = "",
        salaryAmount = salarySum,
        freelancePlatform = "",
        freelanceAmount = freelanceSum,
        accounts = mappedAccounts,
        primaryGoal = primaryGoal,
        goldValue = goldTotal,
        loanRemaining = totalLiabilities,
        incomeStreams = incomeStreams,
        wealthAssets = savingsWealthItems + assetWealthItems,
        monthlyTargetBudget = totalMonthlyExpenses
    )
}
