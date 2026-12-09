package com.example.data

import kotlinx.coroutines.flow.Flow

interface FinanceDataSource {
    fun observeUserProfile(userId: String): Flow<UserProfile?>
    fun observeCategories(userId: String): Flow<List<FinanceCategory>>
    fun observeBudgetsForMonth(userId: String, yearMonth: String): Flow<List<MonthlyBudget>>
    fun observeTransactionsForYear(userId: String, year: Int): Flow<List<FinanceTransaction>>

    suspend fun ensureUserInitialized(userId: String): Result<Unit>

    suspend fun updateCurrencyAndTarget(
        userId: String,
        currencyCode: String,
        monthlyTargetBudget: Double
    ): Result<Unit>

    suspend fun updateProfileAndSettings(
        userId: String,
        displayName: String,
        profileRole: String,
        languageCode: String,
        currencyCode: String,
        monthlyTargetBudget: Double
    ): Result<Unit>

    suspend fun saveTransaction(
        userId: String,
        existingId: String?,
        amount: Double,
        type: EntryType,
        categoryId: String,
        dateMillis: Long,
        paymentMethod: PaymentMethod,
        note: String,
        recurring: Boolean,
        loan: Boolean
    ): Result<Unit>

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit>

    suspend fun setCategoryBudget(
        userId: String,
        yearMonth: String,
        categoryId: String,
        amount: Double
    ): Result<Unit>

    suspend fun copyPreviousMonthBudgets(
        userId: String,
        fromYearMonth: String,
        toYearMonth: String
    ): Result<Int>

    suspend fun applyRecurringAndLoanEntries(
        userId: String,
        fromYearMonth: String,
        toYearMonth: String
    ): Result<Int>

    suspend fun saveCategory(
        userId: String,
        existingId: String?,
        name: String,
        type: EntryType,
        iconKey: String,
        colorHex: Long,
        sortOrder: Long,
        recurring: Boolean,
        loan: Boolean
    ): Result<Unit>

    suspend fun setCategoryArchived(
        userId: String,
        categoryId: String,
        archived: Boolean
    ): Result<Unit>

    suspend fun deleteCategory(userId: String, categoryId: String): Result<Unit>

    suspend fun resetMonthEntries(
        userId: String,
        yearMonth: String,
        resetBudgets: Boolean
    ): Result<Int>

    suspend fun clearAllEntries(
        userId: String,
        clearBudgets: Boolean
    ): Result<Int>
}
