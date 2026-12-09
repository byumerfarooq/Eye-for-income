package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EntryType(val label: String) {
    EXPENSE("Expense"),
    INCOME("Income");

    companion object {
        fun fromRaw(raw: String?): EntryType =
            entries.firstOrNull { it.name == raw } ?: EXPENSE
    }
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
    USD("USD", "$", "US Dollar ($)"),
    EUR("EUR", "€", "Euro (€)"),
    GBP("GBP", "£", "British Pound (£)"),
    PKR("PKR", "₨", "Pakistani Rupee (₨)"),
    INR("INR", "₹", "Indian Rupee (₹)"),
    AED("AED", "د.إ", "UAE Dirham (د.إ)"),
    JPY("JPY", "¥", "Japanese Yen (¥)"),
    CAD("CAD", "C$", "Canadian Dollar (C$)"),
    AUD("AUD", "A$", "Australian Dollar (A$)");

    companion object {
        fun fromCode(code: String?): CurrencyOption =
            entries.firstOrNull { it.code == code } ?: USD
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val profileRole: String = "Personal",
    val languageCode: String = "en",
    val currencyCode: String = "USD",
    val monthlyTargetBudget: Double = 2500.0,
    val seededDefaults: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FinanceCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val type: String = EntryType.EXPENSE.name,
    val iconKey: String = "more_horiz",
    val colorHex: Long = 0xFF0E5A43L,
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
    val categoryId: String = "",
    val dateMillis: Long = 0L,
    val yearMonth: String = "",
    val year: Long = 2026L,
    val paymentMethod: String = PaymentMethod.CARD.name,
    val note: String = "",
    val recurring: Boolean = false,
    val loan: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun entryType(): EntryType = EntryType.fromRaw(type)
    fun method(): PaymentMethod = PaymentMethod.fromRaw(paymentMethod)
}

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
        StarterCategoryTemplate("cat_housing", "Housing & Rent", EntryType.EXPENSE, "home", 0xFF0E5A43L, 1L, 900.0, recurring = true),
        StarterCategoryTemplate("cat_groceries", "Groceries", EntryType.EXPENSE, "shopping_cart", 0xFF2A9D8FL, 2L, 450.0),
        StarterCategoryTemplate("cat_utilities", "Utilities & Bills", EntryType.EXPENSE, "bolt", 0xFFD97706L, 3L, 200.0, recurring = true),
        StarterCategoryTemplate("cat_transport", "Transport & Fuel", EntryType.EXPENSE, "directions_car", 0xFF3B82F6L, 4L, 180.0),
        StarterCategoryTemplate("cat_dining", "Dining Out", EntryType.EXPENSE, "restaurant", 0xFFE76F51L, 5L, 200.0),
        StarterCategoryTemplate("cat_healthcare", "Healthcare", EntryType.EXPENSE, "medical_services", 0xFF0891B2L, 6L, 120.0),
        StarterCategoryTemplate("cat_shopping", "Shopping", EntryType.EXPENSE, "shopping_bag", 0xFF7C3AEDL, 7L, 150.0),
        StarterCategoryTemplate("cat_entertainment", "Entertainment", EntryType.EXPENSE, "movie", 0xFFDB2777L, 8L, 100.0),
        StarterCategoryTemplate("cat_education", "Education", EntryType.EXPENSE, "school", 0xFF6366F1L, 9L, 80.0),
        StarterCategoryTemplate("cat_savings", "Savings & Invest", EntryType.EXPENSE, "savings", 0xFF65A30DL, 10L, 300.0, recurring = true),
        StarterCategoryTemplate("cat_misc", "Miscellaneous", EntryType.EXPENSE, "more_horiz", 0xFF475569L, 11L, 100.0),
        StarterCategoryTemplate("cat_salary", "Salary", EntryType.INCOME, "payments", 0xFF0D7C66L, 12L, 0.0, recurring = true),
        StarterCategoryTemplate("cat_freelance", "Freelance", EntryType.INCOME, "work", 0xFF2B6B56L, 13L, 0.0),
        StarterCategoryTemplate("cat_other_income", "Other Income", EntryType.INCOME, "trending_up", 0xFFB4781EL, 14L, 0.0)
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
    val transactionCount: Int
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
