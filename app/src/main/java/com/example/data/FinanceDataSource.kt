package com.example.data

import kotlinx.coroutines.flow.Flow

interface FinanceDataSource {
    fun observeUserProfile(userId: String): Flow<UserProfile?>
    fun observeCategories(userId: String): Flow<List<FinanceCategory>>
    fun observeBudgetsForMonth(userId: String, yearMonth: String): Flow<List<MonthlyBudget>>
    fun observeTransactionsForYear(userId: String, year: Int): Flow<List<FinanceTransaction>>
    fun observeAllTransactions(userId: String): Flow<List<FinanceTransaction>>
    fun observeFinancialAccounts(userId: String): Flow<List<FinancialAccount>>
    fun observeSavingsGoals(userId: String): Flow<List<SavingsGoal>>
    fun observeKamaiti(userId: String): Flow<KamaitiGroup?>
    fun observeRecurringBills(userId: String): Flow<List<RecurringBill>>

    suspend fun ensureUserInitialized(userId: String): Result<Unit>

    suspend fun completeOnboarding(
        userId: String,
        fullName: String,
        country: String,
        currencyCode: String,
        timezone: String,
        occupation: String,
        entryModes: List<String>,
        aiConsent: Boolean,
        selectedIncomes: List<String>,
        salaryEmployer: String,
        salaryAmount: Double,
        freelancePlatform: String,
        freelanceAmount: Double,
        accounts: List<FinancialAccount>,
        primaryGoal: SavingsGoal,
        includeKamaiti: Boolean,
        goldValue: Double,
        loanRemaining: Double,
        loadSampleTransactions: Boolean,
        incomeStreams: List<IncomeStreamEntry> = emptyList(),
        wealthAssets: List<WealthAssetItem> = emptyList(),
        monthlyTargetBudget: Double = 0.0
    ): Result<Unit>

    suspend fun loadSampleDataset(userId: String): Result<Int>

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

    suspend fun updateWealthAndDebt(
        userId: String,
        goldValue: Double,
        loanRemaining: Double,
        assets: List<WealthAssetItem>? = null
    ): Result<Unit>

    suspend fun saveFinancialAccount(
        userId: String,
        account: FinancialAccount
    ): Result<Unit>

    suspend fun deleteFinancialAccount(
        userId: String,
        accountId: String
    ): Result<Unit>

    suspend fun saveSavingsGoal(
        userId: String,
        goal: SavingsGoal
    ): Result<Unit>

    suspend fun deleteSavingsGoal(
        userId: String,
        goalId: String
    ): Result<Unit>

    suspend fun saveKamaiti(
        userId: String,
        kamaiti: KamaitiGroup
    ): Result<Unit>

    suspend fun saveTransaction(
        userId: String,
        existingId: String?,
        amount: Double,
        type: EntryType,
        xpendType: XpendTxType = if (type == EntryType.INCOME) XpendTxType.INCOME else XpendTxType.EXPENSE,
        status: TxStatus = TxStatus.COMPLETED,
        categoryId: String,
        categoryName: String = "",
        subcategory: String = "General",
        title: String = "",
        dateMillis: Long,
        accountId: String = "acc-meezan",
        toAccountId: String? = null,
        paymentMethod: PaymentMethod,
        paymentMethodLabel: String = paymentMethod.label,
        note: String,
        principalAmount: Double = 0.0,
        feeAmount: Double = 0.0,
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
