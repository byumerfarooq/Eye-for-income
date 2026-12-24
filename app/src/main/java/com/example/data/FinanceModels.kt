package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import org.json.JSONArray
import org.json.JSONObject

enum class EntryType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income");

    companion object {
        fun fromRaw(raw: String?): EntryType =
            entries.firstOrNull { it.name == raw } ?: EXPENSE
    }
}

enum class XpendTxType(val label: String) {
    INCOME("Income"),
    EXPENSE("Expense"),
    TRANSFER("Own Transfer"),
    SAVINGS("Savings"),
    INVESTMENT("Investment"),
    LOAN_REPAYMENT("Loan Repayment");

    companion object {
        fun fromRaw(raw: String?): XpendTxType =
            entries.firstOrNull { it.name == raw } ?: EXPENSE
    }
}

enum class TxStatus(val label: String) {
    COMPLETED("COMPLETED"),
    CANCELLED("CANCELLED");

    companion object {
        fun fromRaw(raw: String?): TxStatus =
            entries.firstOrNull { it.name == raw } ?: COMPLETED
    }
}

enum class AccountType(val label: String) {
    BANK("BANK"),
    WALLET("WALLET"),
    CASH("CASH"),
    SAVINGS("SAVINGS");

    companion object {
        fun fromRaw(raw: String?): AccountType =
            entries.firstOrNull { it.name == raw } ?: BANK
    }
}

enum class FinancialStage(val label: String, val badgeText: String, val guidance: String) {
    STABILITY(
        label = "Getting Started",
        badgeText = "Starter",
        guidance = "Focus on covering your everyday essentials and watching where your money goes."
    ),
    SECURITY(
        label = "On Track",
        badgeText = "Steady",
        guidance = "Your essentials are covered. Build a small emergency cushion before taking risks."
    ),
    GROWTH(
        label = "Saving Well",
        badgeText = "Growing",
        guidance = "You have a healthy monthly surplus! Keep growing your savings goals and Kamaiti."
    )
}

enum class PaymentMethod(val label: String) {
    CARD("Card"),
    CASH("Cash"),
    BANK("Bank"),
    WALLET("Wallet");

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: CARD
    }
}

enum class CurrencyOption(val code: String, val symbol: String, val displayName: String) {
    PKR("PKR", "Rs. ", "Pakistani Rupee (Rs.)"),
    USD("USD", "$", "US Dollar ($)"),
    EUR("EUR", "€", "Euro (€)"),
    GBP("GBP", "£", "British Pound (£)"),
    INR("INR", "₹", "Indian Rupee (₹)"),
    AED("AED", "د.إ ", "UAE Dirham (د.إ)"),
    SAR("SAR", "SAR ", "Saudi Riyal (SAR)"),
    JPY("JPY", "¥", "Japanese Yen (¥)"),
    CAD("CAD", "C$", "Canadian Dollar (C$)"),
    AUD("AUD", "A$", "Australian Dollar (A$)");

    companion object {
        fun fromCode(code: String?): CurrencyOption =
            entries.firstOrNull { it.code == code } ?: PKR
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val profileRole: String = "Salaried Professional",
    val languageCode: String = "en",
    val currencyCode: String = "PKR",
    val monthlyTargetBudget: Double = 0.0,
    val seededDefaults: Boolean = false,
    val country: String = "Pakistan",
    val timezone: String = "Asia/Karachi",
    val aiConsent: Boolean = true,
    val entryModesCsv: String = "Manual,Xpend Chat,Xpend Voice",
    val incomeSourcesCsv: String = "",
    val monthlySalaryEstimate: Double = 0.0,
    val monthlyFreelanceEstimate: Double = 0.0,
    val salaryEmployer: String = "",
    val freelancePlatform: String = "",
    val goldValue: Double = 0.0,
    val loanRemaining: Double = 0.0,
    val incomeStreamsJson: String = "[]",
    val assetsJson: String = "[]",
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedIncomeStreams(): List<IncomeStreamEntry> =
        XpendJsonCodec.decodeIncomeStreams(incomeStreamsJson)

    fun parsedWealthAssets(): List<WealthAssetItem> =
        XpendJsonCodec.decodeWealthAssets(assetsJson)

    fun totalAssetsValue(): Double =
        goldValue.coerceAtLeast(0.0) + parsedWealthAssets().sumOf { it.valuePkr.coerceAtLeast(0.0) }
}

@Keep
@IgnoreExtraProperties
data class FinanceCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val type: String = EntryType.EXPENSE.name,
    val iconKey: String = "more_horiz",
    val colorHex: Long = 0xFF8B5CF6L,
    val sortOrder: Long = 0L,
    val archived: Boolean = false,
    val recurring: Boolean = false,
    val loan: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun entryType(): EntryType = EntryType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class MonthlyBudget(
    @DocumentId val id: String = "",
    val yearMonth: String = "",
    val categoryId: String = "",
    val allocatedAmount: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FinanceTransaction(
    @DocumentId val id: String = "",
    val amount: Double = 0.0,
    val type: String = EntryType.EXPENSE.name,
    val xpendType: String = "",
    val status: String = TxStatus.COMPLETED.name,
    val categoryId: String = "",
    val categoryName: String = "",
    val subcategory: String = "",
    val title: String = "",
    val dateMillis: Long = 0L,
    val timeLabel: String = "12:00",
    val yearMonth: String = "",
    val year: Long = 2026L,
    val accountId: String = "acc-meezan",
    val toAccountId: String? = null,
    val paymentMethod: String = PaymentMethod.WALLET.name,
    val paymentMethodLabel: String = "Wallet",
    val note: String = "",
    val principalAmount: Double = 0.0,
    val feeAmount: Double = 0.0,
    val recurring: Boolean = false,
    val loan: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun entryType(): EntryType = EntryType.fromRaw(type)

    fun resolvedXpendType(): XpendTxType = when {
        xpendType.isNotBlank() && !(xpendType == XpendTxType.EXPENSE.name && type == EntryType.INCOME.name) ->
            XpendTxType.fromRaw(xpendType)
        type == EntryType.INCOME.name -> XpendTxType.INCOME
        else -> XpendTxType.EXPENSE
    }

    fun resolvedStatus(): TxStatus = TxStatus.fromRaw(status)
    fun method(): PaymentMethod = PaymentMethod.fromRaw(paymentMethod)
    fun displayTitle(fallbackCatName: String): String =
        title.ifBlank { note.ifBlank { fallbackCatName.ifBlank { categoryName } } }

    fun resolvedCategoryName(categoriesById: Map<String, FinanceCategory>): String =
        categoriesById[categoryId]?.name ?: categoryName.ifBlank {
            when (categoryId) {
                "cat_loan" -> "Personal Loan"
                "cat_transfer" -> "Own Transfer"
                "cat_savings" -> "Emergency Fund"
                "cat_invest" -> "Gold & Funds"
                "cat_salary" -> "Salary"
                "cat_freelance" -> "Freelancing"
                "cat_business" -> "Business Draw"
                "cat_other_income" -> "Rental & Dividends"
                "cat_housing" -> "Housing"
                "cat_food" -> "Food & Dining"
                "cat_transport" -> "Transport"
                "cat_travel" -> "Travel"
                "cat_shopping" -> "Shopping"
                "cat_utilities" -> "Bills & Utilities"
                "cat_health" -> "Health"
                else -> "General"
            }
        }
}

data class FinancialAccount(
    val id: String,
    val name: String,
    val type: AccountType,
    val openingBalance: Double,
    val colorHex: Long,
    val enabled: Boolean = true,
    val sortOrder: Long = 0L
)

data class SavingsGoal(
    val id: String,
    val name: String,
    val savedAmount: Double,
    val targetAmount: Double,
    val deadline: String,
    val deadlineNote: String = ""
)

data class IncomeStreamEntry(
    val type: String,
    val label: String,
    val monthlyAmount: Double
)

data class WealthAssetItem(
    val id: String,
    val name: String,
    val category: String,
    val valuePkr: Double
)

object XpendJsonCodec {
    fun encodeIncomeStreams(list: List<IncomeStreamEntry>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("type", item.type)
                    put("label", item.label)
                    put("monthlyAmount", item.monthlyAmount)
                }
            )
        }
        return arr.toString()
    }

    fun decodeIncomeStreams(raw: String?): List<IncomeStreamEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val type = obj.optString("type").trim()
                if (type.isBlank()) return@mapNotNull null
                IncomeStreamEntry(
                    type = type,
                    label = obj.optString("label").trim(),
                    monthlyAmount = obj.optDouble("monthlyAmount", 0.0).coerceAtLeast(0.0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeWealthAssets(list: List<WealthAssetItem>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("category", item.category)
                    put("valuePkr", item.valuePkr)
                }
            )
        }
        return arr.toString()
    }

    fun decodeWealthAssets(raw: String?): List<WealthAssetItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val name = obj.optString("name").trim()
                if (name.isBlank()) return@mapNotNull null
                WealthAssetItem(
                    id = obj.optString("id").ifBlank { "asset_$idx" },
                    name = name,
                    category = obj.optString("category", "Other").ifBlank { "Other" },
                    valuePkr = obj.optDouble("valuePkr", 0.0).coerceAtLeast(0.0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

data class KamaitiGroup(
    val id: String = "kamaiti-default",
    val active: Boolean = true,
    val groupName: String = "Family & Colleagues Pool (10 Members)",
    val monthlyContribution: Double = 20000.0,
    val totalPool: Double = 200000.0,
    val monthsPaid: Int = 6,
    val totalMonths: Int = 10,
    val payoutMonth: String = "April 2027 (Turn #8)",
    val accruedReceivable: Double = 120000.0
)

data class RecurringBill(
    val id: String,
    val name: String,
    val amount: Double,
    val dueLabel: String,
    val accountName: String
)

data class StarterCategoryTemplate(
    val id: String,
    val name: String,
    val type: EntryType,
    val iconKey: String,
    val colorHex: Long,
    val sortOrder: Long,
    val defaultBudget: Double,
    val recurring: Boolean = false,
    val loan: Boolean = false
)

object StarterCategories {
    val defaults = listOf(
        StarterCategoryTemplate("cat_housing", "Housing", EntryType.EXPENSE, "home", 0xFF8B5CF6L, 1L, 40000.0, recurring = true),
        StarterCategoryTemplate("cat_food", "Food & Dining", EntryType.EXPENSE, "restaurant", 0xFFF43F5EL, 2L, 18000.0),
        StarterCategoryTemplate("cat_transport", "Transport", EntryType.EXPENSE, "directions_car", 0xFF3B82F6L, 3L, 12000.0),
        StarterCategoryTemplate("cat_travel", "Travel", EntryType.EXPENSE, "flight", 0xFF38BDF8L, 4L, 8000.0),
        StarterCategoryTemplate("cat_shopping", "Shopping", EntryType.EXPENSE, "shopping_bag", 0xFF10E584L, 5L, 10000.0),
        StarterCategoryTemplate("cat_utilities", "Bills & Utilities", EntryType.EXPENSE, "bolt", 0xFFFBBF24L, 6L, 8000.0, recurring = true),
        StarterCategoryTemplate("cat_health", "Health", EntryType.EXPENSE, "medical_services", 0xFFEC4899L, 7L, 5000.0),
        StarterCategoryTemplate("cat_salary", "Salary", EntryType.INCOME, "payments", 0xFF10E584L, 8L, 0.0, recurring = true),
        StarterCategoryTemplate("cat_freelance", "Freelancing", EntryType.INCOME, "work", 0xFF38BDF8L, 9L, 0.0),
        StarterCategoryTemplate("cat_business", "Business Draw", EntryType.INCOME, "store", 0xFF8B5CF6L, 10L, 0.0),
        StarterCategoryTemplate("cat_other_income", "Rental & Dividends", EntryType.INCOME, "trending_up", 0xFFFBBF24L, 11L, 0.0)
    )
}

object StarterAccounts {
    val defaults = listOf(
        FinancialAccount("acc-meezan", "Meezan Bank Current", AccountType.BANK, 165000.0, 0xFF10E584L, true, 1L),
        FinancialAccount("acc-sadapay", "SadaPay Wallet", AccountType.WALLET, 42500.0, 0xFF38BDF8L, true, 2L),
        FinancialAccount("acc-cash", "Cash in Wallet", AccountType.CASH, 18000.0, 0xFFFBBF24L, true, 3L),
        FinancialAccount("acc-savings", "Emergency Savings Pot", AccountType.SAVINGS, 110000.0, 0xFF8B5CF6L, true, 4L)
    )

    val blankTemplates = listOf(
        FinancialAccount("acc-meezan", "Primary Bank", AccountType.BANK, 0.0, 0xFF10E584L, true, 1L),
        FinancialAccount("acc-sadapay", "Mobile Wallet", AccountType.WALLET, 0.0, 0xFF38BDF8L, true, 2L),
        FinancialAccount("acc-cash", "Cash in Wallet", AccountType.CASH, 0.0, 0xFFFBBF24L, true, 3L),
        FinancialAccount("acc-savings", "Savings Pot", AccountType.SAVINGS, 0.0, 0xFF8B5CF6L, true, 4L)
    )

    val defaultGoals = listOf(
        SavingsGoal("goal-1", "Emergency Reserve (6 Months)", 340000.0, 500000.0, "Jun 2027"),
        SavingsGoal("goal-2", "Honda Civic Upgrade Fund", 650000.0, 1800000.0, "Dec 2027")
    )

    val defaultBills = listOf(
        RecurringBill("bill-1", "StormFiber Internet", 4850.0, "18 Dec", "SadaPay Wallet"),
        RecurringBill("bill-2", "SNGPL Winter Gas Bill", 6400.0, "22 Dec", "Meezan Bank Current"),
        RecurringBill("bill-3", "Kamaiti Installment #7", 20000.0, "25 Dec", "Meezan Bank Current")
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DailyTransactionGroup(
    val dayKey: String,
    val headerLabel: String,
    val dateMillis: Long,
    val expenseSubtotal: Double,
    val incomeSubtotal: Double,
    val entries: List<FinanceTransaction>
)

data class CategoryMonthlySummary(
    val category: FinanceCategory,
    val spent: Double,
    val allocated: Double,
    val transactionCount: Int,
    val sharePct: Int = 0
) {
    val remaining: Double get() = allocated - spent
    val progressRatio: Float
        get() = if (allocated > 0.0) (spent / allocated).toFloat() else if (spent > 0.0) 1.0f else 0f
}

data class MonthlyOverviewStats(
    val totalExpense: Double,
    val totalIncome: Double,
    val totalAllocatedBudget: Double,
    val overallTargetBudget: Double,
    val categorySummaries: List<CategoryMonthlySummary>,
    val unbudgetedExpenseTotal: Double,
    val recurringExpenseTotal: Double = 0.0,
    val loanExpenseTotal: Double = 0.0
) {
    val remainingBudget: Double get() = totalAllocatedBudget - totalExpense
    val netCashflow: Double get() = totalIncome - totalExpense
}

data class AuditPeriodSummary(
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val financingFees: Double = 0.0,
    val loanPrincipal: Double = 0.0,
    val totalOutflow: Double = 0.0,
    val netCashMovement: Double = 0.0,
    val transfers: Double = 0.0,
    val savings: Double = 0.0,
    val investments: Double = 0.0,
    val completedCount: Int = 0
)

data class DailySpendPoint(
    val day: Int,
    val amount: Double
)

data class YearlyMonthBucket(
    val monthIndex: Int, // 0..11
    val shortLabel: String,
    val fullLabel: String,
    val summary: AuditPeriodSummary
)

data class SubcategoryBreakdownRow(
    val name: String,
    val amount: Double,
    val pct: Int
)

data class DoubleEntryLegs(
    val debit: String,
    val credit: String
)

data class MonthBarPoint(
    val month: Int,
    val shortLabel: String,
    val expense: Double,
    val income: Double,
    val budgetTarget: Double
)

data class AnnualCategoryTotal(
    val category: FinanceCategory,
    val totalAmount: Double,
    val shareFraction: Float
)

data class AnnualOverviewStats(
    val year: Int,
    val totalAnnualExpense: Double,
    val totalAnnualIncome: Double,
    val averageMonthlyExpense: Double,
    val peakMonthLabel: String,
    val peakMonthAmount: Double,
    val monthsUnderTarget: Int,
    val activeMonthsCount: Int,
    val monthlyPoints: List<MonthBarPoint>,
    val topCategories: List<AnnualCategoryTotal>
)

data class BudgetAllocationRow(
    val category: FinanceCategory,
    val allocatedAmount: Double,
    val spentThisMonth: Double
)

data class AiParsedTransactionDraft(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: XpendTxType,
    val amount: Double,
    val category: String,
    val subcategory: String,
    val title: String,
    val accountId: String,
    val toAccountId: String?,
    val paymentMethodLabel: String,
    val confidenceLabel: String,
    val isOfflineFallback: Boolean = false
)

data class ChatMessageItem(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false,
    val errorTitle: String? = null,
    val recoveryHint: String? = null,
    val promptForRetry: String? = null,
    val canParseOffline: Boolean = false
)
