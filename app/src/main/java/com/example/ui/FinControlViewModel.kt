package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnnualCategoryTotal
import com.example.data.AnnualOverviewStats
import com.example.data.BudgetAllocationRow
import com.example.data.CategoryMonthlySummary
import com.example.data.CurrencyOption
import com.example.data.DailyTransactionGroup
import com.example.data.DateUtils
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceDataSource
import com.example.data.FinanceTransaction
import com.example.data.MonthBarPoint
import com.example.data.MonthlyBudget
import com.example.data.MonthlyOverviewStats
import com.example.data.PaymentMethod
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.YearMonthKey
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FinControlViewModel(
    private val repository: FinanceDataSource,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonthKey.current())
    val selectedMonth: StateFlow<YearMonthKey> = _selectedMonth.asStateFlow()

    private val _selectedAnnualYear = MutableStateFlow(YearMonthKey.current().year)
    val selectedAnnualYear: StateFlow<Int> = _selectedAnnualYear.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _entryTypeFilter = MutableStateFlow<EntryType?>(null)
    val entryTypeFilter: StateFlow<EntryType?> = _entryTypeFilter.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    private val profileFlow: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("Failed to load user profile")

    val categoriesState: StateFlow<UiState<List<FinanceCategory>>> =
        repository.observeCategories(currentUserId)
            .toUiStateFlow("Failed to load categories")

    private val budgetsState: StateFlow<UiState<List<MonthlyBudget>>> =
        _selectedMonth
            .flatMapLatest { ym -> repository.observeBudgetsForMonth(currentUserId, ym.formatted()) }
            .toUiStateFlow("Failed to load monthly budgets")

    private val monthYearTransactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        _selectedMonth
            .map { it.year }
            .distinctUntilChanged()
            .flatMapLatest { yr -> repository.observeTransactionsForYear(currentUserId, yr) }
            .toUiStateFlow("Failed to load transactions")

    private val annualTransactionsState: StateFlow<UiState<List<FinanceTransaction>>> =
        _selectedAnnualYear
            .flatMapLatest { yr -> repository.observeTransactionsForYear(currentUserId, yr) }
            .toUiStateFlow("Failed to load annual transactions")

    val userProfile: StateFlow<UserProfile?> = profileFlow
        .map { state -> (state as? UiState.Success)?.data }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val languageCode: StateFlow<String> = profileFlow
        .map { state -> (state as? UiState.Success)?.data?.languageCode ?: "en" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), "en")

    val currencyOption: StateFlow<CurrencyOption> = profileFlow
        .map { state ->
            val code = (state as? UiState.Success)?.data?.currencyCode
            CurrencyOption.fromCode(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CurrencyOption.USD)

    val monthlyTargetBudget: StateFlow<Double> = profileFlow
        .map { state ->
            (state as? UiState.Success)?.data?.monthlyTargetBudget ?: 2500.0
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 2500.0)

    val categoriesMap: StateFlow<Map<String, FinanceCategory>> = categoriesState
        .map { state ->
            val list = (state as? UiState.Success)?.data.orEmpty()
            list.associateBy { it.id }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val allCategories: StateFlow<List<FinanceCategory>> = categoriesState
        .map { state ->
            (state as? UiState.Success)?.data.orEmpty()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val activeCategories: StateFlow<List<FinanceCategory>> = categoriesState
        .map { state ->
            (state as? UiState.Success)?.data.orEmpty().filter { !it.archived }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val currentMonthTransactions: StateFlow<UiState<List<FinanceTransaction>>> =
        combine(_selectedMonth, monthYearTransactionsState) { ym, txState ->
            when (txState) {
                is UiState.Loading -> UiState.Loading
                is UiState.Error -> txState
                is UiState.Success -> {
                    val ymKey = ym.formatted()
                    UiState.Success(txState.data.filter { it.yearMonth == ymKey })
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val ledgerDailyGroups: StateFlow<UiState<List<DailyTransactionGroup>>> =
        combine(
            currentMonthTransactions,
            categoriesMap,
            _searchQuery,
            _selectedCategoryFilter,
            _entryTypeFilter
        ) { txState, catMap, query, catFilter, typeFilter ->
            when (txState) {
                is UiState.Loading -> UiState.Loading
                is UiState.Error -> txState
                is UiState.Success -> {
                    val trimmed = query.trim().lowercase()
                    val filtered = txState.data.filter { tx ->
                        val matchesCat = catFilter == null || tx.categoryId == catFilter
                        val matchesType = typeFilter == null || tx.entryType() == typeFilter
                        val catName = catMap[tx.categoryId]?.name?.lowercase().orEmpty()
                        val matchesQuery = trimmed.isEmpty() ||
                            tx.note.lowercase().contains(trimmed) ||
                            catName.contains(trimmed) ||
                            tx.method().label.lowercase().contains(trimmed)
                        matchesCat && matchesType && matchesQuery
                    }

                    val grouped = filtered
                        .groupBy { DateUtils.dayKey(it.dateMillis) }
                        .entries
                        .map { (key, entries) ->
                            val sortedEntries = entries.sortedByDescending { it.createdAt?.seconds ?: 0L }
                            val firstMillis = sortedEntries.firstOrNull()?.dateMillis ?: 0L
                            DailyTransactionGroup(
                                dayKey = key,
                                headerLabel = DateUtils.formatDayHeader(firstMillis),
                                dateMillis = firstMillis,
                                expenseSubtotal = sortedEntries
                                    .filter { it.entryType() == EntryType.EXPENSE }
                                    .sumOf { it.amount },
                                incomeSubtotal = sortedEntries
                                    .filter { it.entryType() == EntryType.INCOME }
                                    .sumOf { it.amount },
                                entries = sortedEntries
                            )
                        }
                        .sortedByDescending { it.dateMillis }

                    UiState.Success(grouped)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val monthlyOverview: StateFlow<UiState<MonthlyOverviewStats>> =
        combine(
            currentMonthTransactions,
            categoriesState,
            budgetsState,
            monthlyTargetBudget
        ) { txState, catState, budState, targetBudget ->
            when {
                txState is UiState.Error -> UiState.Error(txState.message)
                catState is UiState.Error -> UiState.Error(catState.message)
                budState is UiState.Error -> UiState.Error(budState.message)
                txState is UiState.Loading || catState is UiState.Loading || budState is UiState.Loading -> UiState.Loading
                else -> {
                    val transactions = (txState as UiState.Success).data
                    val categories = (catState as UiState.Success).data
                    val budgets = (budState as UiState.Success).data.associateBy { it.categoryId }

                    val expenses = transactions.filter { it.entryType() == EntryType.EXPENSE }
                    val incomes = transactions.filter { it.entryType() == EntryType.INCOME }

                    val totalExpense = expenses.sumOf { it.amount }
                    val totalIncome = incomes.sumOf { it.amount }

                    val expenseCategories = categories.filter { it.entryType() == EntryType.EXPENSE }
                    val expensesByCat = expenses.groupBy { it.categoryId }

                    val summaries = expenseCategories
                        .mapNotNull { cat ->
                            val catTx = expensesByCat[cat.id].orEmpty()
                            val spent = catTx.sumOf { it.amount }
                            val allocated = budgets[cat.id]?.allocatedAmount ?: 0.0
                            if (spent == 0.0 && allocated == 0.0 && cat.archived) {
                                null
                            } else {
                                CategoryMonthlySummary(
                                    category = cat,
                                    spent = spent,
                                    allocated = allocated,
                                    transactionCount = catTx.size
                                )
                            }
                        }
                        .sortedWith(
                            compareByDescending<CategoryMonthlySummary> { it.spent }
                                .thenByDescending { it.allocated }
                        )

                    val knownIds = expenseCategories.map { it.id }.toSet()
                    val unbudgetedTotal = expenses.filter { it.categoryId !in knownIds }.sumOf { it.amount }
                    val totalAllocated = budgets.values.sumOf { it.allocatedAmount }
                    val catById = categories.associateBy { it.id }
                    val recurringExpenseTotal = expenses.filter { tx ->
                        tx.recurring || (catById[tx.categoryId]?.recurring == true)
                    }.sumOf { it.amount }
                    val loanExpenseTotal = expenses.filter { tx ->
                        tx.loan || (catById[tx.categoryId]?.loan == true)
                    }.sumOf { it.amount }

                    UiState.Success(
                        MonthlyOverviewStats(
                            totalExpense = totalExpense,
                            totalIncome = totalIncome,
                            totalAllocatedBudget = totalAllocated,
                            overallTargetBudget = targetBudget,
                            categorySummaries = summaries,
                            unbudgetedExpenseTotal = unbudgetedTotal,
                            recurringExpenseTotal = recurringExpenseTotal,
                            loanExpenseTotal = loanExpenseTotal
                        )
                    )
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val annualOverview: StateFlow<UiState<AnnualOverviewStats>> =
        combine(
            _selectedAnnualYear,
            annualTransactionsState,
            categoriesState,
            monthlyTargetBudget
        ) { year, txState, catState, targetBudget ->
            when {
                txState is UiState.Error -> UiState.Error(txState.message)
                catState is UiState.Error -> UiState.Error(catState.message)
                txState is UiState.Loading || catState is UiState.Loading -> UiState.Loading
                else -> {
                    val transactions = (txState as UiState.Success).data
                    val categories = (catState as UiState.Success).data.associateBy { it.id }

                    val expenses = transactions.filter { it.entryType() == EntryType.EXPENSE }
                    val incomes = transactions.filter { it.entryType() == EntryType.INCOME }

                    val totalExpense = expenses.sumOf { it.amount }
                    val totalIncome = incomes.sumOf { it.amount }

                    val expenseByMonth = expenses.groupBy { DateUtils.monthFromMillis(it.dateMillis) }
                    val incomeByMonth = incomes.groupBy { DateUtils.monthFromMillis(it.dateMillis) }

                    val points = (1..12).map { month ->
                        val ym = YearMonthKey(year, month)
                        MonthBarPoint(
                            month = month,
                            shortLabel = ym.shortMonthLabel(),
                            expense = expenseByMonth[month].orEmpty().sumOf { it.amount },
                            income = incomeByMonth[month].orEmpty().sumOf { it.amount },
                            budgetTarget = targetBudget
                        )
                    }

                    val activeMonths = points.filter { it.expense > 0.0 }
                    val avgMonthly = if (activeMonths.isNotEmpty()) {
                        totalExpense / activeMonths.size
                    } else {
                        0.0
                    }
                    val peak = points.maxByOrNull { it.expense }
                    val peakLabel = if (peak != null && peak.expense > 0.0) peak.shortLabel else "—"
                    val peakAmt = peak?.expense ?: 0.0
                    val underTarget = if (targetBudget > 0.0) {
                        activeMonths.count { it.expense <= targetBudget }
                    } else 0

                    val topCats = expenses
                        .groupBy { it.categoryId }
                        .mapNotNull { (catId, list) ->
                            val cat = categories[catId] ?: return@mapNotNull null
                            val amt = list.sumOf { it.amount }
                            AnnualCategoryTotal(
                                category = cat,
                                totalAmount = amt,
                                shareFraction = if (totalExpense > 0.0) (amt / totalExpense).toFloat() else 0f
                            )
                        }
                        .sortedByDescending { it.totalAmount }

                    UiState.Success(
                        AnnualOverviewStats(
                            year = year,
                            totalAnnualExpense = totalExpense,
                            totalAnnualIncome = totalIncome,
                            averageMonthlyExpense = avgMonthly,
                            peakMonthLabel = peakLabel,
                            peakMonthAmount = peakAmt,
                            monthsUnderTarget = underTarget,
                            activeMonthsCount = activeMonths.size,
                            monthlyPoints = points,
                            topCategories = topCats
                        )
                    )
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val budgetAllocationRows: StateFlow<UiState<List<BudgetAllocationRow>>> =
        combine(
            categoriesState,
            budgetsState,
            currentMonthTransactions
        ) { catState, budState, txState ->
            when {
                catState is UiState.Error -> UiState.Error(catState.message)
                budState is UiState.Error -> UiState.Error(budState.message)
                txState is UiState.Error -> UiState.Error(txState.message)
                catState is UiState.Loading || budState is UiState.Loading || txState is UiState.Loading -> UiState.Loading
                else -> {
                    val categories = (catState as UiState.Success).data
                        .filter { !it.archived && it.entryType() == EntryType.EXPENSE }
                    val budgetMap = (budState as UiState.Success).data.associateBy { it.categoryId }
                    val spentByCat = (txState as UiState.Success).data
                        .filter { it.entryType() == EntryType.EXPENSE }
                        .groupBy { it.categoryId }
                        .mapValues { (_, list) -> list.sumOf { it.amount } }

                    val rows = categories.map { cat ->
                        BudgetAllocationRow(
                            category = cat,
                            allocatedAmount = budgetMap[cat.id]?.allocatedAmount ?: 0.0,
                            spentThisMonth = spentByCat[cat.id] ?: 0.0
                        )
                    }
                    UiState.Success(rows)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(currentUserId).onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "Failed to initialize account")
            }
        }
    }

    fun selectPreviousMonth() {
        _selectedMonth.value = _selectedMonth.value.previousMonth()
    }

    fun selectNextMonth() {
        _selectedMonth.value = _selectedMonth.value.nextMonth()
    }

    fun selectMonth(yearMonthKey: YearMonthKey) {
        _selectedMonth.value = yearMonthKey
    }

    fun selectPreviousYear() {
        _selectedAnnualYear.value = (_selectedAnnualYear.value - 1).coerceAtLeast(1970)
    }

    fun selectNextYear() {
        _selectedAnnualYear.value = (_selectedAnnualYear.value + 1).coerceAtMost(2100)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleCategoryFilter(categoryId: String?) {
        _selectedCategoryFilter.value =
            if (_selectedCategoryFilter.value == categoryId) null else categoryId
    }

    fun setEntryTypeFilter(type: EntryType?) {
        _entryTypeFilter.value = if (_entryTypeFilter.value == type) null else type
    }

    fun saveTransaction(
        existingId: String?,
        amount: Double,
        type: EntryType,
        categoryId: String,
        dateMillis: Long,
        paymentMethod: PaymentMethod,
        note: String,
        recurring: Boolean,
        loan: Boolean,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.saveTransaction(
                userId = currentUserId,
                existingId = existingId,
                amount = amount,
                type = type,
                categoryId = categoryId,
                dateMillis = dateMillis,
                paymentMethod = paymentMethod,
                note = note,
                recurring = recurring,
                loan = loan
            ).onSuccess {
                _selectedMonth.value = YearMonthKey.fromMillis(dateMillis)
                _selectedAnnualYear.value = DateUtils.yearFromMillis(dateMillis)
                _messages.tryEmit(if (existingId == null) "Entry saved" else "Entry updated")
                onComplete()
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "Could not save entry")
            }
        }
    }

    fun deleteTransaction(transactionId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteTransaction(currentUserId, transactionId)
                .onSuccess {
                    _messages.tryEmit("Entry deleted")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Could not delete entry")
                }
        }
    }

    fun updateCategoryBudget(categoryId: String, amount: Double) {
        val ym = _selectedMonth.value.formatted()
        viewModelScope.launch {
            repository.setCategoryBudget(currentUserId, ym, categoryId, amount)
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Failed to update budget")
                }
        }
    }

    fun copyPreviousMonthBudgets() {
        val target = _selectedMonth.value
        val previous = target.previousMonth()
        viewModelScope.launch {
            repository.copyPreviousMonthBudgets(
                userId = currentUserId,
                fromYearMonth = previous.formatted(),
                toYearMonth = target.formatted()
            ).onSuccess { count ->
                if (count == 0) {
                    _messages.tryEmit("No budgets found in ${previous.displayLabel()}")
                } else {
                    _messages.tryEmit("Copied $count budgets from ${previous.displayLabel()}")
                }
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "Failed to copy budgets")
            }
        }
    }

    fun applyRecurringAndLoanDeductions() {
        val target = _selectedMonth.value
        val previous = target.previousMonth()
        viewModelScope.launch {
            repository.applyRecurringAndLoanEntries(
                userId = currentUserId,
                fromYearMonth = previous.formatted(),
                toYearMonth = target.formatted()
            ).onSuccess { count ->
                if (count == 0) {
                    _messages.tryEmit("No new recurring or loan deductions pending for ${target.displayLabel()}")
                } else {
                    _messages.tryEmit("Deducted $count recurring/loan entries for ${target.displayLabel()}")
                }
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "Could not apply recurring deductions")
            }
        }
    }

    fun saveCategory(
        existingId: String?,
        name: String,
        type: EntryType,
        iconKey: String,
        colorHex: Long,
        recurring: Boolean,
        loan: Boolean,
        onComplete: () -> Unit
    ) {
        val nextSort = ((categoriesState.value as? UiState.Success)?.data?.maxOfOrNull { it.sortOrder } ?: 14L) + 1L
        viewModelScope.launch {
            repository.saveCategory(
                userId = currentUserId,
                existingId = existingId,
                name = name,
                type = type,
                iconKey = iconKey,
                colorHex = colorHex,
                sortOrder = nextSort,
                recurring = recurring,
                loan = loan
            ).onSuccess {
                _messages.tryEmit(if (existingId == null) "Category added" else "Category updated")
                onComplete()
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "Could not save category")
            }
        }
    }

    fun archiveCategory(categoryId: String, archived: Boolean) {
        viewModelScope.launch {
            repository.setCategoryArchived(currentUserId, categoryId, archived)
                .onSuccess {
                    _messages.tryEmit(if (archived) "Category archived" else "Category restored")
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Could not update category")
                }
        }
    }

    fun deleteCategory(categoryId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCategory(currentUserId, categoryId)
                .onSuccess {
                    _messages.tryEmit("Category deleted")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Could not delete category")
                }
        }
    }

    fun updateSettings(currencyCode: String, monthlyTargetBudget: Double, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateCurrencyAndTarget(currentUserId, currencyCode, monthlyTargetBudget)
                .onSuccess {
                    _messages.tryEmit("Settings updated")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Could not save settings")
                }
        }
    }

    fun updateProfileAndSettings(
        displayName: String,
        profileRole: String,
        languageCode: String,
        currencyCode: String,
        monthlyTargetBudget: Double,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.updateProfileAndSettings(
                userId = currentUserId,
                displayName = displayName,
                profileRole = profileRole,
                languageCode = languageCode,
                currencyCode = currencyCode,
                monthlyTargetBudget = monthlyTargetBudget
            ).onSuccess {
                _messages.tryEmit("Profile & preferences saved")
                onComplete()
            }.onFailure { err ->
                _messages.tryEmit(err.localizedMessage ?: "Could not save profile")
            }
        }
    }

    fun resetCurrentMonth(resetBudgets: Boolean, onComplete: () -> Unit = {}) {
        val ym = _selectedMonth.value
        viewModelScope.launch {
            repository.resetMonthEntries(currentUserId, ym.formatted(), resetBudgets)
                .onSuccess { deletedCount ->
                    _messages.tryEmit("Cleared $deletedCount entries for ${ym.displayLabel()}")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Could not reset month")
                }
        }
    }

    fun clearAllEntries(clearBudgets: Boolean = false, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.clearAllEntries(currentUserId, clearBudgets)
                .onSuccess { deletedCount ->
                    _messages.tryEmit("Cleared all $deletedCount entries")
                    onComplete()
                }
                .onFailure { err ->
                    _messages.tryEmit(err.localizedMessage ?: "Could not clear entries")
                }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorFallback, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: errorFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private companion object {
        const val TAG = "FinControlVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
